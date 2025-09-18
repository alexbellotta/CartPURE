package it.polimi.tiw.beans;

/**
 * Class to store specific info of a product.
 * 
 * Product id, seller id, price, discount.
 * 
 * @author Alessandro Bellotta
 *
 */
public class SellerProduct {
	private int productId;
	private int sellerId;
	private double price;
	private double discount;
	
	public SellerProduct(int productId, int sellerId, double price, double discount) {
		this.productId = productId;
		this.sellerId = sellerId;
		this.price = price;
		this.discount = discount;
	}

	public int getProductId() {
		return productId;
	}
	
	public int getSellerId() {
		return sellerId;
	}
	
	public double getPrice() {
		return price;
	}
	
	public double getDiscount() {
		return discount;
	}
}
