package com.easysoft.imageserver.misc;

import org.apache.commons.lang.StringUtils;

import java.util.Map;
import java.util.HashMap;
import java.io.Serializable;

/**
 * Support class to provide centralized decision making regarding background color selection and application
 * for various image formats.  For example, PNGs support transparency as a background, while JPGs required a
 * specific background color to be specified for conversion from transparent pixels to non-transparent pixels.
 * This class provides consistent mechanisms to 'ask' the engine which color should be used for a particular
 * image format without requiring the caller to implement the various rules per image format type.
 * <p/>
 * Package: com.easysoft.imageserver.misc
 * Created Date: Oct 12, 2010 9:10:09 AM
 *
 *
 * @version $Revision: 1.2 $
 * @see
 */
public class BackgroundColorSupport implements Serializable {

	private Map backgroundColorDefaults = new HashMap();

	public Map getBackgroundColorDefaults() {
		return backgroundColorDefaults;
	}

	public void setBackgroundColorDefaults(Map imageDefaults) {
		this.backgroundColorDefaults = imageDefaults;
	}

	/**
	 * Returns the background color value to use in the
	 * color value passed in. If the passed in color is omitted, 'transparent'
	 * is assumed if the image is PNG or 'white' is assumed otherwise. The
	 * passed in value can either be 'transparent', a hex RGB color value
	 * (#RRGGBB), or a color name as specified by <a
	 * href="http://www.imagemagick.org/script/color.php"
	 * >http://www.imagemagick.org/script/color.php</a>
	 *
	 * @param imageFormat              the format of the image to retrieve the background for
	 * @param backgroundColorInitParam the passed in color value captured during
	 *                                 initialization of the operation
	 * @return a fixed color value ready to used
	 */
	public String getBackgroundColorValue(String imageFormat, String backgroundColorInitParam) {
		String bgcolor = backgroundColorInitParam;

		// defaulting to 'transparent' if PNG, otherwise to 'white'
		if (StringUtils.isEmpty(bgcolor)) {
			if (getBackgroundColorDefaults().containsKey(imageFormat))
				bgcolor = (String) getBackgroundColorDefaults().get(imageFormat);
			else
				bgcolor = (String) getBackgroundColorDefaults().get("default");
		}

		// dbl quoting a hex background color value
		if (bgcolor.length() == 7 && bgcolor.startsWith("#"))
			bgcolor = "\"" + bgcolor + "\"";

		return bgcolor;
	}

	public String getDefaultBackgroundColor(String imageFormat) {
		return getBackgroundColorValue(imageFormat, null);
	}


}
