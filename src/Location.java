import java.util.ArrayList;
import java.util.Random;

/**
 * One place in the game world.
 *
 * Each location has up to 4 exits (north, south, east, west).
 * An exit that is null means there is no way to go in that direction.
 */
public class Location {
    private String name;

    private Location exitNorth;
    private Location exitSouth;
    private Location exitEast;
    private Location exitWest;

    private String[] descriptions;
    private String[] lookTexts;
    private String[] helpTexts;
    private String talkText;

    // each of these remembers which text to show next, so repeated
    // LOOK or HELP commands cycle through the texts one at a time
    private int lookIndex = 0;
    private int helpIndex = 0;

    private boolean firstVisit = true;

    private ArrayList<Item> items = new ArrayList<Item>();
    private Quest quest; // null if there is no quest here

    private Random random = new Random();

    public Location(String name) {
        this.name = name;
    }

    // ---------- name ----------

    public String getName() {
        return name;
    }

    // ---------- exits ----------

    /** direction is one of "north", "south", "east", "west" */
    public void setExit(String direction, Location location) {
        switch (direction) {
            case "north":
                exitNorth = location;
                break;
            case "south":
                exitSouth = location;
                break;
            case "east":
                exitEast = location;
                break;
            case "west":
                exitWest = location;
                break;
            default:
                throw new RuntimeException("game.json: unknown exit direction \"" + direction + "\" in " + name);
        }
    }

    /**
     * direction is one of "north", "south", "east", "west".
     * Returns the location in that direction, or null if there is no exit.
     */
    public Location getExit(String direction) {
        switch (direction) {
            case "north":
                return exitNorth;
            case "south":
                return exitSouth;
            case "east":
                return exitEast;
            case "west":
                return exitWest;
            default:
                return null;
        }
    }

    public String getExitDescriptions() {
        String exitList = "";
        int exitCount = 0;

        if (exitNorth != null) {
            exitList += "\n  there is an exit to the North";
            exitCount++;
        }
        if (exitSouth != null) {
            exitList += "\n  there is an exit to the South";
            exitCount++;
        }
        if (exitEast != null) {
            exitList += "\n  there is an exit to the East";
            exitCount++;
        }
        if (exitWest != null) {
            exitList += "\n  there is an exit to the West";
            exitCount++;
        }

        if (exitCount == 1) {
            return "There is 1 exit." + exitList;
        }
        return "There are " + exitCount + " exits." + exitList;
    }

    // ---------- texts ----------

    public void setDescriptions(String[] descriptions) {
        this.descriptions = descriptions;
    }

    public void setLookTexts(String[] lookTexts) {
        this.lookTexts = lookTexts;
    }

    public void setHelpTexts(String[] helpTexts) {
        this.helpTexts = helpTexts;
    }

    public void setTalkText(String talkText) {
        this.talkText = talkText;
    }

    public String getTalkText() {
        return talkText;
    }

    /**
     * First visit: always the first description.
     * Later visits: a random description.
     */
    public String getDescription() {
        if (firstVisit) {
            return descriptions[0];
        }
        int randomIndex = random.nextInt(descriptions.length);
        return descriptions[randomIndex];
    }

    public String getNextLookText() {
        String text = lookTexts[lookIndex];
        lookIndex++;
        if (lookIndex >= lookTexts.length) {
            lookIndex = 0;
        }
        return text;
    }

    public String getNextHelpText() {
        String text = helpTexts[helpIndex];
        helpIndex++;
        if (helpIndex >= helpTexts.length) {
            helpIndex = 0;
        }
        return text;
    }

    public String getFullDescription() {
        return "--- " + name + " ---\n" + getDescription() + "\n" + getItemDescriptions() + getExitDescriptions();
    }

    // ---------- first visit ----------

    public void setVisited() {
        firstVisit = false;
    }

    // ---------- items ----------

    public void addItem(Item item) {
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public ArrayList<Item> getItems() {
        return items;
    }

    /**
     * Find an item here by name. Returns null if not found.
     * Any word of the item name will do, so "oxygen" or "tank"
     * will find the "Oxygen Tank".
     */
    public Item findItem(String word) {
        for (Item item : items) {
            if (item.matches(word)) {
                return item;
            }
        }
        return null;
    }

    public String getItemDescriptions() {
        if (items.size() == 0) {
            return "";
        }
        String text = "You can see:";
        for (Item item : items) {
            text += "\n  " + item.getName();
        }
        return text + "\n";
    }

    // ---------- quest ----------

    public void setQuest(Quest quest) {
        this.quest = quest;
    }

    public Quest getQuest() {
        return quest;
    }
}
