package server;

import protocol.ErrorCode;
import protocol.Message;
import protocol.MessageType;

import java.io.IOException;

public class MessageRouter {
    private final ConnectionManager connectionManager;

    public MessageRouter(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public void route(ClientHandler client, Message message) throws IOException {
        if (!client.isAuthenticated()) {
            if (message.getType() == MessageType.LOGIN){
                handleLogin(client, message);
            } else { client.sendMessage(Message.error(ErrorCode.NOT_AUTHENTICATED, "Please log in first"));}
        } else {
            switch (message.getType()) {
                case GET_USERS ->
                        client.sendMessage(Message.userList(connectionManager.getActiveUsers()));
                case SEND_MESSAGE -> {
                    if (message.getReceiver() != null && message.getContent() != null) {
                        ClientHandler target = connectionManager.getClient(message.getReceiver());
                        if (target == null) {
                            client.sendMessage(Message.error(ErrorCode.USER_OFFLINE, "User not found or offline"));
                        } else {
                            try {
                                target.sendMessage(Message.newMessage(client.getUsername(), target.getUsername(), message.getContent()));
                            } catch (IOException e) {
                                client.sendMessage(Message.error(ErrorCode.DELIVERY_FAILED, "Failed to deliver message"));
                            }
                        }
                    } else {
                        client.sendMessage(Message.error(ErrorCode.MISSING_FIELDS, "Invalid Message content or receiver"));
                    }
                }
                default ->
                        client.sendMessage(Message.error(ErrorCode.UNSUPPORTED_TYPE, "Unsupported message type"));

            }
        }
    }

    private void handleLogin(ClientHandler client, Message message) throws IOException {
        if (message.getSender() == null || message.getSender().isBlank()) {
            client.sendMessage(Message.loginError(ErrorCode.INVALID_USERNAME, "Invalid username"));
        } else if (!connectionManager.addClient(client, message.getSender())) {
            client.sendMessage(Message.loginError(ErrorCode.USERNAME_TAKEN, "Username Already Taken"));
        } else {
            client.setUsername(message.getSender());
            client.sendMessage(Message.loginOk());
            System.out.println(client.getUsername() + " Logged in");
        }
    }
}
