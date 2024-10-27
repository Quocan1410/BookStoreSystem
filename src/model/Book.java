package Model;

public class Book {
	private Integer bookID;
	private String title;
	private String author;
	private Integer physicalCopies;
	private Integer soldCopies;
	private Double prices;
	private String image;

	public Book(Integer bookID, String title, String author, Integer physicalCopies, Integer soldCopies, Double prices,
			String image) {
		this.bookID = bookID;
		this.title = title;
		this.author = author;
		this.physicalCopies = physicalCopies;
		this.soldCopies = soldCopies;
		this.prices = prices;
		this.image = image;
	}

	// Standard getters and setters
	public Integer getBookID() {
		return bookID;
	}

	public String getTitle() {
		return title;
	}

	public String getAuthor() {
		return author;
	}

	public Integer getPhysicalCopies() {
		return physicalCopies;
	}

	public Integer getSoldCopies() {
		return soldCopies;
	}

	public Double getPrices() {
		return prices;
	}

	public String getImage() {
		return image;
	}
}
