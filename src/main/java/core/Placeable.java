package core; // หรือ package ที่คุณใช้เก็บพวกระบบจัดการ

public interface Placeable {
    /**
     * @param col คอลัมน์ที่ต้องการวาง
     * @param row แถวที่ต้องการวาง
     * @param gp ตัวแปร GamePanel เพื่อใช้เช็ค Object รอบๆ
     * @return true ถ้าวางได้, false ถ้าเงื่อนไขไม่ผ่าน
     */
    boolean canPlace(int col, int row, GamePanel gp);
}