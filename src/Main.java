import java.io.IOException;

/**
 * OCTAD - Open College Text ADventure (Java text-only version)
 *
 * Start point of the program: load the game data, create a Game and run it.
 *
 *   java -cp out Main                    uses data/game.json
 *   java -cp out Main data/other.json    uses a different game file
 */
public class Main {
    public static void main(String[] args) {
        String fileName = "data/game.json";
        if (args.length > 0) {
            fileName = args[0];
        }

        GameMap map;
        try {
            map = new GameMap(fileName);
        } catch (IOException e) {
            System.out.println("Could not read the game file: " + fileName);
            System.out.println("(run the game from the project folder, the one that contains 'data')");
            return;
        } catch (RuntimeException e) {
            System.out.println("There is a problem in " + fileName + ":");
            System.out.println("  " + e.getMessage());
            return;
        }

        Game game = new Game(map);
        game.run();
    }
}
