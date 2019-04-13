package com.easysoft.util;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

public class WebUtil {

	public static Object findEnvEntryValue(String envEntryName) throws NamingException {

			// Build the string that we'll lookup in the environment
			String jndiName = "java:comp/env/" + envEntryName;

			// Create a context to the local JNDI tree, and then run the lookup
			Context ctx = new InitialContext();

			return ctx.lookup(jndiName);
	} // end
}
