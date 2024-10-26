package Controller;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import Model.User;
import Model.UserDAO;
import Utils.AlertUtil;
import Utils.DBConnection;

public class AuthenticationController implements Initializable {
	@FXML
	private Button closeBtn, forgotPassword_btn, login_btn, newPassword_btn, signUp_btn;

	@FXML
	private Hyperlink forgotPassword_createAccount, login_createAccount, login_forgotPassword,
			newPassword_createAccount, signUp_haveAccount;

	@FXML
	private TextField forgotPassword_email, forgotPassword_username, login_username, login_showPassword, signUp_email,
			signUp_username, signUp_firstName, signUp_lastName;

	@FXML
	private PasswordField login_password, newPassword_confirmPassword, newPassword_password, signUp_confirmPassword,
			signUp_password;

	@FXML
	private CheckBox login_selectShowPassword;

	@FXML
	private AnchorPane forgotPassword_form, login_form, newPassword_form, signUp_form;

	private UserDAO userDAO;
	private String tempUsername, tempEmail;
	private double x = 0, y = 0;

	public AuthenticationController() {
		this.userDAO = UserDAO.getInstance();
	}

	@FXML
	public void close() {
		System.exit(0);
	}

	@FXML
	public void signIn() {
	    String username = login_username.getText().trim();
	    String password = login_selectShowPassword.isSelected() ? 
	                     login_showPassword.getText().trim() : 
	                     login_password.getText().trim();

	    if (username.isEmpty() || password.isEmpty()) {
	        AlertUtil.showError("Please enter both username and password");
	        return;
	    }

	    try {
	        if (userDAO.validateLogin(username, password)) {
	            // Show welcome message
	            showWelcomeMessage(username);
	            
	            // Hide login window
	            login_btn.getScene().getWindow().hide();

	            // Choose FXML based on user type
	            String fxmlPath = username.equals("admin") ? "/View/Fxml/admin.fxml" : "/View/Fxml/bookStore.fxml";
	            String cssPath = username.equals("admin") ? "/View/Styles/admin.css" : "/View/Styles/bookStore.css";
	            String title = username.equals("admin") ? "Admin Dashboard" : "Bookstore";

	            openNewScene(fxmlPath, cssPath, title);
	        } else {
	            AlertUtil.showError("Invalid username or password");
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        AlertUtil.showError("Error during login: " + e.getMessage());
	    }
	}

	// Add this new method
	private void showWelcomeMessage(String username) {
	    try {
	        User user = userDAO.getUserByUsername(username);
	        if (user != null) {
	            String welcomeMessage;
	            if (username.equals("admin")) {
	                welcomeMessage = "Welcome, Admin";
	            } else {
	                String fullName = user.getFirstName() + " " + user.getLastName();
	                welcomeMessage = "Welcome, " + fullName;
	            }
	            
	            Alert welcome = new Alert(Alert.AlertType.INFORMATION);
	            welcome.setTitle("Welcome");
	            welcome.setHeaderText(null);
	            welcome.setContentText(welcomeMessage);
	            welcome.showAndWait();
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

	// Add this method to UserDAO class
	public User getUserByUsername(String username) throws SQLException {
	    String sql = "SELECT * FROM Users WHERE username = ?";
	    try (Connection conn = DBConnection.getUserConnection();
	         PreparedStatement pstmt = conn.prepareStatement(sql)) {
	        pstmt.setString(1, username);
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                return new User(
	                    rs.getString("username"),
	                    rs.getString("password"),
	                    rs.getString("email"),
	                    rs.getString("firstName"),
	                    rs.getString("lastName")
	                );
	            }
	        }
	    }
	    return null;
	}

	private void openNewScene(String fxmlPath, String cssPath, String title) {
		try {
			Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
			Stage stage = new Stage();
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource(cssPath).toExternalForm());

			setupDraggableStage(root, stage);

			stage.initStyle(StageStyle.UNDECORATED);
			stage.setScene(scene);
			stage.setTitle(title);
			stage.show();
		} catch (Exception e) {
			e.printStackTrace();
			AlertUtil.showError("Error loading " + title + ": " + e.getMessage());
		}
	}

	private void setupDraggableStage(Parent root, Stage stage) {
		root.setOnMousePressed(e -> {
			x = e.getSceneX();
			y = e.getSceneY();
		});

		root.setOnMouseDragged(e -> {
			stage.setX(e.getScreenX() - x);
			stage.setY(e.getScreenY() - y);
			stage.setOpacity(0.8);
		});

		root.setOnMouseReleased(e -> stage.setOpacity(1));
	}

	@FXML
	public void showPassword() {
		if (login_selectShowPassword.isSelected()) {
			login_showPassword.setText(login_password.getText());
			login_showPassword.setVisible(true);
			login_password.setVisible(false);
		} else {
			login_password.setText(login_showPassword.getText());
			login_showPassword.setVisible(false);
			login_password.setVisible(true);
		}
	}

	@FXML
	public void signUp() {
		String username = signUp_username.getText().trim();
		String firstName = signUp_firstName.getText().trim();
		String lastName = signUp_lastName.getText().trim();
		String password = signUp_password.getText();
		String confirmPassword = signUp_confirmPassword.getText();
		String email = signUp_email.getText().trim();

		try {
			// Validate input
			if (username.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || password.isEmpty()
					|| confirmPassword.isEmpty() || email.isEmpty()) {
				AlertUtil.showError("All fields are required");
				return;
			}

			if (!password.equals(confirmPassword)) {
				AlertUtil.showError("Passwords do not match");
				return;
			}

			if (password.length() < 6) {
				AlertUtil.showError("Password must be at least 6 characters");
				return;
			}

			// Create and register new user
			User newUser = new User(username, password, email, firstName, lastName);
			userDAO.registerUser(newUser);

			AlertUtil.showSuccess("Registration successful!");
			switchToLoginForm();
			clearSignUpFields();

		} catch (Exception e) {
			e.printStackTrace();
			AlertUtil.showError("Registration failed: " + e.getMessage());
		}
	}

	@FXML
	public void forgotPassword() {
		String username = forgotPassword_username.getText().trim();
		String email = forgotPassword_email.getText().trim();

		if (username.isEmpty() || email.isEmpty()) {
			AlertUtil.showError("Please fill all fields");
			return;
		}

		try {
			if (userDAO.checkForgotPassword(username, email)) {
				tempUsername = username;
				tempEmail = email;
				showNewPasswordForm();
				clearForgotPasswordFields();
			} else {
				AlertUtil.showError("Invalid username or email");
			}
		} catch (Exception e) {
			e.printStackTrace();
			AlertUtil.showError("Error processing request: " + e.getMessage());
		}
	}

	@FXML
	public void saveNewPassword() {
		String newPassword = newPassword_password.getText();
		String confirmPassword = newPassword_confirmPassword.getText();

		if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
			AlertUtil.showError("Please fill all fields");
			return;
		}

		if (!newPassword.equals(confirmPassword)) {
			AlertUtil.showError("Passwords do not match");
			return;
		}

		if (newPassword.length() < 6) {
			AlertUtil.showError("Password must be at least 6 characters");
			return;
		}

		try {
			if (userDAO.updatePassword(tempUsername, tempEmail, newPassword)) {
				AlertUtil.showSuccess("Password updated successfully");
				switchToLoginForm();
				clearAllFields();
			} else {
				AlertUtil.showError("Failed to update password");
			}
		} catch (Exception e) {
			e.printStackTrace();
			AlertUtil.showError("Error updating password: " + e.getMessage());
		}
	}

	@FXML
	public void switchForm(ActionEvent event) {
		if (event.getSource() == login_createAccount || event.getSource() == forgotPassword_createAccount
				|| event.getSource() == newPassword_createAccount) {
			showSignUpForm();
		} else if (event.getSource() == signUp_haveAccount) {
			clearLoginFields();
			switchToLoginForm();
		} else if (event.getSource() == login_forgotPassword) {
			showForgotPasswordForm();
		}
	}

	private void showSignUpForm() {
		signUp_form.setVisible(true);
		login_form.setVisible(false);
		forgotPassword_form.setVisible(false);
		newPassword_form.setVisible(false);
	}

	private void switchToLoginForm() {
		login_form.setVisible(true);
		signUp_form.setVisible(false);
		forgotPassword_form.setVisible(false);
		newPassword_form.setVisible(false);
	}

	private void showForgotPasswordForm() {
		forgotPassword_form.setVisible(true);
		login_form.setVisible(false);
		signUp_form.setVisible(false);
		newPassword_form.setVisible(false);
	}

	private void showNewPasswordForm() {
		newPassword_form.setVisible(true);
		login_form.setVisible(false);
		signUp_form.setVisible(false);
		forgotPassword_form.setVisible(false);
	}

	private void clearSignUpFields() {
		signUp_username.clear();
		signUp_firstName.clear();
		signUp_lastName.clear();
		signUp_password.clear();
		signUp_confirmPassword.clear();
		signUp_email.clear();
	}

	private void clearForgotPasswordFields() {
		forgotPassword_username.clear();
		forgotPassword_email.clear();
	}

	private void clearLoginFields() {
		login_username.clear();
		login_password.clear();
		if (login_showPassword != null) {
			login_showPassword.clear();
		}
		if (login_selectShowPassword != null) {
			login_selectShowPassword.setSelected(false);
		}
	}

	private void clearNewPasswordFields() {
		newPassword_password.clear();
		newPassword_confirmPassword.clear();
	}

	private void clearAllFields() {
		clearLoginFields();
		clearSignUpFields();
		clearForgotPasswordFields();
		clearNewPasswordFields();
	}

	@Override
	public void initialize(URL url, ResourceBundle rb) {
		switchToLoginForm();
	}
}
