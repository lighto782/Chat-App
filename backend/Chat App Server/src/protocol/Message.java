package protocol;

public class Message {
    private MessageType type;
    private String sender;
    private String receiver;
    private String content;
    private ErrorCode errorCode;
    private String[] userList;
    private String password;

    public Message() {}

    public Message(
        MessageType type,
        String sender,
        String receiver,
        String content,
        String[] userList,
        ErrorCode errorCode,
        String password
    ) {
        this.type = type;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.userList = userList;
        this.errorCode = errorCode;
        this.password = password;
    }

    public MessageType getType() {
        return type;
    }

    public String getSender() {
        return sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public String getContent() {
        return content;
    }

    public String[] getUserList() {
        return userList;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getPassword() {
        return password;
    }

    // Factory methods

    public static Message register(String username, String password) {
        return new Message(MessageType.REGISTER, username, null, null, null, null, password);
    }

    public static Message registerOk() {
        return new Message(MessageType.REGISTER_OK, null, null, "Register Successful", null, null, null);
    }

    public static Message registerError(ErrorCode code, String reason) {
        return new Message(MessageType.REGISTER_ERROR, null, null, reason, null, code, null);
    }

    public static Message login(String username, String password) {
        return new Message(MessageType.LOGIN, username, null, null, null, null, password);
    }
    public static Message loginOk() {
        return new Message(MessageType.LOGIN_OK, null, null, "Login Successful", null, null, null);
    }
    public static Message loginError(ErrorCode code, String reason) {
        return new Message(MessageType.LOGIN_ERROR, null, null, reason, null, code, null);
    }
    public static Message getUsers() {
        return new Message(MessageType.GET_USERS, null, null, null, null, null, null);
    }
    public static Message userList(String[] users) {
        return new Message(MessageType.USER_LIST, null, null, null, users, null, null);
    }
    public static Message sendMessage(String receiver, String content) {
        return new Message(MessageType.SEND_MESSAGE, null, receiver, content, null, null, null);
    }
    public static Message newMessage(String sender, String receiver, String content) {
        return new Message(MessageType.NEW_MESSAGE, sender, receiver, content, null, null, null);
    }
    public static Message error(ErrorCode code, String reason) {
        return new Message(MessageType.ERROR, null, null, reason, null, code, null);
    }
}
