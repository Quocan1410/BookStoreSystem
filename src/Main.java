import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class Main extends Application {

	private double x = 0, y = 0;

	@Override
	public void start(Stage primaryStage) {
		try {
			// Load FXML and create scene
			Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/authentication.fxml"));
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("/View/Styles/login.css").toExternalForm());

			// Drag functionality for undecorated stage
			root.setOnMousePressed(e -> {
				x = e.getSceneX();
				y = e.getSceneY();
			});
			root.setOnMouseDragged(e -> {
				primaryStage.setX(e.getScreenX() - x);
				primaryStage.setY(e.getScreenY() - y);
				primaryStage.setOpacity(0.8);
			});
			root.setOnMouseReleased(e -> primaryStage.setOpacity(1));

			// Set stage style and show
			primaryStage.initStyle(StageStyle.UNDECORATED);
			primaryStage.setScene(scene);
			primaryStage.setTitle("Login Page");
			primaryStage.show();
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		launch(args);
	}
}
