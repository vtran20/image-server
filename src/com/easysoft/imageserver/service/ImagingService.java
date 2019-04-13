package com.easysoft.imageserver.service;

import java.io.IOException;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ManipulationRequest;
import com.easysoft.imageserver.ZoomTileRequest;

/**
 * Represents a service used to optimize images for zoom tile requests, serve
 * zoom tile images, manipulate images, and convert SVG markup to images.
 * 
 *
 * @version $Revision: 1.3 $
 */

public interface ImagingService {

	/**
	 * Returns a new image that is manipulated according to the given request.
	 * 
	 * @param request the manipulation request
	 * @param input the input image
	 */
	public Image getManipulatedImage (ManipulationRequest request, Image input) throws Exception;

	/**
	 * Converts the given SVG markup to an image with a certain format. The
	 * converted image's bytes are returned.
	 * 
	 * @param svg the SVG markup
	 * @param format the image format we want returned, 'jpg', or 'png', etc.
	 * @return the bytes for the converted image
	 */
	public byte[] getImageFromSvg (String svg, String format) throws IOException;

	/**
	 * Returns a numbered tile at a particular zoom level.
	 */
	public Image getZoomTileImage (ZoomTileRequest request, Image image) throws Exception;


	/**
	 * Creates PTIF version of the given image's data. 
	 */
	public byte[] createPTIFF (byte[] imageData) throws Exception;

	/**
	 * Figures out the zoom dimensions for the given image's data. If the image
	 * is a PTIF which contains multiple layers, multiple elements in the array
	 * will be returned, with smallest dimensions at index 0 to largest
	 * dimensions (native) at the highest index. If the image is single layer,
	 * only one element in the array will be returned. 
	 */
	public Dimensions[] findDimensions (byte[] imageData) throws Exception ;
	
	/**
	 * Figures out the colorspace for the given image's data. A typical image has a RGB colorspace, but treatment is 
	 * sometimes required if another colorspace is used like CYMK. For example, if a CYMK image is converted to a PTIFF image, 
	 * the image becomes distorted.
	 */
	public String findColorSpace(byte[] imageData) throws Exception ;


	/**
	 * Gets the zoom tile dimensions. Images can be preprocessed into zoom
	 * levels consisting of a grid of tiles of a uniform size.
	 */
	public Dimensions getZoomTileDimensions () ;

	/**
	 * Gets the overlap between zoom tiles, used by zoom viewers to smooth over
	 * the transition from one tile to its adjacent tiles.
	 */
	public int getZoomTileOverlap () ;

    /**
     * This method resize image to be smaller it the width of it is larger than w pixel
     * @return
     * @throws Exception
     */
    public void resizeImageIfWidthLarger (String width, String originalImage, String processedImage) throws Exception;
}