package core;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.stage.Screen;
import javafx.stage.Stage;
/**
 * Entry point of the JavaFX game application.
 *
 * <p>This class initializes the main game window, configures the screen
 * resolution, and launches the {@link GamePanel} which contains the
 * core game engine.</p>
 *
 * <p>The application automatically detects the user's screen resolution
 * and sets the game window to fullscreen mode.</p>
 *
 * <h2>Main Responsibilities</h2>
 * <ul>
 *   <li>Initialize the JavaFX application</li>
 *   <li>Detect screen resolution</li>
 *   <li>Create and configure the main game scene</li>
 *   <li>Start the game loop</li>
 *   <li>Handle application shutdown</li>
 * </ul>
 *
 * <p>The {@link GamePanel} instance is stored as a static reference so
 * that other classes can access core game systems when necessary.</p>
 *
 *
 *
 */
public class Main extends Application {
    /** Main game engine panel that manages gameplay systems */
    public static GamePanel gamePanel;
    /**
     * Starts the JavaFX application and initializes the game window.
     *
     * <p>This method performs the following steps:</p>
     *
     * <ol>
     *   <li>Detect the current screen resolution</li>
     *   <li>Update game configuration values</li>
     *   <li>Create the {@link GamePanel}</li>
     *   <li>Bind input controls</li>
     *   <li>Set fullscreen display mode</li>
     *   <li>Start the game loop</li>
     * </ol>
     *
     * @param primaryStage the main JavaFX window
     */
    @Override
    public void start(Stage primaryStage) {

        Rectangle2D screenBounds = Screen.getPrimary().getBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();

        // อัปเดต Config ทันที
        Config.sizeWindowX = (int) screenWidth;
        Config.sizeWindowY = (int) screenHeight;

        gamePanel = new GamePanel();

        //ตั้งค่าให้ GamePanel ขยายเต็มพื้นที่ Parent
        gamePanel.setPrefSize(screenWidth, screenHeight);

        //สร้าง Scene ให้เท่ากับขนาดจอเป๊ะๆ
        Scene scene = new Scene(gamePanel, screenWidth, screenHeight);

        gamePanel.getInput().bindKeys(scene);

        primaryStage.setTitle("My JavaFX Game");
        primaryStage.setScene(scene);

        // บังคับโหมด Full Screen
        primaryStage.setFullScreen(true);

        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        //ปรับให้ Resizable เป็น false
        primaryStage.setResizable(false);
        primaryStage.setFullScreenExitKeyCombination(javafx.scene.input.KeyCombination.NO_MATCH);
        primaryStage.setOnCloseRequest(e -> {
            System.out.println("Game closing...");

            // สั่งให้ Game Loop และ Network หยุดทำงานก่อน
            if (gamePanel != null) {
                gamePanel.shutdown();
            }

            //ั่งให้ JavaFX Platform ปิดตัวลง
            javafx.application.Platform.exit();

            //บังคับปิด Process ทั้งหมดของ Java
            System.exit(0);
        });
        primaryStage.show();


        gamePanel.widthProperty().addListener((obs, oldVal, newVal) -> {
            Config.sizeWindowX = newVal.intValue();
        });
        gamePanel.heightProperty().addListener((obs, oldVal, newVal) -> {
            Config.sizeWindowY = newVal.intValue();
        });

        gamePanel.requestFocus();

        changeLevel("/maps/map03.txt");
        gamePanel.startGameLoop();
    }
    /**
     * Launches the JavaFX application.
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    /**
     * Changes the currently loaded level.
     *
     * <p>This method loads a new map file and updates the game world.</p>
     *
     * @param filePath path to the map file
     */
    public static void changeLevel(String filePath) {
        if (gamePanel != null) {
            gamePanel.loadLevel(filePath);
        } else {
            System.out.println("Error: gamePanel is null!");
        }
    }
}