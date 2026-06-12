package messaging;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    private static MessageStorage storage = new MessageStorage();
    private static Scanner scanner = new Scanner(System.in);
    private static int messageCounter = 1;

    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Send Message");
            System.out.println("2. Show Recently Sent Messages");
            System.out.println("3. Show Disregarded Messages");
            System.out.println("4. Stored Messages");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    sendMessage();
                    break;
                case "2":
                    showSentMessages();
                    break;
                case "3":
                    showDisregardedMessages();
                    break;
                case "4":
                    storedMessagesMenu();
                    break;
                case "5":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void sendMessage() {
        System.out.print("Enter recipient number: ");
        String recipient = scanner.nextLine().trim();
        System.out.print("Enter message: ");
        String text = scanner.nextLine().trim();
        System.out.print("Enter flag (Sent / Stored / Disregard): ");
        String flag = scanner.nextLine().trim();

        String id = String.valueOf(messageCounter++);
        Message msg = new Message(id, recipient, text, flag);
        storage.addMessage(msg);
        System.out.println("Message added successfully. Hash: " + msg.getMessageHash());
    }

    private static void showSentMessages() {
        ArrayList<Message> sent = storage.getSentMessages();
        if (sent.isEmpty()) {
            System.out.println("No sent messages.");
            return;
        }
        System.out.println("\n--- Sent Messages ---");
        for (Message msg : sent) {
            System.out.println(msg);
        }
    }

    private static void showDisregardedMessages() {
        ArrayList<Message> disregarded = storage.getDisregardedMessages();
        if (disregarded.isEmpty()) {
            System.out.println("No disregarded messages.");
            return;
        }
        System.out.println("\n--- Disregarded Messages ---");
        for (Message msg : disregarded) {
            System.out.println(msg);
        }
    }

    private static void storedMessagesMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Stored Messages Menu ---");
            System.out.println("a. Display sender and recipient of all stored messages");
            System.out.println("b. Display the longest stored message");
            System.out.println("c. Search by Message ID");
            System.out.println("d. Search messages by recipient");
            System.out.println("e. Delete a message using message hash");
            System.out.println("f. Display full report");
            System.out.println("g. Load stored messages from JSON");
            System.out.println("h. Back to main menu");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim().toLowerCase();

            switch (choice) {
                case "a":
                    storage.displaySendersAndRecipients();
                    break;
                case "b":
                    System.out.println("Longest message: " + storage.getLongestMessage());
                    break;
                case "c":
                    System.out.print("Enter Message ID: ");
                    String id = scanner.nextLine().trim();
                    System.out.println(storage.searchByMessageID(id));
                    break;
                case "d":
                    System.out.print("Enter recipient number: ");
                    String recipient = scanner.nextLine().trim();
                    ArrayList<String> results = storage.searchByRecipient(recipient);
                    if (results.isEmpty()) {
                        System.out.println("No messages found for this recipient.");
                    } else {
                        System.out.println("Messages for " + recipient + ":");
                        for (String m : results) {
                            System.out.println("- " + m);
                        }
                    }
                    break;
                case "e":
                    System.out.print("Enter message hash to delete: ");
                    String hash = scanner.nextLine().trim();
                    System.out.println(storage.deleteByHash(hash));
                    break;
                case "f":
                    storage.displayReport();
                    break;
                case "g":
                    ArrayList<Message> loaded = storage.loadStoredFromJSON();
                    for (Message msg : loaded) {
                        System.out.println("Loaded: " + msg);
                    }
                    break;
                case "h":
                    back = true;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}