package EntityClass.Block;

import EntityClass.DestructibleObject.DestructibleObject;

import java.util.HashMap;
import java.util.Map;
/**
 * Registry class responsible for defining and managing all block types in the game.
 *
 * <p>The {@code BlockRegistry} stores all available {@link BlockData} definitions
 * and provides centralized access to them. Each block type defines its properties
 * such as durability, collision behavior, traps, bombs, and placement validation.</p>
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *     <li>Define all block types used in the game</li>
 *     <li>Store block definitions in a global registry</li>
 *     <li>Provide helper methods for creating blocks</li>
 *     <li>Apply modifiers such as traps, ladders, bombs, and cactus thorns</li>
 * </ul>
 *
 * <h2>Block Creation</h2>
 * Blocks are created using helper methods such as:
 * <ul>
 *     <li>{@code createBlock()}</li>
 *     <li>{@code createWall()}</li>
 * </ul>
 *
 * Additional behaviors can be applied through wrapper methods:
 *
 * <ul>
 *     <li>{@code coverLadder()}</li>
 *     <li>{@code coverTrap()}</li>
 *     <li>{@code coverBomb()}</li>
 *     <li>{@code coverLandmine()}</li>
 *     <li>{@code coverBroken()}</li>
 *     <li>{@code coverCactus()}</li>
 * </ul>
 *
 * <h2>Initialization</h2>
 * The {@link #init()} method automatically registers all static block
 * definitions into {@link #blockMap} using reflection.
 * This allows blocks to be retrieved by name at runtime.
 *
 *
 *
 */

public class BlockRegistry {
    /**
     * Global registry storing all block definitions by name.
     */
    public static final Map<String, BlockData> blockMap = new HashMap<>();

    public static final BlockData BoneWall = createWall("BoneWall", "/tiles/Blocks/Bone/Wall.png", 10);
    public static final BlockData BoneLadder = coverLadder(createBlock("BoneLadder", "/tiles/Blocks/Bone/Ladder.png", 1, 10, false));
    public static final BlockData BoneBlock = createBlock("BoneBlock", "/tiles/Blocks/Bone/Block.png", 1, 30);
    public static final BlockData BonePile = coverBroken(createBlock("BonePile", "/tiles/Blocks/Bone/Pile.png", 1, 25));
    public static final BlockData BoneSpike = coverTrap(createBlock("BoneSpike", "/tiles/Blocks/Bone/Spike/Idle.png", 3, 35, false), 10);

    public static final BlockData BrickBlock = createBlock("BrickBlock", "/tiles/Blocks/Brick/Block.png", 1,65);
    public static final BlockData BrickBrokenBlock = coverBroken(createBlock("BrickBrokenBlock", "/tiles/Blocks/Brick/BrokenBlock.png", 1, 55));
    public static final BlockData BrickLadder = coverLadder(createBlock("BrickLadder", "/tiles/Blocks/Brick/Ladder.png", 2, 45));
    public static final BlockData BrickWall = createWall("BrickWall", "/tiles/Blocks/Brick/Wall.png", 25);
    public static final BlockData BrickBase = createBlock("BrickBase", "/tiles/Blocks/Brick/Base/M.png", 1, 80);
    public static final BlockData BrickEye = createBlock("BrickEye", "/tiles/Blocks/Brick/Eye/Idle.png", 1, 65);
    public static final BlockData BrickBrokenEye = createBlock("BrickBrokenEye", "/tiles/Blocks/Brick/BrokenEye/Idle.png", 3, 35);

    public static final BlockData CactusWall = coverCactus(createWall("CactusWall", "/tiles/Blocks/Cactus/Wall.png", 20));
    public static final BlockData CactusLadder = coverCactus(coverLadder(createBlock("CactusLadder", "/tiles/Blocks/Cactus/Ladder.png", 2, 20)));
    public static final BlockData CactusPlank = coverCactus(createBlock("CactusPlank", "/tiles/Blocks/Cactus/Plank.png", 1, 35));
    public static final BlockData CactusTrunk = coverCactus(createBlock("CactusTrunk", "/tiles/Blocks/Cactus/Trunk.png", 1, 45));
    public static final BlockData CactusSpike = coverCactus(coverTrap(createBlock("CactusSpike", "/tiles/Blocks/Cactus/Spike/Idle.png", 3, 35, false), 5));
    public static final BlockData CactusFlower = coverLandmine(coverBomb(createBlock("CactusFlower", "/tiles/Blocks/Cactus/Flower/Idle.png", 3, 5, false), 30, 2));

    public static final BlockData CocoWoodWall = createWall("CocoWoodWall", "/tiles/Blocks/CocoWood/Wall.png", 30);
    public static final BlockData CocoWoodLadder = coverLadder(createBlock("CocoWoodLadder", "/tiles/Blocks/CocoWood/Ladder.png",  2,30));
    public static final BlockData CocoWoodPlank = createBlock("CocoWoodPlank", "/tiles/Blocks/CocoWood/Plank.png", 1, 45);
    public static final BlockData CocoWoodLog = createBlock("CocoWoodLog", "/tiles/Blocks/CocoWood/Log.png", 1, 50);
    public static final BlockData CocoWoodLeaf = coverBroken(createBlock("CocoWoodLeaf", "/tiles/Blocks/CocoWood/Leaf.png", 1, 15));

    public static final BlockData RedWoodWall = createWall("RedWoodWall", "/tiles/Blocks/RedWood/Wall.png", 25);
    public static final BlockData RedWoodLadder = coverLadder(createBlock("RedWoodLadder", "/tiles/Blocks/RedWood/Ladder.png",  2,25));
    public static final BlockData RedWoodPlank = createBlock("RedWoodPlank", "/tiles/Blocks/RedWood/Plank.png", 1, 40);
    public static final BlockData RedWoodLog = createBlock("RedWoodLog", "/tiles/Blocks/RedWood/Log.png", 1, 45);
    public static final BlockData RedWoodLeaf = coverBroken(createBlock("RedWoodLeaf", "/tiles/Blocks/RedWood/Leaf.png", 1, 10));
    public static final BlockData RedWoodChest = coverBomb(createBlock("RedWoodChest", "/tiles/Blocks/RedWood/Chest/Idle.png", 3, 60), 40, 2);

    public static final BlockData TeakWoodWall = createWall("TeakWoodWall", "/tiles/Blocks/TeakWood/Wall.png", 25);
    public static final BlockData TeakWoodLadder = coverLadder(createBlock("TeakWoodLadder", "/tiles/Blocks/TeakWood/Ladder.png",  2,15));
    public static final BlockData TeakWoodPlank = createBlock("TeakWoodPlank", "/tiles/Blocks/TeakWood/Plank.png", 1, 40);
    public static final BlockData TeakWoodLog = createBlock("TeakWoodLog", "/tiles/Blocks/TeakWood/Log.png", 1, 45);
    public static final BlockData TeakWoodLeaf = coverBroken(createBlock("TeakWoodLeaf", "/tiles/Blocks/TeakWood/Leaf.png", 1, 10));
    public static final BlockData TeakWoodChest = coverBomb(createBlock("TeakWoodChest", "/tiles/Blocks/TeakWood/Chest/Idle.png", 3, 60), 40, 2);

    public static final BlockData BrownSand = coverSand(createBlock("BrownSand", "/tiles/Blocks/Sand/1.png", 1, 15));
    public static final BlockData WhiteSand = coverSand(createBlock("WhiteSand", "/tiles/Blocks/Sand/2.png", 1, 10));
    public static final BlockData YellowSand = coverSand(createBlock("YellowSand", "/tiles/Blocks/Sand/3.png", 1, 15));
    public static final BlockData BlueSand = coverSand(createBlock("BlueSand", "/tiles/Blocks/Sand/4.png", 1, 20));

    public static final BlockData Glass = createWall("Glass", "/tiles/Blocks/Gear/Glass.png", 10);
    public static final BlockData BrokenGlass = createWall("BrokenGlass", "/tiles/Blocks/Gear/BrokenGlass.png", 5);
    public static final BlockData Chain = coverLadder(createBlock("Chain", "/tiles/Blocks/Gear/Chain.png",4, 15, false));
    public static final BlockData Curtain = createWall("Curtain", "/tiles/Blocks/Gear/Curtain.png", 10);
    public static final BlockData BearTrap = coverTrap(createBlock("BearTrap", "/tiles/Blocks/Gear/BearTrap/Idle.png", 3, 35, false), 20);
    public static final BlockData HangingLamp = coverBomb(createBlock("HangingLamp", "/tiles/Blocks/Gear/HangingLamp/Idle.png", 4, 15, false), 30, 3);
    public static final BlockData Lamp = coverBomb(createBlock("Lamp", "/tiles/Blocks/Gear/Lamp/Idle.png", 3, 15, false), 30, 3);
    public static final BlockData Landmine = coverLandmine(coverBomb(createBlock("Landmine", "/tiles/Blocks/Gear/Landmine/Idle.png", 3, 5, false), 40, 4));
    public static final BlockData Spring = coverLandmine(coverBomb(createBlock("Spring", "/tiles/Blocks/Gear/Spring/Idle.png", 3, 30, false), 10, 2));
    public static final BlockData TNT = coverBomb(createBlock("TNT", "/tiles/Blocks/Gear/TNT/Idle.png", 1, 25), 50, 5);

    /**
     * Creates a wall-type block.
     *
     * <p>Wall blocks belong to the wall rendering layer and do not
     * have collision with entities.</p>
     *
     * @param name name of the block
     * @param path texture path
     * @param durability block durability
     * @return created {@link BlockData}
     */
    private static BlockData createWall(String name, String path, int durability) {
        BlockData wall = new BlockData(name,path,(col, row, gp) -> gp.hasBlockAt(col, row - 1) || gp.hasBlockAt(col, row + 1) || gp.hasBlockAt(col - 1, row) || gp.hasBlockAt(col + 1, row));
        wall.isWallLayer = true;
        wall.hasCollision = false;
        wall.durability = durability;
        return wall;
    }
    /**
     * Creates a block with a placement validation rule.
     *
     * <p>The {@code type} parameter determines the placement rule:</p>
     *
     * <ul>
     *     <li>1 = requires any adjacent block</li>
     *     <li>2 = requires vertical support</li>
     *     <li>3 = requires block below</li>
     *     <li>4 = requires block above</li>
     * </ul>
     *
     * @param name block name
     * @param path texture path
     * @param type placement rule type
     * @param durability block durability
     * @return created {@link BlockData}
     */
    private static BlockData createBlock(String name, String path, int type, int durability) {
        BlockData block = null;
        switch (type) {
            case 1: {
                block = new BlockData(name,path,(col, row, gp) -> {
                    return gp.hasBlockAt(col, row - 1) || gp.hasBlockAt(col, row + 1) || gp.hasBlockAt(col - 1, row) || gp.hasBlockAt(col + 1, row);
                });
            }
            break;
            case 2: {
                block = new BlockData(name,path,(col, row, gp) -> {
                    return gp.hasBlockAt(col, row - 1) || gp.hasBlockAt(col, row + 1);
                });
            }
            break;
            case 3: {
                block = new BlockData(name,path,(col, row, gp) -> {
                    return gp.hasBlockAt(col, row + 1);
                });
            }
            break;
            case 4: {
                block = new BlockData(name,path,(col, row, gp) -> {
                    return gp.hasBlockAt(col, row - 1);
                });
            }
        }
        block.durability = durability;
        return block;
    }
    /**
     * Creates a block with customizable collision behavior.
     *
     * @param name block name
     * @param path texture path
     * @param type placement rule type
     * @param durability block durability
     * @param isBack determines if block has collision
     * @return created {@link BlockData}
     */
    private static BlockData createBlock(String name, String path, int type, int durability, boolean isBack) {
        BlockData block = null;
        switch (type) {
            case 1: {
                block = new BlockData(name,path,(col, row, gp) -> {
                    return gp.hasBlockAt(col, row - 1) || gp.hasBlockAt(col, row + 1) || gp.hasBlockAt(col - 1, row) || gp.hasBlockAt(col + 1, row);
                });
            }
            break;
            case 2: {
                block = new BlockData(name,path,(col, row, gp) -> {
                    return gp.hasBlockAt(col, row - 1) || gp.hasBlockAt(col, row + 1);
                });
            }
            break;
            case 3: {
                block = new BlockData(name,path,(col, row, gp) -> {
                    return gp.hasBlockAt(col, row + 1);
                });
            }
            break;
            case 4: {
                block = new BlockData(name,path,(col, row, gp) -> {
                    return gp.hasBlockAt(col, row - 1);
                });
            }
        }
        block.durability = durability;
        block.hasCollision = isBack;
        return block;
    }

    /**
     * Converts a block into a ladder block.
     *
     * <p>Ladder blocks allow climbing and have no collision.</p>
     *
     * @param block block to modify
     * @return modified block
     */
    private static BlockData coverLadder(BlockData block){
        block.isLadder = true;
        block.hasCollision = false;
        return block;
    }

    /**
     * Marks a block as immune to bomb damage.
     *
     * @param block block to modify
     * @return modified block
     */
    private static BlockData coverBroken(BlockData block){
        block.immuneToBomb = true;
        return block;
    }

    /**
     * Adds trap behavior to a block.
     *
     * <p>When triggered, the trap deals damage to entities interacting with it.</p>
     *
     * @param block block to modify
     * @param power damage dealt by the trap
     * @return modified block
     */
    private static BlockData coverTrap(BlockData block, int power){
        block.hasCollision = false;
        block.power = power;
        block.trap = (gp,att,obj) -> {
            // 1. หาตำแหน่ง Grid ของหนามแต่ละตัว (ต้องวนลูปจาก objects ใน GamePanel)
            att.takeDamage(block.power, null,gp);
            if(obj!=null) obj.takeDamage(block.power/2,null,gp);
        };
        return block;
    }


    /**
     * Converts a block into a landmine trap.
     *
     * <p>Landmines explode when triggered and deal high damage.</p>
     *
     * @param block block to modify
     * @return modified block
     */
    private static BlockData coverLandmine(BlockData block){
        block.hasCollision = false;
        block.trap = (gp,att,obj) -> {
            // 1. หาตำแหน่ง Grid ของหนามแต่ละตัว (ต้องวนลูปจาก objects ใน GamePanel)
            obj.takeDamage(100,null,gp);
        };
        return block;
    }

    /**
     * Adds bomb explosion behavior to a block.
     *
     * @param block block to modify
     * @param power explosion damage
     * @param radius explosion radius
     * @return modified block
     */
    private static BlockData coverBomb(BlockData block, int power, int radius){
        block.power = power;
        block.bomra = radius;
        return block;
    }

    /**
     * Applies sand properties to a block.
     *
     * @param block block to modify
     * @return modified block
     */
    private static BlockData coverSand(BlockData block) {
        return block;
    }


    /**
     * Applies cactus thorn damage to a block.
     *
     * <p>Entities touching this block will receive thorn damage.</p>
     *
     * @param block block to modify
     * @return modified block
     */
    private static BlockData coverCactus(BlockData block) {
        block.thorn = 5;
        return block;
    }


    /**
     * Initializes the block registry.
     *
     * <p>This method scans all static fields in {@code BlockRegistry}
     * and registers every {@link BlockData} instance into
     * {@link #blockMap}.</p>
     *
     * <p>This allows blocks to be accessed dynamically by name.</p>
     */
    public static void init() {
        try {
            for (java.lang.reflect.Field field : BlockRegistry.class.getDeclaredFields()) {
                if (field.getType() == BlockData.class) {
                    BlockData data = (BlockData) field.get(null);
                    // สำคัญ: ต้องมั่นใจว่า data.getName() ตรงกับชื่อตัวแปรที่เซฟ
                    blockMap.put(data.getName(), data);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}