package com.easysoft.imageserver.executors;

import java.util.HashMap;
import java.util.List;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ManipulationRequest;
import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.operations.Operation;

/**
 * Executes a series of image manipulation operations on an input image.
 * 
 *
 * @version $Revision: 1.2 $
 */

public interface OperationExecutor {

	/**
	 * Executes an image manipulation request running all the operations that
	 * have been passed to it.
	 * 
	 * @param request the request being processed
	 * @param inputImage the input image, either the original image we are
	 *            manipulating of the results of the executor that just ran
	 *            before this for the same manipulation request
	 * @param operations the operations this executor needs to run
	 * @param context the context object to share with other executors
	 * @return the manipulated image
	 */
	public abstract Image execute (ManipulationRequest request, Image inputImage, List<Operation> operations, Context context) throws Exception;

	/**
	 * Represents an option that will be passed to each
	 * {@link OperationExecutor} which will pass it on to each {@link Operation}
	 * while trying to manipulate an image. It can be used to pass messages/data
	 * to other operations/executors. A new context is created for each image
	 * manipulation request and is destroyed afterwards.
	 * 
	 *
	 * @version $Revision: 1.2 $
	 */
	public class Context extends HashMap
	{
		private ManipulationRequest manipulationRequest ;
		public Context (ManipulationRequest request) {
			this.manipulationRequest = request ;
		}
		public ManipulationRequest getManipulationRequest() {
			return manipulationRequest;
		}
	}

	/**
	 * Determines the layer in a image that most closely matches the specified desired dimensions without being
	 * smaller than any of the desired dimensions.
	 * @param image The layered image
	 * @param desiredDimension The dimensions
	 * @return The layer within the image to use as the closet dimensional match to the specified dimenions.
	 */
	public int getClosestPTIFLayer(Image image, Dimensions desiredDimension);

}
