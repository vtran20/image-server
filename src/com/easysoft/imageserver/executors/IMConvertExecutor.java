package com.easysoft.imageserver.executors;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ManipulationRequest;
import com.easysoft.imageserver.misc.BackgroundColorSupport;
import com.easysoft.imageserver.web.SupportedImageFormats;
import com.easysoft.imageserver.operations.Operation;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.File;
import java.util.List;

/**
 * Imagemagick proxy class that handles executing 'convert' operations from within
 * Java by executing external convert processes that handles the image conversion
 * and capturing STDIN, STDOUT, STDERR and returning the modified Image
 * <p/>
 * Package: com.easysoft.imageserver.executors
 * Created Date: May 4, 2010 1:41:54 PM
 *
 *
 * @version $Revision: 1.3 $
 */

public class IMConvertExecutor extends OperationExecutorSupport {

	private Logger logger = Logger.getLogger(IMConvertExecutor.class);
	/**
	 * Image Magick path where binaries like <code>convert</code> or
	 * <code>identify</code> can be found.
	 */
	private String imageMagickPath;

	public void setImageMagickPath(String imageMagickPath) {
		this.imageMagickPath = imageMagickPath;
	}

	@Autowired
	private SupportedImageFormats supportedImageFormats ;
	public SupportedImageFormats getSupportedImageFormats() {
		return supportedImageFormats ;
	}

	@Autowired
	private BackgroundColorSupport backgroundColorSupport;


	/**
	 * @see com.easysoft.imageserver.executors.OperationExecutor#execute(com.easysoft.imageserver.ManipulationRequest, com.easysoft.imageserver.Image, java.util.List, com.easysoft.imageserver.executors.OperationExecutor.Context)
	 */
	public Image execute (ManipulationRequest request, Image inputImage, List<Operation> operations, Context context) throws Exception {

		long time = System.currentTimeMillis() ;

		int inputImageLayer = getDesiredInputImageLayer (request, inputImage) ;
		String executable = imageMagickPath + File.separator + "convert";
		
		String[] pre = null ;

		// Determine quality of image to render
	   Integer quality = request.getQuality();
		if (quality == null || quality.intValue() <= 0 || quality.intValue() > 100) {
			quality = new Integer(supportedImageFormats.getDefaultImageQuality());
		}

		if (inputImage.isFileBased())
			pre = new String[] { executable, inputImage.getFileOnDisk().getAbsolutePath().trim() + "[" + inputImageLayer + "]", "-quality", String.valueOf(quality)};
		else
			pre = new String[] { executable, "-[" + inputImageLayer + "]", "-quality", String.valueOf(quality)};

		String[] post = new String[]{request.getImageFormat() + ":-"};
		if ("jpg".equalsIgnoreCase(request.getImageFormat())) {
			post =  new String[]{"-background", backgroundColorSupport.getDefaultBackgroundColor(request.getImageFormat()), "-layers", "merge", request.getImageFormat() + ":-"};
		}

		String[] cmd = getCommandArgs(context, inputImage, pre, operations, post);

		// executing the command and capturing the output in bytes
		byte[] convertedBytes = executeProcess(cmd, inputImage);
		logger.debug("Executing '" + StringUtils.join(cmd, " ") + " took " + (System.currentTimeMillis()-time));

		return new Image (inputImage.getMetadata(), convertedBytes);
	}
}
