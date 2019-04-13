package com.easysoft.imageserver.web;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * Represents an object that is configured with supported image formats and
 * their mime-type mappings. It also knows about the default image format.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class SupportedImageFormats {

	/**
	 * A map of formats, where the keys are formats and values are mime-types
	 */
	private Map<String, String> formats ;

	/**
	 * The default image quality to render output images in
	 */
	private int defaultImageQuality = 92;  // 92 is the Image Magik default quality setting

	public void setFormats(Map<String, String> types) {
		this.formats = types;
	}

	/**
	 * Gets the mime-type for the given key - the output is suitable for setting
	 * {@link HttpServletResponse#setContentType(String)}
	 */
	public String getMimeType (String format) {
		return formats.get (format) ;
	}

	/**
	 * Determines if the given format is supported
	 */
	public boolean isSupported (String format) {
		return formats.containsKey (format) ;
	}
	
	private String defaultImageFormat ;
	public void setDefaultImageFormat(String defaultFromat) {
		this.defaultImageFormat = defaultFromat;
	}

	/**
	 * Gets the default image type
	 */
	public String getDefaultImageFormat() {
		return defaultImageFormat;
	}

	/**
	 * @return The quality that output images are rendered in as a percentage of the original
	 */
	public int getDefaultImageQuality() {
		return defaultImageQuality;
	}

	/**
	 * Set the default image quality for output images as a percentage of the original
	 * @param defaultImageQuality
	 */
	public void setDefaultImageQuality(int defaultImageQuality) {
		this.defaultImageQuality = defaultImageQuality % 100;
	}


}
