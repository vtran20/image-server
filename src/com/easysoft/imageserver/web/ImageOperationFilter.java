package com.easysoft.imageserver.web;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.IOException;

/**
 * This filter will convert all parameter that have _ character to | one. Then forward the request to execute.
 */
public class ImageOperationFilter implements Filter {

    private String newValue;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Retrieve the new value for the parameter from the filter configuration
        newValue = filterConfig.getInitParameter("newValue");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        // Cast the request object to HttpServletRequest so we can access its parameters
        HttpServletRequest httpRequest = (HttpServletRequest) request;

        // Retrieve the value of the "op" parameter from the request object
        final String[] paramValues = httpRequest.getParameterValues("op");

        // Replace the character '_' by '|' in all occurrences of the "op" parameter value
        if (paramValues != null) {
            for (int i = 0; i < paramValues.length; i++) {
                paramValues[i] = paramValues[i].replaceAll("_", "|");
            }

            // Create a new HttpServletRequestWrapper with the modified "op" parameter values
            HttpServletRequestWrapper requestWrapper = new HttpServletRequestWrapper(httpRequest) {
                @Override
                public String[] getParameterValues(String name) {
                    if ("op".equals(name)) {
                        return paramValues;
                    }
                    return super.getParameterValues(name);
                }

                @Override
                public String getParameter(String name) {
                    if ("op".equals(name)) {
                        return paramValues[0];
                    }
                    return super.getParameter(name);
                }
            };

            // Continue the filter chain with the modified request object
            chain.doFilter(requestWrapper, response);
        } else {
            // Continue the filter chain with the original request object
            chain.doFilter(request, response);
        }
    }

    @Override
    public void destroy() {
        // Cleanup code goes here
    }
}
