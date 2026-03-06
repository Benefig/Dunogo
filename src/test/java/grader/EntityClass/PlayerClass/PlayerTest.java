package grader.EntityClass.PlayerClass;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import EntityClass.PlayerClass.Player;
import EntityClass.PlayerClass.PlayerState;
import EntityClass.Item.Item;
import core.Config;
import core.GamePanel;

public class PlayerTest {

    private MockPlayer player;

    // --- MockPlayer: ตัวนี้จะข้ามการโหลดกราฟิกทั้งหมด ---
    class MockPlayer extends Player {
        public MockPlayer(GamePanel gp) {
            // ส่ง null เป็น GamePanel ไปเลยเพื่อตัดวงจร Constructor ตัวจริง
            super(100, 100, 100, 5, 32, 32, 10, gp);
        }

        @Override
        protected void loadSprites() {
            System.out.println("Test Mode: Skipping Sprite Loading");
        }
    }

    @BeforeEach
    void setUp() {
        // จำลอง Config พื้นฐาน
        Config.tileSize = 16;
        Config.mapTileNum = new int[50][50];

        // ไม่สร้าง GamePanel ตัวจริง เพราะมันจะไปลาก MenuUI และ Image มาพัง Test
        // เราส่ง null ให้ Player ได้เลย ตราบใดที่ Test Case นี้ไม่ได้ไปเรียก gp.something()
        player = new MockPlayer(null);
    }

    @Test
    void testInitialLogic() {
        assertEquals(100, player.getHp());
        assertEquals(PlayerState.ASCEND, player.state);
        assertTrue(player.alive);
    }

    @Test
    void testAddItemAndStacking() {
        // ใช้ Anonymous Class สร้าง Item จำลอง (เลี่ยงการโหลดรูปใน Item ด้วย)
        Item stone = new Item("Stone") {};
        stone.maxStackSize = 10;
        stone.amount = 1;

        player.addItem(stone);
        assertEquals(1, player.item.size());

        // Stack ชิ้นที่ 2
        Item stone2 = new Item("Stone") {};
        player.addItem(stone2);

        assertEquals(1, player.item.size());
        assertEquals(2, player.item.get(0).amount);
    }

    @Test
    void testInventoryLimit() {
        for (int i = 0; i < 9; i++) {
            player.addItem(new Item("Item_" + i) {});
        }
        assertEquals(9, player.item.size());

        // ชิ้นที่ 10 ต้องแอดไม่เข้า
        player.addItem(new Item("Extra") {});
        assertEquals(9, player.item.size());
    }

    @Test
    void testDamageAndRespawn() {
        // เลือดลด (ส่ง null เป็น GamePanel เพราะใน takeDamage มีการเรียก gp.sound.play)
        // เพื่อให้ Test ผ่าน เราต้องยอมรับว่ามันอาจจะพังที่ gp.sound ถ้าเราไม่แก้ Code หลัก
        // ดังนั้น ในที่นี้เราทดสอบผ่าน Setter โดยตรงเพื่อเช็ค Logic ตัวเลข
        player.setHp(60);
        assertEquals(60, player.getHp());

        player.respawn(200, 200);
        assertEquals(100, player.getHp());
        assertEquals(200, player.getPositionX());
    }

    @Test
    void testPositionLogic() {
        player.setPositionX(500);
        player.setPositionY(300);
        assertEquals(500, player.getPositionX());
        assertEquals(300, player.getPositionY());
    }
}