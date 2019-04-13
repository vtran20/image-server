package com.easysoft.imageserver.web.json;

import net.sf.json.JSONObject;
import net.sf.json.JsonConfig;
import net.sf.json.processors.JsonBeanProcessor;

import com.easysoft.imageserver.ImageMetadata;

/**
 * Represents a custom bean JSON processor for {@link ImageMetadata} objects. 
 *
 *
 * @version $Revision: 1.2 $
 */

public class ImageMetadataBeanProcessor implements JsonBeanProcessor {
	
	public JSONObject processBean (Object obj, JsonConfig cfg) {

		ImageMetadata metadata = (ImageMetadata) obj ;
		JSONObject json = new JSONObject() ;

		json.element ("name", metadata.getName()) ;
		json.element ("ext", metadata.getImageExtension()) ;
		json.element ("processed", metadata.isProcessed()) ;
		json.element ("dimensions", metadata.getDimensions(), cfg) ;
		json.element ("updated", metadata.getUpdatedDate(), cfg) ;
		json.element ("created", metadata.getCreatedDate(), cfg) ;
		json.element ("original", metadata.getOriginalFilename()) ;
		json.element ("size", metadata.getSize()) ;
		json.element ("originalSize", metadata.getOriginalSize() );
		
		return json;
	}
}
