package server;

import server.core.ClientHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerMain {

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(1477);
        ExecutorService pool = Executors.newCachedThreadPool();
        System.out.println("Server is running . . . ");

        while (true) {
            Socket socket = serverSocket.accept();
            pool.submit(new ClientHandler(socket));
        }
    }
}
