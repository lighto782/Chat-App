import java.net.*;

import protocol.Message;
import protocol.MessageFramer;
import protocol.MessageParser;
import protocol.MessageType;

void main() throws IOException {
    Scanner stdIn = new Scanner(System.in);
    System.out.print("Please Enter your username: ");
    String username = stdIn.nextLine();

    Socket server = new Socket("localhost", 5000);
    
    System.out.println("Connected to chat server!");

    DataOutputStream outputStream = new DataOutputStream(server.getOutputStream());
    DataInputStream inputStream = new DataInputStream(server.getInputStream());

    System.out.println("Logging in...");
    
    MessageFramer.sendFrame(outputStream, MessageParser.toJson(
            new Message(MessageType.LOGIN, username, null, null, null)
    ));

    Message response = MessageParser.fromJson(MessageFramer.readFrame(inputStream));
    
    if (response == null || response.getType() == null) {
        System.out.println("Login Failed");
        server.close();
        return;
    }

    switch (response.getType()) {
        case LOGIN_OK:
            System.out.println(response.getContent());
            break;
        case LOGIN_ERROR:
            System.out.println("Log is Unsuccessful, Reason: " + response.getContent());
            server.close();
            return;
        default:
            System.out.println("Unknown response, shutting down");
            server.close();
            return;
    }

    Runnable handleInput = () -> {
        Message message;
        while (true) {
            try {
                message = MessageParser.fromJson(MessageFramer.readFrame(inputStream));

                if (message == null || message.getType() == null) continue;

                switch (message.getType()) {
                    case USER_LIST -> System.out.println(Arrays.toString(message.getUsers()));
                    case NEW_MESSAGE ->
                        System.out.println(message.getSender() + "> " + message.getContent());
                    case ERROR ->
                        System.out.println("[Server Error] " + message.getContent());
                }
                System.out.print(">");
            } catch (IOException e) {
                System.out.println("Connection closed.");
                try {
                    server.close();
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
                System.exit(0);
            }
        }
    };

    Runnable handleOutput = () -> {
        String message;
        while (true) {
            System.out.print("> ");

            message = stdIn.nextLine();

            if (message.equals("/users")) {
                try {
                    MessageFramer.sendFrame(outputStream, MessageParser.toJson(
                            new Message(MessageType.GET_USERS, null, null, null, null)
                    ));
                } catch (IOException e) {
                    System.out.println("Failed to get online user list");
                }
            } else if (message.equals("/quit")) {
                try {
                    server.close();
                } catch (IOException e) {
                    System.out.println("Something bad happened");
                }
                break;
            } else if (message.startsWith("/msg ")) {
                String[] parts = message.split(" ", 3);
                if (parts.length < 3) {
                    System.out.println("Usage: /msg <user> <message>");
                } else {
                    try {
                        MessageFramer.sendFrame(outputStream, MessageParser.toJson(
                                new Message(MessageType.SEND_MESSAGE, username, parts[1], parts[2], null)
                        ));
                    } catch (IOException e) {
                        System.out.println("Failed to send message");
                    }
                }
            } else {
                System.out.println("Commands: /users | /msg <user> <message> | /quit");
            }
        }
    };

    new Thread(handleInput).start();
    new Thread(handleOutput).start();
}