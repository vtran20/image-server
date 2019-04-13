package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import org.apache.commons.lang.StringUtils;

/**
 * Increases the saturation of an image by the % value provided as a parameter.  If no parameter is passed, the
 * image remains unchanged.  A value of 100 represents 100% the current saturation, which means that no change
 * will occur in the saturation of the image.  To increase saturation, use values greater than 100.  To decrease
 * saturation, use values less than 100.
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: Apr 30, 2010 2:54:42 PM
 *
 *
 * @version $Revision: 1.2 $
 * @see <a href="http://www.imagemagick.org/Usage/color/#modulate">ImageMagick Modulate</a>
 */

public class Saturation extends Operation {

	private static final long serialVersionUID = -5219525118619985325L;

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
		return new String[]{"-modulate", "100," + percentIncrease + ",100"};
	}
}
