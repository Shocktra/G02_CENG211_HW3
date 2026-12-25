package shopdisplay.objects;

// Everything that can occupy a square of the display case.
public interface ICaseObject {

	// The 3 characters printed inside the square, for example "###".
	String getGridSymbol();

	// Tells if the player is allowed to move this object.
	boolean isMovable();

	// Tells if two items on the opposite sides of this object still count as adjacent.
	// The grid asks this instead of checking the class of the object.
	boolean isSeeThrough();

	// How the object is called inside messages, for example "a shelf square".
	String getDescription();
}
