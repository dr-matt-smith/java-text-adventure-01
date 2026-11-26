import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

/**
 * OCTAD - Open College Text ADventure (Java text-only version)
 *
 * Start point of the program.
 *
 *   java -cp out Main                    shows a menu of every game in the data folder
 *   java -cp out Main data/other.json    skips the menu and plays that game file
 */
public class Main {
    private static final String DATA_FOLDER = "data";

    public static void main(String[] args) {
        // one Scanner for the whole program - the menu and the game share it
        Scanner keyboard = new Scanner(System.in);

        GameMap map;
        if (args.length > 0) {
            map = loadGame(args[0]);
        } else {
            map = chooseGame(keyboard);
        }

        if (map != null) {
            Game game = new Game(map);
            game.run(keyboard);
        }

        keyboard.close();
    }

    /**
     * Load every .json file in the data folder, show their titles as a
     * numbered menu, and return the game the user picks (or null).
     */
    private static GameMap chooseGame(Scanner keyboard) {
        File[] files = new File(DATA_FOLDER).listFiles();
        if (files == null) {
            System.out.println("Could not find the '" + DATA_FOLDER + "' folder.");
            System.out.println("(run the game from the project folder, the one that contains 'data')");
            return null;
        }
        Arrays.sort(files); // alphabetical order

        // load each game file - a file with a problem is reported and left out
        ArrayList<GameMap> games = new ArrayList<GameMap>();
        for (File file : files) {
            if (file.getName().endsWith(".json")) {
                GameMap map = loadGame(file.getPath());
                if (map != null) {
                    games.add(map);
                }
            }
        }

        if (games.size() == 0) {
            System.out.println("There are no games in the '" + DATA_FOLDER + "' folder.");
            return null;
        }

        System.out.println("==============================================");
        System.out.println("  Choose a game:");
        System.out.println("==============================================");
        for (int i = 0; i < games.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + games.get(i).getTitle());
        }
        System.out.println("  q) quit");

        // keep asking until we get a valid number (or q)
        while (true) {
            System.out.println();
            System.out.print("Enter 1-" + games.size() + ": ");

            if (!keyboard.hasNextLine()) {
                return null; // end of input
            }
            String answer = keyboard.nextLine().trim().toLowerCase();

            if (answer.equals("q") || answer.equals("quit")) {
                return null;
            }

            try {
                int choice = Integer.parseInt(answer);
                if (choice >= 1 && choice <= games.size()) {
                    System.out.println();
                    return games.get(choice - 1);
                }
            } catch (NumberFormatException e) {
                // not a number - fall through and ask again
            }
            System.out.println("Please enter a number from 1 to " + games.size() + ".");
        }
    }

    /** Load one game file. Prints the problem and returns null if it can't be loaded. */
    private static GameMap loadGame(String fileName) {
        try {
            return new GameMap(fileName);
        } catch (IOException e) {
            System.out.println("Could not read the game file: " + fileName);
            System.out.println("(run the game from the project folder, the one that contains 'data')");
        } catch (RuntimeException e) {
            System.out.println("There is a problem in " + fileName + ":");
            System.out.println("  " + e.getMessage());
        }
        return null;
    }
}
