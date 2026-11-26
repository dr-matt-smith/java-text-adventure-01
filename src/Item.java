/**
 * Something the player can pick up.
 *
 * If oxygenBoost is more than 0, the item is used up as soon as it is
 * picked up (e.g. an oxygen tank) and does not go into the backpack.
 */
public class Item {
    private String name;
    private String description;
    private int oxygenBoost;

    public Item(String name, String description, int oxygenBoost) {
        this.name = name;
        this.description = description;
        this.oxygenBoost = oxygenBoost;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getOxygenBoost() {
        return oxygenBoost;
    }

    public boolean isUsedInstantly() {
        return oxygenBoost > 0;
    }

    /**
     * Does the word the user typed match this item?
     * Any one word of the name will do, so "oxygen", "tank" and
     * "oxygen tank" all match the "Oxygen Tank".
     */
    public boolean matches(String word) {
        if (name.equalsIgnoreCase(word)) {
            return true;
        }
        String[] nameWords = name.toLowerCase().split(" ");
        for (String nameWord : nameWords) {
            if (nameWord.equals(word)) {
                return true;
            }
        }
        return false;
    }

    public String toString() {
        return name + " (" + description + ")";
    }
}
