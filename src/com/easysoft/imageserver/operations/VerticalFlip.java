package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;

/**
 * Represents the vertical flip operation.
 *
 *
 * @version $Revision: 1.2 $
 * @see <a href="http://www.imagemagick.org/Usage/warping/#flip">ImageMagick Flip</a>
 */

public class VerticalFlip extends Operation {

	private static final long serialVersionUID = -4328748730882576058L;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		return new String[] { "-flip" };
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		// do nothing
	}
}
