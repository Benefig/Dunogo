package ui;

import core.WaveManager;
import javafx.scene.image.Image;
import core.GamePanel;
import core.Config;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.geometry.Rectangle2D;
import java.awt.Point; // ยังเก็บไว้รับค่าจาก GamePanel ได้ หรือจะเปลี่ยนเป็น Point2D ของ JavaFX ก็ได้

/**
 * The {@code MenuUI} class is responsible for rendering and controlling
 * the main menu interface of the game.
 *
 * <p>
 * This menu currently includes:
 * </p>
 *
 * <ul>
 *     <li>A background image</li>
 *     <li>A start button</li>
 *     <li>Mouse hover detection</li>
 *     <li>Click detection to start the game</li>
 * </ul>
 *
 * <p>
 * The menu interacts directly with {@link GamePanel} to change the
 * game state when the start button is clicked.
 * </p>
 *
 * <p>
 * UI elements are rendered using JavaFX {@link GraphicsContext}.
 * </p>
 *
 * @author
 * @version 1.0
 */
public class MenuUI {

    /** Reference to the main game panel */
    GamePanel gp;

    /**
     * Bounding box of the start button used for
     * hover detection and click detection.
     */
    Rectangle2D startButton;

    /** Character image displayed in the menu */
    Image jojo;

    /** Background image of the menu */
    Image bg;

    /** Start button image */
    Image startBtn;

    /** Indicates whether the mouse is hovering over the start button */
    boolean hoverStart = false;

    /** Current horizontal offset of the character animation */
    double charOffset = -160;

    /** Target horizontal offset used for smooth animation */
    double charTarget = -160;

    /**
     * Constructs a new MenuUI instance.
     *
     * <p>
     * This initializes menu UI components including
     * button positions and menu images.
     * </p>
     *
     * @param gp reference to the main game panel
     */
    public MenuUI(GamePanel gp){
        this.gp = gp;

        startButton = new Rectangle2D(
                Config.sizeWindowX / 2.0 - 100,
                Config.sizeWindowY / 2.0,
                214,
                79
        );

        jojo = new Image(
                getClass().getResource("/menu/jojo.png").toExternalForm()
        );

        bg = new Image(
                getClass().getResource("/menu/Cover.png").toExternalForm()
        );

        startBtn = new Image(
                getClass().getResource("/menu/StartButton.png").toExternalForm()
        );
    }

    /**
     * Handles mouse movement events.
     *
     * <p>
     * This method detects whether the mouse cursor
     * is hovering over the start button and updates
     * the character animation accordingly.
     * </p>
     *
     * @param p current mouse position
     */
    public void mouseMove(Point p){

        hoverStart = startButton.contains(p.x, p.y);

        if(hoverStart){
            charTarget = 20;
        }else{
            charTarget = -160;
        }
    }

    /**
     * Draws the main menu UI.
     *
     * <p>
     * This method renders:
     * </p>
     *
     * <ul>
     *     <li>Background image</li>
     *     <li>Start button</li>
     * </ul>
     *
     * @param gc graphics context used for rendering
     */
    public void draw(GraphicsContext gc){

        charOffset += (charTarget - charOffset) * 0.2;

        gc.drawImage(bg, 0, 0, Config.sizeWindowX, Config.sizeWindowY);

        gc.drawImage(
                startBtn,
                startButton.getMinX(),
                startButton.getMinY(),
                startButton.getWidth(),
                startButton.getHeight()
        );

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
    }

    /**
     * Handles mouse click events on the menu.
     *
     * <p>
     * If the start button is clicked, the game state
     * changes to PLAY and the wave system begins.
     * </p>
     *
     * @param p mouse click position
     */
    public void click(Point p){

        if(startButton.contains(p.x, p.y)){
            gp.gameState = gp.PLAY_STATE;
            gp.waveManager = new WaveManager(gp);
        }
    }
}