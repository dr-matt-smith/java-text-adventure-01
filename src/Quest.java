/**
 * A quest given to the player by a character.
 *
 * To complete the quest the player must GIVE the item named itemNeeded
 * to the character in the location where the quest was given.
 * The player then receives the reward item.
 *
 * The texts the character says are all loaded from game.json.
 */
public class Quest {
    private String name;
    private String description;
    private String itemNeeded;
    private Item reward;
    private boolean complete;

    private String reminderText;   // said when you talk again before finishing
    private String wrongItemText;  // said when you give the wrong item
    private String completeText;   // said when you give the right item
    private String thanksText;     // said when you talk after finishing

    public Quest(String name, String description, String itemNeeded, Item reward) {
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

    public Item getReward() {
        return reward;
    }

    public boolean isComplete() {
        return complete;
    }

    public void setComplete() {
        complete = true;
    }

    // ---------- texts ----------

    public String getReminderText() {
        return reminderText;
    }

    public void setReminderText(String reminderText) {
        this.reminderText = reminderText;
    }

    public String getWrongItemText() {
        return wrongItemText;
    }

    public void setWrongItemText(String wrongItemText) {
        this.wrongItemText = wrongItemText;
    }

    public String getCompleteText() {
        return completeText;
    }

    public void setCompleteText(String completeText) {
        this.completeText = completeText;
    }

    public String getThanksText() {
        return thanksText;
    }

    public void setThanksText(String thanksText) {
        this.thanksText = thanksText;
    }

    public String toString() {
        String status = "in progress";
        if (complete) {
            status = "COMPLETE";
        }
        return name + " - " + description + " [" + status + "]";
    }
}
