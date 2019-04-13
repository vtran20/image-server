package com.easysoft.imageserver.service;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import com.easysoft.util.WebUtil;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ManipulationRequest;
import com.easysoft.imageserver.ZoomTileRequest;
import com.easysoft.imageserver.misc.BackgroundColorSupport;
import com.easysoft.imageserver.misc.ExternalProcessSupport;
import com.easysoft.imageserver.executors.OperationExecutor;
import com.easysoft.imageserver.operations.Operation;

/**
 * Performs various operations on images, like finding their size, scaling,
 * rotating, sharpening, etc.
 * 
 *
 * @version $Revision: 1.4 $
 */

public class DefaultImagingService implements ImagingService {

	@Autowired
	private BackgroundColorSupport backgroundColorSupport;

	@Autowired
	private ExternalProcessSupport externalProcessSupport;

	private static final Logger logger = Logger.getLogger (DefaultImagingService.class) ;

	/**
	 * Image Magick path where binaries like <code>convert</code> or
	 * <code>identify</code> can be found.
	 */
	private String imageMagickPath;

	public void setImageMagickPath(String imageMagickPath) {
		this.imageMagickPath = imageMagickPath;
	}

	/**
	 * Uses this executor if no operations have been defined
	 */
	private OperationExecutor defaultOperationExecutor ;
	
	public void setDefaultOperationExecutor (OperationExecutor defaultOperationExecutor) {
		this.defaultOperationExecutor = defaultOperationExecutor;
	}
	
	public OperationExecutor getDefaultOperationExecutor() {
		return defaultOperationExecutor;
	}
	
	/**
	 * The overlap between zoom tiles when serving tiles from a pyramid TIFF
	 * layer.
	 */
	private int tileOverlap ;
	public void setTileOverlap(int tileOverlap) {
		this.tileOverlap = tileOverlap;
	}
	
	/**
	 * @see com.easysoft.imageserver.service.ImagingService#getZoomTileOverlap()
	 */
	public int getZoomTileOverlap() {
		return tileOverlap;
	}

    @Override
    public void resizeImageIfWidthLarger(String width, String originalImage, String processedImage) throws Exception {
        File file = new File(processedImage);
        String parentName = file.getParent();
        if (parentName != null) {
            File parentDir = new File(parentName);
            if(!parentDir.exists() && parentDir.mkdirs()) {
                parentDir.setWritable(true, false);
            }
        }

        String executable = imageMagickPath + File.separator + "convert" ;

        // The -depth parameter was added to compenesate for ImageMagick's tendency to downsample color depth
        // for images that only contain black, white, and transparency to a bit depth of 1, creating a non-transparent
        // monochrome images.  This was breaking masks and other transparent effects.
        String[] cmd = { executable, originalImage, "-resize", width+"x>", processedImage} ;

        logger.debug ("Resize image if it is larger than "+width+"px, Executing: " + StringUtils.join (cmd, " ")) ;
        System.out.println("Resize image if it is larger than "+width+"px, Executing: " + StringUtils.join (cmd, " ")) ;
        executeProcess (cmd) ;
    }


    /**
	 * The tile dimensions we will use when dealing with pyramid TIFFs.
	 */
	private Dimensions tileDimensions ;
	public void setTileSize (int tileSize) {
		tileDimensions = new Dimensions (tileSize, tileSize) ;
	}

	/**
	 * The render quality of the tiles.  Default is 92
	 */
	private int tileQuality = 92;

	public int getTileQuality() {
		return tileQuality;
	}

	public void setTileQuality(int tileQuality) {
		this.tileQuality = tileQuality;
	}


	/**
	 * @see com.easysoft.imageserver.service.ImagingService#getZoomTileDimensions()
	 */
	public Dimensions getZoomTileDimensions ()
	{
		return tileDimensions ;
	}

	/**
	 * @see com.easysoft.imageserver.service.ImagingService#getManipulatedImage(com.easysoft.imageserver.ManipulationRequest, com.easysoft.imageserver.Image)
	 */
	public Image getManipulatedImage (ManipulationRequest request, Image input) throws Exception
	{
		OperationExecutor.Context context = new OperationExecutor.Context(request);
		List<Operation> operations = request.getOperations();

		// dealing with no operations specified
		if (operations.isEmpty()) {
			return getDefaultOperationExecutor().execute (request, input, operations, context) ;
		}
		

		// First separate out operations according to the executors they belong
		// to. The operations will run in the same order though.
		List<List<Operation>> bigList = new ArrayList<List<Operation>>() ;
		List<Operation> opList = null ;
		OperationExecutor lastExecutor = null ;
		
		for (Operation operation : operations) {

			// if the last executor was not the same create a new opList
			if (!operation.getOperationExecutor().equals (lastExecutor)) {
				
				lastExecutor = operation.getOperationExecutor() ;
				opList = new ArrayList<Operation>() ;
				bigList.add (opList) ;
			}

			opList.add (operation) ;
		}			

		Image transientImage = input;
		for (List<Operation> ops : bigList) {
			
			// get the first operation's executor - since they are all the same
			// in this list
			OperationExecutor executor = ops.get(0).getOperationExecutor() ;
			
			// execute it and save results in transient image
			transientImage = executor.execute (request, transientImage, ops, context);
		}
		
		// return the transient image
		return transientImage;
	}

	/**
	 * @see com.easysoft.imageserver.service.ImagingService#getZoomTileImage(com.easysoft.imageserver.ZoomTileRequest, com.easysoft.imageserver.Image)
	 */
	public Image getZoomTileImage (ZoomTileRequest request, Image image) throws Exception
	{
		// Gets the layer number in PTIF image. PTIF layer numbers are 0 based as
		// well but in the opposite order as our zoom levels. 0 is the smallest
		// image our zoom levels but 0 is the largest resolution in PTIF layers.
		int ptifLayerNumber = 0 ;

		int maxX = image.getMetadata().getDimensions().getWidth() ;
		int maxY = image.getMetadata().getDimensions().getHeight() ;
		
		for (int sdMaxX=1, sdMaxY=1, sdLayer=0; sdLayer < 50; sdLayer++)
		{
			if (maxX < sdMaxX && maxY < sdMaxY)
			{
				// we just found the layer above the image's max-resolution
				// so we are going to use the previous layer - this will always
				// work unless the max-res of the image is 1x1
				int largestSdLayer = sdLayer ;
				
				// the difference between the top most SD layer and the requested
				// layer is the PTIF layer number.
				ptifLayerNumber = largestSdLayer - request.getLayer() ;
				
				break ;
			}
				
			// keep multiplying the max coordinates with 2 
			sdMaxX *= 2 ;
			sdMaxY *= 2 ;
		}
			
		// figuring out the (x,y) coordinate for requested tile by
		// translating the tile coordinates into offset values (px)
		Dimensions tileDimensions = getZoomTileDimensions() ;
		int tileSize = tileDimensions.getWidth() ; // could have been the height as well, since tiles are square 

		int xOffset = request.getTileX() * tileSize ;
		int yOffset = request.getTileY() * tileSize ;
		
		// now applying the overlap to X coordinate
		int xOffsetWithOverlap = xOffset - getZoomTileOverlap() ;
		xOffsetWithOverlap = xOffsetWithOverlap < 0 ? 0 : xOffsetWithOverlap ;
		
		// applying the overlap to Y coordinate
		int yOffsetWithOverlap = yOffset - getZoomTileOverlap() ;
		yOffsetWithOverlap = yOffsetWithOverlap < 0 ? 0 : yOffsetWithOverlap ;
		
		// applying the overlap to dimensions ... we are not going to worry
		// about getting the crops exactly right - this is because even if we
		// overshoot (which we will do for the tiles on the right and bottom
		// edges) - ImageMagick will only return back images cropped properly in
		// the original aspect ratio.
		int xCropWithOverlap = Math.abs(xOffsetWithOverlap - xOffset) + tileDimensions.getWidth() + getZoomTileOverlap() ;
		int yCropWithOverlap = Math.abs(yOffsetWithOverlap - yOffset) + tileDimensions.getHeight() + getZoomTileOverlap() ;
		Dimensions tileDimensionsWithOverlap = new Dimensions (xCropWithOverlap, yCropWithOverlap) ;

		// doing some logging
		if (logger.isTraceEnabled())
			logger.trace ("Request: " + request + ", Original: " + tileDimensions + "+" + xOffset + "+" + yOffset + ", With Overlap: " + tileDimensionsWithOverlap + "+" + xOffsetWithOverlap + "+" + yOffsetWithOverlap) ;
		
		return getImageTile (request, image, ptifLayerNumber, tileDimensionsWithOverlap, xOffsetWithOverlap, yOffsetWithOverlap);
	}

	private Image getImageTile(ZoomTileRequest request, Image image,
			int ptifLayerNumber, Dimensions tileDimensions, int xOffset,
			int yOffset) throws IOException {

		// Construct crop argument for image magick
		String crop = tileDimensions.toString() + "+" + xOffset + "+" + yOffset ;
		
		// executing the command
		String executable = imageMagickPath + File.separator + "convert" ;

		String[] cmd = { executable, image.getFileOnDisk().getAbsolutePath() + "[" + ptifLayerNumber + "]", "-crop", crop , "-quality", String.valueOf(getTileQuality()), request.getImageFormat() + ":-" } ;

		logger.debug ("Request: " + request + ", Executing: " + StringUtils.join (cmd, " ")) ;
		byte[] convertedBytes = executeProcess (cmd, image.getData()) ; 

		// constructing the object that we want to return
		return new Image (image.getMetadata(), convertedBytes) ;
	}

	/**
	 * @see com.easysoft.imageserver.service.ImagingService#getImageFromSvg(java.lang.String, java.lang.String)
	 */
	public byte[] getImageFromSvg (String svg, String format) throws IOException {
		
		String executable = imageMagickPath + File.separator + "convert";
		String[] cmd;
		cmd = new String[] { executable, "-background", backgroundColorSupport.getDefaultBackgroundColor(format), "-" , format + ":-"} ;
		return executeProcess (cmd, svg.getBytes()) ;
	}

	/**
	 * @see com.easysoft.imageserver.service.ImagingService#createPTIFF(byte[])
	 */
	public byte[] createPTIFF (byte[] imageData) throws Exception {
		
		String executable = imageMagickPath + File.separator + "convert" ;

		// The -depth parameter was added to compenesate for ImageMagick's tendency to downsample color depth
		// for images that only contain black, white, and transparency to a bit depth of 1, creating a non-transparent
		// monochrome images.  This was breaking masks and other transparent effects.
		String[] cmd = { executable, "-", "-depth", "8", "ptif:-[" + getZoomTileDimensions().toString() + "]" } ;

		logger.debug ("Creating PTIF, Executing: " + StringUtils.join (cmd, " ")) ;
		return executeProcess (cmd, imageData) ;
	}

	/**
	 * @see com.easysoft.imageserver.service.ImagingService#findDimensions(byte[])
	 */
	public Dimensions[] findDimensions(byte[] imageData) throws Exception {

		String executable = imageMagickPath + File.separator + "identify" ;
		String[] cmd = { executable, "-" } ;

		// execute the command, we will get back the bytes for the dimensions that look like this:
		//
		// somefile.tif[0] TIFF 1280x1024 1280x1024+0+0 8-bit DirectClass 2.433MB 0.000u 0:00.043
		// somefile.tif[1] TIFF 640x512 640x512+0+0 8-bit DirectClass 2.433MB 0.000u 0:00.028
		// somefile.tif[2] TIFF 320x256 320x256+0+0 8-bit DirectClass 2.433MB 0.000u 0:00.035
		// somefile.tif[3] TIFF 160x128 160x128+0+0 8-bit DirectClass 2.433MB 0.000u 0:00.045
		// somefile.tif[4] TIFF 80x64 80x64+0+0 8-bit DirectClass 2.433MB 0.000u 0:00.051
		logger.debug ("Getting dimensions information, Executing: " + StringUtils.join (cmd, " ")) ;
		byte[] convertedBytes = executeProcess (cmd, imageData) ; 

		// parsing the output and constructing the list of dimensions
		// the list of dimension are from the largest to the smallest
		ArrayList<Dimensions> dimensions = new ArrayList<Dimensions>() ;
		BufferedReader reader = new BufferedReader (new InputStreamReader(new ByteArrayInputStream(convertedBytes))) ;
		String line = null ;
		while ((line = reader.readLine()) != null) {
			String[] lineParts = StringUtils.split (line, ' ') ;
			String[] dimensionStrings = StringUtils.split (lineParts[2], 'x') ;
			dimensions.add (new Dimensions (new Integer (dimensionStrings[0]), new Integer (dimensionStrings[1]))) ;
		}
		
		// now constructing the dimensions arrays - where the smallest dimension is index 0
		Dimensions[] dArray = new Dimensions [dimensions.size()] ; 
		for (int i = 0, j = dArray.length; i < dArray.length; i++, j--)
			dArray[i] = dimensions.get (j-1) ;
		
		return dArray ;
	}
	
	/**
	 * @see com.easysoft.imageserver.service.ImagingService#findColorSpace(byte[])
	 */
	public String findColorSpace(byte[] imageData) throws Exception {

		String executable = imageMagickPath + File.separator + "identify" ;
		String[] cmd = { executable, "-verbose", "-" } ;

		// execute the command, we will get back the bytes for the colorspace that look like this:
		/*
		Image: test3.jpg
		  Format: JPEG (Joint Photographic Experts Group JFIF format)
		  Class: DirectClass
		  Geometry: 450x307+0+0
		  Resolution: 72x72
		  Print size: 6.25x4.26389
		  Units: PixelsPerInch
		  Type: TrueColor
		  Endianess: Undefined
		  Colorspace: RGB */
		
		logger.debug ("Getting colorspace information, Executing: " + StringUtils.join (cmd, " ")) ;
		byte[] convertedBytes = executeProcess (cmd, imageData) ; 

		// parse through response to find colorspace
		BufferedReader reader = new BufferedReader (new InputStreamReader(new ByteArrayInputStream(convertedBytes))) ;
		String line = null ;
		String colorSpace = null;
		while ((line = reader.readLine()) != null && colorSpace == null) {
			if (line.indexOf("Colorspace") > -1) {
				String[] lineData = line.split(":");
				if (lineData.length > 1) {
					colorSpace = lineData[1].trim();
				}
			}
		}
				
		return colorSpace ;
	}

	/**
	 * Execute the command passing in the input data to its STDIN and capturing
	 * the STDOUT in a byte array which is returned.
	 * 
	 * @param cmd the command array where first element is the command, the rest
	 *            are its arguments
	 * @param inputData the input data to be fed to STDIN of the command
	 * @return the bytes captured from STDOUT of the command
	 * @throws java.io.IOException Failed to read or write the streams
	 */
	protected byte[] executeProcess (String[] cmd, byte[] inputData) throws IOException
	{
		return externalProcessSupport.executeProcess(cmd, inputData);
	}
	protected void executeProcess (String[] cmd) throws IOException
	{
		externalProcessSupport.executeProcess(cmd);
	}
}