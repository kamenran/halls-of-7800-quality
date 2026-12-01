package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuardianTrapdoorTest {

    @ParameterizedTest
    @CsvSource({"true, 1, 1", "false, 1, 2", "false, 2, 2"})
    void trapdoorRespectsTheLivingGuardianAndDepthBoundary(boolean bossAlive, int depth, int destination) {
        FixedFloorSource floors = new FixedFloorSource();
        for (int i = 0; i < 4; i++) {
            floors.add("Floor " + i, "###########", "#@.......>#", "###########");
        }
        var game = new GameSession(51L, floors, "Ada");
        game.changeFloor(depth);
        if (bossAlive) {
            // The guard is far enough away to leave the trap's damage measurable.
            game.addMonster(new Monster(MonsterType.SPAGHETTI_HYDRA, new Position(8, 1), true));
        }
        var trap = new Trap(Trap.Type.TRAPDOOR, true);
        game.contents().addTrap(new Position(2, 1), trap);
        int hp = game.player().hp();

        assertTrue(game.submit(new MoveCommand(Direction.EAST)).performed());
        assertEquals(destination, game.depth());
        assertEquals(hp - 3, game.player().hp());
        assertFalse(trap.isHidden());
    }
}
