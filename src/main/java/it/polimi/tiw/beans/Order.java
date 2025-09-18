package it.polimi.tiw.beans;

import java.util.Date;
import java.util.List;

/**
 * Class to store Order's info.
 * 
 * Id, total, shipment costs, shipment address, seller name, email, details.
 * 
 * @see OrderDetail
 * @author Alessandro Bellotta
 *
 */
public class Order {
	private int id;
	private double total;
	private double shipmentCosts;
	private Date shipmentDate;
	private String shipmentAddress;
	private String sellerName;
	private String email;
	private List<OrderDetail> detail;
	
	public Order(int id, double total, double shipmentCosts, Date shipmentDate, String shipmentAddress, String sellerName, String email, List<OrderDetail> detail) {
		this.id = id;
		this.total = total;
		this.shipmentCosts = shipmentCosts;
		this.shipmentDate = shipmentDate;
		this.shipmentAddress = shipmentAddress;
		this.sellerName = sellerName;
		this.email = email;
		this.detail = detail;
	}
	
	public int getId() {
		return id;
	}
	
	public double getTotal() {
		return total;
	}
	
	
	public double getShipmentCosts() {
		return shipmentCosts;
	}
	
	public Date getShipmentDate() {
		return shipmentDate;
	}
	
	public String getShipmentAddress() {
		return shipmentAddress;
	}
	
	public String getSellerName() {
		return sellerName;
	}
	
	public String getEmail() {
		return email;
	}
	
	public List<OrderDetail> getDetail() {
		return detail;
	}
}
