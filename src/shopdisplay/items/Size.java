package shopdisplay.items;

// Immutable size given as rows x columns.
public class Size {
	private final int rows;
	private final int columns;

	// Rows is the height, columns is the width.
	public Size(int rows, int columns) {
		this.rows = rows;
		this.columns = columns;
	}

	// getters
	public int getRows() {
		return rows;
	}

	public int getColumns() {
		return columns;
	}

	// Same format as the puzzle file, for example "3x2".
	@Override
	public String toString() {
		return rows + "x" + columns;
	}
}
