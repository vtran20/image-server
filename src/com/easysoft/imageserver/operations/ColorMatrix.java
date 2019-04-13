package com.easysoft.imageserver.operations;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;
import com.easysoft.imageserver.executors.IMConvertExecutor;

import java.io.File;
import java.awt.*;

import org.apache.log4j.Logger;

/**
 * Color Matrix application class.  This option permits saturation changes, hue rotation, luminance to
 * alpha, and various other effects.
 * <p/>
 * Package: com.easysoft.imageserver.operations
 * Created Date: Apr 30, 2010 9:51:09 AM
 *
 *
 * @version $Revision: 1.2 $
 * @see
 */
public class ColorMatrix extends Operation {

	private Logger logger = Logger.getLogger(ColorMatrix.class);

	private static final long serialVersionUID = -3395563283514528773L;
	private static final String identityMatrix = "1.0 0.0 0.0 0.0, 0.0,  0.0 0.0 1.0 0.0 0.0, 0.0, 0.0 0.0 0.0 1.0 0.0, 0.0,  0.0 0.0 0.0 0.0 1.0, 0.0,  0.0  0.0 0.0 0.0 0.0, 1.0,  0.0  0.0 0.0 0.0 0.0, 0.0,  1.0";
	
	private String matrix;

	/**
	 * @see com.easysoft.imageserver.operations.Operation#getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, com.easysoft.imageserver.Image)
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {
		return new String[] {"-color-matrix", matrix};
	}

	/**
	 * @see com.easysoft.imageserver.operations.Operation#doInit(java.lang.String)
	 */
	public void doInit(String params) {
		// Validate that we have a 5x5 or 6x6 matrix
		if (validMatrix(params)) {
			matrix =  params ;
		} else {
			matrix = identityMatrix ;
			logger.warn("Invalid color matrix supplied (" + params + ").  Using identity matrix instead and image will remail unchanged.");
		}
	}

	protected boolean validMatrix(String matrix) {
		// Check that we have a 5x5 or 6x6 matrix
		String[] matrixElements = matrix.replace(',', ' ').split("\\s+");
		if (matrixElements.length == 36 || matrixElements.length == 25) {
			// verify that it's only numbers in the matrix
			for (int i = 0; i < matrixElements.length; i++) {
				try {
					Float.parseFloat(matrixElements[i]);
				} catch (NumberFormatException e) {
					// found a non-floating point number, invalidating the matrix
					logger.debug("Illegal color-matrix argument found: '" + matrixElements[i] + "'.  Must be Floating Point numbers.");
					break;
				}
			}
			return true;
		} else {
			logger.debug("Invalid number of matrix arguments were found.  Matrix length = " + matrixElements.length + ".  Should be 5x5 or 6x6");
		}
		return false;
	}

}
