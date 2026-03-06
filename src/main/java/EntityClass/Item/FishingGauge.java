package EntityClass.Item;

import EntityClass.PlayerClass.PlayerState;
import core.Config;
import core.GamePanel;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
/**
 * Represents the fishing mini-game gauge used during fishing.
 *
 * <p>The gauge contains a moving indicator that the player must keep
 * inside the green success zone in order to catch a fish. Holding the
 * fishing control pulls the indicator upward while releasing it allows
 * the indicator to fall downward.</p>
 *
 * <p>Success progress increases while the indicator remains inside the
 * green zone and decreases when it leaves the zone.</p>
 *
 * <p>This system is inspired by fishing mechanics found in games
 * such as Stardew Valley.</p>
 *
 */
public class FishingGauge {
    /** Reference to the main game panel */
    GamePanel gp;

    /** Current position of the indicator (0.0 – 1.0) */
    public double pos = 0.5;

    /** Indicates whether the player is holding the fishing control */
    public boolean holding = false;

    /** Indicates whether the fishing mini-game is active */
    public boolean active = false;

    /** Player luck value used to influence fishing results */
    public int luck = 20;

    /** Speed at which the indicator moves */
    public double speed = 0.005;

    /** Start position of the success zone */
    public double greenStart = 0.4;

    /** End position of the success zone */
    public double greenEnd = 0.6;

    /** Timestamp of the last update */
    private long lastUpdateTime;

    /** Accumulated success time in milliseconds */
    private double successTime = 0;

    /** Required time in milliseconds to catch the fish */
    public double REQUIRED_TIME = 2000;


    /**
     * Starts the fishing mini-game and resets the gauge.
     *
     * @param gp reference to the main game panel
     */
    public void start(GamePanel gp){
        pos = 0.5;
        successTime = 1000;
        lastUpdateTime = System.currentTimeMillis();
        active = true;
        this.gp=gp;
    }


    /**
     * Stops the fishing mini-game and resets player state.
     */
    public void stop(){
        active = false;
        holding = false;
        gp.player.changeState(PlayerState.IDLE);
    }


    /**
     * Updates the fishing gauge each frame.
     *
     * <p>The indicator moves depending on whether the player
     * is holding the fishing control. Progress increases when
     * the indicator stays inside the green zone.</p>
     */
    public void update(){
        if(!active) return;

        long now = System.currentTimeMillis();
        double delta = now - lastUpdateTime;
        lastUpdateTime = now;


        if(holding) {
            pos -= speed;
            gp.player.changeState(PlayerState.REELL);
        }
        else {
            pos += speed;
            gp.player.changeState(PlayerState.REELO);
        }

        if(pos < 0) pos = 0;
        if(pos > 1) pos = 1;


        if(pos >= greenStart && pos <= greenEnd){
            successTime += delta;
        }else{
            // ถ้าหลุดให้ลดลงแทน
            successTime -= delta * 0.5;
            if(successTime < 0) successTime = 0;
        }
    }
    /**
     * Checks whether the fishing attempt is successful.
     *
     * @return true if the required success time has been reached
     */
    public boolean isSuccess(){
        return successTime >= REQUIRED_TIME;
    }

    /**
     * Checks whether the progress has fully reset.
     *
     * @return true if the success progress is zero
     */
    public boolean free(){return successTime==0;}

    /**
     * Draws the fishing gauge user interface.
     *
     * <p>The gauge includes a background bar, a green success zone,
     * a moving indicator, and a progress bar showing catch progress.</p>
     *
     * @param gc graphics context used for rendering
     */
    public void draw(GraphicsContext gc) {
        if (!active) return;

        // วาดกลางจอด้านบน
        int w = 200;
        int h = 18;
        int x = (Config.sizeWindowX / 2) - (w / 2);
        int y = 100;

        // วาดพื้นหลังเกจ
        gc.setGlobalAlpha(0.7); // ให้เกจโปร่งแสงนิดหน่อยจะได้ไม่บังฉาก
        gc.setFill(Color.BLACK);
        gc.fillRect(x - 2, y - 2, w + 4, h + 4);

        gc.setFill(Color.GRAY);
        gc.fillRect(x, y, w, h);

        // โซนสีเขียว
        gc.setFill(Color.LIME);
        gc.fillRect(x + (greenStart * w), y, (greenEnd - greenStart) * w, h);

        // ตัวเลื่อน (ขยับไปมา)
        gc.setGlobalAlpha(1.0);
        gc.setFill(Color.RED);
        gc.fillRect(x + (pos * w) - 2, y - 4, 4, h + 8);
        //System.out.println(5);
        // วาด progress ด้านล่าง
        double percent = successTime / REQUIRED_TIME;
        if(percent > 1) percent = 1;

        gc.setFill(Color.DARKBLUE);
        gc.fillRect(x, y + h + 10, w, 6);

        gc.setFill(Color.CYAN);
        gc.fillRect(x, y + h + 10, w * percent, 6);
    }
}