package protocol;

public class Message {
    private MessageType type;
    private String sender;
    private String receiver;
    private String content;
    private String[] users;

    public Message() {}

    public Message(
        MessageType type,
        String sender,
        String receiver,
        String content,
        String[] users
    ) {
        this.type = type;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.users = users;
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

    public String[] getUsers() {
        return users;
    }
}
