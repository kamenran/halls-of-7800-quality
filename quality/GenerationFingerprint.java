import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.gen.ProceduralFloorSource;
import edu.towson.cosc442.halls7800.item.EquippableItem;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.util.RandomStream;
import edu.towson.cosc442.halls7800.util.SeedDeriver;
import edu.towson.cosc442.halls7800.world.Position;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

class GenerationFingerprint {
    public static void main(String[] args) throws Exception {
        System.out.println("seed,difficulty,depth,sha256");
        for (long seed : new long[]{4, 61, 73}) {
            for (Difficulty difficulty : Difficulty.values()) {
                var source = new ProceduralFloorSource(seed, difficulty);
                var id = new Identification(SeedDeriver.rngFor(seed, SeedDeriver.RUN_WIDE, RandomStream.IDENTIFY));
                for (int depth = 0; depth <= source.deepestDepth(); depth++) {
                    var floor = source.createFloor(depth);
                    var contents = source.populate(floor);
                    var details = new StringBuilder().append(floor.width()).append(',')
                            .append(floor.height()).append(',').append(floor.entrance())
                            .append(',').append(floor.exit()).append('\n');
                    for (int y = 0; y < floor.height(); y++) {
                        for (int x = 0; x < floor.width(); x++) {
                            details.append(floor.terrainAt(new Position(x, y)).symbol());
                        }
                        details.append('\n');
                    }
                    contents.monsters().forEach(m -> details.append(m.type()).append(m.position())
                            .append(':').append(m.hp()).append(':').append(m.state()).append('\n'));
                    contents.piles().forEach((position, items) -> {
                        details.append(position).append(' ');
                        items.forEach(item -> {
                            details.append(item.describe(id)).append(':').append(item.quantity());
                            if (item instanceof EquippableItem equipment) {
                                details.append(':').append(equipment.upgrade()).append(':').append(equipment.isKnown());
                            }
                            details.append('|');
                        });
                        details.append('\n');
                    });
                    contents.traps().forEach((p, t) -> details.append(p).append(':').append(t.type())
                            .append(':').append(t.isHidden()).append('\n'));
                    contents.npcs().forEach(n -> details.append(n.role()).append(n.position()).append('\n'));
                    var hash = MessageDigest.getInstance("SHA-256")
                            .digest(details.toString().getBytes(StandardCharsets.UTF_8));
                    System.out.printf("%d,%s,%d,%s%n", seed, difficulty, depth, HexFormat.of().formatHex(hash));
                }
            }
        }
    }
}
