package grader.EntityClass.DestructibleObject;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import EntityClass.DestructibleObject.DestructibleObject;
import EntityClass.Block.BlockData;
import core.Config;

public class DestructibleObjectTest {

    private BlockData dummyBlock;
    private final int testX = 48;
    private final int testY = 96;
    private final int testDurability = 30;

    @BeforeAll
    public static void init() {
        // ตั้งค่า Flag เพื่อข้าม Logic JavaFX ใน GamePanel หรือส่วนอื่นๆ
        System.setProperty("testMode", "true");
        // กำหนดขนาด Tile พื้นฐานสำหรับการคำนวณตำแหน่ง
        Config.tileSize = 48;
        // จำลองแมพขนาดเล็กเพื่อเทส Side Effect การลบบล็อก
        Config.mapTileNum = new int[10][10];
    }

    @BeforeEach
    void setUp() {
        // สร้าง BlockData แบบ Dummy (ส่ง image เป็น null)
        // เพื่อป้องกัน Constructor ของ DestructibleObject ไปดึง Image จริง
        dummyBlock = new BlockData("Rock", null, null) {
            {
                this.durability = testDurability;
                this.hasCollision = true;
                this.image = null;
            }
        };
    }

    @Test
    void testConstructorAndState() {
        // สร้าง Object โดยใช้ Anonymous class เพื่อ Override จุดที่อาจพัง
        DestructibleObject obj = new DestructibleObject(testX, testY, dummyBlock);
        // 1. เทสการตั้งค่า HP ตั้งต้นจาก BlockData
        assertEquals(testDurability, obj.getHp());
        // 2. เทสการสร้าง NetworkID (ต้องตรงตาม Logic "obj" + x + y)
        assertEquals("obj4896", obj.networkID);
        // 3. เทสสถานะเริ่มต้น
        assertTrue(obj.alive);
    }

    @Test
    void testApplyDamageLogic() {
        DestructibleObject obj = new DestructibleObject(testX, testY, dummyBlock);

        // 1. รับดาเมจบางส่วน
        obj.applyDamageToEntity(obj.networkID, 10);
        assertEquals(20, obj.getHp());
        assertTrue(obj.alive);

        // 2. รับดาเมจจนตาย
        obj.applyDamageToEntity(obj.networkID, 25); // 20 - 25
        assertEquals(0, obj.getHp());
        assertFalse(obj.alive);
    }

    @Test
    void testMapTileCleanupOnDeath() {
        // สมมติวางวัตถุไว้ที่พิกัด (48, 96)
        // Index ในแมพจะเป็น [48/48][96/48] = [1][2]
        Config.mapTileNum[1][2] = 1; // สมมติว่ามีบล็อกขวางอยู่
        DestructibleObject obj = new DestructibleObject(48, 96, dummyBlock);
        // ทำลายวัตถุ
        obj.applyDamageToEntity(obj.networkID, 100);
        // ตรวจสอบว่าแมพถูกเซ็ตค่าเป็น 0 (ว่างเปล่า) หรือไม่
        assertEquals(0, Config.mapTileNum[1][2], "Tile ในแมพควรถูกลบออกเมื่อวัตถุพัง");
    }
}