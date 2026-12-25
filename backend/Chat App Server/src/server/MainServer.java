package server;

import auth.AuthService;

import java.io.IOException;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainServer {
    static void main() throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000);

        System.out.println("Server Started");

        ConnectionManager connectionManager = new ConnectionManager();
        AuthService authService = new AuthService();

        ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();

        MessageRouter messageRouter = new MessageRouter(connectionManager, authService);

        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();

                ClientHandler handler = new ClientHandler(clientSocket, connectionManager, messageRouter);

                pool.submit(handler);

            } catch (IOException e) {
                System.out.println("Error Connecting to client");
            }
        }
    }
}