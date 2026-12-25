package server;

import auth.AuthService;
import protocol.ErrorCode;
import protocol.Message;
import protocol.MessageType;

import java.io.IOException;
import java.sql.SQLException;

public class MessageRouter {
    private final ConnectionManager connectionManager;
    private final AuthService authService;

    public MessageRouter(ConnectionManager connectionManager, AuthService authService) {
        this.connectionManager = connectionManager;
        this.authService = authService;
    }

    public void route(ClientHandler client, Message message) throws IOException {
        if (!client.isAuthenticated()) {
            if (message.getType() == MessageType.REGISTER) {
                handleRegister(client, message);
            } else if (message.getType() == MessageType.LOGIN){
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

    private void handleRegister(ClientHandler client, Message message) throws IOException {
        if (message.getSender() == null || message.getSender().isBlank() || message.getPassword() == null || message.getPassword().isBlank()) {
            client.sendMessage(Message.registerError(ErrorCode.INVALID_CREDENTIALS, "Username or password were not provided"));
        } else {
            try {
                if(!authService.registerUser(message.getSender(), message.getPassword())){
                    client.sendMessage(Message.registerError(ErrorCode.USERNAME_TAKEN, "Username already taken"));
                } else {
                    client.sendMessage(Message.registerOk());
                    System.out.println(client.getUsername() + " Registered");
                }
            } catch (SQLException e) {
                client.sendMessage(Message.error(ErrorCode.SERVER_ERROR, "Server error, try again an a bit"));
                System.err.println("DB error: " + e.getMessage());
            }
        }
    }

    private void handleLogin(ClientHandler client, Message message) throws IOException {
        if (message.getSender() == null || message.getSender().isBlank() || message.getPassword() == null || message.getPassword().isBlank()) {
            client.sendMessage(Message.loginError(ErrorCode.INVALID_CREDENTIALS, "Invalid username or password"));
        } else {
            try {
                Integer user_id = authService.logInUser(message.getSender(), message.getPassword());
                if (user_id == null) {
                    client.sendMessage(Message.loginError(ErrorCode.INVALID_CREDENTIALS, "Invalid Username or password"));
                } else if (!connectionManager.addClient(client, message.getSender())){
                    client.sendMessage(Message.loginError(ErrorCode.ALREADY_LOGGED_IN, "User Already logged in"));
                } else {
                    client.setUsername(message.getSender());
                    client.setUser_id(user_id);
                    client.sendMessage(Message.loginOk());
                    System.out.println(client.getUsername() + " Logged in");                }
            } catch (SQLException e) {
                client.sendMessage(Message.error(ErrorCode.SERVER_ERROR, "Server error, try again an a bit"));            }
        }
    }
}
