/**
 * Something the player can pick up.
 *
 * If usedInstantly is true the item is used up as soon as it is picked up
 * (e.g. an oxygen tank) and it does not go into the backpack.
 */
public class Item {
    private String name;
    private String description;
    private boolean usedInstantly;

    public Item(String name, String description, boolean usedInstantly) {
        this.name = name;
        this.description = description;
        this.usedInstantly = usedInstantly;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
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

    public boolean isUsedInstantly() {
        return usedInstantly;
    }

    public String toString() {
        return name + " (" + description + ")";
    }
}
