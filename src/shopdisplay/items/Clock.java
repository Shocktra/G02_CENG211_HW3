package shopdisplay.items;

// A clock in the shop.
public class Clock extends ShopItem {

	// Passes the common info to ShopItem.
	public Clock(char id, String name, ItemColor color, Size size, boolean startingItem) {
		super(id, name, color, size, startingItem);
	}

	// The type of every Clock object is CLOCK.
	@Override
	public ItemType getType() {
		return ItemType.CLOCK;
	}
}
