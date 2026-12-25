package shopdisplay.exceptions;

// Thrown when the puzzle file is missing or breaks the file format rules.
// It is a kind of invalid input, because the solution is the same: ask for the file name again.
public class InvalidPuzzleFileException extends InvalidInputException {

	// The message explains what is wrong with the file.
	public InvalidPuzzleFileException(String message) {
		super(message);
	}
}
