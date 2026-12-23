package server;

import java.io.IOException;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainServer {
    static void main() throws IOException {
        ServerSocket serverSocket = new ServerSocket(5000);

        System.out.println("Server Started");

        ConnectionManager connectionManager = new ConnectionManager();

        ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor();

        MessageRouter messageRouter = new MessageRouter(connectionManager);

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