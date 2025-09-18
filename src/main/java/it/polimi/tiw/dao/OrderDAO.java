package it.polimi.tiw.dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import it.polimi.tiw.beans.OrderDetail;
import it.polimi.tiw.beans.Order;
import it.polimi.tiw.beans.SellerProduct;
import it.polimi.tiw.beans.User;

/**
 * Class to implement the DAO (Data Object Access) structural pattern for the Order.
 * 
 * @author user Alessandro Bellotta
 *
 */
public class OrderDAO {
	private final Connection connection;

    public OrderDAO(Connection connection) {
        this.connection = connection;
    }
    
    /**
     * Retrieve the list of orders of the user. 
     * 
     * @param email User's email.
     * @return List of the orders, with the detail of each order, placed by the user.
     * @throws SQLException
     */
    public List<Order> getOrders(String email) throws SQLException {
    	List<Order> orders;
        String ordersQuery = "SELECT * FROM cart.order WHERE Email = ? ORDER BY ShipmentDate DESC";
        String orderDetailQuery = "SELECT * FROM cart.orderdetail WHERE OrderId = ?";
        PreparedStatement ordersStatement = connection.prepareStatement(ordersQuery);
        ordersStatement.setString(1, email);
        ResultSet ordersResulSet = ordersStatement.executeQuery();
        PreparedStatement orderDetailStatement = connection.prepareStatement(orderDetailQuery);
        orders = new ArrayList<>();
        while( ordersResulSet.next() ){
        	List<OrderDetail> detail;
        	orderDetailStatement.setInt(1, ordersResulSet.getInt("Id"));
            ResultSet orderDetailResultSet = orderDetailStatement.executeQuery();
            detail = new ArrayList<>();
            while( orderDetailResultSet.next() ) {
            	detail.add(new OrderDetail(orderDetailResultSet.getInt("OrderId"), orderDetailResultSet.getInt("ProductId"), orderDetailResultSet.getDouble("ProductPrice"), orderDetailResultSet.getInt("Quantity")));
            }
            Date data = ordersResulSet.getDate("ShipmentDate");
            if( ordersResulSet.wasNull() ) {
                data = null;
            }
            orders.add(new Order(ordersResulSet.getInt("Id"), ordersResulSet.getDouble("Total"), ordersResulSet.getDouble("ShipmentCosts"), data, ordersResulSet.getString("ShipmentAddress"), ordersResulSet.getString("SellerName"), ordersResulSet.getString("Email"), detail));
        }
        return orders;
    }
    
    /**
     * Create on the database a new user's order. 
     * 
     * @param user User that placed the order.
     * @param sellerName Seller name for the products in the order.
     * @param shipmentCosts Shipment costs based on the seller's shipment policy.
     * @param total Total amount of money of the order.
     * @param quantity Number of items in the order. 
     * @throws SQLException
     */
    public void createOrder(User user, String sellerName, double shipmentCosts, double total, Map<SellerProduct,Integer> quantity) throws SQLException {
    	int orderId;
    	connection.setAutoCommit(false);
        String ordersQuery = "INSERT INTO cart.order (Total, ShipmentCosts, ShipmentAddress, Sellername, Email) VALUES (?,?,?,?,?)";
        PreparedStatement ordersStatement = connection.prepareStatement(ordersQuery, Statement.RETURN_GENERATED_KEYS);
        try {
        	ordersStatement.setDouble(1, total);
        	ordersStatement.setDouble(2, shipmentCosts);
        	ordersStatement.setString(3, user.getAddress());
        	ordersStatement.setString(4, sellerName);
        	ordersStatement.setString(5, user.getEmail());
            if( ordersStatement.executeUpdate() == 0 ) {
                throw new SQLException("Couldn't create the order.");
            }
            ResultSet ordersResultSet = ordersStatement.getGeneratedKeys();
            if( ordersResultSet.next() ) {
            	orderId = ordersResultSet.getInt(1);
            }else {
                throw new SQLException("Changes have been made but it's not possible.");
            }
            ordersQuery = "INSERT INTO cart.orderdetail (OrderId, ProductId, ProductPrice, Quantity) VALUES (?,?,?,?);";
            PreparedStatement orderDetailStatement = connection.prepareStatement(ordersQuery);
            for( SellerProduct pdf : quantity.keySet() ){
            	orderDetailStatement.setInt(1, orderId);
            	orderDetailStatement.setInt(2, pdf.getProductId());
            	orderDetailStatement.setDouble(3, pdf.getPrice());
            	orderDetailStatement.setInt(4, quantity.get(pdf));
                if ( orderDetailStatement.executeUpdate() == 0 ) {
                    throw new SQLException("Order detail creation has failed.");
                }
            }
            connection.commit();
        } catch (SQLException e) {
            if( connection != null )
            	connection.rollback();
            throw e;
        } finally {
        	connection.setAutoCommit(true);
        }
    }

}
