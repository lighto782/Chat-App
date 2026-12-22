package protocol;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class MessageFramer {
    private static final int MAX_FRAME_SIZE = 64 * 1024;

    public static void sendFrame(DataOutputStream out, String message) throws IOException {
        byte[] payload = message.getBytes(StandardCharsets.UTF_8);
        if(payload.length > MAX_FRAME_SIZE) {
            throw new IOException("Message length exceeds frame limit: " + payload.length);
        };
        out.writeInt(payload.length);
        out.write(payload);
        out.flush();
    }

    public static String readFrame(DataInputStream in) throws IOException {
        int length = in.readInt();
        if (length <= 0 || length > MAX_FRAME_SIZE) {
            throw new IOException("Invalid frame length: " + length);
        }
        byte[] payload = new byte[length];
        in.readFully(payload);
        return new String(payload, StandardCharsets.UTF_8);
    }
}
