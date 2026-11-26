/**
 * The result of parsing what the user typed.
 *
 * verb - the first word, e.g. "north", "look", "pick"  ("unknown" if not recognised)
 * noun - the second word, e.g. "up", "hat"              ("" if there was no second word)
 */
public class Command {
    private String verb;
    private String noun;

    public Command(String verb, String noun) {
        this.verb = verb;
        this.noun = noun;
    }

    public String getVerb() {
        return verb;
    }

    public String getNoun() {
        return noun;
    }

    public boolean hasNoun() {
        return !noun.equals("");
    }

    public String toString() {
        return "verb = " + verb + ", noun = " + noun;
    }
}
