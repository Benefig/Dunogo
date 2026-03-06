package ui;

import EntityClass.Item.Block;
import EntityClass.Item.Item;
import EntityClass.PlayerClass.PlayerState;
import core.GamePanel;
import core.Config;

import core.WaveManager;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.Image;
import EntityClass.Item.FishRod;

/**
 * The {@code GameUI} class is responsible for rendering all
 * on-screen user interface elements during gameplay.
 *
 * <p>
 * This includes:
 * </p>
 *
 * <ul>
 *     <li>Player health bar</li>
 *     <li>Inventory hotbar</li>
 *     <li>Fishing charge bar</li>
 *     <li>Fishing minigame UI</li>
 *     <li>Stage timer and wave information</li>
 * </ul>
 *
 * <p>
 * The UI is drawn using JavaFX's {@link GraphicsContext}.
 * All UI elements are rendered relative to the screen size
 * defined in {@link Config}.
 * </p>
 *
 * <p>
 * The UI interacts closely with the {@link GamePanel},
 * which provides access to player data, hooks, and wave
 * management systems.
 * </p>
 *
 * @author
 * @version 1.0
 */
public class GameUI {

    /** Reference to the main game panel */
    GamePanel gp;

    /**
     * Creates a new GameUI instance.
     *
     * @param gp reference to the main game panel
     */
    public GameUI(GamePanel gp) {
        this.gp = gp;
    }

    /**
     * Draws all UI components on the screen.
     *
     * <p>
     * This method acts as the main UI rendering entry point
     * and calls sub-methods responsible for each UI component.
     * </p>
     *
     * @param gc graphics context used for rendering
     */
    public void draw(GraphicsContext gc) {
        drawHPBar(gc);
        drawHotbar(gc);
        drawFishingCharge(gc);
        if (gp.hook!=null) gp.hook.minigame.draw(gc);
        drawTimer(gc);
        if (!gp.player.alive) {
            // วาดฉากหลังมืดโปร่งแสง
            gc.setFill(Color.rgb(0, 0, 0, 0.7));
            gc.fillRect(0, 0, Config.sizeWindowX, Config.sizeWindowY);

            // วาดข้อความ Game Over
            gc.setFill(Color.RED);
            gc.setFont(javafx.scene.text.Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 72));
            gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
            gc.fillText("YOU LOST...", Config.sizeWindowX / 2.0, Config.sizeWindowY / 2.0 - 50);

            // วาดคำแนะนำ
            gc.setFill(Color.WHITE);
            gc.setFont(javafx.scene.text.Font.font("Arial", 24));
            gc.fillText("Press F5 to Respawn", Config.sizeWindowX / 2.0, Config.sizeWindowY / 2.0 + 30);

            gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT); // Reset alignment
        }
    }

    /**
     * Draws the player's health bar.
     *
     * <p>
     * The health bar visually represents the player's current
     * health relative to their maximum health.
     * </p>
     *
     * <p>
     * Color changes depending on health percentage:
     * </p>
     *
     * <ul>
     *     <li>Green/Red when healthy</li>
     *     <li>Orange when mid health</li>
     *     <li>Dark red when critical</li>
     * </ul>
     *
     * @param gc graphics context
     */
    private void drawHPBar(GraphicsContext gc) {

        double hpX = 20;
        double hpY = 20;
        double barWidth = 200;
        double barHeight = 25;

        gc.setFill(Color.rgb(50, 50, 50, 0.8));
        gc.fillRect(hpX, hpY, barWidth, barHeight);

        double hpBarRatio = (double) gp.player.getHp() / gp.player.getMaxHp();
        double currentHpWidth = barWidth * hpBarRatio;

        if (hpBarRatio > 0.5) {
            gc.setFill(Color.rgb(255, 50, 50));
        } else if (hpBarRatio > 0.2) {
            gc.setFill(Color.ORANGE);
        } else {
            gc.setFill(Color.DARKRED);
        }

        gc.fillRect(hpX, hpY, currentHpWidth, barHeight);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRect(hpX, hpY, barWidth, barHeight);

        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        String hpText = gp.player.getHp() + " / " + gp.player.getMaxHp();
        gc.fillText(hpText, hpX + barWidth + 10, hpY + 18);
    }

    /**
     * Draws the player's hotbar (inventory quick slots).
     *
     * <p>
     * The hotbar displays the currently equipped items and
     * allows the player to quickly access them.
     * </p>
     *
     * <p>
     * Features included:
     * </p>
     *
     * <ul>
     *     <li>Highlighting the selected slot</li>
     *     <li>Rendering item icons</li>
     *     <li>Displaying item quantities</li>
     *     <li>Showing cooldown overlays</li>
     * </ul>
     *
     * @param gc graphics context
     */
    private void drawHotbar(GraphicsContext gc) {

        double slotSize = 48;
        double slotInnerSize = slotSize - 2;
        double iconSize = slotSize - 12;
        double iconPadding = (slotSize - iconSize) / 2.0;

        double x = Config.sizeWindowX / 2.0 - (Config.INVENTORY_SLOTS * slotSize / 2.0);
        double y = Config.sizeWindowY - 70;

        long currentTime = System.currentTimeMillis();

        for (int i = 0; i < Config.INVENTORY_SLOTS; i++) {

            double slotX = x + (i * slotSize);
            double slotY = y;

            if (i == gp.player.getHoldItem()) {

                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(3);

                Item holdingItem = gp.player.getHoldingItem();

                if (holdingItem!=null) {

                    gc.setFill(Color.WHITE);
                    gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));

                    String text = holdingItem.name;

                    gc.fillText(text, Config.sizeWindowX/2, y - 20);
                }

            } else {

                gc.setStroke(Color.GRAY);
                gc.setLineWidth(1);
            }

            gc.strokeRect(slotX, slotY, slotInnerSize, slotInnerSize);

            if (i < gp.player.item.size()) {

                Item it = gp.player.item.get(i);

                if (it != null) {

                    if (it.image != null) {

                        if(it instanceof Block) {

                            gc.drawImage(it.image,
                                    slotX + iconPadding - iconSize,
                                    slotY + iconPadding - iconSize,
                                    iconSize * 3,
                                    iconSize * 3);

                        } else {

                            gc.drawImage(it.image,
                                    slotX + iconPadding,
                                    slotY + iconPadding,
                                    iconSize,
                                    iconSize);
                        }
                    }

                    long timePassed = currentTime - it.lastCastTime;

                    if (timePassed < it.COOLDOWN_MS) {

                        double cooldownRatio = 1.0 - ((double) timePassed / it.COOLDOWN_MS);
                        double cooldownHeight = slotInnerSize * cooldownRatio;

                        gc.setFill(Color.rgb(0, 0, 0, 0.6));

                        gc.fillRect(slotX,
                                slotY + (slotInnerSize - cooldownHeight),
                                slotInnerSize,
                                cooldownHeight);
                    }

                    if (it.amount > 1) {

                        gc.setFill(Color.WHITE);
                        gc.setFont(Font.font("Arial", FontWeight.BOLD, 28));

                        gc.setTextAlign(javafx.scene.text.TextAlignment.RIGHT);

                        double paddingRight = 4;

                        gc.fillText(String.valueOf(it.amount),
                                slotX + slotInnerSize - paddingRight,
                                slotY + slotInnerSize - 4);

                        gc.setTextAlign(javafx.scene.text.TextAlignment.LEFT);
                    }
                }
            }
        }
    }

    /**
     * Draws the fishing charge bar when the player
     * is charging a fishing cast.
     *
     * <p>
     * The charge bar fills up based on how long
     * the player holds the fishing button.
     * </p>
     *
     * @param gc graphics context
     */
    private void drawFishingCharge(GraphicsContext gc) {

        Item hold = gp.player.getHoldingItem();

        if (!(hold instanceof FishRod rod)) return;
        if (gp.player.state!= PlayerState.FISHP) return;

        double percent = rod.getChargePercent();

        double barW = 220;
        double barH = 14;

        double x = Config.sizeWindowX / 2.0 - barW / 2.0;
        double y = Config.sizeWindowY - 110;

        gc.setFill(Color.rgb(40,40,40,0.9));
        gc.fillRect(x, y, barW, barH);

        gc.setFill(percent >= 1 ? Color.GOLD : Color.LIMEGREEN);
        gc.fillRect(x, y, barW * percent, barH);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeRect(x, y, barW, barH);
    }

    /**
     * Draws the stage and wave timer UI.
     *
     * <p>
     * This UI element shows the current stage
     * and the remaining time before the next wave.
     * </p>
     *
     * @param gc graphics context
     */
    public void drawTimer(GraphicsContext gc) {



        gc.setFill(Color.BLACK);
        gc.setFont(new Font("Arial", 24));

        String text = "Wave: " + (int) Math.ceil((double) gp.waveManager.getCurrentStage() / 2) + "-"+(gp.waveManager.now?1:2)+
                " | Time Left: " + gp.waveManager.getTimerInSeconds() + "s";

        gc.fillText(text, 400, 40);
    }
}