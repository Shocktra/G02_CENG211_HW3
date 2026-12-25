package shopdisplay.items;

// A cup in the shop.
public class Cup extends ShopItem {

	// Passes the common info to ShopItem.
	public Cup(char id, String name, ItemColor color, Size size, boolean startingItem) {
		super(id, name, color, size, startingItem);
	}

	// The type of every Cup object is CUP.
	@Override
	public ItemType getType() {
		return ItemType.CUP;
	}
}
