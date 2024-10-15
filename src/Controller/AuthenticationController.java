package Controller;

import java.net.URL;
import java.util.ResourceBundle;

import Model.AuthModel;
import Utils.AlertNoti;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class AuthenticationController implements Initializable {

	@FXML private Button closeBtn, forgotPassword_btn, login_btn, newPassword_btn, signUp_btn;
    @FXML private Hyperlink forgotPassword_createAccount, login_createAccount, login_forgotPassword, newPassword_createAccount, signUp_haveAccount;
    @FXML private TextField forgotPassword_email, forgotPassword_username, login_username, login_showPassword, signUp_email, signUp_username;
    @FXML private PasswordField login_password, newPassword_confirmPassword, newPassword_password, signUp_confirmPassword, signUp_password;
    @FXML private CheckBox login_selectShowPassword;
    @FXML private AnchorPane forgotPassword_form, login_form, newPassword_form, signUp_form;

    private AuthModel userModel = new AuthModel();
	
	private String tempUsername, tempEmail;
	private double x = 0, y = 0; 
    
	@FXML
	public void close() {
		System.exit(0);
	}

	@FXML
	public void signIn() {
		String username = login_username.getText();
		String password = login_password.getText();

		AlertNoti alert = new AlertNoti();

		if (username.isEmpty() || password.isEmpty()) {
			alert.showError("Invalid Username or Password");
		} else {
			try {
				// Use the model to validate user credentials
				boolean validCredentials = userModel.validateSignIn(username, password);
				
				if (validCredentials) {
					alert.showSuccess("Successfully signed in!");
					
					login_form.getScene().getWindow().hide();
					
					Parent root = FXMLLoader.load(getClass().getResource("/view/Fxml/dashboard.fxml"));
					Stage stage = new Stage();
					Scene scene = new Scene(root);
					
					// Drag functionality for undecorated stage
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
					
					
					stage.initStyle(StageStyle.TRANSPARENT);
					
					stage.setScene(scene);
					stage.show();
					
				} else {
					alert.showError("Invalid Username or Password");
				}
			} catch (Exception e) {
				e.printStackTrace();
				alert.showError("An error occurred during sign-in.");
			}
		}
	}

	@FXML
	public void showPassword() {
		if (login_selectShowPassword.isSelected()) {
			login_showPassword.setText(login_password.getText());
			login_showPassword.setVisible(true);
			login_password.setVisible(false);

			login_showPassword.setOnKeyReleased(e -> {
				login_password.setText(login_showPassword.getText());
			});
		} else {
			login_showPassword.setText(login_password.getText());
			login_showPassword.setVisible(false);
			login_password.setVisible(true);

			login_password.setOnKeyReleased(e -> {
				login_showPassword.setText(login_password.getText());
			});
		}
	}

	@FXML
	public void signUp() {
		String username = signUp_username.getText();
		String password = signUp_password.getText();
		String confirmPassword = signUp_confirmPassword.getText();
		String email = signUp_email.getText();

		AlertNoti alert = new AlertNoti();

		try {
			// Ensure the Users table exists
			userModel.createUsersTable();

			if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || email.isEmpty()) {
				alert.showError("All fields are necessary to be filled");
			} else if (!password.equals(confirmPassword)) {
				alert.showError("Passwords do not match");
			} else if (password.length() < 6) {
				alert.showError("Password must be at least 6 characters");
			} else if (userModel.isUsernameTaken(username)) {
				alert.showError("Username is already taken");
			} else {
				// Register the new user
				userModel.registerUser(username, password, email);
				alert.showSuccess("Registered Successfully!");

				signUp_form.setVisible(false);
				login_form.setVisible(true);
				
				signUp_username.setText("");
				signUp_password.setText("");
				signUp_confirmPassword.setText("");
				signUp_email.setText("");
			}
		} catch (Exception e) {
			e.printStackTrace();
			alert.showError("An error occurred during sign-up.");
		}
	}

	@FXML
	public void switchForm(ActionEvent e) {
		boolean showSignUp = e.getSource() == login_createAccount || e.getSource() == forgotPassword_createAccount || e.getSource() == newPassword_createAccount;
	    boolean showForgotPassword = e.getSource() == login_forgotPassword;

	    signUp_form.setVisible(showSignUp);
	    login_form.setVisible(!showSignUp && !showForgotPassword);
	    forgotPassword_form.setVisible(showForgotPassword);
	    newPassword_form.setVisible(false);
	}
	
	@FXML
	public void forgotPassword() {
	    String username = forgotPassword_username.getText();
	    String email = forgotPassword_email.getText();

	    AlertNoti alert = new AlertNoti();

	    if (username.isEmpty() || email.isEmpty()) {
	        alert.showError("Please fill all blank fields");
	    } else {
	        try {
	            boolean validInfo = userModel.checkForgotPassword(username, email);
	            if (validInfo) {
	                // Store the username and email for later use
	                tempUsername = username;
	                tempEmail = email;

	                login_form.setVisible(false);
	                signUp_form.setVisible(false);
	                forgotPassword_form.setVisible(false);
	                newPassword_form.setVisible(true);

	                forgotPassword_username.setText("");
	                forgotPassword_email.setText("");
	            } else {
	                alert.showError("Invalid Information");
	            }
	        } catch (Exception e) {
	            e.printStackTrace();
	        }
	    }
	}

	@FXML
	public void saveNewPassword() {
	    String newPassword = newPassword_password.getText();
	    String confirmPassword = newPassword_confirmPassword.getText();

	    AlertNoti alert = new AlertNoti();

	    if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
	        alert.showError("All fields are necessary to be filled");
	        return;
	    }

	    if (!newPassword.equals(confirmPassword)) {
	        alert.showError("Passwords do not match");
	        return;
	    }

	    if (newPassword.length() < 6) {
	        alert.showError("Password must be at least 6 characters");
	        return;
	    }

	    try {
	        // Use the stored tempUsername and tempEmail to update the password
	        boolean passwordUpdated = userModel.updatePassword(tempUsername, tempEmail, newPassword);
	        if (passwordUpdated) {
	            alert.showSuccess("Password has been successfully changed!");

	            newPassword_form.setVisible(false);
	            login_form.setVisible(true);

	            login_username.setText("");
	            login_password.setVisible(true);
	            login_password.setText("");
	            login_showPassword.setVisible(false);
	            login_selectShowPassword.setSelected(false);

	            newPassword_password.setText("");
	            newPassword_confirmPassword.setText("");
	        } else {
	            alert.showError("Failed to update the password. Please check your username and email.");
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        alert.showError("An error occurred while updating the password.");
	    }
	}


	@Override
	public void initialize(URL arg0, ResourceBundle arg1) {
		// TODO Auto-generated method stub

	}

}
