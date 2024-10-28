package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Utils.DBConnection;

public class BookDAO implements IBookDAO {
	private static BookDAO instance;

	private BookDAO() {
		createBooksTable();
		try {
			if (getAllBooks().isEmpty()) {
				populateInitialBooks();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public static BookDAO getInstance() {
		if (instance == null) {
			instance = new BookDAO();
		}
		return instance;
	}

	private void createBooksTable() {
		String sql = """
				   CREATE TABLE IF NOT EXISTS Books (
				       id INTEGER PRIMARY KEY,
				       title TEXT NOT NULL,
				       author TEXT NOT NULL,
				       physical_copies INTEGER NOT NULL,
				       sold_copies INTEGER NOT NULL,
				       price REAL NOT NULL,
				       image_path TEXT);
				""";

		try (Connection conn = DBConnection.getBookConnection(); Statement stmt = conn.createStatement()) {
			stmt.execute(sql);
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public boolean isBookExists(int bookId) throws SQLException {
		String sql = "SELECT id FROM Books WHERE id = ?";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, bookId);
			try (ResultSet rs = pstmt.executeQuery()) {
				return rs.next();
			}
		}
	}

	@Override
	public void insertBook(Book book) throws SQLException {
		String sql = "INSERT INTO Books (title, author, physical_copies, sold_copies, price, image_path) "
				+ "VALUES (?, ?, ?, ?, ?, ?)";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, book.getTitle());
			pstmt.setString(2, book.getAuthor());
			pstmt.setInt(3, book.getPhysicalCopies());
			pstmt.setInt(4, book.getSoldCopies());
			pstmt.setDouble(5, book.getPrices());
			pstmt.setString(6, book.getImage());
			pstmt.executeUpdate();
		}
	}

	@Override
	public void updateBook(Book book) throws SQLException {
		String sql = "UPDATE Books SET title=?, author=?, physical_copies=?, sold_copies=?, price=?, image_path=? "
				+ "WHERE id=?";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, book.getTitle());
			pstmt.setString(2, book.getAuthor());
			pstmt.setInt(3, book.getPhysicalCopies());
			pstmt.setInt(4, book.getSoldCopies());
			pstmt.setDouble(5, book.getPrices());
			pstmt.setString(6, book.getImage());
			pstmt.setInt(7, book.getBookID());
			pstmt.executeUpdate();
		}
	}

	@Override
	public void deleteBook(Integer id) throws SQLException {
		String sql = "DELETE FROM Books WHERE id = ?";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);
			pstmt.executeUpdate();
		}
	}

	@Override
	public Book getBookById(Integer id) throws SQLException {
		String sql = "SELECT * FROM Books WHERE id = ?";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, id);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return extractBookFromResultSet(rs);
				}
			}
		}
		return null;
	}

	@Override
	public List<Book> getAllBooks() throws SQLException {
		List<Book> Books = new ArrayList<>();
		String sql = "SELECT * FROM Books";

		try (Connection conn = DBConnection.getBookConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				Books.add(extractBookFromResultSet(rs));
			}
		}
		return Books;
	}

	@Override
	public void saveBookImage(Integer bookId, String imagePath) throws SQLException {
		String sql = "UPDATE Books SET image_path = ? WHERE id = ?";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, imagePath);
			pstmt.setInt(2, bookId);
			int result = pstmt.executeUpdate();
			if (result != 1) {
				throw new SQLException("Failed to update book image");
			}
		}
	}

	private Book extractBookFromResultSet(ResultSet rs) throws SQLException {
		return new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"), rs.getInt("physical_copies"),
				rs.getInt("sold_copies"), rs.getDouble("price"), rs.getString("image_path"));
	}

	public void populateInitialBooks() {
		List<Book> initialBooks = List.of(new Book(1, "Absolute Java", "Savitch", 10, 50, 142.0, null),
				new Book(2, "JAVA: How to Program", "Deitel and Deitel", 100, 70, 475.0, null),
				new Book(3, "Computing Concepts with JAVA 8 Essentials", "Horstman", 500, 89, 60.0, null),
				new Book(4, "Java Software Solutions", "Lewis and Loftus", 500, 99, 12.0, null),
				new Book(5, "Java Program Design", "Cohoon and Davidson", 2, 29, 86.0, null),
				new Book(6, "Clean Code", "Robert Martin", 100, 45, 300.0, null),
				new Book(7, "Gray Hat C#", "Brandon Perry", 300, 68, 178.0, null),
				new Book(8, "Python Basics", "David Amos", 1000, 49, 79.0, null),
				new Book(9, "Bayesian Statistics The Fun Way", "Will Kurt", 600, 42, 155.0, null));

		for (Book book : initialBooks) {
			try {
				insertBook(book);
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void updateBookImage(Integer bookId, String imagePath) throws SQLException {
		String sql = "UPDATE Books SET image_path = ? WHERE id = ?";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, imagePath);
			pstmt.setInt(2, bookId);
			pstmt.executeUpdate();
		}
	}

	public List<Book> getTopSellingBooks(int limit) throws SQLException {
		List<Book> topBooks = new ArrayList<>();
		String sql = "SELECT * FROM Books ORDER BY sold_copies DESC LIMIT ?";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

			pstmt.setInt(1, limit);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				Book book = new Book(rs.getInt("id"), rs.getString("title"), rs.getString("author"),
						rs.getInt("physical_copies"), rs.getInt("sold_copies"), rs.getDouble("price"),
						rs.getString("image_path"));
				topBooks.add(book);
			}
		}
		return topBooks;
	}

	public List<String> getAllAuthors() throws SQLException {
		List<String> authors = new ArrayList<>();
		String sql = "SELECT DISTINCT author FROM Books ORDER BY author";
		try (Connection conn = DBConnection.getBookConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				authors.add(rs.getString("author"));
			}
		}
		return authors;
	}

	public List<String> getAllTitles() throws SQLException {
		List<String> titles = new ArrayList<>();
		String sql = "SELECT DISTINCT title FROM Books ORDER BY title";
		try (Connection conn = DBConnection.getBookConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			while (rs.next()) {
				titles.add(rs.getString("title"));
			}
		}
		return titles;
	}

	public List<String> getBookTitlesByAuthor(String author) throws SQLException {
		List<String> titles = new ArrayList<>();
		String sql = "SELECT title FROM Books WHERE author = ? ORDER BY title";
		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, author);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				titles.add(rs.getString("title"));
			}
		}
		return titles;
	}

	public List<String> getAuthorsByBookTitle(String title) throws SQLException {
		List<String> authors = new ArrayList<>();
		String sql = "SELECT author FROM Books WHERE title = ? ORDER BY author";
		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setString(1, title);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				authors.add(rs.getString("author"));
			}
		}
		return authors;
	}

	public boolean checkAvailability(Integer bookId, Integer requestedQuantity) throws SQLException {
		String sql = "SELECT physical_copies FROM Books WHERE id = ?";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, bookId);
			ResultSet rs = pstmt.executeQuery();

			if (rs.next()) {
				int available = rs.getInt("physical_copies");
				return available >= requestedQuantity;
			}
		}
		return false;
	}

	public void updateStock(Integer bookId, Integer quantity) throws SQLException {
		String sql = """
				UPDATE Books
				SET physical_copies = physical_copies - ?,
				    sold_copies = sold_copies + ?
				WHERE id = ? AND physical_copies >= ?
				""";

		try (Connection conn = DBConnection.getBookConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
			pstmt.setInt(1, quantity);
			pstmt.setInt(2, quantity);
			pstmt.setInt(3, bookId);
			pstmt.setInt(4, quantity); // Đảm bảo có đủ sách trong kho

			int rowsAffected = pstmt.executeUpdate();
			if (rowsAffected != 1) {
				throw new SQLException("Failed to update book stock: insufficient physical copies");
			}
		}
	}
}
