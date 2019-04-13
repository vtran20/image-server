package com.easysoft.imageserver;

import java.io.Serializable;

import org.apache.commons.lang.builder.EqualsBuilder;
import org.apache.commons.lang.builder.HashCodeBuilder;

/**
 * Represents a request to get a numbered "tile" of an image in a specific zoom
 * layer. Every image is pre-processed by the image server and assigned
 * different zoom layers.
 * <p>
 * Zoom layers are 0 based, 0 being the image at its smallest resolution (1x1),
 * 1 at a higher resolution, and so on. Max zoom layer is the image at its
 * native resolution.
 * </p>
 * <p>
 * An image within a zoom layer is composed of tiles - each having a coordinate
 * numbers. The tiles are square in size and are the same size at each zoom
 * layer. Their size is determined at the time when the image is being processed
 * for the first time (when it was uploaded) - the size is configured with a
 * <code>zoom-tile-size</code> servlet context init-parameter. Tiles at the
 * right and bottom edges might not be perfect squares.
 * </p>
 * <p>
 * <b>How the tiles are numbered in a zoom layer</b>:
 * 
 * <pre>
 *        +----------+----------+----------+----------+
 *        +          +          +          +          +
 *        +    0,0   +   1,0    +   2,0    +   3,0    +
 *        +          +          +          +          +
 *        +----------+----------+----------+----------+
 *        +          +          +          +          +
 *        +    0,1   +   1,1    +   2,1    +   3,1    +
 *        +          +          +          +          +
 *        +----------+----------+----------+----------+
 *        +          +          +          +          +
 *        +    0,2   +   1,2    +   2,2    +   3,2    +
 *        +          +          +          +          +
 *        +----------+----------+----------+----------+
 * </pre>
 * 
 * </p>
 * 
 *
 * @version $Revision: 1.2 $
 */

public class ZoomTileRequest extends ImageRequest implements Serializable
{
	private static final long serialVersionUID = -2295839070486310093L;

	private int layer ;
	private int tileX ;
	private int tileY ;
	
	public ZoomTileRequest (String name, String notfound, String returnType, int zoomLevel, int tileX, int tileY, Integer quality) {
		super (name, notfound, returnType, quality) ;
		this.layer = zoomLevel ;
		this.tileX = tileX ;
		this.tileY = tileY ;
	}

	public int getLayer() {
		return layer;
	}

	public int getTileX() {
		return tileX;
	}

	public int getTileY() {
		return tileY;
	}

	@Override
	public String toString() {
		return "Zoom:" + layer + "," + tileX + "," + tileY	;
	}
	
	@Override
	public int hashCode() {

		HashCodeBuilder builder = new HashCodeBuilder() ;
		
		builder.append (getName()) ;
		builder.append (getLayer()) ;
		builder.append (getTileX()) ;
		builder.append (getTileY()) ;
		builder.append (getQuality()) ;

		return builder.toHashCode() ;
	}
	
	@Override
	public boolean equals(Object obj) {

		if (obj instanceof ZoomTileRequest) {
			
			ZoomTileRequest rhs = (ZoomTileRequest) obj ;
			EqualsBuilder builder = new EqualsBuilder() ;
			
			builder.append (getName(), rhs.getName()) ;
			builder.append (getLayer(), rhs.getLayer()) ;
			builder.append (getTileX(), rhs.getTileX()) ;
			builder.append (getTileY(), rhs.getTileY()) ;
			builder.append (getQuality(), rhs.getQuality()) ;
			
			return builder.isEquals() ;
		}

		return false ;
	}
}
