package com.easysoft.imageserver.web;

import java.util.HashMap;
import java.util.Map;

import org.apache.log4j.Logger;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.View;

/**
 * Executes a request where the response is a JSON stream.
 *
 *
 * @version $Revision: 1.2 $
 */

public abstract class JSONExecutor
{
	private static Logger logger = Logger.getLogger (JSONExecutor.class);

	/**
	 * Executes the request and makes sure to catch any exception if the
	 * processing fails.
	 * 
	 * @param view the view object that will be used in the {@link ModelAndView}
	 *            that's returned
	 */
	public final ModelAndView execute (View view) {
		
		Map<String, Object> model = new HashMap<String, Object>();
		boolean success = false;

		try {
			success = process (model) ;
		} catch (Exception e) {
			logger.error (getCatchAllErrorMessage(e), e);
			model.put("message", e.getMessage());
		}
		
		model.put("success", success);
		return new ModelAndView (view, model);
	}

	/**
	 * The message that will be sent back in the JSON stream under the key
	 * <code>message</code> if there is any un-caught exception during
	 * processing of the request.
	 */
	public abstract String getCatchAllErrorMessage (Exception e) ;

	/**
	 * Processes the request that needs to be implemented by the user of this
	 * class.
	 * 
	 * @param model objects from this model will be included in the JSON stream.
	 * @return if the processing was successful or not, this value will be
	 *         included in the JSON stream under the key <code>success</code>
	 */
	public abstract boolean process (Map<String, Object> model) throws Exception ;
}
