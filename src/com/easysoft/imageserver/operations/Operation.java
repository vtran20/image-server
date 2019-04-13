package com.easysoft.imageserver.operations;

import java.io.Serializable;

import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.springframework.beans.factory.BeanNameAware;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.executors.OperationExecutor;

/**
 * Represents an operation that can be performed when manipulating an image -
 * like rotating an image, changing the sharpness, or converting it to B&W, etc.
 * 
 *
 * @version $Revision: 1.3 $
 */

public abstract class Operation implements BeanNameAware, Serializable
{
	private static final long serialVersionUID = -3760609994764593890L;

	private String name ;

	/**
	 * @see org.springframework.beans.factory.BeanNameAware#setBeanName(java.lang.String)
	 */
	public void setBeanName(String name) {
		this.name = name ;
	}
	
	public String getInputParams() {
		return inputParams;
	}

	private String inputParams;
	
	/**
	 * Gets the name of this operation
	 * @return
	 */
	public final String getName() {
		return name ;
	}

	/**
	 * Initializes this operation with the parameters passed in. This method is
	 * guaranteed to be called by the user of an operation before its
	 * {@link #getCommandParams(com.easysoft.imageserver.executors.OperationExecutor.Context, Image)}
	 * can be called.
	 */
	public final void init (String params) {
		this.inputParams = params;
		this.doInit(params);
	}

	/**
	 * Initializes this operation with the parameters passed in. This method is
	 * where all set up should be done for the operation.
	 */
	protected abstract void doInit(String params);
	
	/**
	 * Returns the command parameters that will be passed to the
	 * {@link OperationExecutor} responsible for image manipulation.
	 */
	public abstract String[] getCommandParams(OperationExecutor.Context context, Image inputImage) ;

	/**
	 * We need this method to be implemented by all of the implementors since
	 * these objects will be part of cache keys that determine the uniqueness of
	 * an image request.
	 * 
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	public boolean equals(Object obj) {
		return getClass().equals(obj.getClass()) && ObjectUtils.equals(this.getInputParams(), ((Operation)obj).getInputParams());
	}

	/**
	 * @see java.lang.Object#hashCode()
	 */
	public int hashCode() {
		// Default hashCode mechanism to be inherited by all operation classes
		HashCodeBuilder builder = new HashCodeBuilder();
		builder.append(getName());
		builder.append(getInputParams());
		return builder.toHashCode();
	}

	/**
	 * Determines if this operation needs to be applied to the image at its
	 * native resolution. Most of the operations should not require this to be
	 * <code>true</code> - default is <code>false</code>.
	 */
	public boolean isAppliedToNativeResolution () {
		return false ;
	}

	transient private OperationExecutor operationExecutor;

	public OperationExecutor getOperationExecutor() {
		return operationExecutor;
	}

	public void setOperationExecutor(OperationExecutor operationExecutor) {
		this.operationExecutor = operationExecutor;
	}

	/**
	 * @see java.lang.Object#toString()
	 */
	public String toString() {
		if (StringUtils.isEmpty (getInputParams()))
			return getName();
		else
			return getName() + ":" + getInputParams();
	}

	/**
	 * Subclasses can override this method if their operation dictates that the canvas shouldn't be resized
	 * by subsequent operators.  The Scale operation currently honors this flag for any preceeding operations.
	 * @return
	 */
	public boolean isPreserveCanvasSize() {
		return false;
	}

	/**
	 * Returns <code>true</code> if this operation wants the input image to be
	 * certain dimensions - the input image's PTIF layer will be determined
	 * based on these. An operation might need to do this for efficiency
	 * purposes because ImageMagick is more efficient working with smaller
	 * images (or smaller PTIF layers).
	 * 
	 * @param inputImage the input image we are running this operation on
	 */
	public boolean hasDesiredInputDimensions (Image inputImage) {
		return false ;
	}

	/**
	 * Returns the dimensions that this operation wants the input image to be.
	 * This method needs to be implemented <b>only</b> if
	 * {@link Operation#hasDesiredInputDimensions(Image)} returns
	 * <code>true</code> - otherwise it won't even be called.
	 * 
	 * @param inputImage the input image we are running this operation on
	 */
	public Dimensions getDesiredInputDimensions (Image inputImage) {
		return null ;
	}
}
