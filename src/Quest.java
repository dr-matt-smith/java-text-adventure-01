/**
 * A quest given to the player by a character.
 *
 * To complete the quest the player must GIVE the item named itemNeeded
 * back to the character in the location where the quest was given.
 */
public class Quest {
    private String name;
    private String description;
    private String itemNeeded;
    private String reward;
    private boolean complete;

    public Quest(String name, String description, String itemNeeded, String reward) {
        this.name = name;
        this.description = description;
        this.itemNeeded = itemNeeded;
        this.reward = reward;
        this.complete = false;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getItemNeeded() {
        return itemNeeded;
    }

    public String getReward() {
        return reward;
    }

    public boolean isComplete() {
        return complete;
    }

    public void setComplete() {
        complete = true;
    }

    public String toString() {
        String status = "in progress";
        if (complete) {
            status = "COMPLETE";
        }
        return name + " - " + description + " [" + status + "]";
    }
}
