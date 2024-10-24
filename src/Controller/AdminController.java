package Controller;

import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;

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

public class AdminController implements Initializable {

    @FXML
    private Label admin_dashboard_AB, admin_dashboard_TC, admin_dashboard_TI;

    @FXML
    private AnchorPane admin_dashboard_form, admin_form, customers_form, inventory_form, inventory_imageView;

    @FXML
    private Button closeBtn, customers_btn, dashboard_btn, inventory_addBtn, inventory_clearBtn, inventory_deleteBtn,
            inventory_importBtn, inventory_updateBtn, logoutBtn;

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

    // Close the application
    @FXML
    public void close() {
        System.exit(0);
    }

    // Handle logout functionality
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

                // Make stage draggable
                root.setOnMousePressed(e -> {
                    x = e.getSceneX();
                    y = e.getSceneY();
                });
                root.setOnMouseDragged(e -> {
                    loginStage.setX(e.getScreenX() - x);
                    loginStage.setY(e.getScreenY() - y);
                    loginStage.setOpacity(0.8);
                });
                root.setOnMouseReleased(e -> loginStage.setOpacity(1));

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

    // Variables to track mouse position for draggable window
    

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize any data or setup logic here
    }
}
