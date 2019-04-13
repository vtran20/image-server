package com.easysoft.imageserver.web.json;

import net.sf.json.JSONObject;
import net.sf.json.JsonConfig;
import net.sf.json.processors.JsonBeanProcessor;

import com.easysoft.imageserver.Dimensions;

/**
 * Returns a simple JSON representation of a {@link Dimensions} object.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class DimensionsBeanProcessor implements JsonBeanProcessor {
	
	public JSONObject processBean (Object obj, JsonConfig cfg) {
		Dimensions d = (Dimensions) obj ;
		
		JSONObject json = new JSONObject() ;

		json.element ("width", d.getWidth()) ;
		json.element ("height", d.getHeight()) ;
		
		return json;
	}
}
