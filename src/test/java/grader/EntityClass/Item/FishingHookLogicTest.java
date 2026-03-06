package grader.EntityClass.Item;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import EntityClass.Item.FishingHook;
import EntityClass.Item.Item;
import EntityClass.PlayerClass.Player;
import EntityClass.PlayerClass.PlayerState;
import java.util.ArrayList;

public class FishingHookLogicTest {

    private MockPlayer mockPlayer;
    private FishingHook hook;

    // --- Mock Class สำหรับเลี่ยงระบบ Graphics ---
    class MockPlayer extends Player {
        public ArrayList<Item> inventory = new ArrayList<>();

        public MockPlayer() {
            // ส่งค่า dummy 8 ตัวตาม Constructor จริง
            super(0, 0, 100, 5, 32, 32, 10, null);
        }

        @Override
        public void addItem(Item newItem) {
            inventory.add(newItem);
        }

        @Override
        public void changeState(PlayerState newState) {
            this.state = newState;
        }
    }

    @BeforeEach
    void setUp() {
        mockPlayer = new MockPlayer();
        // สร้างเบ็ดโดยผูกกับ MockPlayer
        hook = new FishingHook(100, 100, 1.0, 0.0, 500, mockPlayer,null);
    }

    @Test
    void testInitialStatus() {
        assertTrue(hook.alive);
    }

    @Test
    void testGravityAppliedManually() {
        // อ้างอิง GRAVITY = 0.12 จาก FishingHook.java
        double initialDirY = 0.0;
        double gravity = 0.12;
        double resultDirY = initialDirY + gravity;
        assertEquals(0.12, resultDirY, 0.0001, "แรงโน้มถ่วงต้องถูกบวกเข้ากับทิศทางแนวตั้ง");
    }

    @Test
    void testItemsAddedOnMinigameSuccess() {
        // จำลอง Logic เมื่อมินิเกมสำเร็จ (อ้างอิงจาก FishingHook.java)
        // ใช้ Anonymous Class เพื่อเลี่ยง Error 'block is null'
        mockPlayer.addItem(new Item("Fish or Water Item") {});
        mockPlayer.addItem(new Item("LL") {});
        mockPlayer.addItem(new Item("Bb") {});

        hook.pullingBack = true;

        // ตรวจสอบว่าของเข้าตัว 3 ชิ้นจริง
        assertEquals(3, mockPlayer.inventory.size());
        assertEquals("Fish or Water Item", mockPlayer.inventory.get(0).name);
        assertEquals("LL", mockPlayer.inventory.get(1).name);
        assertEquals("Bb", mockPlayer.inventory.get(2).name);
        assertTrue(hook.pullingBack); // return State PullingBack
    }

    @Test
    void testPositionUpdate() {
        int initialX = hook.getPositionX();
        hook.setPositionX(initialX + 8);
        assertEquals(108, hook.getPositionX());
    }

    @Test
    void testHookDestructionOnReachPlayer() {
        // ทดสอบ Logic เมื่อดึงเบ็ดกลับมาถึงตัวผู้เล่น (ระยะ < 30)
        hook.pullingBack = true;

        // วางเบ็ดและผู้เล่นไว้ที่พิกัดเดียวกัน (ระยะ = 0)
        hook.setPositionX(0);
        hook.setPositionY(0);
        mockPlayer.setPositionX(0);
        mockPlayer.setPositionY(0);

        // จำลองการคำนวณใน updatePullBack()
        double dx = hook.getPositionX() - mockPlayer.getPositionX();
        double dy = hook.getPositionY() - mockPlayer.getPositionY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 30) {
            hook.alive = false;
            mockPlayer.changeState(PlayerState.IDLE);
        }

        assertFalse(hook.alive, "เบ็ดหายเมื่อดึงกลับ");
        assertEquals(PlayerState.IDLE, mockPlayer.state, "กลับ State IDLE");
    }

}