package com.easysoft.imageserver.operations;

import org.springframework.beans.factory.annotation.Autowired;

import com.easysoft.imageserver.executors.OperationExecutor.Context;
import com.easysoft.imageserver.misc.BackgroundColorSupport;

/**
 * Base class for operations that need to specify a background color.
 *
 *
 * @version $Revision: 1.2 $
 */

public abstract class BackgroundColorOperationSupport extends Operation {

	private static final long serialVersionUID = 6950067546293571090L;

	@Autowired
	private BackgroundColorSupport backgroundColorSupport;

	/**
	 * Returns the background color value to use in the
	 * {@link #getCommandParams(Context, com.easysoft.imageserver.Image)} given a
	 * color value passed in. If the passed in color is omitted, 'transparent'
	 * is assumed if the image is PNG or 'white' is assumed otherwise. The
	 * passed in value can either be 'transparent', a hex RGB color value
	 * (#RRGGBB), or a color name as specified by <a
	 * href="http://www.imagemagick.org/script/color.php"
	 * >http://www.imagemagick.org/script/color.php</a>
	 * 
	 * @param context the context in which we are manipulating the image
	 * @param backgroundColorInitParam the passed in color value captured during
	 *            initialization of the operation
	 * @return a fixed color value ready to used
	 */
	public String getBackgroundColorValue (Context context, String backgroundColorInitParam) {
		return backgroundColorSupport.getBackgroundColorValue(context.getManipulationRequest().getImageFormat(), backgroundColorInitParam);
	}
}
