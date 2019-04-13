package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import org.apache.commons.lang.StringUtils;

/**
 * Image rotation operation that rotates the image clock-wise the number of
 * degrees specified as a init parameter. Negative degrees are supported and
 * will rotate the images counter-clock-wise. A background color can also be
 * specified in the init params if the image is not rotated to a right angle.
 * 
 *
 * @version $Revision: 1.2 $
 * @see <a
 *      href="http://www.imagemagick.org/Usage/warping/#rect_rotates">ImageMagick
 *      Rectangular Rotates</a>
 * @see <a href="http://www.imagemagick.org/Usage/warping/#rotate">ImageMagick
 *      Rotating Images</a>
 */

public class Rotate extends BackgroundColorOperationSupport {
	
	private static final long serialVersionUID = -6398997302433531218L;

	private int degrees = 0;
	private String backgroundColor ;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {

		if (degrees != 0) {
			String bgColor = getBackgroundColorValue(context, backgroundColor) ;
			return new String[] {"-background", bgColor, "-rotate", String.valueOf(degrees) } ;
		}
		
		return new String[] { } ;
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		
		String[] parts = StringUtils.split (params, ",") ;
		
		this.degrees = Integer.parseInt(parts[0]) % 360;
		if (parts.length > 1)
			backgroundColor = parts[1] ;
	}
}
