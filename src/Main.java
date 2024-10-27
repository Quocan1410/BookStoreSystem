import Utils.DatabaseInitializer;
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
			Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/authentication.fxml"));
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("/View/Styles/login.css").toExternalForm());

			setupDraggableWindow(root, primaryStage);

			primaryStage.initStyle(StageStyle.UNDECORATED);
			primaryStage.setScene(scene);
			primaryStage.setTitle("Reading Room");
			primaryStage.show();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void setupDraggableWindow(Parent root, Stage stage) {
		root.setOnMousePressed(event -> {
			x = event.getSceneX();
			y = event.getSceneY();
		});

		root.setOnMouseDragged(event -> {
			stage.setX(event.getScreenX() - x);
			stage.setY(event.getScreenY() - y);
			stage.setOpacity(0.8);
		});

		root.setOnMouseReleased(event -> stage.setOpacity(1.0));
	}

	@Override
	public void init() {
		DatabaseInitializer.getInstance().initializeDatabase();
	}

	public static void main(String[] args) {
		launch(args);
	}
}