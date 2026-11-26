import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Loads the game world from a JSON file (data/game.json) and builds
 * all the Location, Item and Quest objects from it.
 *
 * The JSON is read in TWO passes:
 *   1. create every Location (so they all exist)
 *   2. link up the exits - this needs pass 1 first, because an exit can
 *      point to a location that comes later in the file
 *
 * It also keeps the game settings from the file (start location, oxygen,
 * how to win), so the Game class can ask for them.
 */
public class GameMap {
    private HashMap<String, Location> locations = new HashMap<String, Location>();

    private String title;
    private Location startLocation;
    private int maxOxygen;
    private int oxygenUsedPerTurn;
    private Location oxygenRefillLocation;
    private Location winLocation;
    private String winItemNeeded;
    private String winText;
    private String gameOverText;

    public GameMap(String fileName) throws IOException {
        HashMap<String, Object> game = asObject(JsonReader.readFile(fileName), "the whole file");

        ArrayList<Object> locationList = getList(game, "locations");

        // ---- pass 1: create every location ----
        for (Object entry : locationList) {
            HashMap<String, Object> data = asObject(entry, "a location");
            Location location = createLocation(data);
            locations.put(location.getName(), location);
        }

        // ---- pass 2: link up the exits ----
        for (Object entry : locationList) {
            HashMap<String, Object> data = asObject(entry, "a location");
            Location location = locations.get(getString(data, "name"));

            HashMap<String, Object> exits = getObject(data, "exits");
            for (String direction : exits.keySet()) {
                String otherName = getString(exits, direction);
                location.setExit(direction, findLocation(otherName));
            }
        }

        // ---- game settings ----
        title = getString(game, "title");
        startLocation = findLocation(getString(game, "startLocation"));
        gameOverText = getString(game, "gameOverText");

        HashMap<String, Object> oxygen = getObject(game, "oxygen");
        maxOxygen = getInt(oxygen, "max");
        oxygenUsedPerTurn = getInt(oxygen, "usedPerTurn");
        oxygenRefillLocation = findLocation(getString(oxygen, "refillLocation"));

        HashMap<String, Object> win = getObject(game, "win");
        winLocation = findLocation(getString(win, "location"));
        winItemNeeded = getString(win, "itemNeeded");
        winText = getString(win, "text");
    }

    /** Build one Location (without its exits) from its JSON data. */
    private Location createLocation(HashMap<String, Object> data) {
        Location location = new Location(getString(data, "name"));

        location.setDescriptions(getStringArray(data, "descriptions"));
        location.setLookTexts(getStringArray(data, "look"));
        location.setHelpTexts(getStringArray(data, "help"));

        // these are optional - not every location has them
        if (data.containsKey("talk")) {
            location.setTalkText(getString(data, "talk"));
        }

        if (data.containsKey("items")) {
            for (Object entry : getList(data, "items")) {
                location.addItem(createItem(asObject(entry, "an item")));
            }
        }

        if (data.containsKey("quest")) {
            location.setQuest(createQuest(getObject(data, "quest")));
        }

        return location;
    }

    private Item createItem(HashMap<String, Object> data) {
        int oxygenBoost = 0; // optional - most items don't give oxygen
        if (data.containsKey("oxygenBoost")) {
            oxygenBoost = getInt(data, "oxygenBoost");
        }
        return new Item(getString(data, "name"), getString(data, "description"), oxygenBoost);
    }

    private Quest createQuest(HashMap<String, Object> data) {
        Quest quest = new Quest(
            getString(data, "name"),
            getString(data, "description"),
            getString(data, "itemNeeded"),
            createItem(getObject(data, "reward")));

        quest.setReminderText(getString(data, "reminderText"));
        quest.setWrongItemText(getString(data, "wrongItemText"));
        quest.setCompleteText(getString(data, "completeText"));
        quest.setThanksText(getString(data, "thanksText"));
        return quest;
    }

    private Location findLocation(String name) {
        Location location = locations.get(name);
        if (location == null) {
            throw new RuntimeException("game.json: there is no location called \"" + name + "\"");
        }
        return location;
    }

    // ------------------------------------------------------------------
    // getters for the game settings
    // ------------------------------------------------------------------

    public String getTitle() {
        return title;
    }

    public Location getStartLocation() {
        return startLocation;
    }

    public int getMaxOxygen() {
        return maxOxygen;
    }

    public int getOxygenUsedPerTurn() {
        return oxygenUsedPerTurn;
    }

    public Location getOxygenRefillLocation() {
        return oxygenRefillLocation;
    }

    public Location getWinLocation() {
        return winLocation;
    }

    public String getWinItemNeeded() {
        return winItemNeeded;
    }

    public String getWinText() {
        return winText;
    }

    public String getGameOverText() {
        return gameOverText;
    }

    // ------------------------------------------------------------------
    // helpers to get values out of the JSON data
    // (each one gives a clear error message if game.json is wrong)
    // ------------------------------------------------------------------

    private Object getValue(HashMap<String, Object> data, String key) {
        if (!data.containsKey(key)) {
            throw new RuntimeException("game.json: missing \"" + key + "\"");
        }
        return data.get(key);
    }

    private String getString(HashMap<String, Object> data, String key) {
        Object value = getValue(data, key);
        if (!(value instanceof String)) {
            throw new RuntimeException("game.json: \"" + key + "\" should be text in quotes");
        }
        return (String) value;
    }

    private int getInt(HashMap<String, Object> data, String key) {
        Object value = getValue(data, key);
        if (!(value instanceof Integer)) {
            throw new RuntimeException("game.json: \"" + key + "\" should be a whole number");
        }
        return (Integer) value;
    }

    @SuppressWarnings("unchecked")
    private ArrayList<Object> getList(HashMap<String, Object> data, String key) {
        Object value = getValue(data, key);
        if (!(value instanceof ArrayList)) {
            throw new RuntimeException("game.json: \"" + key + "\" should be a list [ ... ]");
        }
        return (ArrayList<Object>) value;
    }

    private HashMap<String, Object> getObject(HashMap<String, Object> data, String key) {
        return asObject(getValue(data, key), "\"" + key + "\"");
    }

    @SuppressWarnings("unchecked")
    private HashMap<String, Object> asObject(Object value, String what) {
        if (!(value instanceof HashMap)) {
            throw new RuntimeException("game.json: " + what + " should be an object { ... }");
        }
        return (HashMap<String, Object>) value;
    }

    /** A JSON list of strings -> a Java String[] array */
    private String[] getStringArray(HashMap<String, Object> data, String key) {
        ArrayList<Object> list = getList(data, key);
        String[] array = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            array[i] = (String) list.get(i);
        }
        return array;
    }
}
