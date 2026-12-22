package server;

import java.io.IOException;
import java.net.*;

public class MainServer {
    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000);

        System.out.println("Server Started");

        ConnectionManager connectionManager = new ConnectionManager();

        while (true) {
            Socket clientSocket = serverSocket.accept();

            ClientHandler handler = new ClientHandler(clientSocket, connectionManager);

            new Thread(handler).start();
        }
    }
}