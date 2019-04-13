package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.executors.OperationExecutor;
import com.easysoft.imageserver.Image;

/**
 * Represents the horizontal flip operation.
 *
 *
 * @version $Revision: 1.2 $
 * @see <a href="http://www.imagemagick.org/Usage/warping/#flip">ImageMagic Flip</a>
 */

public class HorizontalFlip extends Operation {

	private static final long serialVersionUID = 4757413296311016068L;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		return new String[] { "-flop" };
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		// do nothing
	}
}
