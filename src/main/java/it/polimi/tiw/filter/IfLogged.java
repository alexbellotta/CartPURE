package it.polimi.tiw.filter;

import java.io.IOException;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter({"/home", "/results", "/view", "/orders", "/cart", "/logout"})
public class IfLogged implements Filter {
	@Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    	HttpServletRequest richiestaHTTP = (HttpServletRequest) request;
        HttpSession session = richiestaHTTP.getSession();
        if( session.isNew() || ( session.getAttribute("user") == null ) ) {
            ((HttpServletResponse) response).sendRedirect(richiestaHTTP.getContextPath() + "/login");
        }else{
            chain.doFilter(request, response);
        }
    }
}
