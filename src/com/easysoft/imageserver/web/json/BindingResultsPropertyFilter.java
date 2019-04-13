package com.easysoft.imageserver.web.json;

import org.springframework.validation.BeanPropertyBindingResult;

import net.sf.json.util.PropertyFilter;

/**
 * A property filter that filters out all {@link BeanPropertyBindingResult}
 * objects from the JSON output.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class BindingResultsPropertyFilter implements PropertyFilter {

	/**
	 * @see net.sf.json.util.PropertyFilter#apply(java.lang.Object, java.lang.String, java.lang.Object)
	 */
	public boolean apply (Object source, String name, Object value) {
		
		if (value != null && value.getClass().isAssignableFrom(BeanPropertyBindingResult.class))
			return true ;
		else
			return false ;
	}
}
