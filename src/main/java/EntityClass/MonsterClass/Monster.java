package EntityClass.MonsterClass;

import EntityClass.Entity;
import core.GamePanel;
import EntityClass.PlayerClass.Player;
import Network.NetworkManager;
import core.Config;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Random;

/**
 * Represents a basic monster entity in the game.
 *
 * <p>The {@code Monster} class extends {@link Entity} and provides the base
 * behavior for enemy AI. Monsters can detect nearby players, chase them,
 * or wander randomly when no players are within range.</p>
 *
 * <p>This class serves as the parent class for all monster types such as
 * {@code FishMonster}. It implements common behaviors including:</p>
 *
 * <ul>
 *     <li>Player detection within a configurable range</li>
 *     <li>Basic chasing behavior toward the nearest player</li>
 *     <li>Random wandering movement when no player is detected</li>
 *     <li>Collision detection with the world</li>
 *     <li>Rendering using JavaFX {@link GraphicsContext}</li>
 * </ul>
 *
 * <p>Subclasses may override the {@link #update(GamePanel, NetworkManager)}
 * method to implement more complex behaviors such as jumping, flying,
 * attacking patterns, or special movement physics.</p>
 *
 * @author
 * @version 1.0
 */
public class Monster extends Entity {

    /**
     * Distance within which the monster will start chasing the player.
     */
    private int detectionRange = 300;

    /**
     * Timer used for controlling wandering behavior.
     */
    private int wanderTimer = 0;

    /**
     * Random horizontal movement direction while wandering.
     */
    private int randomDirX = 0;

    /**
     * Random vertical movement direction while wandering.
     */
    private int randomDirY = 0;

    /**
     * Random number generator used for wandering direction changes.
     */
    private Random random = new Random();

    /**
     * Creates a new Monster instance.
     *
     * <p>This constructor initializes the monster's base properties such as
     * position, health, speed, size, and attack power.</p>
     *
     * @param startX initial X position in world coordinates
     * @param startY initial Y position in world coordinates
     * @param startHp initial health points of the monster
     * @param startSpeed movement speed of the monster
     * @param startSizeX width of the monster
     * @param startSizeY height of the monster
     * @param startPower attack power of the monster
     */
    public Monster(int startX, int startY, int startHp, int startSpeed,
                   int startSizeX, int startSizeY, int startPower) {

        super(startX, startY, startHp, startSpeed, startSizeX, startSizeY, startPower);

        this.networkID = "M_" + System.currentTimeMillis();
    }

    /**
     * Updates the monster behavior each frame.
     *
     * <p>This method determines whether the monster should chase the player
     * or wander randomly depending on the distance between them.</p>
     *
     * @param gp the main game panel containing world data
     * @param networkManager the network manager responsible for multiplayer communication
     */
    public void update(GamePanel gp, NetworkManager networkManager) {

        Player player = gp.player;

        double diffX = player.getPositionX() + player.getSizeX() / 2.0
                - this.positionX - this.sizeX / 2.0;

        double diffY = player.getPositionY() + player.getSizeY() / 2.0
                - this.positionY - this.sizeY / 2.0;

        double distance = Math.sqrt(diffX * diffX + diffY * diffY);

        if (distance < detectionRange) {
            chasePlayer(diffX, diffY);
        } else {
            wander();
        }
    }

    /**
     * Moves the monster toward the player.
     *
     * <p>This method calculates the next movement step toward the player and
     * applies it only if the destination does not collide with the environment.</p>
     *
     * @param diffX horizontal distance to the player
     * @param diffY vertical distance to the player
     */
    private void chasePlayer(double diffX, double diffY) {

        int nextX = positionX;
        int nextY = positionY;

        if (diffX > 0.0) nextX += speed;
        if (diffX < 0.0) nextX -= speed;

        if (diffY > 0.0) nextY += speed;
        if (diffY < 0.0) nextY -= speed;

        if (!isColliding(nextX, nextY, true)) {
            positionX = nextX;
            positionY = nextY;
        }
    }

    /**
     * Performs random wandering movement when no player is nearby.
     *
     * <p>The monster periodically chooses a random direction and moves
     * for a short period before selecting a new direction.</p>
     */
    private void wander() {

        wanderTimer++;

        if (wanderTimer >= 120) {
            randomDirX = random.nextInt(3) - 1;
            randomDirY = random.nextInt(3) - 1;
        }

        if (wanderTimer >= 240) {
            wanderTimer = 0;
        }

        if (wanderTimer < 120) {

            int nextX = positionX + randomDirX * speed;
            int nextY = positionY + randomDirY * speed;

            if (!isColliding(nextX, nextY, true)) {
                positionX = nextX;
                positionY = nextY;
            }
        }
    }

    /**
     * Renders the monster on the screen.
     *
     * <p>This implementation draws a simple rectangular representation of
     * the monster along with a health bar above it.</p>
     *
     * <p>Subclasses may override this method to provide custom graphics
     * such as animated sprites or special effects.</p>
     *
     * @param gc JavaFX graphics context used for drawing
     * @param player reference to the player for camera calculations
     */
    public void draw(GraphicsContext gc, Player player) {

        int screenX = this.positionX;
        int screenY = this.positionY;

        gc.setFill(Color.RED);
        gc.fillRect(screenX, screenY, sizeX, sizeY);

        gc.setFill(Color.BLACK);
        gc.fillRect(screenX, screenY - 10, sizeX, 5);

        gc.setFill(Color.LIME);
        gc.fillRect(screenX, screenY - 10,
                (double) sizeX * hp / maxHp, 5);
    }
}