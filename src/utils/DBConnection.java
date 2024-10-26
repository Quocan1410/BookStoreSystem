package Utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
	private static final String USERS_DB_URL = "jdbc:sqlite:src/Database/Users.db";
	private static final String BOOKS_DB_URL = "jdbc:sqlite:src/Database/Books.db";

	private static Connection userConnection;
	private static Connection bookConnection;

	private DBConnection() {
	}

	public static Connection getConnection() throws SQLException {
		return getUserConnection();
	}

	public static Connection getUserConnection() throws SQLException {
		if (userConnection == null || userConnection.isClosed()) {
			userConnection = DriverManager.getConnection(USERS_DB_URL);
		}
		return userConnection;
	}

	public static Connection getBookConnection() throws SQLException {
		if (bookConnection == null || bookConnection.isClosed()) {
			bookConnection = DriverManager.getConnection(BOOKS_DB_URL);
		}
		return bookConnection;
	}
}
