package com.easysoft.imageserver.web.json;

import net.sf.json.JSON;
import net.sf.json.JSONArray;
import net.sf.json.JSONSerializer;
import net.sf.json.JsonConfig;
import org.springframework.web.servlet.View;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Map;

/**
 * A View that renders its model as a JSON object.
 *
 *
 * @version $Revision: 1.2 $
 */

public class JsonListView implements View
{
	private JsonConfig config ;

	public JsonListView(JsonConfig config) {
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
		JSON json = JSONArray.fromObject(model.get("model"), config) ;

		response.setContentType(getContentType());
		json.write (response.getWriter());
		response.flushBuffer() ;
	}
}