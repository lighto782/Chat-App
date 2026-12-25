package server;

import java.io.*;
import java.net.Socket;

import protocol.*;

public class ClientHandler implements Runnable {
    private final Socket client;
    private final ConnectionManager connectionManager;
    private final MessageRouter messageRouter;

    private String username;
    private Integer user_id;

    private final DataInputStream input;
    private final DataOutputStream output;


    public ClientHandler(Socket clientSocket, ConnectionManager connectionManager, MessageRouter messageRouter) throws IOException {
        client = clientSocket;
        this.connectionManager = connectionManager;
        this.messageRouter = messageRouter;
        input = new DataInputStream(client.getInputStream());
        output = new DataOutputStream(client.getOutputStream());
    }

    public synchronized void sendMessage(Message message) throws IOException {
        MessageFramer.sendFrame(output, MessageParser.toJson(message));
    }

    public boolean isAuthenticated() {
        return username != null;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Integer getUser_id() {
        return user_id;
    }

    public void setUser_id(Integer user_id) {
        this.user_id = user_id;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Message message = MessageParser.fromJson(MessageFramer.readFrame(input));
                if (message == null || message.getType() == null) {
                    sendMessage(Message.error(ErrorCode.INVALID_MESSAGE, "Invalid Message"));
                } else {
                    messageRouter.route(this, message);
                }
            }

        } catch (EOFException _) {
        } catch (IOException e) {
            System.out.println("Client connection error: " + e.getMessage());

        } finally {
            if (username != null) {
                connectionManager.removeClient(username, this);
            }

            try {
                client.close();
            } catch (IOException e) {
                System.out.println("Error");
            }

            System.out.println(username + " disconnected.");
        }

    }
}