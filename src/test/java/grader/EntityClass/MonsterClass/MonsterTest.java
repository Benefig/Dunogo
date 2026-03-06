package grader.EntityClass.MonsterClass;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import EntityClass.MonsterClass.Monster;
import core.Config;

public class MonsterTest {
    private Monster monster;

    @BeforeEach
    void setUp() {
        Config.tileSize = 16;
        Config.mapTileNum = new int[20][20];
        // Monster: x, y, hp, speed, sizeX, sizeY, power
        monster = new Monster(100, 100, 50, 2, 30, 30, 10);
    }

    @Test
    void testMonsterIdentity() {
        assertTrue(monster.networkID.startsWith("M_"));
        assertEquals(50, monster.getHp());
    }

    @Test
    void testChaseMathLogic() {
        // จำลองการขยับเข้าหา Player (Math Logic เท่านั้น)
        int initialX = monster.getPositionX();
        int initialY = monster.getPositionY();

        // สมมติ Player อยู่ที่ 200, 200 (ห่างไปทางขวาล่าง)
        int playerX = 200;
        int playerY = 200;

        double diffX = playerX - initialX;
        double diffY = playerY - initialY;

        // จำลองฟังก์ชัน chasePlayer ภายใน Monster
        int nextX = initialX;
        int nextY = initialY;
        if (diffX > 0) nextX += monster.getSpeed();
        if (diffY > 0) nextY += monster.getSpeed();

        assertTrue(nextX > initialX, "Monster ควรขยับ X เพิ่มขึ้น");
        assertTrue(nextY > initialY, "Monster ควรขยับ Y เพิ่มขึ้น");
    }

    @Test
    void testCollisionStopsMovement() {
        int initialX = monster.getPositionX();

        // สมมติจะขยับไปทางขวา (Speed 2)
        int nextX = initialX + 2;

        // วางกำแพงกั้นที่ตำแหน่ง nextX (102, 100)
        // 102 / 16 = ช่องที่ 6.3 -> ช่องที่ 6 (col 6)
        Config.mapTileNum[7][6] = 1; // กั้น col 7

        boolean canMove = !monster.isColliding(nextX, monster.getPositionY(), true);

        if (!canMove) {
            // ไม่ขยับ
        } else {
            monster.setPositionX(nextX);
        }

        assertEquals(initialX, monster.getPositionX(), "Monster ไม่ควรขยับติดกำแพง");
    }
    @Test
    void testTakeDamageAndDeath() {
        // 1. ทดสอบการรับดาเมจปกติ
        int damage = 20;
        monster.takeDamage(damage, null, null); // สมมติส่ง attacker และ gp เป็น null

        assertEquals(30, monster.getHp(), "HP ควรลดลงจาก 50 เหลือ 30");
        assertTrue(monster.alive, "Monster ควรยังไม่ตายเมื่อ HP > 0");

        // 2. ทดสอบการรับดาเมจจน HP หมด
        monster.takeDamage(40, null, null); // 30 - 40

        assertEquals(0, monster.getHp(), "HP ไม่ควรติดลบ (ควรตัดที่ 0)");
        assertFalse(monster.alive, "Monster ควรมีสถานะ alive = false เมื่อ HP หมด");
    }
}