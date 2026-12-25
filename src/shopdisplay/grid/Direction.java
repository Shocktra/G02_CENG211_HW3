package shopdisplay.grid;

// The 4 directions used for adjacency. Diagonals do not count.
public enum Direction {
	UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1);

	private final int rowStep;
	private final int columnStep;

	// Steps show how the row and the column change in this direction.
	Direction(int rowStep, int columnStep) {
		this.rowStep = rowStep;
		this.columnStep = columnStep;
	}

	// getters
	public int getRowStep() {
		return rowStep;
	}

	public int getColumnStep() {
		return columnStep;
	}
}
