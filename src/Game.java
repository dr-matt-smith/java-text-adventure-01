import java.util.Scanner;

/**
 * Runs the game: reads a line from the user, parses it into a Command,
 * then carries out that command.
 *
 * Goal: survive on the planet (keep your oxygen above 0%) and complete the
 * old man's quest to get a part for your ship. Then go back to your ship.
 */
public class Game {
    private GameMap map;
    private Player player;
    private CommandParser parser;
    private boolean playing;
    private boolean hasShipPart;

    public Game() {
        map = new GameMap();
        player = new Player();
        parser = new CommandParser();
        playing = true;
        hasShipPart = false;
    }

    public void run() {
        Scanner keyboard = new Scanner(System.in);

        System.out.println("==============================================");
        System.out.println("  OCTAD - Open College Text ADventure");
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
        keyboard.close();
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
                // "pick up" or "pick up hat"
                if (command.getNoun().equals("up")) {
                    processPickUp("");
                } else {
                    System.out.println("Did you mean PICK UP?");
                }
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
        System.out.println("  look (l), talk, pick up, pickup <item>, give <item>");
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
                return "PICK UP - pick up the first item here.  PICKUP <item> - pick up a named item.";
            case "give":
                return "GIVE <item> - give an item from your backpack to someone here.";
            case "backpack":
                return "BACKPACK - shows your current inventory.";
            case "journal":
                return "JOURNAL - shows your quests.";
            case "oxygen":
                return "OXYGEN - shows your oxygen level. It drops every turn outside the ship.";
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
            System.out.println("Old man: \"Thanks again for finding my hat!\"");
        } else if (player.getQuests().contains(quest)) {
            System.out.println("Old man: \"Have you found my hat yet? It's somewhere in the forest.\"");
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
            // the only instant item at the moment is the oxygen tank
            player.increaseOxygen(20);
            System.out.println("Your oxygen level has increased by 20%.");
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
            System.out.println("Old man: \"I don't need that.\"");
            return;
        }

        player.removeItem(item);
        quest.setComplete();
        hasShipPart = true;
        player.addItem(new Item("Power Coupling", "a part to repair your ship", false));
        System.out.println("Old man: \"My hat! Thank you! Here is your reward.\"");
        System.out.println("Quest complete! You receive " + quest.getReward());
        System.out.println("Now get back to your ship!");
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

        // win: back in the ship with the part needed to fix it
        if (hasShipPart && newLocation.getName().equals("In Ship")) {
            System.out.println();
            System.out.println("You fit the Power Coupling into the engine. The ship roars back to life!");
            System.out.println("*** YOU ESCAPED THE PLANET - YOU WIN! ***");
            playing = false;
        }
    }

    /**
     * Called after every command.
     * Inside the ship your oxygen is refilled; everywhere else it goes down.
     */
    private void updateOxygen() {
        if (player.getLocation().getName().equals("In Ship")) {
            if (player.getOxygen() < Player.MAX_OXYGEN) {
                player.refillOxygen();
                System.out.println("Oxygen refilled.");
            }
            return;
        }

        player.useOxygen();
        System.out.println("[Oxygen: " + player.getOxygen() + "%]");

        if (player.isDead()) {
            System.out.println();
            System.out.println("You run out of oxygen and collapse...");
            System.out.println("*** GAME OVER ***");
            playing = false;
        }
    }
}
