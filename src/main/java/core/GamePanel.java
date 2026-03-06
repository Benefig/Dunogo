package core;

import EntityClass.Block.BlockRegistry;
import EntityClass.Item.*;
import EntityClass.MonsterClass.*;
import EntityClass.DestructibleObject.DestructibleObject;
import javafx.scene.layout.Pane;
import ui.GameUI;
import EntityClass.PlayerClass.Player;
import Network.NetworkManager;
import Tile.TileManager;
import Save.SaveLoad;
import ui.MenuUI;
import core.InputHandler;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.awt.Point;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main game engine panel that controls the entire gameplay system.
 *
 * <p>The {@code GamePanel} class is the central controller of the game.
 * It manages rendering, player updates, monster logic, networking,
 * input handling, and camera movement.</p>
 *
 * <p>The game uses JavaFX {@link javafx.scene.canvas.Canvas} to render
 * the game world. A main game loop is executed using
 * {@link javafx.animation.AnimationTimer} to update game logic and draw
 * the scene at approximately 60 FPS.</p>
 *
 * <h2>Main Responsibilities</h2>
 * <ul>
 *   <li>Run the main game loop</li>
 *   <li>Render the game world and UI</li>
 *   <li>Update player, monsters, and objects</li>
 *   <li>Handle multiplayer synchronization</li>
 *   <li>Manage camera movement and zoom</li>
 *   <li>Process user input</li>
 * </ul>
 *
 * <h2>Rendering System</h2>
 * <p>The rendering pipeline consists of two coordinate spaces:</p>
 * <ul>
 *   <li><b>World Space</b> – affected by camera movement and zoom</li>
 *   <li><b>Screen Space</b> – used for UI rendering</li>
 * </ul>
 *
 * <h2>Game States</h2>
 * <ul>
 *   <li>{@link #MENU_STATE} – Game menu</li>
 *   <li>{@link #PLAY_STATE} – Active gameplay</li>
 * </ul>
 *
 * <h2>Thread Safety</h2>
 * <p>Concurrent collections such as {@link java.util.concurrent.CopyOnWriteArrayList}
 * and {@link java.util.concurrent.ConcurrentHashMap} are used to allow safe
 * modification from network threads.</p>
 *
 *
 *
 */
public class GamePanel extends Pane { // ใช้ StackPane แทน JPanel
    // --- Data Lists ---//
    /** List of destructible objects placed in the world */
    public CopyOnWriteArrayList<DestructibleObject> objects = new CopyOnWriteArrayList<>();
    /** List of active monsters in the game world */
    public CopyOnWriteArrayList<Monster> monsters = new CopyOnWriteArrayList<>();
    /** Map of other players connected through the network */
    public ConcurrentHashMap<String, Player> otherPlayers = new ConcurrentHashMap<>();
    /** Prevents duplicate monster spawning from network packets */
    public Set<String> pendingMonsterIDs = Collections.synchronizedSet(new HashSet<>());

    // --- Core Systems ---//
    /** Main canvas used to render the game */
    private Canvas canvas; // JavaFX ใช้ Canvas ในการวาด
    /** Graphics context used to draw on the canvas */
    private GraphicsContext gc;
    /** Local player controlled by the user */
    public Player player = new Player(1600, 400, 100, 2, 15, 28, 20, this);
    public boolean isHost = false;
    private InputHandler input = new InputHandler();
    private TileManager tileM = new TileManager();
    public SoundManager sound = new SoundManager();
    private GameUI gameUI = new GameUI(this);
    public BackgroundManager bg;
    public NetworkManager networkManager;
    public FishingHook hook;
    // ใน GamePanel.java
    /** Camera X and Y position in world coordinates */
    public double camX, camY;
    /** Zoom scale applied to the world rendering */
    public double zoomScale = 2; // 1.0 = ปกติ, 2.0 = ขยาย 2 เท่า, 0.5 = ซูมออก
    // --- Settings ---
    private int spawnTimer = 0;
    private final int SPAWN_INTERVAL = 0; // ประมาณ 5 วินาที (60fps * 5)
    //private final int MAX_MONSTERS = 1;

    // --- Menu UI -----
    /**
     * Creates a new GamePanel and initializes core game systems.
     *
     * <p>If the system property {@code testMode} is enabled,
     * UI and sound initialization will be skipped so that
     * automated tests can run without graphical dependencies.</p>
     */
    public int gameState;
    public final int MENU_STATE = 0;
    public final int PLAY_STATE = 1;
    private MenuUI menuUI;
    private SaveLoad saveLoad = new SaveLoad(this);
    public WaveManager waveManager;

    public GamePanel() {
        setupPanel();
        setupGame();
        String network="25.7.112.152";
        // เริ่ม Network
        networkManager = new NetworkManager(this, network, 1234);
        gameState = MENU_STATE;
        if (System.getProperty("testMode") == null) {
            // --- โหมดเล่นเกมปกติ: โหลดทุกอย่าง ---
            this.menuUI = new MenuUI(this);
            bg = new BackgroundManager(this);
            sound.loadSFX();
            sound.loadMusic();
            sound.playMusic("Menu.wav");
        } else {
            // --- โหมด JUnit Test: ข้ามกราฟิกและเสียง ---
            System.out.println("JUnit Test Mode: Skipping UI and Sound initialization.");

            // ปล่อยว่างไว้ หรือเซ็ตเป็น null
            // (แต่ต้องระวังว่าในโค้ดส่วนอื่นมีการเรียกใช้ bg หรือ menuUI หรือเปล่า)
            this.menuUI = null;
            this.bg = null;
        }
        // ถ้า startGameLoop มีการรัน Thread ที่ไปยุ่งกับกราฟิก
        // อาจจะต้องใส่ if ดักไว้ด้วยเช่นกัน
        if (System.getProperty("testMode") == null) {
            startGameLoop();
        }
    }

    private void setupPanel() {
        // กำหนดขนาดหน้าจอ
        this.setPrefSize(Config.sizeWindowX, Config.sizeWindowY);
        // สร้าง Canvas สำหรับวาดภาพ
        canvas = new Canvas(Config.sizeWindowX, Config.sizeWindowY);
        gc = canvas.getGraphicsContext2D();
        this.getChildren().add(canvas);

        // การจัดการ Input (JavaFX ต้องผูกกับ Scene ในภายหลัง หรือใช้ Node focus)
        this.setFocusTraversable(true);

        // Mouse Listeners ใน JavaFX
        canvas.setOnScroll(e -> {
            int dir = e.getDeltaY() > 0 ? -1 : 1;
            player.holdItem = (player.holdItem + dir + Config.INVENTORY_SLOTS) % Config.INVENTORY_SLOTS;
        });

        canvas.setOnMouseClicked(e -> {
            if (gameState == MENU_STATE) {
                // แปลง MouseEvent เป็น java.awt.Point เพื่อใช้กับโค้ดเดิม
                menuUI.click(new Point((int)e.getX(), (int)e.getY()));
            }
        });

        canvas.setOnMouseMoved(e -> {
            if (gameState == MENU_STATE) {
                menuUI.mouseMove(new Point((int)e.getX(), (int)e.getY()));
            }
        });

    }

    private void setupGame() {
        //player.item.add(new Pixaxe("Pix"));
        player.item.add(new FishRod("Fishing Rod"));
//        player.item.add(new Block(BlockRegistry.TNT));
//        player.item.add(new Block(BlockRegistry.Landmine));
//        player.item.add(new Block(BlockRegistry.BoneSpike));
//        player.item.add(new Block(BlockRegistry.CocoWoodLeaf));
        BlockRegistry.init();

    }
    /**
     * Starts the main game loop.
     *
     * <p>The loop runs using {@link AnimationTimer} and attempts to
     * update the game state at approximately 60 frames per second.</p>
     *
     * <p>Each frame performs the following steps:</p>
     * <ol>
     *   <li>Update game logic</li>
     *   <li>Render the game scene</li>
     * </ol>
     */
    public void startGameLoop() {
        final double FPS = 60.00;
        final double interval = 1_000_000_000.0 / FPS;

        new AnimationTimer() {

            long lastTime = 0;
            double delta = 0;

            @Override
            public void handle(long now) {

                if (lastTime == 0) {
                    lastTime = now;
                    return;
                }

                delta += (now - lastTime) / interval;
                lastTime = now;

                while (delta >= 1) {
                    update();
                    delta--;
                }

                render();
            }
        }.start();
    }

    public void shutdown() {
        System.out.println("Shutting down GamePanel...");

        if (networkManager != null) {
            networkManager.disconnect();   // ปิด socket
        }
    }
    /**
     * Updates the entire game state.
     *
     * <p>This method is executed once per frame and handles:</p>
     *
     * <ul>
     *   <li>Player movement and actions</li>
     *   <li>Monster AI updates</li>
     *   <li>Destructible object updates</li>
     *   <li>Fishing hook logic</li>
     *   <li>Network synchronization</li>
     *   <li>Item usage</li>
     * </ul>
     */
    private void update() {
        if (gameState == MENU_STATE) return;
        if (!player.alive) {
            // ถ้าผู้เล่นกดปุ่ม Respawn (F5)
            if (input.respawn) {
                resetGame(); // ส่งกลับไปจุดเกิดเริ่มต้น
                input.respawn = false;
            }
            return; // หยุดการทำงานอื่นๆ (ไม่ให้เดินหรือใช้ไอเทมได้ตอนตาย)
        }
        waveManager.update();
        bg.update();
        // ⭐ เลือกช่องไอเทมจากเลข 1-9
        if (input.selectedSlot != -1) {

            if (player.item.size() > input.selectedSlot) {
                player.holdItem = input.selectedSlot;
            }

            input.selectedSlot = -1; // กันกดค้าง
        }
        // 1. Player Update
        player.move(input.up, input.down, input.left, input.right);
        updateCamera();
        Item holding = player.getHoldingItem();
        if (holding != null) holding.use(input, this);



        if (input.E) { interact(); input.E = false; }
        if (input.S) saveLoad.save();
        if (input.L) saveLoad.load();

        if (hook != null) {
            hook.update(this);
            if (hook != null&&!hook.alive){
                hook = null;
            }

        }

        objects.removeIf(obj -> !obj.alive);
        monsters.removeIf(obj -> !obj.alive);


        for (Monster m : monsters) {
            m.update(this, networkManager);
        }

        for (DestructibleObject m : objects) {
            m.update(this);
        }

        if (networkManager == null || !networkManager.isConnected) {
            monsters.removeIf(m -> !m.alive);
        }

        handleAutoSpawn();
        syncWithServer();
    }
    /**
     * Renders the game scene.
     *
     * <p>The rendering process includes:</p>
     *
     * <ul>
     *   <li>Clearing the screen</li>
     *   <li>Rendering background layers</li>
     *   <li>Drawing map tiles</li>
     *   <li>Drawing objects and monsters</li>
     *   <li>Rendering the player</li>
     *   <li>Drawing the UI</li>
     * </ul>
     *
     * <p>The world rendering is affected by camera position and zoom.</p>
     */
    private void render() {
        // 1. ล้างหน้าจอ (วาดทับสีพื้นหลัง)
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        gc.setImageSmoothing(false);

        if (gameState == MENU_STATE) {
            menuUI.draw(gc);
            return;
        }

        // --- เริ่มต้นส่วนที่โดนซูม (World Space) ---
        gc.save();

        // คำนวณจุดกึ่งกลางการซูม
        gc.scale(zoomScale, zoomScale);

        // เลื่อนหน้าจอตามกล้อง (World Offset)
        gc.translate(-camX, -camY);

        // วาดทุกอย่างที่อยู่ใน "โลก"
        bg.drawBack(gc);
        tileM.draw(gc, player,this);

        for (DestructibleObject obj : objects) {
            if(obj.block.isWallLayer)obj.draw(gc, player, this);
        }
        for (DestructibleObject obj : objects) {
            if(!(obj.block.isWallLayer))obj.draw(gc, player, this);

        }
        for (Monster m : monsters) m.draw(gc, player);

        for (Player friend : otherPlayers.values()) friend.draw(gc);

        player.draw(gc);

        bg.drawSand(gc);

        if (hook != null) hook.drawFishingLine(gc, player, this);

        gc.restore();
        // --- สิ้นสุดส่วนที่โดนซูม ---
        // --- ส่วนที่ไม่โดนซูม (Screen Space / UI) ---
        gameUI.draw(gc); // วาด UI ทับด้านบนสุดด้วยขนาดปกติ
    }

    private void syncWithServer() {
        if (networkManager != null && networkManager.isConnected) {
            String packet = "MOVE:" + player.getPositionX() + ":" + player.getPositionY();
            networkManager.sendData(packet);
        }
    }

    private void handleAutoSpawn() {
        //spawnTimer++;
        if (spawnTimer >= SPAWN_INTERVAL) {
            //randomSpawnMonster();
            spawnTimer = 0;
        }
    }

    // --- Helper Methods ---
    /**
     * Converts the mouse position from screen coordinates
     * into world coordinates.
     *
     * <p>This conversion takes camera offset and zoom scaling
     * into account.</p>
     *
     * @return mouse position in world coordinates
     */
    public Point getPositionOnMouse() {

        double mx = input.getMouseX();
        double my = input.getMouseY();

        double worldX = (mx / zoomScale) + camX;
        double worldY = (my / zoomScale) + camY;

        return new Point((int)worldX, (int)worldY);
    }

    public void spawnMonsterFromNetwork(String id, String type, int x, int y) {
        // 1. เพิ่ม ID เข้าไปใน Set ทันทีเพื่อ "จอง" ไม่ให้แพ็กเก็ตถัดไปสั่งสร้างซ้ำ
        pendingMonsterIDs.add(id);

        Platform.runLater(() -> {
            try {
                // เช็คอีกรอบเพื่อความชัวร์ (เผื่อตัวมันถูกสร้างไปแล้วในจังหวะเสี้ยววินาที)
                boolean exists = monsters.stream().anyMatch(m -> id.equals(m.networkID));

                if (!exists) {
                    FishMonster m = new FishMonster(x, y, 10, 1, 50, 20, 1);
                    m.networkID = id;
                    m.alive = true;
                    monsters.add(m);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                // สำคัญ: สร้างเสร็จแล้ว (หรือพัง) ต้องเอาออกจากรายการจอง
                // เพื่อให้ในอนาคตถ้าตัวนี้ตายและเกิดใหม่ด้วย ID เดิม จะสามารถสร้างได้
                pendingMonsterIDs.remove(id);
            }
        });
    }

    public void updateRemotePlayer(String id, int x, int y) {
        otherPlayers.computeIfAbsent(id, k -> {
            System.out.println("New player joined: " + id);
            // Debug: เช็คว่าเพื่อนใหม่เข้าลิสต์ไหม
            Player join=new Player(x, y, 100, 4, 12, 20, 20, this);
            join.networkID=id;
            return join;
        });

        Player friend = otherPlayers.get(id);
        if (friend != null) {
            friend.setPositionX(x);
            friend.setPositionY(y);
        }
    }

    public void removeRemotePlayer(String id) {
        otherPlayers.remove(id);
    }



    public void interact() {
        Point mouseWorld = getPositionOnMouse();

        // 1. สร้างขอบเขตของเมาส์ (ใช้พิกัดในโลกของเกม)
        // ใน JavaFX เราใช้ Rectangle2D แทน Rectangle ของ AWT
        javafx.geometry.Rectangle2D mouseRect = new javafx.geometry.Rectangle2D(mouseWorld.x, mouseWorld.y, 1, 1);

        for (DestructibleObject obj : objects) {
            // 2. สร้าง Hitbox ของวัตถุ (ขนาดปกติคือ 48x48 ตามมาตรฐาน Tile)
            javafx.geometry.Rectangle2D objRect = new javafx.geometry.Rectangle2D(
                    obj.getPositionX(),
                    obj.getPositionY(),
                    Config.tileSize,
                    Config.tileSize
            );

        }
    }
    /**
     * Spawns a monster at a random location around the player.
     *
     * <p>The spawn location is determined using a random angle
     * and distance relative to the player's position.</p>
     *
     * <p>The method ensures that:</p>
     * <ul>
     *   <li>The spawn tile is water</li>
     *   <li>The position does not collide with walls</li>
     * </ul>
     */
    public boolean randomSpawnMonster() {

        int minRange = 30;
        int maxRange = 700;

        double angle = Math.random() * Math.PI * 2;
        double distance = minRange + (Math.random() * (maxRange - minRange));

        int targetX = player.getPositionX() + (int)(Math.cos(angle) * distance);
        int targetY = 560+20;

        FishMonster scout = new FishMonster(targetX, targetY, 10, 1, 50, 20, 1);

        boolean hitWall = scout.isColliding(targetX, targetY,false);

        int col = targetX / Config.tileSize;
        int row = targetY / Config.tileSize;

        if (col >= 0 && col < Config.mapTileNum.length &&
                row >= 0 && row < Config.mapTileNum[0].length) {

            boolean isInWater = Config.isWaterTile(col, row);

            if (!hitWall && isInWater) {

                monsters.add(new Plasom(targetX, targetY,this));
                return true; // spawn สำเร็จ
            }
        }

        return false; // spawn ไม่สำเร็จ
    }

    public void handleMonsterMoveFromNetwork(String id, int nx, int ny, double vVelo, int nSwim, boolean nJump) {
        FishMonster foundMonster = null;
        // 1. หาในลิสต์มอนสเตอร์ปัจจุบัน
        for (Monster m : monsters) {
            if (id.equals(m.networkID)) {
                if (m instanceof FishMonster) {
                    ((FishMonster) m).updateFromNetwork(nx, ny, vVelo, nSwim, nJump);
                    foundMonster=((FishMonster) m);
                }
                break;
            }
        }

        // 2. ถ้าไม่เจอในลิสต์ และ "ไม่ได้กำลังรอคิวสร้าง" ถึงจะสั่งสร้าง
        if (foundMonster != null) {
            foundMonster.updateFromNetwork(nx,ny,vVelo,nSwim,nJump);
        } else if (!pendingMonsterIDs.contains(id)) {
            // สั่งสร้างเฉพาะเมื่อไม่มีในลิสต์ และไม่มีในคิวรอสร้างเท่านั้น
            spawnMonsterFromNetwork(id, "FishMonster", nx, ny);
        }
    }

    public void loadLevel(String path) { tileM.loadMap(path, this); }

    public InputHandler getInput() {
        return input;
    }

    public void updateCamera() {

        double visibleWidth = Config.sizeWindowX / zoomScale;
        double visibleHeight = Config.sizeWindowY / zoomScale;

        double targetX = player.getPositionX() - visibleWidth / 2;
        double targetY = player.getPositionY() - visibleHeight / 2;
        targetX=Math.max(0,targetX);
        targetY=Math.max(0,targetY);
        targetY=Math.min(targetY,640-visibleHeight);

        targetX=Math.min(targetX,3200-visibleWidth);

        double smoothSpeed = 0.1;

        camX += (targetX - camX) * smoothSpeed;
        camY += (targetY - camY) * smoothSpeed;
    }

    // เพิ่มใน GamePanel.java
    public boolean hasBlockAt(int col, int row) {
        // 1. เช็คขอบแผนที่ (ป้องกัน IndexOutOfBounds)
        if (col < 0 || col >= Config.mapTileNum.length || row < 0 || row >= Config.mapTileNum[0].length) return false;

        // 2. เช็ค Tile พื้นหลัง (ถ้าไม่ใช่ 0 แปลว่ามีบล็อกพื้นฐาน/กำแพง)
        if (Config.mapTileNum[col][row] != 0) return true;

        // 3. เช็ค DestructibleObject ที่วางอยู่ (บล็อกที่ผู้เล่นวาง)
        for (DestructibleObject obj : objects) {
            if (obj.alive &&
                    obj.getPositionX() == col * Config.tileSize &&
                    obj.getPositionY() == row * Config.tileSize) {
                return true;
            }
        }
        return false;
    }
    public void resetGame() {
        // 1. ล้างข้อมูล Entity ทั้งหมด
        monsters.clear();
        objects.clear();
        otherPlayers.clear();
        pendingMonsterIDs.clear();
        waveManager=new WaveManager(this);
        networkManager.disconnect();
        // 2. รีเซ็ตตัวผู้เล่น (ตำแหน่ง, เลือด, ไอเทม)

        player = new Player(1600, 400, 100, 2, 15, 28, 20, this);
        setupGame(); // โหลดไอเทมเริ่มต้นใหม่

        // 3. โหลดแผนที่ใหม่ (เพื่อรีเซ็ตบล็อกที่ถูกทำลายไป)
        loadLevel("/maps/map03.txt");

        // 4. รีเซ็ตกล้อง
        camX = 0;
        camY = 0;

        System.out.println("Game Restarted!");
    }

}
