package com.easysoft.imageserver.service;

import com.easysoft.imageserver.ImageFolder;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.ImageMetadataResults;

import java.util.List;

/**
 * Deals with image metadata, like image information and interacting with
 * virtual folders.
 *
 *
 * @version $Revision: 1.4 $
 */

public interface MetadataService {

	/**
	 * Gets the image metadata. Results are cached in a cache
	 * named <code>"metadata"</code>.
	 */
	public ImageMetadata findImageMetadata(String name) throws Exception;

	/**
	 * Gets all the image metadata object in the system that have not been
	 * processed yet. The results are not cached. Care should be taken when
	 * processing these images - because a different node might be trying to
	 * process these images as well. Using
	 * {@link #obtainImageMetadataProcessingLock(ImageMetadata)} and
	 * {@link #rollbackImageMetadataProcessingLock(ImageMetadata)} would help in
	 * ensuring that images are processed properly.
	 */
	public List<ImageMetadata> findAllUnprocessedImageMetadata() throws Exception;

    /**
     * Finds all of the image metadata objects in the system that have been flagged for
     * re-processing.  The results are not cached.  Care should be taken when
     * processing these images - because a different node might be trying to
     * process these images as well. Using
     * {@link #obtainImageMetadataProcessingLock(ImageMetadata)} and
     * {@link #rollbackImageMetadataProcessingLock(ImageMetadata)} would help in
     * ensuring that images are processed properly.
     *
     * @return List of metadata objects that need their images reprocessed
     * @throws Exception An error occurred retrieving the list of metadata objects to re-process
     */
    public List<ImageMetadata> findReprocessedImageMetadata() throws Exception;

	/**
	 * Locks the given metadata so it can be processed - we only want one thread
	 * or even one node to process an image at a time. After processing, one
	 * should either mark the image as "processed"
	 * {@link ImageMetadata#setProcessed(boolean)} and then saving it
	 * {@link MetadataService#saveImageMetadata(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.ImageFolder)} or
	 * rollback the lock by calling
	 * {@link MetadataService#rollbackImageMetadataProcessingLock(ImageMetadata)}
	 * .
	 *
	 * @param metadata the image we want to acquire the lock for
	 * @return if the lock was acquired properly return <code>true</code>,
	 *         otherwise returns <code>false</code>
	 */
	public boolean obtainImageMetadataProcessingLock(ImageMetadata metadata) throws Exception;


	/**
	 * Gracefully releases the lock on the metadata so another process can access the
	 * record.  This is typically done after obtaining a lock and realizing that you cannot
	 * access/update the metadata and want to allow another node to update the record.
	 *
	 * If the record is not locked and this method is called, this method will still return
	 * true to report that the record is no longer locked, even if it did not modify its state.
	 *
	 * @param metadata the metadata we want to release the lock for
	 * @return True if the lock no longer exists.  False otherwise
	 * @throws Exception Failed up update the metadata record to release the record
	 */
	public boolean releaseImageMetadataProcessingLock(ImageMetadata metadata) throws Exception;

	public boolean updateStatusFlag( String name, String statusCode ) throws Exception;
	
	/**
	 * Rolls back the lock that was placed during
	 * {@link #obtainImageMetadataProcessingLock(ImageMetadata)} by marking the
	 * image metadata as not processed.
	 *
	 * @param metadata the image we want to roll-back the lock for
	 */
	public void rollbackImageMetadataProcessingLock(ImageMetadata metadata) throws Exception;

	/**
	 * Saves the initial image metadata in the database and associates it with the provided image folder..
	 * All attributes provided in the ImageMetadata object will be persisted, including nulls and unset values.  If
	 * no dimensions (regular or zoom) are specified, null will be stored as the dimension data for the specified image.
	 *
	 * @param imageMetadata Populated Imagemetadata object to be persisted
	 * @param imageFolder The folder that this image exists within
	 * @throws Exception An exception can occur
	 */
	public void saveImageMetadata(ImageMetadata imageMetadata, ImageFolder imageFolder) throws Exception;

	/**
	 * Updates the image metadata in the database.  All attributes provided in the ImageMetadata object will
	 * be persisted, including nulls and unset values.  If no dimensions (regular or zoom) are specified, null will
	 * be stored as the dimension data for the specified image.
	 *
	 * @param imageMetadata Populated Imagemetadata object to be persisted
	 * @throws Exception An exception can occur
	 */
	public void updateImageMetadata(ImageMetadata imageMetadata) throws Exception;

	/**
	 * Gets the folder at the given path. Paths are *NIX style with "/" being the
	 * root.
	 * 
	 * @param path the full path for the folder that we need to lookup.
	 */
	public ImageFolder findImageFolder(String path) throws Exception;

	/**
	 * Creates a folder in the given parent.
	 *
	 * @param parent the parent folder where the new folder will be created.
	 *               
	 * @param name   the name of the folder to create, the name must be unique
	 *               within its parent.
	 * @return the newly created folder
	 */
	public ImageFolder createImageFolder (ImageFolder parent,
	                                      String name) throws NameDuplicationException, Exception;

	/**
	 * Creates the folder and all the parent folders in the given path.
	 * 
	 * @param path the path of the folder we want to create
	 * @return the folder we wanted to create
	 * @throws NameDuplicationException if the folder already exists
	 */
	public ImageFolder createImageFolders (String path) throws NameDuplicationException, Exception;

	/**
	 * Finds the child folder for the given parent folder.
	 * 
	 * @param parent the parent folder where we will look for child folder
	 */
	public ImageFolder findImageFolder( ImageFolder parent,
	                                    String name) throws Exception;

	/**
	 * Gets the folder that the image belongs to.
	 * 
	 * @param metadata the metadata for the image we want to lookup the folder
	 *            for
	 */
	public ImageFolder getImageFolder( ImageMetadata metadata ) throws Exception ;

	/**
	 * Gets the child folders for the given parent folder.
	 * 
	 * @param parent the parent folder where we will look for sub-folders
	 * @return a list of {@link ImageFolder} objects at the given path. The list
	 *         will never be <code>null</code> but it might be empty if the
	 *         given folder contains no children.
	 */
	public List<ImageFolder> getImageFolders(ImageFolder parent)
			  throws Exception;

	/**
	 * Gets the paginated {@link ImageMetadata} objects in the given folder.
	 * 
	 * @param parent the parent folder where we will look for images
	 * @param descending if the sort is descending or not
	 * @param sort how to sort the results, possible values are 'date' or
	 *            'name', date being the modification date
	 * @param resultsPerPage how many results to return
	 * @param page which page of the results we need to return, 0 being the
	 *            first page
	 * @return paginated results for the {@link ImageMetadata} lookup in a
	 *         folder.
	 */
	public ImageMetadataResults getImageMetadatas(ImageFolder parent, int page, int resultsPerPage, String sort, boolean descending) throws Exception;

	/**
	 * Determines if the given folder has any image metadata objects in it.
	 * 
	 * @param parent the parent folder where we will look for images
	 */
	public boolean hasImageMetadatas(ImageFolder parent,
	                                 boolean checkChildren) throws Exception;

	/**
	 * Determines if the given folder has any sub-folders in it.
	 * 
	 * @param parent the parent folder we will look for sub-folders in.
	 */
	public boolean hasImageFolders (ImageFolder parent) ;
	
	/**
	 * Deletes the given folder and any sub-folders - granted that there are no
	 * images in them.
	 *
	 * @param folder the folder to delete.
	 */
	public void deleteImageFolder(ImageFolder folder)
			  throws ImageFolderNotEmptyException, Exception;

	/**
	 * Moves the given folder into a new parent folder. The folder name must be
	 * unique in the new parent folder.
	 *
	 * @param folder the folder to move
	 * @param newParent the parent where we want to move the folder to
	 */
	public void moveImageFolder(ImageFolder folder,
	                            ImageFolder newParent) throws NameDuplicationException, Exception;

	/**
	 * Renames the given folder within the folder's current parent folder. The
	 * folder name must still be unique in the parent folder.
	 *
	 * @param folder the folder to rename
	 * @param name the new name to use
	 */
	public void renameImageFolder(ImageFolder folder, String name)
			  throws NameDuplicationException, Exception;

	/**
	 * Renames the image associated with the given {@link ImageMetadata}. The
	 * name must be unique in the entire system.
	 *
	 * @param metadata metadata for the image that needs to be renamed.
	 * @param name     the new name to use for the image
	 */
	public void renameImage(ImageMetadata metadata, String name)
			  throws NameDuplicationException, Exception;

	/**
	 * Moves the image from the folder it is currently in to a new folder.
	 *
	 * @param metadata the metadata for the image we want to move
	 * @param folder the folder where we want to move it to
	 */
	public void moveImage(ImageMetadata metadata, ImageFolder folder)
			  throws Exception;

	/**
	 * Deletes the image from the system.
	 * 
	 * @param metadata the metadata for the image we want to delete
	 * @return <code>true</code> if the metadata was deleted
	 * @throws Exception An exception occurred
	 */
	public boolean deleteImage(ImageMetadata metadata)
			  throws Exception;

	/**
	 * Checks to see if the specified image name already exists in the system
	 * 
	 * @param name the image name that you want to check
	 * @return <code>true</code> if the image name already exists in the system
	 */
	public boolean imageExists(String name);

	/**
	 * Creates a unique name for the specified filename, preserving the input
	 * file's extension
	 * 
	 * @param filename The filename that we're creating a unique filename for
	 * @return A unique name with the same file extension as the file passed in.
	 */
	public String generateUniqueName(String filename);
}