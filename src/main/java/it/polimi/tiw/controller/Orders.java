package it.polimi.tiw.controller;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;
import it.polimi.tiw.beans.Seller;
import it.polimi.tiw.beans.Order;
import it.polimi.tiw.beans.SellerProduct;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.CartDAO;
import it.polimi.tiw.dao.SellerDAO;
import it.polimi.tiw.dao.OrderDAO;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;
import it.polimi.tiw.utils.TemplateInitializer;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/orders")
public class Orders extends HttpServlet {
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
    	List<Order> orders;
    	final WebContext ctx = new WebContext(this.application.buildExchange(request, response), request.getLocale());
		User user = (User)request.getSession(false).getAttribute("user");
        OrderDAO orderDAO = new OrderDAO(connection);
        try {
        	orders = orderDAO.getOrders(user.getEmail());
        } catch (SQLException ex) {
        	ex.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving orders from the database.");
            return;
        }
        ProductDAO productDAO = new ProductDAO(connection);
        ctx.setVariable("orders", orders);
        ctx.setVariable("productDAO", productDAO);
        response.setCharacterEncoding("UTF-8");
        try {
            this.templateEngine.process("orders", ctx, response.getWriter());
        } catch (Exception e) {
        	e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not able to elaborate Thymeleaf template.");
            return;
        }

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    	Map<Integer, Map<Integer, Integer>> cart;
    	Map<Integer,Integer> eachProductQuantity;
    	String sellerIdString;
    	int sellerId;
    	double shipmentCosts;
        Seller seller;
        request.setCharacterEncoding("UTF-8");
        sellerIdString = request.getParameter("sellerId");
        if( ( sellerIdString == null ) || sellerIdString.isEmpty() ){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "sellerId parameter cannot be empty.");
            return;
        }
        try {
            sellerId = Integer.parseInt(sellerIdString);
        } catch(NumberFormatException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "sellerId parameter not well formatted.");
            return;
        }
        if( sellerId <= 0 ){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "sellerId parameter not valid.");
            return;
        }
        CartDAO cartDAO = new CartDAO(request.getSession(false), connection);
        ProductDAO productDAO = new ProductDAO(connection);
        SellerDAO sellerDAO = new SellerDAO(connection);
        try {
            seller = sellerDAO.getSeller(sellerId);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving the seller.");
            return;
        }
        if( seller == null ){
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Seller is null.");
            return;
        }
        cart = cartDAO.getCart();
        eachProductQuantity = cart.get(sellerId);
        if( !cart.containsKey(sellerId) || ( eachProductQuantity.values().stream().reduce(0, Integer::sum) == 0 ) ) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "sellerId is the id of a seller with no products eligible to order.");
            return;
        }
        double total = 0;
        for( Integer i : eachProductQuantity.keySet() ) {
			try {
				total += productDAO.getDiscountedPrice(i, seller.getId()) * eachProductQuantity.get(i);
			} catch (SQLException e1) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error during total calculation.");
                return;
			}
        }
        shipmentCosts = 0;
		if( ( seller.getFreeShipping() == null ) || ( total < seller.getFreeShipping())) {
		    try {
		        shipmentCosts = sellerDAO.getShipmentCosts(sellerId, eachProductQuantity.entrySet().stream().map(x -> {
                    return x.getValue();
                }).reduce(0, Integer::sum));
		    } catch (SQLException e) {
		        response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving shipment policy");
		        return;
		    }
		}
        OrderDAO orderDAO = new OrderDAO(connection);
     	User user = (User)request.getSession(false).getAttribute("user");
     	Map<SellerProduct, Integer> temp = new HashMap<SellerProduct, Integer>();
     	for( Integer i : eachProductQuantity.keySet() ){
			try {
				temp.put(new SellerProduct(i, seller.getId(), productDAO.getDiscountedPrice(i, seller.getId()), productDAO.getDiscount(i, seller.getId())), eachProductQuantity.get(i));
			} catch (SQLException e) {
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error retrieving SellerProduct info.");
                return;
			}
     	}
        try {
			orderDAO.createOrder(user, seller.getName(), shipmentCosts, total, temp);
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error during order creation.");
            return;
		}
        cartDAO.removeSellerProducts(seller.getId());
        response.sendRedirect(getServletContext().getContextPath() + "/orders");
    }

    @Override
    public void destroy() {
        try {
            if( connection != null )
                connection.close();
        } catch (SQLException e) {
        	e.printStackTrace();
        }
    }
}
