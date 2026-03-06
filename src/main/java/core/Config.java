package core;

/**
 * Global configuration class for the game.
 *
 * <p>This class stores global constants and settings used throughout
 * the game such as window size, tile size, audio volume, inventory size,
 * and map data.</p>
 *
 * <p>The values in this class are mostly static so they can be accessed
 * anywhere without creating an instance.</p>
 *
 * <p>Example usage:</p>
 * <pre>
 * int tileSize = Config.tileSize;
 * int windowWidth = Config.sizeWindowX;
 * </pre>
 *
 * @author
 * @version 1.0
 */
public class Config {

    /** Width of the game window in pixels */
    public static int sizeWindowX = 1920;

    /** Height of the game window in pixels */
    public static int sizeWindowY = 1080;

    /** Size of a single tile in pixels */
    public static int tileSize = 16;

    /** Maximum number of inventory slots available to the player */
    public static final int INVENTORY_SLOTS = 9;

    /** Tile ID that represents water */
    public static final int WATER_TILE_ID = 4;

    /** Maximum world size (used for map limits) */
    public static final int maxWorld = 200;

    /** Default background music volume (0.0 – 1.0) */
    public static double musicVolume = 0.7;

    /** Default sound effect volume (0.0 – 1.0) */
    public static double sfxVolume = 0.5;

    /**
     * 2D array representing the tile map of the world.
     *
     * <p>Each value represents a tile type:</p>
     * <ul>
     *     <li>0 = empty / walkable tile</li>
     *     <li>1 = solid tile (wall)</li>
     *     <li>4 = water tile</li>
     * </ul>
     *
     * <p>The first index represents the column and the second
     * index represents the row.</p>
     */
    public static int mapTileNum[][] = {
            {1,1, 1, 1, 1, 1,1},
            {1,1, 1, 1, 1, 1,1},
            {1,1, 0, 0, 0, 1,1},
            {1,1, 0, 1, 0, 1,1},
            {1,1, 0, 0, 0, 1,1},
            {1,1, 1, 1, 1, 1,1},
            {1,1, 1, 1, 1, 1,1}
    };

    /**
     * Checks whether a given tile coordinate is a water tile.
     *
     * <p>If the coordinate is outside the map boundary,
     * the method returns {@code false}.</p>
     *
     * @param col tile column
     * @param row tile row
     * @return {@code true} if the tile is water,
     *         {@code false} otherwise
     */
    public static boolean isWaterTile(int col, int row) {

        if (col < 0 || row < 0 ||
                col >= mapTileNum.length ||
                row >= mapTileNum[0].length) {
            return false;
        }

        return mapTileNum[col][row] == WATER_TILE_ID;
    }

    /**
     * Returns the height of the game window.
     *
     * @return window height in pixels
     */
    public int getSizeWindowY() {
        return sizeWindowY;
    }

    /**
     * Returns the width of the game window.
     *
     * @return window width in pixels
     */
    public int getSizeWindowX() {
        return sizeWindowX;
    }

}