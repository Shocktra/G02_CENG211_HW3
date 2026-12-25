package shopdisplay.items;

import shopdisplay.objects.ICaseObject;

// Common part of all items in the shop. An item does not know its own location,
// the display case keeps the locations. This way there is only one place to update.
public abstract class ShopItem implements ICaseObject, Comparable<ShopItem> {
	private final char id;
	private final String name;
	private final ItemColor color;
	private final Size size;
	private final boolean startingItem;

	// Sets the common item info.
	protected ShopItem(char id, String name, ItemColor color, Size size, boolean startingItem) {
		this.id = id;
		this.name = name;
		this.color = color;
		this.size = size;
		this.startingItem = startingItem;
	}

	// Every subclass tells its own type.
	public abstract ItemType getType();

	// The customer wants an item if it has the same color OR the same type.
	public boolean matches(ShopItem other) {
		return hasSameColor(other) || hasSameType(other);
	}

	// Explains why two matching items match, for example "same color".
	public String getMatchReason(ShopItem other) {
		if (hasSameColor(other) && hasSameType(other)) {
			return "same color and type";
		}
		return hasSameColor(other) ? "same color" : "same type";
	}

	// Compares only the colors.
	private boolean hasSameColor(ShopItem other) {
		return color == other.color;
	}

	// Compares only the types.
	private boolean hasSameType(ShopItem other) {
		return getType() == other.getType();
	}

	// The ID is printed in the middle of the square, for example | B |.
	@Override
	public String getGridSymbol() {
		return " " + id + " ";
	}

	// Only the starting item is fixed.
	@Override
	public boolean isMovable() {
		return !startingItem;
	}

	// The customer cannot see what is behind an item.
	@Override
	public boolean isSeeThrough() {
		return false;
	}

	// Name and ID together, for example "Moon Mug (A)".
	@Override
	public String getDescription() {
		return name + " (" + id + ")";
	}

	// Items are ordered by ID, so sorted collections list them like the puzzle file.
	@Override
	public int compareTo(ShopItem other) {
		return Character.compare(id, other.id);
	}

	// getters
	public char getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public ItemColor getColor() {
		return color;
	}

	public Size getSize() {
		return size;
	}

	public boolean isStartingItem() {
		return startingItem;
	}
}
