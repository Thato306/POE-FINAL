package messaging;

import java.io.*;
import java.util.ArrayList;

public class MessageStorage {

    private ArrayList<Message> sentMessages = new ArrayList<>();
    private ArrayList<Message> disregardedMessages = new ArrayList<>();
    private ArrayList<Message> storedMessages = new ArrayList<>();
    private ArrayList<String> messageHashes = new ArrayList<>();
    private ArrayList<String> messageIDs = new ArrayList<>();

    public void addMessage(Message msg) {
        if (msg.getFlag().equalsIgnoreCase("Sent")) {
            sentMessages.add(msg);
        } else if (msg.getFlag().equalsIgnoreCase("Disregard")) {
            disregardedMessages.add(msg);
        } else if (msg.getFlag().equalsIgnoreCase("Stored")) {
            storedMessages.add(msg);
            saveToJSON(msg);
        }
        messageHashes.add(msg.getMessageHash());
        messageIDs.add(msg.getMessageID());
    }

    private void saveToJSON(Message msg) {
        ArrayList<Message> existing = loadStoredFromJSON();
        boolean alreadyExists = false;
        for (Message m : existing) {
            if (m.getMessageHash().equals(msg.getMessageHash())) {
                alreadyExists = true;
                break;
            }
        }
        if (!alreadyExists) {
            existing.add(msg);
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter("stored_messages.json"))) {
            writer.println("[");
            for (int i = 0; i < existing.size(); i++) {
                Message m = existing.get(i);
                writer.println("  {");
                writer.println("    \"messageID\": \"" + m.getMessageID() + "\",");
                writer.println("    \"recipient\": \"" + m.getRecipient() + "\",");
                writer.println("    \"message\": \"" + m.getMessageText().replace("\"", "\\\"") + "\",");
                writer.println("    \"hash\": \"" + m.getMessageHash() + "\"");
                writer.print("  }");
                if (i < existing.size() - 1) writer.println(",");
                else writer.println();
            }
            writer.println("]");
        } catch (IOException e) {
            System.out.println("Error saving to JSON: " + e.getMessage());
        }
    }

    public ArrayList<Message> loadStoredFromJSON() {
        ArrayList<Message> loaded = new ArrayList<>();
        File file = new File("stored_messages.json");
        if (!file.exists()) return loaded;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line.trim());
            String content = sb.toString().trim();
            if (content.isEmpty() || content.equals("[]")) return loaded;
            content = content.substring(1, content.length() - 1);
            String[] objects = content.split("\\},\\s*\\{");
            for (String obj : objects) {
                obj = obj.replace("{", "").replace("}", "").trim();
                String id = extractValue(obj, "messageID");
                String recipient = extractValue(obj, "recipient");
                String text = extractValue(obj, "message");
                if (id != null && recipient != null && text != null) {
                    loaded.add(new Message(id, recipient, text, "Stored"));
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading JSON: " + e.getMessage());
        }
        return loaded;
    }

    private String extractValue(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx == -1) return null;
        int start = json.indexOf("\"", idx + search.length()) + 1;
        int end = json.indexOf("\"", start);
        while (end > 0 && json.charAt(end - 1) == '\\') {
            end = json.indexOf("\"", end + 1);
        }
        if (start <= 0 || end <= 0) return null;
        return json.substring(start, end).replace("\\\"", "\"");
    }

    public void displaySendersAndRecipients() {
        ArrayList<Message> all = getAllMessages();
        if (all.isEmpty()) {
            System.out.println("No stored messages found.");
            return;
        }
        System.out.println("\n--- Senders and Recipients of All Stored Messages ---");
        for (Message msg : all) {
            System.out.println("Recipient: " + msg.getRecipient() + " | Message: " + msg.getMessageText());
        }
    }

    public String getLongestMessage() {
        ArrayList<Message> all = getAllMessages();
        if (all.isEmpty()) return "No messages found.";
        Message longest = all.get(0);
        for (Message msg : all) {
            if (msg.getMessageText().length() > longest.getMessageText().length()) {
                longest = msg;
            }
        }
        return longest.getMessageText();
    }

    public String searchByMessageID(String id) {
        ArrayList<Message> all = getAllMessages();
        for (Message msg : all) {
            if (msg.getMessageID().equals(id)) {
                return "Recipient: " + msg.getRecipient() + "\nMessage: " + msg.getMessageText();
            }
        }
        return "Message ID not found.";
    }

    public ArrayList<String> searchByRecipient(String recipient) {
        ArrayList<Message> all = getAllMessages();
        ArrayList<String> results = new ArrayList<>();
        for (Message msg : all) {
            if (msg.getRecipient().equalsIgnoreCase(recipient)) {
                results.add(msg.getMessageText());
            }
        }
        return results;
    }

    public String deleteByHash(String hash) {
        ArrayList<Message> all = getAllMessages();
        for (Message msg : all) {
            if (msg.getMessageHash().equalsIgnoreCase(hash)) {
                String text = msg.getMessageText();
                sentMessages.remove(msg);
                storedMessages.remove(msg);
                disregardedMessages.remove(msg);
                messageHashes.remove(msg.getMessageHash());
                messageIDs.remove(msg.getMessageID());
                return "Message: \"" + text + "\" successfully deleted.";
            }
        }
        return "Hash not found.";
    }

    public void displayReport() {
        ArrayList<Message> all = getAllMessages();
        System.out.println("\n========== FULL MESSAGE REPORT ==========");
        if (all.isEmpty()) {
            System.out.println("No messages to display.");
            return;
        }
        for (Message msg : all) {
            System.out.println("-----------------------------------------");
            System.out.println("Message Hash : " + msg.getMessageHash());
            System.out.println("Recipient    : " + msg.getRecipient());
            System.out.println("Message      : " + msg.getMessageText());
        }
        System.out.println("=========================================");
    }

    private ArrayList<Message> getAllMessages() {
        ArrayList<Message> all = new ArrayList<>();
        all.addAll(sentMessages);
        all.addAll(storedMessages);
        return all;
    }

    public ArrayList<Message> getSentMessages() { return sentMessages; }
    public ArrayList<Message> getDisregardedMessages() { return disregardedMessages; }
    public ArrayList<Message> getStoredMessages() { return storedMessages; }
    public ArrayList<String> getMessageHashes() { return messageHashes; }
    public ArrayList<String> getMessageIDs() { return messageIDs; }
}