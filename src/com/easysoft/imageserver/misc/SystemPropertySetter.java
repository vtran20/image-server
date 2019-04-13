package com.easysoft.imageserver.misc;

import java.util.Iterator;
import java.util.Map;

/**
 * Sets all the passed in properties as system properties. This will end up
 * overriding any system properties with the same key that were already defined.
 * 
 *
 * @version $Revision: 1.2 $
 */

public class SystemPropertySetter
{
	/**
	 * Sets the given properties that can later be retrieved by
	 * {@link System#getProperty(String)} or its other variants.
	 */
	public void setProperties (Map<String,String> properties) {
		
		for (Iterator<String> iterator = properties.keySet().iterator(); iterator.hasNext(); ) {
			
			String key = iterator.next() ;
			System.setProperty (key, properties.get (key)) ;
		}
	}
}
