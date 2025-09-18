package it.polimi.tiw.controller;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;
import it.polimi.tiw.dao.CartDAO;
import it.polimi.tiw.dao.SellerDAO;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;
import it.polimi.tiw.utils.TemplateInitializer;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

@WebServlet("/cart")
public class Cart extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TemplateEngine templateEngine;
    private JavaxServletWebApplication application;
    private Connection connection;

    public void init() throws UnavailableException {
        this.application = JavaxServletWebApplication.buildApplication(getServletContext());
        this.templateEngine = TemplateInitializer.getTemplateEngine(this.application);
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
    	final WebContext ctx = new WebContext(this.application.buildExchange(request, response), request.getLocale());
        HttpSession session = request.getSession(false);
        ProductDAO productDAO = new ProductDAO(connection);
        CartDAO cartDAO = new CartDAO(session,connection);
        SellerDAO sellerDAO = new SellerDAO(connection);
        ctx.setVariable("cart", cartDAO.getCart());
        ctx.setVariable("sellerDAO", sellerDAO);
        ctx.setVariable("productDAO", productDAO);
        response.setCharacterEncoding("UTF-8");
        try{
            this.templateEngine.process("cart", ctx, response.getWriter());
        } catch(Throwable e) {
        	e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not able to elaborate Thymeleaf template of Cart page.");
            return;
        }

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    	String sellerIdString, productIdString, quantityString;
    	int sellerId, productId, quantity;
        request.setCharacterEncoding("UTF-8");
        sellerIdString = request.getParameter("sellerId");
        productIdString = request.getParameter("productId");
        quantityString = request.getParameter("quantity");
        if( ( sellerIdString == null ) || sellerIdString.isEmpty() || ( productIdString == null ) || productIdString.isEmpty() || ( quantityString == null ) || quantityString.isEmpty()){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameter.");
            return;
        }
        try{
            sellerId = Integer.parseInt(sellerIdString);
            productId = Integer.parseInt(productIdString);
            quantity = Integer.parseInt(quantityString);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parameter not well formatted.");
            return;
        }
        if( quantity <= 0 ){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parameter quantity not valid.");
            return;
        }
        if( sellerId <= 0 ){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parameter sellerId not valid.");
            return;
        }
        if( productId <= 0 ){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parameter productId not valid.");
            return;
        }
        ProductDAO productDAO = new ProductDAO(connection);
        try{
            if( !productDAO.isSoldFromSeller(productId,sellerId) ){
            	response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Choosen product not sold from the seller.");
                return;
            }
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error checking the availability on the database.");
            return;
        }
        CartDAO cartDAO = new CartDAO(request.getSession(false), this.connection);
        cartDAO.addToCart(productId, sellerId, quantity);
        response.sendRedirect(getServletContext().getContextPath() + "/cart");
    }

    @Override
    public void destroy() {
        try {
            if( connection != null ) {
                connection.close();
            }
        } catch (SQLException e) {
        	e.printStackTrace();
        }
    }

}
