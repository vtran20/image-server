package com.easysoft.imageserver;

import java.io.Serializable;

import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.apache.commons.lang.math.NumberUtils;

/**
 * Represents dimensions of an image or requested dimensions of an image that we
 * want to scale - in that case, its OK to to specify just a width or height.
 * 
 *
 * @version $Revision: 1.3 $
 */

public class Dimensions implements Serializable
{
	private static final long serialVersionUID = -8014731478589979397L;

	private Integer height ;
	private Integer width ;
	
	public Dimensions (Integer width, Integer height)
	{
		assert (width != null && height != null) ;

		this.width = width;
		this.height = height;
	}

	public Dimensions(String params) {
		String[] parts = StringUtils.split(params, "x");
		if (parts.length ==2) {
			width = NumberUtils.toInt(parts[0]);
			height = NumberUtils.toInt(parts[1]);
		} else {
			if (params.indexOf("x") == 0) {
				height = NumberUtils.toInt(parts[0]);
			} else {
				width = NumberUtils.toInt(parts[0]);
			}
		}
	}

	/**
	 * Determines if both width and height are specified explicitly.
	 */
	public boolean isExplicit () {
		return width != null && width != 0 && height != null && height != 0 ;
	}
	
	/**
	 * Returns the width/height ratio, if any of them are null or if height is
	 * 0, {@link Double#NaN} is returned.
	 */
	public double getWidthToHeightRatio ()
	{
		if (isExplicit())
			return width.doubleValue() / height.doubleValue() ;

		return Double.NaN ;
	}

	/**
	 * Returns the dimensions back that are scaled according to the given scale
	 * - 1 being the exactly the same, 2 being double, 0.5 being half.
	 */
	public Dimensions getScaledDimensions (double scale) {
		
		Integer x = width != null ? new Integer ((int) StrictMath.round (width.doubleValue() * scale)) : null ; 
		Integer y = height != null ? new Integer ((int) StrictMath.round (height.doubleValue() * scale)) : null ; 
		
		return new Dimensions (x, y) ;
	}
	
	
	/**
	 * Returns the scaled dimensions back that are in the same ratio as this
	 * object.
	 * 
	 * @param requested the requested dimension where either width or height is
	 *            skipped. If both are specified, this method will fix them if
	 *            the resulting dimensions are not going to be in the correct
	 *            ratio.
	 */
	public Dimensions getScaledDimensions (Dimensions requested)
	{
		int x = getWidth() ;
		int y = getHeight() ;
		double ratio = getWidthToHeightRatio() ;

		boolean useX = false ;
		boolean useY = false ;
		
		// determining if we want to use the requested X or Y as the basis for
		// our scaling calculations.
		if (requested.getWidth() != null && requested.getHeight() == null)
		{
			useX = true ;
		}
		else if (requested.getWidth() == null && requested.getHeight() != null)
		{
			useY = true ;
		}
		else if (requested.getWidth() != null && requested.getHeight() != null)
		{
			if (requested.getWidthToHeightRatio() < ratio)
				useX = true ;
			else
				useY = true ;
		}

		// actually doing the scaling calculations
		if (useX)
		{
			x = requested.getWidth() ;
			y = (int) StrictMath.round ((double) x / ratio) ;
		}
		else if (useY)
		{
			y = requested.getHeight();
			x = (int) StrictMath.round (ratio * (double) y) ;
		}
		
		// the results
		return new Dimensions (x, y) ;
	}

	/**
	 * Determines if this object's dimensions are greater than or equal to the
	 * given 'other' dimensions.
	 */
	public boolean greaterThanOrEqualTo (Dimensions other) {

		boolean widthCheck = greaterThanOrEqualTo (getWidth(), other.getWidth()) ;
		boolean heightCheck = greaterThanOrEqualTo (getHeight(), other.getHeight()) ;
		
		return widthCheck && heightCheck ;		
	}
	
	private boolean greaterThanOrEqualTo (Integer i0, Integer i1) {
		
		if (i0 == null && i1 == null)
			return true ;
		
		if (i0 == null || i1 == null)
			return false ;
			
		return i0.intValue() >= i1.intValue() ;
	}
	
	public Integer getHeight() {
		return height;
	}
	
	public Integer getWidth() {
		return width;
	}
	
	@Override
	public String toString() {
		return toString ("x") ;
	}

	public String toString (String seperator) {
		if (width == null)
			return seperator + height ;
		else if (height == null)
			return width + seperator ;
		else
			return width + seperator + height ;
	}

	@Override
	public int hashCode() {

		HashCodeBuilder builder = new HashCodeBuilder() ;
		
		builder.append (getWidth()) ;
		builder.append (getHeight()) ;
		
		return builder.toHashCode() ;
	}
	
	@Override
	public boolean equals(Object obj) {

		if (obj instanceof Dimensions) {
			
			Dimensions rhs = (Dimensions) obj ;
			EqualsBuilder builder = new EqualsBuilder() ;
			
			builder.append (getWidth(), rhs.getWidth()) ;
			builder.append (getHeight(), rhs.getHeight()) ;
			
			return builder.isEquals() ;
		}

		return false ;
	}
}
