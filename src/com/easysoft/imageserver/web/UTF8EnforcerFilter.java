package com.easysoft.imageserver.web;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;

public class UTF8EnforcerFilter implements Filter {

	@Override
	public void destroy() {
		// TODO Auto-generated method stub

	}

	@Override
	public void doFilter(ServletRequest arg0, ServletResponse arg1,
			FilterChain arg2) throws IOException, ServletException {

		if ( !"UTF-8".equals(arg0.getCharacterEncoding() )) {
			arg0.setCharacterEncoding("UTF-8");	
		} // end if

		arg2.doFilter(arg0, arg1);
		
	}

	@Override
	public void init(FilterConfig arg0) throws ServletException {
		arg0.getServletContext().log(this.getClass()+": I'm here to ensure we are always encoding in UTF-8! ");

	}

}
