package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.item.EquippableItem;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.HashMap;
import java.util.Map;

/** Charge state and drop rules for the shrine altars on one floor. */
final class ShrineAltars {

    private static final int INITIAL_CHARGES = 3;
    private static final int CLEANSE_COST = 2;
    private final Map<Position, Integer> remaining = new HashMap<>();

    /** Applies at most one altar effect before the dropped item can merge into a pile. */
    String onDrop(GameSession session, Position position, Item item) {
        if (!isShrine(session, position)) {
            return "";
        }
        int charges = chargesAt(position);
        if (charges == 0) {
            return "";
        }
        Identification identification = session.identification();
        if (!identification.isIdentified(item)) {
            identification.identify(item);
            remaining.put(position, charges - 1);
            String revealed = " The shrine reveals " + item.describe(identification) + ".";
            if (item instanceof EquippableItem equipment) {
                revealed += equipment.isCursed() ? " It is cursed." : " It is free of curses.";
            }
            return revealed;
        }
        if (charges >= CLEANSE_COST && item instanceof EquippableItem equipment && equipment.isCursed()) {
            equipment.removeCurse();
            remaining.put(position, charges - CLEANSE_COST);
            return " The shrine lifts the curse, leaving " + item.describe(identification) + ".";
        }
        return "";
    }

    String describe(GameSession session, Position position) {
        if (!isShrine(session, position)) {
            return "";
        }
        int charges = chargesAt(position);
        return switch (charges) {
            case 0 -> " The shrine altar is dormant.";
            case 1 -> " The shrine altar has 1 charge remaining.";
            default -> " The shrine altar has " + charges + " charges remaining.";
        };
    }

    private int chargesAt(Position position) {
        return remaining.getOrDefault(position, INITIAL_CHARGES);
    }

    private static boolean isShrine(GameSession session, Position position) {
        return session.depth() > GameRules.HUB_DEPTH && session.depth() < GameRules.FINAL_DEPTH
                && session.floor().terrainAt(position) == Terrain.ALTAR;
    }
}
