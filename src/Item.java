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

    public boolean isUsedInstantly() {
        return usedInstantly;
    }

    public String toString() {
        return name + " (" + description + ")";
    }
}
