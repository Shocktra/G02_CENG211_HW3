package shopdisplay.exceptions;

// Thrown when the user enters something that cannot be understood.
// The menu handles it by asking for the same input again.
public class InvalidInputException extends Exception {

	// The message explains the problem to the user.
	public InvalidInputException(String message) {
		super(message);
	}
}
