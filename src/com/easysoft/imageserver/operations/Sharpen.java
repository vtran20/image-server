package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import org.apache.commons.lang.StringUtils;

/**
 * Sharpen images using sharpening algorithm.  The specified parameters dictatates the radius to include in the
 * sharpening operation.  The useful ranges are between 0.1 and 3.0.  The default is 1.0 (approximate 1 pixel).
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: Apr 30, 2010 2:38:37 PM
 *
 *
 * @version $Revision: 1.2 $
 * @see <a href="http://www.imagemagick.org/Usage/blur/#sharpen">ImageMagick Sharpen</a>
 */

public class Sharpen extends Operation {
	
	private static final long serialVersionUID = 3139630335123393852L;

	private double radius = 1.0;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		if (StringUtils.isNumeric(params)) {
			radius = Double.parseDouble(params);
			if (radius < 0.0 || radius > 3.0) {
				radius = 1.0;
			}
		}
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		return new String[]{"-sharpen", "0x" + radius};
	}
}
