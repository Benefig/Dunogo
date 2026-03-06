package EntityClass.Item;

import EntityClass.PlayerClass.Player;
import core.Config;
import core.GamePanel;
import core.InputHandler;
import javafx.scene.image.Image;

import java.awt.Point;
/**
 * Base class representing an item in the game.
 *
 * <p>The {@code Item} class provides common properties and behaviors
 * for all usable items such as tools, blocks, or weapons.</p>
 *
 * <p>Items may support actions such as:</p>
 * <ul>
 *     <li>Using the item via player input</li>
 *     <li>Cooldown-based usage</li>
 *     <li>Stacking in the inventory</li>
 *     <li>Placing objects in the game world</li>
 * </ul>
 *
 * <p>Specific item types such as {@link FishRod} or {@link Block}
 * extend this class and override the {@link #use(InputHandler, GamePanel)}
 * method to implement custom behavior.</p>
 *
 */
public class Item {
    /** Name of the item */
    public String name;

    /** Timestamp used for charge-based mechanics */
    protected long pressTime;

    /** Indicates whether the item is currently charging */
    protected boolean isCharging = false;

    /** Image used to render the item in the UI */
    public Image image;

    /** Type identifier for the item */
    public int type;

    /** Current amount of this item in the stack */
    public int amount = 1;

    /** Maximum number of items allowed in one stack */
    public int maxStackSize = 64;

    /** Timestamp of the last time the item was used */
    public long lastCastTime = 0;

    /** Cooldown duration in milliseconds between uses */
    public long COOLDOWN_MS = 1000;

    /**
     * Creates a new item with the given name.
     *
     * @param name name of the item
     */
    public Item(String name) {
        this.name = name;
    }


    /**
     * Performs the primary action of the item.
     *
     * <p>This method should be overridden by subclasses
     * to define specific item behavior.</p>
     *
     * @param in input handler containing player input
     * @param gp reference to the game panel
     */
    public void use(InputHandler in, GamePanel gp) {
    }

    /**
     * Checks whether the item can currently be used.
     *
     * <p>This method verifies that the left mouse button
     * is pressed and that the cooldown has elapsed.</p>
     *
     * @param in input handler containing player input
     * @return true if the item is ready to be used
     */
    protected boolean isPrimaryUseReady(InputHandler in) {
        if (!in.mouseLeft) return false;
        long currentTime = System.currentTimeMillis();
        return currentTime - lastCastTime >= COOLDOWN_MS;
    }

    /**
     * Records the current time as the last usage time.
     *
     * <p>This is used to enforce cooldown between uses.</p>
     */
    protected void markUseTime() {
        lastCastTime = System.currentTimeMillis();
    }


    /**
     * Loads the item texture from a resource path.
     *
     * <p>If loading fails, an error message is printed.</p>
     *
     * @param imagePath path to the image resource
     * @param errorMessage message printed if loading fails
     */
    protected void loadImageOrLog(String imagePath, String errorMessage) {
        try {
            this.image = new Image(getClass().getResourceAsStream(imagePath));
        } catch (Exception e) {
            System.out.println(errorMessage);
        }
    }

    /**
     * Calculates the grid position where an item will be placed.
     *
     * <p>The mouse position is converted into a snapped tile
     * coordinate aligned to the tile grid.</p>
     *
     * @param gp reference to the game panel
     * @return placement target containing grid and world coordinates
     */
    protected PlacementTarget getPlacementTarget(GamePanel gp) {
        Point now = gp.getPositionOnMouse();
        int snappedX = (now.x / Config.tileSize) * Config.tileSize;
        int snappedY = (now.y / Config.tileSize) * Config.tileSize;
        int col = snappedX / Config.tileSize;
        int row = snappedY / Config.tileSize;
        return new PlacementTarget(snappedX, snappedY, col, row);
    }


    /**
     * Checks whether a placement target is inside the map bounds.
     *
     * @param target placement target
     * @return true if the target position is within the map
     */
    protected boolean isWithinMap(PlacementTarget target) {
        return !(target.col < 0 || target.row < 0
                || target.col >= Config.mapTileNum.length
                || target.row >= Config.mapTileNum[0].length);
    }

    /**
     * Represents a tile-aligned placement position.
     *
     * <p>This structure stores both world coordinates and
     * grid coordinates for placing objects.</p>
     */

    protected static class PlacementTarget {
        /** Snapped world X coordinate */
        public final int snappedX;

        /** Snapped world Y coordinate */
        public final int snappedY;

        /** Tile column index */
        public final int col;

        /** Tile row index */
        public final int row;


        /**
         * Creates a placement target.
         *
         * @param snappedX snapped world X coordinate
         * @param snappedY snapped world Y coordinate
         * @param col tile column index
         * @param row tile row index
         */
        private PlacementTarget(int snappedX, int snappedY, int col, int row) {
            this.snappedX = snappedX;
            this.snappedY = snappedY;
            this.col = col;
            this.row = row;
        }
    }

    /**
     * Decreases the item amount in the player's inventory.
     *
     * <p>If the amount reaches zero, the item is removed
     * from the player's inventory.</p>
     *
     * @param player player owning the item
     */
    public void decreaseAmount(Player player) {
        amount--;
        if (amount <= 0) {
            int index = player.item.indexOf(this);
            if (index != -1) {
                player.item.remove(index);
            }
        }
    }
}

