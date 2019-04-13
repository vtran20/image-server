package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import org.apache.commons.lang.math.NumberUtils;

/**
 * Simple polaroid effect no the image
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: May 6, 2010 11:38:01 AM
 *
 *
 * @version $Revision: 1.2 $
 */

public class Polaroid extends Operation{

	private static final long serialVersionUID = -4447241687808894714L;

	private String bordercolor = "white";
	private String bgcolor = "dimgray";
	int degreesOfRotation = -100000;

	/**
	 * Input parameters are in the format:
	 * 
	 * <pre>
	 *    [degreeOfRoation]
	 * </pre>
	 * 
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	protected void doInit(String params) {
		degreesOfRotation = NumberUtils.toInt(params, -100000);
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		String[] params;
		if (degreesOfRotation != -100000) {
			params = new String[] {"-bordercolor", bordercolor, "-background", bgcolor, "-polaroid", "-" + degreesOfRotation};
		} else {
			params = new String[] {"-bordercolor", bordercolor, "-background", bgcolor, "+polaroid"};
		}

		return params;
	}
}
