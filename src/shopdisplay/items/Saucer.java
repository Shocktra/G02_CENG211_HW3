package shopdisplay.items;

// A saucer in the shop.
public class Saucer extends ShopItem {

	// Passes the common info to ShopItem.
	public Saucer(char id, String name, ItemColor color, Size size, boolean startingItem) {
		super(id, name, color, size, startingItem);
	}

	// The type of every Saucer object is SAUCER.
	@Override
	public ItemType getType() {
		return ItemType.SAUCER;
	}
}
