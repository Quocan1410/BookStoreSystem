import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MainTest {
	private static Main mainApp;
	private static Stage stage;
	private static CountDownLatch latch;

	@BeforeAll
	public static void initJfxRuntime() {
		// Initialize JavaFX runtime
		Platform.startup(() -> {
		});
	}

	@BeforeEach
	void setUp() {
		mainApp = new Main();
		latch = new CountDownLatch(1);
	}

	@Test
	@Order(1)
	@DisplayName("Test 1: Application Launch")
	void testApplicationLaunch() {
		// Test if application launches without exceptions
		Platform.runLater(() -> {
			try {
				stage = new Stage();
				mainApp.start(stage);
				Assertions.assertTrue(stage.isShowing(), "Stage should be showing");
				latch.countDown();
			} catch (Exception e) {
				Assertions.fail("Application failed to launch: " + e.getMessage());
			}
		});

		try {
			latch.await(5, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Assertions.fail("Test timed out");
		}
	}

	@Test
	@Order(2)
	@DisplayName("Test 2: Window Style")
	void testWindowStyle() {
		Platform.runLater(() -> {
			try {
				stage = new Stage();
				mainApp.start(stage);
				Assertions.assertNotNull(stage.getStyle(), "Window style should not be null");
				Assertions.assertEquals("UNDECORATED", stage.getStyle().toString(), "Window should be UNDECORATED");
				latch.countDown();
			} catch (Exception e) {
				Assertions.fail("Failed to test window style: " + e.getMessage());
			}
		});

		try {
			latch.await(5, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Assertions.fail("Test timed out");
		}
	}

	@Test
	@Order(3)
	@DisplayName("Test 3: Scene Stylesheet Loading")
	void testStylesheetLoading() {
		Platform.runLater(() -> {
			try {
				stage = new Stage();
				mainApp.start(stage);
				Assertions.assertFalse(stage.getScene().getStylesheets().isEmpty(), "Stylesheets should be loaded");
				Assertions.assertTrue(stage.getScene().getStylesheets().get(0).endsWith("login.css"),
						"Login stylesheet should be loaded");
				latch.countDown();
			} catch (Exception e) {
				Assertions.fail("Failed to test stylesheet loading: " + e.getMessage());
			}
		});

		try {
			latch.await(5, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Assertions.fail("Test timed out");
		}
	}

	@Test
	@Order(4)
	@DisplayName("Test 4: Window Title")
	void testWindowTitle() {
		Platform.runLater(() -> {
			try {
				stage = new Stage();
				mainApp.start(stage);
				Assertions.assertEquals("Reading Room", stage.getTitle(), "Window title should be 'Reading Room'");
				latch.countDown();
			} catch (Exception e) {
				Assertions.fail("Failed to test window title: " + e.getMessage());
			}
		});

		try {
			latch.await(5, TimeUnit.SECONDS);
		} catch (InterruptedException e) {
			Assertions.fail("Test timed out");
		}
	}

	@Test
	@Order(5)
	@DisplayName("Test 5: Database Initialization")
	void testDatabaseInitialization() {
		try {
			mainApp.init();
			// If no exception is thrown, database initialization was successful
			Assertions.assertTrue(true, "Database should initialize without errors");
		} catch (Exception e) {
			Assertions.fail("Database initialization failed: " + e.getMessage());
		}
	}

	@AfterEach
	void tearDown() {
		if (stage != null) {
			Platform.runLater(() -> stage.close());
		}
	}

	@AfterAll
	public static void cleanup() {
		Platform.exit();
	}
}