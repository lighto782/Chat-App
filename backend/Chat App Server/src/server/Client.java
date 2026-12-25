import java.net.*;

import protocol.Message;
import protocol.MessageFramer;
import protocol.MessageParser;
import protocol.MessageType;


void main() throws IOException {
    Socket server = new Socket("localhost", 5000);
    DataOutputStream outputStream = new DataOutputStream(server.getOutputStream());
    DataInputStream inputStream = new DataInputStream(server.getInputStream());

    System.out.println("Connected to chat server!");

    Scanner stdIn = new Scanner(System.in);
    System.out.print("1. Login\n2. Register\n> ");
    int choice = Integer.parseInt(stdIn.nextLine());

    System.out.print("Please enter your username: ");
    String username = stdIn.nextLine();
    System.out.print("Please enter your password: ");
    String password = stdIn.nextLine();

    Message response;

    if (choice == 2) {
        System.out.println("Registering...");
        MessageFramer.sendFrame(outputStream, MessageParser.toJson(Message.register(username, password)));
        Message respRegs = MessageParser.fromJson(MessageFramer.readFrame(inputStream));

        if (respRegs == null || respRegs.getType() == null) {
            System.out.println("Login Failed");
            server.close();
            return;
        }
        switch (respRegs.getType()) {
            case REGISTER_OK:
                System.out.println("Registered successfully!");
                break;
            case REGISTER_ERROR:
                System.out.println("Register unsuccessful, reason: " + respRegs.getContent());
                server.close();
                return;
            default:
                System.out.println("Unknown response, shutting down");
                server.close();
                return;
        }
    } else if (choice != 1) {
        System.out.println("Bad input");
        server.close();
        return;
    }

    System.out.println("Logging in...");
    MessageFramer.sendFrame(outputStream, MessageParser.toJson(Message.login(username, password)));
    response = MessageParser.fromJson(MessageFramer.readFrame(inputStream));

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
                    case USER_LIST -> System.out.println(Arrays.toString(message.getUserList()));
                    case NEW_MESSAGE ->
                        System.out.println(message.getSender() + "> " + message.getContent());
                    case ERROR ->
                        System.out.println("[Server Error] " + message.getContent());
                }
                System.out.print("> ");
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
                    MessageFramer.sendFrame(outputStream, MessageParser.toJson(Message.getUsers()));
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
                        MessageFramer.sendFrame(outputStream, MessageParser.toJson(Message.sendMessage(parts[1], parts[2])));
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