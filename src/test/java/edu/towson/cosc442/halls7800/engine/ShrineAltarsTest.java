package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.quest.Quest;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ShrineAltarsTest {

    private static final Position FIRST = new Position(2, 1);
    private static final Position SECOND = new Position(4, 1);
    private GameSession game;

    @BeforeEach
    void start() {
        var floors = new FixedFloorSource();
        for (int depth = 0; depth <= GameRules.FINAL_DEPTH; depth++) {
            floors.add("Floor " + depth, "#######", "#<_._>#", "#######");
        }
        game = new GameSession(11, floors, "Ada");
    }

    @Test
    void identifyThenCleanseOnSeparateDropsAndPreserveChargesAcrossFloorVisits() {
        standOnFirstAltar(1);
        var weapon = new Weapon(Weapon.Kind.DAGGER, -3, false);
        assertTrue(look(FIRST).contains("3 charges"));
        var revealed = drop(weapon);
        assertTrue(revealed.message().contains("-3 dagger"));
        assertTrue(revealed.message().contains("It is cursed"));
        assertEquals(-3, weapon.upgrade());
        assertTrue(look(FIRST).contains("2 charges"));
        assertTrue(game.submit(new PickUpCommand()).performed());
        assertTrue(dropFromPack(weapon).message().contains("lifts the curse"));
        assertEquals(0, weapon.upgrade());
        assertTrue(look(FIRST).contains("dormant"));
        assertTrue(look(SECOND).contains("3 charges"));

        game.changeFloor(2);
        assertTrue(look(FIRST).contains("3 charges"));
        game.changeFloor(1);
        assertTrue(look(FIRST).contains("dormant"));
        var potion = new Potion(Potion.Kind.POISON, 2);
        standOnFirstAltar(1);
        assertFalse(drop(potion).message().contains("reveals"));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(2, potion.quantity());
    }

    @Test
    void revealsKindsAndTranslationProgressWhileRespectingTheOneChargeBoundary() {
        standOnFirstAltar(9);
        game.quests().get(Quest.Id.TRANSLATION).start();
        var scroll = new Scroll(Scroll.Kind.DOCUMENTATION, 2);
        assertTrue(drop(scroll).message().contains("reveals"));
        assertTrue(game.identification().isKnown(Scroll.Kind.DOCUMENTATION));
        assertEquals(1, game.quests().get(Quest.Id.TRANSLATION).progress());
        drop(new Scroll(Scroll.Kind.DOCUMENTATION, 1));
        assertEquals(3, game.itemsAt(FIRST).get(0).quantity());
        assertTrue(look(FIRST).contains("2 charges"));
        var potion = new Potion(Potion.Kind.CONFUSION, 1);
        drop(potion);
        assertTrue(game.identification().isKnown(Potion.Kind.CONFUSION));
        assertTrue(look(FIRST).contains("1 charge remaining"));
        var cursed = new Weapon(Weapon.Kind.DAGGER, -1, true);
        assertFalse(drop(cursed).message().contains("lifts the curse"));
        assertEquals(-1, cursed.upgrade());
        drop(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));
        assertTrue(look(FIRST).contains("1 charge remaining"));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 10})
    void specialFloorsKeepDecorativeAltars(int depth) {
        standOnFirstAltar(depth);
        var unknown = new Weapon(Weapon.Kind.DAGGER, 1, false);
        assertFalse(drop(unknown).message().contains("reveals"));
        assertFalse(unknown.isKnown());
        assertFalse(look(FIRST).contains("charge"));
        assertEquals(unknown, game.itemsAt(FIRST).get(0));
    }

    @Test
    void ordinaryItemsAndRejectedDropsConsumeNoChargesOrExtraTime() {
        standOnFirstAltar(1);
        int turn = game.turn();
        assertFalse(game.submit(new DropCommand(-1)).performed());
        assertEquals(turn, game.turn());
        assertTrue(drop(new Weapon(Weapon.Kind.DAGGER, 0, true)).performed());
        assertEquals(turn + 1, game.turn());
        assertTrue(look(FIRST).contains("3 charges"));
        var unknown = new Weapon(Weapon.Kind.DAGGER, 2, false);
        assertTrue(drop(unknown).message().contains("free of curses"));
        assertEquals(2, unknown.upgrade());
    }

    private String look(Position position) {
        return Examiner.describe(game, position);
    }

    private void standOnFirstAltar(int depth) {
        if (depth != game.depth()) {
            game.changeFloor(depth);
        }
        if (!game.player().position().equals(FIRST)) {
            var direction = game.player().position().x() < FIRST.x() ? Direction.EAST : Direction.WEST;
            while (!game.player().position().equals(FIRST)) {
                assertTrue(game.submit(new MoveCommand(direction)).performed());
            }
        }
    }

    private CommandResult drop(Item item) {
        assertTrue(game.player().inventory().add(item));
        return dropFromPack(game.player().inventory().items().stream()
                .filter(stack -> stack == item || stack.canStackWith(item))
                .findFirst().orElseThrow());
    }

    private CommandResult dropFromPack(Item item) {
        return game.submit(new DropCommand(game.player().inventory().items().indexOf(item)));
    }
}
