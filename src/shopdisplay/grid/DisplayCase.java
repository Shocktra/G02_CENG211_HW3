package shopdisplay.grid;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import shopdisplay.exceptions.InvalidPlacementException;
import shopdisplay.items.ShopItem;
import shopdisplay.items.Size;
import shopdisplay.objects.ICaseObject;

// The display case of the shop. It knows the items, their locations and the placement rules.
public class DisplayCase {
	// the name column of the item list is wider only if a longer name exists
	private static final int MIN_NAME_WIDTH = 19;

	private final DisplayGrid<ICaseObject> grid;
	private final ShopItem startingItem;
	// all items in ID order, the starting item is the first one
	private final List<ShopItem> items = new ArrayList<>();
	// only the placed items are in this map
	private final Map<ShopItem, Location> placements = new HashMap<>();

	// Places the starting item immediately. It has to follow the same rules as the other items.
	public DisplayCase(DisplayGrid<ICaseObject> grid, ShopItem startingItem, Location startingLocation,
			List<ShopItem> otherItems) throws InvalidPlacementException {
		this.grid = grid;
		this.startingItem = startingItem;
		items.add(startingItem);
		items.addAll(otherItems);
		placeItem(startingItem, startingLocation);
	}

	// Places the item if all rules are followed. Nothing changes if a rule is broken.
	public void placeItem(ShopItem item, Location location) throws InvalidPlacementException {
		checkPlacement(item, location);
		for (GridSquare<ICaseObject> square : grid.getAreaSquares(location, item.getSize())) {
			// every square holds the same item object
			square.setContent(item);
		}
		placements.put(item, location);
	}

	// Throws an exception for the first broken rule: fitting, overlapping, midair.
	private void checkPlacement(ShopItem item, Location location) throws InvalidPlacementException {
		// the menu never lets this happen, but the display case should be safe without the menu too
		if (isPlaced(item)) {
			throw new InvalidPlacementException(item.getDescription() + " is already placed.");
		}
		String problem = item.getDescription() + " cannot be placed on " + location + " since it ";
		if (!grid.containsArea(location, item.getSize())) {
			throw new InvalidPlacementException(problem + "does not completely fit inside the grid.");
		}
		for (GridSquare<ICaseObject> square : grid.getAreaSquares(location, item.getSize())) {
			if (!square.isEmpty()) {
				throw new InvalidPlacementException(
						problem + "would overlap " + square.getContent().getDescription() + ".");
			}
		}
		if (!isSupported(item, location, null)) {
			throw new InvalidPlacementException(problem + "would be floating in midair.");
		}
	}

	// Tells if at least one square under the item can hold it. The ignored object does not count
	// as a support, so we can ask "what if this item was not here?" without changing the grid.
	private boolean isSupported(ShopItem item, Location location, ICaseObject ignored) {
		Location below = location.shift(item.getSize().getRows(), 0);
		// the row under the last row is the floor
		if (!grid.contains(below)) {
			return true;
		}
		Size bottomEdge = new Size(1, item.getSize().getColumns());
		for (GridSquare<ICaseObject> square : grid.getAreaSquares(below, bottomEdge)) {
			if (!square.isEmpty() && square.getContent() != ignored) {
				return true;
			}
		}
		return false;
	}

	// Removes the item if it is movable and no other item needs it as a support.
	public void removeItem(ShopItem item) throws InvalidPlacementException {
		if (!isPlaced(item)) {
			throw new InvalidPlacementException(item.getDescription() + " is not placed yet.");
		}
		if (!item.isMovable()) {
			throw new InvalidPlacementException(
					item.getDescription() + " is the starting item. It is fixed and cannot be removed.");
		}
		for (ShopItem other : getPlacedItems()) {
			if (other != item && !isSupported(other, getLocation(other), item)) {
				throw new InvalidPlacementException(item.getDescription() + " cannot be removed since "
						+ other.getDescription() + " would be left floating in midair.");
			}
		}
		takeOut(item);
	}

	// Removes every item except the starting item. All of them leave together,
	// so there is no need to check for floating items.
	public void reset() {
		for (ShopItem item : getPlacedItems()) {
			if (item.isMovable()) {
				takeOut(item);
			}
		}
	}

	// Clears the squares of the item without checking any rule.
	private void takeOut(ShopItem item) {
		Location location = placements.remove(item);
		for (GridSquare<ICaseObject> square : grid.getAreaSquares(location, item.getSize())) {
			square.clear();
		}
	}

	// Finds the items adjacent to a placed item. The same neighbor can be seen from several squares,
	// so we use a set. TreeSet also keeps them in ID order for the messages.
	public Set<ShopItem> getAdjacentItems(ShopItem item) {
		Set<ShopItem> adjacentItems = new TreeSet<>();
		for (Location location : grid.getAreaLocations(getLocation(item), item.getSize())) {
			for (Direction direction : Direction.values()) {
				ICaseObject seen = grid.findVisibleObject(location, direction);
				// inner squares of the item see the item itself, and blocked squares are not items
				if (seen != item && seen instanceof ShopItem) {
					adjacentItems.add((ShopItem) seen);
				}
			}
		}
		return adjacentItems;
	}

	// Finds an item by its ID, case-insensitively. Returns null if there is no such item.
	public ShopItem findItem(String id) {
		for (ShopItem item : items) {
			if (String.valueOf(item.getId()).equalsIgnoreCase(id)) {
				return item;
			}
		}
		return null;
	}

	// Tells if the item is on the display case.
	public boolean isPlaced(ShopItem item) {
		return placements.containsKey(item);
	}

	// Tells if the location is one of the squares of the display case.
	public boolean contains(Location location) {
		return grid.contains(location);
	}

	// Gives the placed items in ID order. It is a new list, so items can be removed while looping.
	private List<ShopItem> getPlacedItems() {
		List<ShopItem> placedItems = new ArrayList<>();
		for (ShopItem item : items) {
			if (isPlaced(item)) {
				placedItems.add(item);
			}
		}
		return placedItems;
	}

	// Number of items that are waiting to be placed.
	public int getUnplacedItemCount() {
		return items.size() - placements.size();
	}

	// The starting item is always placed but it can never be removed, so we look for another one.
	public boolean hasRemovableItem() {
		return placements.size() > 1;
	}

	// Number of all items, including the starting item.
	public int getItemCount() {
		return items.size();
	}

	// getters
	public ShopItem getStartingItem() {
		return startingItem;
	}

	public Size getSize() {
		return grid.getSize();
	}

	// Returns null if the item is not placed.
	public Location getLocation(ShopItem item) {
		return placements.get(item);
	}

	// The grid and the item list are always printed together.
	@Override
	public String toString() {
		int nameWidth = MIN_NAME_WIDTH;
		for (ShopItem item : items) {
			nameWidth = Math.max(nameWidth, item.getName().length());
		}
		StringBuilder text = new StringBuilder(grid + "Items:\n");
		for (ShopItem item : items) {
			text.append(formatItemLine(item, nameWidth)).append("\n");
		}
		return text.toString();
	}

	// One line of the item list. All lines use the same name width, so the columns stay aligned.
	private String formatItemLine(ShopItem item, int nameWidth) {
		String place = isPlaced(item) ? getLocation(item).toString() : "NOT PLACED";
		String note = item.isStartingItem() ? " (STARTING ITEM)" : "";
		return String.format("  %s - %-" + nameWidth + "s %-8s%-10s%-5s---> %s%s", item.getId(), item.getName(), item.getColor(),
				item.getType(), item.getSize(), place, note);
	}
}
