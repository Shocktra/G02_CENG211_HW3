/*
 * ANSWER TO COLLECTIONS QUESTION:
 * We store the squares in an ArrayList of rows, where each row is an ArrayList of GridSquare objects.
 * The size of the grid never changes after the puzzle is loaded, so we never insert or delete in the
 * middle, which is the weak side of ArrayList. On the other hand, almost every operation (overlap check,
 * midair check, adjacency check) goes directly to a square by its row and column, and ArrayList does this
 * in O(1) time. A LinkedList would have to walk to the square every time.
 * We also print the grid row by row, and lists keep this order naturally. A HashMap with locations as
 * keys would also find a square in O(1), but it would need hashing and an extra key object for every
 * square. This brings no benefit here, because every square of our grid exists, even if it is empty,
 * and the row and column numbers can already be used as list indexes.
 * A Set is not suitable because the position of a square matters.
 * Finally, a plain 2D array cannot be created with a generic type like GridSquare<T> without an unsafe
 * cast, but ArrayList works with generics safely.
 */
package shopdisplay.grid;

import java.util.ArrayList;
import java.util.List;

import shopdisplay.items.Size;
import shopdisplay.objects.ICaseObject;

// The 2D grid of the display case. It only knows about squares, not about the game rules.
public class DisplayGrid<T extends ICaseObject> {
	private final List<List<GridSquare<T>>> rows = new ArrayList<>();
	private final Size size;

	// Creates a grid with the given size. All squares are empty at first.
	public DisplayGrid(Size size) {
		this.size = size;
		for (int i = 0; i < size.getRows(); i++) {
			List<GridSquare<T>> row = new ArrayList<>();
			for (int j = 0; j < size.getColumns(); j++) {
				row.add(new GridSquare<>());
			}
			rows.add(row);
		}
	}

	// Tells if the location is inside the grid.
	public boolean contains(Location location) {
		return location.getRow() >= 1 && location.getRow() <= size.getRows() && location.getColumn() >= 1
				&& location.getColumn() <= size.getColumns();
	}

	// Tells if the whole area is inside the grid. Checking two opposite corners is enough.
	public boolean containsArea(Location topLeft, Size areaSize) {
		return contains(topLeft)
				&& contains(topLeft.shift(areaSize.getRows() - 1, areaSize.getColumns() - 1));
	}

	// Gives the square at the location. Locations start from 1 but list indexes start from 0.
	public GridSquare<T> getSquare(Location location) {
		return rows.get(location.getRow() - 1).get(location.getColumn() - 1);
	}

	// Gives all squares of a rectangular area.
	public List<GridSquare<T>> getAreaSquares(Location topLeft, Size areaSize) {
		List<GridSquare<T>> squares = new ArrayList<>();
		for (Location location : getAreaLocations(topLeft, areaSize)) {
			squares.add(getSquare(location));
		}
		return squares;
	}

	// Gives all locations of a rectangular area.
	public List<Location> getAreaLocations(Location topLeft, Size areaSize) {
		List<Location> locations = new ArrayList<>();
		for (int i = 0; i < areaSize.getRows(); i++) {
			for (int j = 0; j < areaSize.getColumns(); j++) {
				locations.add(topLeft.shift(i, j));
			}
		}
		return locations;
	}

	// Looks from a square in one direction and gives the first object that blocks the view.
	// Shelves are skipped. Returns null if an empty square or the end of the grid comes first.
	public T findVisibleObject(Location start, Direction direction) {
		Location current = start.next(direction);
		while (contains(current) && !getSquare(current).isEmpty()) {
			T content = getSquare(current).getContent();
			if (!content.isSeeThrough()) {
				return content;
			}
			current = current.next(direction);
		}
		return null;
	}

	// Draws the grid with row and column names.
	@Override
	public String toString() {
		StringBuilder header = new StringBuilder("     ");
		StringBuilder border = new StringBuilder("    +");
		for (int column = 1; column <= size.getColumns(); column++) {
			header.append(String.format("%-4s", "C" + column));
			border.append("---+");
		}

		StringBuilder text = new StringBuilder(header.toString().stripTrailing() + "\n" + border + "\n");
		for (int i = 0; i < rows.size(); i++) {
			text.append(String.format("%-4s|", "R" + (i + 1)));
			for (GridSquare<T> square : rows.get(i)) {
				text.append(square).append("|");
			}
			text.append("\n").append(border).append("\n");
		}
		return text.toString();
	}

	// getter
	public Size getSize() {
		return size;
	}
}
