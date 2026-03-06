package EntityClass.Item;

import EntityClass.Block.BlockData;
import EntityClass.Block.BlockRegistry;
import EntityClass.Block.LootManager;
import EntityClass.DestructibleObject.DestructibleObject;
import EntityClass.Entity;
import EntityClass.MonsterClass.Monster;
import EntityClass.PlayerClass.Player;
import EntityClass.PlayerClass.PlayerState;
import core.GamePanel;
import core.Config;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.geometry.Rectangle2D;


/**
 * Represents the fishing hook projectile used by the player.
 *
 * <p>The fishing hook is launched by the player and travels forward
 * until it reaches water, hits a monster, or collides with an object.
 * Depending on what it hits, the hook can trigger different behaviors
 * such as fishing mini-games, pulling objects, damaging monsters,
 * or pulling the player using dash mechanics.</p>
 *
 * <h2>Main Features</h2>
 * <ul>
 *     <li>Projectile movement with gravity</li>
 *     <li>Fishing mini-game activation when the hook lands in water</li>
 *     <li>Hooking monsters and damaging them</li>
 *     <li>Pulling destructible objects</li>
 *     <li>Player dash movement toward the hook</li>
 * </ul>
 *
 * <p>The hook also visually renders a curved fishing line between
 * the player and the hook.</p>
 *
 */
public class FishingHook extends Entity {
    /** Indicates whether the hook is currently inside water */
    public boolean inWater = false;

    /** Indicates whether the hook is still active in the world */
    public boolean alive = true;

    /** Indicates whether the hook is currently returning to the player */
    public boolean pullingBack = false;

    /** True if the hook collided with an object or monster */
    public boolean hitObject = false;

    /** True if the hook was destroyed after returning */
    public boolean destroyedOnPull = false;

    /** Direction vector X */
    private double dirX;

    /** Direction vector Y */
    private double dirY;

    /** Distance already traveled by the hook */
    private double traveled = 0;

    /** Maximum distance the hook can travel */
    private int maxDistance;

    /** Target position used by certain mechanics */
    private int targetX, targetY;

    /** Reference to the player who fired the hook */
    private Player player;

    /** Object currently hooked by the fishing hook */
    public DestructibleObject hookedObject = null;

    /** Gravity applied to the hook while flying */
    private final double GRAVITY = 0.12;

    /** Mode that pulls blocks toward the player */
    public boolean pullBlockMode = false;

    /** Mode that pulls the player toward the hook */
    public boolean dashMode = false;

    /** Fishing mini-game controller */
    public FishingGauge minigame;

    /** Monster currently hooked by the hook */
    public Monster hookedMonster = null;

    public Image bait;

    /**
     * Creates a new fishing hook projectile.
     *
     * @param x initial X position
     * @param y initial Y position
     * @param dX direction X
     * @param dY direction Y
     * @param maxDist maximum travel distance
     * @param p player who launched the hook
     * @param gp game panel reference
     */
    public FishingHook(int x, int y, double dX, double dY, int maxDist, Player p,GamePanel gp) {
        super(x, y, 1, 0, 4, 4, 0);
        this.dirX = dX; this.dirY = dY;
        this.maxDistance = maxDist; this.player = p;
        try {
            this.bait = new javafx.scene.image.Image(getClass().getResourceAsStream("/Sprites/Player/Fishing/Bait.png"));
        } catch (Exception e) {
            System.out.println("Could not load Bait image: " + e.getMessage());
        }
        if (p != null) {
            this.networkID = p.networkID;
        }
        if (gp != null && gp.waveManager != null) {
            this.minigame = gp.waveManager.mini;
        } else {
            this.minigame = null; // หรือใส่ Dummy Object สำหรับการ Test
        }
    }



    /**
     * Updates the fishing hook each frame.
     *
     * <p>This method handles:</p>
     * <ul>
     *     <li>Projectile movement</li>
     *     <li>Water detection</li>
     *     <li>Collision with monsters and objects</li>
     *     <li>Fishing mini-game activation</li>
     *     <li>Hook returning behavior</li>
     * </ul>
     *
     * @param gp reference to the game panel
     */
    public void update(GamePanel gp) {
        if((gp.hook.getPositionX() > gp.player.getPositionX())){
            gp.player.faceRight = true;
        }
        else {
            gp.player.faceRight = false;
        }

        if(dashMode){
            updateDash(gp);
            return;
        }
        if (pullingBack) {
            updatePullBack(gp);
            return;
        }
        minigame.holding=gp.getInput().mouseLeft;
        minigame.update();
        if (minigame.active) {
            if (minigame.isSuccess()) {
                LootManager.getLootForArea(gp.bg.stage,player, minigame.luck);
                minigame.stop();
                pullingBack = true;
                gp.player.changeState(PlayerState.FISHE);
            }
            if(gp.getInput().mouseRight){
                minigame.stop();
                gp.player.changeState(PlayerState.FISHD);
            }
            if (minigame.free()){
                minigame.stop();
                pullingBack = true; // เบ็ดหายไปเลยถ้าพลาด
            }
             // เริ่มดึงสายเปล่ากลับมาหาตัว
            return;
        }
        if (!inWater) {
            moveProjectile();
            checkWorldCollision(gp);
            checkObjectCollision(gp);
        }

        // Gravity ทำงานเฉพาะตอนที่ยังไม่โดนอะไร
        if (!hitObject && !inWater) {
            dirY += GRAVITY;
        }

        // ตั้งค่า State ตามสถานะเบ็ด
        if (inWater && !pullingBack&&player.state!=PlayerState.FISHD&&alive) {
            if(player.state != PlayerState.FISHI){
                player.changeState(PlayerState.FISHI);
            }
        }
    }

    private void moveProjectile() {
        int speed = 8;
        positionX += (int)(dirX * speed);
        positionY += (int)(dirY * speed);
        traveled += speed;
        //if (traveled >= maxDistance) pullBack(player, 0);
    }

    private void checkWorldCollision(GamePanel gp) {
        int col = positionX / Config.tileSize;
        int row = positionY / Config.tileSize;
        if (col < 0 || row < 0 || col >= Config.mapTileNum.length || row >= Config.mapTileNum[0].length) {
            alive = false; return;
        }
        if (Config.mapTileNum[col][row] == 1) {
            hitObject = true;
            inWater = true;   // หยุดการเคลื่อน
            dirX = 0;
            dirY = 0;
        }
        if (Config.isWaterTile(col, row)) inWater = true;

    }

    private void checkObjectCollision(GamePanel gp) {
        // ใช้ Rectangle2D ของ JavaFX
        Rectangle2D myRect = new Rectangle2D(positionX, positionY, sizeX, sizeY);

        for (int i = 0; i < gp.monsters.size(); i++) {
            Monster m = gp.monsters.get(i);

            if (m != null && m.alive) {
                // 2. สร้าง Hitbox ของ Monster (เช็คพิกัด X, Y ให้ชัวร์ว่าเป็นพิกัดในโลก)
                Rectangle2D monsterRect = new Rectangle2D(m.getPositionX(), m.getPositionY(), m.getSizeX(), m.getSizeY());

                // --- ส่วน Debug: ถ้าอยากรู้ว่าทำไมไม่โดน ให้เอาคอมเมนต์ออกเพื่อดูเลขพิกัด ---
                // System.out.println("Hook: " + positionX + "," + positionY + " | Monster: " + m.getPositionX() + "," + m.getPositionY());

                if (myRect.intersects(monsterRect)) {
                    hitObject = true;
                    hookedMonster = m; // ⭐ จำ Monster ที่โดนเกี่ยว
                    System.out.println("MOOOOO");
                    //m.alive=false;
                    m.takeDamage(gp.player.getPower() * 2, player, gp); // ทำดาเมจ (อาจจะลดลงเพื่อให้เกี่ยวมาตีต่อได้)

                    inWater = true;
                    pullingBack = true; // ⭐ เปลี่ยนเป็นดึงกลับทันที
                    return;
                }
            }
        }

        for (DestructibleObject obj : gp.objects) {
            Rectangle2D objRect = new Rectangle2D(
                    obj.getPositionX(),
                    obj.getPositionY(),
                    Config.tileSize,
                    Config.tileSize
            );
//            Rectangle2D objRect = new Rectangle2D(
//                    obj.getPositionX() + obj.hitbox.x,
//                    obj.getPositionY() + obj.hitbox.y,
//                    obj.hitbox.width,
//                    obj.hitbox.height
//            );
            if (myRect.intersects(objRect)) {
                hitObject = true;
                hookedObject = obj;
                inWater = true;
                break;
            }
        }
    }





    /**
     * Initiates the hook returning to the player.
     *
     * <p>If the hook is in water, this method may start the
     * fishing mini-game. Otherwise, the hook begins returning
     * directly to the player.</p>
     *
     * @param gp game panel reference
     */
    public void pullBack(GamePanel gp) {
//        if(player.gp.fishingGauge.active){
//            if(player.gp.fishingGauge.isSuccess()){
//                player.addItem(new Wall("Fish!!!"));
//                System.out.println("Caught fish!");
//            }else{
//                System.out.println("Fish escaped!");
//            }
//            player.gp.fishingGauge.stop();
//            return;
//            }
        // ถ้ามินิเกมเปิดอยู่ แล้วผู้เล่นกดคลิกซ้ำ (สั่งดึง) ให้ตรวจผลทันที


        if (pullingBack) return;

        int col = positionX / Config.tileSize;
        int row = (positionY + 5) / Config.tileSize;

        // ถ้าอยู่ในน้ำ และมินิเกมยังไม่เริ่ม ให้เริ่มมินิเกม
        if (Config.isWaterTile(col, row)) {
            if (!minigame.active) {
                minigame.start(gp);
                return; // หยุดเฟรมนี้ไว้ก่อนเพื่อให้ผู้เล่นเล่นมินิเกม
            }
        }
        if(hookedObject!=null) {
            hookedObject.takeDamage(999, player, gp);
            pullingBack=true;
        }

        // เช็คพื้นที่น้ำเพื่อสุ่มไอเทม (ทำครั้งเดียวตอนเริ่มดึง)

    }

    /**
     * Updates the hook while it is returning to the player.
     *
     * <p>If the hook reaches the player, it will be destroyed
     * and the player's state will return to idle.</p>
     *
     * @param gp game panel reference
     */
    private void updatePullBack(GamePanel gp) {
        // 1. คำนวณระยะห่างระหว่างผู้เล่นกับเบ็ด
        double dx = positionX - gp.player.getPositionX();
        double dy = positionY - gp.player.getPositionY();
        double distance = Math.sqrt(dx * dx + dy * dy);
        // 2. ถ้าถึงตัวผู้เล่นแล้ว -> ทำลายเบ็ด
        if (distance < 30) {
            alive = false;
            hookedObject = null;
            hookedMonster=null;
            destroyedOnPull = true;
            //gp.hook = null;
            //if (gp.player.state == PlayerState.FISHD) gp.player.state = PlayerState.IDLE;
            if(gp.player.state == PlayerState.REELL
                    || gp.player.state == PlayerState.FISHI
                    || gp.player.state == PlayerState.FISHD)
            {
                gp.player.changeState(PlayerState.IDLE);
            }
            return;
        }


            // --- เบ็ดพุ่งกลับมาหาผู้เล่น (Normal Pull) ---
        double pullSpeed = 15.0;
        positionX -= (int)((dx / distance) * pullSpeed);
        positionY -= (int)((dy / distance) * pullSpeed);

    }
    /**
     * Updates dash movement where the player is pulled
     * toward the hook position.
     *
     * <p>The dash stops when the player reaches the hook
     * or collides with an obstacle.</p>
     *
     * @param gp game panel reference
     */
    public void updateDash(GamePanel gp){
        double dx = positionX - gp.player.getPositionX();
        double dy = positionY - gp.player.getPositionY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        //gp.player.changeState(PlayerState.FISHD);

        // 1. ถ้าถึงตัวเบ็ดแล้ว (ระยะน้อยกว่า 20-30 พิกเซล) ให้ปล่อย
        if (distance < 0) {
            this.alive = false;
            gp.getInput().mouseRight=false;
            gp.player.changeState(PlayerState.IDLE);
            System.out.println(5);

            return;
        }

        double speed = 10.0; // เพิ่มความเร็วให้พุ่งสะใจขึ้น
        double moveX = (dx / distance) * speed;
        double moveY = (dy / distance) * speed;

        int oldX = gp.player.getPositionX();
        int oldY = gp.player.getPositionY();

        // 1. พยายามเคลื่อนที่
        if (!gp.player.isColliding(gp.player.getPositionX() + (int)moveX, gp.player.getPositionY(), true)) {
            gp.player.setPositionX(gp.player.getPositionX() + (int)moveX);
        }
        if (!gp.player.isColliding(gp.player.getPositionX(), gp.player.getPositionY() + (int)moveY, true)) {
            gp.player.setPositionY(gp.player.getPositionY() + (int)moveY);
        }

        // 2. เช็คว่า "ขยับไปได้จริงไหม"
        // ถ้าตำแหน่งใหม่ แทบจะไม่ต่างจากตำแหน่งเดิม (ติดกำแพง) หรือถึงตัวเบ็ดแล้ว
        boolean stuckX = Math.abs(gp.player.getPositionX() - oldX) < 1.0 && Math.abs(moveX) > 0.5;
        boolean stuckY = Math.abs(gp.player.getPositionY() - oldY) < 1.0 && Math.abs(moveY) > 0.5;

        if ((stuckX && stuckY) || distance < 25) {
            this.alive = false;
            gp.getInput().mouseRight = false; // เคลียร์ input กันพุ่งรัวๆ
            gp.player.changeState(PlayerState.IDLE);
            System.out.println("Dash Stopped: Stuck or Reached Target");
        }
    }

    /**
     * Draws the fishing line between the player and the hook.
     *
     * <p>The line is rendered as a quadratic curve to simulate
     * a flexible fishing line with sagging.</p>
     *
     * @param gc graphics context used for rendering
     * @param player player holding the fishing rod
     * @param gp game panel reference
     */
    public void drawFishingLine(GraphicsContext gc, Player player, GamePanel gp) {
        if (gp.hook == null || !gp.hook.alive) return;

        // 1. พิกัดจุดเริ่มและจบ (ปัดเศษให้เป็นจำนวนเต็มเพื่อความคม)
        int startX = player.getPositionX() + player.getSizeX()/2 + (gp.player.faceRight? 17: -17);
        int startY = player.getPositionY() + player.getSizeY()/2 - 10;
      //  if(player.faceRight) startX+= player.getSizeX()+12;

        int endX = (int) (gp.hook.getPositionX());
        int endY = (int) (gp.hook.getPositionY());

        // 2. จุดควบคุม (Control Point)
        double ctrlX = (startX + endX) / 2.0;
        double dist = Math.sqrt(Math.pow(endX - startX, 2) + Math.pow(endY - startY, 2));
        double sag = gp.hook.pullingBack ? 0 : (dist * 0.2) + 15;
        double ctrlY = ((startY + endY) / 2.0) + sag;

        // 3. วาดสายเบ็ด
        gc.setFill(Color.rgb(90, 197, 79)); // ใช้ Opacity 1.0 เพื่อไม่ให้เห็นรอยซ้อน

        int pixelSize = 1;
        int segments = (int) dist; // เพิ่มจำนวน Segment ให้ถี่ขึ้นเพื่อกันเส้นขาด

        int lastX = -1;
        int lastY = -1;

        for (int i = 0; i <= segments; i++) {
            double t = i / (double) segments;

            // คำนวณจุดบนเส้นโค้ง
            int px = (int) (Math.pow(1 - t, 2) * startX + 2 * (1 - t) * t * ctrlX + Math.pow(t, 2) * endX);
            int py = (int) (Math.pow(1 - t, 2) * startY + 2 * (1 - t) * t * ctrlY + Math.pow(t, 2) * endY);

            // Snap พิกัดให้ลงล็อกตามขนาด pixelSize (เช่น ลงล็อกทุกๆ 2 พิกเซล)
            px = (px / pixelSize) * pixelSize;
            py = (py / pixelSize) * pixelSize;

            // --- หัวใจสำคัญ: เช็คว่าพิกัดนี้วาดไปหรือยัง ---
            if (px != lastX || py != lastY) {
                gc.fillRect(px, py, pixelSize, pixelSize);
                lastX = px;
                lastY = py;
            }
        }

        if (bait != null) {
            // ขนาดของเหยื่อ (ปรับตามความเหมาะสมของ Sprite คุณ เช่น 16x16 หรือ 32x32)
            double baitSize = 16;

            // วาดให้กึ่งกลางรูปอยู่ที่ปลายเบ็ด (endX, endY)
            gc.drawImage(bait,
                    endX ,
                    endY ,
                    sizeX + 1,
                    sizeY + 1
            );
        } else {
            // Fallback: ถ้าโหลดรูปไม่ขึ้น ให้วาดจุดสีแดงไว้กันบั๊กมองไม่เห็นเบ็ด
            gc.setFill(Color.RED);
            gc.fillRect(endX , endY , 4, 4);
        }
    }
}
