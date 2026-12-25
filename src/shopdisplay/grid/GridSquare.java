package shopdisplay.grid;

import shopdisplay.objects.ICaseObject;

// One square of the grid. It is a container that holds one object or nothing.
public class GridSquare<T extends ICaseObject> {
	private static final String EMPTY_SYMBOL = "   ";

	// null means the square is empty
	private T content;

	// Puts the object into this square.
	public void setContent(T content) {
		this.content = content;
	}

	// Makes the square empty again.
	public void clear() {
		content = null;
	}

	// Tells if there is nothing in the square.
	public boolean isEmpty() {
		return content == null;
	}

	// Returns null if the square is empty.
	public T getContent() {
		return content;
	}

	// The object decides how it is printed, an empty square is only spaces.
	@Override
	public String toString() {
		return isEmpty() ? EMPTY_SYMBOL : content.getGridSymbol();
	}
}
