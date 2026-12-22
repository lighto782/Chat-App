package protocol;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

public class MessageParser {
    private static final Gson gson = new Gson();

    public static String toJson(Message message) {
        return gson.toJson(message);
    }

    public static Message fromJson(String json) {
        try {
            return gson.fromJson(json, Message.class);
        } catch (JsonSyntaxException e) {
            return null;
        }
    }
}
