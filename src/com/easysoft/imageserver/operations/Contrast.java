package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import org.apache.commons.lang.StringUtils;

/**
 * Contrast operation utilizing "Sigmoidal non-linearity contrast control" to allow non-linear and smooth contrast
 * change over the whole color range.  The two parameters supported are contrast and the threshold level.
 * The magnitude of the contrast parameter (10 is considered a high value and 0.5 is considered a low value)
 * affects how much the contrast is adjusted.  The second parameter isn't necessary, but can be specified.  It
 * defaults to 50% if no threshold parameter is specified.
 * value i
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: Apr 30, 2010 3:06:44 PM
 *
 *
 * @version $Revision: 1.2 $
 * @see <a href="http://www.imagemagick.org/Usage/color/#sigmoidal-contrast">ImageMagick Sigmoidal Non-linearity Contrast</a>
 */

public class Contrast extends Operation {

	private static final long serialVersionUID = -8729028721668991524L;
	
	private double contrast = 1.0;
	private int thresholdLevel = 50;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		String[] parameters = StringUtils.split(params, ',');
		if (parameters.length >= 1) {
			try {
				this.contrast = Double.parseDouble(parameters[0]);
			} catch (NumberFormatException e) {
				// Ignore and use the defaults
			}
		}
		if (parameters.length >= 2) {
			try {
				this.thresholdLevel = Integer.parseInt(parameters[1]);
			} catch (NumberFormatException e) {
				// Ignore and use the defaults
			}
		}
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		return new String[]{"-sigmoidal-contrast", contrast + "," + thresholdLevel + "%"};
	}
}
