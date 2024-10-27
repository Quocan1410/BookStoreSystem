package Model;

import Utils.DBConnection;
import java.sql.*;

public class PaymentDAO {
	private static PaymentDAO instance;

	private PaymentDAO() {
	}

	public static PaymentDAO getInstance() {
		if (instance == null) {
			instance = new PaymentDAO();
		}
		return instance;
	}

	public Payment getPaymentInfo(String username) throws SQLException {
		String sql = "SELECT * FROM Payments WHERE username = ?";

		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				return new Payment(rs.getInt("id"), rs.getString("username"), rs.getString("card_name"),
						rs.getString("card_number"), rs.getString("expiration_date"), rs.getString("cvv"));
			}
		}
		return null;
	}

	public void savePaymentInfo(Payment payment) throws SQLException {
		String sql = """
				INSERT INTO Payments (username, card_name, card_number, expiration_date, cvv)
				VALUES (?, ?, ?, ?, ?)
				ON CONFLICT(username)
				DO UPDATE SET
				    card_name = excluded.card_name,
				    card_number = excluded.card_number,
				    expiration_date = excluded.expiration_date,
				    cvv = excluded.cvv
				""";

		try (Connection conn = DBConnection.getUserConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setString(1, payment.getUsername());
			pstmt.setString(2, payment.getCardName());
			pstmt.setString(3, payment.getCardNumber());
			pstmt.setString(4, payment.getExpirationDate());
			pstmt.setString(5, payment.getCvv());

			pstmt.executeUpdate();
		}
	}
}