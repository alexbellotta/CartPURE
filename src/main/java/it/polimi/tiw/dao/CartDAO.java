package it.polimi.tiw.dao;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpSession;
import it.polimi.tiw.beans.Group;

/**
 * Class to implement the DAO (Data Object Access) structural pattern for the Cart.
 * 
 * @author user Alessandro Bellotta
 *
 */
public class CartDAO {
	private final HttpSession session;
    private final Connection connection;

    public CartDAO(HttpSession session, Connection connection) {
        this.session = session;
        this.connection = connection;
    }
    
    /**
     * Add product and some seller info to the cart (saved in session).
     * Implements the logic of adding products sold from the same seller.
     * 
     * @param productId Product unique identifier.
     * @param sellerId Seller unique identifier.
     * @param quantity Number of items for the choosen product.
     */
    public void addToCart(int productId, int sellerId, int quantity){
    	int prev;
        Map<Integer, Map<Integer, Integer>> cart;
        cart = (Map<Integer, Map<Integer, Integer>>) session.getAttribute("cart");
        if( cart == null ){
        	cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        if( !cart.containsKey(sellerId) ) {
        	cart.put(sellerId, new HashMap<>());
        }
        if( cart.get(sellerId).containsKey(productId) ) {
        	prev = cart.get(sellerId).get(productId);
        }else {
        	prev = 0;
        }
        cart.get(sellerId).put(productId, prev + quantity);
    }

    /**
     * Getter for the cart content.
     * 
     * @return Products and seller info saved in the cart.
     */
    public Map<Integer, Map<Integer, Integer>> getCart(){
    	Map<Integer, Map<Integer, Integer>> cart;
    	Map<Integer, Map<Integer, Integer>> unmodifiableCart;
    	cart = (Map<Integer, Map<Integer, Integer>>) session.getAttribute("cart");
        if( cart == null ){
        	cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        unmodifiableCart = new HashMap<>();
        for( Integer i : cart.keySet() ) {
        	unmodifiableCart.put(i, Collections.unmodifiableMap(cart.get(i)));
        }
        return Collections.unmodifiableMap(unmodifiableCart);
    }
    
    /**
     * Remove a product from the cart when the user place the order.
     * 
     * @param sellerId Seller's unique identifier.
     */
    public void removeSellerProducts(int sellerId) {
    	Map<Integer, Map<Integer, Integer>> cart;
    	cart = (Map<Integer, Map<Integer, Integer>>) session.getAttribute("cart");
        if( cart == null ){
        	cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        cart.remove(sellerId);
    }
  
    /**
     * Getter to retrieve seller info of the products in the cart.
     * Used to show how many products of a specific seller the user
     * already has in his cart.
     * 
     * @param sellerId Seller's unique identifier.
     * @return Group object with number of items and total price.
     * @throws SQLException
     */
    public Group<Integer, Double> getSellerInfo(int sellerId) throws SQLException{
    	int num = 0;
    	int tot = 0;
    	ProductDAO productDAO = new ProductDAO(connection);
        Map<Integer, Map<Integer, Integer>> cart = getCart();
        if( !cart.containsKey(sellerId) )
        	return new Group<Integer, Double>(Integer.valueOf(0), Double.valueOf(0));
        for( Map.Entry<Integer, Integer> en : cart.get(sellerId).entrySet() ){
            num += en.getValue();
            tot += productDAO.getDiscountedPrice(en.getKey(), sellerId) * en.getValue();
        }
        return new Group<Integer,Double>(Integer.valueOf(num),Double.valueOf(tot));
    }

}
