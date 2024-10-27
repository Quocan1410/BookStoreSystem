package Model;

import java.time.LocalDateTime;

public class ShoppingCartItem {
    private Integer id;
    private String username;
    private Integer bookId;
    private Integer quantity;
    private LocalDateTime addedTime;

    // Constructor to initialize all fields
    public ShoppingCartItem(Integer id, String username, Integer bookId, Integer quantity, LocalDateTime addedTime) {
        this.id = id;
        this.username = username;
        this.bookId = bookId;
        this.quantity = quantity;
        this.addedTime = addedTime;
    }

    public Integer getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Integer getBookId() {
        return bookId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public LocalDateTime getAddedTime() {
        return addedTime;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setBookId(Integer bookId) {
        this.bookId = bookId;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public void setAddedTime(LocalDateTime addedTime) {
        this.addedTime = addedTime;
    }
}
