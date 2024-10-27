package Controller;

import Model.*;
import Utils.AlertUtil;
import Utils.ImageUtils;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class AdminController implements Initializable {
	@FXML
	private Label admin_dashboard_AB, admin_dashboard_TC, admin_dashboard_TI, username;
	@FXML
	private AnchorPane admin_dashboard_form, admin_form, customers_form, inventory_form;
	@FXML
	private Button closeBtn, customers_btn, dashboard_btn, inventory_btn, inventory_addBtn, inventory_clearBtn,
			inventory_deleteBtn, inventory_importBtn, inventory_updateBtn, logoutBtn;

	@FXML
	private TableView<Order> customers_tableView;
	@FXML
	private TableColumn<Order, String> customers_col_customerID, customers_col_customerName;
	@FXML
	private TableColumn<Order, Double> customers_col_prices;
	@FXML
	private TableColumn<Order, LocalDateTime> customers_col_purchasedDate;

	@FXML
	private TableView<Book> inventory_tableView;
	@FXML
	private TableColumn<Book, String> inventory_col_author, inventory_col_bookID, inventory_col_bookTitle,
			inventory_col_physicalCopies, inventory_col_prices, inventory_col_soldCopies;

	@FXML
	private ImageView inventory_imageView;
	@FXML
	private TextField inventory_bookID, inventory_bookTitle, inventory_author, inventory_physicalCopies,
			inventory_prices, inventory_soldCopies;

	private double x = 0, y = 0;
	private static final String ACTIVE_STYLE = "-fx-border-color: #000; -fx-border-width: 0 2 0 0;";
	private static final String DEFAULT_STYLE = "";
	private Image image;
	private String imagePath;

	private BookDAO bookDAO;
	private OrderDAO orderDAO;
	private ObservableList<Book> bookList;
	private ObservableList<Order> orderList;

	public AdminController() {
		this.bookDAO = BookDAO.getInstance();
		this.orderDAO = OrderDAO.getInstance();
		this.bookList = FXCollections.observableArrayList();
		this.orderList = FXCollections.observableArrayList();
	}

	@FXML
	public void close() {
		System.exit(0);
	}

	@FXML
	public void switchForm(ActionEvent event) {
		resetStyles();
		if (event.getSource() == dashboard_btn) {
			setActiveForm(admin_dashboard_form, dashboard_btn);
			updateDashboardStats();
		} else if (event.getSource() == inventory_btn) {
			setActiveForm(inventory_form, inventory_btn);
			displayInventory();
		} else if (event.getSource() == customers_btn) {
			setActiveForm(customers_form, customers_btn);
			loadOrders();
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

	private void displayUsername() {
		User user = UserDAO.getInstance().getCurrentUser();
		if (user != null) {
			String displayName = user.isAdmin() ? "Admin" : getDisplayName(user);
			username.setText(displayName);
		}
	}

	private String getDisplayName(User user) {
		if (user.getFirstName() != null && !user.getFirstName().isEmpty() && user.getLastName() != null
				&& !user.getLastName().isEmpty()) {
			return capitalize(user.getFirstName()) + " " + capitalize(user.getLastName());
		}
		return capitalize(user.getUsername());
	}

	private String capitalize(String str) {
		return str == null || str.isEmpty() ? str : str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
	}

	@FXML
	public void logout() {
		Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
		alert.setTitle("Logout");
		alert.setContentText("Are you sure you want to logout?");

		if (alert.showAndWait().get() == ButtonType.OK) {
			try {
				logoutBtn.getScene().getWindow().hide();
				Parent root = FXMLLoader.load(getClass().getResource("/View/Fxml/authentication.fxml"));
				Stage stage = new Stage();
				Scene scene = new Scene(root);
				scene.getStylesheets().add(getClass().getResource("/View/Styles/login.css").toExternalForm());

				setupDraggableStage(root, stage);
				stage.initStyle(StageStyle.UNDECORATED);
				stage.setScene(scene);
				stage.show();
			} catch (Exception e) {
				e.printStackTrace();
				AlertUtil.showError("Error during logout");
			}
		}
	}

	private void setupDraggableStage(Parent root, Stage stage) {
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

	private void setupCustomersTable() {
		customers_col_customerID.setCellValueFactory(new PropertyValueFactory<>("username"));
		customers_col_customerName.setCellValueFactory(new PropertyValueFactory<>("customerName"));
		customers_col_prices.setCellValueFactory(new PropertyValueFactory<>("price"));
		customers_col_purchasedDate.setCellValueFactory(new PropertyValueFactory<>("purchaseDate"));

		customers_col_purchasedDate.setCellFactory(column -> {
			return new TableCell<Order, LocalDateTime>() {
				private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

				@Override
				protected void updateItem(LocalDateTime item, boolean empty) {
					super.updateItem(item, empty);
					setText(empty ? null : formatter.format(item));
				}
			};
		});

		customers_col_prices.setCellFactory(column -> {
			return new TableCell<Order, Double>() {
				@Override
				protected void updateItem(Double item, boolean empty) {
					super.updateItem(item, empty);
					setText(empty ? null : String.format("$%.2f", item));
				}
			};
		});
	}

	private void loadOrders() {
		try {
			orderList.clear();
			orderList.addAll(orderDAO.getAllOrders());
			customers_tableView.setItems(orderList);
		} catch (SQLException e) {
			AlertUtil.showError("Error loading orders");
		}
	}

	private void updateDashboardStats() {
		try {
			// Available Books
			int availableBooks = bookList.size();
			admin_dashboard_AB.setText(String.valueOf(availableBooks));

			// Total Income
			double totalIncome = orderDAO.getTotalIncome();
			admin_dashboard_TI.setText(String.format("$%.2f", totalIncome));

			// Total Customers
			int totalCustomers = UserDAO.getInstance().getTotalCustomers();
			admin_dashboard_TC.setText(String.valueOf(totalCustomers));
		} catch (SQLException e) {
			AlertUtil.showError("Error updating dashboard");
		}
	}

	@FXML
	public void importImage() {
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Select Book Image");
		fileChooser.getExtensionFilters()
				.add(new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg"));

		File selectedFile = fileChooser.showOpenDialog(inventory_importBtn.getScene().getWindow());
		if (selectedFile != null) {
			try {
				String bookId = inventory_bookID.getText();
				if (bookId.isEmpty()) {
					AlertUtil.showError("Please input Book ID first!");
					return;
				}

				// Get current book to check existing image
				Book currentBook = bookDAO.getBookById(Integer.parseInt(bookId));
				if (currentBook != null && currentBook.getImage() != null) {
					// Delete old image if exists
					ImageUtils.deleteImage(currentBook.getImage());
				}

				// Save new image
				String imagePath = ImageUtils.saveBookImage(selectedFile, Integer.parseInt(bookId));
				System.out.println("Saved image path: " + imagePath); // Debug log

				if (imagePath != null) {
					// Update database
					bookDAO.updateBookImage(Integer.parseInt(bookId), imagePath);

					// Update UI
					Image image = new Image(ImageUtils.getImageUrl(imagePath));
					inventory_imageView.setImage(image);

					// Refresh the book list to show updated image
					loadBooks();

					AlertUtil.showSuccess("Book image updated successfully!");
				} else {
					AlertUtil.showError("Failed to save image");
				}
			} catch (Exception e) {
				e.printStackTrace();
				AlertUtil.showError("Error updating book image: " + e.getMessage());
			}
		}
	}

	@FXML
	public void addBook() {
		if (!validateInputs()) {
			return;
		}

		try {
			// Kiểm tra ID trùng
			if (!inventory_bookID.getText().isEmpty()) {
				int bookId = Integer.parseInt(inventory_bookID.getText());
				if (bookDAO.isBookExists(bookId)) {
					AlertUtil.showError("ID already exists!");
					return;
				}
			}

			Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
			confirm.setTitle("Add Book");
			confirm.setHeaderText(null);
			confirm.setContentText("Add this book?");

			if (confirm.showAndWait().get() == ButtonType.OK) {
				Book newBook = createBookFromInputs();
				bookDAO.insertBook(newBook);

				Alert success = new Alert(Alert.AlertType.INFORMATION);
				success.setTitle("Success");
				success.setHeaderText(null);
				success.setContentText("Book added!");
				success.showAndWait();

				clearFields();
				loadBooks();
			}
		} catch (SQLException e) {
			AlertUtil.showError("Error: " + e.getMessage());
		}
	}

	@FXML
	public void updateBook() {
		if (!validateInputs() || inventory_bookID.getText().isEmpty()) {
			AlertUtil.showError("Select a book to update");
			return;
		}

		try {
			Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
			confirm.setTitle("Update Book");
			confirm.setHeaderText(null);
			confirm.setContentText("Update this book?");

			if (confirm.showAndWait().get() == ButtonType.OK) {
				Book updatedBook = createBookFromInputs();
				bookDAO.updateBook(updatedBook);

				Alert success = new Alert(Alert.AlertType.INFORMATION);
				success.setTitle("Success");
				success.setHeaderText(null);
				success.setContentText("Book updated!");
				success.showAndWait();

				clearFields();
				loadBooks();
			}
		} catch (SQLException e) {
			AlertUtil.showError("Error: " + e.getMessage());
		}
	}

	@FXML
	public void deleteBook() {
		if (inventory_bookID.getText().isEmpty()) {
			AlertUtil.showError("Select a book to delete");
			return;
		}

		try {
			Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
			confirm.setTitle("Delete Book");
			confirm.setHeaderText(null);
			confirm.setContentText("Delete this book?");

			if (confirm.showAndWait().get() == ButtonType.OK) {
				Integer bookId = Integer.parseInt(inventory_bookID.getText());
				bookDAO.deleteBook(bookId);

				Alert success = new Alert(Alert.AlertType.INFORMATION);
				success.setTitle("Success");
				success.setHeaderText(null);
				success.setContentText("Book deleted!");
				success.showAndWait();

				clearFields();
				loadBooks();
			}
		} catch (SQLException e) {
			AlertUtil.showError("Error: " + e.getMessage());
		}
	}

	@FXML
	public void clearFields() {
		inventory_bookID.clear();
		inventory_bookTitle.clear();
		inventory_author.clear();
		inventory_physicalCopies.clear();
		inventory_prices.clear();
		inventory_soldCopies.clear();
		inventory_imageView.setImage(null);
		imagePath = null;
		inventory_tableView.getSelectionModel().clearSelection();
	}

	private void setupInventoryTable() {
		inventory_col_bookID.setCellValueFactory(new PropertyValueFactory<>("bookID"));
		inventory_col_bookTitle.setCellValueFactory(new PropertyValueFactory<>("title"));
		inventory_col_author.setCellValueFactory(new PropertyValueFactory<>("author"));
		inventory_col_physicalCopies.setCellValueFactory(new PropertyValueFactory<>("physicalCopies"));
		inventory_col_prices.setCellValueFactory(new PropertyValueFactory<>("prices"));
		inventory_col_soldCopies.setCellValueFactory(new PropertyValueFactory<>("soldCopies"));

		inventory_tableView.setOnMouseClicked(event -> {
			if (event.getClickCount() == 1) {
				selectBook();
			}
		});
	}

	private void loadBooks() {
		try {
			bookList.clear();
			bookList.addAll(bookDAO.getAllBooks());
			inventory_tableView.setItems(bookList);
		} catch (SQLException e) {
			AlertUtil.showError("Error loading books");
		}
	}

	@FXML
	public void selectBook() {
		Book selectedBook = inventory_tableView.getSelectionModel().getSelectedItem();
		if (selectedBook != null) {
			inventory_bookID.setText(selectedBook.getBookID().toString());
			inventory_bookTitle.setText(selectedBook.getTitle());
			inventory_author.setText(selectedBook.getAuthor());
			inventory_physicalCopies.setText(selectedBook.getPhysicalCopies().toString());
			inventory_prices.setText(selectedBook.getPrices().toString());
			inventory_soldCopies.setText(selectedBook.getSoldCopies().toString());

			if (selectedBook.getImage() != null && !selectedBook.getImage().isEmpty()) {
				image = new Image(selectedBook.getImage(), 110, 143, false, true);
				inventory_imageView.setImage(image);
				imagePath = selectedBook.getImage();
			} else {
				inventory_imageView.setImage(null);
				imagePath = null;
			}
		}
	}

	private boolean validateInputs() {
		if (inventory_bookTitle.getText().isEmpty() || inventory_author.getText().isEmpty()
				|| inventory_physicalCopies.getText().isEmpty() || inventory_prices.getText().isEmpty()
				|| inventory_soldCopies.getText().isEmpty()) {

			AlertUtil.showError("Fill all fields!");
			return false;
		}

		try {
			if (!inventory_bookID.getText().isEmpty()) {
				Integer.parseInt(inventory_bookID.getText());
			}
			int physicalCopies = Integer.parseInt(inventory_physicalCopies.getText());
			int soldCopies = Integer.parseInt(inventory_soldCopies.getText());
			double price = Double.parseDouble(inventory_prices.getText());

			if (physicalCopies < 0 || soldCopies < 0 || price < 0) {
				AlertUtil.showError("Values cannot be negative!");
				return false;
			}
		} catch (NumberFormatException e) {
			AlertUtil.showError("Invalid number format!");
			return false;
		}

		return true;
	}

	private Book createBookFromInputs() {
		Integer bookId = inventory_bookID.getText().isEmpty() ? null : Integer.parseInt(inventory_bookID.getText());

		return new Book(bookId, inventory_bookTitle.getText(), inventory_author.getText(),
				Integer.parseInt(inventory_physicalCopies.getText()), Integer.parseInt(inventory_soldCopies.getText()),
				Double.parseDouble(inventory_prices.getText()), imagePath);
	}

	private void displayInventory() {
		setupInventoryTable();
		loadBooks();
	}

	@FXML
	private void refreshTable() {
		if (inventory_form.isVisible()) {
			loadBooks();
		} else if (customers_form.isVisible()) {
			loadOrders();
		}
	}

	private void setupInputValidation() {
		// Numeric validation for physical copies
		inventory_physicalCopies.textProperty().addListener((observable, oldValue, newValue) -> {
			if (!newValue.matches("\\d*")) {
				inventory_physicalCopies.setText(newValue.replaceAll("[^\\d]", ""));
			}
		});

		// Numeric validation for sold copies
		inventory_soldCopies.textProperty().addListener((observable, oldValue, newValue) -> {
			if (!newValue.matches("\\d*")) {
				inventory_soldCopies.setText(newValue.replaceAll("[^\\d]", ""));
			}
		});

		// Decimal validation for price
		inventory_prices.textProperty().addListener((observable, oldValue, newValue) -> {
			if (!newValue.matches("\\d*\\.?\\d*")) {
				inventory_prices.setText(oldValue);
			}
		});
	}

	private void setupTableContextMenu() {
		// Context menu for inventory table
		ContextMenu inventoryContextMenu = new ContextMenu();

		MenuItem editItem = new MenuItem("Edit");
		editItem.setOnAction(e -> selectBook());

		MenuItem deleteItem = new MenuItem("Delete");
		deleteItem.setOnAction(e -> deleteBook());

		MenuItem refreshItem = new MenuItem("Refresh");
		refreshItem.setOnAction(e -> refreshTable());

		inventoryContextMenu.getItems().addAll(editItem, deleteItem, new SeparatorMenuItem(), refreshItem);
		inventory_tableView.setContextMenu(inventoryContextMenu);

		// Context menu for customers table
		ContextMenu customersContextMenu = new ContextMenu();

		MenuItem refreshOrdersItem = new MenuItem("Refresh");
		refreshOrdersItem.setOnAction(e -> refreshTable());

		customersContextMenu.getItems().add(refreshOrdersItem);
		customers_tableView.setContextMenu(customersContextMenu);
	}

	@Override
	public void initialize(URL location, ResourceBundle resources) {
		// Initialize UI components
		displayUsername();
		setupInventoryTable();
		setupCustomersTable();
		setupInputValidation();
		setupTableContextMenu();

		// Load initial data
		loadBooks();
		updateDashboardStats();

		// Set initial form
		setActiveForm(admin_dashboard_form, dashboard_btn);

		// Setup automatic dashboard refresh
		dashboard_btn.setOnAction(event -> {
			switchForm(event);
			updateDashboardStats();
		});
	}
}
