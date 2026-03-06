package EntityClass.DestructibleObject;

import EntityClass.Block.BlockData;
import EntityClass.Entity;
import EntityClass.Item.Block;
import EntityClass.Item.Item;
import EntityClass.PlayerClass.Player;
import EntityClass.PlayerClass.PlayerState;
import core.Config;

import core.GamePanel;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.geometry.Rectangle2D;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import java.awt.*;
/**
 * Represents a destructible block object placed in the game world.
 *
 * <p>{@code DestructibleObject} is an entity that can be damaged,
 * destroyed, or interact with other entities such as players
 * and monsters.</p>
 *
 * <h2>Main Features</h2>
 * <ul>
 *     <li>Block durability and destruction</li>
 *     <li>Trap interaction with entities</li>
 *     <li>Explosion mechanics</li>
 *     <li>Damage reflection (thorn damage)</li>
 *     <li>Temporary invincibility frames after taking damage</li>
 * </ul>
 *
 * <p>When destroyed, the object may drop an item or trigger
 * special effects such as explosions.</p>
 *
 */
public class DestructibleObject extends Entity{
    //public int worldX, worldY;
    /** Image used to render the block */
    public Image image;
    /** Collision area of the object */
    public Rectangle2D solidArea;
    /** Block definition describing behavior and properties */
    public BlockData block;
    /** Indicates if the object is currently exploding */
    public boolean bombing;
    /** Current frame of the bomb explosion animation */
    private int bombFrame = 0;
    /** Maximum duration of the explosion animation */
    private final int MAX_BOMB_FRAMES = 200;
    /** Indicates if the object is temporarily invincible */
    private boolean invincible = false;
    /** Counter for invincibility duration */
    private int invincibilityCounter = 0;
    /** Duration of invincibility frames (in frames) */
    private final int INVINCIBILITY_TIME = 30; // 30 เฟรม (ประมาณ 0.5 วินาที ที่ 60FPS)

    /**
     * Creates a destructible object at a specific position.
     *
     * @param x world X coordinate
     * @param y world Y coordinate
     * @param block block definition describing the object's properties
     */
    public DestructibleObject(int x, int y, BlockData block) {
        super(x, y, 20, 0, Config.tileSize, Config.tileSize, 0);
        this.hp = block.durability;
        // สร้างขอบเขตการชน (x, y, width, height)
        this.solidArea = new Rectangle2D(0, 0, Config.tileSize, Config.tileSize);
        this.block = block;
        // ตรวจสอบการ cast รูปภาพ (ในคลาส Item ต้องแก้เป็น Image ด้วยนะ)
        this.image = block.image;
        this.networkID="obj"+positionX+positionY;

        int col = positionX / Config.tileSize;
        int row = positionY / Config.tileSize;

        if (this.block.hasCollision) {
            Config.mapTileNum[col][row] = 1; // 1 คือชน (ปรับตามเลขที่คุณใช้)
        } else {
            Config.mapTileNum[col][row] = 0; // 0 คือทะลุ (เช่น บันได หรือ กำแพงหลัง)
        }
    }

    /**
     * Applies damage to this object from an external source.
     *
     * <p>If the object's HP reaches zero, it will be destroyed
     * and removed from the world.</p>
     *
     * @param entityID ID of the entity causing damage
     * @param damage amount of damage dealt
     */
    @Override
    public void applyDamageToEntity(String entityID, int damage) {
        //if(entityID.equals(networkID))
        // 1. เช็คว่าเป็นมอนสเตอร์หรือไม่
       // {
            hp -= damage;
            System.out.println("hp="+hp);
            if (hp <= 0) {
                hp = 0;
                alive = false;
                if (block.hasCollision) {
                    Config.mapTileNum[positionX / Config.tileSize][positionY / Config.tileSize] = 0;
                }
            }
       // }
    }

    /**
     * Updates the object logic each frame.
     *
     * <p>This method processes trap behavior and interactions
     * with nearby entities.</p>
     *
     * @param gp reference to the game panel
     */
    public void update(GamePanel gp){
        updateTrap(gp);
    }
    /**
     * Handles trap interaction with players and monsters.
     *
     * <p>If an entity intersects the trap's bounds,
     * the trap effect will be triggered.</p>
     *
     * @param gp reference to the game panel
     */
    public void updateTrap(GamePanel gp) {
        if (alive && block.trap != null) {
            // เช็คแค่ตัวมันเองกับผู้เล่น (ไม่ต้องวนลูปซ้ำ)
            if (gp.player.getBounds().intersects(this.getBounds())) {
                block.trap.intersac(gp, gp.player,this);
            }

        for (int i = 0; i < gp.monsters.size(); i++) {
            Entity m = gp.monsters.get(i);
            if (m != null && m.alive) {
                // เช็คว่า Monster ทับกับหนามตัวนี้หรือไม่
                if (m.getBounds().intersects(this.getBounds())) {
                    // ทำดาเมจใส่ Monster (ดึงค่าพลังโจมตีจาก block.power)
                    block.trap.intersac(gp,m,this);
                }
            }
        }
        }
    }


    /**
     * Draws the destructible object on the screen.
     *
     * <p>This method also handles visual effects such as
     * damage flashes and explosion rendering.</p>
     *
     * @param gc graphics context used for rendering
     * @param player reference to the player
     * @param gp reference to the game panel
     */
    public void draw(GraphicsContext gc, Player player,GamePanel gp) {
        if (alive||bombing) {
            invincibilityCounter++;
            if (invincibilityCounter > INVINCIBILITY_TIME) {
                invincible = false;
            }
            // คำนวณพิกัดบนหน้าจอตามตำแหน่งผู้เล่น (Camera System)
            int screenX = positionX;
            int screenY = positionY;
            if (bombing) {
                drawExplosionEffect(gc);
                updateBombStatus(gp);
            }
            // เช็ค Culling เบื้องต้น (วาดเฉพาะเมื่ออยู่ในหน้าจอ)
            if (!bombing && alive) {
                double drawSizeX = Config.tileSize * 3; // ขนาดที่วาด (ใหญ่กว่า tileSize)
                double drawSizeY = Config.tileSize * 3;
                double drawOffsetX = screenX - 16; // ออฟเซ็ตที่วาด
                double drawOffsetY = screenY - 16;

                if (image != null) {
                    // 1. ถ้าอยู่ในสถานะเจ็บ (อมตะ) และอยู่ในเฟรมที่ต้องแสดงสีขาว
                    if (invincible && invincibilityCounter % 5 < 5) {

                        //สร้าง "ถังสีขาว" ขนาดเท่ากับรูปที่จะวาด
                        ColorInput whiteFill = new ColorInput(
                                drawOffsetX, drawOffsetY, drawSizeX, drawSizeY, Color.WHITE
                        );

                        //สร้างการ "ผสมสี" โดยใช้ SRC_ATOP (ถมสีขาวทับเฉพาะส่วนที่มีภาพ)
                        Blend hitFlash = new Blend(
                                BlendMode.SRC_ATOP,
                                null, // ให้ภาพเดิมเป็น Background
                                whiteFill
                        );

                        gc.save();
                        gc.setEffect(hitFlash); // ใส่เอฟเฟกต์สีขาวให้ GraphicsContext
                        gc.drawImage(image, drawOffsetX, drawOffsetY, drawSizeX, drawSizeY);
                        gc.restore();

                    } else {
                        // 2. วาดภาพปกติ (ตอนไม่เจ็บ)
                        gc.drawImage(image, drawOffsetX, drawOffsetY, drawSizeX, drawSizeY);
                    }
                }

            }
        }
    }

    /**
     * Applies damage to this object.
     *
     * <p>This method handles:</p>
     * <ul>
     *     <li>Damage calculation</li>
     *     <li>Thorn damage reflection</li>
     *     <li>Explosion mechanics</li>
     *     <li>Item drops when destroyed</li>
     * </ul>
     *
     * @param damage damage amount
     * @param att attacking entity
     * @param gp reference to the game panel
     */
    @Override
    public void takeDamage(int damage, Entity att, GamePanel gp) {
        // 1. ถ้าอยู่ในช่วงอมตะ ให้ ignore ดาเมจไปเลย
        if (invincible || hp <= 0) return;

        // 2. หักพลังชีวิต
        hp -= damage;
        System.out.println(hp);
        if(block.thorn>0) att.takeDamage(block.thorn, this,gp);
        invincible = true; // เริ่มสถานะอมตะ
        invincibilityCounter = 0; // รีเซ็ตตัวนับ

        // 3. เช็คว่าตายไหม
        if (hp <= 0) {
            hp = 0;

            if(block.bomra>0){
                int explosionRadius = Config.tileSize * block.bomra; // รัศมี 2 ช่อง (ปรับตามความเหมาะสม)
                int areaDamage = block.power; // จำนวนดาเมจที่จะทำ

                // เช็ค Player
                double distToPlayer = Math.sqrt(Math.pow(positionX - gp.player.getPositionX(), 2) +
                        Math.pow(positionY - gp.player.getPositionY(), 2));
                if (distToPlayer <= explosionRadius) {
                    gp.player.takeDamage(areaDamage, this, gp);
                }

                // เช็ค Monsters ทั้งหมด
                for (int i = 0; i < gp.monsters.size(); i++) {
                    Entity m = gp.monsters.get(i);
                    if (m != null && m.alive) {
                        double dist = Math.sqrt(Math.pow(positionX - m.getPositionX(), 2) +
                                Math.pow(positionY - m.getPositionY(), 2));
                        if (dist <= explosionRadius) {
                            m.takeDamage(areaDamage, this, gp);
                        }
                    }
                }

                for (int i = 0; i < gp.objects.size(); i++) {
                    DestructibleObject m = gp.objects.get(i);
                    if (m != null && m.alive) {
                        double dist = Math.sqrt(Math.pow(positionX - m.getPositionX(), 2) +
                                Math.pow(positionY - m.getPositionY(), 2));
                        if (dist <= explosionRadius&&!m.block.immuneToBomb) {
                            m.takeDamage(areaDamage, this, gp);
                        }
                    }
                }
                bombing=true;
                if(block.hasCollision) Config.mapTileNum[positionX / Config.tileSize][positionY / Config.tileSize] = 0;
                return;
            }

            alive = false; // อย่าลืมเซ็ตให้หายไปด้วย
            if(att instanceof Player) {
                ((Player) att).addItem(new Block(this.block)); // ใช้ data จาก BlockData
            }
            gp.sound.play("Break.wav");
            if(block.hasCollision) Config.mapTileNum[positionX / Config.tileSize][positionY / Config.tileSize] = 0;
        }
    }

    /**
     * Updates the explosion animation state.
     *
     * <p>Once the explosion animation finishes,
     * the object will be removed from the game.</p>
     *
     * @param gp reference to the game panel
     */
    private void updateBombStatus(GamePanel gp) {
        bombFrame++;
        if (bombFrame >= MAX_BOMB_FRAMES) {
            bombing = false;
            alive = false; // ให้หายไปจริงๆ หลังจากเอฟเฟกต์จบ
        }
    }
    /**
     * Renders the visual explosion effect.
     *
     * <p>The explosion expands outward and gradually fades
     * until the animation completes.</p>
     *
     * @param gc graphics context used for rendering
     */
    private void drawExplosionEffect(GraphicsContext gc) {
        // คำนวณความคืบหน้า (0.0 ถึง 1.0)
        double progress = (double) bombFrame / MAX_BOMB_FRAMES;
        if (progress > 1.0) progress = 1.0;

        // --- 1. การคำนวณรัศมี (ขยายตัว) ---
        // ขยายจาก 0 ไปจนสุดรัศมีภายใน 10% แรกของเวลา แล้วค้างที่ 1.0 ตลอดไป
        double sizePercent = Math.min(1.0, progress * 10);
        double maxRadius = Config.tileSize * block.bomra;
        double currentRadius = sizePercent * maxRadius;

        // --- 2. การคำนวณความจาง (Opacity) ---
        // ให้คงความชัด 1.0 ไว้จนถึงครึ่งทาง (0.5) แล้วค่อยๆ ลดลงจนเหลือ 0 ในตอนท้าย
        double opacity = 1.0;
        if (progress > 0.5) {
            opacity = 1.0 - ((progress - 0.5) / 0.5); // จาก 1.0 ลดลงเหลือ 0.0
        }

        // --- 3. เริ่มการวาด ---
        gc.setGlobalAlpha(Math.max(0, opacity));

        // วาดวงนอก (สีส้มแดง)
        gc.setFill(Color.ORANGERED);
        gc.fillOval(positionX + (Config.tileSize / 2.0) - currentRadius,
                positionY + (Config.tileSize / 2.0) - currentRadius,
                currentRadius * 2, currentRadius * 2);

        // วาดแกนกลาง (สีเหลือง)
        double innerRadius = currentRadius * 0.7;
        gc.setFill(Color.YELLOW);
        gc.fillOval(positionX + (Config.tileSize / 2.0) - innerRadius,
                positionY + (Config.tileSize / 2.0) - innerRadius,
                innerRadius * 2, innerRadius * 2);

        gc.setGlobalAlpha(1.0); // Reset กลับมาเป็นปกติ
    }
}
