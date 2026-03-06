package EntityClass.MonsterClass;

import EntityClass.Entity;
import EntityClass.PlayerClass.PlayerState;
import core.GamePanel;
import EntityClass.PlayerClass.Player;
import Network.NetworkManager;
import core.Config;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;



/**
 * Represents a fish-type monster enemy in the game.
 *
 * <p>The {@code FishMonster} is an aquatic monster that primarily lives in water
 * but can perform jumping attacks to reach nearby players. It uses physics-based
 * movement including gravity, vertical velocity, and directional boosts to create
 * dynamic movement behavior.</p>
 *
 * <p>This monster includes several behaviors:</p>
 * <ul>
 *     <li>Swimming movement when inside water</li>
 *     <li>Jump attacks toward the nearest player</li>
 *     <li>Physics simulation including gravity and velocity</li>
 *     <li>Collision detection with tiles and obstacles</li>
 *     <li>Network synchronization for multiplayer gameplay</li>
 * </ul>
 *
 * <p>When jumping, the monster can destroy nearby destructible objects
 * and damage players if they collide with its attack area.</p>
 *
 * <p>The monster also includes simple animation effects such as body
 * rotation and squash/stretch deformation during movement.</p>
 *
 * @author
 * @version 1.0
 */
public class FishMonster extends Monster {

    /**
     * Current vertical velocity used for jump and fall physics.
     */
    private double verticalVelocity = 0;

    /**
     * Gravity constant applied each frame when the monster is airborne.
     */
    private final double GRAVITY = 0.05;

    /**
     * Initial jump force applied when performing a jump attack.
     */
    private final double JUMP_FORCE = -6.0;

    /**
     * Horizontal boost multiplier applied during jump attacks.
     */
    private final double HORIZONTAL_BOOST = 3;

    /**
     * Direction used when swimming horizontally.
     */
    private int swim = 1;

    /**
     * Visual rotation used for rendering the fish orientation.
     */
    private double visualRotation = 0;

    /**
     * Squash and stretch animation amount for landing effects.
     */
    private double squashAmount = 1.0;

    /**
     * Cooldown between monster attacks.
     */
    private int attackCooldown = 0;

    /**
     * Indicates whether the monster is currently jumping.
     */
    private boolean isJumping = false;

    /**
     * Cooldown before the monster can perform another jump.
     */
    private int jumpCooldown = 3;

    /**
     * Current horizontal direction during a jump.
     */
    private int currentDirX = 0;

    /**
     * Counter used for limiting network packet transmissions.
     */
    private int transmitCounter = 0;

    /**
     * Image used for rendering the fish monster.
     */
    private Image fish;

    /**
     * Creates a new FishMonster instance.
     *
     * @param startX initial X position
     * @param startY initial Y position
     * @param startHp initial health points
     * @param startSpeed movement speed
     * @param startSizeX width of the monster
     * @param startSizeY height of the monster
     * @param startPower attack power
     */
    public FishMonster(int startX, int startY, int startHp, int startSpeed,
                       int startSizeX, int startSizeY, int startPower) {
        super(startX, startY, startHp, startSpeed, startSizeX, startSizeY, startPower);
        fish = loadImage("/sprites/Enemy/Plasom/Plasom-Atk.png");
    }

    /**
     * Loads an image resource from the given path.
     *
     * @param path resource path to the image
     * @return loaded Image instance
     */
    private Image loadImage(String path) {
        return new Image(getClass().getResourceAsStream(path));
    }

    /**
     * Updates the monster logic each frame.
     *
     * <p>This method controls AI behavior, movement, jump attacks,
     * physics simulation, and network synchronization.</p>
     *
     * @param gp game panel reference
     * @param networkManager network manager used for multiplayer updates
     */
    @Override
    public void update(GamePanel gp, NetworkManager networkManager) {

        Player player = gp.player;

        double minDistance = getDistanceTo(player);

        for (Player other : gp.otherPlayers.values()) {
            double dist = getDistanceTo(other);
            if (dist < minDistance) {
                minDistance = dist;
                player = other;
            }
        }

        if (attackCooldown > 0) attackCooldown--;

        if (gp.isHost) {

            double diffX = player.getPositionX() + player.getSizeX() / 2 - (this.positionX + this.sizeX / 2);
            double diffY = player.getPositionY() + player.getSizeY() / 2 - (this.positionY + this.sizeY / 2);
            double distance = Math.sqrt(diffX * diffX + diffY * diffY);

            boolean onGround = isColliding(positionX, positionY + 1, false);

            if (distance < 400 && jumpCooldown <= 0 &&
                    inWater(positionX, positionY + sizeY) &&
                    !hasObstacleInJumpPath(player, gp)) {

                isJumping = true;
                verticalVelocity = JUMP_FORCE;
                currentDirX = (diffX > 0) ? 1 : -1;
                swim = currentDirX;
                jumpCooldown = 90;

            } else {

                if (onGround || inWater(positionX, positionY + 5)) {

                    if (isColliding(positionX + swim, positionY, false)) {
                        swim *= -1;
                        positionX += swim;
                    }

                    int move = swim * speed;

                    if (inWater(positionX, positionY + 5))
                        move *= 4;

                    positionX += move;
                }
            }

            if (jumpCooldown > 0) jumpCooldown--;

            transmitCounter++;

            if (transmitCounter >= 2) {
                String packet = "M_move:" + networkID + ":" + positionX + ":" +
                        positionY + ":" + verticalVelocity + ":" +
                        swim + ":" + isJumping;

                networkManager.sendData(packet);
                transmitCounter = 0;
            }
        }

        applyFishPhysics(gp);
    }

    /**
     * Simulates the predicted jump path to check if an obstacle blocks the path.
     *
     * @param player target player
     * @param gp game panel reference
     * @return true if an obstacle blocks the jump path
     */
    private boolean hasObstacleInJumpPath(Player player, GamePanel gp) {

        double simX = this.positionX;
        double simY = this.positionY;
        double simVeloY = JUMP_FORCE;

        double diffX = (player.getPositionX() - this.positionX);
        int dirX = (diffX > 0) ? 1 : -1;

        double simSpeedX = speed * 5;

        for (int i = 0; i < 60; i++) {

            simX += (dirX * simSpeedX);
            simVeloY += GRAVITY;
            simY += simVeloY;

            if (isColliding((int) simX, (int) simY, false)) {
                return true;
            }

            if (simY > this.positionY + Config.tileSize) break;
        }

        return false;
    }

    /**
     * Applies physics calculations such as gravity, buoyancy,
     * and movement during jumps.
     *
     * @param gp game panel reference
     */
    private void applyFishPhysics(GamePanel gp) {

        if (inWater(positionX, positionY - 5)) {

            verticalVelocity *= 0.85;

            if (!isJumping || verticalVelocity > 0) {

                verticalVelocity -= 0.2;

                if (verticalVelocity < -1.0)
                    verticalVelocity = -1.0;
            }

        } else {

            verticalVelocity += GRAVITY;
        }

        if (isJumping) {

            int nextX = positionX + (int) (currentDirX * speed * HORIZONTAL_BOOST);

            destroyEverythingItTouches(gp);

            if (!isColliding(nextX, positionY, false)) {
                positionX = nextX;
            } else {
                currentDirX = 0;
            }
        }

        int moveY = (int) Math.abs(verticalVelocity);
        int directionY = (verticalVelocity > 0) ? 1 : -1;

        for (int i = 0; i < moveY; i++) {

            if (isJumping)
                destroyEverythingItTouches(gp);

            if (!isColliding(positionX, positionY + directionY, false)) {

                positionY += directionY;

            } else {

                if (verticalVelocity > 0) {

                    if (isJumping) {
                        squashAmount = 0.5;
                        isJumping = false;
                    }
                }

                verticalVelocity = 0;
                break;
            }
        }

        squashAmount += (1.0 - squashAmount) * 0.1;
    }

    /**
     * Damages all objects and players inside the monster's
     * destruction zone during a jump attack.
     *
     * @param gp game panel reference
     */
    private void destroyEverythingItTouches(GamePanel gp) {

        int margin = 10;

        javafx.geometry.Rectangle2D destructionZone =
                new javafx.geometry.Rectangle2D(
                        positionX - margin,
                        positionY - margin,
                        sizeX + (margin * 2),
                        sizeY + (margin * 2)
                );

        for (var obj : gp.objects) {

            if (obj.alive) {

                javafx.geometry.Rectangle2D objRect =
                        new javafx.geometry.Rectangle2D(
                                obj.getPositionX(),
                                obj.getPositionY(),
                                Config.tileSize,
                                Config.tileSize
                        );

                if (destructionZone.intersects(objRect)) {

                    obj.takeDamage(999, null, gp);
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

            if (attackCooldown <= 0) {

                player.takeDamage(this.power, this, gp);
                attackCooldown = 30;
            }
        }
    }

    /**
     * Checks whether the monster is currently inside water.
     *
     * @return true if the monster is in water
     */
    private boolean inWater() {
        return Config.isWaterTile(
                positionX / Config.tileSize,
                positionY / Config.tileSize
        );
    }

    /**
     * Checks whether a specific coordinate is inside water.
     *
     * @param x world X position
     * @param y world Y position
     * @return true if the coordinate is water
     */
    private boolean inWater(int x, int y) {
        return Config.isWaterTile(
                x / Config.tileSize,
                y / Config.tileSize
        );
    }

    /**
     * Renders the fish monster using JavaFX graphics.
     *
     * <p>This includes rotation, squash/stretch animation,
     * and simple eye rendering.</p>
     *
     * @param gc graphics context
     * @param player player reference for camera calculations
     */
    @Override
    public void draw(GraphicsContext gc, Player player) {

        double screenX = this.positionX;
        double screenY = this.positionY;

        if (screenX + sizeX > -100 && screenX < Config.sizeWindowX + 100) {

            double targetRotation = 0;

            if (isJumping || !inWater()) {

                targetRotation = Math.atan2(
                        verticalVelocity,
                        swim * speed * HORIZONTAL_BOOST
                );
            }

            visualRotation += (targetRotation - visualRotation) * 0.2;

            double stretchX = 1.0 / squashAmount;
            double stretchY = squashAmount;

            if (isJumping && Math.abs(verticalVelocity) > 1) {

                stretchX = 1.15;
                stretchY = 0.85;
            }

            double finalWidth = sizeX * stretchX;
            double finalHeight = sizeY * stretchY;

            gc.save();

            gc.translate(screenX + sizeX / 2.0, screenY + sizeY / 2.0);

            gc.rotate(Math.toDegrees(visualRotation));

            gc.setFill(Color.DARKORANGE);

            gc.fillRoundRect(
                    -finalWidth / 2.0,
                    -finalHeight / 2.0,
                    finalWidth,
                    finalHeight,
                    15,
                    15
            );

            gc.setFill(Color.WHITE);

            double eyeX = (swim >= 0)
                    ? (finalWidth / 2.0) - 15
                    : (-finalWidth / 2.0) + 5;

            double eyeY = -finalHeight / 4.0;

            gc.fillOval(eyeX, eyeY, 10, 10);

            gc.setFill(Color.BLACK);

            double pupilX = (swim >= 0)
                    ? eyeX + 4
                    : eyeX + 2;

            gc.fillOval(pupilX, eyeY + 2, 4, 4);

            gc.restore();

            double hbScreenX = this.getPositionX();
            double hbScreenY = this.getPositionY();

            gc.setStroke(Color.LIME);
            gc.setLineWidth(2);

            gc.strokeRect(
                    hbScreenX,
                    hbScreenY,
                    this.getSizeX(),
                    this.getSizeY()
            );
        }
    }

    /**
     * Updates monster position and physics based on
     * network data received from the server.
     *
     * @param netX network X position
     * @param netY network Y position
     * @param netVeloY vertical velocity
     * @param netSwim swim direction
     * @param netJumping jump state
     */
    public void updateFromNetwork(
            int netX,
            int netY,
            double netVeloY,
            int netSwim,
            boolean netJumping
    ) {

        this.positionX = netX;
        this.positionY = netY;
        this.verticalVelocity = netVeloY;
        this.swim = netSwim;
        this.isJumping = netJumping;
    }

    /**
     * Calculates the distance between the monster and a player.
     *
     * @param p player reference
     * @return distance between monster and player
     */
    private double getDistanceTo(Player p) {

        double dx =
                (p.getPositionX() + p.getSizeX() / 2)
                        - (this.positionX + this.sizeX / 2);

        double dy =
                (p.getPositionY() + p.getSizeY() / 2)
                        - (this.positionY + this.sizeY / 2);

        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Applies damage to the monster.
     *
     * @param damage damage amount
     * @param att attacking entity
     * @param gp game panel reference
     */
    @Override
    public void takeDamage(int damage, Entity att, GamePanel gp) {

        hp -= damage;

        if (hp <= 0) {
            hp = 0;
            alive = false;
        }
    }
}