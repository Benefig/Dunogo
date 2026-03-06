package Network;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class GameServer {
    public static Map<String, ClientHandler> clients = new ConcurrentHashMap<>();
    private static final int MAX_MONSTERS = 2;
    public static Map<String, MonsterState> monsters = new ConcurrentHashMap<>();

    public static void spawnMonster(String type, int x, int y) {
        // --- ส่วนที่เพิ่ม: เช็คจำนวนก่อนสร้าง ---
        if (monsters.size() >= 0) {
            //System.out.println("[SERVER] Spawn rejected: Max monster limit reached (" + MAX_MONSTERS + ")");
            return; // หยุดการทำงาน ไม่สร้างและไม่ Broadcast บอกใคร
        }
        // ------------------------------------

        String monsterID = "M_" + System.currentTimeMillis();
        monsters.put(monsterID, new MonsterState(monsterID, type, x, y));

        String message = "MONSTER_SPAWN:" + monsterID + ":" + type + ":" + x + ":" + y;
        broadcast(message, null);

        System.out.println("[SERVER] Spawned " + type + ". Current total: " + monsters.size());
    }
    public static void main(String[] args) {

        try (ServerSocket ss = new ServerSocket(1234)) {
            System.out.println("Server Started...");
            while (true) {
                Socket s = ss.accept();
                String id = "P_" + UUID.randomUUID().toString().substring(0,4);
                ClientHandler ch = new ClientHandler(s, id);
                clients.put(id, ch);
                new Thread(ch).start();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }


    public static void broadcast(String msg, String excludeId) {
        clients.forEach((id, ch) -> {
            if (!id.equals(excludeId)) ch.sendMessage(msg);
        });
    }

    public static void removeClient(String playerId) {
        clients.remove(playerId);
        broadcast("PLAYER_LEAVE:" + playerId, null);
        System.out.println("[SERVER] " + playerId + " disconnected.");
    }
}

