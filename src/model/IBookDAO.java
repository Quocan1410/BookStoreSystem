package Model;

import java.sql.SQLException;
import java.util.List;

public interface IBookDAO {
	void insertBook(Book book) throws SQLException;

	void updateBook(Book book) throws SQLException;

	void deleteBook(Integer id) throws SQLException;

	Book getBookById(Integer id) throws SQLException;

	List<Book> getAllBooks() throws SQLException;

	void saveBookImage(Integer bookId, String imagePath) throws SQLException;
}
