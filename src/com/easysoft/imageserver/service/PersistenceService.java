package com.easysoft.imageserver.service;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ImageMetadata;

/**
 * Interface that is used to retrieve actual image data.
 *
 *
 * @version $Revision: 1.2 $
 */

public interface PersistenceService {

	/**
	 * Returns the processed binary image and its associated meta-information within an {@link Image} object or
	 * <code>null</code> if the image cannot be found.  This method is a shortcut for
	 * {@link #findImage(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.service.PersistenceService.Location)}
	 * passing in the PROCESSED location.
	 *
	 * @param imageMetadata Metadata that describes the image to retrieve from persistent storage
	 * @return Image object loaded from the persistent storage
	 * @throws Exception An exception can occur
	 */
	public abstract Image findImage(final ImageMetadata imageMetadata) throws Exception;

	/**
	 * Returns the processed binary image and its associated meta-information within an {@link Image} object or
	 * <code>null</code> if the image cannot be found.
	 *
	 * @param imageMetadata Metadata that describes the image to retrieve from persistent storage
	 * @param location      The persistence location to retrive the image from
	 * @return Image object loaded from the persistent storage
	 * @throws Exception An exception can occur
	 */
	public Image findImage(final ImageMetadata imageMetadata, Location location) throws Exception;


	/**
	 * Gets the contents of the given images as bytes or <code>null</code>.*
	 *
	 * @param imageMetadata Metadata that describes the image to retrieve from persistent storage
	 * @param location      The persistence location to retrive the image from
	 * @return byte array that contains the image itself
	 * @throws Exception An exception can occur
	 */
	public abstract byte[] findImageData(ImageMetadata imageMetadata, Location location) throws Exception;

	/**
	 * @param imageMetadata Metadata that describes the image to store to persistent storage
	 * @param image         The binary data representing the image
	 * @param location      The persistence location to store the image to
	 * @throws Exception An Exception can occur
	 */
	public abstract void storeImage(ImageMetadata imageMetadata, byte[] image, Location location) throws Exception;
	/**
	 * @param imageMetadata Metadata that describes the image to store to persistent storage
	 * @param image         The binary data representing the image
	 * @param location      The persistence location to store the image to
	 * @param resizeWidth   Resize to resizeWidth if the original image is larger than resizeWidth
	 * @throws Exception An Exception can occur
	 */
	public abstract void storeImage(ImageMetadata imageMetadata, byte[] image, Location location, String resizeWidth) throws Exception;

	/**
	 * Removes all references to the image specified by the provided ImageMetadata object from the
	 * persistence mechanism.
	 *
	 * @param imageMetadata Populated metadata object specifying the image details to permantently remove from the
	 *                      persistence mechanism
	 * @return True if an image is removed, false if no images were removed.
	 * @throws Exception An exception can occur
	 */
	public boolean removeImage(ImageMetadata imageMetadata) throws Exception;

	/**
	 * Removes the specified image from the specified location within the persistant storage.
	 *
	 * @param imageMetadata Metadata that describes the image to remove from persistent storage
	 * @param location      The persistence storage location to remove the image from
	 * @return True if the image was removed.  False if the image was not removed or not found.
	 * @throws Exception An exception can occur
	 */
	public boolean removeImage(ImageMetadata imageMetadata, Location location) throws Exception;


	public enum Location {
		UPLOAD, PROCESSED, ORIGINAL
	}

	/**
	 * Renames the image records specified by the provided ImageMetadata object to the <code>toName</code>
	 * within the persistence mechanism.
	 *
	 * @param imageMetadata The metadata of the image to rename
	 * @param toImageName   the name that the existing file should be renamed to.  @return True if the rename occurs, false otherwise.
	 * @return True if the image was successfully renamed
	 * @throws Exception An exception can occur
	 */
	public boolean renameImage(ImageMetadata imageMetadata, String toImageName) throws Exception;

}