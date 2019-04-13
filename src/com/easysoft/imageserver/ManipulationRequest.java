package com.easysoft.imageserver;

import com.easysoft.imageserver.operations.Operation;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

import java.io.Serializable;
import java.util.List;

/**
 * Represents a request to get an image with an arbitrary operations applied to
 * it.
 * 
 *
 * @version $Revision: 1.3 $
 */

public class ManipulationRequest extends ImageRequest implements Serializable
{
	private static final long serialVersionUID = 1316168103515048079L;

	private List<Operation> operations;
	public List<Operation> getOperations() {
		return operations;
	}

	public ManipulationRequest (String name, String notfound, String imageFormat, List<Operation> operations, Integer quality) {
		super (name, notfound, imageFormat, quality) ;
		this.operations = operations ;
	}
	
	public ManipulationRequest (String name, String notfound, String imageFormat, List<Operation> operations, Integer quality, boolean processNow ) {
		super (name, notfound, imageFormat, quality, processNow) ;
		this.operations = operations ;
	}
	
	@Override
	public String toString() {

		StringBuffer buff = new StringBuffer () ;
		
		for (Operation op : getOperations()) {
			buff.append (buff.length() > 0 ? ", " : "[") ;
			buff.append (op.toString()) ;
		}
			
		if (buff.length() > 0)
			buff.append ("]") ;
			
		return buff.toString() ;
	}
	
	@Override
	public int hashCode() {                                          

		HashCodeBuilder builder = new HashCodeBuilder() ;
		
		builder.append (getName()) ;
		builder.append (getImageFormat()) ;
		builder.append (getOperations());
		builder.append (getQuality());
		return builder.toHashCode() ;
	}
	
	@Override
	public boolean equals(Object obj) {

		if (obj instanceof ManipulationRequest) {
			
			ManipulationRequest rhs = (ManipulationRequest) obj ;
			EqualsBuilder builder = new EqualsBuilder() ;
			
			builder.append (getName(), rhs.getName()) ;
			builder.append (getImageFormat(), rhs.getImageFormat()) ;
			builder.append (getOperations(), rhs.getOperations());
			builder.append (getQuality(), rhs.getQuality());
			return builder.isEquals() ;
		}

		return false ;
	}
}
