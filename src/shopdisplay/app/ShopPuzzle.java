package shopdisplay.app;

import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.Set;

import shopdisplay.customer.Customer;
import shopdisplay.exceptions.CustomerLeftException;
import shopdisplay.exceptions.InvalidInputException;
import shopdisplay.exceptions.InvalidPlacementException;
import shopdisplay.grid.DisplayCase;
import shopdisplay.grid.Location;
import shopdisplay.io.PuzzleFileReader;
import shopdisplay.items.ShopItem;

// One puzzle game. It owns the display case, and its inner ConsoleMenu talks to the player.
public class ShopPuzzle {
	private DisplayCase displayCase;
	// becomes true when the puzzle is solved or the player quits
	private boolean finished;

	// Starts the game immediately, since main only creates this object.
	public ShopPuzzle() {
		new ConsoleMenu().start();
	}

	// Options of the main menu in the printing order.
	private enum MenuOption {
		SHOW("Show the display case"),
		PLACE("Place an item"),
		REMOVE("Remove an item"),
		OPEN("Open the shop!"),
		RESET("Reset the display case"),
		QUIT("Quit");

		private final String label;

		// The label is the text shown in the menu.
		MenuOption(String label) {
			this.label = label;
		}

		// Menu numbers start from 1.
		private String getNumber() {
			return String.valueOf(ordinal() + 1);
		}
	}

	// Converts the text entered by the player to a value, or explains why it is incorrect.
	private interface InputParser<R> {
		R parse(String text) throws InvalidInputException;
	}

	// Handles all console operations. It is an inner class, so it can use the display case directly.
	private class ConsoleMenu {
		private final Scanner scanner = new Scanner(System.in, getConsoleEncoding());

		// Loads the puzzle and shows the main menu until the game is finished.
		private void start() {
			System.out.println("Welcome to Shop Display Puzzle App.");
			try {
				loadPuzzle();
				while (!finished) {
					printMainMenu();
					runOption(ask("Please enter your choice: ", "Please reenter your choice: ", this::parseOption));
				}
			} catch (NoSuchElementException e) {
				// the console is closed (e.g. Ctrl+Z), we cannot ask anything anymore
				System.out.println("\nThere is no more input. The app is closing.");
			}
		}

		// The console may use a different encoding than Java's default. Without this, absolute paths
		// with Turkish letters cannot be found. Older Java versions do not have these properties.
		private String getConsoleEncoding() {
			String encoding = System.getProperty("stdin.encoding", System.getProperty("stdout.encoding"));
			return encoding != null ? encoding : System.getProperty("file.encoding");
		}

		// Asks for the puzzle file until a valid one is entered.
		private void loadPuzzle() {
			PuzzleFileReader reader = new PuzzleFileReader();
			displayCase = ask("Please enter the name of the puzzle file: ",
					"Please reenter the name of the puzzle file: ", reader::read);
			System.out.println("The puzzle file has been loaded. The display case (" + displayCase.getSize()
					+ ") is being prepared.");
			System.out.println("Your goal is to place all items so that the customer buys every single one of them.");
			System.out.println();
			printDisplayCase("The initial state of the display case:");
		}

		// Asks the same question until the parser accepts the answer. All inputs of the game use this method.
		private <R> R ask(String question, String retryQuestion, InputParser<R> parser) {
			System.out.print(question);
			while (true) {
				try {
					return parser.parse(scanner.nextLine().trim());
				} catch (InvalidInputException e) {
					System.out.print("INCORRECT INPUT: " + e.getMessage() + " " + retryQuestion);
				}
			}
		}

		// Prints the options with the number of items left.
		private void printMainMenu() {
			System.out.println();
			System.out.println("=====> MAIN MENU (Items left to place: " + displayCase.getUnplacedItemCount() + ")");
			for (MenuOption option : MenuOption.values()) {
				System.out.println("[" + option.getNumber() + "] " + option.label);
			}
		}

		// Finds the menu option with the entered number.
		private MenuOption parseOption(String text) throws InvalidInputException {
			for (MenuOption option : MenuOption.values()) {
				if (option.getNumber().equals(text)) {
					return option;
				}
			}
			throw new InvalidInputException("There is no such option in the menu.");
		}

		// Runs the chosen option. Broken placement rules are handled here for both placing and removing.
		private void runOption(MenuOption option) {
			try {
				switch (option) {
					case SHOW:
						printDisplayCase("The current state of the display case:");
						break;
					case PLACE:
						placeItem();
						break;
					case REMOVE:
						removeItem();
						break;
					case OPEN:
						openShop();
						break;
					case RESET:
						displayCase.reset();
						printDisplayCase("The display case has been reset. The new state of the display case:");
						break;
					case QUIT:
						finished = true;
						System.out.println("Thank you for playing. Goodbye!");
						break;
				}
			} catch (InvalidPlacementException e) {
				printError(e);
			}
		}

		// Asks for an item and a location, then places the item.
		private void placeItem() throws InvalidPlacementException {
			if (displayCase.getUnplacedItemCount() == 0) {
				System.out.println("There is no item left to place.");
				return;
			}
			ShopItem item = askItem("place", false);
			Location location = ask("Please enter the location of the top-left square for " + item.getDescription()
					+ " (" + item.getSize() + "): ", "Please reenter the location: ", this::parseLocation);
			displayCase.placeItem(item, location);
			printDisplayCase(item.getDescription() + " has been placed on " + location
					+ ". The new state of the display case:");
		}

		// Asks for an item and removes it.
		private void removeItem() throws InvalidPlacementException {
			if (!displayCase.hasRemovableItem()) {
				System.out.println("There is no item to remove.");
				return;
			}
			ShopItem item = askItem("remove", true);
			displayCase.removeItem(item);
			printDisplayCase(item.getDescription() + " has been removed. The new state of the display case:");
		}

		// Asks for an item ID. Placing needs an unplaced item, removing needs a placed one.
		private ShopItem askItem(String action, boolean mustBePlaced) {
			return ask("Please enter the ID of the item you want to " + action + ": ",
					"Please reenter the ID of the item: ", text -> parseItem(text, mustBePlaced));
		}

		// Finds the item with the entered ID and checks if it can be chosen for the action.
		private ShopItem parseItem(String text, boolean mustBePlaced) throws InvalidInputException {
			ShopItem item = displayCase.findItem(text);
			if (item == null) {
				throw new InvalidInputException("There is no item with the ID \"" + text + "\".");
			}
			if (displayCase.isPlaced(item) != mustBePlaced) {
				throw new InvalidInputException(
						item.getDescription() + (mustBePlaced ? " is not placed yet." : " is already placed."));
			}
			return item;
		}

		// Accepts only the locations inside the grid.
		private Location parseLocation(String text) throws InvalidInputException {
			Location location = Location.parse(text);
			if (!displayCase.contains(location)) {
				throw new InvalidInputException("The location is not valid.");
			}
			return location;
		}

		// Lets a customer in if everything is placed. The game finishes only if all items are sold.
		private void openShop() {
			if (displayCase.getUnplacedItemCount() > 0) {
				System.out.println("WARNING: The shop cannot be opened while there are items left to place.");
				return;
			}
			System.out.println("---> THE SHOP IS OPEN! A customer walks in...");
			try {
				Set<ShopItem> soldItems = new Customer(displayCase).goShopping();
				printSoldItems(soldItems.size());
				System.out.println("******** ALL ITEMS ARE SOLD! ********");
				System.out.println("The puzzle has been SUCCESSFULLY solved!");
				finished = true;
			} catch (CustomerLeftException e) {
				printError(e);
				printSoldItems(e.getSoldItemCount());
				System.out.println("******** FAILURE! THE CUSTOMER LEFT THE SHOP! ********");
				System.out.println("All items are put back on the display case. You can rearrange them and try again.");
			}
		}

		// Used by both the SUCCESS and the FAILURE messages.
		private void printSoldItems(int soldItemCount) {
			System.out.println("Sold items: " + soldItemCount + "/" + displayCase.getItemCount());
		}

		// Prints a title and the display case with the item list.
		private void printDisplayCase(String title) {
			System.out.println(title);
			System.out.print(displayCase);
		}

		// Prints the exception with its class name, like in the example scenario.
		private void printError(Exception e) {
			System.out.println("ERROR (" + e.getClass().getSimpleName() + "): " + e.getMessage());
		}
	}
}
