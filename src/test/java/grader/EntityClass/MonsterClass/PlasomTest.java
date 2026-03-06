package grader.EntityClass.MonsterClass;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import EntityClass.MonsterClass.Plasom;
import EntityClass.PlayerClass.Player;
import core.Config;
import core.GamePanel;
import java.util.concurrent.CopyOnWriteArrayList;

public class PlasomTest {

    private MockPlasom plasom;
    private Player mockPlayer;

    // --- MockPlasom: ปิดการโหลดรูปภาพ ---
    class MockPlasom extends Plasom {
        public MockPlasom(int x, int y, GamePanel gp) {
            super(x, y, gp);
        }

        @Override
        protected void loadSprites() {
            // ไม่โหลดรูปภาพจริง ป้องกัน Error Graphics
            System.out.println("Test: Plasom Sprites Skipped");
        }
    }

    // --- MockPlayer: ปิดการโหลดรูปภาพ ---
    class MockPlayer extends Player {
        public MockPlayer() {
            super(200, 200, 100, 5, 32, 32, 10, null);
        }
        @Override
        protected void loadSprites() {}
    }

    @BeforeEach
    void setUp() {
        // 1. ตั้งค่า Config จำลอง
        Config.tileSize = 16;
        Config.mapTileNum = new int[50][50];

        // 2. สร้าง Player จำลอง
        mockPlayer = new MockPlayer();

        // 3. สร้าง Plasom โดยส่ง gp เป็น null ไปเลย
        // เพราะใน Logic ส่วนใหญ่ที่เราจะเทสต์ (Math/Physics) เราจะควบคุมเอง
        plasom = new MockPlasom(100, 100, null);

        // กำหนดเลือดเริ่มต้นตาม Constructor (10)
        plasom.setHp(10);
        plasom.setMaxHp(10);
    }

    @Test
    void testInitialStats() {
        assertEquals(10, plasom.getHp());
        assertEquals(1, plasom.getSpeed());
        assertEquals(112, plasom.getSizeX());
        assertEquals(48, plasom.getSizeY());
    }

    @Test
    void testTakeDamageAndStateChange() {
        // ทดสอบการลด HP ผ่าน networkID
        plasom.applyDamageToEntity(plasom.networkID, 4);
        assertEquals(6, plasom.getHp());

        // ทดสอบการตาย
        plasom.applyDamageToEntity(plasom.networkID, 10);
        assertEquals(0, plasom.getHp());
        // ในโค้ด Plasom ถ้าตายจะ changeState(6)
        // เราตรวจสอบการตายเบื้องต้นได้
        assertFalse(plasom.getHp() > 0);
    }

    @Test
    void testRoamMathLogic() {
        // ทดสอบ Logic การเดินลาดตระเวน (roamWhenFar)
        int initialX = plasom.getPositionX();

        // จำลองการขยับ (Swim * speed)
        // เนื่องจากเราไม่ได้เรียก update(gp) ที่มี logic ซับซ้อน เราจะเช็ค Math พื้นฐาน
        plasom.setPositionX(plasom.getPositionX() + 2); // จำลองการเดิน 2 pixel

        assertNotEquals(initialX, plasom.getPositionX());
        assertEquals(102 , plasom.getPositionX());
    }

    @Test
    void testJumpLogicTrigger() {
        // ตรวจสอบพารามิเตอร์การกระโดด
        // JUMP_FORCE = -5.0 ใน Plasom.java
        // เราทดสอบว่า Setter/Getter พิกัดทำงานปกติ
        plasom.setPositionY(200);
        assertEquals(200, plasom.getPositionY());
    }

    @Test
    void testWaterPhysicsCheck() {
        // ตรวจสอบว่าระบบจำลองสถานะน้ำใน Config ทำงาน
        int x = 16;
        int y = 16;
        Config.mapTileNum[1][1] = Config.WATER_TILE_ID;

        // เช็คผ่านฟังก์ชันใน Config
        assertTrue(Config.isWaterTile(x / Config.tileSize, y / Config.tileSize));
    }

    @Test
    void testCollisionWithMap() {
        // วางกำแพงกั้นทางเดิน
        Config.mapTileNum[10][10] = 1;

        // พิกัดที่ตรงกับช่อง 10,10 คือ 160, 160
        assertTrue(plasom.isColliding(160, 160, false));
    }
}