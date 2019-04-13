package com.easysoft.imageserver.web;

import java.io.FileInputStream;
import java.sql.Time;
import java.util.Calendar;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.ImageRequest;
import com.easysoft.imageserver.service.MetadataService;

/**
 * An abstract class that can be extended in-line (not required) to serve an
 * image managed by the image server. The image is cached before being served.
 * {@link ImageMetadata#getUpdatedDate()} is used to keep the image cache up to
 * date, determine if the image needs to be served, and set appropriate HTTP
 * headers.
 *
 *
 * @version $Revision: 1.4 $
 */

public abstract class ImagesControllerExecutor {
	
	private boolean cachingDisabled ;
	
	public ImagesControllerExecutor () {
		this (false) ;
	}
	
	public ImagesControllerExecutor (boolean cachingDisabled) {
		this.cachingDisabled = cachingDisabled ;
	}

	public boolean isCachingDisabled() {
		return this.cachingDisabled;
	}
	
	private static Logger logger = Logger.getLogger(ImagesControllerExecutor.class);

	/**
	 * Gets the object that represents what operations we need to perform on the
	 * image.
	 */
	public abstract ImageRequest getImageRequest();

	/**
	 * Gets the image given the metadata and the operations request. This method
	 * will only be called if the image is not in the cache or if the HTTP
	 * headers indicate that a more updated version of the image is needed.
	 */
	public abstract Image getImage(ImageMetadata metadata, ImageRequest opRequest) throws Exception;

	/**
	 * Determines if the operation request is valid.
	 */
	public abstract boolean isOperationsRequestValid(ImageMetadata metadata, ImageRequest opRequest);


	/**
	 * Executes the executor. After this method is called there is no need to
	 * write anything to the servlet response or forward to any other resource.
	 */
	public void execute (ImagesController controller, HttpServletRequest req, HttpServletResponse res) throws Exception {
		long time = System.currentTimeMillis();
		boolean fromCache = false;
		long streamingTime = 0;

		MetadataService metadataService = controller.getMetadataService() ;

		ImageRequest imageRequest = getImageRequest();
		ImageMetadata metadata = metadataService.findImageMetadata(imageRequest.getName());

		if (metadata == null || !metadata.isProcessed()) {

			// Attempt to load up the not found image, if specified
			String notfound = imageRequest.getNotfound() ;
			if (!StringUtils.isEmpty(notfound))
				metadata = metadataService.findImageMetadata (notfound);
			
			if (metadata != null) {
				logger.info("Name: " + imageRequest.getName() + ", Not found. Modifying Operation Request to serve '" + notfound + "'.");
				// Update the request to be for the notfound image rather than the original
				imageRequest.setName(metadata.getName());
			}
		}

		// if we don't know anything about this image or the request is invalid, let them know
		if (metadata == null || !isOperationsRequestValid(metadata, imageRequest)) {
			// if there is no data, return a 404 
			res.setStatus(HttpServletResponse.SC_NOT_FOUND);
			logger.info("Name: " + imageRequest.getName() + ", Not Found");
		} else {
			long modifiedSince = req.getDateHeader("If-Modified-Since");
			if (modifiedSince >= metadata.getUpdatedDate().getTime()) {
				// we have not modified it from the version that the client
				// already has so send 304
				res.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
				fromCache = true;
				logger.trace("Name: " + metadata.getName() + ", Not Modified");
			} else {

				Image image = null;
				Cache imagesCache = null ;

				// check in the image cache first
				if (!isCachingDisabled() && ( metadata.isProcessed() || !imageRequest.isProcessNow())) {
					CacheManager cacheManager = controller.getCacheManager() ;
					imagesCache = cacheManager.getCache("images");
					Element cacheElement = imagesCache.get(imageRequest);
	
					if (cacheElement != null) {
						// getting data out of cache
						image = (Image) cacheElement.getObjectValue();
	
						// if the data in the cache is older than the metadata we just got (for this request) 
						if (image.getMetadata().getUpdatedDate().before(metadata.getUpdatedDate())) {
							// invalidate the cache entry
							imagesCache.remove(imageRequest);
							image = null;
							logger.trace("Name: " + metadata.getName() + ", Invalidated out of cache.");
						} else {
							fromCache = true;
							if (logger.isTraceEnabled()) {
								logger.trace("Name: " + metadata.getName() + ", Got image out of cache.");
							}
						}
					}
				}

				// if its not in cache (or it was invalidated), get the scaled data
				if (image == null) {
					image = getImage(metadata, imageRequest);

					// put the data in cache
					if (image != null && !isCachingDisabled()) {
						if (imagesCache == null) {
							CacheManager cacheManager = controller.getCacheManager() ;
							imagesCache = cacheManager.getCache("images");
						}
						Element cacheElement = new Element(imageRequest, image);
						imagesCache.put(cacheElement);

						logger.trace("Name: " + metadata.getName() + ", Adding image to cache.");
					}
				}

				if (image != null) {
					// setting HTTP headers
					streamingTime = System.currentTimeMillis();
					res.setContentType (controller.getSupportedImageFormats().getMimeType (imageRequest.getImageFormat()));
					res.setDateHeader("Last-Modified", metadata.getUpdatedDate().getTime());
                    Calendar cal = Calendar.getInstance();
                    long now = cal.getTimeInMillis();
                    cal.add(Calendar.YEAR, 1);
                    long expires = cal.getTimeInMillis();
                    res.setDateHeader("Date", now);
                    res.setDateHeader("Expires", expires);
                    res.setHeader("Cache-Control", "public, max-age=315360000, post-check=315360000, pre-check=315360000");

                    // writing the actual image data
					if (image.isFileBased()) {
						FileInputStream inputStream = new FileInputStream (image.getFileOnDisk()) ;
						IOUtils.copy (inputStream, res.getOutputStream()) ;
						IOUtils.closeQuietly(inputStream);
					} else {
						res.setContentLength(image.getData().length);
						logger.trace("Manipulated image byte length: " + image.getData().length);
						IOUtils.write(image.getData(), res.getOutputStream());
					}

					streamingTime = System.currentTimeMillis() - streamingTime;
				} else {
					// for some reason, we still couldn't get any data
					// perhaps the request parameters weren't valid - it could happen
					res.setStatus(HttpServletResponse.SC_NOT_FOUND);
					logger.info("Name: " + imageRequest.getName() + ", Not Found");
				}
			}
		}
		long flushTime = System.currentTimeMillis();
		res.flushBuffer();
		streamingTime = (System.currentTimeMillis() - flushTime) + streamingTime;
		logger.info("Name:'" + imageRequest.getName() + "', Operations:" + imageRequest + ", Cached: " + fromCache + ", Streaming Time: " + streamingTime + ", Total Time:" + (System.currentTimeMillis() - time));
	}
}
