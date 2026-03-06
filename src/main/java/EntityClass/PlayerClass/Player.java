package EntityClass.PlayerClass;

import EntityClass.Entity;
import EntityClass.Item.Item;
import core.GamePanel;
import core.InputHandler;
import core.Config;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import java.awt.Point;
import java.util.ArrayList;
/**
 * The Player class represents the controllable character in the game.
 *
 * <p>
 * This class handles player movement, physics, animations, combat,
 * fishing actions, and inventory management.
 * </p>
 *
 * <p>
 * The player interacts with the game world through {@link GamePanel}
 * and receives input from {@link InputHandler}.
 * </p>
 *
 * <p>
 * The class also manages animation states using {@link PlayerState}.
 * </p>
 *
 */
public class Player extends Entity {
    // --- Fields ---
    public ArrayList<Item> item = new ArrayList<>();
    public GamePanel gp;
    public int holdItem;
    public boolean faceRight = true;
    public PlayerState state = PlayerState.IDLE;

    private Image idleSheet, runSheet, walkSheet, rollSheet, rollFSheet, rollESheet, hurt;
    private Image descend, ascend, jump, fall, fallE, attack1Sheet, attack2Sheet;
    private Image fishP, fish, fishD, fishI, currentSheet,fishE,reelL,reelO;

    private double verticalVelocity = 0;
    private final double GRAVITY = 0.5;
    private final double JUMP_FORCE = -8.0;
    private boolean wasInAir = false;
    public int spriteCounter = 0;
    public int spriteNum = 0;
    private int totalFrames = 7;
    public boolean isAttacking = false;
    private long lastStepSound = 0;
    private boolean jumpPressedLastFrame;
    /**
     * Constructs a new Player instance.
     *
     * @param startX initial X position of the player
     * @param startY initial Y position of the player
     * @param startHp starting health points
     * @param startSpeed movement speed
     * @param startSizeX width of the player hitbox
     * @param startSizeY height of the player hitbox
     * @param startPower attack power
     * @param gp reference to the main game panel
     */
    public Player(int startX, int startY, int startHp, int startSpeed, int startSizeX, int startSizeY, int startPower, GamePanel gp) {
        super(startX, startY, startHp, startSpeed, startSizeX, startSizeY, startPower);
        this.gp = gp;
        this.state = PlayerState.ASCEND;
        loadSprites();
    }

    protected void loadSprites() {
        try {
            idleSheet = loadImage("/sprites/Player/Player-Idle.png");
            runSheet = loadImage("/sprites/Player/movement/Player-Run.png");
            walkSheet = loadImage("/sprites/Player/movement/Player-Walk.png");
            rollSheet = loadImage("/sprites/Player/movement/Player-Roll.png");
            rollFSheet = loadImage("/sprites/Player/movement/Player-RollF.png");
            rollESheet = loadImage("/sprites/Player/movement/Player-RollE.png");
            hurt = loadImage("/sprites/Player/Player-Hurt.png");
            descend = loadImage("/sprites/Player/Player-Descend.png");
            ascend = loadImage("/sprites/Player/Player-Ascend.png");
            jump = loadImage("/sprites/Player/Jump/Player-Jump.png");
            fall = loadImage("/sprites/Player/Jump/Player-Fall.png");
            fallE = loadImage("/sprites/Player/Jump/Player-FallE.png");
            attack1Sheet = loadImage("/sprites/Player/Atk/Player-Atk1.png");
            attack2Sheet = loadImage("/sprites/Player/Atk/Player-Atk2.png");
            fish = loadImage("/sprites/Player/Fishing/Player-Fish.png");
            fishD = loadImage("/sprites/Player/Fishing/Player-FishD.png");
            fishP = loadImage("/sprites/Player/Fishing/Player-FishP.png");
            fishI = loadImage("/sprites/Player/Fishing/Player-FishI.png");
            fishE = loadImage("/sprites/Player/Fishing/Player-FishE.png");
            reelL = loadImage("/sprites/Player/Fishing/Player-ReelI.png");
            reelO = loadImage("/sprites/Player/Fishing/Player-ReelO.png");
            currentSheet = idleSheet;
        } catch (Exception e) {
            System.out.println("Error: Could not load player sprites!");
        }
    }

    private Image loadImage(String path) {
        return new Image(getClass().getResourceAsStream(path));
    }

    // --- Core Logic ---
    /**
     * Updates player movement and physics based on input.
     *
     * @param up true if the jump key is pressed
     * @param down true if the down key is pressed
     * @param left true if the left key is pressed
     * @param right true if the right key is pressed
     */
    public void move(boolean up, boolean down, boolean left, boolean right) {
        updateAnimation();
        if(state!=PlayerState.FISHD)applyGravity();

        // Lock Control: ห้ามคุมตัวละครถ้าอยู่ในสถานะเหล่านี้
        if (isControlLocked()) {
            applyVerticalPhysics();
            return;
        }



        handleInput(up, left, right);
        checkStuck();
    }

    private boolean isControlLocked() {
        return state == PlayerState.HURT || state == PlayerState.DESCEND ||
                state == PlayerState.ASCEND || state == PlayerState.FISHP ||
                state == PlayerState.FISHI || state==PlayerState.ATTACK1
                ||state==PlayerState.ATTACK2||state==PlayerState.FISHD
                ||state==PlayerState.REELL||state==PlayerState.REELO
                ;
    }

    private void handleInput(boolean up, boolean left, boolean right) {
        InputHandler in = gp.getInput();
        boolean onGround = isOnGround();

        // 1. Roll Logic
        if (in.roll && onGround && !isRollingState()) {
            changeState(PlayerState.ROLL);
            in.roll = false;
            return;
        }

        // 2. Jump Logic
        if (up && onGround) {
            if (!jumpPressedLastFrame) {
                if(!isCollidingWithAnyObject(positionX,positionY,gp,true))gp.sound.play("Jump.wav");
            }
            if (isRollingState()) {
                changeState(PlayerState.JUMP);
            }
            verticalVelocity = JUMP_FORCE;
        }
        if(up&&isCollidingWithAnyObject(positionX,positionY,gp,true)){
            verticalVelocity=-1;
        }

        // 3. Horizontal Movement
        if (left || right) {
            faceRight = right; // หันหน้าตามทิศที่กด
            if (!isRollingState()) {
                int moveSpeed = (in.sprint) ? (int)(speed * 1.5) : speed;
                int dir = left ? -1 : 1;
                movePixelByPixel(dir, moveSpeed);
            }
        }

        // 4. Vertical Physics
        applyVerticalPhysics();
    }

    private void applyGravity() {
        verticalVelocity += GRAVITY;
    }

    private void applyVerticalPhysics() {
        double moveY = Math.abs(verticalVelocity);
        int dirY = verticalVelocity > 0 ? 1 : -1;
        for (int i = 0; i < moveY; i++) {
            if (!isColliding(positionX, positionY + dirY, true)) {
                positionY += dirY;
            }else if(isCollidingWithAnyObject(positionX,positionY+1,gp,true)&&!isOnGround()){
                positionY += 1;
                break;
            }
            else{
                verticalVelocity = 0;
                break;
            }
        }
    }



    // --- Animation & States ---

    public void updateAnimation() {
        if(state==PlayerState.DESCEND) {
            updateSpriteFrame();
            return;
        }
        InputHandler in = gp.getInput();
        boolean onGround = isOnGround();
        if(onGround && wasInAir){
            gp.sound.play("Land.wav");
        }
        wasInAir = !onGround;
        boolean isMoving = (in.left || in.right);

        // State Flow Management
        if (!isControlLocked() && !isRollingState()) {
            PlayerState next = PlayerState.IDLE;
            if (!onGround) {
                next = (verticalVelocity < 0) ? PlayerState.JUMP : PlayerState.FALL;
            } else if (state == PlayerState.FALL || state == PlayerState.FALLE) {
                next = PlayerState.FALLE;
            } else if (isMoving) {
                next = in.sprint ? PlayerState.RUN : PlayerState.WALK;
            }
            changeState(next);
        }

        // Rolling Flow
        if (state == PlayerState.ROLL||state==PlayerState.ROLL_E||state==PlayerState.ROLL_F) {
            if (!onGround) changeState(PlayerState.ROLL_F);
            else if (spriteNum >= 7) changeState(PlayerState.ROLL_E);
            else movePixelByPixel(faceRight ? 1 : -1, speed * 2);
        }
//        if (state == PlayerState.ROLL_F && onGround) changeState(PlayerState.ROLL_E);

        updateSpriteFrame();
    }

    private void updateSpriteFrame() {
        setSheetByState();
        spriteCounter++;
        int animSpeed = getAnimSpeed();

        if (spriteCounter > animSpeed) {
            if(state == PlayerState.WALK || state == PlayerState.RUN){
                if(System.currentTimeMillis()-lastStepSound > 200){
                    int r = (int)(Math.random()*3)+1;
                    gp.sound.play("Walk"+r+".wav");
                    lastStepSound = System.currentTimeMillis();
                }
            }
            spriteNum++;
            if (spriteNum >= totalFrames) {
                handleAnimationEnd();
            }
            spriteCounter = 0;
        }
    }

    private void handleAnimationEnd() {
        spriteNum = 0;
        switch (state) {
            case FISHP, FALL, FISHD -> spriteNum = totalFrames - 1; // ค้างเฟรมสุดท้าย
            case ATTACK1 -> {
                if (isAttacking){
                    changeState(PlayerState.ATTACK2);
                }
                else state = PlayerState.IDLE;
            }
            case ATTACK2 -> { state = PlayerState.IDLE; isAttacking = false; }

            case HURT, ASCEND, FALLE, FISH -> state = PlayerState.IDLE;
            case ROLL_E, ROLL_F,FISHE-> state = PlayerState.IDLE;
            case DESCEND -> {
                hp = 0;
                alive=false;
                spriteNum=totalFrames -1 ;
            }

        }
    }

    public void changeState(PlayerState next) {
        if (state != next) {
            if(state==PlayerState.DESCEND) return;
            if(next == PlayerState.ATTACK1 || next == PlayerState.ATTACK2) gp.sound.play("Atk.wav");
            state = next;
            spriteNum = 0;
            spriteCounter = 0;
        }
    }

    private int getAnimSpeed() {
        return switch (state) {
            case RUN -> 6;
            case ROLL, ROLL_F -> 2;
            case ATTACK1,ATTACK2,FISHD -> 9;
            case HURT, DESCEND, ASCEND -> 9;
            case FALLE -> 6;
            case ROLL_E -> 4;
            default -> 10;
        };
    }

    private void setSheetByState() {
        switch (state) {
            case WALK -> { currentSheet = walkSheet; totalFrames = 8; }
            case RUN -> { currentSheet = runSheet; totalFrames = 8; }
            case ROLL -> { currentSheet = rollSheet; totalFrames = 8; }
            case ROLL_F -> { currentSheet = rollFSheet; totalFrames = 8; }
            case ROLL_E -> { currentSheet = rollESheet; totalFrames = 5; }
            case HURT -> { currentSheet = hurt; totalFrames = 5; }
            case DESCEND -> { currentSheet = descend; totalFrames = 25; }
            case ASCEND -> { currentSheet = ascend; totalFrames = 9; }
            case JUMP -> { currentSheet = jump; totalFrames = 2; }
            case FALL -> { currentSheet = fall; totalFrames = 3; }
            case FALLE -> { currentSheet = fallE; totalFrames = 3; }
            case ATTACK1 -> { currentSheet = attack1Sheet; totalFrames = 7; }
            case ATTACK2 -> { currentSheet = attack2Sheet; totalFrames = 5; }
            case FISHP -> { currentSheet = fishP; totalFrames = 7; }
            case FISH -> { currentSheet = fish; totalFrames = 5; }
            case FISHD -> { currentSheet = fishD; totalFrames = 3; }
            case FISHI -> { currentSheet = fishI; totalFrames = 2; }
            case FISHE -> { currentSheet = fishE; totalFrames = 7; }
            case REELL -> { currentSheet = reelL; totalFrames = 8; }
            case REELO -> { currentSheet = reelO; totalFrames = 8; }
            default -> { currentSheet = idleSheet; totalFrames = 7; }
        }
    }

    // --- Helpers ---

    private boolean isOnGround() {
        return isColliding(positionX, positionY + 2, true) || isCollidingWithAnyObject(positionX, positionY + 2, gp,false);
    }

    private boolean isRollingState() {
        return state == PlayerState.ROLL || state == PlayerState.ROLL_F || state == PlayerState.ROLL_E;
    }

    private void checkStuck() {
        if (isColliding(positionX, positionY, true)) {
            Point safe = findNearestEmptyTile(positionX, positionY, Config.tileSize,false);
            positionX = safe.x;
            positionY = safe.y;
        }
    }
    /**
     * Applies damage to the player.
     *
     * <p>
     * When damaged, the player enters the HURT state and
     * receives knockback from the attacker.
     * </p>
     *
     * @param damage amount of damage
     * @param att attacking entity
     * @param gp game panel reference
     */
    @Override
    public void takeDamage(int damage, Entity att, GamePanel gp) {
        if (state != PlayerState.HURT && state != PlayerState.DESCEND) {
            hp -= damage;
            gp.sound.play("Hurt.wav");
            applyKnockback(att, 50);
            changeState(PlayerState.HURT);
        }
        if (hp <= 0 && state != PlayerState.DESCEND) {
            hp = 0;
            changeState(PlayerState.DESCEND);
            gp.sound.playMusic("Lost.wav");
        }
    }

    private void applyKnockback(Entity attacker, int disknock) {
        if (attacker == null) return;
        double dx = this.positionX - attacker.getPositionX();
        double dy = this.positionY - attacker.getPositionY();
        double length = Math.sqrt((dx * dx) + (dy * dy));
        if (length == 0) return;
        for (int i = 0; i < disknock; i++) {
            int nextX = (int) Math.round(positionX + (dx / length));
            int nextY = (int) Math.round(positionY + (dy / length));
            if (!isColliding(nextX, positionY, true)) {
                positionX = nextX;
            if (!isColliding(positionX, nextY, true)) {
                positionY = nextY;
            } else break;
        }
    }}

    // --- Graphics ---
    /**
     * Renders the player on the screen.
     *
     * @param gc JavaFX graphics context used for rendering
     */
    public void draw(GraphicsContext gc) {
        double drawX = positionX;
        double drawY = positionY;

        if (currentSheet != null) {
            double width = 64, height =48; // 64*2, 48*2
            double xPos = drawX - 24, yPos = drawY -19;
//            gc.setFill(Color.BLACK);
//            gc.fillRect(drawX, drawY, sizeX, sizeY);
            if (faceRight) {
                gc.drawImage(currentSheet, spriteNum * 64, 0, 64, 48, xPos, yPos, width, height);
            } else {
                gc.save();
                gc.translate(xPos + width / 2, yPos + height / 2);
                gc.scale(-1, 1);
                gc.drawImage(currentSheet, spriteNum * 64, 0, 64, 48, -width / 2, -height / 2, width, height);
                gc.restore();
            }
        }
        //drawHealthBar(gc, drawX, drawY);
    }

    private void drawHealthBar(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.BLACK);
        gc.fillRect(x, y - 15, sizeX, 5);
        gc.setFill(state == PlayerState.HURT ? Color.WHITE : Color.RED);
        gc.fillRect(x, y - 15, (double) sizeX * hp / maxHp, 5);
    }
    public Item getHoldingItem() {
        if (item.isEmpty() || holdItem >= item.size()) return null;
        return item.get(holdItem);
    }
    /**
     * Respawns the player at a given position with full health.
     *
     * @param x respawn X position
     * @param y respawn Y position
     */
    public void respawn(int x, int y){
        positionX = x;
        positionY = y;
        hp = maxHp;
        verticalVelocity = 0;
        state = PlayerState.ASCEND;
        spriteNum = 0;
        spriteCounter = 0;
    }
    public int getHoldItem(){return holdItem;}
    /**
     * Adds an item to the player's inventory.
     *
     * <p>
     * If the item already exists and has available stack space,
     * the amount will be increased instead of adding a new slot.
     * </p>
     *
     * @param newItem item to add
     */
    public void addItem(Item newItem) {
        // 1. ลองหาไอเทมชนิดเดียวกันที่มีอยู่แล้วเพื่อ Stack (รวมจำนวน)
        for (int i = 0; i < item.size(); i++) {
            Item existingItem = item.get(i);

            if (existingItem != null &&
                    existingItem.name.equals(newItem.name) &&
                    existingItem.amount < existingItem.maxStackSize) {

                existingItem.amount++;
                return; // รวมสำเร็จแล้ว ออกจากเมธอดได้เลย
            }
        }

        // 2. ถ้า Stack ไม่ได้ ให้ลองหาช่องว่าง (null) เพื่อวางไอเทมใหม่
        for (int i = 0; i < item.size(); i++) {
            if (item.get(i) == null) {
                item.set(i, newItem);
                return;
            }
        }

        // 3. ถ้าไม่มีช่องว่างเลย และลิสต์ยังไม่เต็ม 9 ช่อง ให้แอดต่อท้าย
        if (item.size() < 9) {
            item.add(newItem);
        } else {
            System.out.println("Inventory Full!");
        }
    }
}
