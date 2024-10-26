package Model;

import java.time.LocalDateTime;

public class Order {
	private Integer id;
	private String username;
	private String customerName; // Combination of firstName and lastName
	private Integer bookId;
	private Integer quantity;
	private Double price;
	private LocalDateTime purchaseDate;

	public Order(Integer id, String username, String customerName, Integer bookId, Integer quantity, Double price,
			LocalDateTime purchaseDate) {
		this.id = id;
		this.username = username;
		this.customerName = customerName;
		this.bookId = bookId;
		this.quantity = quantity;
		this.price = price;
		this.purchaseDate = purchaseDate;
	}

	// Getters and setters
	public Integer getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getCustomerName() {
		return customerName;
	}

	public Integer getBookId() {
		return bookId;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public Double getPrice() {
		return price;
	}

	public LocalDateTime getPurchaseDate() {
		return purchaseDate;
	}
}
