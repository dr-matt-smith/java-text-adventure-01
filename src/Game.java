import java.util.Scanner;

/**
 * Runs the game: reads a line from the user, parses it into a Command,
 * then carries out that command.
 *
 * All the game data (locations, items, quests, how to win) is loaded
 * from data/game.json by the GameMap class - this class is the game "engine".
 */
public class Game {
    private GameMap map;
    private Player player;
    private CommandParser parser;
    private boolean playing;

    public Game(GameMap map) {
        this.map = map;
        player = new Player(map.getMaxOxygen(), map.getOxygenUsedPerTurn());
        parser = new CommandParser();
        playing = true;
    }

    /** Play the game, reading the player's commands from the keyboard Scanner. */
    public void run(Scanner keyboard) {

        System.out.println("==============================================");
        System.out.println("  " + map.getTitle());
        System.out.println("  Type HELP for a list of commands.");
        System.out.println("==============================================");
        System.out.println();

        changeLocation(map.getStartLocation());

        while (playing) {
            System.out.println();
            System.out.print("> ");

            // the user pressed Ctrl-D (end of input) - stop the game
            if (!keyboard.hasNextLine()) {
                break;
            }

            String userText = keyboard.nextLine();
            if (userText.trim().equals("")) {
                continue;
            }

            Command command = parser.parse(userText);
            processCommand(command);

            if (playing) {
                updateOxygen();
            }
        }

        System.out.println("Thanks for playing OCTAD!");
    }

    // ------------------------------------------------------------------
    // decide what to do for each command
    // ------------------------------------------------------------------

    private void processCommand(Command command) {
        switch (command.getVerb()) {
            case "help":
                processHelp(command);
                break;
            case "quit":
                System.out.println("You decide to give up...");
                playing = false;
                break;
            case "look":
                processLook();
                break;
            case "north":
            case "south":
            case "east":
            case "west":
                processMove(command.getVerb());
                break;
            case "talk":
                processTalk();
                break;
            case "pick":
                // "pick up ..." is turned into "pickup" by the parser,
                // so we only get here for things like "pick hat"
                System.out.println("Did you mean PICK UP?");
                break;
            case "pickup":
                processPickUp(command.getNoun());
                break;
            case "give":
                processGive(command.getNoun());
                break;
            case "backpack":
                processBackpack();
                break;
            case "journal":
                processJournal();
                break;
            case "oxygen":
                System.out.println("Current Oxygen Level: " + player.getOxygen() + "%");
                break;
            default:
                System.out.println("UNKNOWN command - please write something I understand (try HELP)");
                break;
        }
    }

    // ------------------------------------------------------------------
    // one method per command
    // ------------------------------------------------------------------

    private void processHelp(Command command) {
        if (command.hasNoun()) {
            // help for one command, e.g. "help look"
            System.out.println(getCommandHelp(command.getNoun()));
            return;
        }

        System.out.println("Available commands:");
        System.out.println("  north (n), south (s), east (e), west (w)");
        System.out.println("  look (l), talk, pick up [item], give <item>");
        System.out.println("  backpack (i), journal (j), oxygen, help <command>, quit (q)");
        System.out.println();
        System.out.println("TIP: " + player.getLocation().getNextHelpText());
    }

    private String getCommandHelp(String word) {
        switch (word) {
            case "quit":
                return "QUIT - quits the game.";
            case "look":
                return "LOOK - look around you. Look again to notice something else.";
            case "north":
            case "south":
            case "east":
            case "west":
                return word.toUpperCase() + " - move to the " + word + " of your current location.";
            case "talk":
                return "TALK - talk to anyone who is here.";
            case "pick":
            case "pickup":
                return "PICK UP - pick up the first item here.  PICK UP <item> - pick up a named item (e.g. PICK UP TANK).";
            case "give":
                return "GIVE <item> - give an item from your backpack to someone here.";
            case "backpack":
                return "BACKPACK - shows your current inventory.";
            case "journal":
                return "JOURNAL - shows your quests.";
            case "oxygen":
                return "OXYGEN - shows your oxygen level. It drops every turn, and is refilled in: "
                    + map.getOxygenRefillLocation().getName() + ".";
            default:
                return "There is no documentation available for command name '" + word + "'.";
        }
    }

    private void processLook() {
        Location here = player.getLocation();
        System.out.println("You look around...");
        System.out.println(here.getNextLookText());
        System.out.print(here.getItemDescriptions());
        System.out.println(here.getExitDescriptions());
    }

    private void processMove(String direction) {
        Location next = player.getLocation().getExit(direction);
        if (next == null) {
            System.out.println("Sorry - there is no exit to the " + direction);
        } else {
            changeLocation(next);
        }
    }

    private void processTalk() {
        Location here = player.getLocation();
        Quest quest = here.getQuest();

        if (here.getTalkText() == null) {
            System.out.println("There is no one to talk to here.");
            return;
        }

        if (quest == null) {
            System.out.println(here.getTalkText());
        } else if (quest.isComplete()) {
            System.out.println(quest.getThanksText());
        } else if (player.getQuests().contains(quest)) {
            System.out.println(quest.getReminderText());
        } else {
            System.out.println(here.getTalkText());
            player.addQuest(quest);
            System.out.println();
            System.out.println("New Quest added! " + quest.getName() + " (" + quest.getDescription() + ")");
        }
    }

    private void processPickUp(String itemName) {
        Location here = player.getLocation();

        if (here.getItems().size() == 0) {
            System.out.println("Nothing to pick up.");
            return;
        }

        Item item;
        if (itemName.equals("")) {
            // no name given - pick up the first item
            item = here.getItems().get(0);
        } else {
            item = here.findItem(itemName);
            if (item == null) {
                System.out.println("There is no " + itemName + " here.");
                return;
            }
        }

        here.removeItem(item);
        System.out.println("You picked up: " + item);

        if (item.isUsedInstantly()) {
            // e.g. an oxygen tank - used straight away, not kept
            player.increaseOxygen(item.getOxygenBoost());
            System.out.println("Your oxygen level has increased by " + item.getOxygenBoost() + "%.");
        } else {
            player.addItem(item);
        }
    }

    private void processGive(String itemName) {
        if (itemName.equals("")) {
            System.out.println("Give what?");
            return;
        }

        Item item = player.findItem(itemName);
        if (item == null) {
            System.out.println("You don't have a " + itemName + ".");
            return;
        }

        Quest quest = player.getLocation().getQuest();
        if (quest == null || !player.getQuests().contains(quest)) {
            System.out.println("There is no one here who wants that.");
            return;
        }

        if (quest.isComplete() || !item.getName().equalsIgnoreCase(quest.getItemNeeded())) {
            System.out.println(quest.getWrongItemText());
            return;
        }

        player.removeItem(item);
        quest.setComplete();
        player.addItem(quest.getReward());
        System.out.println(quest.getCompleteText());
        System.out.println("Quest complete! You receive: " + quest.getReward());
    }

    private void processBackpack() {
        if (player.getBackpack().size() == 0) {
            System.out.println("There are no items in your backpack.");
            return;
        }
        System.out.println("Your backpack contains:");
        for (Item item : player.getBackpack()) {
            System.out.println("  " + item);
        }
    }

    private void processJournal() {
        if (player.getQuests().size() == 0) {
            System.out.println("You have no quests.");
            return;
        }
        System.out.println("Journal - your quests:");
        for (Quest quest : player.getQuests()) {
            System.out.println("  " + quest);
        }
    }

    // ------------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------------

    private void changeLocation(Location newLocation) {
        // mark where we are leaving as visited, so next time it
        // can show a different (random) description
        if (player.getLocation() != null) {
            player.getLocation().setVisited();
        }

        player.setLocation(newLocation);
        System.out.println(newLocation.getFullDescription());

        // win: in the win location, carrying the item needed
        if (newLocation == map.getWinLocation() && player.hasItem(map.getWinItemNeeded())) {
            System.out.println();
            System.out.println(map.getWinText());
            playing = false;
        }
    }

    /**
     * Called after every command.
     * In the refill location (the ship) your oxygen is refilled;
     * everywhere else it goes down.
     */
    private void updateOxygen() {
        if (player.getLocation() == map.getOxygenRefillLocation()) {
            if (player.getOxygen() < player.getMaxOxygen()) {
                player.refillOxygen();
                System.out.println("Oxygen refilled.");
            }
            return;
        }

        player.useOxygen();
        System.out.println("[Oxygen: " + player.getOxygen() + "%]");

        if (player.isDead()) {
            System.out.println();
            System.out.println(map.getGameOverText());
            playing = false;
        }
    }
}
