package Network;

import core.Config;

public class MonsterState {
    // --- ข้อมูลพื้นฐาน ---
    public String id, type;
    public double x, y;
    public int sizeX = 160, sizeY = 80; // ขนาดตาม FishMonster
    public int power = 1;
    public int speed = 1;

    // --- ฟิสิกส์ (ถอดมาจาก FishMonster) ---
    public double vVelo = 0;
    public double vRot = 0;
    public double squash = 1.0;
    public int swim = 1;
    public boolean isJumping = false;
    public int jumpCooldown = 0;

    // --- ค่าคงที่ (Constants) ---
    private final double GRAVITY = 0.05;
    private final double JUMP_FORCE = -6.0;
    private final double HORIZONTAL_BOOST = 3.0;

    public MonsterState(String id, String type, int x, int y) {
        this.id = id;
        this.type = type;
        this.x = x;
        this.y = y;
    }

    public void updateLogic() {
        // 1. เช็คสภาวะแวดล้อมบน Map (Server ต้องโหลด Map ไว้ที่ Config.mapTileNum)
        boolean onGround = isColliding(x, y + 1);
        boolean inWaterBody = inWater((int)x, (int)y + sizeY);
        boolean inWaterSurface = inWater((int)x, (int)y + 5);

        // 2. การตัดสินใจ (AI Decision)
        if (jumpCooldown <= 0 && inWaterBody) {
            // บน Server คุณอาจจะสุ่มกระโดด หรือเช็คระยะห่างจาก Player ที่ใกล้ที่สุด
            // ตัวอย่าง: สุ่มกระโดด 1% ต่อเฟรม
            if (Math.random() < 0.01) {
                startJump();
            }
        }

        if (!isJumping) {
            // เดินไปมาปกติ (Patrol)
            if (onGround || inWaterSurface) {
                if (isColliding(x + (swim * speed), y)) {
                    swim *= -1; // ชนกำแพงแล้วกลับด้าน
                }
                double moveSpeed = inWaterSurface ? speed * 4 : speed;
                x += (swim * moveSpeed);
            }
        }

        // 3. คำนวณฟิสิกส์ (Physics Engine)
        applyPhysics(inWaterSurface);

        // 4. คำนวณมุมหมุน (Visual Rotation) เพื่อส่งให้ Client
        double targetRot = 0;
        if (isJumping || !inWaterSurface) {
            targetRot = Math.atan2(vVelo, swim * speed * HORIZONTAL_BOOST);
        }
        vRot += (targetRot - vRot) * 0.2;

        if (jumpCooldown > 0) jumpCooldown--;
    }

    private void startJump() {
        isJumping = true;
        vVelo = JUMP_FORCE;
        jumpCooldown = 90;
    }

    private void applyPhysics(boolean inWater) {
        if (inWater) {
            vVelo *= 0.85; // แรงต้านน้ำ
            if (!isJumping || vVelo > 0) {
                vVelo -= 0.2; // แรงลอยตัว
                if (vVelo < -1.0) vVelo = -1.0;
            }
        } else {
            vVelo += GRAVITY; // แรงโน้มถ่วง
        }

        if (isJumping) {
            double nextX = x + (swim * speed * HORIZONTAL_BOOST);
            if (!isColliding(nextX, y)) {
                x = nextX;
            } else {
                swim *= -1; // ชนกำแพงกลางอากาศ
            }
            // *หมายเหตุ: การทำลายบล็อก (destroyEverythingItTouches)
            // ควรทำใน GameServer โดยเช็ค List ของ objects*
        }

        // การเคลื่อนที่แนวตั้งและการชน
        double moveY = Math.abs(vVelo);
        int dirY = (vVelo > 0) ? 1 : -1;
        for (int i = 0; i < (int)moveY; i++) {
            if (!isColliding(x, y + dirY)) {
                y += dirY;
            } else {
                if (vVelo > 0 && isJumping) {
                    squash = 0.5; // กระแทกพื้น
                    isJumping = false;
                }
                vVelo = 0;
                break;
            }
        }
        squash += (1.0 - squash) * 0.1;
    }

    // --- Helper Methods ---
    private boolean isColliding(double nx, double ny) {
        int col = (int) nx / Config.tileSize;
        int row = (int) ny / Config.tileSize;
        if (col < 0 || row < 0 || col >= Config.mapTileNum.length || row >= Config.mapTileNum[0].length) return true;
        int tile = Config.mapTileNum[col][row];
        return tile != 0 && tile != Config.WATER_TILE_ID;
    }

    private boolean inWater(int tx, int ty) {
        int col = tx / Config.tileSize;
        int row = ty / Config.tileSize;
        if (col < 0 || row < 0 || col >= Config.mapTileNum.length || row >= Config.mapTileNum[0].length) return false;
        return Config.mapTileNum[col][row] == Config.WATER_TILE_ID;
    }
}
