package messaging;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

public class MessageTest {

    private MessageStorage storage;

    @BeforeEach
    public void setUp() {
        storage = new MessageStorage();
        Message msg1 = new Message("1", "+27834557896", "Did you get the cake?", "Sent");
        Message msg2 = new Message("2", "+27838884567", "Where are you? You are late! I have asked you to be on time.", "Stored");
        Message msg3 = new Message("3", "+27834484567", "Yohoooo, I am at your gate.", "Disregard");
        Message msg4 = new Message("0838884567", "0838884567", "It is dinner time!", "Sent");
        Message msg5 = new Message("5", "+27838884567", "Ok, I am leaving without you.", "Stored");
        storage.addMessage(msg1);
        storage.addMessage(msg2);
        storage.addMessage(msg3);
        storage.addMessage(msg4);
        storage.addMessage(msg5);
    }

    @Test
    public void testSentMessagesArrayCorrectlyPopulated() {
        ArrayList<Message> sent = storage.getSentMessages();
        ArrayList<String> sentTexts = new ArrayList<>();
        for (Message msg : sent) {
            sentTexts.add(msg.getMessageText());
        }
        assertTrue(sentTexts.contains("Did you get the cake?"));
        assertTrue(sentTexts.contains("It is dinner time!"));
    }

    @Test
    public void testDisplayLongestMessage() {
        String longest = storage.getLongestMessage();
        assertEquals("Where are you? You are late! I have asked you to be on time.", longest);
    }

    @Test
    public void testSearchByMessageID() {
        String result = storage.searchByMessageID("0838884567");
        assertTrue(result.contains("It is dinner time!"));
    }

    @Test
    public void testSearchByRecipient() {
        ArrayList<String> results = storage.searchByRecipient("+27838884567");
        assertTrue(results.contains("Where are you? You are late! I have asked you to be on time."));
        assertTrue(results.contains("Ok, I am leaving without you."));
    }

    @Test
    public void testDeleteByHash() {
        ArrayList<Message> stored = storage.getStoredMessages();
        String hashToDelete = null;
        for (Message msg : stored) {
            if (msg.getMessageText().equals("Where are you? You are late! I have asked you to be on time.")) {
                hashToDelete = msg.getMessageHash();
                break;
            }
        }
        assertNotNull(hashToDelete);
        String result = storage.deleteByHash(hashToDelete);
        assertTrue(result.contains("successfully deleted"));
    }

    @Test
    public void testDisplayReport() {
        assertDoesNotThrow(() -> storage.displayReport());
    }
}