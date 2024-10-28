package Model;

import Utils.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
	private static OrderDAO instance;

	private OrderDAO() {
	}

	public static OrderDAO getInstance() {
		if (instance == null) {
			instance = new OrderDAO();
		}
		return instance;
	}

	public void addOrder(Order order) throws SQLException {
		String sql = """
				    INSERT INTO Orders (username, book_id, quantity, price)
				    VALUES (?, ?, ?, ?)
				""";

		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, order.getUsername());
			pstmt.setInt(2, order.getBookId());
			pstmt.setInt(3, order.getQuantity());
			pstmt.setDouble(4, order.getPrice());
			pstmt.executeUpdate();
		}
	}

	public List<Order> getAllOrders() throws SQLException {
		List<Order> orders = new ArrayList<>();
		String sql = """
				    SELECT o.*, u.firstName, u.lastName
				    FROM Orders o
				    JOIN Users u ON o.username = u.username
				    ORDER BY o.purchase_date DESC
				""";

		try (Connection conn = DBConnection.getUserConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {

			while (rs.next()) {
				String customerName = rs.getString("firstName") + " " + rs.getString("lastName");
				orders.add(new Order(rs.getInt("id"), rs.getString("username"), customerName, rs.getInt("book_id"),
						rs.getInt("quantity"), rs.getDouble("price"),
						rs.getTimestamp("purchase_date").toLocalDateTime()));
			}
		}
		return orders;
	}

	public double getTotalIncome() throws SQLException {
		String sql = "SELECT SUM(price) FROM Orders";
		try (Connection conn = DBConnection.getUserConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			if (rs.next()) {
				return rs.getDouble(1);
			}
			return 0.0;
		}
	}

	public List<Order> getRecentOrders(String username) throws SQLException {
		List<Order> orders = new ArrayList<>();
		String sql = """
				    SELECT o.*, u.firstName, u.lastName
				    FROM Orders o
				    JOIN Users u ON o.username = u.username
				    WHERE o.username = ? AND
				          o.purchase_date >= datetime('now', '-1 minute')
				    ORDER BY o.purchase_date DESC
				""";

		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				String customerName = rs.getString("firstName") + " " + rs.getString("lastName");
				orders.add(new Order(rs.getInt("id"), rs.getString("username"), customerName, rs.getInt("book_id"),
						rs.getInt("quantity"), rs.getDouble("price"),
						rs.getTimestamp("purchase_date").toLocalDateTime()));
			}
		}
		return orders;
	}
}