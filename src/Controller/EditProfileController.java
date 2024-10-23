package Controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import Model.User;
import Model.UserDAO;
import Utils.AlertUtil;

public class EditProfileController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;

    private User currentUser;  
    private UserDAO userDAO = UserDAO.getInstance();

    @FXML
    public void setUser(User user) {
        this.currentUser = user;
        loadUserInfo();
    }

    private void loadUserInfo() {
        firstNameField.setText(currentUser.getFirstName());
        lastNameField.setText(currentUser.getLastName());
        emailField.setText(currentUser.getEmail());
    }

    @FXML
    public void saveChanges() {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String email = emailField.getText();
        String newPassword = passwordField.getText();

        if (newPassword.isEmpty() || newPassword.length() < 6) {
            AlertUtil.showError("Password must be at least 6 characters.");
            return;
        }

        if (newPassword.equals(currentUser.getPassword())) {
            AlertUtil.showError("New password cannot be the same as the current password.");
            return;
        }

        try {
            currentUser.setFirstName(firstName);
            currentUser.setLastName(lastName);
            currentUser.setEmail(email);
            currentUser.setPassword(newPassword);

            userDAO.updateUser(currentUser);
            AlertUtil.showSuccess("Profile updated successfully.");
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.showError("An error occurred while updating your profile.");
        }
    }
}
