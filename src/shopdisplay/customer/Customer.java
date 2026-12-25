package shopdisplay.customer;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import shopdisplay.exceptions.CustomerLeftException;
import shopdisplay.grid.DisplayCase;
import shopdisplay.items.ShopItem;

// The single customer of the shop. A new customer is created every time the shop opens.
public class Customer {
	private final DisplayCase displayCase;
	// we often ask "is it bought?" and the buying order matters, LinkedHashSet is good at both
	private final Set<ShopItem> boughtItems = new LinkedHashSet<>();

	// The customer only looks at the display case, never changes it.
	public Customer(DisplayCase displayCase) {
		this.displayCase = displayCase;
	}

	// Simulates the whole trip and returns the bought items in order.
	// If the customer leaves early, the exception explains the reason.
	public Set<ShopItem> goShopping() throws CustomerLeftException {
		ShopItem lastBought = displayCase.getStartingItem();
		boughtItems.add(lastBought);
		System.out.println("The customer sees the starting item " + describe(lastBought) + " and buys it.");

		while (boughtItems.size() < displayCase.getItemCount()) {
			ShopItem next = chooseNextItem(lastBought);
			boughtItems.add(next);
			System.out.println("The customer buys " + describe(next) + " ---> " + next.getMatchReason(lastBought)
					+ " as " + lastBought.getDescription() + ".");
			// only the last bought item is used for the next comparison
			lastBought = next;
		}
		return boughtItems;
	}

	// The customer continues only if there is exactly one wanted item.
	private ShopItem chooseNextItem(ShopItem lastBought) throws CustomerLeftException {
		List<ShopItem> wantedItems = findWantedItems(lastBought);
		if (wantedItems.isEmpty()) {
			throw new CustomerLeftException("The customer left since there is no adjacent item with the same color"
					+ " or type as " + lastBought.getDescription() + ".", boughtItems.size());
		}
		if (wantedItems.size() > 1) {
			throw new CustomerLeftException("The customer left since they could not decide between "
					+ joinDescriptions(wantedItems) + " after buying " + lastBought.getDescription() + ".",
					boughtItems.size());
		}
		return wantedItems.get(0);
	}

	// Adjacent items that are not bought yet and match the last bought item.
	private List<ShopItem> findWantedItems(ShopItem lastBought) {
		List<ShopItem> wantedItems = new ArrayList<>();
		for (ShopItem item : displayCase.getAdjacentItems(lastBought)) {
			if (!boughtItems.contains(item) && item.matches(lastBought)) {
				wantedItems.add(item);
			}
		}
		return wantedItems;
	}

	// For example "Moon Mug (A) [YELLOW CUP]".
	private String describe(ShopItem item) {
		return item.getDescription() + " [" + item.getColor() + " " + item.getType() + "]";
	}

	// Writes the items as "X (B), Y (C) and Z (D)".
	private String joinDescriptions(List<ShopItem> items) {
		StringBuilder text = new StringBuilder(items.get(0).getDescription());
		for (int i = 1; i < items.size(); i++) {
			text.append(i == items.size() - 1 ? " and " : ", ").append(items.get(i).getDescription());
		}
		return text.toString();
	}
}
