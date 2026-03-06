package Network;

import java.io.*;
import java.net.*;

public class ClientHandler implements Runnable {
    private Socket socket;
    private String playerId;
    private PrintWriter out;
    private BufferedReader in;

    public ClientHandler(Socket socket, String playerId) {
        this.socket = socket;
        this.playerId = playerId;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // แจ้ง ID ให้ Client ทราบ (ถ้าจำเป็น)
            sendMessage("SET_ID:" + playerId);

            String line;
            while ((line = in.readLine()) != null) {
                // จัดการข้อความที่ส่งมาจาก Client
                handlePacket(line);
            }
        } catch (IOException e) {
            // ตัดการเชื่อมต่อ
        } finally {
            GameServer.removeClient(playerId);
            try { socket.close(); } catch (IOException e) {}
        }
    }

    private void handlePacket(String msg) {
        String[] data = msg.split(":");
        String command = data[0];

        switch (command) {
            case "M_move":
                GameServer.broadcast("M_move"+":"+data[1]+":"+data[2]+":"+data[3]+":"+data[4]+":"+data[5]+":"+data[6],playerId);
                break;
            case "MOVE":
                // ส่งพิกัดผู้เล่นคนนี้ให้คนอื่นเห็น
                // MOVE:x,y,0 -> PLAYER_DATA:ID:x,y,0
                GameServer.broadcast("PLAYER_DATA:" + playerId + ":" + data[1]+":"+data[2], playerId);
                break;

            case "REQUEST_SPAWN":
                // เมื่อ Client ร้องขอการเกิดมอนสเตอร์ (เช่น สุ่มเจอในเขตตัวเอง)
                // REQUEST_SPAWN:FishMonster:x:y
                String type = data[1];
                int x = Integer.parseInt(data[2]);
                int y = Integer.parseInt(data[3]);
                GameServer.spawnMonster(type, x, y);
                break;

            case "CHAT":
                GameServer.broadcast("CHAT:" + playerId + ": " + data[1], null);
                break;
            case "M_DAMAGE":
                GameServer.broadcast(msg,null);
                break;
        }
    }

    public void sendMessage(String msg) {
        if (out != null) out.println(msg);
    }

    public void toAllPlayer(String msg){GameServer.broadcast(msg,playerId);}
}