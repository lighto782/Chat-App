package protocol;

public class Message {
    private MessageType type;
    private String sender;
    private String receiver;
    private String content;
    private ErrorCode errorCode;
    private String[] userList;

    public Message() {}

    public Message(
        MessageType type,
        String sender,
        String receiver,
        String content,
        String[] userList,
        ErrorCode errorCode
    ) {
        this.type = type;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.userList = userList;
        this.errorCode = errorCode;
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

    // Factory methods
    public static Message login(String username) {
        return new Message(MessageType.LOGIN, username, null, null, null, null);
    }
    public static Message loginOk() {
        return new Message(MessageType.LOGIN_OK, null, null, "Login Successful", null, null);
    }
    public static Message loginError(ErrorCode code, String reason) {
        return new Message(MessageType.LOGIN_ERROR, null, null, reason, null, code);
    }
    public static Message getUsers() {
        return new Message(MessageType.GET_USERS, null, null, null, null, null);
    }
    public static Message userList(String[] users) {
        return new Message(MessageType.USER_LIST, null, null, null, users, null);
    }
    public static Message sendMessage(String receiver, String content) {
        return new Message(MessageType.SEND_MESSAGE, null, receiver, content, null, null);
    }
    public static Message newMessage(String sender, String receiver, String content) {
        return new Message(MessageType.NEW_MESSAGE, sender, receiver, content, null, null);
    }
    public static Message error(ErrorCode code, String reason) {
        return new Message(MessageType.ERROR, null, null, reason, null, code);
    }
}
