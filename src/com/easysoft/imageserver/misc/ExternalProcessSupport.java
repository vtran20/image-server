package com.easysoft.imageserver.misc;

import com.easysoft.imageserver.Image;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;

import java.io.IOException;

/**
 * Support class to centralize spawning an additional process and setting STDIN, STDOUT, and STDERR and returning
 * the output of the process to the caller.
 * <p/>
 * Package: com.easysoft.imageserver.misc
 * Created Date: Oct 12, 2010 9:10:27 AM
 *
 *
 * @version $Revision: 1.5 $
 * @see
 */
public class ExternalProcessSupport {

	private static Logger logger = Logger.getLogger(ExternalProcessSupport.class);

	public byte[] executeProcess(String[] cmd, Image image) throws Exception {
		if (!image.isFileBased()) {
			return executeProcess(cmd, image.getData());
		} else {
			return executeProcess(cmd, (byte[]) null);
		}
	}

	public byte[] executeProcess(String[] cmd, byte[] inputData) throws IOException {
		long startTime = System.currentTimeMillis();
		long processTime = 0;
		long writeTime = 0;
		long waitTime = 0;
		int exitValue = 0;

		Process process = Runtime.getRuntime().exec(cmd);
		processTime = System.currentTimeMillis() - startTime;

		if (inputData != null) {
			// copies the input data to stdin of the process
			IOUtils.write(inputData, process.getOutputStream());
			writeTime = System.currentTimeMillis() - startTime - processTime;
		}
		IOUtils.closeQuietly(process.getOutputStream());

		// Getting converted data out of image-magick
		byte[] convertedBytes = IOUtils.toByteArray(process.getInputStream());
		long readTime = System.currentTimeMillis() - startTime - processTime - writeTime;

		IOUtils.closeQuietly(process.getInputStream());
		// Consume the error stream
		String errors = IOUtils.toString(process.getErrorStream());
		IOUtils.closeQuietly(process.getErrorStream());

		try {
			exitValue = process.waitFor();
			waitTime = System.currentTimeMillis() - startTime - processTime - writeTime - readTime;
		} catch (InterruptedException e) {
			logger.error("Process '" + StringUtils.join(cmd, " ") + "' was interrupted by another thread and couldn't complete", e);
		} finally {
			process.destroy();
		}

		if (exitValue != 0) {
			logger.error("Process '" + StringUtils.join(cmd, " ") + "' returned code '" + exitValue + "' Errors: " + errors);
		}

		logger.trace("Process: " + processTime + ", Write: " + writeTime + ", Read: " + readTime + ", WaitFor: " + waitTime + ", Total: " + (System.currentTimeMillis() - startTime));
		return convertedBytes;
	}

	public void executeProcess(String[] cmd) throws IOException {
		long startTime = System.currentTimeMillis();
		int exitValue = 0;

		Process process = Runtime.getRuntime().exec(cmd);
		IOUtils.closeQuietly(process.getOutputStream());
		IOUtils.closeQuietly(process.getInputStream());
		// Consume the error stream
		String errors = IOUtils.toString(process.getErrorStream());
		IOUtils.closeQuietly(process.getErrorStream());

		try {
			exitValue = process.waitFor();
		} catch (InterruptedException e) {
			logger.error("Process '" + StringUtils.join(cmd, " ") + "' was interrupted by another thread and couldn't complete", e);
		} finally {
			process.destroy();
		}

		if (exitValue != 0) {
			logger.error("Process '" + StringUtils.join(cmd, " ") + "' returned code '" + exitValue + "' Errors: " + errors);
		}

		logger.trace("Process Total Time: " + (System.currentTimeMillis() - startTime));
	}

}



