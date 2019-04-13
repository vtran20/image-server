package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import org.apache.commons.lang.StringUtils;

/**
 * Applies Sepia toning to an image.  The only parameter specified is a threshhold for the intensity and can
 * range from 0.0 to 99.9.  A good starting point is 85% for an 'aged' sepia look.  If no parameters are specified
 * 85% is used.
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: Apr 30, 2010 2:24:05 PM
 *
 *
 * @version $Revision: 1.2 $
 * @see <a href="http://www.imagemagick.org/Usage/color/#sepia-tone">ImageMagick Sepia Tone Coloring</a>
 */

public class Sepia extends Operation {

	private static final long serialVersionUID = 4373487496459431227L;
	
	private double threshold = 85.0;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		if (StringUtils.isNumeric(params)) {
			this.threshold = Double.parseDouble(params);
		}
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		return new String[] {"-sepia-tone", String.valueOf(threshold) + "%"};
	}
}
