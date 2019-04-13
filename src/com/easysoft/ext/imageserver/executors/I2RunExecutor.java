package com.easysoft.ext.imageserver.executors;

import java.io.File;
import java.io.IOException;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ManipulationRequest;
import com.easysoft.imageserver.executors.OperationExecutorSupport;
import com.easysoft.imageserver.operations.Operation;
import com.easysoft.imageserver.web.SupportedImageFormats;

/**
 * Class which is capable of executing proprietary I2 module for both redeye reduction and image enhancement
 * 
 *
 *
 */
public class I2RunExecutor extends OperationExecutorSupport {

	private Logger logger = Logger.getLogger(I2RunExecutor.class);
	
	/**
	 * Image Magick path where binaries like <code>convert</code> or
	 * <code>identify</code> can be found.
	 */
	private String i2RunExecutable;
	private String imageMagickPath;

	
	public void setI2RunExecutable(String i2RunExecutable) {
		this.i2RunExecutable = i2RunExecutable;
	}
	
	
	public String getImageMagickPath() {
		return imageMagickPath;
	}

	public void setImageMagickPath(String imageMagickPath) {
		this.imageMagickPath = imageMagickPath;
	}

	@Autowired
	private SupportedImageFormats supportedImageFormats ;
	public SupportedImageFormats getSupportedImageFormats() {
		return supportedImageFormats ;
	}
	
	@Override
	/**
	 * @see com.easysoft.imageserver.executors.OperationExecutor#execute(com.easysoft.imageserver.ManipulationRequest, com.easysoft.imageserver.Image, java.util.List, com.easysoft.imageserver.executors.OperationExecutor.Context)
	 */
	public Image execute (ManipulationRequest request, Image inputImage, List<Operation> operations, Context context) throws Exception {

		long time = System.currentTimeMillis() ;

		int inputImageLayer = getDesiredInputImageLayer (request, inputImage) ;
		String executable = imageMagickPath + File.separator + "convert";
		
		String[] pre = null ;
		String[] post = null;

		// Determine quality of image to render
	   Integer quality = request.getQuality();
		if (quality == null || quality.intValue() <= 0 || quality.intValue() > 100) {
			quality = new Integer(supportedImageFormats.getDefaultImageQuality());
		}

		if (inputImage.isFileBased())
			pre = new String[] { executable, inputImage.getFileOnDisk().getAbsolutePath().trim() + "[" + inputImageLayer + "]", "-quality", quality + "%", "jpg:-" };
		else
			pre = new String[] { executable, "-[" + inputImageLayer + "]", "-quality", quality + "%", "jpg:-" };
		
		// executing the command and capturing the output in bytes
		logger.debug("Executing: " + StringUtils.join(pre, " "));
		byte[] convertedBytes = executeProcess(pre, inputImage);
		
		logger.debug("Got JPG bytes, proceeding to execute additional operations.");
		logger.debug("Execution took " + (System.currentTimeMillis()-time));
		
		File tmpFile = File.createTempFile("FUJI", ".jpg");
		FileUtils.writeByteArrayToFile( tmpFile, convertedBytes );
		File tmpoutput = new File(tmpFile.getAbsolutePath()+".out");
				
		// We have JPG bytes stored, let's now run the operation against that!
		pre = new String[] { i2RunExecutable, tmpFile.getAbsoluteFile().toString() };
		post = new String[] { tmpoutput.toString() }; 

		// handle server chaining both operations into one "-r" and "-i" need to be "-ir"
		String[] cmd = getCommandArgs(context, inputImage, pre, operations, post);
		boolean hasRedEye = false;
		boolean hasI2 = false;
		for ( String fujicmd : cmd ) {
			if ("-r".equals(fujicmd)) hasRedEye = true;
			if ("-i".equals(fujicmd)) hasI2 = true;
		} // end for
		if ( hasRedEye && hasI2 ) {
			// rework the command
			String[] cmd2 = new String[cmd.length-1];
			cmd2[0]=cmd[0];
			cmd2[1]=cmd[1];
			cmd2[2]="-ir";
			cmd2[3]=cmd[4];
			cmd = cmd2;
		} // end if
		logger.info("Executing: " + StringUtils.join(cmd, " "));
		Process p = Runtime.getRuntime().exec( cmd );
		 // Getting stderr out of process
        String errorMsg = IOUtils.toString(p.getErrorStream()) ;
        if ( errorMsg != null && errorMsg.length() > 0 ) {
        	logger.warn(" warning message running i2: "+errorMsg);
        } // end if
        IOUtils.closeQuietly (p.getErrorStream()) ;

        try {
            	int exitValue = 0;
                exitValue = p.waitFor() ;
        } catch (InterruptedException e) { logger.warn ("Error while waiting for process to complete", e) ; }
        
		if ( !tmpoutput.exists() ) {
			throw new IOException(" I2 Operation did not complete successfully! ");
		} // end if
		convertedBytes = FileUtils.readFileToByteArray( tmpoutput );
		if ( convertedBytes.length <= 0 ) {
			throw new IOException(" There was an error retreiving the bytes from the i2run process! ");
		} // end if
		logger.info("Execution took " + (System.currentTimeMillis()-time));

		return new Image (inputImage.getMetadata(), convertedBytes);
	}
	

}
