package core;

import EntityClass.Item.FishingGauge;
/**
 * Manages the wave progression system of the game.
 *
 * <p>The {@code WaveManager} controls the timing and transition
 * between different gameplay waves. Each wave alternates between
 * calm phases and harsh combat phases.</p>
 *
 * <h2>Wave System</h2>
 * <ul>
 *   <li>Odd stages: Calm waves (background changes, peaceful state)</li>
 *   <li>Even stages: Harsh waves (enemy spawning phase)</li>
 * </ul>
 *
 * <p>The manager uses a timer system based on real elapsed time
 * (delta time) to ensure consistent timing regardless of frame rate.</p>
 *
 * <p>Wave progression also increases fishing difficulty by
 * modifying {@link FishingGauge} attributes such as speed and luck.</p>
 *
 */
public class WaveManager {

    /** Current wave stage of the game */
    private int currentStage = 1;

    /** Current background stage index */
    private int currentBG = 0;

    /** Countdown timer for the current wave */
    private double timer;

    /** Duration of calm wave phase (seconds) */
    private final double calm_wave_timer = 90;

    /** Duration of harsh wave phase (seconds) */
    private final double harsh_wave_timer = 60;

    /** Fishing mini-game gauge used to modify difficulty */
    public FishingGauge mini;

    /** Indicates whether the current phase is calm */
    public boolean now = true;

    /** Time of the last update used for delta time calculation */
    private long lastUpdateTime;

    /** Reference to the main game panel */
    private GamePanel gp;
    private int spawnTarget = 0;
    /**
     * Creates a new WaveManager and initializes wave timing.
     *
     * @param gp reference to the main {@link GamePanel}
     */
    public WaveManager(GamePanel gp) {
        this.gp = gp;
        this.timer = calm_wave_timer;
        this.lastUpdateTime = System.nanoTime(); //  เริ่มนับเวลา ตอนสร้าง
        mini = new FishingGauge();
        gp.bg.setStage(currentBG);
        gp.sound.playMusic("CalmWave.wav");
    }

    /**
     * Updates the wave timer and handles wave transitions.
     *
     * <p>This method calculates the real elapsed time (delta time)
     * using {@code System.nanoTime()} to ensure accurate timing
     * independent of frame rate.</p>
     *
     * <p>If the timer reaches zero, the next wave will begin.</p>
     */
    public void update() {
        // 1. คำนวณเวลาที่ผ่านไปจริงจากระบบ (Delta Time)
        long currentTime = System.nanoTime();
        // ส่วนต่างเวลาหน่วยเป็นวินาที (1,000,000,000 นาโนวินาที = 1 วินาที)
        double deltaTime = (currentTime - lastUpdateTime) / 1_000_000_000.0;
        lastUpdateTime = currentTime;

        if (timer > 0) {
            // 2. ลดเวลาตาม deltaTime จริง ไม่ว่าจะรันกี่ FPS เวลาก็จะลดเท่าเดิม
            timer -= deltaTime;
        } else {
            startNextWave();
        }
        while ( spawnTarget>0 ) {

            if (gp.randomSpawnMonster()) {
                spawnTarget--;
            }

            //attempts++;
        }
    }

    /**
     * Starts the next wave phase.
     *
     * <p>Wave behavior alternates depending on the stage number:</p>
     *
     * <ul>
     *   <li>Odd stages start a calm wave with peaceful background music.</li>
     *   <li>Even stages start a harsh wave that spawns enemies.</li>
     * </ul>
     *
     * <p>The fishing mini-game difficulty also increases each wave.</p>
     */
    private void startNextWave() {
        mini.speed += 0.001;
        mini.luck += 2;
        currentStage++;

        if (currentStage % 2 == 1) {
            currentBG++;
            gp.bg.setStage(currentBG);
            timer = calm_wave_timer;
            now=true;
            gp.sound.playMusic("CalmWave.wav");
        } else {
            timer = harsh_wave_timer;
            now=false;
            gp.sound.playMusic("HarshWave.wav");
            spawnTarget = (currentStage/2 + 4) / 4;
        }

        //รีเซ็ต lastUpdateTime เพื่อไม่ให้ deltaTime กระโดดตอนเริ่มเวฟใหม่
        lastUpdateTime = System.nanoTime();

        System.out.println("Starting Wave " + currentStage + " | Time: " + timer + "s");
    }

    /**
     * Returns the remaining time of the current wave in seconds.
     *
     * @return remaining time in seconds
     */
    public int getTimerInSeconds() {
        return (int) Math.max(0, timer);
    }

    /**
     * Returns the current wave stage.
     *
     * @return current wave number
     */
    public int getCurrentStage() {
        return currentStage;
    }


}