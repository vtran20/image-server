package com.easysoft.imageserver.operations;

import org.springframework.beans.factory.annotation.Autowired;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ImageFilename;
import com.easysoft.imageserver.executors.OperationExecutor;
import com.easysoft.imageserver.service.MetadataService;
import com.easysoft.imageserver.service.PersistenceService;

/**
 * Image mask operation where the requested image is returned after applying the
 * specified mask 'on top' of the image - making parts of the image transparent
 * that correspond to the transparent areas of the mask. Its important that the
 * resulting image is requested in a format that supports transparency (like
 * PNG). The mask image will be resized to fit entirely on top of the original
 * image - which might result in the mask not conforming to its aspect ratio.
 * <p>
 * It is important to remember that this operation is not going to work properly
 * with other operations preceding it which end up changing the original images
 * dimensions (like rotate). If the dimensions changing operation occurs after
 * this, then it will work appropriately. Another limitation is that if combined
 * with the scale operation, only one of the dimensions can be specified.
 * </p>
 * 
 *
 * @version $Revision: 1.3 $
 */

public class Mask extends Operation {

	private static final long serialVersionUID = -5945311429928195672L;

	private String maskFilePath;

	transient private Image maskImage = null;

	@Autowired
	transient private PersistenceService persistenceService;

	@Autowired
	transient private MetadataService metadataService;

	/**
	 * Parameters should be in the following form: 
	 * <p/>
	 * <pre>maskImage</pre>
	 */
	public void doInit(String params) {
		try {

			ImageFilename imageFilename = new ImageFilename(params);
			maskImage = persistenceService.findImage(metadataService.findImageMetadata(imageFilename.getBaseName()));

			if (maskImage != null) {
				maskFilePath = maskImage.getFileOnDisk().getAbsolutePath().trim();
			}

		} catch (Exception e) {
			//TODO: What do we do here? - MJM 5/5/2010
		}
	}

	/**
	 * Returns the command parameters that will be passed to the command
	 * responsible for image manipulation.
	 *
	 * @param context Operations context that is passed from operation to operation
	 * @param inputImage
	 */
	public String[] getCommandParams(OperationExecutor.Context context, Image inputImage) {

		Dimensions maskDimensions = getMaskDimensions(context, inputImage) ;
		int maskLayer = getOperationExecutor().getClosestPTIFLayer(maskImage, maskDimensions);
		return new String[]{"-alpha", "set", maskFilePath + "[" + maskLayer + "]","-compose", "DstIn", "-geometry", maskDimensions + "!", "-composite"};

	}
	
	protected Dimensions getMaskDimensions (OperationExecutor.Context context, Image inputImage) {

		Dimensions dimensions = null ;
		
		// first see if one of the operations has specified a desired dimension
		// if we find one, we'll use that - the scale operation will define one.
		for (Operation op : context.getManipulationRequest().getOperations()) {
			if (op.hasDesiredInputDimensions (inputImage)) {
				dimensions = op.getDesiredInputDimensions (inputImage) ;
				
				// fixing the dimensions because they might not be explicit,
				// keeping the original image's aspect ratio
				if (!dimensions.isExplicit()) {
					Dimensions original = inputImage.getMetadata().getDimensions() ;
					dimensions = original.getScaledDimensions (dimensions) ;
				}
			}
		}
		
		// if still not found, we'll use the image's native resolution
		if (dimensions == null) {
			dimensions = inputImage.getMetadata().getDimensions() ;
		}
		
		return dimensions ;
	}

	/**
	 * Subclasses can override this method if their operation dictates that the canvas shouldn't be resized
	 * by subsequent operators.  The Scale operation currently honors this flag for any preceeding operations.
	 *
	 * @return
	 */
	@Override
	public boolean isPreserveCanvasSize() {
		return true;
	}
}
