package com.easysoft.imageserver.service;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.ImageFilename;
import com.easysoft.imageserver.ImageFolder;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.misc.ExternalProcessSupport;
import com.easysoft.imageserver.misc.ImagePathResolver;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Semaphore;

/**
 * Default image processor for the image server
 *
 *
 * @version $Revision: 1.9 $
 */

public class DefaultPreprocessingService implements PreprocessingService {

    private static Logger logger = Logger.getLogger(DefaultPreprocessingService.class);

    private static final String PROCESSED_IMAGE_EXTENSION = "tif";
    
    private static final String LOG_JOB_NAME = "Image Processor";
    
    public static final int JOB_MESSAGE_TYPE_WARNING = 2;
    
    public static final int JOB_MESSAGE_TYPE_ERROR = 4;    

    @Autowired
    private PersistenceService persistenceService;

    @Autowired
    ImagePathResolver imagePathResolver;

    @Autowired
    private ImagingService imagingService;

    @Autowired
    private MetadataService metadataService;

    @Autowired
    private ExternalProcessSupport externalProcessSupport;

    private float optimizerFactor;// = 0.5f;

    public float getOptimizerFactor() {
        return optimizerFactor;
    }

    public void setOptimizerFactor(float optimizerFactor) {
        this.optimizerFactor = optimizerFactor;
    }
    
	// Semaphore variables to prevent too many threads from entering the optimizer block
    private int optimizers = 1;
    private Semaphore available;

    public void init() {
        optimizers = (int) ((float) Runtime.getRuntime().availableProcessors() * optimizerFactor) < 1 ? 1 : (int) ((float) Runtime.getRuntime().availableProcessors() * optimizerFactor);
        available = new Semaphore(optimizers, true);
    }

    /**
     * @see PreprocessingService#processImmediately(com.easysoft.imageserver.ImageFilename, com.easysoft.imageserver.ImageFolder, byte[], String, boolean, boolean, String, String)
     */
    public ImageMetadata processImmediately(ImageFilename imageFilename, ImageFolder imageFolder, byte[] bytes, String originalFilename, boolean overwrite, boolean skipOptimization, String imagesPathOverride, String resizeWidth) throws Exception {
        ImageMetadata imageMetadata = null;
        if (overwrite) {
            // Check to see if we have an existing record
            imageMetadata = metadataService.findImageMetadata(imageFilename.getBaseName());
            if (imageMetadata != null) {
                // Delete this record so we can store the new one
                metadataService.deleteImage(imageMetadata);
            }
        }
        // Update the metadata
        imageMetadata = new ImageMetadata();
        imageMetadata.setName(imageFilename.getBaseName());
        imageMetadata.setOriginalFilename(originalFilename);
        imageMetadata.setImageExtension(imageFilename.getExtension());
        imageMetadata.setImagesPathOverride(StringUtils.isEmpty(imagesPathOverride) ? null : imagesPathOverride);
        imageMetadata.setSubDirectory(imagePathResolver.getImageSubdirectoryPath(imageMetadata, null));
        byte[] image = bytes;

        persistenceService.storeImage(imageMetadata, image, PersistenceService.Location.ORIGINAL);

        // Generate PTIFF and extract image dimensions from it
        if (!skipOptimization) {
            image = optimizeImage(bytes);
            imageMetadata.setImageExtension(PROCESSED_IMAGE_EXTENSION);
        }
        Dimensions[] zoomDimensions = imagingService.findDimensions(image);

        // Update Metadata information and mark as processed
        imageMetadata.setDimensions(zoomDimensions[zoomDimensions.length - 1]);
        imageMetadata.setZoomLevels(zoomDimensions);
        imageMetadata.setProcessed(true);
        imageMetadata.setCreatedDate(new Date());
        imageMetadata.setUpdatedDate(new Date());
        imageMetadata.setSize(image.length);
        imageMetadata.setOriginalSize(bytes.length);

        // Persist the processed image
        persistenceService.storeImage(imageMetadata, image, PersistenceService.Location.PROCESSED, resizeWidth);

        // save the processed image metadata
        metadataService.saveImageMetadata(imageMetadata, imageFolder);

        return imageMetadata;
    }

    /**
     * @see PreprocessingService#processLater(com.easysoft.imageserver.ImageFilename, com.easysoft.imageserver.ImageFolder, byte[], String, boolean, String)
     */
    public ImageMetadata processLater(ImageFilename imageFilename, ImageFolder imageFolder, byte[] bytes, String originalFilename, boolean overwrite, String imagesPathOverride) throws Exception {
        ImageMetadata imageMetadata = null;
        if (overwrite) {
            // Check to see if we have an existing record
            imageMetadata = metadataService.findImageMetadata(imageFilename.getBaseName());
            if (imageMetadata != null) {
                // Delete this record so we can store the new one
                metadataService.deleteImage(imageMetadata);
            }
        }

        // Create a skeleton image metadata record to record that we've received the image
        // and delay processing until later
        imageMetadata = new ImageMetadata();
        imageMetadata.setName(imageFilename.getBaseName());
        imageMetadata.setImageExtension(imageFilename.getExtension());
        imageMetadata.setOriginalFilename(originalFilename);
        imageMetadata.setUpdatedDate(new Date());
        imageMetadata.setCreatedDate(new Date());
        imageMetadata.setSize(bytes.length);
        imageMetadata.setOriginalSize(bytes.length);
        imageMetadata.setImagesPathOverride(StringUtils.isEmpty(imagesPathOverride) ? null : imagesPathOverride);
        imageMetadata.setSubDirectory(imagePathResolver.getImageSubdirectoryPath(imageMetadata, null));
        // get the dimensions for the image
        try {
	        Dimensions[] zoomDimensions = imagingService.findDimensions(bytes);
	        if (zoomDimensions.length > 0) {
	        	imageMetadata.setDimensions(zoomDimensions[0]);
	        }
	        
	        String colorSpace = imagingService.findColorSpace(bytes);
	        if (colorSpace != null && colorSpace.equals("CMYK")) {
	        	imageMetadata.setProcessedFlag(ImageMetadata.PROCESSED_FLAG_DONOTPROCESS);
	        }
        } catch (Exception e) {
        	logger.error(e);
        }
        

        // persist the upload for later processing
        persistenceService.storeImage(imageMetadata, bytes, PersistenceService.Location.UPLOAD);
        persistenceService.storeImage(imageMetadata, bytes, PersistenceService.Location.ORIGINAL);

        // save the minimal set of image metadata
        metadataService.saveImageMetadata(imageMetadata, imageFolder);

        return imageMetadata;
    }

    /**
     * @see com.easysoft.imageserver.service.PreprocessingService#processAllUnprocessed()
     */
    public void processAllUnprocessed() throws Exception {

        // Get a list of files from the database that need to be processed
        List<ImageMetadata> imagesToProcess = metadataService.findAllUnprocessedImageMetadata();
        logger.debug(imagesToProcess.size() + " image(s) found to process.");

        long startTime = System.currentTimeMillis();
        long totalBytes = 0;
        long totalImages = 0;
        // Now that we have our list, loop through marking items for processing as we go
        for (ImageMetadata imageMetadata : imagesToProcess) {

            try {

                // 'Lock' the record for processing/updating
                if (metadataService.obtainImageMetadataProcessingLock(imageMetadata)) {

                    long time = System.currentTimeMillis();
                    String originalExtension = imageMetadata.getImageExtension();

                    byte[] originalBytes = persistenceService.findImageData(imageMetadata, PersistenceService.Location.UPLOAD);
                    if (originalBytes == null || originalBytes.length == 0) {
                    	throw new Exception("0 bytes.");
                    } else {
                        // Process the image immediately
                        byte[] processedBytes = optimizeImage(originalBytes);
                        imageMetadata.setImageExtension(PROCESSED_IMAGE_EXTENSION);

                        // Extract image dimensions from the new ptiff
                        Dimensions[] zoomDimensions = imagingService.findDimensions(processedBytes);
                        // Update Metadata information and mark as processed
                        imageMetadata.setDimensions(zoomDimensions[zoomDimensions.length - 1]);
                        imageMetadata.setZoomLevels(zoomDimensions);
                        imageMetadata.setUpdatedDate(new Date());
                        imageMetadata.setProcessed(true);
                        imageMetadata.setSize(processedBytes.length);
                        imageMetadata.setOriginalSize(originalBytes.length);
                        // Save the metadata
                        metadataService.updateImageMetadata(imageMetadata);

                        // Persist the processed image
                        persistenceService.storeImage(imageMetadata, processedBytes, PersistenceService.Location.PROCESSED);

                        // Set the file extension to the 'original' extension before processing
                        // TODO: this is a workaround so we can delete the correct image
                        imageMetadata.setImageExtension(originalExtension);
                        persistenceService.removeImage(imageMetadata, PersistenceService.Location.UPLOAD);

                        // TODO: fix this later - without doing this, the freshly
                        // uploaded images' metadata object contains the wrong
                        // extension
                        imageMetadata.setImageExtension(PROCESSED_IMAGE_EXTENSION);

                        logger.debug("Processed image, Name: '" + imageMetadata.getName() + "', Time: " + (System.currentTimeMillis() - time));
                        totalBytes += originalBytes.length;
                        totalImages++;
                    }
                } else {
                    // Something happened from the time we queried the table and the time we tried to lock it.  Another thread
                    // may have obtained the image first and is processing it so we'll just move on.
                    logger.warn("Failed to obtain lock on '" + imageMetadata.getName() + "' for processing ... skipping.");
                }
            } catch (Exception e) {
                try {
                    metadataService.rollbackImageMetadataProcessingLock(imageMetadata);
                } catch (Exception another) {
                    logger.error(another);
                }
                logger.error("Failed to process image, Name: " + imageMetadata.getName(), e);
                
            }
        }

        // Calculate statistics
        if (totalImages > 0)
            logger.info(getThroughputLogMessage(System.currentTimeMillis() - startTime, totalBytes, totalImages));

    }

    /**
     * Utility method to generate an image processing throughput message
     * @param runTime Total runtime in milliseconds
     * @param totalBytes Total bytes processed
     * @param totalImages Total images processed
     * @return Message representing the throughput of the image processing parameters provided.
     */
    private String getThroughputLogMessage(long runTime, long totalBytes, long totalImages) {
        NumberFormat nf = new DecimalFormat("#,###.##");
        long endTime = System.currentTimeMillis();
        float kilobytes = (totalBytes/(1024));
        float  seconds = (runTime/1000) + 1;
        StringBuilder message = new StringBuilder("Processed " + totalImages + " images in " + seconds + " seconds.");
        message.append("\tThroughput: ").append(nf.format(kilobytes / seconds)).append(" KBytes/sec\t ").append(nf.format(totalImages / seconds)).append(" Images/sec");
        return (message.toString());
    }

    /**
     * @see PreprocessingService#reprocessAllFlagged()
     */
    public void reprocessAllFlagged() throws Exception {

        // Get a list of files from the database that need to be processed
        List<ImageMetadata> imagesToProcess = metadataService.findReprocessedImageMetadata();
        logger.debug(imagesToProcess.size() + " image(s) found to re-process.");
        long startTime = System.currentTimeMillis();
        long totalBytes = 0;
        long totalImages = 0;
        // Now that we have our list, loop through marking items for processing as we go
        for (ImageMetadata imageMetadata : imagesToProcess) {

            try {

                // 'Lock' the record for processing/updating
                if (metadataService.obtainImageMetadataProcessingLock(imageMetadata)) {

                    long time = System.currentTimeMillis();
                    String originalExtension = imageMetadata.getImageExtension();

                    byte[] originalBytes = persistenceService.findImageData(imageMetadata, PersistenceService.Location.ORIGINAL);
                    if (originalBytes == null || originalBytes.length == 0) {
                    	throw new Exception("0 bytes.");
                    } else {
                        // Process the image immediately
                        byte[] processedBytes = optimizeImage(originalBytes);
                        imageMetadata.setImageExtension(PROCESSED_IMAGE_EXTENSION);

                        // Extract image dimensions from the new ptiff
                        Dimensions[] zoomDimensions = imagingService.findDimensions(processedBytes);
                        // Update Metadata information and mark as processed
                        imageMetadata.setDimensions(zoomDimensions[zoomDimensions.length - 1]);
                        imageMetadata.setZoomLevels(zoomDimensions);
                        imageMetadata.setUpdatedDate(new Date());
                        imageMetadata.setProcessed(true);
                        imageMetadata.setSize(processedBytes.length);
                        imageMetadata.setOriginalSize(originalBytes.length);

                        // Persist the processed image
                        persistenceService.storeImage(imageMetadata, processedBytes, PersistenceService.Location.PROCESSED);

                        // Save the metadata
                        metadataService.updateImageMetadata(imageMetadata);

                        logger.debug("Re-Processed image, Name: '" + imageMetadata.getName() + "', Time: " + (System.currentTimeMillis() - time));
                        totalBytes += originalBytes.length;
                        totalImages++;
                    }
                } else {
                    // Something happened from the time we queried the table and the time we tried to lock it.  Another thread
                    // may have obtained the image first and is processing it so we'll just move on.
                    logger.warn("Failed to obtain lock on '" + imageMetadata.getName() + "' for reprocessing ... skipping.");
                }
            } catch (Exception e) {
                try {
                    metadataService.rollbackImageMetadataProcessingLock(imageMetadata);
                } catch (Exception another) {
                    logger.error(another);
                }
                logger.error("Failed to process image, Name: " + imageMetadata.getName(), e);
            }
        }
        // Calculate statistics
        if (totalImages > 0)
            logger.info("Re-" + getThroughputLogMessage(System.currentTimeMillis()-startTime, totalBytes, totalImages));
    }


    /**
     * Image Optimization routine that handles generating Pyramid TIFFs for the
     * default image processor service to support Zoom. Override this method to
     * include your own image optimization mechanics.
     *
     * @param imageBytes The actual bytes of the image
     * @return The original image post-optimization
     */
    protected byte[] optimizeImage(byte[] imageBytes) throws Exception {
        try {
            logger.trace(available.availablePermits() + "/" + optimizers + " from " + Runtime.getRuntime().availableProcessors() + " available processors.");
            available.acquireUninterruptibly();
            return imagingService.createPTIFF(imageBytes);
        } finally {
            available.release();
        }
    }
    
    /**
     * This method will process an original image that is already stored.
     * @param imageMetadata
     * @param originalImageBytes
     * @throws Exception
     */
    public byte[] processOriginalImage(ImageMetadata imageMetadata, byte[] originalImageBytes) throws Exception {		 	

        // Generate PTIFF and extract image dimensions from it        
        byte[] newImage = optimizeImage(originalImageBytes);
        imageMetadata.setImageExtension(PROCESSED_IMAGE_EXTENSION);
        
        Dimensions[] zoomDimensions = imagingService.findDimensions(newImage);

        // Update Metadata information and mark as processed
        imageMetadata.setDimensions(zoomDimensions[zoomDimensions.length - 1]);
        imageMetadata.setZoomLevels(zoomDimensions);
        imageMetadata.setProcessed(true);
        imageMetadata.setCreatedDate(new Date());
        imageMetadata.setUpdatedDate(new Date());
        imageMetadata.setSize(newImage.length);
        imageMetadata.setOriginalSize(originalImageBytes.length);

        // Persist the processed image
        persistenceService.storeImage(imageMetadata, newImage, PersistenceService.Location.PROCESSED);
        
        // save the processed image metadata
        metadataService.updateImageMetadata(imageMetadata);
        
        logger.info("Processed original image " + imageMetadata.getFilename()  + " .");
        
        return newImage;	
    }

}