package shopdisplay.io;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import shopdisplay.exceptions.InvalidInputException;
import shopdisplay.exceptions.InvalidPlacementException;
import shopdisplay.exceptions.InvalidPuzzleFileException;
import shopdisplay.grid.DisplayCase;
import shopdisplay.grid.DisplayGrid;
import shopdisplay.grid.Location;
import shopdisplay.items.ItemColor;
import shopdisplay.items.ItemType;
import shopdisplay.items.ShopItem;
import shopdisplay.items.Size;
import shopdisplay.objects.BlockedSquare;
import shopdisplay.objects.ICaseObject;
import shopdisplay.objects.Shelf;

// Reads a puzzle file and prepares the display case from it.
public class PuzzleFileReader {
	private static final int MAX_ROWS = 9;
	private static final int MAX_COLUMNS = 10;
	private static final int MAX_ITEMS = 20;
	private static final char STARTING_ITEM_ID = 'A';
	private static final String COMMENT_START = "//";
	private static final Pattern SIZE_FORMAT = Pattern.compile("(\\d{1,4})x(\\d{1,4})", Pattern.CASE_INSENSITIVE);

	// name, color, type, size
	private static final int ITEM_FIELD_COUNT = 4;
	// the START line also has a location
	private static final int START_FIELD_COUNT = 5;

	// Reads the file at the relative or absolute path. Every problem is reported with
	// the same exception type, so the caller has only one case to handle.
	public DisplayCase read(String path) throws InvalidPuzzleFileException {
		List<String> lines = readLines(path);
		// SIZE is needed to read the layout, so we find it first. The line order does not matter this way.
		Size gridSize = findGridSize(lines);
		DisplayGrid<ICaseObject> grid = null;
		String startText = null;
		List<String> itemTexts = new ArrayList<>();

		Iterator<String> iterator = lines.iterator();
		while (iterator.hasNext()) {
			String line = iterator.next();
			switch (getKeyword(line)) {
				case "SIZE":
					// already handled by findGridSize
					break;
				case "LAYOUT":
					if (grid != null) {
						throw new InvalidPuzzleFileException("There is more than one LAYOUT in the file.");
					}
					grid = readLayout(iterator, gridSize);
					break;
				case "START":
					if (startText != null) {
						throw new InvalidPuzzleFileException("There is more than one START line in the file.");
					}
					startText = getContent(line);
					break;
				case "ITEM":
					itemTexts.add(getContent(line));
					break;
				default:
					throw new InvalidPuzzleFileException("The line \"" + line + "\" is not expected. It is either an"
							+ " extra layout row or it starts with an unknown keyword.");
			}
		}

		if (grid == null) {
			throw new InvalidPuzzleFileException("There is no LAYOUT in the file.");
		}
		if (startText == null) {
			throw new InvalidPuzzleFileException("There is no START line in the file.");
		}
		return createDisplayCase(grid, startText, itemTexts);
	}

	// Reads the lines of the file without the empty lines and the comments.
	private List<String> readLines(String path) throws InvalidPuzzleFileException {
		List<String> lines = new ArrayList<>();
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(path), "UTF-8"))) {
			String line;
			while ((line = reader.readLine()) != null) {
				// some editors (e.g. Notepad) can add an invisible BOM character to the start of the file
				line = line.replace("\uFEFF", "").trim();
				if (!line.isEmpty() && !line.startsWith(COMMENT_START)) {
					lines.add(line);
				}
			}
		} catch (FileNotFoundException e) {
			throw new InvalidPuzzleFileException("The file \"" + path + "\" cannot be found.");
		} catch (IOException e) {
			throw new InvalidPuzzleFileException("The file \"" + path + "\" cannot be read.");
		}
		return lines;
	}

	// Gives the first word of the line in upper case. Locale.ROOT is important here:
	// on a Turkish computer "item" would become "İTEM" with the default locale.
	private String getKeyword(String line) {
		return line.split("\\s+", 2)[0].toUpperCase(Locale.ROOT);
	}

	// Gives the part of the line after the keyword.
	private String getContent(String line) {
		String[] parts = line.split("\\s+", 2);
		return parts.length == 2 ? parts[1] : "";
	}

	// Finds the only SIZE line and checks the grid limits.
	private Size findGridSize(List<String> lines) throws InvalidPuzzleFileException {
		Size gridSize = null;
		for (String line : lines) {
			if (getKeyword(line).equals("SIZE")) {
				if (gridSize != null) {
					throw new InvalidPuzzleFileException("There is more than one SIZE line in the file.");
				}
				gridSize = parseSize(getContent(line));
			}
		}
		if (gridSize == null) {
			throw new InvalidPuzzleFileException("There is no SIZE line in the file.");
		}
		if (gridSize.getRows() > MAX_ROWS || gridSize.getColumns() > MAX_COLUMNS) {
			throw new InvalidPuzzleFileException("The grid size " + gridSize + " is larger than " + MAX_ROWS + "x"
					+ MAX_COLUMNS + ".");
		}
		return gridSize;
	}

	// Reads the rows after the LAYOUT line and fills the grid with shelves and blocked squares.
	private DisplayGrid<ICaseObject> readLayout(Iterator<String> iterator, Size gridSize)
			throws InvalidPuzzleFileException {
		DisplayGrid<ICaseObject> grid = new DisplayGrid<>(gridSize);
		for (int row = 1; row <= gridSize.getRows(); row++) {
			if (!iterator.hasNext()) {
				throw new InvalidPuzzleFileException("The layout must have exactly " + gridSize.getRows() + " rows.");
			}
			String line = iterator.next();
			if (line.length() != gridSize.getColumns()) {
				throw new InvalidPuzzleFileException("The layout row R" + row + " (\"" + line
						+ "\") must have exactly " + gridSize.getColumns() + " characters.");
			}
			for (int column = 1; column <= gridSize.getColumns(); column++) {
				ICaseObject object = createLayoutObject(line.charAt(column - 1));
				grid.getSquare(new Location(row, column)).setContent(object);
			}
		}
		return grid;
	}

	// Converts a layout symbol to its object. An empty square has no object, so it is null.
	private ICaseObject createLayoutObject(char symbol) throws InvalidPuzzleFileException {
		switch (symbol) {
			case '.':
				return null;
			case '#':
				return new Shelf();
			case 'X':
			case 'x':
				return new BlockedSquare();
			default:
				throw new InvalidPuzzleFileException("The layout symbol '" + symbol + "' is unknown.");
		}
	}

	// Creates the items and puts the starting item on the display case.
	private DisplayCase createDisplayCase(DisplayGrid<ICaseObject> grid, String startText, List<String> itemTexts)
			throws InvalidPuzzleFileException {
		// the starting item is also counted
		if (itemTexts.size() + 1 > MAX_ITEMS) {
			throw new InvalidPuzzleFileException("There are more than " + MAX_ITEMS + " items in the file.");
		}

		String[] startFields = splitFields(startText, START_FIELD_COUNT, "START");
		ShopItem startingItem = createItem(STARTING_ITEM_ID, startFields, true);

		List<ShopItem> otherItems = new ArrayList<>();
		char id = STARTING_ITEM_ID;
		for (String itemText : itemTexts) {
			id++;
			otherItems.add(createItem(id, splitFields(itemText, ITEM_FIELD_COUNT, "ITEM"), false));
		}

		try {
			Location startingLocation = Location.parse(startFields[START_FIELD_COUNT - 1]);
			return new DisplayCase(grid, startingItem, startingLocation, otherItems);
		} catch (InvalidPlacementException e) {
			throw new InvalidPuzzleFileException(e.getMessage());
		} catch (InvalidInputException e) {
			throw new InvalidPuzzleFileException(
					"The starting location \"" + startFields[START_FIELD_COUNT - 1] + "\" is not valid.");
		}
	}

	// Splits the text by commas and checks the number of the fields.
	private String[] splitFields(String text, int fieldCount, String keyword) throws InvalidPuzzleFileException {
		// -1 keeps the empty fields at the end, so "a,b,," is not accepted as 2 fields
		String[] fields = text.split(",", -1);
		if (fields.length != fieldCount) {
			throw new InvalidPuzzleFileException("The line \"" + keyword + " " + text + "\" must have exactly "
					+ fieldCount + " values separated by commas.");
		}
		for (int i = 0; i < fields.length; i++) {
			fields[i] = fields[i].trim();
		}
		return fields;
	}

	// Creates one item. The first 4 fields are the same in START and ITEM lines.
	private ShopItem createItem(char id, String[] fields, boolean startingItem) throws InvalidPuzzleFileException {
		String name = fields[0];
		if (name.isEmpty()) {
			throw new InvalidPuzzleFileException("The name of an item cannot be empty.");
		}
		ItemColor color = parseConstant(ItemColor.class, fields[1], "color");
		ItemType type = parseConstant(ItemType.class, fields[2], "item type");
		return type.createItem(id, name, color, parseSize(fields[3]), startingItem);
	}

	// Finds the enum constant with the given name. It works for both colors and types.
	private <E extends Enum<E>> E parseConstant(Class<E> enumClass, String text, String label)
			throws InvalidPuzzleFileException {
		try {
			return Enum.valueOf(enumClass, text.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new InvalidPuzzleFileException("The " + label + " \"" + text + "\" is unknown.");
		}
	}

	// Converts a text like "3x2" to a size. Both numbers must be at least 1.
	private Size parseSize(String text) throws InvalidPuzzleFileException {
		Matcher matcher = SIZE_FORMAT.matcher(text);
		if (matcher.matches()) {
			Size size = new Size(Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)));
			if (size.getRows() > 0 && size.getColumns() > 0) {
				return size;
			}
		}
		throw new InvalidPuzzleFileException("The size \"" + text + "\" is not valid.");
	}
}
