package EntityClass.Item;

import EntityClass.PlayerClass.PlayerState;
import core.Config;
import core.GamePanel;
import core.InputHandler;

import java.awt.Point;

/**
 * Represents the Fishing Rod item used by the player.
 *
 * <p>The fishing rod is a multifunction tool that allows the player to:</p>
 * <ul>
 *     <li>Cast a fishing hook into water to start the fishing mini-game</li>
 *     <li>Pull objects or monsters using the hook</li>
 *     <li>Perform melee attacks when used at close range</li>
 *     <li>Dash toward the hook using right-click</li>
 * </ul>
 *
 * <p>The rod supports a charge mechanic where holding the left mouse button
 * increases the casting distance of the fishing hook.</p>
 *
 * <p>This class handles player input, hook casting, melee combat,
 * and interaction with the {@link FishingHook} system.</p>
 *
 */
public class FishRod extends Item {

    /** Indicates whether the player is currently charging the fishing cast */
    private boolean isCharging = false;

    /** Timestamp when the charging started */
    private long pressTime;

    /** Time of the last melee attack */
    private long lastMeleeAttackMs = 0;

    /** Time window used for combo attacks */
    private static final long COMBO_WINDOW_MS = 250;
    /**
     * Maximum charge time (milliseconds) used to calculate
     * the maximum casting distance of the fishing hook.
     */
    private static final double MAX_CHARGE_TIME = 1500.0;

    /**
     * Minimum number of tile blocks the hook can travel
     * when the fishing rod is cast with little or no charge.
     */
    private static final int MIN_BLOCK = 2;

    /**
     * Maximum number of tile blocks the hook can travel
     * when the fishing rod is fully charged.
     */
    private static final int MAX_BLOCK = 6;

    /**
     * Creates a new fishing rod item.
     *
     * @param name name of the item
     */
    public FishRod(String name) {
        super(name);
        loadImageOrLog("/tiles/rod.png", "Could not load Fishing Rod texture!");
    }

    /**
     * Handles player interaction when using the fishing rod.
     *
     * <p>This method processes mouse input to determine whether the player
     * is charging a cast, performing a melee attack, pulling the hook,
     * or initiating a dash.</p>
     *
     * @param in input handler containing current player inputs
     * @param gp game panel reference
     */
    @Override
    public void use(InputHandler in, GamePanel gp) {
        long now = System.currentTimeMillis();

        if (gp.hook != null && !gp.hook.minigame.active) {
            if (in.mouseLeft) {
                gp.hook.pullBack(gp);


                in.mouseLeft = false;
                //gp.player.changeState(PlayerState.IDLE);
            }
            if (in.mouseRight || gp.player.state == PlayerState.FISHD) {
                gp.player.changeState(PlayerState.FISHD);
                gp.hook.updateDash(gp);

            }
            return;
        }

        if (in.mouseLeft && gp.hook == null) {
            if (!isCharging) {
                isCharging = true;
                pressTime = now;

            }
            long duration = now - pressTime;

            if (duration > 400 && gp.player.state != PlayerState.FISHD) {
                gp.player.changeState(PlayerState.FISHP);
            }
            return;
        }
        if (isCharging && gp.hook == null) {
            long duration = now - pressTime;
            duration=Math.min(duration,2400);

            if (gp.player.state != PlayerState.FISHP) {
                meleeAttack(gp);
            } else {
                gp.player.changeState(PlayerState.FISH);
                int blocks = getBlocksFromCharge(duration);
                castHook(gp, blocks, duration);
            }

            isCharging = false;
        }
    }


    /**
     * Launches the fishing hook toward the mouse cursor.
     *
     * <p>The hook direction and distance depend on the charge duration
     * and the position of the mouse relative to the player.</p>
     *
     * @param gp game panel reference
     * @param blocks number of tiles the hook can travel
     * @param duration charge duration in milliseconds
     */
    private void castHook(GamePanel gp, int blocks, long duration) {
        Point mouse = gp.getPositionOnMouse();

        int startX = gp.player.getPositionX() + gp.player.getSizeX() / 2;
        int startY = gp.player.getPositionY() + gp.player.getSizeY() / 2;

        double dx = mouse.x - startX;
        double dy = mouse.y - startY;
        double length = Math.sqrt(dx * dx + dy * dy);

        if (length == 0) return;

        double unitX = dx / length;
        double unitY = dy / length;

        double powerMultiplier = 1.0 + (duration / 1200.0);

        double arcBoost = -0.4;

        gp.hook = new FishingHook(
                startX,
                startY,
                unitX * powerMultiplier,
                (unitY * powerMultiplier) + arcBoost,
                blocks * Config.tileSize,
                gp.player,
                gp
        );
    }


    /**
     * Performs a melee attack using the fishing rod.
     *
     * <p>This method creates a small attack hitbox in front of the player
     * and checks collisions with monsters and destructible objects.</p>
     *
     * @param gp game panel reference
     */
    private void meleeAttack(GamePanel gp) {
        long now = System.currentTimeMillis();

        // จัดการ State การโจมตี
        if (gp.player.state == PlayerState.ATTACK1) {
            gp.player.isAttacking = true;
        } else if (gp.player.state != PlayerState.ATTACK2) {
            gp.player.changeState(PlayerState.ATTACK1);
        }
        lastMeleeAttackMs = now;


        int attackWidth = 20;
        int attackHeight = 20;


        int attackX = gp.player.getPositionX();
        int attackY = gp.player.getPositionY();


        if (!gp.player.faceRight) {
            attackX -= attackWidth;
        } else {
            attackX += gp.player.getSizeX();
        }


        javafx.geometry.Rectangle2D attackRect = new javafx.geometry.Rectangle2D(
                attackX, attackY, attackWidth, attackHeight
        );


        for (int i = 0; i < gp.monsters.size(); i++) {
            var m = gp.monsters.get(i);
            if (m != null && m.alive) {
                // สร้าง Bounds ของ Monster
                javafx.geometry.Rectangle2D monsterRect = new javafx.geometry.Rectangle2D(
                        m.getPositionX(), m.getPositionY(), m.getSizeX(), m.getSizeY()
                );

                // เช็คว่าพื้นที่โจมตี ทับกับตัวมอนสเตอร์หรือไม่
                if (attackRect.intersects(monsterRect)) {
                    m.takeDamage(gp.player.getPower(), gp.player, gp);


                }
            }
        }

        //เช็คกับ Destructible Objects ด้วย
        for (var obj : gp.objects) {
            if (obj.alive) {
                if (attackRect.intersects(obj.getPositionX(), obj.getPositionY(), Config.tileSize, Config.tileSize)) {
                    obj.takeDamage(gp.player.getPower(), gp.player, gp);
                }
            }
        }
    }



    /**
     * Calculates the hook casting distance based on charge duration.
     *
     * @param duration time the mouse button was held (milliseconds)
     * @return number of tile blocks the hook can travel
     */
    public int getBlocksFromCharge(long duration) {

        double percent = Math.min(duration / MAX_CHARGE_TIME, 1.0);

        return (int) Math.round(
                MIN_BLOCK + percent * (MAX_BLOCK - MIN_BLOCK)
        );
    }
    /**
     * Checks whether the fishing rod is currently charging.
     *
     * @return true if the player is charging a cast
     */
    public boolean isCharging() {
        return isCharging;
    }
    /**
     * Returns the current charge percentage.
     *
     * <p>The value ranges from 0.0 to 1.0 depending on how long
     * the mouse button has been held.</p>
     *
     * @return charge percentage (0.0 – 1.0)
     */
    public double getChargePercent() {
        if (!isCharging) return 0;

        long now = System.currentTimeMillis();
        double percent = (now - pressTime) / 1500.0;
        return Math.min(percent, 1.0);
    }
}
