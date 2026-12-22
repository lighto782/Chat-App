package server;

import java.io.*;
import java.net.Socket;

import protocol.Message;
import protocol.MessageFramer;
import protocol.MessageParser;
import protocol.MessageType;

public class ClientHandler implements Runnable {
    private final Socket client;
    private final ConnectionManager connectionManager;
    private String username;

    private final DataInputStream input;
    private final DataOutputStream output;


    public ClientHandler(Socket clientSocket, ConnectionManager connectionManager) throws IOException {
        client = clientSocket;
        this.connectionManager = connectionManager;
        input = new DataInputStream(client.getInputStream());
        output = new DataOutputStream(client.getOutputStream());
    }

    public synchronized void sendMessage(Message message) throws IOException {
        MessageFramer.sendFrame(output, MessageParser.toJson(message));
    }

    @Override
    public void run() {
        boolean registered = false;
        try {
            Message loginPacket = MessageParser.fromJson(MessageFramer.readFrame(input));

            if (loginPacket != null && loginPacket.getType() == MessageType.LOGIN) {
                username = loginPacket.getSender();
            }

            if (username == null || username.isBlank()) {
                sendMessage(new Message(MessageType.LOGIN_ERROR, null, null, "Invalid username.", null));
                return;
            } else if (!connectionManager.addClient(this, username)) {
                sendMessage(new Message(MessageType.LOGIN_ERROR, null, null, "Username Already Taken, Connection closed.", null));
                return;
            } else {
                sendMessage(new Message(MessageType.LOGIN_OK, null, null, "Login Successful", null));
                registered = true;
                System.out.println(username + " connected");
            }

            while (true) {
                Message message = MessageParser.fromJson(MessageFramer.readFrame(input));
                if (message == null || message.getType() == null) continue;
                switch (message.getType()) {
                    case GET_USERS ->
                            sendMessage(new Message(MessageType.USER_LIST, null, null, null, connectionManager.getActiveUsers()));
                    case SEND_MESSAGE -> {
                        if (message.getReceiver() != null && message.getContent() != null) {
                            ClientHandler target = connectionManager.getClient(message.getReceiver());
                            if (target == null) {
                                sendMessage(new Message(MessageType.ERROR, null, null, "User not found or offline", null));
                            } else {
                                try {
                                    target.sendMessage(new Message(MessageType.NEW_MESSAGE, this.username, target.username, message.getContent(), null));
                                } catch (IOException e) {
                                    sendMessage(new Message(MessageType.ERROR, null, null, "Failed to deliver message", null));
                                }
                            }
                        }
                    }
                    default ->
                            sendMessage(new Message(MessageType.ERROR, null, null, "Unsupported message type", null));

                }
            }

        } catch (EOFException _) {
        } catch (IOException e) {
            System.out.println("Client connection error: " + e.getMessage());

        } finally {
            if (registered) {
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