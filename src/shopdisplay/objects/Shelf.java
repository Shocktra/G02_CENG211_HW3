package shopdisplay.objects;

// A shelf square. Items can stand on it and the customer can see through it.
public class Shelf implements ICaseObject {

	// Shelves are printed as |###|.
	@Override
	public String getGridSymbol() {
		return "###";
	}

	// Shelves are a part of the display case itself.
	@Override
	public boolean isMovable() {
		return false;
	}

	// Shelves do not block adjacency.
	@Override
	public boolean isSeeThrough() {
		return true;
	}

	// Used in the overlap message.
	@Override
	public String getDescription() {
		return "a shelf square";
	}
}
