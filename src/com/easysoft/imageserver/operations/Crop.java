package com.easysoft.imageserver.operations;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;

/**
 * Crops an image starting from the specified coordinates with the given
 * width/height. The starting coordinates and width/height are always relative to the
 * image's native resolution.
 * 
 *
 * @version $Revision: 1.3 $
 * @see <a href="http://www.imagemagick.org/Usage/crop/#crop">ImageMagick Crop</a>
 */

public class Crop extends Operation {

	private static final long serialVersionUID = -7410246658203795285L;

	private Dimensions origin ;
	private Dimensions crop ;
	private Dimensions scaleHints ;

	/**
	 * Initializes this operation with the given parameters.
	 * 
	 * @param params the parameter string in the format of
	 *            <code>x,y,width,height,scaledWidth,scaledHeight</code>, (x,y)
	 *            being the starting coordinates on the native resolution image,
	 *            (width,height) being the dimensions of the crop on the native
	 *            resolution, and (scaledWidth,scaledHeight) being what the
	 *            actual image will be when it is served. The scaledWidth and
	 *            scaledHeight are just hints - this operation doesn't actually
	 *            perform the scaling - it needs to know these hints so it can
	 *            adjust the <code>x,y,width,height</code> accordingly since we
	 *            will be starting with the appropriate PTIF layer instead of
	 *            the native one. The scaledWidth and scaledHeight hints are
	 *            optional - if they are not provided, the scale operation will
	 *            run against the native PTIF layer.
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		
		String[] parameters = StringUtils.split (params, ',') ;

		int x = NumberUtils.toInt (parameters[0]) ;
		int y = NumberUtils.toInt (parameters[1]) ;
		origin = new Dimensions (x, y) ;
		
		int width = NumberUtils.toInt (parameters[2]) ;
		int height = NumberUtils.toInt (parameters[3]) ;
		crop = new Dimensions (width, height) ;
		
		if (parameters.length > 4) {
			int scaleWidth = NumberUtils.toInt (parameters[4]) ;
			int scaleHeight = NumberUtils.toInt (parameters[5]) ;
			scaleHints = new Dimensions (scaleWidth, scaleHeight) ;
		}
	}

	/**
	 * @see Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context,com.easysoft.imageserver.Image)  @param image  @param context
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {

		if (scaleHints == null) {
			return new String[] { "-crop", crop.toString("x") + "+" + origin.toString("+") };
		} else {

			Dimensions nativeDimensions = inputImage.getMetadata().getDimensions() ;
			Dimensions desired = getDesiredDimensions (nativeDimensions) ;
			
			// go through the image metadata to figure out which dimensions we
			// will actually be working with - since we will be working with a
			// PTIF layer and not our desired dimensions
			Dimensions desiredActual = nativeDimensions ;
			for (int i = inputImage.getMetadata().getZoomLevels().length; i >= 1; i--) {
				Dimensions zoomLayer = inputImage.getMetadata().getZoomLevels()[i-1] ;
				if (zoomLayer.greaterThanOrEqualTo (desired))
					desiredActual = zoomLayer ;
				else
					break ;
			}
			
			// this is the ratio we need to adjust x,y,width,height by
			double adjustRatio = desiredActual.getWidth().doubleValue() / nativeDimensions.getWidth().doubleValue() ;
			
			// adjusting the x,y,width,height 
			Dimensions newOrigin = origin.getScaledDimensions (adjustRatio) ;
			Dimensions newCropped = crop.getScaledDimensions (adjustRatio) ;
			
			return new String[] { "-crop", newCropped.toString("x") + "+" + newOrigin.toString("+") };
		}
	}

	
	/**
	 * @see com.easysoft.imageserver.operations.Operation#isAppliedToNativeResolution()
	 */
	public boolean isAppliedToNativeResolution() {
		return scaleHints == null ;
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#hasDesiredInputDimensions(com.easysoft.imageserver.Image)
	 */
	public boolean hasDesiredInputDimensions (Image inputImage) {
		return scaleHints != null ;
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getDesiredInputDimensions(com.easysoft.imageserver.Image)
	 */
	public Dimensions getDesiredInputDimensions (Image inputImage) {
		if (scaleHints != null) {
			return getDesiredDimensions (inputImage.getMetadata().getDimensions()) ;
		} else {
			return null;
		}
	}
	
	private Dimensions getDesiredDimensions (Dimensions nativeDimensions) {
		// assuming (scaledWidth/scaledHeight) is same as (cropWidth/cropHeight) - so just compare the scaledWidth/cropwidth
		double scalingRatio = scaleHints.getWidth().doubleValue() / crop.getWidth().doubleValue() ;
		return nativeDimensions.getScaledDimensions (scalingRatio) ;
	}
}
