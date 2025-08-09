// server/core/ClientHandler.java
package server.core;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ConnectionContext ctx = new ConnectionContext(); // کاربر لاگین‌شده و برد فعلی

    public ClientHandler(Socket socket) { this.socket = socket; }

    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String line;
            while ((line = in.readLine()) != null) {
                JsonObject req = JsonParser.parseString(line).getAsJsonObject();
                JsonObject res = CommandProcessor.process(req, ctx, socket.getInetAddress());
                out.println(res.toString());
            }
        } catch (Exception e) {
            System.out.println("Client disconnected");
        }
    }
}
