package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.CommandCodec;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.DropCommand;
import edu.towson.cosc442.halls7800.engine.Examiner;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.PickUpCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.EquippableItem;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

class ReplayCheckpointTest {

    @TempDir Path saveDirectory;

    @ParameterizedTest(name = "seed {0}, {1}, checkpoint {2}")
    @MethodSource("checkpoints")
    void continuingFromACheckpointMatchesTheUninterruptedRun(long seed, Difficulty difficulty, int checkpoint) {
        var route = Stream.concat(atriumExit(), repeat("M:EAST", 9))
                .flatMap(token -> Stream.of(token, "F", "W"))
                .toList();
        var uninterrupted = GameFactory.newGame(seed, "Ada", difficulty);
        var prefix = route.subList(0, checkpoint);
        var suffix = route.subList(checkpoint, route.size());
        prefix.forEach(token -> CommandCodec.apply(uninterrupted, token));
        var resumed = saveAndContinue(uninterrupted);

        assertSameState(uninterrupted, resumed);
        for (String token : suffix) {
            CommandCodec.apply(uninterrupted, token);
            CommandCodec.apply(resumed, token);
            assertSameState(uninterrupted, resumed);
        }
    }

    static Stream<Arguments> checkpoints() {
        return LongStream.of(4L, 61L, 73L).boxed().flatMap(seed ->
                Arrays.stream(Difficulty.values()).flatMap(difficulty ->
                        IntStream.of(0, 24, 70).mapToObj(checkpoint -> Arguments.of(seed, difficulty, checkpoint))));
    }

    @Test
    void realSnareTurnSurvivesSaveAndContinue() {
        var game = GameFactory.newGame(2, "Ada", Difficulty.UNDERGRADUATE);
        atriumExit().forEach(token -> CommandCodec.apply(game, token));
        travel(game, "M:EAST", 44);
        travel(game, "M:SOUTH", 1);
        travel(game, "M:EAST", 4);
        assertEquals(new Position(50, 23), game.player().position());
        assertTrue(game.player().effects().has(EffectType.STUNNED));
        assertSameState(game, saveAndContinue(game));

        int before = game.turn();
        assertTrue(game.submit(new WaitCommand()).message().contains("stunned"));
        assertEquals(before + 1, game.turn());
        GameSession resumed = saveAndContinue(game);
        assertSameState(game, resumed);
        game.submit(new WaitCommand());
        resumed.submit(new WaitCommand());
        assertSameState(game, resumed);
    }

    @Test
    void realShrineChargeAndItemKnowledgeSurviveSaveAndContinue() {
        var game = GameFactory.newGame(73, "Ada", Difficulty.FRESHMAN);
        atriumExit().forEach(token -> CommandCodec.apply(game, token));
        travel(game, "M:NORTH", 1);
        travel(game, "M:WEST", 9);
        travel(game, "M:SOUTH", 3);
        travel(game, "M:WEST", 11);
        travel(game, "M:SOUTH", 1);
        travel(game, "M:WEST", 1);
        travel(game, "M:SOUTH", 1);
        travel(game, "M:WEST", 2);
        travel(game, "M:SOUTH", 10);
        assertTrue(game.submit(new PickUpCommand()).performed());
        travel(game, "M:NORTH", 10);
        travel(game, "M:EAST", 1);

        var altar = game.player().position();
        assertEquals(new Position(9, 7), altar);
        assertEquals(Terrain.ALTAR, game.floor().terrainAt(altar));
        var item = assertInstanceOf(EquippableItem.class, game.player().inventory().get(5));
        assertFalse(item.isKnown());
        assertTrue(Examiner.describe(game, altar).contains("3 charges"));
        assertTrue(game.submit(new DropCommand(5)).message().contains("reveals"));
        assertTrue(item.isKnown());

        var resumed = saveAndContinue(game);
        assertSameState(game, resumed);
        assertTrue(Examiner.describe(resumed, altar).contains("2 charges remaining"));
        assertTrue(assertInstanceOf(EquippableItem.class, resumed.itemsAt(altar).get(0)).isKnown());
    }

    @ParameterizedTest
    @ValueSource(strings = {"S", "S:DOWN", "S:", "SHOP", "SHOP:OPEN", "BUY", "SELL:a", "PERK:NOPE", "M", "W:1", "F:", "G:now"})
    void invalidRecordActionsFailBeforeMutatingTheSession(String token) {
        var game = GameFactory.newGame(4, "Ada");
        game.openShop();
        assertThrows(IllegalArgumentException.class, () -> CommandCodec.apply(game, token));
        assertTrue(game.isShopOpen());
        assertEquals(0, game.turn());
        assertTrue(game.recording().isEmpty());
    }

    @Test
    void acceptsTheCanonicalTimedAndShopActionForms() {
        var tokens = List.of("M:NORTH", "W", "F", "G", "S:D", "S:U", "X:*", "X:EAST",
                "R:0", "U:0", "T:0");
        for (String token : tokens) {
            assertEquals(token, CommandCodec.decode(token).encode());
        }
        var game = GameFactory.newGame(21, "Ada");
        game.openShop();
        CommandCodec.apply(game, "BUY:0");
        CommandCodec.apply(game, "SELL:-1");
        CommandCodec.apply(game, "SHOP:CLOSE");
        assertFalse(game.isShopOpen());
        assertEquals(List.of("BUY:0", "SELL:-1", "SHOP:CLOSE"), game.recording());
    }

    private GameSession saveAndContinue(GameSession game) {
        var store = new SaveStore(saveDirectory);
        store.saveRun(RunRecord.of(game));
        return ReplayRunner.replay(store.loadRun().orElseThrow());
    }

    private static void assertSameState(GameSession expected, GameSession actual) {
        assertAll(
                () -> assertEquals(expected.turn(), actual.turn(), "turn"),
                () -> assertEquals(expected.depth(), actual.depth(), "depth"),
                () -> assertEquals(expected.phase(), actual.phase(), "phase"),
                () -> assertEquals(expected.player().position(), actual.player().position(), "player position"),
                () -> assertEquals(expected.player().hp(), actual.player().hp(), "player HP"),
                () -> assertEquals(expected.player().gold(), actual.player().gold(), "gold"),
                () -> assertEquals(expected.player().satiety(), actual.player().satiety(), "hunger"),
                () -> assertEquals(effectsOf(expected), effectsOf(actual), "effects"),
                () -> assertEquals(expected.player().inventory().items().stream().map(expected::describe).toList(),
                        actual.player().inventory().items().stream().map(actual::describe).toList(), "inventory"),
                () -> assertEquals(expected.monsters().stream().map(m -> List.of(m.type(), m.position(), m.hp())).toList(),
                        actual.monsters().stream().map(m -> List.of(m.type(), m.position(), m.hp())).toList(), "monsters"),
                () -> assertEquals(expected.render(), actual.render(), "map"),
                () -> assertEquals(expected.recording(), actual.recording(), "action log"));
    }

    private static List<List<Object>> effectsOf(GameSession game) {
        return game.player().effects().active().stream()
                .map(effect -> List.<Object>of(effect.type(), effect.remaining(), effect.magnitude()))
                .toList();
    }

    private static Stream<String> atriumExit() {
        return Stream.concat(Stream.concat(repeat("M:NORTH", 7), repeat("M:EAST", 13)), Stream.of("S:D"));
    }

    private static Stream<String> repeat(String token, int count) {
        return IntStream.range(0, count).mapToObj(index -> token);
    }

    private static void travel(GameSession game, String token, int count) {
        repeat(token, count).forEach(step -> CommandCodec.apply(game, step));
    }
}
