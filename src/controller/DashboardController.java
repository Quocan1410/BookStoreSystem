package Controller;

import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import Model.Book;
import Model.BookDAO;
import Model.Payment;
import Model.User;
import Model.UserDAO;
import Model.PaymentDAO;
import Utils.AlertUtil;
import Utils.ImageUtils;

public class DashboardController implements Initializable {
	@FXML
	private Button closeBtn, edit_btn, editProfile_btn, payment_btn, dashboard_btn, bookStore_btn, saveProfile_btn,
			savePayment_btn, import_btn, logoutBtn, seeMore_btn;

	@FXML
	private ImageView book1_image, book2_image, book3_image, book4_image, book5_image;

	@FXML
	private Label book1_name, book2_name, book3_name, book4_name, book5_name, book1_author, book2_author, book3_author,
			book4_author, book5_author, book1_num, book2_num, book3_num, book4_num, book5_num;

	@FXML
	private Label username, cardName, cardNum, expDate, cvv;

	@FXML
	private TextField username_textField, firstName_textField, lastName_textField, email_textField, cardName_textField,
			cardNumber_textField, expDate_textField;

	@FXML
	private PasswordField password_passField, cvv_passField;

	@FXML
	private AnchorPane edit_form, editProfile_form, payment_form, dashboard_form, bookStore_form, bookStore_mainPane;

	@FXML
	private Circle userAvatar;

	private UserDAO userDAO;
	private PaymentDAO paymentDAO;
	private BookDAO bookDAO;
	private User currentUser;
	private String currentAvatarPath;

	private static final String ACTIVE_STYLE = "-fx-border-color: #000; -fx-border-width: 0 2 0 0;";
	private static final String DEFAULT_STYLE = "";

	public DashboardController() {
		this.userDAO = UserDAO.getInstance();
		this.paymentDAO = PaymentDAO.getInstance();
		this.bookDAO = BookDAO.getInstance();
	}

	@FXML
	public void close() {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Close Application");
		alert.setHeaderText(null);
		alert.setContentText("Are you sure you want to exit?");

		if (alert.showAndWait().get() == ButtonType.OK) {
			System.exit(0);
		}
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

				// Show login form
				Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/authentication.fxml"));
				Stage stage = new Stage();
				Scene scene = new Scene(root);
				scene.getStylesheets().add(getClass().getResource("/View/Styles/login.css").toExternalForm());

				stage.initStyle(StageStyle.UNDECORATED);
				stage.setScene(scene);
				stage.show();
			} catch (Exception e) {
				e.printStackTrace();
				AlertUtil.showError("Error during logout: " + e.getMessage());
			}
		}
	}

	private void setupDashboard() {
		displayUsername();
		dashboard_form.setVisible(true);
		bookStore_form.setVisible(false);
		edit_form.setVisible(false);
		loadUserAvatar();
		setupStyles();
	}

	private void setupEventHandlers() {
		saveProfile_btn.setOnAction(e -> saveProfileChanges());
		savePayment_btn.setOnAction(e -> savePaymentChanges());
		import_btn.setOnAction(e -> importAvatar());
		seeMore_btn.setOnAction(e -> switchForm(new ActionEvent(seeMore_btn, null)));
	}

	private void displayUsername() {
		if (currentUser != null) {
			String displayName = currentUser.isAdmin() ? "Admin" : getDisplayName(currentUser);
			username.setText(displayName);
		}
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

				// Disable username editing
				username_textField.setEditable(false);
			}
		} catch (SQLException e) {
			e.printStackTrace();
			AlertUtil.showError("Error loading user data: " + e.getMessage());
		}
	}

	private void loadPaymentData() {
		try {
			Payment payment = paymentDAO.getPaymentInfo(currentUser.getUsername());
			if (payment != null) {
				// Update display labels
				cardName.setText(payment.getCardName());
				cardNum.setText(
						"**** **** **** " + payment.getCardNumber().substring(payment.getCardNumber().length() - 4));
				expDate.setText(payment.getExpirationDate());
				cvv.setText("***");

				// Update input fields
				cardName_textField.setText(payment.getCardName());
				cardNumber_textField.setText(payment.getCardNumber());
				expDate_textField.setText(payment.getExpirationDate());
				cvv_passField.setText(payment.getCvv());
			}
		} catch (SQLException e) {
			e.printStackTrace();
			AlertUtil.showError("Error loading payment data: " + e.getMessage());
		}
	}

	private void saveProfileChanges() {
		String username = username_textField.getText().trim();
		String firstName = firstName_textField.getText().trim();
		String lastName = lastName_textField.getText().trim();
		String email = email_textField.getText().trim();
		String password = password_passField.getText();

		// Validate input
		if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()) {
			AlertUtil.showError("Please fill all fields");
			return;
		}

		try {
			// Create updated user object
			User updatedUser = new User(username, password, email, firstName, lastName);

			// Update in database
			userDAO.updateUser(updatedUser);

			// Update current user
			currentUser = updatedUser;

			// Update display
			displayUsername();

			AlertUtil.showSuccess("Profile updated successfully!");
		} catch (SQLException e) {
			e.printStackTrace();
			AlertUtil.showError("Error updating profile: " + e.getMessage());
		}
	}

	private void savePaymentChanges() {
		String cardNameStr = cardName_textField.getText().trim();
		String cardNumberStr = cardNumber_textField.getText().trim();
		String expDateStr = expDate_textField.getText().trim();
		String cvvStr = cvv_passField.getText().trim();

		// Validate input
		if (cardNameStr.isEmpty() || cardNumberStr.isEmpty() || expDateStr.isEmpty() || cvvStr.isEmpty()) {
			AlertUtil.showError("Please fill all fields");
			return;
		}

		// Validate card number format
		if (!cardNumberStr.matches("\\d{16}")) {
			AlertUtil.showError("Card number must be 16 digits");
			return;
		}

		// Validate expiration date format (MM/YY)
		if (!expDateStr.matches("\\d{2}/\\d{2}")) {
			AlertUtil.showError("Expiration date must be in MM/YY format");
			return;
		}

		// Validate CVV
		if (!cvvStr.matches("\\d{3}")) {
			AlertUtil.showError("CVV must be 3 digits");
			return;
		}

		try {
			Payment payment = new Payment(null, currentUser.getUsername(), cardNameStr, cardNumberStr, expDateStr,
					cvvStr);
			paymentDAO.savePaymentInfo(payment);

			// Update display
			cardName.setText(cardNameStr);
			cardNum.setText("**** **** **** " + cardNumberStr.substring(12));
			expDate.setText(expDateStr);
			cvv.setText("***");

			AlertUtil.showSuccess("Payment information updated successfully!");
		} catch (SQLException e) {
			e.printStackTrace();
			AlertUtil.showError("Error updating payment info: " + e.getMessage());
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

	private void importAvatar() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Select Avatar Image");
		fileChooser.getExtensionFilters()
				.add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

		File selectedFile = fileChooser.showOpenDialog(import_btn.getScene().getWindow());
		if (selectedFile != null) {
			try {
				// Delete old avatar if exists
				if (currentAvatarPath != null) {
					ImageUtils.deleteImage(currentAvatarPath);
				}

				// Save new avatar
				String avatarPath = ImageUtils.saveUserImage(selectedFile, currentUser.getUsername());
				if (avatarPath != null) {
					// Update database
					userDAO.updateUserAvatar(currentUser.getUsername(), avatarPath);

					// Update UI
					currentAvatarPath = avatarPath;
					Image image = new Image(ImageUtils.getImageUrl(avatarPath));
					userAvatar.setFill(new ImagePattern(image));

					AlertUtil.showSuccess("Avatar updated successfully!");
				} else {
					AlertUtil.showError("Failed to save image");
				}
			} catch (Exception e) {
				e.printStackTrace();
				AlertUtil.showError("Error updating avatar: " + e.getMessage());
			}
		}
	}

	private void setupStyles() {
		dashboard_btn.setStyle(ACTIVE_STYLE);
		bookStore_btn.setStyle(DEFAULT_STYLE);
	}

//	private void loadTopBooks() {
//		try {
//			List<Book> topBooks = bookDAO.getTopSellingBooks(5);
//
//			ImageView[] bookImages = { book1_image, book2_image, book3_image, book4_image, book5_image };
//			Label[] bookNames = { book1_name, book2_name, book3_name, book4_name, book5_name };
//
//			for (int i = 0; i < 5; i++) {
//				bookImages[i].setImage(null);
//				bookNames[i].setText("");
//			}
//
//			for (int i = 0; i < topBooks.size() && i < 5; i++) {
//				Book book = topBooks.get(i);
//				bookNames[i].setText(book.getTitle());
//
//				if (book.getImage() != null && !book.getImage().isEmpty()) {
//					try {
//						String imageUrl = ImageUtils.getImageUrl(book.getImage());
//						Image image = new Image(imageUrl, bookImages[i].getFitWidth(), bookImages[i].getFitHeight(),
//								true, true);
//						bookImages[i].setImage(image);
//					} catch (Exception e) {
//						System.err.println("Error loading image for book: " + book.getTitle());
//						e.printStackTrace();
//					}
//				} else {
//				}
//			}
//		} catch (SQLException e) {
//			e.printStackTrace();
//			AlertUtil.showError("Error loading top books: " + e.getMessage());
//		}
//	}

	// Trong DashboardController.java
	private void loadTopBooks() {
		try {
			List<Book> topBooks = bookDAO.getTopSellingBooks(5);

			Label[] nameLabels = { book1_name, book2_name, book3_name, book4_name, book5_name };
			Label[] authorLabels = { book1_author, book2_author, book3_author, book4_author, book5_author };
			Label[] numLabels = { book1_num, book2_num, book3_num, book4_num, book5_num };

			for (int i = 0; i < 5; i++) {
				nameLabels[i].setText("");
				authorLabels[i].setText("");
				numLabels[i].setText("");
			}

			for (int i = 0; i < topBooks.size() && i < 5; i++) {
				Book book = topBooks.get(i);
				nameLabels[i].setText(book.getTitle());
				authorLabels[i].setText(book.getAuthor());
				numLabels[i].setText("Sold: " + book.getSoldCopies());
			}
		} catch (SQLException e) {
			AlertUtil.showError("Error loading top books: " + e.getMessage());
		}
	}

	@Override
	public void initialize(URL url, ResourceBundle rb) {
		currentUser = userDAO.getCurrentUser();
		if (currentUser != null) {
			setupDashboard();
			setupEventHandlers();
			loadTopBooks();
			setupStyles();
		}
	}
}
