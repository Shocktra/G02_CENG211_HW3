package shopdisplay.items;

// A painting in the shop.
public class Painting extends ShopItem {

	// Passes the common info to ShopItem.
	public Painting(char id, String name, ItemColor color, Size size, boolean startingItem) {
		super(id, name, color, size, startingItem);
	}

	// The type of every Painting object is PAINTING.
	@Override
	public ItemType getType() {
		return ItemType.PAINTING;
	}
}
