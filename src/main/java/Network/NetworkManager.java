package Network;

import EntityClass.DestructibleObject.DestructibleObject;
import EntityClass.MonsterClass.FishMonster;
import EntityClass.MonsterClass.Monster;
import core.GamePanel;
import java.io.*;
import java.net.Socket;

public class NetworkManager {
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private GamePanel gp;
    public boolean isConnected = false;
    private String serverIP;

    public NetworkManager(GamePanel gp, String host, int port) {
        this.gp = gp;
        this.serverIP = host; // เก็บค่า IP Hamachi ที่ส่งมาจาก setupGame()

        new Thread(() -> {
            try {
                // พยายามต่อหา Host (ถ้าเราเป็น Client จะสำเร็จตรงนี้)
                connect(serverIP, port);
                gp.isHost = false;
            } catch (IOException e) {
                // ถ้าต่อไม่ติด แปลว่ายังไม่มีใครเปิดห้อง หรือเราคือคนเปิดห้องเอง
                System.err.println("Could not connect to " + serverIP + ". Starting Internal Server...");

                gp.isHost = true;
                startInternalServer(port);

                try {
                    Thread.sleep(1500); // ให้เวลา Server บูตเพิ่มขึ้นนิดนึงสำหรับ Network จริง
                    // สำหรับ Host: ให้ต่อเข้าตัวเองผ่าน 127.0.0.1 เสมอจะเสถียรกว่า
                    connect("127.0.0.1", port);
                } catch (Exception ex) {
                    System.err.println("Failed to bind Internal Server.");
                    isConnected = false;
                }
            }
        }).start();
    }

    private void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        isConnected = true;
        System.out.println("Connected to: " + host);
        startListening();
    }
    private void startInternalServer(int port) {
        new Thread(() -> {
            // เรียก Main ของ GameServer ที่เราเขียนไว้
            // ส่งอาร์กิวเมนต์เป็น Port เข้าไป (ถ้า GameServer รับค่า)
            GameServer.main(new String[]{});
        }).start();
    }
    private void startListening() {
        new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    parseMessage(line);
                }
            } catch (IOException e) { isConnected = false; }
        }).start();
    }

    private void parseMessage(String msg) {
        String[] data = msg.split(":");
        switch (data[0]) {
            case "PLAYER_DATA":
                // data[1]=id, data[2]=x, data[3]=y (พิกัดจาก MOVE)
                gp.updateRemotePlayer(data[1], Integer.parseInt(data[2]), Integer.parseInt(data[3]));
                break;
            case "PLAYER_LEAVE":
                gp.removeRemotePlayer(data[1]);
                break;
            case "MONSTER_SPAWN":
                // ตรวจสอบ Index ให้ดี (ถ้า Server ส่ง ID มาด้วย ID จะอยู่ที่ index 1)
                String mID = data[1];   // M_12345
                String mType = data[2]; // FishMonster
                int mx = Integer.parseInt(data[3]);
                int my = Integer.parseInt(data[4]);
                if (!gp.pendingMonsterIDs.contains(mID)) {
                    gp.spawnMonsterFromNetwork(mID, mType, mx, my);
                }

                break;
            case "M_move":
                String id = data[1];
                int nx = Integer.parseInt(data[2]);
                int ny = Integer.parseInt(data[3]);
                double vVelo = Double.parseDouble(data[4]);
                int nSwim = Integer.parseInt(data[5]);
                boolean nJump = Boolean.parseBoolean(data[6]);
                gp.handleMonsterMoveFromNetwork(id,nx,ny,vVelo,nSwim,nJump);
                break;
            case "M_DAMAGE":
                mID = data[1];
                int dmg = Integer.parseInt(data[2]);
                // Host หาตัวมอนสเตอร์ในลิสต์
                for (Monster m : gp.monsters) {
                    if (m.networkID.equals(mID)) {
                        m.applyDamageToEntity(mID,dmg); // หักเลือดที่เครื่อง Host
                        break;
                    }
                }
                for (DestructibleObject m : gp.objects) {
                    if (m.networkID.equals(mID)) {
                        m.applyDamageToEntity(mID,dmg); // หักเลือดที่เครื่อง Host
                        break;
                    }
                }
                break;
        }
    }

    public void sendData(String msg) {
        if (isConnected && out != null) out.println(msg);
    }
    public void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (Exception ignored) {}
    }
}