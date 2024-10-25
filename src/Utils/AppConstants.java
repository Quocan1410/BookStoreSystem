package Utils;

public class AppConstants {
	// Admin credentials
	public static final String ADMIN_USERNAME = "admin";
	public static final String ADMIN_PASSWORD = "reading_admin";
	public static final String ADMIN_EMAIL = "admin@bookstore.com";
	public static final String ADMIN_FIRST_NAME = "Admin";
	public static final String ADMIN_LAST_NAME = "Admin";

	public static final String USERS_DB_PATH = "Users.db";
	public static final String BOOKS_DB_PATH = "Books.db";

	// User validation
	public static final int MIN_PASSWORD_LENGTH = 6;

	// UI constants
	public static final String ACTIVE_STYLE = "-fx-border-color: #000; -fx-border-width: 0 2 0 0;";
	public static final String DEFAULT_STYLE = "";

	private AppConstants() {
	}
}
