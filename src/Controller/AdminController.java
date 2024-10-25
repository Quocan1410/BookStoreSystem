package Controller;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import Model.User;
import Model.UserDAO;

public class AdminController implements Initializable {

	@FXML
	private Label admin_dashboard_AB, admin_dashboard_TC, admin_dashboard_TI, username;

	@FXML
	private AnchorPane admin_dashboard_form, admin_form, customers_form, inventory_form, inventory_imageView;

	@FXML
	private Button closeBtn, customers_btn, dashboard_btn, inventory_btn, inventory_addBtn, inventory_clearBtn,
			inventory_deleteBtn, inventory_importBtn, inventory_updateBtn, logoutBtn;

	@FXML
	private TableColumn<?, ?> customers_col_customerID, customers_col_customerName, customers_col_prices,
			customers_col_purchasedDate;

	@FXML
	private TableColumn<?, ?> inventory_col_author, inventory_col_bookID, inventory_col_bookTitle,
			inventory_col_physicalCopies, inventory_col_prices, inventory_col_soldCopies;

	@FXML
	private TableView<?> customers_tableView, inventory_tableView;

	@FXML
	private TextField inventory_author, inventory_bookID, inventory_bookTitle, inventory_physicalCopies,
			inventory_prices, inventory_soldCopies;

	private double x, y;
	private static final String ACTIVE_STYLE = "-fx-border-color: #000; -fx-border-width: 0 2 0 0;";
    private static final String DEFAULT_STYLE = "";

	@FXML
	public void close() {
		System.exit(0);
	}

	private void displayUsername() {
	    User user = UserDAO.getInstance().getCurrentUser(); // Fetch the current user from UserDAO
	    
	    if (user != null) {
	        String displayName;

	        if (user.isAdmin()) {
	            displayName = "Admin";
	        } else if (user.getFirstName() != null && !user.getFirstName().isEmpty() &&
	                   user.getLastName() != null && !user.getLastName().isEmpty()) {
	            displayName = capitalize(user.getFirstName()) + " " + capitalize(user.getLastName());
	        } else {
	            displayName = capitalize(user.getUsername());
	        }

	        username.setText(displayName);
	    }
	}
	
	private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    @FXML
    public void switchForm(ActionEvent e) {
        resetStyles();

        if (e.getSource() == dashboard_btn) {
            setActiveForm(admin_dashboard_form, dashboard_btn);
        } else if (e.getSource() == inventory_btn) {
            setActiveForm(inventory_form, inventory_btn);
        } else if (e.getSource() == customers_btn) {
            setActiveForm(customers_form, customers_btn);
        }
    }

    @FXML
    public void logout() {
        try {
            Alert alert = new Alert(AlertType.CONFIRMATION);
            alert.setTitle("Confirmation Message");
            alert.setHeaderText(null);
            alert.setContentText("Are you sure you want to logout?");
            Optional<ButtonType> option = alert.showAndWait();

            if (option.isPresent() && option.get() == ButtonType.OK) {
                // Hide current window
                logoutBtn.getScene().getWindow().hide();

                // Load the login page (authentication.fxml)
                Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/authentication.fxml"));
                Scene scene = new Scene(root);
                scene.getStylesheets().add(getClass().getResource("/View/Styles/login.css").toExternalForm());

                // Create a new stage for login
                Stage loginStage = new Stage();
                setupDraggableStage(root, loginStage);

                // Set stage style and show
                loginStage.initStyle(StageStyle.UNDECORATED);
                loginStage.setScene(scene);
                loginStage.setTitle("Login Page");
                loginStage.show();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void resetStyles() {
        dashboard_btn.setStyle(DEFAULT_STYLE);
        inventory_btn.setStyle(DEFAULT_STYLE);
        customers_btn.setStyle(DEFAULT_STYLE);
    }

    private void setActiveForm(AnchorPane form, Button btn) {
        admin_dashboard_form.setVisible(form == admin_dashboard_form);
        inventory_form.setVisible(form == inventory_form);
        customers_form.setVisible(form == customers_form);
        btn.setStyle(ACTIVE_STYLE);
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
	
	@Override
	public void initialize(URL location, ResourceBundle resources) {
		displayUsername();
		setActiveForm(admin_dashboard_form, dashboard_btn);
	}
}
