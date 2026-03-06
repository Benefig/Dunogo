package grader.EntityClass.PlayerClass;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;

import EntityClass.Entity;
import EntityClass.DestructibleObject.DestructibleObject;
import EntityClass.Item.Item;
import core.Config;
import core.GamePanel;
import Network.NetworkManager;
import javafx.application.Platform;

import java.awt.Point;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

public class EntityTest {
    private Entity entity;
    private MockGamePanel mockGP;
    private MockNetworkManager mockNetwork;

    // 1. หลอก JavaFX ว่ามีการเริ่มระบบ Graphics แล้ว เพื่อให้โหลด Image ใน GamePanel ได้
    @BeforeAll
    static void initToolkit() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Toolkit อาจถูกเริ่มไปแล้วในเทสต์อื่น ไม่เป็นไร
        }
    }

    // 2. Mock NetworkManager ที่รับ gp จริงๆ เข้าไปเพื่อไม่ให้เกิด NPE
    class MockNetworkManager extends NetworkManager {
        public ArrayList<String> sentMessages = new ArrayList<>();

        public MockNetworkManager(GamePanel gp) {
            // ใช้ IP Dummy เพื่อไม่ให้ต่อออกเน็ตจริง
            super(gp, "127.0.0.1", 1234);
        }

        @Override
        public void sendData(String data) {
            // เก็บ Log ไว้เช็คดาเมจ
            sentMessages.add(data);
        }
    }

    // 3. Mock GamePanel
    class MockGamePanel extends GamePanel {
        public MockGamePanel() {
            // จะมีการเรียก super() และโหลด Resource จริงๆ
            // แต่จะไม่พังเพราะเราเรียก Platform.startup ไว้แล้ว
        }
    }

    @BeforeEach
    void setUp() {
        // ตั้งค่า Map สำหรับเทสต์
        Config.tileSize = 16;
        Config.mapTileNum = new int[][]{
                {1, 1, 1, 1, 1},
                {1, 0, 0, 0, 1},
                {1, 0, 4, 0, 1},
                {1, 1, 1, 1, 1}
        };

        try {
            // สร้าง GP และ Network แบบผูกกันเพื่อแก้ NPE
            mockGP = new MockGamePanel();
            mockNetwork = new MockNetworkManager(mockGP);

            // แทนที่ด้วย Mock ของเรา
            mockGP.networkManager = mockNetwork;
            mockGP.objects = new CopyOnWriteArrayList<>();
        } catch (Exception e) {
            // ป้องกัน Thread ของ Network ตัวจริงที่ค้างอยู่รบกวนการเทสต์
        }

        // สร้าง Entity: x, y, hp, speed, sizeX, sizeY, power
        entity = new Entity(16, 16, 100, 2, 10, 10, 5);
        entity.networkID = "test-001";
    }

    @Test
    void testDamageAndDeathLogic() {
        entity.applyDamageToEntity("test-001", 40);
        assertEquals(60, entity.getHp());

        entity.applyDamageToEntity("test-001", 60);
        assertEquals(0, entity.getHp());
        assertFalse(entity.alive, "Entity ควรจะตายเมื่อ HP เป็น 0");
    }

    @Test
    void testCollisionWithTiles() {
        // (0,0) เป็นกำแพง
        assertTrue(entity.isColliding(0, 0, false), "ควรชนกำแพงที่ 0,0");
        // (16,16) เป็นพื้นที่ว่าง
        assertFalse(entity.isColliding(16, 16, false), "ไม่ควรชนในที่ว่าง");
    }

    @Test
    void testPositionSetters() {
        entity.setPositionX(100);
        entity.setPositionY(200);
        assertEquals(100, entity.getPositionX());
        assertEquals(200, entity.getPositionY());
    }
}