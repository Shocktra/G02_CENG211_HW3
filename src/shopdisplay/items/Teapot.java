package shopdisplay.items;

// A teapot in the shop.
public class Teapot extends ShopItem {

	// Passes the common info to ShopItem.
	public Teapot(char id, String name, ItemColor color, Size size, boolean startingItem) {
		super(id, name, color, size, startingItem);
	}

	// The type of every Teapot object is TEAPOT.
	@Override
	public ItemType getType() {
		return ItemType.TEAPOT;
	}
}
