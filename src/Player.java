import java.util.ArrayList;

/**
 * The player: where they are, what they carry, their quests and oxygen level.
 *
 * Oxygen is stored as a whole-number percentage (0 to 100).
 */
public class Player {
    public static final int MAX_OXYGEN = 100;
    public static final int OXYGEN_USED_PER_TURN = 2;

    private Location currentLocation;
    private int oxygen = MAX_OXYGEN;
    private ArrayList<Item> backpack = new ArrayList<Item>();
    private ArrayList<Quest> quests = new ArrayList<Quest>();

    // ---------- location ----------

    public Location getLocation() {
        return currentLocation;
    }

    public void setLocation(Location location) {
        currentLocation = location;
    }

    // ---------- oxygen ----------

    public int getOxygen() {
        return oxygen;
    }

    public void useOxygen() {
        oxygen -= OXYGEN_USED_PER_TURN;
        if (oxygen < 0) {
            oxygen = 0;
        }
    }

    public void increaseOxygen(int amount) {
        oxygen += amount;
        if (oxygen > MAX_OXYGEN) {
            oxygen = MAX_OXYGEN;
        }
    }

    public void refillOxygen() {
        oxygen = MAX_OXYGEN;
    }

    public boolean isDead() {
        return oxygen <= 0;
    }

    // ---------- backpack ----------

    public void addItem(Item item) {
        backpack.add(item);
    }

    public void removeItem(Item item) {
        backpack.remove(item);
    }

    public ArrayList<Item> getBackpack() {
        return backpack;
    }

    /** Find an item in the backpack by name (ignoring case). Returns null if not found. */
    public Item findItem(String word) {
        for (Item item : backpack) {
            String firstWord = item.getName().toLowerCase().split(" ")[0];
            if (item.getName().equalsIgnoreCase(word) || firstWord.equals(word)) {
                return item;
            }
        }
        return null;
    }

    // ---------- quests ----------

    public void addQuest(Quest quest) {
        quests.add(quest);
    }

    public ArrayList<Quest> getQuests() {
        return quests;
    }
}
