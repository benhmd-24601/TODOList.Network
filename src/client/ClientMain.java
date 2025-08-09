package client;

import client.core.UdpListener;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 1477);
        BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("Enter command : ");
            String cmd = scanner.nextLine();
            if (cmd.equals("exit")) break;

            String[] parts = cmd.split(" ");
            JsonObject request = new JsonObject();

            if (parts[0].equals("register")) {
                request.addProperty("action", "register");
                request.addProperty("username", parts[1]);
                request.addProperty("password", parts[2]);
            } else if (parts[0].equals("login")) {
                request.addProperty("action", "login");
                request.addProperty("username", parts[1]);
                request.addProperty("password", parts[2]);
            } else {
                System.out.println("Invalid command.");
                continue;
            }

            // ارسال درخواست به سرور
            out.println(request.toString());

            // دریافت پاسخ از سرور
            String response = in.readLine();
            System.out.println("Server response : " + response);

            // بررسی وضعیت ورود (login) از سرور
            JsonObject responseJson = JsonParser.parseString(response).getAsJsonObject();
            String status = responseJson.get("status").getAsString();
            if ("success".equals(status)) {
                System.out.println("Login successful!");

                // راه‌اندازی پورت UDP و شروع نخ Listener
                int udpPort = 50000 + (int)(Math.random() * 10000); // پورت UDP تصادفی
                new Thread(new UdpListener(udpPort)).start(); // شروع نخ برای گوش دادن به پیام‌ها

                // ثبت پورت UDP در سرور
                JsonObject udpRequest = new JsonObject();
                udpRequest.addProperty("action", "register_udp");
                udpRequest.addProperty("port", udpPort);
                out.println(udpRequest.toString());
            }
        }

        socket.close();
    }
}
