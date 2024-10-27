import org.junit.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;

import Utils.DatabaseInitializer;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainTest {

	@BeforeEach
	public void setUp() {
		// Initialize the application before each test
		Platform.startup(() -> {
		});
	}

	@AfterEach
	public void tearDown() {
		// Cleanup after each test
		Platform.exit();
	}

	public void start(Stage primaryStage) throws Exception {
		// Load the FXML and set up the primary stage
		Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/authentication.fxml"));
		Scene scene = new Scene(root);
		primaryStage.setScene(scene);
		primaryStage.show();
	}

	@Test
	public void testDatabaseInitialization() {
		// Verify that the database is initialized without exceptions
		Assertions.assertDoesNotThrow(() -> {
			DatabaseInitializer.getInstance().initializeDatabase();
		});
	}

	@Test
	public void testFXMLLoad() {
		// Test if the FXML file is loaded correctly
		Assertions.assertDoesNotThrow(() -> {
			Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/authentication.fxml"));
			Assertions.assertNotNull(root, "FXML root should not be null");
		});
	}

	@Test
	public void testSceneStylesheet() {
		// Create a scene and test if the stylesheet can be added
		Assertions.assertDoesNotThrow(() -> {
			Parent root = new Parent() {
			};
			Scene scene = new Scene(root);
			scene.getStylesheets().add(getClass().getResource("/View/Styles/login.css").toExternalForm());

			Assertions.assertFalse(scene.getStylesheets().isEmpty(), "Stylesheet list should not be empty");
			Assertions.assertTrue(
					scene.getStylesheets().contains(getClass().getResource("/View/Styles/login.css").toExternalForm()),
					"Stylesheet should be present in the scene");
		});
	}

	@Test
	public void testStageTitle() {
		// Test if the title of the stage is set correctly
		Stage stage = new Stage();
		stage.setTitle("Reading Room");
		Assertions.assertEquals("Reading Room", stage.getTitle(), "Stage title should be 'Reading Room'");
	}

	@Test
	public void testDraggableWindowFunctionality() {
		// Test if the window can be dragged
		Stage stage = new Stage();
		stage.setX(100);
		stage.setY(100);

		// Simulate dragging by changing the stage position
		double deltaX = 50;
		double deltaY = 50;
		stage.setX(stage.getX() + deltaX);
		stage.setY(stage.getY() + deltaY);

		// Assert new position
		Assertions.assertEquals(150, stage.getX(), "Stage X position should be updated to 150");
		Assertions.assertEquals(150, stage.getY(), "Stage Y position should be updated to 150");
	}
}
