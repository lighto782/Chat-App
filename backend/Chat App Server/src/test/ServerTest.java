import protocol.*;

static void check(boolean condition, String testName) {
    if (!condition) {
        throw new RuntimeException("FAIL: " + testName);
    }
    System.out.println("PASS: " + testName);
}

static Message sendAndReceive(DataOutputStream out, DataInputStream in, Message msg) throws IOException {
    MessageFramer.sendFrame(out, MessageParser.toJson(msg));
    return MessageParser.fromJson(MessageFramer.readFrame(in));
}


void main() throws IOException, InterruptedException {
    // Test #1: Unauthenticated Gate
    try (Socket s = new Socket("localhost", 5000)) {
        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        DataInputStream in = new DataInputStream(s.getInputStream());

        Message resp = sendAndReceive(out, in, Message.getUsers());
        check(
                resp != null && resp.getType() == MessageType.ERROR && resp.getErrorCode() == ErrorCode.NOT_AUTHENTICATED,
                "Unauthenticated GET_USERS rejected"
        );
    }

    // Test #2: Bad JSON
    try (Socket s = new Socket("localhost", 5000)) {
        DataOutputStream out = new DataOutputStream(s.getOutputStream());
        DataInputStream in = new DataInputStream(s.getInputStream());

        MessageFramer.sendFrame(out, "{bad json");
        Message resp = MessageParser.fromJson(MessageFramer.readFrame(in));
        check(
                resp != null && resp.getType() == MessageType.ERROR && resp.getErrorCode() == ErrorCode.INVALID_MESSAGE,
                "Bad JSON"
        );
    }

    // Test #3 and #4 and #5: Username Taken, and retry, both for register and login. Wrong password. Exchange message and open a third socket
    try (
        Socket a = new Socket("localhost", 5000);
        Socket b = new Socket("localhost", 5000)
        ) {
        DataOutputStream outa = new DataOutputStream(a.getOutputStream());
        DataInputStream ina = new DataInputStream(a.getInputStream());

        DataOutputStream outb = new DataOutputStream(b.getOutputStream());
        DataInputStream inb = new DataInputStream(b.getInputStream());

        Message respARegs = sendAndReceive(outa, ina, Message.register("Alice", "Alice"));

        Message respTakenRegs = sendAndReceive(outb, inb, Message.register("Alice", "Alice"));

        Message respBRegs = sendAndReceive(outb, inb, Message.register("Bob", "Bob"));

        // Test #3.a
        check(
                respARegs != null && respARegs.getType() == MessageType.REGISTER_OK,
                "Register"
        );

        // Test #3.b
        check(
                respTakenRegs != null && respTakenRegs.getType() == MessageType.REGISTER_ERROR && respTakenRegs.getErrorCode() == ErrorCode.USERNAME_TAKEN,
                "Already taken username rejected"
        );

        // Test #3.c
        check(
                respBRegs != null && respBRegs.getType() == MessageType.REGISTER_OK,
                "Retry after USERNAME_TAKEN"
        );

        Message respAWrong = sendAndReceive(outa, ina, Message.login("Alice", "Wrong password"));

        Message respA = sendAndReceive(outa, ina, Message.login("Alice", "Alice"));

        Message respLogged = sendAndReceive(outb, inb, Message.login("Alice", "Alice"));

        Message respB = sendAndReceive(outb, inb, Message.login("Bob", "Bob"));

        // Test #4.a
        check(
                respAWrong != null && respAWrong.getType() == MessageType.LOGIN_ERROR && respAWrong.getErrorCode() == ErrorCode.INVALID_CREDENTIALS,
                "login with wrong password"
        );

        // Test #4.b
        check(
            respA != null && respA.getType() == MessageType.LOGIN_OK,
            "login"
        );

        // Test #4.c
        check(
            respLogged != null && respLogged.getType() == MessageType.LOGIN_ERROR && respLogged.getErrorCode() == ErrorCode.ALREADY_LOGGED_IN,
            "Already logged in user rejected"
        );

        // Test #4.d
        check(
                respB != null && respB.getType() == MessageType.LOGIN_OK,
                "Retry after USERNAME_TAKEN"
        );

        String message = "Hi Bob";

        MessageFramer.sendFrame(outa, MessageParser.toJson(Message.sendMessage("Bob", message)));

        Message respMsg = MessageParser.fromJson(MessageFramer.readFrame(inb));

        // Test #5.a
        check(
                respMsg != null && respMsg.getType() == MessageType.NEW_MESSAGE && respMsg.getSender().equals("Alice") && respMsg.getContent().equals("Hi Bob"),
                "Message exchange"
        );
    }

    Thread.sleep(100);
    try (Socket checker = new Socket("localhost", 5000)) {
        DataOutputStream out = new DataOutputStream(checker.getOutputStream());
        DataInputStream in = new DataInputStream(checker.getInputStream());

        Message respRegs = sendAndReceive(out, in ,Message.register("checker", "checker"));
        Message respLogin = sendAndReceive(out, in ,Message.login("checker", "checker"));
        Message resp = sendAndReceive(out, in, Message.getUsers());

        String[] expectedUsers = new String[1];
        expectedUsers[0] = "checker";

        // Test # 5.b
        check(
                respLogin!= null && respLogin.getType() == MessageType.LOGIN_OK && resp != null && resp.getType() == MessageType.USER_LIST && Arrays.equals(resp.getUserList(), expectedUsers),
                "Userlist updates after clients are closed"
        );

    }
}