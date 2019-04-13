package com.easysoft.ext.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import com.easysoft.imageserver.operations.Operation;

/**
 * Converts an image to a Black and White Representation of the image.
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: Apr 30, 2010 1:52:38 PM
 *
 *
 * @version $Revision: 1.1 $
 * @see <a href="http://www.imagemagick.org/Usage/color/#grayscale">ImageMagick Converting Color to Gray-Scale</a>
 */
public class RedeyeReduce extends Operation{

	private static final long serialVersionUID = -102365467855938256L;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		//do nothing
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		return new String[] {"-r" };
	}

}
