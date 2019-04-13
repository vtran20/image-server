package com.easysoft.imageserver.web.json;

import java.text.SimpleDateFormat;
import java.util.Date;

import net.sf.json.JSONObject;
import net.sf.json.JsonConfig;
import net.sf.json.processors.JsonBeanProcessor;

/**
 * Represents a bean processor that can handle {@link Date} objects.
 * 
 *
 * @version $Revision: 1.2 $
 */
public class DateBeanProcessor implements  JsonBeanProcessor {

	private SimpleDateFormat dateFormatter = new SimpleDateFormat ("MM/dd/yyyy") ;
	private SimpleDateFormat timeFormatter = new SimpleDateFormat ("HH:mm:ss z") ;
	
	/**
	 * @see net.sf.json.processors.JsonBeanProcessor#processBean(java.lang.Object, net.sf.json.JsonConfig)
	 */
	public JSONObject processBean (Object obj, JsonConfig config) {
		Date date = (Date) obj ;
		
		JSONObject json = new JSONObject() ;
		json.element ("date", dateFormatter.format(date)) ;
		json.element ("time", timeFormatter.format(date)) ;
		
		// intentionally setting this as String because some JSON parsers have
		// trouble reading "long" numbers.
		json.element ("millis", String.valueOf (date.getTime())) ;
		
		return json ; 
	}
}
