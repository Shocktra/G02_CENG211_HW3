package shopdisplay.grid;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import shopdisplay.exceptions.InvalidInputException;

// Immutable location of a square. Rows and columns start from 1, like R1-C1.
public class Location {
	// Accepts both "R3-C1" and "3-1". Two digits are enough since the grid has at most 10 columns.
	private static final Pattern FORMAT = Pattern.compile("R(\\d{1,2})-C(\\d{1,2})|(\\d{1,2})-(\\d{1,2})",
			Pattern.CASE_INSENSITIVE);

	private final int row;
	private final int column;

	// Row 1 is the top row and column 1 is the leftmost column.
	public Location(int row, int column) {
		this.row = row;
		this.column = column;
	}

	// Converts the text to a location. It only checks the format, not the grid limits.
	public static Location parse(String text) throws InvalidInputException {
		Matcher matcher = FORMAT.matcher(text);
		if (!matcher.matches()) {
			throw new InvalidInputException("The location must be written like R3-C1 or 3-1.");
		}
		// groups 1-2 belong to the R3-C1 format, groups 3-4 belong to the 3-1 format
		int firstGroup = matcher.group(1) != null ? 1 : 3;
		return new Location(Integer.parseInt(matcher.group(firstGroup)),
				Integer.parseInt(matcher.group(firstGroup + 1)));
	}

	// Gives a new location which is moved by the given amounts.
	public Location shift(int rowAmount, int columnAmount) {
		return new Location(row + rowAmount, column + columnAmount);
	}

	// Gives the neighbor location in the given direction.
	public Location next(Direction direction) {
		return shift(direction.getRowStep(), direction.getColumnStep());
	}

	// getters
	public int getRow() {
		return row;
	}

	public int getColumn() {
		return column;
	}

	// For example "R3-C1".
	@Override
	public String toString() {
		return "R" + row + "-C" + column;
	}
}
