package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.executors.OperationExecutor;
import com.easysoft.imageserver.Image;

/**
 * Simple operation that removes all profile information from the image
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: Nov 17, 2010 4:23:42 PM
 *
 *
 * @version $Revision: 1.2 $
 * @see
 */
public class StripProfiles extends Operation{
	/**
	 * Initializes this operation with the parameters passed in. This method is
	 * where all set up should be done for the operation.
	 */
	protected void doInit(String params) {
		// Do nothing
	}

	/**
	 * Returns the command parameters that will be passed to the
	 * {@link com.easysoft.imageserver.executors.OperationExecutor} responsible for image manipulation.
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		// Strip all color profiles
		return new String[] {"+profile", "*"};
	}
}
