package shopdisplay.exceptions;

// Thrown when the customer leaves the shop before buying every item.
public class CustomerLeftException extends Exception {
	private final int soldItemCount;

	// Keeps the sold item count too, since the FAILURE message has to show it.
	public CustomerLeftException(String message, int soldItemCount) {
		super(message);
		this.soldItemCount = soldItemCount;
	}

	// Number of items bought before the customer left.
	public int getSoldItemCount() {
		return soldItemCount;
	}
}
