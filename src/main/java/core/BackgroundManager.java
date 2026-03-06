package core;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * Manages the parallax background system of the game.
 *
 * <p>This class is responsible for loading background images, updating
 * parallax movement based on player input, and rendering background
 * layers such as sky, clouds, dunes, sand, and the sun.</p>
 *
 * <p>The background consists of multiple layers that move at different
 * speeds to create a parallax scrolling effect:</p>
 *
 * <ul>
 *   <li>Sky - slowest movement</li>
 *   <li>Cloud - slow movement</li>
 *   <li>Dune - medium movement</li>
 *   <li>Sand - fastest movement (foreground)</li>
 * </ul>
 *
 * <p>The player can switch between different background stages by pressing
 * the <b>C</b> key. Each stage represents a different visual theme.</p>
 *
 * <p>This class is tightly connected to {@link GamePanel} for retrieving
 * player input and game configuration.</p>
 *
 * @author
 * @version 1.0
 */
public class BackgroundManager {

    /** Reference to the main GamePanel */
    private GamePanel gp;

    // ===== IMAGES =====

    /** Sky layer images for each stage */
    private Image[] sky   = new Image[4];

    /** Cloud layer images for each stage */
    private Image[] cloud = new Image[4];

    /** Dune layer images for each stage */
    private Image[] dune  = new Image[4];

    /** Sand layer images (foreground) for each stage */
    private Image[] sand  = new Image[4];

    /** Sun images for each stage (static object) */
    private Image[] sun   = new Image[4];

    // ===== PARALLAX POSITION =====

    /** Current horizontal position of the sky layer */
    private double skyX   = 0;

    /** Current horizontal position of the cloud layer */
    private double cloudX = 0;

    /** Current horizontal position of the dune layer */
    private double duneX  = 0;

    /** Current horizontal position of the sand layer */
    private double sandX  = 0;

    /** Current background stage (0–3) */
    public int stage = 0;



    /**
     * Constructs a BackgroundManager and loads all background images.
     *
     * @param gp reference to the main GamePanel
     */
    public BackgroundManager(GamePanel gp){
        this.gp = gp;
        loadAll();
    }

    /**
     * Loads all background images for every stage.
     *
     * <p>Each stage contains images for:</p>
     * <ul>
     *     <li>Sky</li>
     *     <li>Cloud</li>
     *     <li>Dune</li>
     *     <li>Sand</li>
     *     <li>Sun</li>
     * </ul>
     */
    private void loadAll(){
        for(int i=0;i<4;i++){
            sky[i]   = loadImg("/maps/parallax/Sky/Sky"  + (i+1) + ".png");
            cloud[i] = loadImg("/maps/parallax/Cloud/Cloud"+ (i+1) + ".png");
            dune[i]  = loadImg("/maps/parallax/Dune/Dune" + (i+1) + ".png");
            sand[i]  = loadImg("/maps/parallax/Sand/Sand" + (i+1) + ".png");
            sun[i]   = loadImg("/maps/parallax/Sun/Sun"   + (i+1) + ".png");
        }
    }

    /**
     * Sets the current background stage.
     *
     * <p>The stage value is clamped between 0 and 3.</p>
     *
     * @param s stage index
     */
    public void setStage(int s){
        s%=4;
        stage = Math.max(0, Math.min(3, s));
    }

    /**
     * Updates the parallax movement and stage switching.
     *
     * <p>Background layers move according to player movement input:</p>
     *
     * <ul>
     *   <li>Sky moves the slowest</li>
     *   <li>Sand moves the fastest</li>
     * </ul>
     *
     * <p>Pressing the <b>C</b> key cycles through the background stages.</p>
     */
    public void update(){



            skyX   -= 0.1 *(gp.waveManager.now?1:2);
            cloudX -= 0.2*(gp.waveManager.now?1:2);
            duneX  -= 0.4*(gp.waveManager.now?1:2);
            sandX  -= 0.6*(gp.waveManager.now?1:2);



    }

    /**
     * Draws a repeating parallax image layer.
     *
     * <p>The image is rendered multiple times to create a seamless
     * scrolling effect.</p>
     *
     * @param gc graphics context used for rendering
     * @param img image to render
     * @param x horizontal offset of the layer
     */
    private void drawLoop(GraphicsContext gc, Image img, double x) {

        double w = img.getWidth();
        double h = img.getHeight();

        double xPos = x % w;
        if (xPos > 0) xPos -= w;

        gc.drawImage(img, xPos, 0, w, h);
        gc.drawImage(img, xPos + w, 0, w, h);

        if (xPos + w < Config.sizeWindowX){
            gc.drawImage(img, xPos + w * 2, 0, w, h);
        }
    }

    /**
     * Draws the sun image.
     *
     * <p>The sun is rendered as a static object and does not move
     * with the parallax layers.</p>
     *
     * @param gc graphics context used for rendering
     */
    private void drawSun(GraphicsContext gc){
        Image img = sun[stage];

        double x = 640;
        double y = 0;

        gc.drawImage(img, x, y);
    }

    /**
     * Draws the background layers behind the game world.
     *
     * <p>Layers are rendered in the following order:</p>
     * <ol>
     *     <li>Sky</li>
     *     <li>Sun</li>
     *     <li>Cloud</li>
     *     <li>Dune</li>
     * </ol>
     *
     * @param gc graphics context used for rendering
     */
    public void drawBack(GraphicsContext gc){

        drawLoop(gc, sky[stage], skyX);

        drawSun(gc);

        drawLoop(gc, cloud[stage], cloudX);
        drawLoop(gc, dune[stage], duneX);
    }

    /**
     * Draws the foreground sand layer.
     *
     * <p>This layer moves the fastest and is rendered in front
     * of the player to enhance the parallax depth effect.</p>
     *
     * @param gc graphics context used for rendering
     */
    public void drawSand(GraphicsContext gc){
        drawLoop(gc, sand[stage], sandX);
    }

    /**
     * Loads an image from the resource directory.
     *
     * @param path path to the image resource
     * @return loaded Image object
     * @throws RuntimeException if the image cannot be found
     */
    private Image loadImg(String path){
        if (System.getProperty("testMode") != null) {
            return null; // ถ้าเป็นโหมด Test ไม่ต้องโหลดรูป JavaFX
        }
        var url = getClass().getResource(path);
        if(url == null){
            throw new RuntimeException("❌ Image not found: " + path);
        }
        return new Image(url.toExternalForm());
    }
}