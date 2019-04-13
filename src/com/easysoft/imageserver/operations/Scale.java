package com.easysoft.imageserver.operations;

import org.apache.commons.lang.StringUtils;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;

/**
 * Scales an image to the specified dimensions. If only one dimension is
 * specified, the other dimension is adjusted according to the image's aspect
 * ratio. If both dimensions are specified, the original image is resized to fit
 * (with aspect ratio intact) inside the given dimensions. In this case, any
 * potential empty area is filled with a background color. The background color
 * can optionally be specified in the init params. 
 * 
 *
 * @version $Revision: 1.3 $
 * @see <a href='http://www.imagemagick.org/Usage/thumbnails/#pad'>ImageMagick Thumbnail Creation</a>
 */

public class Scale extends BackgroundColorOperationSupport {

	private static final long serialVersionUID = 5277583209674991918L;

	private Dimensions dimensions;
	private String backgroundColor ;
	private boolean allowDistortion ;
	
	/**
	 * @see com.easysoft.imageserver.operations.Operation#getDesiredInputDimensions(Image)
	 */
	public Dimensions getDesiredInputDimensions (Image inputImage) {
		return dimensions;
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#hasDesiredInputDimensions(Image)
	 */
	public boolean hasDesiredInputDimensions (Image inputImage) {
		return true ;
	}

	/**
	 * The init params need to be of the form:
	 * <code>dimensions,background</code>. The dimensions can be specified as
	 * <ode>WxH, Wx, or xH</code> - they are required. Background color is
	 * optional.
	 * <p>
	 * For example, to get a 500x500 image with pink background, the init params
	 * would be: <code>500x500,pink</code>
	 * 
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {

		String[] parts = StringUtils.splitPreserveAllTokens (params, ',') ;
		dimensions = new Dimensions(parts[0]);
		
		// picking out the background color 
		if (parts.length > 1)
		   if ("distort".equalsIgnoreCase(parts[1]))
				allowDistortion = true;
			else
				backgroundColor = parts[1] ;
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {

		String bgcolor = getBackgroundColorValue (context, backgroundColor) ;
		if (dimensions.isExplicit() && (allowDistortion || preserveCanvasSize(context)))	{
			return new String[]{ "-background", bgcolor, "-thumbnail", dimensions+"!", "-gravity", "center"} ;
		} else if (dimensions.isExplicit()) {
			return new String[]{ "-background", bgcolor, "-thumbnail", dimensions.toString(), "-gravity", "center", "-extent", dimensions.toString() } ;
		} else {
			// don't need to use the background color because the image will not
			// have any areas that need to be filled in with a background color
			return new String[]{ "-thumbnail", dimensions.toString() } ;
		}
	}



	protected boolean preserveCanvasSize(OperationExecutor.Context context) {
		// Check all operation that occur before us to see if they require preserving canvas size.  Only
		// check the list through this operation.
		for (Operation op : context.getManipulationRequest().getOperations()) {
			// Check this operation for its own state
			if (op == this) {
				return this.isPreserveCanvasSize();
			}
			if (op.isPreserveCanvasSize()) {
				return true;
			}
		}
		return false;
	}

}
