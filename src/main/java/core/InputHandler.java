package core;

import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import java.util.HashSet;
import java.util.Set;
/**
 * Handles keyboard and mouse input for the game.
 *
 * <p>The {@code InputHandler} class listens to JavaFX {@link javafx.scene.Scene}
 * events and converts them into game control states such as movement,
 * interaction, and item usage.</p>
 *
 * <p>This class tracks currently pressed keys and updates public
 * boolean flags that can be used by the game engine.</p>
 *
 * <h2>Supported Input</h2>
 * <ul>
 *     <li>Movement keys (W, A, S, D)</li>
 *     <li>Jump (SPACE)</li>
 *     <li>Interaction (E)</li>
 *     <li>Inventory selection (1–9)</li>
 *     <li>Mouse clicks</li>
 *     <li>Sprint and roll (SHIFT)</li>
 * </ul>
 *
 * <p>The class also stores the current mouse position so that
 * world interaction systems can convert screen coordinates
 * into world coordinates.</p>
 *
 *
 *
 */
public class InputHandler {
    /** Set containing all currently pressed keyboard keys */
    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private static final KeyCode[] SLOT_KEYS = {
            KeyCode.DIGIT1,
            KeyCode.DIGIT2,
            KeyCode.DIGIT3,
            KeyCode.DIGIT4,
            KeyCode.DIGIT5,
            KeyCode.DIGIT6,
            KeyCode.DIGIT7,
            KeyCode.DIGIT8,
            KeyCode.DIGIT9
    };
    /** Movement flags and Action keys */
    public boolean up, down, left, right, space, E, R, mouseLeft, L,forwardPressed, backwardPressed,S;

    /** Sprint state (SHIFT key) */
    public boolean sprint;   // shift
    /** Roll action triggered when SHIFT is pressed */
    public boolean roll;     // shift (press)
    // 1. เพิ่มตัวแปรเก็บพิกัดเมาส์
    /** Current mouse X and Y coordinate on the screen  */
    private double mouseX, mouseY;
    /** Currently selected inventory slot (0–8), or -1 if none */
    public int selectedSlot = -1;
    public boolean respawn;
    public boolean sprintToggle = false;
    private boolean shiftWasPressed = false;

    public boolean mouseClick = false;
    public boolean mouseRight;
    public long mouseLeftPressTime;
    public long mouseRightPressTime;
    public boolean cPressed;
    /**
     * Binds keyboard and mouse input listeners to the provided JavaFX scene.
     *
     * <p>This method registers event handlers for:</p>
     * <ul>
     *     <li>Key pressed events</li>
     *     <li>Key released events</li>
     *     <li>Mouse button press and release</li>
     *     <li>Mouse movement</li>
     * </ul>
     *
     * <p>The handlers update internal state variables used by
     * the game engine.</p>
     *
     * @param scene the JavaFX scene that receives input events
     */
    public void bindKeys(Scene scene) {
        scene.setOnKeyPressed(e -> {
            pressedKeys.add(e.getCode());
            updateFields();
        });

        scene.setOnKeyReleased(e -> {
            pressedKeys.remove(e.getCode());
            updateFields();
        });

        scene.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                mouseLeft = true;
                mouseLeftPressTime = System.currentTimeMillis();
            }
            if (e.getButton() == MouseButton.SECONDARY) {
                mouseRight = true;
                mouseRightPressTime = System.currentTimeMillis();
            }
        });


        scene.setOnMouseReleased(e -> {
            if (e.getButton() == MouseButton.PRIMARY) mouseLeft = false;
            if (e.getButton() == MouseButton.SECONDARY) mouseRight = false;
        });

        // 2. เพิ่ม Event ดักจับการขยับเมาส์
        scene.setOnMouseMoved(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });

        // ดักจับตอนลากเมาส์ด้วย (เผื่อกดคลิกค้างแล้วขยับ)
        scene.setOnMouseDragged(e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });
    }

    // 3. เพิ่ม Getter methods
    /**
     * Returns the current mouse X position.
     *
     * @return mouse X coordinate in screen space
     */
    public double getMouseX() {
        return mouseX;
    }
    /**
     * Returns the current mouse Y position.
     *
     * @return mouse Y coordinate in screen space
     */
    public double getMouseY() {
        return mouseY;
    }
    /**
     * Updates input state variables based on currently pressed keys.
     *
     * <p>This method converts raw keyboard input into game-specific
     * control flags such as movement, interaction, sprint, and
     * inventory selection.</p>
     *
     * <p>It also detects toggle actions such as sprint mode.</p>
     */
    private void updateFields() {
        up    = pressedKeys.contains(KeyCode.SPACE) || pressedKeys.contains(KeyCode.W);
        down  = pressedKeys.contains(KeyCode.S);
        left  = pressedKeys.contains(KeyCode.A);
        right = pressedKeys.contains(KeyCode.D);
        E     = pressedKeys.contains(KeyCode.E);
        R     = pressedKeys.contains(KeyCode.R);
        space = pressedKeys.contains(KeyCode.SPACE);
        S     = pressedKeys.contains(KeyCode.K);
        L     = pressedKeys.contains(KeyCode.L);
        forwardPressed  = true;
        cPressed = pressedKeys.contains(KeyCode.C);

//        backwardPressed = pressedKeys.contains(KeyCode.P);

        boolean shiftNow = pressedKeys.contains(KeyCode.SHIFT);
        sprint = shiftNow;
        roll = shiftNow && !shiftWasPressed;

        if(shiftNow && !shiftWasPressed){
            sprintToggle = !sprintToggle;   // toggle
        }

        shiftWasPressed = shiftNow;
        respawn = pressedKeys.contains(KeyCode.F5);

        selectedSlot = -1;
        int slotCount = Math.min(Config.INVENTORY_SLOTS, SLOT_KEYS.length);
        for (int i = 0; i < slotCount; i++) {
            if (pressedKeys.contains(SLOT_KEYS[i])) {
                selectedSlot = i;
                break;
            }
        }
    }
}
