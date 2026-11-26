import java.util.ArrayList;

/**
 * The player: where they are, what they carry, their quests and oxygen level.
 *
 * Oxygen is stored as a whole number (0 to maxOxygen).
 * The max and the amount used each turn come from game.json.
 */
public class Player {
    private int maxOxygen;
    private int oxygenUsedPerTurn;

    private Location currentLocation;
    private int oxygen;
    private ArrayList<Item> backpack = new ArrayList<Item>();
    private ArrayList<Quest> quests = new ArrayList<Quest>();

    public Player(int maxOxygen, int oxygenUsedPerTurn) {
        this.maxOxygen = maxOxygen;
        this.oxygenUsedPerTurn = oxygenUsedPerTurn;
        this.oxygen = maxOxygen;
    }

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
        oxygen -= oxygenUsedPerTurn;
        if (oxygen < 0) {
            oxygen = 0;
        }
    }

    public void increaseOxygen(int amount) {
        oxygen += amount;
        if (oxygen > maxOxygen) {
            oxygen = maxOxygen;
        }
    }

    public void refillOxygen() {
        oxygen = maxOxygen;
    }

    public int getMaxOxygen() {
        return maxOxygen;
    }

    public boolean isDead() {
        return oxygen <= 0;
    }

    // ---------- backpack ----------

    public void addItem(Item item) {
        backpack.add(item);
    }

    public boolean hasItem(String itemName) {
        return findItem(itemName.toLowerCase()) != null;
    }

    public void removeItem(Item item) {
        backpack.remove(item);
    }

    public ArrayList<Item> getBackpack() {
        return backpack;
    }

    /** Find an item in the backpack by name. Returns null if not found. */
    public Item findItem(String word) {
        for (Item item : backpack) {
            if (item.matches(word)) {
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
