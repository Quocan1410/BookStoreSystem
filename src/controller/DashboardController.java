package Controller;

import Model.*;
import Utils.AlertUtil;
import Utils.DBConnection;
import Utils.ImageUtils;

import java.io.*;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class DashboardController implements Initializable {
	@FXML
	private Button closeBtn, edit_btn, editProfile_btn, payment_btn, dashboard_btn, bookStore_btn, saveProfile_btn,
			savePayment_btn, import_btn, logoutBtn, seeMore_btn, addBtn, deleteBtn, paymentBtn, exportBtn;

	@FXML
	private ComboBox<String> bookName_choose;

	@FXML
	private TextField quantity;

	@FXML
	private TableView<ShoppingCartItem> cartTableView;

	@FXML
	private TableColumn<ShoppingCartItem, String> cart_col_title, cart_col_author;

	@FXML
	private TableColumn<ShoppingCartItem, Integer> cart_col_quantity;

	@FXML
	private TableColumn<ShoppingCartItem, Double> cart_col_price;

	@FXML
	private TableColumn<ShoppingCartItem, LocalDateTime> cart_col_purchasedDate;

	@FXML
	private Label username, cardName, cardNum, expDate, cvv, totalPriceLabel;

	@FXML
	private Label book1_name, book2_name, book3_name, book4_name, book5_name, book1_author, book2_author, book3_author,
			book4_author, book5_author, book1_num, book2_num, book3_num, book4_num, book5_num;

	@FXML
	private TextField username_textField, firstName_textField, lastName_textField, email_textField, cardName_textField,
			cardNumber_textField, expDate_textField;

	@FXML
	private PasswordField password_passField, cvv_passField;

	@FXML
	private AnchorPane edit_form, editProfile_form, payment_form, dashboard_form, bookStore_form;

	@FXML
	private Circle userAvatar;

	private UserDAO userDAO;
	private PaymentDAO paymentDAO;
	private CartDAO cartDAO;
	private BookDAO bookDAO;
	private User currentUser;
	private String currentAvatarPath;

	private static final String ACTIVE_STYLE = "-fx-border-color: #000; -fx-border-width: 0 2 0 0;";
	private static final String DEFAULT_STYLE = "";

	public DashboardController() {
		this.userDAO = UserDAO.getInstance();
		this.paymentDAO = PaymentDAO.getInstance();
		this.bookDAO = BookDAO.getInstance();
		this.cartDAO = CartDAO.getInstance();
	}

	@Override
	public void initialize(URL url, ResourceBundle rb) {
		currentUser = userDAO.getCurrentUser();
		if (currentUser != null) {
			setupDashboard();
			setupQuantityInput();
			setupBookChoices();
			setupCartTable();
			setupEventHandlers();
			setupPaymentFieldValidation();
			loadTopBooks();
			setupStyles();
		}
	}

	private void setupDashboard() {
		displayUsername();
		dashboard_form.setVisible(true);
		bookStore_form.setVisible(false);
		edit_form.setVisible(false);
		loadUserAvatar();
	}

	private void setupQuantityInput() {
		// Only allow numeric input
		quantity.textProperty().addListener((observable, oldValue, newValue) -> {
			if (!newValue.matches("\\d*")) {
				quantity.setText(newValue.replaceAll("[^\\d]", ""));
			}
		});
		quantity.setText("1");
	}

	private void setupCartTable() {
		cart_col_title.setCellValueFactory(cellData -> {
			try {
				Book book = bookDAO.getBookById(cellData.getValue().getBookId());
				return new SimpleStringProperty(book.getTitle());
			} catch (SQLException e) {
				return new SimpleStringProperty("Error");
			}
		});

		cart_col_author.setCellValueFactory(cellData -> {
			try {
				Book book = bookDAO.getBookById(cellData.getValue().getBookId());
				return new SimpleStringProperty(book.getAuthor());
			} catch (SQLException e) {
				return new SimpleStringProperty("Error");
			}
		});

		cart_col_quantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));

		cart_col_price.setCellValueFactory(cellData -> {
			try {
				Book book = bookDAO.getBookById(cellData.getValue().getBookId());
				double total = book.getPrices() * cellData.getValue().getQuantity();
				return new SimpleDoubleProperty(total).asObject();
			} catch (SQLException e) {
				return new SimpleDoubleProperty(0.0).asObject();
			}
		});

		cart_col_purchasedDate.setCellValueFactory(new PropertyValueFactory<>("addedTime"));

		loadCartItems();
		updateTotalPrice();
	}

	private void setupEventHandlers() {
		addBtn.setOnAction(e -> handleAddToCart());
		deleteBtn.setOnAction(e -> handleDeleteFromCart());
		paymentBtn.setOnAction(e -> handlePayment());
		exportBtn.setOnAction(e -> handleExportOrders());
		saveProfile_btn.setOnAction(e -> saveProfileChanges());
		savePayment_btn.setOnAction(e -> savePaymentChanges());
		import_btn.setOnAction(e -> importAvatar());
	}

	private void setupBookChoices() {
		try {
			List<Book> allBooks = bookDAO.getAllBooks();
			Set<String> allTitles = new HashSet<>(allBooks.stream().map(Book::getTitle).collect(Collectors.toList()));

			bookName_choose.getItems().clear();
			bookName_choose.getItems().addAll(allTitles);
		} catch (SQLException e) {
			AlertUtil.showError("Error loading book choices: " + e.getMessage());
		}
	}
//
//	@FXML
//	private void handleAddToCart() {
//		String selectedTitle = bookName_choose.getValue();
//
//		if (selectedTitle == null) {
//			AlertUtil.showError("Please select a book");
//			return;
//		}
//
//		int quantityValue;
//		try {
//			quantityValue = Integer.parseInt(quantity.getText());
//			if (quantityValue <= 0) {
//				AlertUtil.showError("Quantity must be greater than 0");
//				return;
//			}
//		} catch (NumberFormatException e) {
//			AlertUtil.showError("Please enter a valid quantity");
//			return;
//		}
//
//		try {
//			List<Book> books = bookDAO.getAllBooks().stream().filter(b -> b.getTitle().equals(selectedTitle))
//					.collect(Collectors.toList());
//
//			if (books.isEmpty()) {
//				AlertUtil.showError("Book not found");
//				return;
//			}
//
//			Book selectedBook = books.get(0);
//
//			if (!bookDAO.checkAvailability(selectedBook.getBookID(), quantityValue)) {
//				AlertUtil.showError("Not enough copies available");
//				return;
//			}
//
//			cartDAO.addToCart(currentUser.getUsername(), selectedBook.getBookID(), quantityValue);
//			loadCartItems();
//			updateTotalPrice();
//			quantity.setText("1");
//			AlertUtil.showSuccess("Book added to cart");
//
//		} catch (SQLException e) {
//			AlertUtil.showError("Error adding to cart: " + e.getMessage());
//		}
//	}

	@FXML
	private void handleAddToCart() {
		String selectedTitle = bookName_choose.getValue();

		if (selectedTitle == null) {
			AlertUtil.showError("Please select a book");
			return;
		}

		int quantityValue;
		try {
			quantityValue = Integer.parseInt(quantity.getText());
			if (quantityValue <= 0) {
				AlertUtil.showError("Quantity must be greater than 0");
				return;
			}
		} catch (NumberFormatException e) {
			AlertUtil.showError("Please enter a valid quantity");
			return;
		}

		try {
			List<Book> books = bookDAO.getAllBooks().stream().filter(b -> b.getTitle().equals(selectedTitle))
					.collect(Collectors.toList());

			if (books.isEmpty()) {
				AlertUtil.showError("Book not found");
				return;
			}

			Book selectedBook = books.get(0);

			// Kiểm tra số lượng physical copies
			if (quantityValue > selectedBook.getPhysicalCopies()) {
				AlertUtil.showError("Cannot add more books than physical copies available. " + "Available copies: "
						+ selectedBook.getPhysicalCopies());
				return;
			}

			cartDAO.addToCart(currentUser.getUsername(), selectedBook.getBookID(), quantityValue);
			loadCartItems();
			updateTotalPrice();
			quantity.setText("1");
			AlertUtil.showSuccess("Book added to cart");

		} catch (SQLException e) {
			AlertUtil.showError("Error adding to cart: " + e.getMessage());
		}
	}

	@FXML
	private void handleDeleteFromCart() {
		ShoppingCartItem selectedItem = cartTableView.getSelectionModel().getSelectedItem();
		if (selectedItem == null) {
			AlertUtil.showError("Please select an item to delete");
			return;
		}

		try {
			cartDAO.removeFromCart(selectedItem.getId());
			loadCartItems();
			updateTotalPrice();
			AlertUtil.showSuccess("Item removed from cart");
		} catch (SQLException e) {
			AlertUtil.showError("Error removing item from cart: " + e.getMessage());
		}
	}

	@FXML
	private void handlePayment() {
		try (Connection conn = DBConnection.getUserConnection()) {
			if (!cartDAO.validateCartItems(currentUser.getUsername(), conn)) {
				AlertUtil.showError("Some items in your cart are no longer available.");
				return;
			}

			double total = cartDAO.calculateTotal(currentUser.getUsername());
			Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
			confirm.setTitle("Confirm Purchase");
			confirm.setHeaderText("Total Amount: $" + String.format("%.2f", total));
			confirm.setContentText("Do you want to proceed with the purchase?");

			if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
				Payment payment = paymentDAO.getPaymentInfo(currentUser.getUsername());
				if (payment == null) {
					AlertUtil.showError("Please add payment information before checkout.");
					return;
				}

				if (!validatePaymentInfo(payment)) {
					return;
				}

				// Process checkout
				cartDAO.processCheckout(currentUser.getUsername());
				loadCartItems();
				updateTotalPrice();

				// Ask user if they want to export invoice
				Alert invoiceAlert = new Alert(Alert.AlertType.CONFIRMATION);
				invoiceAlert.setTitle("Export Invoice");
				invoiceAlert.setHeaderText("Payment successful!");
				invoiceAlert.setContentText("Would you like to export the invoice?");

				if (invoiceAlert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
					exportInvoice();
				} else {
					AlertUtil.showSuccess("Payment successful!");
				}
			}
		} catch (SQLException e) {
			AlertUtil.showError("Database error during checkout: " + e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			AlertUtil.showError("An unexpected error occurred: " + e.getMessage());
			e.printStackTrace();
		}
	}

	private void exportInvoice() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Save Invoice");
		fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
		fileChooser.setInitialFileName(
				"invoice_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv");

		File file = fileChooser.showSaveDialog(exportBtn.getScene().getWindow());
		if (file != null) {
			try {
				List<Order> recentOrders = OrderDAO.getInstance().getRecentOrders(currentUser.getUsername());
				if (recentOrders.isEmpty()) {
					AlertUtil.showError("No recent orders found");
					return;
				}

				try (PrintWriter writer = new PrintWriter(file)) {
					// Write header
					writer.println("Invoice");
					writer.println(
							"Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
					writer.println("Customer: " + currentUser.getFirstName() + " " + currentUser.getLastName());
					writer.println();
					writer.println("Book Title,Author,Quantity,Price,Total");

					double grandTotal = 0;

					// Write order details
					for (Order order : recentOrders) {
						Book book = BookDAO.getInstance().getBookById(order.getBookId());
						double total = order.getPrice() * order.getQuantity();
						grandTotal += total;

						writer.println(String.format("\"%s\",\"%s\",%d,%.2f,%.2f", book.getTitle(), book.getAuthor(),
								order.getQuantity(), order.getPrice(), total));
					}

					// Write totals
					writer.println();
					writer.println("Grand Total:,,,," + String.format("%.2f", grandTotal));
				}

				AlertUtil.showSuccess("Invoice exported successfully!");
			} catch (IOException | SQLException e) {
				AlertUtil.showError("Error exporting invoice: " + e.getMessage());
			}
		}
	}

	private boolean validatePaymentInfo(Payment payment) {
		// Validate card name
		if (payment.getCardName().trim().isEmpty()) {
			AlertUtil.showError("Please enter the cardholder name");
			return false;
		}

		// Validate card number
		if (payment.getCardNumber().trim().isEmpty()) {
			AlertUtil.showError("Please enter the card number");
			return false;
		}
		if (!payment.getCardNumber().matches("\\d{16}")) {
			AlertUtil.showError("Card number must be 16 digits without spaces or dashes");
			return false;
		}

		// Validate expiry date
		if (payment.getExpirationDate().trim().isEmpty()) {
			AlertUtil.showError("Please enter the expiration date");
			return false;
		}
		if (!payment.getExpirationDate().matches("\\d{2}/\\d{2}")) {
			AlertUtil.showError("Expiration date must be in MM/YY format (e.g., 12/24)");
			return false;
		}

		try {
			String[] expiryParts = payment.getExpirationDate().split("/");
			int month = Integer.parseInt(expiryParts[0]);
			int year = 2000 + Integer.parseInt(expiryParts[1]);

			if (month < 1 || month > 12) {
				AlertUtil.showError("Invalid month in expiration date (must be 01-12)");
				return false;
			}

			java.time.YearMonth expiry = java.time.YearMonth.of(year, month);
			java.time.YearMonth now = java.time.YearMonth.now();

			if (expiry.isBefore(now)) {
				AlertUtil.showError("Card has expired. Please use a valid card");
				return false;
			}
		} catch (Exception e) {
			AlertUtil.showError("Invalid expiration date format");
			return false;
		}

		// Validate CVV
		if (payment.getCvv().trim().isEmpty()) {
			AlertUtil.showError("Please enter the CVV");
			return false;
		}
		if (!payment.getCvv().matches("\\d{3}")) {
			AlertUtil.showError("CVV must be 3 digits");
			return false;
		}

		return true;
	}

	private void setupPaymentFieldValidation() {
		// Card number validation (only digits)
		cardNumber_textField.textProperty().addListener((obs, oldVal, newVal) -> {
			if (!newVal.matches("\\d*")) {
				cardNumber_textField.setText(newVal.replaceAll("[^\\d]", ""));
			}
			if (newVal.length() > 16) {
				cardNumber_textField.setText(oldVal);
			}
		});

		// Expiry date format validation (MM/YY)
		expDate_textField.textProperty().addListener((obs, oldVal, newVal) -> {
			if (!newVal.matches("\\d*/?\\d*")) {
				expDate_textField.setText(oldVal);
				return;
			}

			if (newVal.length() == 2 && oldVal.length() == 1) {
				expDate_textField.setText(newVal + "/");
			}

			if (newVal.length() > 5) {
				expDate_textField.setText(oldVal);
			}
		});

		// CVV validation (only digits)
		cvv_passField.textProperty().addListener((obs, oldVal, newVal) -> {
			if (!newVal.matches("\\d*")) {
				cvv_passField.setText(newVal.replaceAll("[^\\d]", ""));
			}
			if (newVal.length() > 3) {
				cvv_passField.setText(oldVal);
			}
		});
	}

	private void loadCartItems() {
		try {
			List<ShoppingCartItem> items = cartDAO.getCartItems(currentUser.getUsername());
			cartTableView.getItems().clear();
			cartTableView.getItems().addAll(items);
		} catch (SQLException e) {
			AlertUtil.showError("Error loading cart items: " + e.getMessage());
		}
	}

	private void updateTotalPrice() {
		try {
			double total = cartDAO.calculateTotal(currentUser.getUsername());
			totalPriceLabel.setText(String.format("$%.2f", total));
		} catch (SQLException e) {
			AlertUtil.showError("Error calculating total: " + e.getMessage());
		}
	}

	@FXML
	private void handleExportOrders() {
		try {
			// Check if there are items in cart
			List<ShoppingCartItem> cartItems = cartDAO.getCartItems(currentUser.getUsername());
			if (!cartItems.isEmpty()) {
				AlertUtil.showError("Please complete the payment before exporting the invoice.");
				return;
			}

			// Proceed with export
			FileChooser fileChooser = new FileChooser();
			fileChooser.setTitle("Export Orders");
			fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
			fileChooser.setInitialFileName(
					"orders_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv");

			File file = fileChooser.showSaveDialog(exportBtn.getScene().getWindow());
			if (file != null) {
				try (PrintWriter writer = new PrintWriter(file)) {
					writer.println("Order History");
					writer.println("Customer: " + currentUser.getFirstName() + " " + currentUser.getLastName());
					writer.println();
					writer.println("Order Number,Date,Book Title,Author,Quantity,Price,Total");

					List<Order> orders = OrderDAO.getInstance().getAllOrders().stream()
							.filter(order -> order.getUsername().equals(currentUser.getUsername()))
							.sorted((o1, o2) -> o2.getPurchaseDate().compareTo(o1.getPurchaseDate()))
							.collect(Collectors.toList());

					for (Order order : orders) {
						Book book = BookDAO.getInstance().getBookById(order.getBookId());
						double total = order.getPrice() * order.getQuantity();

						writer.println(String.format("%d,%s,\"%s\",\"%s\",%d,%.2f,%.2f", order.getId(),
								order.getPurchaseDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
								book.getTitle(), book.getAuthor(), order.getQuantity(), order.getPrice(), total));
					}
				}
				AlertUtil.showSuccess("Orders history exported successfully!");
			}
		} catch (IOException | SQLException e) {
			AlertUtil.showError("Error exporting orders: " + e.getMessage());
		}
	}

	private void displayUsername() {
		String displayName = currentUser.isAdmin() ? "Admin" : getDisplayName(currentUser);
		username.setText(displayName);
	}

	private String getDisplayName(User user) {
		if (user.getFirstName() != null && !user.getFirstName().isEmpty() && user.getLastName() != null
				&& !user.getLastName().isEmpty()) {
			return capitalize(user.getFirstName()) + " " + capitalize(user.getLastName());
		}
		return capitalize(user.getUsername());
	}

	private String capitalize(String str) {
		return str == null || str.isEmpty() ? str : str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
	}

	private void loadUserData() {
		try {
			User user = userDAO.getUserByUsername(currentUser.getUsername());
			if (user != null) {
				username_textField.setText(user.getUsername());
				firstName_textField.setText(user.getFirstName());
				lastName_textField.setText(user.getLastName());
				email_textField.setText(user.getEmail());
				password_passField.setText(user.getPassword());
				username_textField.setEditable(false);
			}
		} catch (SQLException e) {
			AlertUtil.showError("Error loading user data: " + e.getMessage());
		}
	}

	private void loadUserAvatar() {
		try {
			String avatarPath = userDAO.getUserAvatar(currentUser.getUsername());
			if (avatarPath != null) {
				currentAvatarPath = avatarPath;
				Image image = new Image(ImageUtils.getImageUrl(avatarPath));
				userAvatar.setFill(new ImagePattern(image));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	@FXML
	private void importAvatar() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Select Avatar Image");
		fileChooser.getExtensionFilters()
				.add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

		File selectedFile = fileChooser.showOpenDialog(import_btn.getScene().getWindow());
		if (selectedFile != null) {
			try {
				if (currentAvatarPath != null) {
					ImageUtils.deleteImage(currentAvatarPath);
				}

				String avatarPath = ImageUtils.saveUserImage(selectedFile, currentUser.getUsername());
				if (avatarPath != null) {
					userDAO.updateUserAvatar(currentUser.getUsername(), avatarPath);
					currentAvatarPath = avatarPath;
					Image image = new Image(ImageUtils.getImageUrl(avatarPath));
					userAvatar.setFill(new ImagePattern(image));
					AlertUtil.showSuccess("Avatar updated successfully!");
				} else {
					AlertUtil.showError("Failed to save image");
				}
			} catch (Exception e) {
				AlertUtil.showError("Error updating avatar: " + e.getMessage());
			}
		}
	}

	@FXML
	private void saveProfileChanges() {
		try {
			User updatedUser = new User(username_textField.getText(), password_passField.getText(),
					email_textField.getText(), firstName_textField.getText(), lastName_textField.getText());
			userDAO.updateUser(updatedUser);
			currentUser = updatedUser;
			displayUsername();
			AlertUtil.showSuccess("Profile updated successfully!");
		} catch (SQLException e) {
			AlertUtil.showError("Error updating profile: " + e.getMessage());
		}
	}

	@FXML
	private void savePaymentChanges() {
		Payment payment = new Payment(null, currentUser.getUsername(), cardName_textField.getText(),
				cardNumber_textField.getText(), expDate_textField.getText(), cvv_passField.getText());

		try {
			paymentDAO.savePaymentInfo(payment);
			loadPaymentData();
			AlertUtil.showSuccess("Payment information updated successfully!");
		} catch (SQLException e) {
			AlertUtil.showError("Error updating payment info: " + e.getMessage());
		}
	}

	private void loadPaymentData() {
		try {
			Payment payment = paymentDAO.getPaymentInfo(currentUser.getUsername());
			if (payment != null) {
				cardName.setText(payment.getCardName());
				cardNum.setText("**** **** **** " + payment.getCardNumber().substring(12));
				expDate.setText(payment.getExpirationDate());
				cvv.setText("***");

				cardName_textField.setText(payment.getCardName());
				cardNumber_textField.setText(payment.getCardNumber());
				expDate_textField.setText(payment.getExpirationDate());
				cvv_passField.setText(payment.getCvv());
			}
		} catch (SQLException e) {
			AlertUtil.showError("Error loading payment data: " + e.getMessage());
		}
	}

	private void loadTopBooks() {
		try {
			List<Book> topBooks = bookDAO.getTopSellingBooks(5);
			Label[] nameLabels = { book1_name, book2_name, book3_name, book4_name, book5_name };
			Label[] authorLabels = { book1_author, book2_author, book3_author, book4_author, book5_author };
			Label[] numLabels = { book1_num, book2_num, book3_num, book4_num, book5_num };

			for (int i = 0; i < nameLabels.length; i++) {
				if (i < topBooks.size()) {
					Book book = topBooks.get(i);
					nameLabels[i].setText(book.getTitle());
					authorLabels[i].setText(book.getAuthor());
					numLabels[i].setText("Sold: " + book.getSoldCopies());
				} else {
					nameLabels[i].setText("");
					authorLabels[i].setText("");
					numLabels[i].setText("");
				}
			}
		} catch (SQLException e) {
			AlertUtil.showError("Error loading top books: " + e.getMessage());
		}
	}

	private void setupStyles() {
		dashboard_btn.setStyle(ACTIVE_STYLE);
		bookStore_btn.setStyle(DEFAULT_STYLE);
	}

	@FXML
	public void close() {
		System.exit(0);
	}

	@FXML
	public void switchForm(ActionEvent event) {
		if (event.getSource() == edit_btn) {
			dashboard_form.setVisible(false);
			bookStore_form.setVisible(false);
			edit_form.setVisible(true);
			editProfile_form.setVisible(true);
			payment_form.setVisible(false);
			loadUserData();
		} else if (event.getSource() == dashboard_btn) {
			edit_form.setVisible(false);
			bookStore_form.setVisible(false);
			dashboard_form.setVisible(true);
			dashboard_btn.setStyle(ACTIVE_STYLE);
			bookStore_btn.setStyle(DEFAULT_STYLE);
		} else if (event.getSource() == bookStore_btn || event.getSource() == seeMore_btn) {
			dashboard_form.setVisible(false);
			edit_form.setVisible(false);
			bookStore_form.setVisible(true);
			dashboard_btn.setStyle(DEFAULT_STYLE);
			bookStore_btn.setStyle(ACTIVE_STYLE);
		} else if (event.getSource() == editProfile_btn) {
			editProfile_form.setVisible(true);
			payment_form.setVisible(false);
			loadUserData();
		} else if (event.getSource() == payment_btn) {
			editProfile_form.setVisible(false);
			payment_form.setVisible(true);
			loadPaymentData();
		}
	}

	private double x = 0;
	private double y = 0;

	@FXML
	public void logout() {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Logout");
		alert.setHeaderText(null);
		alert.setContentText("Are you sure you want to logout?");

		if (alert.showAndWait().get() == ButtonType.OK) {
			try {
				// Hide current window
				logoutBtn.getScene().getWindow().hide();

				// Load login scene
				Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/authentication.fxml"));
				Stage stage = new Stage();
				Scene scene = new Scene(root);

				scene.getStylesheets().add(getClass().getResource("/View/Styles/login.css").toExternalForm());

				stage.initStyle(StageStyle.UNDECORATED);
				stage.setScene(scene);

				root.setOnMousePressed(event -> {
					x = event.getSceneX();
					y = event.getSceneY();
				});

				root.setOnMouseDragged(event -> {
					stage.setX(event.getScreenX() - x);
					stage.setY(event.getScreenY() - y);
					stage.setOpacity(0.8);
				});

				root.setOnMouseReleased(event -> stage.setOpacity(1.0));

				// Show login window
				stage.show();

			} catch (Exception e) {
				e.printStackTrace();
				AlertUtil.showError("Error during logout: " + e.getMessage());
			}
		}
	}
}