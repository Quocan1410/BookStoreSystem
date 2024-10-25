package Controller;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import Model.User;
import Model.UserDAO;

public class DashboardController implements Initializable {
	@FXML
	private Button closeBtn;

	private UserDAO userDAO;

	public DashboardController() {
		this.userDAO = UserDAO.getInstance();
	}

	@FXML
	private void close() {
		System.exit(0);
	}

	@Override
	public void initialize(URL url, ResourceBundle rb) {
		User currentUser = userDAO.getCurrentUser();
		if (currentUser != null) {
			setupDashboard(currentUser);
		}
	}

	private void setupDashboard(User user) {
	}
}
