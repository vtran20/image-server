package com.easysoft.imageserver.web.json;

import net.sf.json.JSONObject;
import net.sf.json.JsonConfig;
import net.sf.json.processors.JsonBeanProcessor;

import com.easysoft.imageserver.ImageFolder;
import com.easysoft.imageserver.service.MetadataService;

/**
 * Represents a custom bean JSON processor for {@link ImageFolder} objects. 
 *
 *
 * @version $Revision: 1.2 $
 */

public class ImageFolderBeanProcessor implements JsonBeanProcessor {

	private MetadataService metadataService ;
	
	public ImageFolderBeanProcessor(MetadataService metadataService) {
		this.metadataService = metadataService;
	}

	public JSONObject processBean (Object obj, JsonConfig cfg) {

		ImageFolder folder = (ImageFolder) obj ;
		JSONObject json = new JSONObject() ;

		json.element ("name", folder.getName()) ;
		json.element ("path", folder.getFullName()) ;

		json.element ("updated", folder.getUpdatedDate(), cfg) ;
		json.element ("created", folder.getCreatedDate(), cfg) ;
		
		// determine if there are sub-folders in this folder
		json.element ("hasSubFolders", metadataService.hasImageFolders (folder)) ;
		
		return json;
	}
}
