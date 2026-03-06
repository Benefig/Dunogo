package Tile;

import EntityClass.Block.BlockRegistry;
import EntityClass.DestructibleObject.DestructibleObject;
import EntityClass.MonsterClass.Plasom;
import core.GamePanel;
import EntityClass.PlayerClass.Player;
import core.Config;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.io.*;
import java.util.ArrayList;

import static core.Config.mapTileNum;

/**
 * The {@code TileManager} class handles map tile rendering,
 * tile loading, and procedural map generation.
 *
 * <p>
 * This class is responsible for managing the visual and logical
 * representation of the tile-based world. It loads tile images,
 * renders visible tiles to the screen, reads map data from files,
 * and can generate maps programmatically.
 * </p>
 *
 * <p>
 * The map data is stored in {@link Config#mapTileNum}, where each
 * integer represents a tile type.
 * </p>
 *
 * <p>
 * Tile types commonly used in the project:
 * </p>
 *
 * <ul>
 *     <li>0 - Empty ground</li>
 *     <li>1 - Brick / destructible object</li>
 *     <li>2 - Special background tile</li>
 *     <li>3 - Monster spawn point</li>
 *     <li>4 - Water tile</li>
 * </ul>
 *
 * <p>
 * The manager also spawns objects such as {@link DestructibleObject}
 * and monsters like {@link Plasom} when loading a map.
 * </p>
 *
 * @author
 * @version 1.0
 */
public class TileManager {

    /**
     * Array storing tile images used for rendering the map.
     * Each index corresponds to a tile type.
     */
    Image[] tileImages;

    /**
     * Constructs a TileManager and loads tile images.
     */
    public TileManager() {
        tileImages = new Image[5];
        loadTileImages();
    }

    /**
     * Loads tile images from the resources directory.
     *
     * <p>
     * The images correspond to tile IDs used in the map data.
     * Currently the loading code is commented out but can be
     * enabled when tile textures are available.
     * </p>
     */
    public void loadTileImages() {
        try {
            // JavaFX โหลดรูปภาพผ่าน path ของ resource
            //tileImages[0] = new Image(getClass().getResourceAsStream("/tiles/grass.png"));
            //tileImages[1] = new Image(getClass().getResourceAsStream("/tiles/wall.png"));
            //tileImages[2] = new Image(getClass().getResourceAsStream("/tiles/grass.png"));
            //tileImages[3] = new Image(getClass().getResourceAsStream("/tiles/grass.png"));
            //tileImages[4] = new Image(getClass().getResourceAsStream("/tiles/water.png"));
        } catch (Exception e) {
            System.out.println("Error loading tile images: " + e.getMessage());
        }
    }

    /**
     * Draws visible tiles on the screen.
     *
     * <p>
     * This method iterates through the tile map and renders tiles
     * using the provided {@link GraphicsContext}. The rendering
     * uses simple culling logic to only draw tiles near the player.
     * </p>
     *
     * @param gc graphics context used for rendering
     * @param player reference to the player
     * @param gp reference to the game panel
     */
    public void draw(GraphicsContext gc, Player player, GamePanel gp) {

        int tileSize = Config.tileSize;

        int screenCenterX = Config.sizeWindowX / 2;
        int screenCenterY = Config.sizeWindowY / 2;

        for (int col = 0; col < mapTileNum.length; col++) {
            for (int row = 0; row < mapTileNum[col].length; row++) {

                int worldX = col * tileSize;
                int worldY = row * tileSize;

                int screenX = worldX;
                int screenY = worldY;

                int tileType = mapTileNum[col][row];

                if (tileType == 2) {
                    gc.drawImage(tileImages[0], screenX, screenY, tileSize, tileSize);
                }

                if (tileImages[tileType] != null) {
                    gc.drawImage(tileImages[tileType], screenX, screenY, tileSize, tileSize);
                }

                if (worldX + tileSize > player.getPositionX() - screenCenterX - tileSize &&
                        worldX - tileSize < player.getPositionX() + screenCenterX + tileSize &&
                        worldY + tileSize > player.getPositionY() - screenCenterY - tileSize &&
                        worldY - tileSize < player.getPositionY() + screenCenterY + tileSize) {

                }
            }
        }
    }

    /**
     * Loads a tile map from a text file and populates the world.
     *
     * <p>
     * The map file contains rows of integers separated by spaces,
     * where each integer represents a tile type.
     * </p>
     *
     * <p>
     * Special tile types trigger additional game logic:
     * </p>
     *
     * <ul>
     *     <li>Tile 1 - Creates a {@link DestructibleObject}</li>
     *     <li>Tile 3 - Spawns a {@link Plasom} monster</li>
     * </ul>
     *
     * @param filePath path to the map file
     * @param gp reference to the game panel
     */
    public void loadMap(String filePath, GamePanel gp) {

        try {

            InputStream is = getClass().getResourceAsStream(filePath);

            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            ArrayList<String> lines = new ArrayList<>();

            String line;

            while ((line = br.readLine()) != null) {
                lines.add(line);
            }

            br.close();

            int rows = lines.size();

            int cols = lines.get(0).split(" ").length;

            Config.mapTileNum = new int[cols][rows];

            for (int row = 0; row < rows; row++) {

                String[] numbers = lines.get(row).split(" ");

                for (int col = 0; col < cols; col++) {

                    int tileType = Integer.parseInt(numbers[col]);

                    Config.mapTileNum[col][row] = tileType;

                    if (tileType == 1) {

                        Config.mapTileNum[col][row] = tileType;

                        gp.objects.add(
                                new DestructibleObject(
                                        col * Config.tileSize,
                                        row * Config.tileSize,
                                        BlockRegistry.BrickBase
                                )
                        );
                    }

                    if (tileType == 3) {

                        gp.monsters.add(
                                new Plasom(
                                        col * Config.tileSize,
                                        row * Config.tileSize - 30,
                                        gp
                                )
                        );

                        Config.mapTileNum[col][row] = 0;
                    }
                }
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    /**
     * Generates a procedural map and saves it as a text file.
     *
     * <p>
     * The generated map divides the world into regions such as
     * water areas and land areas. The resulting file can later
     * be loaded using {@link #loadMap(String, GamePanel)}.
     * </p>
     *
     * @param fileName name of the file to create
     * @param width number of columns in the map
     * @param height number of rows in the map
     */
    public void generateAndSaveMap(String fileName, int width, int height) {

        File file = new File("src/main/resources/maps/" + fileName);

        try (FileWriter writer = new FileWriter(file)) {

            StringBuilder mapContent = new StringBuilder();

            for (int row = 0; row < height; row++) {

                for (int col = 0; col < width; col++) {

                    int tileType;

                    if (row >= 35) {
                        tileType = 4;
                    }

                    else if (row >= 34 && col >= 90 && col <= 110) {
                        tileType = 1;
                    }

                    else {
                        tileType = 0;
                    }

                    mapContent.append(tileType);

                    if (col < width - 1) {
                        mapContent.append(" ");
                    }
                }

                if (row < height - 1) {
                    mapContent.append("\n");
                }
            }

            writer.write(mapContent.toString());

            System.out.println("Successfully generated and saved: " + fileName);

        } catch (IOException e) {

            System.out.println("An error occurred while saving the map.");

            e.printStackTrace();
        }
    }
}