package Model;

public class Payment {
	private Integer id;
	private String username;
	private String cardName;
	private String cardNumber;
	private String expirationDate;
	private String cvv;

	public Payment(Integer id, String username, String cardName, String cardNumber, String expirationDate, String cvv) {
		this.id = id;
		this.username = username;
		this.cardName = cardName;
		this.cardNumber = cardNumber;
		this.expirationDate = expirationDate;
		this.cvv = cvv;
	}

	// Getters and setters
	public Integer getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public String getCardName() {
		return cardName;
	}

	public String getCardNumber() {
		return cardNumber;
	}

	public String getExpirationDate() {
		return expirationDate;
	}

	public String getCvv() {
		return cvv;
	}
}