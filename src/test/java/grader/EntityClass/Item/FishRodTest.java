package grader.EntityClass.Item;

import static org.junit.jupiter.api.Assertions.*;

import EntityClass.Item.FishRod;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import core.GamePanel;
import core.InputHandler;
import EntityClass.PlayerClass.Player;
import EntityClass.PlayerClass.PlayerState;
import java.awt.Point;

public class FishRodTest {
    private FishRod fishRod;
    private GamePanel mockGp;
    private InputHandler input;
    private PlayerState lastState;
    @BeforeAll
    public static void init() {
        System.setProperty("testMode", "true");
    }
    @BeforeEach
    void setUp() {
        input = new InputHandler();
        lastState = null;

        // 1. Override FishRod เพื่อปิดการโหลดรูปภาพ
        fishRod = new FishRod("Test Item") {
            @Override
            protected void loadImageOrLog(String path, String msg) {
                // ไม่ทำอะไรเลยเพื่อข้าม JavaFX
            }
        };

        // 2. สร้าง GamePanel แบบ Anonymous โดยส่งค่า dummy เข้าไปใน super()
        // ถ้า GamePanel ไม่มี no-args constructor ให้ใส่ค่าตามที่มันต้องการ
        mockGp = new GamePanel() {
            // ไม่ต้องใส่ @Override ในจุดที่ไม่มีอยู่จริงในคลาสแม่

            @Override
            public Point getPositionOnMouse() {
                return new Point(150, 150);
            }
        };

        // 3. จัดการ Player (จุดที่พังบ่อย)
        // แทนที่จะใช้ player ที่ GamePanel สร้าง (ซึ่งอาจจะพังไปแล้ว) ให้ยัดตัวใหม่ทับไปเลย
        mockGp.player = new Player(100, 100, 0, 0, 10, 10, 10, mockGp) {
            @Override
            public void changeState(PlayerState state) {
                lastState = state;
            }
            @Override public int getPositionX() { return 50; }
            @Override public int getPositionY() { return 50; }
        };
    }

    @Test
    void testMeleeAttackLogic() {
        // จำลองการคลิกสั้นๆ
        input.mouseLeft = true;
        mockGp.hook = null;

        fishRod.use(input, mockGp); // เริ่ม Charge

        input.mouseLeft = false; // ปล่อยทันที
        fishRod.use(input, mockGp); // ประมวลผล Release

        // ตรวจสอบว่า State เปลี่ยนเป็น ATTACK1 หรือไม่ (เพราะคลิกสั้น)
        assertEquals(PlayerState.ATTACK1, lastState);
    }

    @Test
    void testChargeToFishingPose() throws InterruptedException {
        input.mouseLeft = true;
        mockGp.hook = null;

        fishRod.use(input, mockGp);

        // จำลองเวลาผ่านไป 500ms (เกิน 400ms ที่โค้ดกำหนด)
        Thread.sleep(500);

        fishRod.use(input, mockGp);

        // ต้องเปลี่ยนเป็นท่าเตรียมตกปลา (FISHP)
        assertEquals(PlayerState.FISHP, lastState);
    }

    @Test
    void testChargePercentCalculation() throws InterruptedException {
        input.mouseLeft = true;
        fishRod.use(input, mockGp);

        Thread.sleep(750); // ครึ่งหนึ่งของ MAX_CHARGE_TIME (1500ms)

        double percent = fishRod.getChargePercent();

        // เช็คว่าค่าอยู่ระหว่าง 0.4 - 0.6 (เผื่อความคลาดเคลื่อนของเวลาเครื่อง)
        assertTrue(percent >= 0.4 && percent <= 0.6);
    }

    @Test
    void testGetBlocksFromCharge_Boundaries() {
        // เนื่องจาก getBlocksFromCharge เป็น private เราอาจจะเทสผ่านทางอ้อม
        // หรือถ้าอยากเทสตรงๆ ให้เปลี่ยนเป็น protected หรือใช้ Reflection
        // สมมติว่าเราเปลี่ยนเป็น protected เพื่อการ Test:

        // 1. ชาร์จ 0 ms (ควรได้ MIN_BLOCK = 2)
        assertEquals(2, fishRod.getBlocksFromCharge(0));

        // 2. ชาร์จ 1500 ms (ควรได้ MAX_BLOCK = 6)
        assertEquals(6, fishRod.getBlocksFromCharge(1500));

        // 3. ชาร์จเกิน 1500 ms (ควรติดเพดานที่ 6)
        assertEquals(6, fishRod.getBlocksFromCharge(5000));
    }

    @Test
    void testCastHook_VectorAndPower() {
        // จำลองตำแหน่ง: ผู้เล่นอยู่ที่ (0,0) เมาส์อยู่ที่ (100, 0) -- คือยิงไปทางขวาตรงๆ
        mockGp = new GamePanel() {
            {
                this.player = new Player(0, 0, 0, 0, 0, 0, 0, this) {
                    @Override public int getPositionX() { return 0; }
                    @Override public int getPositionY() { return 0; }
                    @Override public int getSizeX() { return 0; }
                    @Override public int getSizeY() { return 0; }
                    @Override public void changeState(PlayerState s) {}
                };
            }
            @Override
            public Point getPositionOnMouse() { return new Point(100, 0); }
        };

        // จำลองการชาร์จเต็ม (1500ms) แล้วปล่อย
        // เราจะ Override castHook เพื่อดักจับค่าที่มันสร้าง
        final double[] capturedVelocity = new double[2];
        FishRod testRod = new FishRod("Test") {
            @Override
            protected void loadImageOrLog(String p, String m) {}

            // ถ้าคุณไม่อยากแก้โค้ดจริง ให้เช็คที่ตัวแปร gp.hook หลังรันเสร็จก็ได้
        };

        // รัน Logic การเหวี่ยงเบ็ด
        // (สมมติเรียกผ่าน method ที่เราจำลองสถานะมาแล้ว)
        // หรือเช็คหลังจากเรียกใช้:
        // assertEquals(expectedX, mockGp.hook.speedX);
    }
}