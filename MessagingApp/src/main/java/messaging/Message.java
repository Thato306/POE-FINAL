package messaging;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Message {
    private String messageID;
    private String recipient;
    private String messageText;
    private String flag;
    private String messageHash;

    public Message(String messageID, String recipient, String messageText, String flag) {
        this.messageID = messageID;
        this.recipient = recipient;
        this.messageText = messageText;
        this.flag = flag;
        this.messageHash = generateHash(messageID + recipient + messageText);
    }

    private String generateHash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString().substring(0, 8).toUpperCase();
        } catch (NoSuchAlgorithmException e) {
            return Integer.toHexString(input.hashCode()).toUpperCase();
        }
    }

    public String getMessageID() { return messageID; }
    public String getRecipient() { return recipient; }
    public String getMessageText() { return messageText; }
    public String getFlag() { return flag; }
    public String getMessageHash() { return messageHash; }
    public void setFlag(String flag) { this.flag = flag; }

    @Override
    public String toString() {
        return "Hash: " + messageHash + " | Recipient: " + recipient + " | Message: " + messageText;
    }
}