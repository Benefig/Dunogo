package EntityClass.Item;

import EntityClass.Block.BlockData;
import EntityClass.DestructibleObject.DestructibleObject;
import core.Config;
import core.GamePanel;
import core.InputHandler;
/**
 * Represents a placeable block item in the game.
 *
 * <p>The {@code Block} class extends {@link Item} and allows
 * players to place blocks in the world. Each block item contains
 * a reference to a {@link BlockData} definition that determines
 * the block's properties such as collision, durability,
 * traps, and placement rules.</p>
 *
 * <h2>Placement Rules</h2>
 * Blocks can only be placed when:
 * <ul>
 *     <li>The target tile is empty</li>
 *     <li>No incompatible block already occupies the position</li>
 *     <li>The placement validator (if present) allows the placement</li>
 * </ul>
 *
 * <p>When successfully placed, a {@link DestructibleObject}
 * representing the block will be created in the game world.</p>
 *
 */
public class Block extends Item {
    /**
     * Block definition containing properties of the block.
     */
    public BlockData blockData;
    /**
     * Creates a new block item.
     *
     * @param blockData block definition describing the block behavior
     */
    public Block(BlockData blockData) {
        super(blockData.name);
        this.blockData=blockData;
        this.name=blockData.name;
        this.image=blockData.image;
        this.COOLDOWN_MS = 250;
    }

    /**
     * Places the block in the game world when the player uses the item.
     *
     * <p>The method checks several conditions before allowing
     * placement:</p>
     *
     * <ul>
     *     <li>Mouse input must indicate a placement action</li>
     *     <li>The target position must not already contain a block</li>
     *     <li>Placement rules defined by {@link BlockData#validator}
     *     must be satisfied</li>
     *     <li>Wall blocks cannot overlap with other wall blocks</li>
     * </ul>
     *
     * <p>If all conditions are met, a {@link DestructibleObject}
     * representing the block will be added to the world.</p>
     *
     * @param in input handler for player controls
     * @param gp reference to the main {@link GamePanel}
     */
    @Override
    public void use(InputHandler in, GamePanel gp) {
        if (!in.mouseLeft) return;
        PlacementTarget target = getPlacementTarget(gp);

        // ดึงข้อมูลบล็อกที่จะวางมาเช็ค
        BlockData data = this.blockData;

        boolean canPlace = true;

        if (canPlace) {
            for (DestructibleObject obj : gp.objects) {
                // ถ้าพิกัดตรงกันและวัตถุนั้นยังไม่ตาย
                if (obj.alive && obj.getPositionX() == target.snappedX && obj.getPositionY() == target.snappedY) {

                    //ถ้าบล็อกที่วางอยู่ "ไม่ใช่" WallBlock จะวางทับไม่ได้
                    if (!obj.block.isWallLayer && !data.isWallLayer) {
                        canPlace = false;
                        break;
                    }

                    //ถ้าบล็อกใหม่ที่จะวางเป็น WallBlock เหมือนกัน ก็ห้ามวางซ้อนกันเอง
                    if (obj.block.isWallLayer && data.isWallLayer) {
                        canPlace = false;
                        break;
                    }
                }
            }
        }
        if (data.validator !=null) {
            // ถ้ารัน Validator แล้วได้ false ให้ยกเลิกการวาง
            if (!data.validator.canPlace(target.col, target.row, gp)) {
                canPlace = false;
            }
        }

        // --- เช็คเงื่อนไขพื้นฐาน (เช่น ไม่วางทับกัน) ---
        if (Config.mapTileNum[target.col][target.row] != 0) {
            canPlace = false;
        }

        if (canPlace) {
            // ทำการวางบล็อกลงไปในเกม
            if(data.hasCollision) Config.mapTileNum[target.col][target.row]=2;
            gp.objects.add(new DestructibleObject(target.snappedX, target.snappedY, data));
            gp.sound.play("Place.wav");
            decreaseAmount(gp.player);
        }
    }

}
