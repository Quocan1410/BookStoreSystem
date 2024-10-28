package Model;

import Utils.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
	private static CartDAO instance;

	private CartDAO() {
		try {
			createCartTable();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static CartDAO getInstance() {
		if (instance == null) {
			instance = new CartDAO();
		}
		return instance;
	}

	private void createCartTable() throws SQLException {
		String sql = """
				    CREATE TABLE IF NOT EXISTS ShoppingCart (
				        id INTEGER PRIMARY KEY,
				        username TEXT NOT NULL,
				        book_id INTEGER NOT NULL,
				        quantity INTEGER NOT NULL,
				        added_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
				        FOREIGN KEY (username) REFERENCES Users(username),
				        FOREIGN KEY (book_id) REFERENCES Books(id)
				    );
				""";

		try (Connection conn = DBConnection.getUserConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
			System.out.println("ShoppingCart table created or already exists");
		}
	}
//
//	public void addToCart(String username, Integer bookId, Integer quantity) throws SQLException {
//		System.out.println("Adding to cart: username=" + username + ", bookId=" + bookId + ", quantity=" + quantity);
//
//		String checkSql = "SELECT id, quantity FROM ShoppingCart WHERE username = ? AND book_id = ?";
//
//		try (Connection conn = DBConnection.getUserConnection();
//				PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
//
//			checkStmt.setString(1, username);
//			checkStmt.setInt(2, bookId);
//
//			try (ResultSet rs = checkStmt.executeQuery()) {
//				if (rs.next()) {
//					// Item exists, update quantity
//					int currentQuantity = rs.getInt("quantity");
//					int newQuantity = currentQuantity + quantity;
//
//					String updateSql = "UPDATE ShoppingCart SET quantity = ? WHERE id = ?";
//					try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
//						updateStmt.setInt(1, newQuantity);
//						updateStmt.setInt(2, rs.getInt("id"));
//						updateStmt.executeUpdate();
//					}
//				} else {
//					// Item doesn't exist, insert new
//					String insertSql = """
//							    INSERT INTO ShoppingCart (username, book_id, quantity, added_time)
//							    VALUES (?, ?, ?, datetime('now'))
//							""";
//
//					try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
//						insertStmt.setString(1, username);
//						insertStmt.setInt(2, bookId);
//						insertStmt.setInt(3, quantity);
//						insertStmt.executeUpdate();
//					}
//				}
//			}
//		}
//	}

	public void addToCart(String username, Integer bookId, Integer quantity) throws SQLException {
		System.out.println("Adding to cart: username=" + username + ", bookId=" + bookId + ", quantity=" + quantity);

		// First check if there are enough physical copies
		String checkStockSql = "SELECT physical_copies FROM Books WHERE id = ?";
		try (Connection conn = DBConnection.getUserConnection();
				PreparedStatement checkStockStmt = conn.prepareStatement(checkStockSql)) {

			checkStockStmt.setInt(1, bookId);
			ResultSet rs = checkStockStmt.executeQuery();

			if (rs.next()) {
				int physicalCopies = rs.getInt("physical_copies");
				if (quantity > physicalCopies) {
					throw new SQLException("Cannot add more books than physical copies available. "
							+ "Available copies: " + physicalCopies);
				}
			} else {
				throw new SQLException("Book not found");
			}
		}

		// Then check if item already exists in cart
		String checkCartSql = "SELECT id, quantity FROM ShoppingCart WHERE username = ? AND book_id = ?";
		try (Connection conn = DBConnection.getUserConnection();
				PreparedStatement checkStmt = conn.prepareStatement(checkCartSql)) {

			checkStmt.setString(1, username);
			checkStmt.setInt(2, bookId);

			try (ResultSet rs = checkStmt.executeQuery()) {
				if (rs.next()) {
					// Item exists, need to check if updated quantity exceeds physical copies
					int currentQuantity = rs.getInt("quantity");
					int newQuantity = currentQuantity + quantity;

					// Check again with total quantity
					try (PreparedStatement recheckStockStmt = conn.prepareStatement(checkStockSql)) {
						recheckStockStmt.setInt(1, bookId);
						ResultSet stockRs = recheckStockStmt.executeQuery();

						if (stockRs.next()) {
							int physicalCopies = stockRs.getInt("physical_copies");
							if (newQuantity > physicalCopies) {
								throw new SQLException("Total quantity would exceed available physical copies. "
										+ "Available copies: " + physicalCopies + ", Attempted total: " + newQuantity);
							}

							// Update quantity if validation passes
							String updateSql = "UPDATE ShoppingCart SET quantity = ? WHERE id = ?";
							try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
								updateStmt.setInt(1, newQuantity);
								updateStmt.setInt(2, rs.getInt("id"));
								updateStmt.executeUpdate();
							}
						}
					}
				} else {
					// Item doesn't exist, insert new
					String insertSql = """
							INSERT INTO ShoppingCart (username, book_id, quantity, added_time)
							VALUES (?, ?, ?, datetime('now'))
							""";

					try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
						insertStmt.setString(1, username);
						insertStmt.setInt(2, bookId);
						insertStmt.setInt(3, quantity);
						insertStmt.executeUpdate();
					}
				}
			}
		}
	}

	public List<ShoppingCartItem> getCartItems(String username) throws SQLException {
		List<ShoppingCartItem> items = new ArrayList<>();
		String sql = "SELECT * FROM ShoppingCart WHERE username = ? ORDER BY added_time DESC";

		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				ShoppingCartItem item = new ShoppingCartItem(rs.getInt("id"), rs.getString("username"),
						rs.getInt("book_id"), rs.getInt("quantity"), rs.getTimestamp("added_time").toLocalDateTime());
				items.add(item);
			}
		}
		return items;
	}

	public void removeFromCart(Integer cartId) throws SQLException {
		String sql = "DELETE FROM ShoppingCart WHERE id = ?";
		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, cartId);
			pstmt.executeUpdate();
		}
	}

	public void clearCart(String username) throws SQLException {
		String sql = "DELETE FROM ShoppingCart WHERE username = ?";
		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, username);
			pstmt.executeUpdate();
		}
	}

	public double calculateTotal(String username) throws SQLException {
		double total = 0;
		String sql = """
				    SELECT SUM(b.price * sc.quantity) as total
				    FROM ShoppingCart sc
				    JOIN Books b ON sc.book_id = b.id
				    WHERE sc.username = ?
				""";

		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				total = rs.getDouble("total");
				if (rs.wasNull()) {
					total = 0.0;
				}
			}
		}
		return total;
	}

	public boolean validateCartItems(String username, Connection conn) throws SQLException {
		String sql = """
				    SELECT sc.id, sc.book_id, sc.quantity,
				           b.physical_copies,
				           b.title
				    FROM ShoppingCart sc
				    JOIN Books b ON sc.book_id = b.id
				    WHERE sc.username = ?
				""";

		try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				int quantity = rs.getInt("quantity");
				int available = rs.getInt("physical_copies");
				String title = rs.getString("title");

				if (quantity > available) {
					System.out.println("Validation failed for book: " + title + " (Available: " + available
							+ ", Requested: " + quantity + ")");
					return false;
				}
			}
		}
		return true;
	}

	public void processCheckout(String username) throws SQLException {
		Connection conn = null;
		try {
			conn = DBConnection.getUserConnection();
			conn.setAutoCommit(false); // Start transaction

			// First validate availability
			String validateSql = """
					SELECT sc.id, sc.book_id, sc.quantity,
					       b.physical_copies,
					       b.title, b.price
					FROM ShoppingCart sc
					JOIN Books b ON sc.book_id = b.id
					WHERE sc.username = ?
					""";

			List<CheckoutItem> checkoutItems = new ArrayList<>();

			try (PreparedStatement validateStmt = conn.prepareStatement(validateSql)) {
				validateStmt.setString(1, username);
				ResultSet rs = validateStmt.executeQuery();

				while (rs.next()) {
					int quantity = rs.getInt("quantity");
					int available = rs.getInt("physical_copies");
					String title = rs.getString("title");
					int bookId = rs.getInt("book_id");
					double price = rs.getDouble("price");

					if (quantity > available) {
						throw new SQLException("Not enough stock for book: " + title + " (Available: " + available
								+ ", Requested: " + quantity + ")");
					}

					checkoutItems.add(new CheckoutItem(bookId, quantity, price * quantity));
				}
			}

			if (checkoutItems.isEmpty()) {
				throw new SQLException("Shopping cart is empty");
			}

			// Create orders and update book stock
			String orderSql = """
					INSERT INTO Orders (username, book_id, quantity, price, purchase_date)
					VALUES (?, ?, ?, ?, datetime('now'))
					""";

			String updateStockSql = """
					UPDATE Books
					SET physical_copies = physical_copies - ?,
					    sold_copies = sold_copies + ?
					WHERE id = ? AND physical_copies >= ?
					""";

			try (PreparedStatement orderStmt = conn.prepareStatement(orderSql);
					PreparedStatement stockStmt = conn.prepareStatement(updateStockSql)) {

				for (CheckoutItem item : checkoutItems) {
					// Create order
					orderStmt.setString(1, username);
					orderStmt.setInt(2, item.bookId);
					orderStmt.setInt(3, item.quantity);
					orderStmt.setDouble(4, item.totalPrice);

					int orderResult = orderStmt.executeUpdate();
					if (orderResult != 1) {
						throw new SQLException("Failed to create order for book ID: " + item.bookId);
					}

					// Update book stock
					stockStmt.setInt(1, item.quantity); // Decrease physical_copies
					stockStmt.setInt(2, item.quantity); // Increase sold_copies
					stockStmt.setInt(3, item.bookId);
					stockStmt.setInt(4, item.quantity); // Check if enough physical copies

					int stockResult = stockStmt.executeUpdate();
					if (stockResult != 1) {
						throw new SQLException("Failed to update stock for book ID: " + item.bookId
								+ ". Insufficient physical copies.");
					}
				}
			}

			// Clear user's cart
			String clearCartSql = "DELETE FROM ShoppingCart WHERE username = ?";
			try (PreparedStatement clearStmt = conn.prepareStatement(clearCartSql)) {
				clearStmt.setString(1, username);
				int clearResult = clearStmt.executeUpdate();
				if (clearResult < 1) {
					throw new SQLException("Failed to clear shopping cart");
				}
			}

			// Commit all changes
			conn.commit();
			System.out.println("Checkout completed successfully for user: " + username);

		} catch (Exception e) {
			System.err.println("Error during checkout: " + e.getMessage());
			if (conn != null) {
				try {
					conn.rollback();
					System.out.println("Transaction rolled back");
				} catch (SQLException ex) {
					System.err.println("Error during rollback: " + ex.getMessage());
					ex.printStackTrace();
				}
			}
			throw new SQLException("Error during checkout: " + e.getMessage());
		} finally {
			if (conn != null) {
				try {
					conn.setAutoCommit(true);
					conn.close();
				} catch (SQLException ex) {
					System.err.println("Error closing connection: " + ex.getMessage());
					ex.printStackTrace();
				}
			}
		}
	}

	// Helper class for checkout process
	private static class CheckoutItem {
		final int bookId;
		final int quantity;
		final double totalPrice;

		CheckoutItem(int bookId, int quantity, double totalPrice) {
			this.bookId = bookId;
			this.quantity = quantity;
			this.totalPrice = totalPrice;
		}
	}

	public void updateCartItemQuantity(Integer cartId, Integer quantity) throws SQLException {
		String sql = "UPDATE ShoppingCart SET quantity = ? WHERE id = ?";

		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, quantity);
			pstmt.setInt(2, cartId);
			pstmt.executeUpdate();
		}
	}
}
