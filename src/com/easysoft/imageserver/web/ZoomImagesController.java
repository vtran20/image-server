package com.easysoft.imageserver.web;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.ehcache.CacheManager;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.easysoft.imageserver.Dimensions;
import com.easysoft.imageserver.Image;
import com.easysoft.imageserver.ImageMetadata;
import com.easysoft.imageserver.ImageRequest;
import com.easysoft.imageserver.ZoomTileRequest;
import com.easysoft.imageserver.service.ImagingService;
import com.easysoft.imageserver.service.MetadataService;
import com.easysoft.imageserver.service.PersistenceService;

/**
 * Represents the MVC controller that serves zoom tile images and their DZI
 * files. This controller is meant to work with "Seadragon AJAX" zoom viewer.
 * 
 * @see <a href="http://www.seadragon.com/developer/ajax/">http://www.seadragon.com/developer/ajax/</a>
 * 
 *
 * @version $Revision: 1.2 $
 */

@Controller
public class ZoomImagesController implements ImagesController {
	
	private static Logger logger = Logger.getLogger(ZoomImagesController.class);

	@Autowired
	private PersistenceService persistenceService;

	@Autowired
	private ImagingService imagingService;

	@Autowired
	private CacheManager cacheManager;
	public CacheManager getCacheManager() {
		return cacheManager ;
	}

	@Autowired
	private MetadataService metadataService;
	public MetadataService getMetadataService() {
		return metadataService ;
	}

	@Autowired
	private SupportedImageFormats supportedImageFormats ;
	public SupportedImageFormats getSupportedImageFormats() {
		return supportedImageFormats ;
	}
	
	/**
	 * Gets a numbered tile of an image at a particular zoom level
	 */
	@RequestMapping(value = "/zoom/{filename}/dzi_files/{layer}/{tileX}_{tileY}.jpg")
	public void getZoomImageTile(@PathVariable final String filename,
	                             @PathVariable final int layer,
	                             @PathVariable final int tileX,
	                             @PathVariable final int tileY,
	                             @RequestParam(required = false, value = "notfound") final String notfound,
	                             @RequestParam(required = false, value = "q") final Integer quality,
	                             HttpServletRequest req,
	                             HttpServletResponse res) throws Exception {
		ImagesControllerExecutor executor = new ImagesControllerExecutor() {

			@Override
			public boolean isOperationsRequestValid(ImageMetadata metadata, ImageRequest opRequest) {
				return true;
			}

			@Override
			public ImageRequest getImageRequest() {
				return new ZoomTileRequest(filename, notfound, "jpg", layer, tileX, tileY, quality);
			}

			@Override
			public Image getImage(ImageMetadata metadata, ImageRequest opRequest) throws Exception {
				Image image = persistenceService.findImage(metadata);
				image = imagingService.getZoomTileImage((ZoomTileRequest) opRequest, image);
				return image;
			}
		};

		executor.execute (this, req, res);
	}

	/**
	 * Gets information about an image that can be used to drive the zoom control.
	 */
	@RequestMapping(value = "/zoom/{filename}/dzi.xml")
	public void getZoomImageInformation(@PathVariable final String filename,
	                                    HttpServletRequest req,
	                                    HttpServletResponse res) throws Exception {
		long time = System.currentTimeMillis();
		ImageMetadata metadata = metadataService.findImageMetadata(filename);

		if (metadata == null) {
			// if there is no data, return a 404 
			res.setStatus(HttpServletResponse.SC_NOT_FOUND);
			logger.info("Name: " + filename + ", Not Found");
		} else {
			StringBuffer info = new StringBuffer();

			Dimensions maxDimensions = metadata.getDimensions();
			Dimensions tileDimensions = imagingService.getZoomTileDimensions();

			info.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>")
					  .append("<Image TileSize=\"").append(tileDimensions.getWidth()).append("\" Overlap=\"").append(imagingService.getZoomTileOverlap()).append("\" Format=\"jpg\" ServerFormat=\"Default\" xmlns=\"http://schemas.microsoft.com/deepzoom/2009\">")
					  .append("<Size Width=\"").append(maxDimensions.getWidth()).append("\" Height=\"").append(maxDimensions.getHeight()).append("\" /></Image>");

			// send out the info
			res.setContentType("text/xml");
			res.getWriter().append(info.toString());
		}

		res.flushBuffer();
		logger.info("Name: '" + filename + "', Request: DZI, Time: " + (System.currentTimeMillis() - time));
	}
}
