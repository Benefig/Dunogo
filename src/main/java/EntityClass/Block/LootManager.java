package EntityClass.Block;
import EntityClass.PlayerClass.Player;

import java.util.HashMap;
import java.util.Map;


/**
 * Manages loot generation for different game areas.
 *
 * <p>The {@code LootManager} class stores loot tables for each area
 * of the game and provides methods to generate random loot based on
 * the player's luck and the current stage.</p>
 *
 * <h2>Loot System</h2>
 * Each area has its own {@link LootTable} containing blocks and
 * their associated drop weights. When loot is requested, the
 * corresponding table selects random items to drop.
 *
 * <h2>Areas</h2>
 * The following areas are defined:
 * <ul>
 *     <li>Stage 0 – Dread Dock</li>
 *     <li>Stage 1 – Bone Pit</li>
 *     <li>Stage 2 – Green House</li>
 *     <li>Stage 3 – Ruined Sanctuary</li>
 * </ul>
 *
 * <p>The loot generation system may also consider player attributes
 * such as luck to influence drop chances.</p>
 *
 */
public class LootManager {
    /**
     * Stores loot tables for each game area.
     *
     * <p>The key represents the area stage ID and the value
     * contains the {@link LootTable} associated with that area.</p>
     */
    private static final Map<Integer, LootTable> areaPools = new HashMap<>();


    static {
        LootTable DreadDockPool = new LootTable();
        DreadDockPool.add(BlockRegistry.RedWoodChest,8);
        DreadDockPool.add(BlockRegistry.TeakWoodChest,8);
        DreadDockPool.add(BlockRegistry.TNT,8);
        DreadDockPool.add(BlockRegistry.BearTrap,7);
        DreadDockPool.add(BlockRegistry.TeakWoodLog,4);
        DreadDockPool.add(BlockRegistry.RedWoodLog,4);
        DreadDockPool.add(BlockRegistry.Curtain,4);
        DreadDockPool.add(BlockRegistry.RedWoodLadder,3);
        DreadDockPool.add(BlockRegistry.TeakWoodLadder,3);
        DreadDockPool.add(BlockRegistry.RedWoodPlank,3);
        DreadDockPool.add(BlockRegistry.TeakWoodPlank,3);
        DreadDockPool.add(BlockRegistry.Glass,2);
        DreadDockPool.add(BlockRegistry.BrokenGlass,2);
        DreadDockPool.add(BlockRegistry.RedWoodLeaf,2);
        DreadDockPool.add(BlockRegistry.RedWoodWall,2);
        DreadDockPool.add(BlockRegistry.TeakWoodLeaf,2);
        DreadDockPool.add(BlockRegistry.TeakWoodWall,2);
        DreadDockPool.add(BlockRegistry.BrownSand,1);
        areaPools.put(0, DreadDockPool);

        LootTable BonePitPool = new LootTable();
        BonePitPool.add(BlockRegistry.HangingLamp,6);
        BonePitPool.add(BlockRegistry.Lamp,6);
        BonePitPool.add(BlockRegistry.BoneSpike,6);
        BonePitPool.add(BlockRegistry.BoneLadder,3);
        BonePitPool.add(BlockRegistry.BoneWall,2);
        BonePitPool.add(BlockRegistry.BonePile,2);
        BonePitPool.add(BlockRegistry.BoneBlock,2);
        BonePitPool.add(BlockRegistry.Chain,2);
        BonePitPool.add(BlockRegistry.WhiteSand, 1);
        areaPools.put(1, BonePitPool);

        LootTable GreenHousePool = new LootTable();
        GreenHousePool.add(BlockRegistry.TNT,8);
        GreenHousePool.add(BlockRegistry.CactusFlower,6);
        GreenHousePool.add(BlockRegistry.CactusSpike,7);
        GreenHousePool.add(BlockRegistry.CactusTrunk,5);
        GreenHousePool.add(BlockRegistry.CocoWoodLog,4);
        GreenHousePool.add(BlockRegistry.CactusLadder,4);
        GreenHousePool.add(BlockRegistry.CactusPlank,4);
        GreenHousePool.add(BlockRegistry.Spring,4);
        GreenHousePool.add(BlockRegistry.CocoWoodPlank,3);
        GreenHousePool.add(BlockRegistry.CocoWoodLadder,3);
        GreenHousePool.add(BlockRegistry.CactusWall,3);
        GreenHousePool.add(BlockRegistry.Glass,3);
        GreenHousePool.add(BlockRegistry.BrokenGlass,3);
        GreenHousePool.add(BlockRegistry.CocoWoodWall,2);
        GreenHousePool.add(BlockRegistry.CocoWoodLeaf,2);
        GreenHousePool.add(BlockRegistry.YellowSand, 1);
        areaPools.put(2, GreenHousePool);

        LootTable RuinedSanctuaryPool = new LootTable();
        RuinedSanctuaryPool.add(BlockRegistry.BrickBase,10);
        RuinedSanctuaryPool.add(BlockRegistry.BrickEye,8);
        RuinedSanctuaryPool.add(BlockRegistry.TNT,8);
        RuinedSanctuaryPool.add(BlockRegistry.BrickBrokenEye,9);
        RuinedSanctuaryPool.add(BlockRegistry.BrickBrokenBlock,7);
        RuinedSanctuaryPool.add(BlockRegistry.BearTrap,7);
        RuinedSanctuaryPool.add(BlockRegistry.BrickBlock,6);
        RuinedSanctuaryPool.add(BlockRegistry.Landmine,6);
        RuinedSanctuaryPool.add(BlockRegistry.BrickLadder,5);
        RuinedSanctuaryPool.add(BlockRegistry.BrickWall,4);
        RuinedSanctuaryPool.add(BlockRegistry.BlueSand, 1);
        areaPools.put(3, RuinedSanctuaryPool);
    }

    /**
     * Generates random loot for a specific game area.
     *
     * <p>This method retrieves the loot table associated with the
     * given stage and performs a random loot drop based on the
     * player's luck value.</p>
     *
     * @param stage the area or stage identifier
     * @param player the player receiving the loot
     * @param Luck the player's luck value which influences drop chances
     * @return null (loot is directly applied to the player)
     */
    public static Void getLootForArea(int stage, Player player,int Luck) {
        LootTable pool = areaPools.get(stage);
        pool.dropRandomLoot(Luck,player);
        return null;
    }
}