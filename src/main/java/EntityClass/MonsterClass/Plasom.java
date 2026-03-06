package EntityClass.MonsterClass;

import EntityClass.Entity;
import EntityClass.PlayerClass.Player;
import Network.NetworkManager;
import core.Config;
import core.GamePanel;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.paint.Color;

/**
 * The {@code Plasom} class represents a boss-like aquatic monster.
 *
 * <p>This monster extends the {@link Monster} base class and provides
 * complex behavior including:</p>
 *
 * <ul>
 *     <li>Jump-based attacks</li>
 *     <li>Block destruction while attacking</li>
 *     <li>Physics-based movement (water and air)</li>
 *     <li>State-based animation system</li>
 *     <li>Player damage interactions</li>
 * </ul>
 *
 * <p>The monster uses a state machine to control behavior and animations.</p>
 *
 * <p>State values:</p>
 * <ul>
 *     <li>0 - Idle</li>
 *     <li>1 - Walk</li>
 *     <li>2 - Dash</li>
 *     <li>3 - Attack</li>
 *     <li>4 - Heavy attack</li>
 *     <li>5 - Crunch</li>
 *     <li>6 - Confuse</li>
 *     <li>7 - Pull</li>
 *     <li>8 - Pulled</li>
 *     <li>9 - Death</li>
 * </ul>
 */
public class Plasom extends Monster {

    /** Sprite sheets for animation states */
    private Image idle, walk, dash, atk, atkp, crunch, confuse, pull, pulled, death;

    /** Current animation state */
    private int state;

    /** Sprite animation counters */
    private int spriteCounter, spriteNum, totalFrames;

    /** Currently active sprite sheet */
    Image currentSheet;

    /** Vertical velocity used for jump physics */
    private double verticalVelocity = 0;

    /** Gravity applied when the monster is airborne */
    private final double GRAVITY = 0.05;

    /** Initial force applied when jumping */
    private final double JUMP_FORCE = -5.0;

    /** Horizontal boost multiplier during jump movement */
    private final double HORIZONTAL_BOOST = 2;

    /** Horizontal swimming direction */
    private int swim = 1;

    /** Visual rotation applied to the sprite while jumping */
    private double visualRotation = 0;

    /** Indicates whether the monster is currently jumping */
    private boolean isJumping = false;

    /** Direction used during jump movement */
    private int currentDirX = 0;

    /** Number of jumps performed in sequence */
    private int totalJump = 0;

    /** Reference to the main game panel */
    GamePanel gp;

    /** Walk cooldown counter */
    private int cdWalk = 0;

    /** Jump scaling factor based on distance to player */
    private double jumpscale;

    /** Block destruction cooldown counter */
    private int cdDestroy;

    /** Distance from the monster to the player */
    double distance;

    /** Whether the monster is temporarily invincible */
    private boolean invincible = false;

    /** Counter for invincibility frames */
    private int invincibilityCounter = 0;

    /** Duration of invincibility frames */
    private final int INVINCIBILITY_TIME = 30;

    /**
     * Constructs a new Plasom monster.
     *
     * @param startX initial X position
     * @param startY initial Y position
     * @param gp reference to the {@link GamePanel}
     */
    public Plasom(int startX, int startY, GamePanel gp) {

        super(startX, startY,
                (gp != null && gp.waveManager != null) ? 200 + (gp.waveManager.getCurrentStage() - 1) * 10 : 200,
                1,
                112,
                48,
                (gp != null && gp.waveManager != null) ? 5 + (gp.waveManager.getCurrentStage()/2 - 1) : 5);

        this.gp = gp; // เก็บค่า gp ไว้ใช้งาน (อาจเป็น null ในตอน Test)

        // ป้องกัน loadSprites() พัง เพราะใน Test มักจะไม่มีไฟล์รูปภาพ
        if (gp != null) {
            loadSprites();
        }
    }

    /**
     * Loads all sprite sheets used for the Plasom animations.
     */
    protected void loadSprites() {
        try {
            idle = loadImage("/sprites/Enemy/Plasom/Plasom-Idle.png");
            walk = loadImage("/sprites/Enemy/Plasom/Plasom-Walk.png");
            dash = loadImage("/sprites/Enemy/Plasom/Plasom-Dash.png");
            atk = loadImage("/sprites/Enemy/Plasom/Plasom-Atk.png");
            atkp = loadImage("/sprites/Enemy/Plasom/Plasom-AtkP.png");
            crunch = loadImage("/sprites/Enemy/Plasom/Plasom-Crunch.png");
            confuse = loadImage("/sprites/Enemy/Plasom/Plasom-Confuse.png");
            pull = loadImage("/sprites/Enemy/Plasom/Plasom-Pull.png");
            pulled = loadImage("/sprites/Enemy/Plasom/Plasom-Pulled.png");
            death = loadImage("/sprites/Enemy/Plasom/Plasom-Death.png");
        } catch (Exception e) {
            System.out.println("cantloadpasom");
        }
    }

    /**
     * Loads an image resource from the classpath.
     *
     * @param path resource path of the image
     * @return loaded {@link Image}
     */
    private Image loadImage(String path) {
        return new Image(getClass().getResourceAsStream(path));
    }

    /**
     * Updates the monster logic each frame.
     *
     * @param gp game panel
     * @param networkManager network manager used for multiplayer
     */
    @Override
    public void update(GamePanel gp, NetworkManager networkManager) {

        updateAnimation();

        if (invincible) {
            invincibilityCounter++;
            if (invincibilityCounter > INVINCIBILITY_TIME) {
                invincible = false;
            }
        }

        if (state == 9) return;

        applyFishPhysics(gp);

        cdDestroy++;

        if (positionX < 0) positionX = 0;

        Player player = gp.player;

        if (gp.isHost) {

            double diffX = player.getPositionX() + player.getSizeX() / 2
                    - (this.positionX + this.sizeX / 2);

            double diffY = player.getPositionY() + player.getSizeY() / 2
                    - (this.positionY + this.sizeY / 2);

            distance = Math.sqrt(diffX * diffX + diffY * diffY);

            boolean onGround = isColliding(positionX, positionY + 1, false)
                    || inWater(positionX, positionY + sizeY);

            if(inWater(positionX, positionY + 5)) isJumping=false;

            if (distance < 400 && onGround && !hasObstacleInJumpPath(player, gp)) {

                if (isJumping) return;

                jumpscale = 400 / distance;

                if (totalJump < 2) {
                    changeState(2);
                    totalJump++;
                } else {
                    changeState(4);
                }
            } else {

                //isJumping = false;
                roamWhenFar();
            }
        }
    }

    /**
     * Causes the monster to roam when the player is far away.
     * FIX 4: ว่ายไม่ติด — ใช้ loop ย้ายทีละ pixel พร้อม flip direction ทันที ไม่หยุดกลางทาง
     */
    private void roamWhenFar() {

        if (isJumping) return;

        int move = speed;

        if (inWater(positionX, positionY + 5)) move *= 4;

        for (int i = 0; i < move; i++) {

            int nextX = positionX + swim;

            if (!isColliding(nextX, positionY, false)) {
                positionX = nextX;
            } else {
                // FIX 4: flip ทันทีแล้วลองขยับ 1 step ใหม่เลย ไม่ break กลางทาง
                swim *= -1;
                int retryX = positionX + swim;
                if (!isColliding(retryX, positionY, false)) {
                    positionX = retryX;
                }
                // ไม่ break — วนต่อไปในทิศใหม่
            }
        }

        changeState(0);
    }

    /**
     * Simulates the jump trajectory to determine if an obstacle blocks the path.
     *
     * @param player target player
     * @param gp game panel
     * @return true if an obstacle is detected
     */
    private boolean hasObstacleInJumpPath(Player player, GamePanel gp) {

        double scale = 600 / distance;

        double clampedScale = Math.max(0.5, Math.min(2.0, scale));

        // FIX 1: ใช้ JUMP_FORCE ใหม่ (-8.0) ในการ simulate ด้วย
        double simVeloY = JUMP_FORCE / clampedScale;

        double simX = this.positionX;

        double simY = this.positionY;

        double diffX = (player.getPositionX() - this.positionX);

        int dirX = (diffX > 0) ? 1 : -1;

        double simSpeedX = speed * HORIZONTAL_BOOST;

        for (int i = 0; i < 90; i++) {

            simX += (dirX * simSpeedX);

            simVeloY += GRAVITY;

            simY += simVeloY;

            if (isColliding((int) simX, (int) simY, false)) {
                return true;
            }

            double distToPlayer = Math.abs(simX - player.getPositionX());

            if (distToPlayer < Config.tileSize) break;
        }

        return false;
    }

    /**
     * Applies water and air physics to the monster.
     *
     * @param gp game panel
     */
    private void applyFishPhysics(GamePanel gp) {

        if (inWater(positionX, positionY + 5)) {

            verticalVelocity *= 0.85;

            if (!isJumping || verticalVelocity > 0) {

                verticalVelocity -= 0.2;

                if (verticalVelocity < -1.0) verticalVelocity = -1.0;
            }

        } else {

            verticalVelocity += GRAVITY;
        }

        if (isJumping) {

            if(state==3||state==5||state==2) destroyEverythingItTouches(gp);

            int nextX = positionX + (int) (currentDirX * speed * HORIZONTAL_BOOST);

            if (!isColliding(nextX, positionY, false)) {

                positionX = nextX;

            } else {

                if (state == 3 || state == 5) {

                    changeState(5);

                } else {

                    changeState(0);

                    swim *= -1;
                }
            }
        }

        int moveY = (int) Math.abs(verticalVelocity);

        int directionY = (verticalVelocity > 0) ? 1 : -1;

        for (int i = 0; i < moveY; i++) {


            if (!isColliding(positionX, positionY + directionY, false)) {

                positionY += directionY;

            } else {

                if (state == 3 || state == 5) {

                    verticalVelocity = 0;

                    break;
                }

                if (verticalVelocity > 0 && isJumping) {

                    isJumping = false;

                    changeState(0);
                }

                verticalVelocity = 0;

                break;
            }
        }
    }

    /**
     * Damages nearby blocks and players during attack states.
     * FIX 3: ลบ guard condition ออก — ให้ทำงานตลอดเมื่อ isJumping
     *
     * @param gp game panel
     */
    private void destroyEverythingItTouches(GamePanel gp) {

        // FIX 3: ไม่เช็ค state อีกต่อไป เปิด hitbox ตลอดที่ jumping
        // (caller คือ applyFishPhysics ซึ่งเช็ค isJumping แล้ว)

        cdDestroy = 0;

        int margin = 5;

        javafx.geometry.Rectangle2D destructionZone =
                new javafx.geometry.Rectangle2D(
                        positionX - margin,
                        positionY - margin,
                        sizeX + margin * 2,
                        sizeY + margin * 2
                );

        for (var obj : gp.objects) {

            if (obj.alive) {

                if (destructionZone.intersects(
                        obj.getPositionX(),
                        obj.getPositionY(),
                        Config.tileSize,
                        Config.tileSize)) {

                    if (state != 5)
                        obj.takeDamage(power, this, gp);
                    else
                        obj.takeDamage(power * 2, this, gp);
                }
            }
        }

        Player player = gp.player;

        javafx.geometry.Rectangle2D playerRect =
                new javafx.geometry.Rectangle2D(
                        player.getPositionX(),
                        player.getPositionY(),
                        player.getSizeX(),
                        player.getSizeY()
                );

        if (destructionZone.intersects(playerRect)) {

            if (state == 3)
                player.takeDamage(this.power * 2, this, gp);
            else
                player.takeDamage(this.power, this, gp);

            changeState(1);
        }
    }

    /**
     * Updates animation states and transitions.
     */
    public void updateAnimation() {

        updateSpriteFrame();

        if (state == 1) {

            cdWalk++;

            if (cdWalk >= 200) {

                changeState(0);

                cdWalk = 0;
            }

            return;
        }

        if (state == 4 || state == 6 || state == 9) return;

        if (!isJumping && state != 3 && state != 5 && state != 2) {

            changeState(0);
        }
    }

    /**
     * Updates the sprite frame animation.
     */
    private void updateSpriteFrame() {

        setSheetByState();

        spriteCounter++;

        int animSpeed = getAnimSpeed();

        if (spriteCounter > animSpeed) {

            spriteNum++;

            if (spriteNum >= totalFrames) {

                handleAnimationEnd();
            }

            spriteCounter = 0;
        }
    }

    /**
     * Handles actions when an animation finishes.
     * FIX 5: เพิ่ม case 3 (atk) → ต่อด้วย crunch (state 5)
     */
    private void handleAnimationEnd() {

        spriteNum = 0;

        switch (state) {

            // atk (3) ไม่ต้องทำอะไร — crunch จะ trigger เองเมื่อชนสิ่งกีดขวางใน applyFishPhysics

            case 4, 5 -> {
                changeState(3);
                totalJump = 0;
            }

            case 9 -> {
                alive = false;
            }
        }
    }

    /**
     * Changes the monster state.
     *
     * @param next next state id
     */
    public void changeState(int next) {

        if (state != next) {

            state = next;

            spriteNum = 0;

            spriteCounter = 0;

            if ((state == 2 || state == 3) && !isJumping) {

                startJumpPhysics();
            }
        }
    }

    /**
     * Returns animation speed depending on the state.
     * FIX 2: AtkP (state 4) เปลี่ยนเป็น 60 frames (~1 วินาทีที่ 60fps)
     *
     * @return animation frame delay
     */
    private int getAnimSpeed() {

        return switch (state) {

            // FIX 2: เปลี่ยนจาก 300 → 60 (1 วินาที)
            case 4 -> 60;

            case 5 -> 2;

            case 9 -> 100;

            default -> 10;
        };
    }

    /**
     * Checks if the monster is currently inside water.
     *
     * @param x world x position
     * @param y world y position
     * @return true if the tile is water
     */
    private boolean inWater(int x, int y) {

        return Config.isWaterTile(x / Config.tileSize, y / Config.tileSize);
    }

    /**
     * Selects the sprite sheet according to the current state.
     */
    private void setSheetByState() {

        switch (state) {

            case 0 -> {
                currentSheet = idle;
                totalFrames = 2;
            }

            case 1 -> {
                currentSheet = walk;
                totalFrames = 4;
            }

            case 2 -> {
                currentSheet = dash;
                totalFrames = 1;
            }

            case 3 -> {
                currentSheet = atk;
                totalFrames = 1;
            }

            case 4 -> {
                currentSheet = atkp;
                totalFrames = 1;
            }

            case 5 -> {
                currentSheet = crunch;
                totalFrames = 4;
            }

            case 6 -> {
                currentSheet = confuse;
                totalFrames = 4;
            }

            case 7 -> {
                currentSheet = pull;
                totalFrames = 4;
            }

            case 8 -> {
                currentSheet = pulled;
                totalFrames = 4;
            }

            case 9 -> {
                currentSheet = death;
                totalFrames = 3;
            }
        }
    }

    /**
     * Draws the monster on screen.
     *
     * @param gc graphics context
     * @param player player reference
     */
    @Override
    public void draw(GraphicsContext gc, Player player) {


        double frameWidth = 176;

        double frameHeight = 112;

        gc.save();

        gc.translate(positionX + sizeX / 2.0, positionY + sizeY / 2.0);

        if (swim < 0) gc.scale(-1, 1);

        gc.rotate(Math.toDegrees(visualRotation));

        if (invincible && invincibilityCounter % 5 < 5) {
            ColorInput whiteFill = new ColorInput(
                    -frameWidth / 2.0,
                    -frameHeight / 2.0,
                    frameWidth,
                    frameHeight,
                    Color.WHITE
            );

            Blend hitFlash = new Blend(
                    BlendMode.SRC_ATOP,
                    null,
                    whiteFill
            );

            gc.save();
            gc.setEffect(hitFlash);
            gc.drawImage(currentSheet,
                    spriteNum * frameWidth, 0, frameWidth, frameHeight,
                    -frameWidth / 2.0, -frameHeight / 2.0, frameWidth, frameHeight);
            gc.restore();
        }
        else {

            gc.drawImage(currentSheet,
                    spriteNum * frameWidth, 0, frameWidth, frameHeight,
                    -frameWidth / 2.0, -frameHeight / 2.0, frameWidth, frameHeight);
        }

        gc.restore();
    }

    /**
     * Initializes jump physics.
     */
    private void startJumpPhysics() {

        isJumping = true;

        double clampedScale = Math.max(0.5, Math.min(2.0, jumpscale));

        verticalVelocity = JUMP_FORCE / clampedScale;

        currentDirX = (gp.player.getPositionX() > getPositionX()) ? 1 : -1;

        swim = currentDirX;

        spriteCounter = 0;
    }

    /**
     * Applies damage to the monster.
     *
     * @param damage damage value
     * @param att attacking entity
     * @param gp game panel
     */
    @Override
    public void takeDamage(int damage, Entity att, GamePanel gp) {

        if (invincible || hp <= 0) return;

        hp -= damage;

        System.out.println("Hp " + hp);

        invincible = true;

        invincibilityCounter = 0;

        if (hp <= 0 && state != 9) {

            hp = 0;

            verticalVelocity = 0;

            changeState(9);

            gp.player.setHp(gp.player.getHp() + gp.player.getMaxHp()/2);
        }
    }
}