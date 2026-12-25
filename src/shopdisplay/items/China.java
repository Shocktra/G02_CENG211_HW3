package shopdisplay.items;

// A piece of china in the shop.
public class China extends ShopItem {

	// Passes the common info to ShopItem.
	public China(char id, String name, ItemColor color, Size size, boolean startingItem) {
		super(id, name, color, size, startingItem);
	}

	// The type of every China object is CHINA.
	@Override
	public ItemType getType() {
		return ItemType.CHINA;
	}
}
