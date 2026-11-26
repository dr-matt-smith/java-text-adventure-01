/**
 * Builds all the locations in the game and links them together.
 *
 *                                 [Market]
 *                                    |
 *                [In Ship]           |
 *                    |               |
 *    [Forest] --- [Outside Ship] --- [Town] --- [Tavern]
 *                    |               |
 *                 [Cave]         [Scrapyard]
 *
 *  In Ship      : south -> Outside Ship
 *  Outside Ship : north -> In Ship, south -> Cave, west -> Forest, east -> Town
 *  Town         : west -> Outside Ship, north -> Market, south -> Scrapyard, east -> Tavern
 */
public class GameMap {
    private Location startLocation;

    public GameMap() {
        // ---- create the locations ----
        Location inShip = new Location("In Ship");
        Location outsideShip = new Location("Outside Ship");
        Location cave = new Location("Cave");
        Location forest = new Location("Forest");
        Location town = new Location("Town");
        Location tavern = new Location("Tavern");
        Location scrapyard = new Location("Scrapyard");
        Location market = new Location("Market");

        startLocation = inShip;

        // ---- link the exits:  north, south, east, west ----
        inShip.setExits(null, outsideShip, null, null);
        outsideShip.setExits(inShip, cave, town, forest);
        cave.setExits(outsideShip, null, null, null);
        forest.setExits(null, null, outsideShip, null);
        town.setExits(market, scrapyard, tavern, outsideShip);
        market.setExits(null, town, null, null);
        tavern.setExits(null, null, null, town);
        scrapyard.setExits(town, null, null, null);

        // ---- In Ship ----
        inShip.setDescriptions(new String[] {
            "You wake up in the spaceship to the feeling of your eyes being stung by extremely bright lights.\n"
            + "In the centre of the ship, you see a body lying on a table with bright lights trained down on it.\n"
            + "If somehow I could find out what's wrong with this ship...\n"
            + "There is no way I am getting off this planet right now.",
            "You are back inside your damaged spaceship. The air here is fresh.",
            "The ship's lights hum. At least you can breathe properly in here."
        });
        inShip.setLookTexts(new String[] {
            "There is a door to the South.",
            "The ship seems damaged."
        });
        inShip.setHelpTexts(new String[] {
            "Your spaceship seems to be broken.",
            "You need to leave the ship to find parts.",
            "Your oxygen is refilled whenever you come back to the ship."
        });

        // ---- Outside Ship ----
        outsideShip.setDescriptions(new String[] {
            "You are in a dark field.\n"
            + "Behind you there is a door leading back to the spaceship."
        });
        outsideShip.setLookTexts(new String[] {
            "To the west, you see a forest.",
            "To the east there is a small town.",
            "To the south, there appears to be a dark cave.",
            "To the north is the door back into your ship."
        });
        outsideShip.setHelpTexts(new String[] {
            "Try to LOOK around for places you can go.",
            "Try to get some items to fix your ship."
        });

        // ---- Cave ----
        cave.setDescriptions(new String[] {
            "You are in a really dark cave with a significantly lower temperature.\n"
            + "There is a strong stench of dampness in the air."
        });
        cave.setLookTexts(new String[] {
            "You can see a really dim light coming from the very back of the cave.",
            "There is something metallic glinting near the entrance of the cave.",
            "To the north is your crashed spaceship."
        });
        cave.setHelpTexts(new String[] {
            "You might need some source of light to go deeper into the cave.",
            "It seems too dark to go further into the cave."
        });
        cave.addItem(new Item("Oxygen Tank", "an oxygen tank that refills your oxygen level by 20%", true));

        // ---- Forest ----
        forest.setDescriptions(new String[] {
            "You are in a forest surrounded by dense fog and tall trees.\n"
            + "The forest floor is strewn with dead animal carcasses.\n"
            + "You can hear rumblings of bushes in the distance."
        });
        forest.setLookTexts(new String[] {
            "To the east is your crashed spaceship.",
            "Something is caught on a low branch..."
        });
        forest.setHelpTexts(new String[] {
            "It's dangerous here.",
            "You might need some weapon to go deeper into the forest."
        });
        forest.addItem(new Item("Hat", "a dirty old hat", false));

        // ---- Town ----
        town.setDescriptions(new String[] {
            "You have entered the town. It's a small busy town; the aliens don't seem to care about you."
        });
        town.setLookTexts(new String[] {
            "There is a scrapyard to the south, you might find some items to repair your ship.",
            "To the north you see a small market, maybe you can purchase items.",
            "To the west is your crashed spaceship.",
            "To the east there is a small old tavern, you might get some help there."
        });
        town.setHelpTexts(new String[] {
            "You can buy items in the market.",
            "You can find parts for your ship in the scrapyard.",
            "You can talk to someone in the tavern."
        });

        // ---- Market ----
        market.setDescriptions(new String[] {
            "You enter the market and notice a few stalls with bright, dimming lights.\n"
            + "People seem to be friendly here.\n"
            + "You'll be able to trade items in the market."
        });
        market.setLookTexts(new String[] {
            "You see four stalls."
        });
        market.setHelpTexts(new String[] {
            "Try to talk to the sellers.",
            "You can buy items here in the market."
        });

        // ---- Tavern ----
        tavern.setDescriptions(new String[] {
            "You enter the tavern, it's nice and warm here.\n"
            + "There is nice music playing in the background and it feels cozy."
        });
        tavern.setLookTexts(new String[] {
            "There is an old man sitting at the bar looking at you, looks like he wants to TALK to you.",
            "You see an old boom box playing in the corner."
        });
        tavern.setHelpTexts(new String[] {
            "Try to TALK to someone.",
            "Maybe the old man at the bar can help you."
        });
        tavern.setTalkText(
            "Old man: \"Hey there, I have a mission for you!\n"
            + "  I've lost my hat in the forest. I need you to bring it back to me.\n"
            + "  I'll give you a reward once you bring me that hat.\"");
        tavern.setQuest(new Quest(
            "Hat",
            "Bring the hat from the forest to the old man in the tavern (GIVE HAT)",
            "Hat",
            "a Power Coupling - a part for your ship!"));

        // ---- Scrapyard ----
        scrapyard.setDescriptions(new String[] {
            "You walk into the scrapyard."
        });
        scrapyard.setLookTexts(new String[] {
            "You see extremely large piles of broken cars.",
            "You can see lots of junk.",
            "You see the town behind you, to the north."
        });
        scrapyard.setHelpTexts(new String[] {
            "Look for parts to fix your ship.",
            "Maybe you can find useful parts to fix your ship."
        });
    }

    public Location getStartLocation() {
        return startLocation;
    }
}
