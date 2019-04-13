package com.easysoft.imageserver.web;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.io.FileInputStream;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.ehcache.CacheManager;

import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.io.IOUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.context.WebApplicationContext;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ImageFilename;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.ImageRequest;
import com.easysoft.imageserver.ManipulationRequest;
import com.easysoft.imageserver.operations.Operation;
import com.easysoft.imageserver.service.DefaultPreprocessingService;
import com.easysoft.imageserver.service.ImagingService;
import com.easysoft.imageserver.service.MetadataService;
import com.easysoft.imageserver.service.PersistenceService;
import com.easysoft.imageserver.service.PreprocessingService;

/**
 * Represents the MVC controller that serves the manipulated images.
 *
 *
 * @version $Revision: 1.4 $
 */

@Controller
public class GetImagesController implements ImagesController {

	@Autowired
	private WebApplicationContext applicationContext;

	@Autowired
	private PersistenceService persistenceService;

	@Autowired
	private ImagingService imagingService;

	@Autowired
	private MetadataService metadataService;
	
	@Autowired
	private PreprocessingService imageProcessorService;

	public MetadataService getMetadataService() {
		return metadataService;
	}

	@Autowired
	private CacheManager cacheManager;

	public CacheManager getCacheManager() {
		return cacheManager;
	}

	@Autowired
	private SupportedImageFormats supportedImageFormats;

	public SupportedImageFormats getSupportedImageFormats() {
		return supportedImageFormats;
	}

	private static Logger logger = Logger.getLogger(GetImagesController.class);

	public String getReturnImageFormat(String uri) {
		String imageFormat = new ImageFilename(uri).getExtension();
		if ("image".equals(imageFormat))
			return supportedImageFormats.getDefaultImageFormat();
		else
			return imageFormat;
	}

	public List<Operation> getOperations(String[] ops) {
		long startTime = System.currentTimeMillis();

		List<Operation> operations = new ArrayList<Operation>();
		if (ops != null) {
			for (int i = 0; i < ops.length; i++) {
				String op = ops[i];
				String[] opParts = StringUtils.split(op, '|');

				String opName = opParts[0];
				Operation operation = (Operation) applicationContext.getBean(opName);

				String initParams = opParts.length > 1 ? opParts[1] : null;
				operation.init(initParams);
				operations.add(operation);
			}
		}

		logger.trace("Create & Init operation time: " + (System.currentTimeMillis() - startTime));
		return operations;
	}

	/**
	 * Gets a scaled version of an image at a particular width. The original
	 * aspect ratio is kept intact.
	 */
	@RequestMapping(value = {"/get/w/{width}/{filename}.jpg", "/get/w/{width}/{filename}.png", "/get/w/{width}/{filename}.image"})
	public void getScaledImageByWidth(@PathVariable String filename,
	                                  @PathVariable Integer width,
	                                  @RequestParam(required = false, value = "op") String[] ops,
	                                  @RequestParam(required = false, value = "notfound") final String notfound,
	                                  @RequestParam(required = false, value = "q") final Integer quality,
	                                  @RequestParam(required = false, value = "processNow") final boolean processNow,
	                                  HttpServletRequest req,
	                                  HttpServletResponse res) throws Exception {
		getScaledImage(filename, width, null, ops, notfound, quality, processNow, req, res);
	}

	/**
	 * Gets a scaled version of an image at a particular height. The original
	 * aspect ratio is kept intact.
	 */
	@RequestMapping(value = {"/get/h/{height}/{filename}.jpg", "/get/h/{height}/{filename}.png", "/get/h/{height}/{filename}.image"})
	public void getScaledImageByHeight(@PathVariable String filename,
	                                   @PathVariable Integer height,
	                                   @RequestParam(required = false, value = "op") String[] ops,
	                                   @RequestParam(required = false, value = "notfound") final String notfound,
	                                   @RequestParam(required = false, value = "q") final Integer quality,
	                                   @RequestParam(required = false, value = "processNow") final boolean processNow,
	                                   HttpServletRequest req,
	                                   HttpServletResponse res) throws Exception {
		getScaledImage(filename, null, height, ops, notfound, quality, processNow, req, res);
	}

	/**
	 * Gets a scaled version of an image at a particular height and/or width.
	 * The original aspect ratio is always kept intact in all cases. If the
	 * requested width/height do not conform to the image's aspect ration then
	 * the image will be vertically or horizontally centered in the returned
	 * image with white background.
	 */
	@RequestMapping(value = {"/get/h/{height}/w/{width}/{filename}.jpg", "/get/h/{height}/w/{width}/{filename}.png", "/get/h/{height}/w/{width}/{filename}.image"})
	public void getScaledImageHW(@PathVariable final String filename,
	                             @PathVariable final Integer height,
	                             @PathVariable final Integer width,
	                             @RequestParam(required = false, value = "op") final String[] ops,
	                             @RequestParam(required = false, value = "notfound") final String notfound,
	                             @RequestParam(required = false, value = "q") final Integer quality,
	                             @RequestParam(required = false, value = "processNow") final boolean processNow,
	                             HttpServletRequest req,
	                             HttpServletResponse res) throws Exception {
		getScaledImage(filename, width, height, ops, notfound, quality, processNow, req, res);
	}

	/**
	 * Gets a scaled version of an image at a particular height and/or width.
	 * The original aspect ratio is always kept intact in all cases. If the
	 * requested width/height do not conform to the image's aspect ration then
	 * the image will be vertically or horizontally centered in the returned
	 * image with white background.
	 */
	@RequestMapping(value = {"/get/w/{width}/h/{height}/{filename}.jpg", "/get/w/{width}/h/{height}/{filename}.png", "/get/w/{width}/h/{height}/{filename}.image"})
	public void getScaledImage(@PathVariable final String filename,
	                           @PathVariable final Integer width,
	                           @PathVariable final Integer height,
	                           @RequestParam(required = false, value = "op") final String[] ops,
	                           @RequestParam(required = false, value = "notfound") final String notfound,
	                           @RequestParam(required = false, value = "q") final Integer quality,
	                           @RequestParam(required = false, value = "processNow") final boolean processNow,
	                           final HttpServletRequest req,
	                           final HttpServletResponse res) throws Exception {


		// adding the scale operation to the list of operations
		Dimensions scaleDimensions = new Dimensions(width, height);
		String[] newOps = (String[]) ArrayUtils.add(ops, "scale|" + scaleDimensions.toString());


		getManipulatedImage(filename, newOps, notfound, quality,processNow, req, res);
	}

	/**
	 * Gets an image at its native resolution and optionally applies some
	 * operations to it.
	 */
	@RequestMapping(value = {"/get/{filename}.png", "/get/{filename}.jpg", "/get/{filename}.image"})
	public void getManipulatedImage(@PathVariable final String filename,
	                                @RequestParam(required = false, value = "op") final String[] ops,
	                                @RequestParam(required = false, value = "notfound") final String notfound,
	                                @RequestParam(required = false, value = "q") final Integer quality,
	                                @RequestParam(required = false, value = "processNow") final boolean processNow,
	                                final HttpServletRequest req,
	                                final HttpServletResponse res) throws Exception {

		ImagesControllerExecutor executor = new ImagesControllerExecutor() {

			@Override
			public boolean isOperationsRequestValid(ImageMetadata metadata, ImageRequest opRequest) {
				return true;
			}

			@Override
			public ImageRequest getImageRequest() {
				List<Operation> operations = getOperations(ops);

				String imageFormat = getReturnImageFormat(req.getRequestURI());

				return new ManipulationRequest(filename, notfound, imageFormat, operations, quality,processNow);
			}

			@Override
			public Image getImage(ImageMetadata metadata, ImageRequest opRequest) throws Exception {

				Image image = null;
				if (metadata.isProcessed()) {
					image = persistenceService.findImage(metadata);
				} else if (metadata.getProcessedFlag().equals(ImageMetadata.PROCESSED_FLAG_DONOTPROCESS)) {
					image = persistenceService.findImage(metadata, PersistenceService.Location.ORIGINAL);
				} else if (opRequest.isProcessNow()) {				
					byte[] imageBtyes = persistenceService.findImageData(metadata, PersistenceService.Location.ORIGINAL);
					imageBtyes = imageProcessorService.processOriginalImage(metadata, imageBtyes);
					image = new Image(metadata,imageBtyes);
				} else {
					image = persistenceService.findImage(metadata, PersistenceService.Location.ORIGINAL);
				}

				return imagingService.getManipulatedImage((ManipulationRequest) getImageRequest(), image);
			}
		};

		executor.execute(this, req, res);
	}

	/**
	 * Serves a file as it is stored in the server.
	 */
	@RequestMapping(value = "/file/{uniqueId}/{filename}.{ext}", method = {RequestMethod.GET})
	public void getFile(@PathVariable(value = "uniqueId") String uniqueId,
			              @PathVariable(value = "filename") String filename,
			              @PathVariable(value = "ext") String extension,
	                    HttpServletRequest req,
	                    HttpServletResponse res) throws Exception {
		boolean found = false;

		ImageMetadata metadata = metadataService.findImageMetadata(uniqueId);
		if (metadata != null) {
			found = true;
			long modifiedSince = req.getDateHeader("If-Modified-Since");
			if (modifiedSince >= metadata.getUpdatedDate().getTime()) {
				// we have not modified it from the version that the client
				// already has so send 304
				res.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
			} else {

				Image image = persistenceService.findImage(metadata, PersistenceService.Location.ORIGINAL);
			   ImageFilename imageFilename = new ImageFilename(metadata.getOriginalFilename());

				res.setContentType(getSupportedImageFormats().getMimeType(imageFilename.getExtension()));
				res.setDateHeader("Last-Modified", metadata.getUpdatedDate().getTime());

				// writing the actual image data
				if (image.isFileBased()) {
					FileInputStream inputStream = new FileInputStream(image.getFileOnDisk());
					IOUtils.copy(inputStream, res.getOutputStream());
				} else {
					res.setContentLength(image.getData().length);
					IOUtils.write(image.getData(), res.getOutputStream());
				}
			}
		}

		if (!found)
			res.setStatus(HttpServletResponse.SC_NOT_FOUND);

		res.flushBuffer();
	}
}
