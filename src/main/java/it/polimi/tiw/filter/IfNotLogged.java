package it.polimi.tiw.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter({"/login"})
public class IfNotLogged implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
    	HttpServletRequest richiestaHTTP = (HttpServletRequest) request;
        HttpSession sessione = richiestaHTTP.getSession();
        if( !sessione.isNew() && ( sessione.getAttribute("user") != null ) ) {
            ((HttpServletResponse) response).sendRedirect(richiestaHTTP.getContextPath() + "/home");
        }else {
            chain.doFilter(request, response);
        }
    }
}
