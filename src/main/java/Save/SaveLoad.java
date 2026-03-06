package Save;

import EntityClass.Block.BlockData;
import EntityClass.Block.BlockRegistry;
import EntityClass.DestructibleObject.DestructibleObject;
import core.GamePanel;

import java.io.*;
import java.util.Properties;

public class SaveLoad {
    GamePanel gp;

    public SaveLoad(GamePanel gp) {
        this.gp = gp;
    }

    public void save() {
        try (OutputStream output = new FileOutputStream("save.txt")) {
            Properties prop = new Properties();

            // 1. ยัดข้อมูลใส่ Properties (ต้องแปลงเป็น String)
            prop.setProperty("playerHP", String.valueOf(gp.player.getHp()));
            prop.setProperty("playerX", String.valueOf(gp.player.getPositionX()));
            prop.setProperty("playerY", String.valueOf(gp.player.getPositionY()));

            // ถ้ามีไอเทมเยอะๆ อาจต้องวนลูป
            // prop.setProperty("inventorySize", String.valueOf(gp.player.item.size()));
            saveObjects();
            // 2. บันทึกลงไฟล์
            prop.store(output, "Game Save Data");
            System.out.println("Saved successfully to save.txt");

        } catch (IOException io) {
            io.printStackTrace();
        }
    }
    public void saveObjects() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("objects.txt"))) {
            for (DestructibleObject obj : gp.objects) {
                // เซฟชื่อบล็อก (เช่น BoneWall), x, y
                String line = obj.block.name + "," + obj.getPositionX() + "," + obj.getPositionY();
                pw.println(line);
            }
            System.out.println("Objects saved!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void load() {
        try (InputStream input = new FileInputStream("save.txt")) {
            Properties prop = new Properties();

            // 1. โหลดไฟล์
            prop.load(input);

            // 2. ดึงค่ากลับมา (ต้องแปลงกลับจาก String เป็น int)
            gp.player.setHp(Integer.parseInt(prop.getProperty("playerHP")));
            gp.player.setPositionX(Integer.parseInt(prop.getProperty("playerX")));
            gp.player.setPositionY(Integer.parseInt(prop.getProperty("playerY")));
            loadObjects();
            System.out.println("Loaded successfully!");

        } catch (IOException ex) {
            System.out.println("No save file found.");
        }
    }
    public void loadObjects() {
        try (BufferedReader br = new BufferedReader(new FileReader("objects.txt"))) {
            String line;
            gp.objects.clear(); // ล้างของเก่า

            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                String blockName = data[0];
                int x = Integer.parseInt(data[1]);
                int y = Integer.parseInt(data[2]);

                // ค้นหาข้อมูลบล็อกที่ลงทะเบียนไว้
                BlockData blockData = BlockRegistry.blockMap.get(blockName);

                if (blockData != null) {
                    // สร้าง Object ใหม่และยัดใส่ list
                    System.out.println("DEBUG LOAD -> Name: " + blockName +
                            " | Collision: " + blockData.hasCollision +
                            " | Ladder: " + blockData.isLadder);
                    DestructibleObject newObj = new DestructibleObject(x, y, blockData);
                    gp.objects.add(newObj);
                }
            }
            System.out.println("Objects loaded successfully!");
        } catch (IOException e) {
            System.out.println("No object save found.");
        }
    }
}