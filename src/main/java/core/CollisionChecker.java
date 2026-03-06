package core;

import EntityClass.DestructibleObject.DestructibleObject;

import java.awt.Rectangle;

/**
 * Utility class used to check collision between entities,
 * map tiles, and destructible objects in the game world.
 *
 * <p>This class provides static methods for detecting whether
 * an entity is colliding with:</p>
 *
 * <ul>
 *     <li>Solid map tiles</li>
 *     <li>Destructible objects (breakable blocks)</li>
 * </ul>
 *
 * <p>Collision detection is performed using tile coordinates
 * and rectangle intersection checks.</p>
 *
 * <p>This class does not store any state and is intended to be
 * used as a helper utility.</p>
 *
 * @author
 * @version 1.0
 */
public class CollisionChecker {

    /**
     * Checks collision between an entity and map tiles.
     *
     * <p>The method examines the four corners of the entity's
     * bounding box to determine whether it overlaps a solid tile.</p>
     *
     * <p>Tile ID rules:</p>
     * <ul>
     *     <li>0 = empty / walkable tile</li>
     *     <li>1 = solid tile (wall or obstacle)</li>
     *     <li>4 = other special tile (ignored in collision)</li>
     * </ul>
     *
     * <p>If any of the four corners intersect a solid tile,
     * the method returns {@code true}.</p>
     *
     * @param x entity X position in world coordinates
     * @param y entity Y position in world coordinates
     * @param width entity width
     * @param height entity height
     * @return {@code true} if the entity collides with a solid tile,
     *         {@code false} otherwise
     */
    public static boolean checkTile(int x, int y, int width, int height) {

        // Determine tile coordinates for entity corners
        int left = x / Config.tileSize;
        int right = (x + width - 1) / Config.tileSize;
        int top = y / Config.tileSize;
        int bottom = (y + height - 1) / Config.tileSize;

        // Prevent out-of-bounds map access
        if (left < 0 || right >= Config.mapTileNum.length ||
                top < 0 || bottom >= Config.mapTileNum[0].length) return true;

        // Get tile IDs at each corner
        int topLeft = Config.mapTileNum[left][top];
        int topRight = Config.mapTileNum[right][top];
        int bottomLeft = Config.mapTileNum[left][bottom];
        int bottomRight = Config.mapTileNum[right][bottom];

        // Return true if any corner touches a solid tile
        return (topLeft == 1 || topRight == 1 || bottomLeft == 1 || bottomRight == 1);
    }

    /**
     * Checks collision between an entity and destructible objects.
     *
     * <p>This method creates a rectangular bounding box for the entity
     * and compares it against all active destructible objects in the game.</p>
     *
     * <p>If the entity intersects any alive destructible object,
     * the method returns {@code true}.</p>
     *
     * @param x entity X position in world coordinates
     * @param y entity Y position in world coordinates
     * @param width entity width
     * @param height entity height
     * @param gp reference to the GamePanel containing object data
     * @return {@code true} if a collision with a destructible object occurs,
     *         {@code false} otherwise
     */
    public static boolean checkObjects(int x, int y, int width, int height, GamePanel gp) {

        Rectangle entityRect = new Rectangle(x, y, width, height);

        for (DestructibleObject obj : gp.objects) {

            if (obj.alive) {

                Rectangle objRect = new Rectangle(
                        obj.getPositionX(),
                        obj.getPositionY(),
                        Config.tileSize,
                        Config.tileSize
                );

                if (entityRect.intersects(objRect)) return true;
            }
        }

        return false;
    }
}