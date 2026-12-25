package shopdisplay.items;

// The 7 item types. Each type knows how to create an object of its own subclass,
// so no other class needs a long if/switch to choose the correct constructor.
public enum ItemType {
	TEAPOT(Teapot::new),
	CUP(Cup::new),
	SAUCER(Saucer::new),
	CHINA(China::new),
	CLOCK(Clock::new),
	BOOK(Book::new),
	PAINTING(Painting::new);

	private final ItemCreator creator;

	// Each constant gives the constructor of its subclass.
	ItemType(ItemCreator creator) {
		this.creator = creator;
	}

	// Creates an item of this type.
	public ShopItem createItem(char id, String name, ItemColor color, Size size, boolean startingItem) {
		return creator.create(id, name, color, size, startingItem);
	}

	// Matches the constructors of all ShopItem subclasses.
	private interface ItemCreator {
		ShopItem create(char id, String name, ItemColor color, Size size, boolean startingItem);
	}
}
