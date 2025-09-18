package it.polimi.tiw.controller;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;
import it.polimi.tiw.beans.Group;
import it.polimi.tiw.beans.Seller;
import it.polimi.tiw.beans.Product;
import it.polimi.tiw.dao.CartDAO;
import it.polimi.tiw.dao.SellerDAO;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;
import it.polimi.tiw.utils.TemplateInitializer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/results")
public class Results extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TemplateEngine templateEngine;
    private JavaxServletWebApplication application;
    private Connection connection;

    public void init() throws UnavailableException {
        this.application = JavaxServletWebApplication.buildApplication(getServletContext());
        this.templateEngine = TemplateInitializer.getTemplateEngine(this.application);
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String[] opened;
    	Map<Integer, Map<Seller, Double>> openedProducts;
    	List<Group<Product, Double>> results;
    	final WebContext ctx = new WebContext(this.application.buildExchange(request, response), request.getLocale());
        request.setCharacterEncoding("UTF-8");
        String queryString = request.getParameter("queryString");
        if( ( queryString == null ) || queryString.isEmpty() ) {
        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parameter queryString cannot be empty.");
            return;
        }
        SellerDAO sellerDAO = new SellerDAO(connection);
        opened = request.getParameterValues("viewedFromUser");
        openedProducts = new HashMap<>();
        if( opened != null ){
        	for( String s : opened ){
        		int productId;
	        	try {
	                productId = Integer.parseInt(s);
	            } catch (NumberFormatException e) {
	                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parameter Id not well formatted.");
	                return;
	            }
	        	try {
	        		openedProducts.put(productId, sellerDAO.getSellerAndPrice(productId));
	        	} catch(SQLException e) {
	                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving the sellers.");
	                return;
	            }
	        }
	    }
        ProductDAO productDAO = new ProductDAO(connection);
        try{
            results = productDAO.getProducts(queryString);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving the results.");
            return;
        }
        if( results == null ){
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error searching results.");
            return;
        }
        for( Integer i : openedProducts.keySet() ){
        	if( !( results.stream().filter( x -> { return x.firstItem().getId() == i; } ).count() > 0 ) ) {
        		response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Opened product not in the results.");
        		return;
        	}
        }
        CartDAO cartDAO = new CartDAO(request.getSession(false), this.connection);
        ctx.setVariable("cartDAO", cartDAO);
        ctx.setVariable("productDAO", productDAO);
        ctx.setVariable("results", results);
        ctx.setVariable("openedProducts", openedProducts);
        ctx.setVariable("queryString", queryString);
        response.setCharacterEncoding("UTF-8");
        try{
            this.templateEngine.process("results", ctx, response.getWriter());
        } catch(Throwable e) {
        	System.out.println(e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not able to elaborate Thymeleaf template in Results page.");
            return;
        }
    }

     @Override
     public void destroy() {
         try {
             if( connection != null )
                 connection.close();
         } catch (SQLException e) {
         }
     }
}
