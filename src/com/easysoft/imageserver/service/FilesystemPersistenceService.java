package com.easysoft.imageserver.service;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ImageFilename;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.misc.ImagePathResolver;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.*;

/**
 * Gets/saves the images from the local file-system.
 *
 *
 * @version $Revision: 1.3 $
 */

public class FilesystemPersistenceService implements PersistenceService {
	private static final Logger logger = Logger.getLogger(FilesystemPersistenceService.class);

    @Autowired
    private ImagingService imagingService;

    @Autowired
    ImagePathResolver imagePathResolver;

	/**
	 * Path on file-system where the processed images will be kept.
	 */
	private String processedImagesPath;

	public void setProcessedImagesPath(String processedImagesPath) {
		this.processedImagesPath = processedImagesPath;
	}

	/**
	 * Path on file-system where the uploaded images will be kept.
	 */
	private String uploadedImagesPath;

	public void setUploadedImagesPath(String uploadedImagesPath) {
		this.uploadedImagesPath = uploadedImagesPath;
	}

	/**
	 * Path on the file-system where original images will be stored.
	 */
	private String originalImagesPath;

	public void setOriginalImagesPath(String originalImagesPath) {
		this.originalImagesPath = originalImagesPath;
	}

	public String getOriginalImagesPath() {
		return originalImagesPath;
	}


	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#findImage(com.easysoft.imageserver.ImageMetadata)
	 */
	public Image findImage(final ImageMetadata imageMetadata) throws Exception {
		return findImage(imageMetadata, Location.PROCESSED);
	}

	/**
	 * @see PersistenceService#findImage(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public Image findImage(final ImageMetadata imageMetadata, Location location) throws Exception {
		long startTime = System.currentTimeMillis();
        String filesystemPath;
		File file = null;
		switch (location) {
			case PROCESSED:
                filesystemPath = imagePathResolver.getImagePath(imageMetadata, processedImagesPath);
				file = new File(filesystemPath, imageMetadata.getFilename());
				break;
			case UPLOAD:
				file = new File(uploadedImagesPath, imageMetadata.getFilename());
				break;
			case ORIGINAL:
				String originalFilename = getOriginalFilenameOnDisk(imageMetadata);
				// Only use the subdirectory path, as we want to use the configured original directory and not use the override path
                filesystemPath = originalImagesPath + File.separator + imagePathResolver.getImageSubdirectoryPath(imageMetadata, originalImagesPath);
                file = new File(filesystemPath, originalFilename);
				break;
		}
		Image image = new Image(imageMetadata, file);
		logger.trace("Image file creation time: " + (System.currentTimeMillis() - startTime));
		return image;
	}


	/**
	 * @see PersistenceService#findImageData(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public byte[] findImageData(ImageMetadata imageMetadata, Location location) throws Exception {
		switch (location) {
			case PROCESSED:
				//TODO: Implement for Processed images - MJM 10/1/2010
				break;

			case UPLOAD:
				return findUploadedImage(imageMetadata.getFilename());

			case ORIGINAL:
				return findOriginalImage(imageMetadata);

			default:
				break;
		}
		return new byte[0];
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#storeImage(com.easysoft.imageserver.ImageMetadata, byte[], com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public void storeImage(ImageMetadata imageMetadata, byte[] image, Location location) throws Exception {
		String filesystemPath;
        switch (location) {
            case PROCESSED:
                filesystemPath = imagePathResolver.getImagePath(imageMetadata, processedImagesPath);
                writeToDisk(imageMetadata.getFilename(), filesystemPath, image);
                break;
            case UPLOAD:
                storeUploadedImage(imageMetadata.getFilename(), image);
                break;
            case ORIGINAL:
                filesystemPath = imagePathResolver.getImagePath(imageMetadata, originalImagesPath);
                writeToDisk(imageMetadata.getFilename(), filesystemPath, image);
                break;
            default:
                break;
        }
	}
	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#storeImage(com.easysoft.imageserver.ImageMetadata, byte[], com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public void storeImage(ImageMetadata imageMetadata, byte[] image, Location location, String resizeWidth) throws Exception {
		String filesystemPath;
        switch (location) {
			case PROCESSED:
                filesystemPath = imagePathResolver.getImagePath(imageMetadata, processedImagesPath);
                //if resizeWidth is empty or not a number.
                if (StringUtils.isEmpty(resizeWidth) || !StringUtils.isNumeric(resizeWidth)) {
                    writeToDisk(imageMetadata.getFilename(), filesystemPath, image);
                } else {
                    File file = new File(filesystemPath);
                    if (file.isDirectory() && !file.canWrite()) {
                        file.setWritable(true, false);
                    }
                    imagingService.resizeImageIfWidthLarger(resizeWidth, imagePathResolver.getImagePath(imageMetadata, originalImagesPath)+File.separator+imageMetadata.getFilename(),filesystemPath+File.separator+imageMetadata.getFilename());
                }
				break;
			case UPLOAD:
				storeUploadedImage(imageMetadata.getFilename(), image);
				break;
			case ORIGINAL:
                filesystemPath = imagePathResolver.getImagePath(imageMetadata, originalImagesPath);
				writeToDisk(imageMetadata.getFilename(), filesystemPath, image);
				break;
			default:
				break;
		}
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#removeImage(com.easysoft.imageserver.ImageMetadata)
	 */
	public boolean removeImage(ImageMetadata imageMetadata) throws Exception {
		boolean removed = false;
		if (imageMetadata.isProcessed()) {
			removed = deleteFromDisk(imageMetadata.getFilename(), processedImagesPath+imageMetadata.getSubDirectory());
		} else {
			removed = deleteFromDisk(imageMetadata.getFilename(), uploadedImagesPath);
		}
		String originalFilename = getOriginalFilenameOnDisk(imageMetadata);
		return (removed && deleteFromDisk(originalFilename, originalImagesPath+imageMetadata.getSubDirectory()));
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#removeImage(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public boolean removeImage(ImageMetadata imageMetadata, Location location) throws Exception {
		switch (location) {
			case PROCESSED:
				return deleteFromDisk(imageMetadata.getFilename(), processedImagesPath+imageMetadata.getSubDirectory());
			case UPLOAD:
				return deleteFromDisk(imageMetadata.getFilename(), uploadedImagesPath);
			case ORIGINAL:
				String originalFilename = getOriginalFilenameOnDisk(imageMetadata);
				return deleteFromDisk(originalFilename, originalImagesPath+imageMetadata.getSubDirectory());
		}
		return false;
	}

	/**
	 * Renames the image records specified by the provided ImageMetadata object to the <code>toName</code>
	 * within the persistence mechanism.
	 *
	 * @param imageMetadata Metadata object that describes the image to rename
	 * @param toImageName   the name that the existing file should be renamed to.  @return True if the rename occurs, false otherwise.
	 * @throws Exception An exception can occur
	 */
	public boolean renameImage(ImageMetadata imageMetadata, String toImageName) throws Exception {
		boolean renamedImage = false;
		// Processed image
		File file = new File(processedImagesPath, imageMetadata.getFilename());
		File toFile = new File(processedImagesPath, toImageName);

		// Original image
		File originalFile = new File(originalImagesPath, imageMetadata.getFilename());
		File originalToFile = new File(originalImagesPath, toImageName);

		if (originalFile.exists()) {
			// Rename both the original and the processed image
			if (file.canWrite() && !toFile.exists() && originalFile.canWrite() && !originalToFile.exists()) {
				// Only attempt a rename if the 'to name' is available
				if (originalFile.renameTo(originalToFile)) {
					if (file.renameTo(toFile)) {
						return true;
					} else {
						// Roll back the original file rename
						originalFile.renameTo(new File(originalImagesPath, imageMetadata.getFilename()));
						return false;
					}
				}
			}
		} else {
			// Rename only the processed image
			if (file.canWrite() && !toFile.exists()) {
				// Only attempt a rename if the 'to name' is available
				return file.renameTo(toFile);
			}
		}
		return false;
	}

	private void storeImage(String imageName, byte[] image) throws Exception {
		writeToDisk(imageName, processedImagesPath, image);
	}

	/**
	 * Stores an uploaded image to the uploaded images location.  This is typically a directory established
	 * specifically for uploading files before processing and therefore a different location than that used
	 * by {@link #storeImage(String, byte[])}.
	 *
	 * @param imageName Name of the image to store.
	 * @param image     Byte array of the image data to store
	 * @throws Exception An exception can occur.
	 */
	private void storeUploadedImage(String imageName, byte[] image) throws Exception {
		writeToDisk(imageName, uploadedImagesPath, image);
	}


	private void storeOriginalImage(String imageName, byte[] image) throws Exception {
		writeToDisk(imageName, originalImagesPath, image);
	}


	/**
	 * Retrieves the binary data of an uploaded image file from the configured upload location.  This
	 * method should not be used for images that have been processed, as they will likely no longer
	 * exist in the image upload location.
	 *
	 * @param imageName The name of the image to store
	 * @return binary image data
	 * @throws Exception Failed to read the image from the file system
	 */
	private byte[] findUploadedImage(String imageName) throws Exception {
		byte[] image = readFromDisk(imageName, uploadedImagesPath);
		logger.debug("Read " + imageName + " from " + uploadedImagesPath);
		return image;
	}

	/**
	 * Retrieves the binary data of an original image file from the configured original location.  This
	 * method should be used to retrieve the original image that was uploaded to the image server.
	 *
	 * @param imageMetadata The imageMetadata of the image to find
	 * @return binary image data
	 * @throws Exception Failed to read the image from the file system
	 */
	private byte[] findOriginalImage(ImageMetadata imageMetadata) throws Exception {
        String imageName = getOriginalFilenameOnDisk(imageMetadata);
		byte[] image = readFromDisk(imageName, imagePathResolver.getImagePath(imageMetadata, originalImagesPath));
		logger.debug("Read " + imageName + " from " + originalImagesPath);
		return image;
	}

	/**
	 * Mechanism for writing files to disk optimally
	 */
	protected void writeToDisk(String filename, String path, byte[] file) throws IOException {
        File newfile = new File(path, filename);
        FileOutputStream fos = null;

        try {
            fos = new FileOutputStream(newfile, false);
        } catch (FileNotFoundException e) {
            // Try creating the directories and then try again
            String parentName = newfile.getParent();
            if (parentName != null) {
                File parentDir = new File(parentName);
                if(!parentDir.exists() && parentDir.mkdirs()) {
                    fos = new FileOutputStream(newfile, false);
                } else {
                    throw e;
                }
            } else {
                throw e;
            }

        }
		IOUtils.write(file, fos);
		IOUtils.closeQuietly(fos);
		logger.debug("Wrote " + filename + "[" + file.length + " bytes] to " + path);
	}

	/**
	 * Mechanism for reading files from disk optimally
	 */
	protected byte[] readFromDisk(String filename, String path) throws Exception {

		File file = new File(path, filename);
		if (file.canRead())
		{
			FileInputStream fis = new FileInputStream(file);
			byte[] bytes = IOUtils.toByteArray(fis);
			IOUtils.closeQuietly(fis);
			return bytes;
		} else {
			return new byte[0] ;
		}
	}

	/**
	 * Mechamism for deleteing file from disk optimally
	 */
	protected boolean deleteFromDisk(String imageName, String path) {
		boolean deleted = false;
		try {
			File file = new File(path, imageName);
			if (!file.exists()) {
				return true;
			}
			return deleted = file.delete();
		} finally {
			if (deleted) {
				logger.debug("Removed " + imageName + " from " + path);
			} else {
				logger.warn("Failed to remove " + imageName + " from " + path);
			}
		}
	}

	protected String getOriginalFilenameOnDisk(ImageMetadata imageMetadata) {
		return imageMetadata.getName() + "." + ((new ImageFilename(imageMetadata.getOriginalFilename())).getExtension());	
	}


}