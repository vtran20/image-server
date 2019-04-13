package com.easysoft.imageserver.service;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ImageMetadata;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.NotImplementedException;
import org.jets3t.service.S3Service;
import org.jets3t.service.model.S3Bucket;
import org.jets3t.service.model.S3Object;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Gets the images stored on Amazon S3.
 *
 *
 * @version $Revision: 1.2 $
 */

public class S3PersistenceService implements PersistenceService
{
	@Autowired
	private S3Service service ;
	
	@Autowired
	private S3Bucket bucket ;
	
	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#findImage(com.easysoft.imageserver.ImageMetadata)
	 */
	public Image findImage (ImageMetadata metadata) throws Exception
	{
		S3Object s3Object = service.getObject (bucket, metadata.getName()) ;
		if (s3Object != null)
			return new Image (metadata, IOUtils.toByteArray (s3Object.getDataInputStream())) ;
		
		return null;
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#findImage(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public Image findImage(ImageMetadata imageMetadata, Location location) throws Exception {
		throw new NotImplementedException("This method has not been implemented for S3 storage.");
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#findImageData(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public byte[] findImageData(ImageMetadata imageMetadata, Location location) throws Exception {
		throw new NotImplementedException("This method has not been implemented for S3 storage.");
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#storeImage(com.easysoft.imageserver.ImageMetadata, byte[], com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public void storeImage(ImageMetadata imageMetadata, byte[] image, Location location) throws Exception {
		throw new NotImplementedException("This method has not been implemented for S3 storage.");
	}
	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#storeImage(com.easysoft.imageserver.ImageMetadata, byte[], com.easysoft.imageserver.service.PersistenceService.Location, String)
	 */
	public void storeImage(ImageMetadata imageMetadata, byte[] image, Location location, String resizeWidth) throws Exception {
		throw new NotImplementedException("This method has not been implemented for S3 storage.");
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#removeImage(com.easysoft.imageserver.ImageMetadata)
	 */
	public boolean removeImage(ImageMetadata imageMetadata) throws Exception {
		throw new NotImplementedException("This method has not been implemented for S3 storage.");
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#removeImage(com.easysoft.imageserver.ImageMetadata, com.easysoft.imageserver.service.PersistenceService.Location)
	 */
	public boolean removeImage(ImageMetadata imageMetadata, Location location) throws Exception {
		throw new NotImplementedException("This method has not been implemented for S3 storage.");
	}

	/**
	 * @see com.easysoft.imageserver.service.PersistenceService#renameImage(com.easysoft.imageserver.ImageMetadata, java.lang.String)
	 */
	public boolean renameImage(ImageMetadata imageMetadata, String toImageName) throws Exception {
		throw new NotImplementedException("This method has not been implemented for S3 storage.");
	}

}
