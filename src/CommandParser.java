/**
 * Turns the text the user typed into a Command (verb + optional noun).
 */
public class CommandParser {

    public Command parse(String userText) {
        // normalise the text: lower case, no spaces at either end,
        // and any run of spaces inside the text becomes a single space
        userText = userText.toLowerCase().trim();
        userText = userText.replaceAll(" +", " ");

        String[] words = userText.split(" ");

        String verb = parseVerb(words[0]);
        String noun = "";
        if (words.length > 1) {
            noun = words[1];
        }

        return new Command(verb, noun);
    }

    /**
     * Convert a word into one of the verbs the game understands.
     * Short forms (n, s, e, w, ...) are converted to their full name.
     */
    private String parseVerb(String word) {
        switch (word) {
            case "help":
            case "?":
                return "help";
            case "look":
            case "l":
                return "look";
            case "quit":
            case "q":
                return "quit";
            case "talk":
                return "talk";
            case "north":
            case "n":
                return "north";
            case "south":
            case "s":
                return "south";
            case "east":
            case "e":
                return "east";
            case "west":
            case "w":
                return "west";
            case "pick":
                return "pick";
            case "pickup":
            case "take":
            case "get":
                return "pickup";
            case "give":
                return "give";
            case "journal":
            case "j":
                return "journal";
            case "backpack":
            case "inventory":
            case "i":
                return "backpack";
            case "oxygen":
            case "o2":
                return "oxygen";
            default:
                return "unknown";
        }
    }
}
