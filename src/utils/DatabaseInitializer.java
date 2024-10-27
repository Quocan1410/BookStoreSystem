package Utils;

import Model.Book;
import java.sql.*;
import java.util.List;

public class DatabaseInitializer {
	private static DatabaseInitializer instance;
	private static final String ADMIN_USERNAME = "admin";
	private static final String ADMIN_PASSWORD = "reading_admin";

	private DatabaseInitializer() {
	}

	public static DatabaseInitializer getInstance() {
		if (instance == null) {
			instance = new DatabaseInitializer();
		}
		return instance;
	}

	public void initializeDatabase() {
		try {
			createUsersTable();
			createBooksTable();
			createOrdersTable();
			createPaymentTable();
			createShoppingCartTable();
			initializeDefaultAdmin();
			initializeDefaultBooks();
			System.out.println("Database initialization completed successfully!");
		} catch (SQLException e) {
			System.err.println("Error initializing database: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void createShoppingCartTable() throws SQLException {
		String sql = """
				    CREATE TABLE IF NOT EXISTS ShoppingCart (
				        id INTEGER PRIMARY KEY,
				        username VARCHAR(100) NOT NULL,
				        book_id INTEGER NOT NULL,
				        quantity INTEGER NOT NULL,
				        added_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
				        FOREIGN KEY (username) REFERENCES Users(username),
				        FOREIGN KEY (book_id) REFERENCES Books(id)
				    )
				""";

		try (Connection conn = DBConnection.getUserConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
		}
	}

	private void createUsersTable() throws SQLException {
		String sql = """
				    CREATE TABLE IF NOT EXISTS Users (
				        id INTEGER PRIMARY KEY,
				        username VARCHAR(100) NOT NULL UNIQUE,
				        password VARCHAR(100) NOT NULL,
				        email VARCHAR(100),
				        firstName VARCHAR(100),
				        lastName VARCHAR(100),
				                    avatar_path TEXT
				    )
				""";

		try (Connection conn = DBConnection.getUserConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
		}
	}

	private void createBooksTable() throws SQLException {
		String sql = """
				    CREATE TABLE IF NOT EXISTS Books (
				        id INTEGER PRIMARY KEY,
				        title TEXT NOT NULL,
				        author TEXT NOT NULL,
				        physical_copies INTEGER NOT NULL,
				        sold_copies INTEGER NOT NULL,
				        price REAL NOT NULL,
				        image_path TEXT
				    )
				""";

		try (Connection conn = DBConnection.getBookConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
		}
	}

	private void createOrdersTable() throws SQLException {
		String sql = """
				    CREATE TABLE IF NOT EXISTS Orders (
				        id INTEGER PRIMARY KEY,
				        username VARCHAR(100) NOT NULL,
				        book_id INTEGER NOT NULL,
				        quantity INTEGER NOT NULL,
				        price REAL NOT NULL,
				        purchase_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
				        FOREIGN KEY (username) REFERENCES Users(username),
				        FOREIGN KEY (book_id) REFERENCES Books(id)
				    )
				""";

		try (Connection conn = DBConnection.getUserConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
		}
	}

	private void createPaymentTable() throws SQLException {
		String sql = """
				    CREATE TABLE IF NOT EXISTS Payments (
				        id INTEGER PRIMARY KEY,
				        username VARCHAR(100) NOT NULL UNIQUE,
				        card_name VARCHAR(100),
				        card_number VARCHAR(16),
				        expiration_date VARCHAR(5),
				        cvv VARCHAR(3),
				        FOREIGN KEY (username) REFERENCES Users(username)
				    )
				""";

		try (Connection conn = DBConnection.getUserConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
		}
	}

	private void initializeDefaultAdmin() throws SQLException {
		String checkSql = "SELECT username FROM Users WHERE username = ?";
		try (Connection conn = DBConnection.getUserConnection();
				PreparedStatement pstmt = conn.prepareStatement(checkSql)) {

			pstmt.setString(1, ADMIN_USERNAME);
			ResultSet rs = pstmt.executeQuery();

			if (!rs.next()) {
				String insertSql = """
						    INSERT INTO Users (username, password, firstName, lastName)
						    VALUES (?, ?, 'Admin', 'Admin')
						""";

				try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
					insertStmt.setString(1, ADMIN_USERNAME);
					insertStmt.setString(2, ADMIN_PASSWORD);
					insertStmt.executeUpdate();
					System.out.println("Default admin account created successfully");
				}
			}
		}
	}

	private void initializeDefaultBooks() throws SQLException {
		// Check if books table is empty
		String checkSql = "SELECT COUNT(*) FROM Books";
		try (Connection conn = DBConnection.getBookConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(checkSql)) {

			if (rs.next() && rs.getInt(1) == 0) {
				// Insert default books
				List<Book> defaultBooks = List.of(new Book(null, "Absolute Java", "Savitch", 10, 142, 50.0, null),
						new Book(null, "JAVA: How to Program", "Deitel and Deitel", 100, 475, 70.0, null),
						new Book(null, "Computing Concepts with JAVA 8 Essentials", "Horstman", 500, 60, 89.0, null),
						new Book(null, "Java Software Solutions", "Lewis and Loftus", 500, 12, 99.0, null),
						new Book(null, "Java Program Design", "Cohoon and Davidson", 2, 86, 29.0, null),
						new Book(null, "Clean Code", "Robert Martin", 100, 300, 45.0, null),
						new Book(null, "Gray Hat C#", "Brandon Perry", 300, 178, 68.0, null),
						new Book(null, "Python Basics", "David Amos", 1000, 79, 49.0, null),
						new Book(null, "Bayesian Statistics The Fun Way", "Will Kurt", 600, 155, 42.0, null));

				String insertSql = """
						    INSERT INTO Books (title, author, physical_copies, sold_copies, price, image_path)
						    VALUES (?, ?, ?, ?, ?, ?)
						""";

				try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
					for (Book book : defaultBooks) {
						pstmt.setString(1, book.getTitle());
						pstmt.setString(2, book.getAuthor());
						pstmt.setInt(3, book.getPhysicalCopies());
						pstmt.setInt(4, book.getSoldCopies());
						pstmt.setDouble(5, book.getPrices());
						pstmt.setString(6, book.getImage());
						pstmt.executeUpdate();
					}
					System.out.println("Default books added successfully");
				}
			}
		}
	}

	public void resetDatabase() throws SQLException {
		try (Connection conn = DBConnection.getUserConnection(); Statement stmt = conn.createStatement()) {
			// Drop all tables
			stmt.execute("DROP TABLE IF EXISTS ShoppingCart");
			stmt.execute("DROP TABLE IF EXISTS Orders");
			stmt.execute("DROP TABLE IF EXISTS Payments");
			stmt.execute("DROP TABLE IF EXISTS Users");
		}

		try (Connection conn = DBConnection.getBookConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute("DROP TABLE IF EXISTS Books");
		}

		// Reinitialize database
		initializeDatabase();
	}
}