package com.easysoft.imageserver.web;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.json.JsonConfig;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.ImageFilename;
import com.easysoft.imageserver.ImageFolder;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.service.ImagingService;
import com.easysoft.imageserver.service.MetadataService;
import com.easysoft.imageserver.service.PreprocessingService;
import com.easysoft.imageserver.web.json.BindingResultsPropertyFilter;
import com.easysoft.imageserver.web.json.DateBeanProcessor;
import com.easysoft.imageserver.web.json.DimensionsBeanProcessor;
import com.easysoft.imageserver.web.json.ImageMetadataBeanProcessor;
import com.easysoft.imageserver.web.json.JsonView;

/**
 * Controller class to serve miscellaneous requests that are not part of
 * the core image server functionality.
 * 
 *
 * @version $Revision: 1.2 $
 */

@Controller
public class MiscController {

	private static final Logger logger = Logger.getLogger (MiscController.class) ;
	
	@Autowired
	private PreprocessingService imageProcessorService;

	@Autowired
	private MetadataService metadataService;

	@Autowired
	private ImagingService imagingService ;
	
	private String virtualPathDefault;
	public void setVirtualPathDefault(String virtualPathDefault) {
		this.virtualPathDefault = virtualPathDefault;
	}

	private JsonView jsonView;

	/**
	 * This method should be called before this object is usable. We will
	 * configure Spring to do that.
	 */
	public void init() {

		JsonConfig config = new JsonConfig();

		// configuring the JSON output so it knows to serialize 
		config.registerJsonBeanProcessor(ImageMetadata.class, new ImageMetadataBeanProcessor());
		config.registerJsonBeanProcessor(Dimensions.class, new DimensionsBeanProcessor());
		config.registerJsonBeanProcessor(Date.class, new DateBeanProcessor());
		config.setJsonPropertyFilter(new BindingResultsPropertyFilter());

		jsonView = new JsonView(config);
	}

	private List<String> allowedFlashFromServers ;
	public void setAllowedFlashFromServers (List<String> allowedFlashFromServers) {
		this.allowedFlashFromServers = allowedFlashFromServers;
	}
	
	@Autowired
	private SupportedImageFormats supportedImageFormats ;
	public SupportedImageFormats getSupportedImageFormats() {
		return supportedImageFormats ;
	}
	
	public String getReturnImageFormat (String uri) {
		String imageFormat = new ImageFilename (uri).getExtension() ;
		if ("image".equals(imageFormat))
			return supportedImageFormats.getDefaultImageFormat() ;
		else
			return imageFormat ;
	}
	
	/**
	 * This URL will allow the Flash files to access the JSON API provided here.
	 */
	@RequestMapping (value="/crossdomain.xml")
	public void getCrossDomain (HttpServletRequest req,
	                           HttpServletResponse res) throws Exception {
		StringBuffer info = new StringBuffer() ;

		info.append ("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
			.append ("<!DOCTYPE cross-domain-policy SYSTEM \"http://www.adobe.com/xml/dtds/cross-domain-policy.dtd\">")
			.append ("<cross-domain-policy>")
			.append ("<site-control permitted-cross-domain-policies=\"all\"/>") ;
		
		for (String allowedServer : allowedFlashFromServers)
			info.append ("<allow-access-from domain=\"" + allowedServer + "\" ports=\"*\"></allow-access-from>") ;
		
		info.append ("</cross-domain-policy>") ;

		res.setContentType ("text/xml") ;
		res.getWriter().append (info.toString()) ;
		
		res.flushBuffer() ;
	}

	/**
	 * Converts the SVG input into an image output - the image format is
	 * determined by the extension used in the URL.
	 * 
	 * @param svg the SVG we want to convert
	 */
	@RequestMapping(value = { "/get/svg.png", "/get/svg.jpg", "/get/svg.image" })
	public void getSvgImage (@RequestParam(required = true, value = "svg") final String svg, 
							 HttpServletRequest req,
						     HttpServletResponse res) throws Exception {
		
		String imageFormat = getReturnImageFormat (req.getRequestURI()) ;
		byte[] imageFromSvg = imagingService.getImageFromSvg (svg, imageFormat) ;
		
		res.setContentType(supportedImageFormats.getMimeType (imageFormat));
		res.setContentLength (imageFromSvg.length);
		IOUtils.write (imageFromSvg, res.getOutputStream());
		res.flushBuffer() ;
	}

	/**
	 * Converts the SVG to the given image format and then saves it giving it a
	 * unique name without optimizing the image.
	 * 
	 * @param svg the SVG we want to convert
	 * @param format the format we want to store image in - 'jpg' or 'png', etc.
	 * @param path the virtual path where the image will be stored
	 */
	@RequestMapping(value = "/images/createFromSvg.json", method = {RequestMethod.GET, RequestMethod.POST})
	public ModelAndView createImageFromSVG (@RequestParam(required = true,  value = "svg") final String svg,
											@RequestParam(required = false, value = "format") String format,
											@RequestParam(required = false, value = "path") String path,
											@RequestParam(required = false, value = "filename") String filename,
											@RequestParam(required = false, value = "overwrite", defaultValue = "false") boolean overwrite,
                                            @RequestParam( value = "imagesPathOverride", required = false) final String imagesPathOverride,
											HttpServletRequest req,
											HttpServletResponse res) throws Exception {

		Map<String, Object> model = new HashMap<String, Object>();
		byte[] imageFromSvg = null ;
		boolean success = false ;

		// figuring out the name
		ImageFilename imageFilename = null;
		boolean duplicate = false;

		if (StringUtils.isEmpty(filename)) {
			imageFilename = new ImageFilename(metadataService.generateUniqueName("svg-output." + format));
		} else {
			imageFilename = new ImageFilename(filename + "." + format);
			if (!overwrite) {
				// Validate that the supplied name is not in use
				ImageMetadata imageMetadata = metadataService.findImageMetadata(imageFilename.getBaseName());
				duplicate = imageMetadata != null;
			}
		}

		if (!duplicate || overwrite) {
			// figuring out the format we want the SVG in
			format = StringUtils.isEmpty(format) ? supportedImageFormats.getDefaultImageFormat() : format;
			if (supportedImageFormats.isSupported(format)) {

				// get the SVG image converted
				imageFromSvg = imagingService.getImageFromSvg(svg, format);

				// now trying to save the image
				if (imageFromSvg != null && imageFromSvg.length > 0) {

					if (StringUtils.isEmpty(path))
						path = virtualPathDefault;

					ImageFolder imageFolder = metadataService.findImageFolder(path);
					if (imageFolder == null) {
						// Create the image folder
						imageFolder = metadataService.createImageFolders(path);
					}

					try {
						// saving the image right away - without optimizing it
						ImageMetadata imageMetadata = imageProcessorService.processImmediately(imageFilename, imageFolder, imageFromSvg, imageFilename.getName(), false, true, imagesPathOverride, null);
						model.put("image", imageMetadata);
						success = true;

					} catch (Exception e) {
						logger.error("Error saving SVG output", e);
					}
				} else {
					logger.error("Error converting SVG to image");
				}

			} else {
				logger.error("The format is not supported for SVG conversion: '" + format + "'");
			}
			model.put("success", success);
		} else {
		logger.debug("Duplicate filename '" + imageFilename.getName() + "' was not allowed to be created.  Specify overwrite or generate name to avoid name collisions.");
			model.put("success", false);
			model.put("duplicate", duplicate);
			model.put("filename", imageFilename.getName());
		}
		return new ModelAndView(jsonView, model);
	}
}