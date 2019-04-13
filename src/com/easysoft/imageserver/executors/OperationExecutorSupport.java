package com.easysoft.imageserver.executors;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.collections.CollectionUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ManipulationRequest;
import com.easysoft.imageserver.misc.ExternalProcessSupport;
import com.easysoft.imageserver.operations.Operation;

/**
 * Represents OperationExecutorSupport ...
 *
 *
 * @version $Revision: 1.3 $
 */

public abstract class OperationExecutorSupport implements OperationExecutor {

	private static Logger logger = Logger.getLogger(OperationExecutorSupport.class);


	@Autowired
	private ExternalProcessSupport externalProcessSupport;

	/**
	 * Convenience method to combine the arguments from the given operations
	 * with arguments after/before the operations arguments.
	 * 
	 * @param context the context in which this executor is running in
	 * @param inputImage
	 *@param before the arguments used before the operation's arguments
	 * @param operations the operations to get the command line arguments from
	 * @param after the arguments used after the operation's arguments    @return the combined arguments
	 */
	public String[] getCommandArgs(Context context, Image inputImage, String[] before, List<Operation> operations, String[] after) {

		List<String> cmdList = new ArrayList<String>();

		// adding the pre arguments
		CollectionUtils.addAll(cmdList, before);

		// adding the operations arguments
		for (Operation op : operations)
			CollectionUtils.addAll(cmdList, op.getCommandParams (context, inputImage));

		// adding the post arguments
		CollectionUtils.addAll(cmdList, after);

		// converting back to array
		return cmdList.toArray(new String[cmdList.size()]);
	}

	/**
	 * Execute the command passing in the input data to its STDIN and capturing
	 * the STDOUT in a byte array which is returned.
	 * 
	 * @param cmd the command array where first element is the command, the rest
	 *            are its arguments
	 * @param image the image used as the input to the command
	 * @return the bytes captured from STDOUT of the command
	 */
	public byte[] executeProcess(String[] cmd, Image image) throws Exception {

		return externalProcessSupport.executeProcess(cmd, image);

	}

	/**
	 * Gets the desired PTIF layer number looking at all the operations in the
	 * request. Layer 0 is the image at its highest resolution in the PTIF.
	 * 
	 * @param request the request we are processing
	 * @param image the input image passed in to this executor
	 */
	public int getDesiredInputImageLayer (ManipulationRequest request, Image image) {
		// lets see which PTIF layer is the closest to our requested dimensions
		// so we can use that layer for scaling.
		int ptifLayerNumber = 0 ;

		// see if any operation tells us to stick with native resolution,
		boolean stickWithNativeResolution = false ;
		for (Operation op : request.getOperations()) {
			if (op.isAppliedToNativeResolution()) {
				stickWithNativeResolution = true ;
				break ;
			}
		}
		
		// figure out if any operation wants to tell us what output dimension
		// will be needed - only if we don't need to stick with native resolution.
		Dimensions scaleDimension = null ;
		if (!stickWithNativeResolution) {
			for (Operation op : request.getOperations()) {
				if (op.hasDesiredInputDimensions (image)) {
					Dimensions desired = op.getDesiredInputDimensions (image) ;
					// we want to get the largest dimensions
					if (scaleDimension == null || desired.greaterThanOrEqualTo (scaleDimension))
						scaleDimension = desired ;
				}
			}
		}

		// if we got a resolution, lets determine the PTIF layer number from it
		if (scaleDimension != null) {
			ptifLayerNumber = getClosestPTIFLayer(image, scaleDimension);
		}

		return ptifLayerNumber ;
	}

	/**
	 * @see OperationExecutor#getClosestPTIFLayer(com.easysoft.imageserver.Image, com.easysoft.imageserver.Dimensions)
	 */
	public int getClosestPTIFLayer(Image image, Dimensions desiredDimension) {
		int ptifLayerNumber = 0;
		Dimensions[] zoomLevels = image.getMetadata().getZoomLevels() ;
		Dimensions requestedFixedDimensions = image.getMetadata().getDimensions().getScaledDimensions (desiredDimension) ;

		for (int i = 0; i < zoomLevels.length; i++)
		{
			Dimensions zoomLevel = zoomLevels[i] ;
			if (zoomLevel.greaterThanOrEqualTo (requestedFixedDimensions))
			{
				// found our level, lets use this layer
				ptifLayerNumber = zoomLevels.length - i - 1 ;
				break ;
			}
		}
		return ptifLayerNumber;
	}
}
