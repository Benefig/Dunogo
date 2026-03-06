package EntityClass.Block;

import EntityClass.Block.BlockData;
import EntityClass.Item.Block;
import EntityClass.Item.Item;
import EntityClass.PlayerClass.Player;
import core.GamePanel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a loot table used to generate random block rewards.
 *
 * <p>The {@code LootTable} class stores a collection of loot entries,
 * each containing a {@link BlockData} object and a weight value that
 * determines the rarity of the item.</p>
 *
 * <h2>Loot Generation</h2>
 * Loot is generated using a point-based random system:
 * <ul>
 *     <li>Each point randomly selects a loot entry</li>
 *     <li>The number of points received determines the quantity</li>
 *     <li>Item weight affects how many points are required to drop an item</li>
 * </ul>
 *
 * <p>This system allows rare items to require more points before
 * appearing, making them harder to obtain.</p>
 *
 * <p>Loot items are added directly to the player's inventory.</p>
 *
 */
public class LootTable {

    /**
     * Represents a single loot entry in the table.
     *
     * <p>Each entry contains a block definition and a weight
     * value that affects how frequently the item can appear.</p>
     */
    private static class LootEntry {

        /** Block data associated with this loot entry */
        BlockData data;

        /** Weight value determining item rarity (higher = more common) */
        int weight; // ยิ่งเลขเยอะ ยิ่งออกง่าย

        /**
         * Creates a loot entry with a specified block and weight.
         *
         * @param data block data representing the item
         * @param weight rarity weight of the item
         */
        LootEntry(BlockData data, int weight) {
            this.data = data;
            this.weight = weight;
        }
    }

    /** List of all loot entries in this table */
    private final List<LootEntry> entries = new ArrayList<>();

    /** Total combined weight of all entries */
    private int totalWeight = 0;

    /** Random generator used for loot selection */
    private final Random random = new Random();


    /**
     * Adds a new loot entry to the table.
     *
     * @param data block data to be dropped
     * @param weight rarity weight of the item
     */
    public void add(BlockData data, int weight) {
        entries.add(new LootEntry(data, weight));
        totalWeight += weight;
    }

    /**
     * Generates random loot and gives it to the player.
     *
     * <p>The method distributes a number of random points across
     * the loot entries. The number of points received by each entry
     * is converted into item quantities based on the entry weight.</p>
     *
     * @param baseAmount number of loot points to distribute
     * @param player player receiving the generated items
     */
    public void dropRandomLoot(int baseAmount, Player player) {
        if (entries.isEmpty() || baseAmount <= 0) return;

        //สร้าง Array สำหรับเก็บ "แต้ม" ที่แต่ละ Entry สุ่มได้
        int[] counts = new int[entries.size()];

        //วนลูปทีละแต้ม (Loop ทีละ 1 จนถึง baseAmount)
        for (int i = 0; i < baseAmount; i++) {
            // สุ่ม Index ของไอเทมที่จะได้รับแต้มนี้ไป
            int randomIndex = random.nextInt(entries.size());
            counts[randomIndex]++;
        }

        //นำแต้มที่ได้มาคำนวณจำนวนไอเทมจริงตาม Weight
        for (int i = 0; i < entries.size(); i++) {
            LootEntry entry = entries.get(i);
            int pointsReceived = counts[i];

            if (pointsReceived > 0) {
                // คำนวณจำนวนจริง: เอาแต้มที่ได้หารด้วย weight
                int finalQuantity = pointsReceived / Math.max(1, entry.weight);

                // ปล่อยไอเทมตามจำนวนที่คำนวณได้
                for (int j = 0; j < finalQuantity; j++) {
                    player.addItem(new Block(entry.data));
                }
            }
        }
    }
}