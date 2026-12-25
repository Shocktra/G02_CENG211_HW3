package shopdisplay.objects;

// An unusable square of the display case (e.g. a drawer). Items can stand on it.
public class BlockedSquare implements ICaseObject {

	// Blocked squares are printed as |XXX|.
	@Override
	public String getGridSymbol() {
		return "XXX";
	}

	// Blocked squares are a part of the display case itself.
	@Override
	public boolean isMovable() {
		return false;
	}

	// Unlike shelves, blocked squares do block adjacency.
	@Override
	public boolean isSeeThrough() {
		return false;
	}

	// Used in the overlap message.
	@Override
	public String getDescription() {
		return "a blocked square";
	}
}
