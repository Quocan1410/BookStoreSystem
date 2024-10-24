package Controller;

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
import Utils.AlertUtil;

import java.net.URL;
import java.util.ResourceBundle;

import Model.User;
import Model.UserDAO;

public class AuthenticationController implements Initializable {

    @FXML private Button closeBtn, forgotPassword_btn, login_btn, newPassword_btn, signUp_btn;
    @FXML private Hyperlink forgotPassword_createAccount, login_createAccount, login_forgotPassword, newPassword_createAccount, signUp_haveAccount;
    @FXML private TextField forgotPassword_email, forgotPassword_username, login_username, login_showPassword, signUp_email, signUp_username, signUp_firstName, signUp_lastName;
    @FXML private PasswordField login_password, newPassword_confirmPassword, newPassword_password, signUp_confirmPassword, signUp_password;
    @FXML private CheckBox login_selectShowPassword;
    @FXML private AnchorPane forgotPassword_form, login_form, newPassword_form, signUp_form;

    private UserDAO userDAO = UserDAO.getInstance();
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

        if (username.isEmpty() || password.isEmpty()) {
            AlertUtil.showError("Invalid Username or Password");
        } else {
            try {
                User user = userDAO.validateSignIn(username, password);
                
                if (user != null) {
                    if (username.equals("admin") && password.equals("reading_admin")) {
                        openAdminDashboard();
                    } else {
                        String welcomeMessage = "Welcome, " + user.getFirstName() + " " + user.getLastName() + "!";
                        AlertUtil.showSuccess(welcomeMessage);
                        openDashboard();
                    }
                } else {
                    AlertUtil.showError("Invalid Username or Password");
                }
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("An error occurred during sign-in.");
            }
        }
    }
    
    private void openAdminDashboard() throws Exception {
        login_form.getScene().getWindow().hide();

        Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/admin.fxml"));

        Stage adminStage = new Stage();
        Scene scene = new Scene(root);

        scene.getStylesheets().add(getClass().getResource("/View/Styles/admin.css").toExternalForm());

        SceneController.setupDraggableStage(root, adminStage);

        adminStage.initStyle(StageStyle.UNDECORATED);
        adminStage.setScene(scene);
        adminStage.setTitle("Admin Dashboard");
        adminStage.show();
    }

	private void openDashboard() throws Exception {
		login_form.getScene().getWindow().hide();

		Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/dashboard.fxml"));

		Stage dashBoardstage = new Stage();
		Scene scene = new Scene(root);

		scene.getStylesheets().add(getClass().getResource("/View/Styles/dashboard.css").toExternalForm());

		root.setOnMousePressed(e -> {
			x = e.getSceneX();
			y = e.getSceneY();
		});
		root.setOnMouseDragged(e -> {
			dashBoardstage.setX(e.getScreenX() - x);
			dashBoardstage.setY(e.getScreenY() - y);
			dashBoardstage.setOpacity(0.8);
		});
		root.setOnMouseReleased(e -> dashBoardstage.setOpacity(1));

		dashBoardstage.initStyle(StageStyle.UNDECORATED);
		dashBoardstage.setScene(scene);
		dashBoardstage.setTitle("Login Page");
		dashBoardstage.show();
	}

    @FXML
    public void showPassword() {
        if (login_selectShowPassword.isSelected()) {
            login_showPassword.setText(login_password.getText());
            login_showPassword.setVisible(true);
            login_password.setVisible(false);

            login_showPassword.textProperty().addListener((observable, oldValue, newValue) -> 
                login_password.setText(newValue));
        } else {
            login_password.setText(login_showPassword.getText());
            login_showPassword.setVisible(false);
            login_password.setVisible(true);

            login_password.textProperty().addListener((observable, oldValue, newValue) -> 
                login_showPassword.setText(newValue));
        }
    }

    @FXML
    public void signUp() {
        String username = signUp_username.getText();
        String firstName = signUp_firstName.getText();  // Add First Name
        String lastName = signUp_lastName.getText();    // Add Last Name
        String password = signUp_password.getText();
        String confirmPassword = signUp_confirmPassword.getText();
        String email = signUp_email.getText();

        try {
            if (username.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || 
                password.isEmpty() || confirmPassword.isEmpty() || email.isEmpty()) {
                AlertUtil.showError("All fields are necessary to be filled");
            } else if (!password.equals(confirmPassword)) {
                AlertUtil.showError("Passwords do not match");
            } else if (password.length() < 6) {
                AlertUtil.showError("Password must be at least 6 characters");
            } else if (userDAO.isUsernameTaken(username)) {
                AlertUtil.showError("Username is already taken");
            } else {
                User newUser = new User(username, password, email, firstName, lastName);  // Add First and Last Name
                userDAO.registerUser(newUser);
                AlertUtil.showSuccess("Registered Successfully!");

                signUp_form.setVisible(false);
                login_form.setVisible(true);

                clearSignUpFields();
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("An error occurred during sign-up.");
        }
    }

    private void clearSignUpFields() {
        signUp_username.clear();
        signUp_password.clear();
        signUp_confirmPassword.clear();
        signUp_email.clear();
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

        if (username.isEmpty() || email.isEmpty()) {
            AlertUtil.showError("Please fill all blank fields");
        } else {
            try {
                boolean validInfo = userDAO.checkForgotPassword(username, email);
                if (validInfo) {
                    tempUsername = username;
                    tempEmail = email;

                    login_form.setVisible(false);
                    signUp_form.setVisible(false);
                    forgotPassword_form.setVisible(false);
                    newPassword_form.setVisible(true);

                    forgotPassword_username.clear();
                    forgotPassword_email.clear();
                } else {
                    AlertUtil.showError("Invalid Information");
                }
            } catch (Exception e) {
                e.printStackTrace();
                AlertUtil.showError("An error occurred during password recovery.");
            }
        }
    }

    @FXML
    public void saveNewPassword() {
        String newPassword = newPassword_password.getText();
        String confirmPassword = newPassword_confirmPassword.getText();

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {
            AlertUtil.showError("All fields are necessary to be filled");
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
            boolean passwordUpdated = userDAO.updatePassword(tempUsername, tempEmail, newPassword);
            if (passwordUpdated) {
                AlertUtil.showSuccess("Password has been successfully changed!");

                newPassword_form.setVisible(false);
                login_form.setVisible(true);

                clearLoginFields();
                clearNewPasswordFields();
            } else {
                AlertUtil.showError("Failed to update the password. Please check your username and email.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("An error occurred while updating the password.");
        }
    }

    private void clearLoginFields() {
        login_username.clear();
        login_password.setVisible(true);
        login_password.clear();
        login_showPassword.setVisible(false);
        login_selectShowPassword.setSelected(false);
    }

    private void clearNewPasswordFields() {
        newPassword_password.clear();
        newPassword_confirmPassword.clear();
    }

    @Override
    public void initialize(URL arg0, ResourceBundle arg1) {
        // Initialization logic if needed
    }
}