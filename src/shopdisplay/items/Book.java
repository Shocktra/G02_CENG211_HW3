package shopdisplay.items;

// A book in the shop.
public class Book extends ShopItem {

	// Passes the common info to ShopItem.
	public Book(char id, String name, ItemColor color, Size size, boolean startingItem) {
		super(id, name, color, size, startingItem);
	}

	// The type of every Book object is BOOK.
	@Override
	public ItemType getType() {
		return ItemType.BOOK;
	}
}
