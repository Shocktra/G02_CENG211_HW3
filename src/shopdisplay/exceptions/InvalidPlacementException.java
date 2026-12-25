package shopdisplay.exceptions;

// Thrown when placing or removing an item breaks the rules of the display case.
// The menu handles it by cancelling the action and returning to the main menu.
public class InvalidPlacementException extends Exception {

	// The message explains which rule is broken.
	public InvalidPlacementException(String message) {
		super(message);
	}
}
