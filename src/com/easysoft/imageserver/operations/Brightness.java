package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import org.apache.commons.lang.StringUtils;

/**
 * Increases the brightness of an image by the % value provided as a parameter.  If no parameters are passed, the
 * image remains unchanged.  A value of 100 represents 100% of the current brightness, which means that no change
 * will occur in the brightness of the image.  To increase brightness, use values greater than 100.  To decrease
 * brightness, use values less than 100.
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: Apr 30, 2010 2:48:19 PM
 *
 *
 * @version $Revision: 1.2 $
 * @see
 * @see <a href="http://www.imagemagick.org/Usage/color/#modulate">ImageMagick Modulate</a>
 */

public class Brightness extends Operation {

	private static final long serialVersionUID = -6081872565836233460L;

	private int percentIncrease = 100;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		if (StringUtils.isNumeric(params)) {
			try {
				percentIncrease = Integer.parseInt(params);
			} catch (Exception e) {
				// ignore and use the default
			}
		}
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		return new String[]{"-modulate", percentIncrease + ",100,100"};
	}
}
