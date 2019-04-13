package com.easysoft.imageserver.web.json;

import net.sf.json.JSONObject;
import net.sf.json.JsonConfig;
import net.sf.json.processors.JsonBeanProcessor;

import com.easysoft.imageserver.operations.Operation;

/**
 * Turns an {@link Operation} into a JSON object.
 *
 *
 * @version $Revision: 1.2 $
 */

public class OperationBeanProcessor  implements JsonBeanProcessor {

	/**
	 * @see net.sf.json.processors.JsonBeanProcessor#processBean(java.lang.Object, net.sf.json.JsonConfig)
	 */
	public JSONObject processBean (Object obj, JsonConfig cfg) {

		Operation op = (Operation) obj ;
		JSONObject json = new JSONObject() ;

		json.element ("name", op.getName()) ;
		json.element ("inputParams", op.getInputParams()) ;

		return json;
	}
}
