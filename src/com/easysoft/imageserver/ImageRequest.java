package com.easysoft.imageserver;

import org.springframework.beans.factory.annotation.Autowired;

import java.io.Serializable;

import com.easysoft.imageserver.web.SupportedImageFormats;

/**
 * Represents a request to get an image of some kind.
 * 
 *
 * @version $Revision: 1.3 $
 */

public abstract class ImageRequest implements Serializable
{
	private static final long serialVersionUID = 4274497229694323280L;

	private String imageFormat = null ;
	public String getImageFormat() {
		return imageFormat;
	}

	private String notfound;
	public String getNotfound() {
		return notfound;
	}

	public ImageRequest(String name, String notFound, String imageFormat, Integer quality) {
		this.imageFormat = imageFormat ;
		this.name = name;
		this.notfound = notFound;
		this.quality = quality;
	}
	
	public ImageRequest(String name, String notFound, String imageFormat, Integer quality, boolean processNow) {
		this.imageFormat = imageFormat ;
		this.name = name;
		this.notfound = notFound;
		this.quality = quality;
		this.processNow = processNow;
	}

	private String name ;
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	private Integer quality;

	/**
	 * @return The quality of the image that is being requested.  100 is no compression, 0 is maximum compression.
	 * Default is 92 if not specified in as "defaultImageQuality" property in the supportedImageFormats node.
	 */
	public Integer getQuality() {
		return quality;
	}

	/**
	 * @param quality of the image that is being requested.  100 is no compression/maximum quality, 0 is maximum compression.  Default is 80.
	 */
	public void setQuality(Integer quality) {
		this.quality = quality;
	}
	
	private boolean processNow;

	public boolean isProcessNow() {
		return processNow;
	}

	public void setProcessNow(boolean processNow) {
		this.processNow = processNow;
	}

	/**
	 * Equals method used for cache key comparison.  Must be implemented for caching.
	 * @param obj Object to compare to
	 * @return True if the objects are the same, false otherwise
	 * @see Object#equals(Object)
	 */
	abstract public boolean equals(Object obj);

	/**
	 * Hash method to uniquely identify this OperationRequest.  Must be implemented for caching.
	 * @return a hashcode value for this object
	 * @see Object#hashCode()
	 */
	abstract public int hashCode();

	/**
	 * @return a String representation of this request.
	 * @see Object#toString()
	 */
	abstract public String toString();
}
