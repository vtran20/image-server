package com.easysoft.imageserver.service;

import com.easysoft.imageserver.ImageFilename;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.ImageFolder;

/**
 * Service that is responsible for pre-processing images that are new to the
 * system. All new images need to be "processed" once so they are ready to be
 * served. Uses {@link MetadataService} and {@link PersistenceService} to
 * persist/lookup the matadata and the image data in the system.
 *
 *
 * @version $Revision: 1.3 $
 */

public interface PreprocessingService {

    /**
     * Processes any images that were marked for processing later with the
     * {@link PreprocessingService#processLater(com.easysoft.imageserver.ImageFilename, com.easysoft.imageserver.ImageFolder, byte[], String, boolean, String)}
     * . This method needs to be thread safe and also be able to function
     * properly running concurrently on two different nodes.
     */
    public void processAllUnprocessed() throws Exception;

    /**
     * Persists the data for an image that is new to the system and processes it
     * immediately so it is ready to be served.
     *
     * @param imageFilename    object that helps with determining what to name the
     *                         image
     * @param imageFolder      The VFS folder to associate the image with
     * @param bytes            the bytes for the image
     * @param originalFilename the original filename that the user specified   @return image metadata that is saved in the system with all the
     *                         information obtained during processing of the image and marked as
     * @param imagesPathOverride   Explicit declaration of what the path should be for the processed image on the storage filesystem
     * @param resizeWidth      Width of image which will be resize before store into Processed folder
     */
    public ImageMetadata processImmediately(ImageFilename imageFilename, ImageFolder imageFolder, byte[] bytes, String originalFilename, boolean overwrite, boolean skipOptimization, String imagesPathOverride, String resizeWidth) throws Exception;

    /**
     * Persists the data for an image that is new to the system but does not
     * processes it immediately. Such an image needs to be processed at a later
     * time using {@link PreprocessingService#processAllUnprocessed()} so that
     * they can be served properly.
     *
     * @param imageFilename    object that helps with determining what to name the
     *                         image
     * @param imageFolder      The VFS folder to associate the image with
     * @param bytes            the bytes for the image
     * @param originalFilename the original filename that the user specified
     * @param overwrite        True to overwrite an existing image, false to only store new images
     * @param imagesPathOverride   Explicit declaration of what the path should be for the processed image on the storage filesystem
     * @return image metadata that is saved in the system with the minimal set
     *         of information and marked as "not processed"
     */
    public ImageMetadata processLater(ImageFilename imageFilename, ImageFolder imageFolder, byte[] bytes, String originalFilename, boolean overwrite, String imagesPathOverride) throws Exception;

    /**
     * Reprocess all images that are marked for reprocessing (PROCESSED_FLAG = R) from their original images to
     * the processed directory, overwriting any previous version that existed.
     * @throws Exception Critical exception has occurred.
     */
    void reprocessAllFlagged() throws Exception;
    
    /**
     * This will process an image immediately that already has an original image stored.
     * @param imageMetadata
     * @param originalImageBytes
     * @return
     * @throws Exception
     */
    public byte[] processOriginalImage(ImageMetadata imageMetadata, byte[] originalImageBytes) throws Exception;
}
