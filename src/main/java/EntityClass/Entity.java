package EntityClass;

import EntityClass.DestructibleObject.DestructibleObject;
import core.Config;
import core.GamePanel;

import java.awt.*;

import static core.Config.mapTileNum;

/**
 * Base class for every entity in the game.
 *
 * <p>
 * The {@code Entity} class represents any interactive object that exists
 * in the world such as players, monsters, and other damageable objects.
 * It provides common properties and behaviours including:
 * </p>
 *
 * <ul>
 *     <li>Position handling</li>
 *     <li>Health system</li>
 *     <li>Movement and collision detection</li>
 *     <li>Network damage synchronization</li>
 *     <li>Hitbox utilities</li>
 * </ul>
 *
 * <p>
 * Many classes in the game inherit from this class, including
 * {@code Player}, {@code Monster}, and other combat-related entities.
 * </p>
 *
 * @author
 * @version 1.0
 */
public class Entity {

    /** X position in world coordinates */
    protected int positionX;

    /** Y position in world coordinates */
    protected int positionY;

    /** Current health points */
    protected int hp;

    /** Movement speed */
    protected int speed;

    /** Width of the entity */
    protected int sizeX = 40;

    /** Height of the entity */
    protected int sizeY = 40;

    /** Attack power */
    protected int power = 1;

    /** Maximum health points */
    protected int maxHp;

    /** Indicates whether the entity is alive */
    public boolean alive = true;

    /** Local identifier */
    public String id;

    /** Entity type identifier */
    public int type;

    /** Network identifier used for multiplayer synchronization */
    public String networkID;

    /**
     * Creates a new entity with the specified parameters.
     *
     * @param startX initial X position
     * @param startY initial Y position
     * @param startHp initial health
     * @param startSpeed movement speed
     * @param startSizeX entity width
     * @param startSizeY entity height
     * @param startPower attack power
     */
    public Entity(int startX, int startY, int startHp, int startSpeed,
                  int startSizeX, int startSizeY, int startPower) {

        setPositionX(startX);
        setPositionY(startY);
        setMaxHp(startHp);
        setHp(startHp);
        setSpeed(startSpeed);
        setSizeX(startSizeX);
        setSizeY(startSizeY);
        setPower(startPower);
    }

    /**
     * Sends a damage packet through the network system.
     *
     * <p>
     * This method does not directly apply damage locally.
     * Instead it sends a message to the server so that the
     * authoritative game state can process the damage.
     * </p>
     *
     * @param damage amount of damage
     * @param att attacking entity
     * @param gp game panel reference
     */
    public void takeDamage(int damage, Entity att, GamePanel gp) {
        if (gp != null && gp.networkManager != null) {
            gp.networkManager.sendData("M_DAMAGE:" + networkID + ":" + damage);
        }

        // 2. อย่าลืมลด HP และเช็คสถานะการตาย (Logic หลักของ Monster)
        this.hp -= damage;
        if (this.hp <= 0) {
            this.hp = 0;
            this.alive = false;
        }
    }

    /**
     * Applies damage to this entity when received from the network.
     *
     * @param entityID network ID of the entity
     * @param damage damage amount
     */
    public void applyDamageToEntity(String entityID, int damage) {
        if (entityID.equals(networkID)) {
            hp -= damage;
            System.out.println("hp=" + hp);
            if (hp <= 0) {
                hp = 0;
                alive = false;
            }
        }
    }

    /**
     * Checks collision against solid tiles.
     *
     * @param nextX next X position
     * @param nextY next Y position
     * @param avoidWater whether water should be treated as a solid tile
     * @return true if collision occurs
     */
    public boolean isColliding(int nextX, int nextY, boolean avoidWater) {
        for (int i = 0; i <= sizeX; i += Config.tileSize) {
            for (int j = 0; j <= sizeY; j += Config.tileSize) {
                if (checkSolid(nextX + i, nextY + j, avoidWater)) return true;
            }
            if (checkSolid(nextX + i, nextY + sizeY, avoidWater)) return true;
        }
        for (int j = 0; j <= sizeY; j += Config.tileSize) {
            if (checkSolid(nextX + sizeX, nextY + j, avoidWater)) return true;
        }
        return checkSolid(nextX + sizeX, nextY + sizeY, avoidWater);
    }

    /**
     * Checks whether a specific coordinate collides with a solid tile.
     *
     * @param x world X coordinate
     * @param y world Y coordinate
     * @param avoidWater whether water should count as solid
     * @return true if the tile is solid
     */
    private boolean checkSolid(int x, int y, boolean avoidWater) {
        int col = x / Config.tileSize;
        int row = y / Config.tileSize;

        if (col > 0 && col < Config.mapTileNum.length && row >= 0 && row < Config.mapTileNum[0].length) {
            int tileID = Config.mapTileNum[col][row];

            if (tileID != 0 && tileID != Config.WATER_TILE_ID) return true;

            if (avoidWater && tileID == Config.WATER_TILE_ID) return true;

            return false;
        }
        return true;
    }

    /**
     * Checks collision against destructible objects in the map.
     *
     * @param nextX next X position
     * @param nextY next Y position
     * @param gp game panel reference
     * @param fun flag used for special collision behavior
     * @return true if collision occurs
     */
    public boolean isCollidingWithAnyObject(int nextX, int nextY, GamePanel gp, Boolean fun) {

        Rectangle nextPlayerRect = new Rectangle(nextX, nextY + sizeY - 10, sizeX, 10);

        for (DestructibleObject obj : gp.objects) {

            if (!obj.alive) continue;

            if (!(obj.block.isLadder) && !fun) continue;

            if ((obj.block.isWallLayer)) continue;

            Rectangle objRect = new Rectangle(obj.getPositionX(), obj.getPositionY(), Config.tileSize, Config.tileSize);

            if (nextPlayerRect.intersects(objRect)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Finds the nearest empty tile around a given position.
     *
     * @param startX starting X coordinate
     * @param startY starting Y coordinate
     * @param tileSize size of a tile
     * @param water whether water tiles are allowed
     * @return world position of the nearest empty tile
     */
    public Point findNearestEmptyTile(int startX, int startY, int tileSize, boolean water) {

        int startCol = startX / tileSize;
        int startRow = startY / tileSize;

        for (int radius = 1; radius < 10; radius++) {

            for (int col = startCol - radius; col <= startCol + radius; col++) {

                for (int row = startRow - radius; row <= startRow + radius; row++) {

                    if (col >= 0 && col < mapTileNum.length && row >= 0 && row < mapTileNum[0].length) {

                        if (mapTileNum[col][row] == 0 || (water && mapTileNum[col][row] == 4)) {

                            return new Point(col * tileSize, row * tileSize);
                        }
                    }
                }
            }
        }

        return new Point(startX, startY);
    }

    /**
     * Moves the entity pixel by pixel while checking collision.
     *
     * @param dir movement direction
     * @param speed movement speed
     */
    protected void movePixelByPixel(int dir, int speed) {
        for (int i = 0; i < speed; i++) {
            if (!isColliding(positionX + dir, positionY, true)) {
                positionX += dir;
            } else break;
        }
    }

    /**
     * Returns the bounding box used for collision detection.
     *
     * @return rectangle representing entity bounds
     */
    public javafx.geometry.Rectangle2D getBounds() {
        return new javafx.geometry.Rectangle2D(positionX, positionY, sizeX, sizeY);
    }

    public int getPositionX() {
        return positionX;
    }

    public void setPositionX(int positionX) {
        this.positionX = positionX;
    }

    public void setHp(int hp) {
        if (hp > maxHp) hp = maxHp;
        this.hp = hp;
    }

    public int getHp() {
        return hp;
    }

    public int getPositionY() {
        return positionY;
    }

    public int getSpeed() {
        return speed;
    }

    public void setPositionY(int positonY) {
        this.positionY = positonY;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public void setSizeX(int sizeX) {
        this.sizeX = sizeX;
    }

    public void setSizeY(int sizeY) {
        this.sizeY = sizeY;
    }

    public int getSizeX() {
        return sizeX;
    }

    public int getSizeY() {
        return sizeY;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }
}