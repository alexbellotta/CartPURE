package it.polimi.tiw.filter;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebFilter("/")
public class Default implements Filter {
    private ServletContext context;
    
    @Override
    public void init(FilterConfig config) throws ServletException {
        this.setContext(config.getServletContext());
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    	HttpServletRequest richiestaHTTP = (HttpServletRequest) request;
        if( richiestaHTTP.getPathInfo() != "/css/stylesheet.css" ){
        	((HttpServletResponse) response).sendRedirect(richiestaHTTP.getContextPath() + "/home");
        	return;
        }
        chain.doFilter(request, response);
    }

	public ServletContext getContext() {
		return context;
	}

	public void setContext(ServletContext context) {
		this.context = context;
	}
}
