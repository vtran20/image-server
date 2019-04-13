package com.easysoft.imageserver.web.json;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import net.sf.json.JSON;
import net.sf.json.JSONSerializer;
import net.sf.json.JsonConfig;

import org.springframework.web.servlet.View;

/**
 * A View that renders its model as a JSON object.
 *
 *
 * @version $Revision: 1.2 $
 */

public class JsonView implements View
{
	private JsonConfig config ;
	
	public JsonView (JsonConfig config) {
		this.config = config ; 
	}
	
	/**
	 * @see org.springframework.web.servlet.View#getContentType()
	 */
	public String getContentType ()
	{
		return "application/json" ;
	}
	
	/**
	 * @see org.springframework.web.servlet.View#render(java.util.Map, javax.servlet.http.HttpServletRequest, javax.servlet.http.HttpServletResponse)
	 */
	public void render (Map model, HttpServletRequest request, HttpServletResponse response) throws Exception
	{
		JSON json = JSONSerializer.toJSON (model, config) ;

		response.setContentType(getContentType());
		json.write (response.getWriter());
		response.flushBuffer() ;
	}
}