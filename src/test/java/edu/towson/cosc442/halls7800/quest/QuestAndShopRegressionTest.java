package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class QuestAndShopRegressionTest {

    @Test
    void failedPurchaseChangesNeitherPurseNorStockNorIdentification() {
        GameSession game = game("Ada");
        game.openShop();
        game.player().addGold(1000);
        fillPack(game);
        int originalGold = game.player().gold();
        List<Item> originalStock = List.copyOf(game.shop().stock());
        List<Item> originalPack = List.copyOf(game.player().inventory().items());

        assertTrue(game.buy(10).contains("pack's full"));
        assertTrue(game.buy(2).contains("pack's full"));
        assertEquals(originalGold, game.player().gold());
        assertEquals(originalStock, game.shop().stock());
        assertEquals(originalPack, game.player().inventory().items());
        assertFalse(game.identification().isKnown(Potion.Kind.SHIELDING));
    }

    @Test
    void fullPackCanStillBuyAnItemThatMergesIntoAnExistingStack() {
        GameSession game = game("Ada");
        game.openShop();
        game.player().addGold(1000);
        var potion = new Potion(Potion.Kind.SHIELDING, 2);
        assertTrue(game.player().inventory().add(potion));
        fillPack(game);
        int price = Shop.buyPrice(game.shop().stock().get(2));
        int stockSize = game.shop().stock().size();

        assertTrue(game.buy(2).contains("You buy"));
        assertEquals(3, potion.quantity());
        assertEquals(stockSize - 1, game.shop().stock().size());
        assertEquals(1000 - price, game.player().gold());
        assertTrue(game.identification().isKnown(Potion.Kind.SHIELDING));
    }

    @Test
    void archivistCountsStackedPagesAndGrantsTheRewardOnce() {
        GameSession game = game("Ada");
        game.contents().addNpc(new Npc(Npc.Role.ARCHIVIST, new Position(2, 1)));
        var east = new MoveCommand(Direction.EAST);
        game.submit(east);
        var pack = game.player().inventory();
        pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 1));
        pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2));
        game.quests().update(game);

        assertEquals(1, pack.ofType(QuestItem.class).size());
        assertEquals(3, game.quests().get(Quest.Id.LOST_REQUIREMENTS).progress());
        assertTrue(game.submit(east).message().contains("All three pages"));
        assertEquals(Quest.State.COMPLETED, game.quests().state(Quest.Id.LOST_REQUIREMENTS));
        assertEquals(0, QuestLog.countQuestItems(pack, QuestItem.Kind.REQUIREMENTS_PAGE));
        game.submit(east);
        assertEquals(Conversations.REQUIREMENTS_GOLD, game.player().gold());
    }

    @ParameterizedTest
    @CsvSource({"Segfault, true", "sEgFaUlT, true", "Ada, false"})
    void statueKeepsTheNormalBlessingUnderEitherName(String name, boolean special) {
        GameSession game = game(name);
        game.player().takeDamage(5);
        game.contents().addNpc(new Npc(Npc.Role.TIGER_STATUE, new Position(2, 1)));
        var east = new MoveCommand(Direction.EAST);

        var blessing = game.submit(east);
        assertEquals(special, blessing.message().contains("Core dumped? Try a nap."));
        assertEquals(game.player().maxHp(), game.player().hp());
        assertNotNull(game.companion());
        assertFalse(game.submit(east).message().contains("Core dumped"));
    }

    private static void fillPack(GameSession game) {
        var pack = game.player().inventory();
        while (!pack.isFull()) {
            assertTrue(pack.add(new Weapon(Weapon.Kind.DAGGER, 0, true)));
        }
    }

    private static GameSession game(String name) {
        return new GameSession(31, new FixedFloorSource().add("Atrium", "#####", "#@..#", "#...#", "#####"), name);
    }
}
