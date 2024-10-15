package Utils;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class AlertNoti {

    public void showAlert(AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(type == AlertType.ERROR ? "Error" : "Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showError(String message) {
        showAlert(AlertType.ERROR, message);
    }

    public void showSuccess(String message) {
        showAlert(AlertType.INFORMATION, message);
    }
}