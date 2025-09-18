package com.group16.barter_trader.chat.models;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class ChatTest extends TestCase {
    // Variables
    private Chat chat;

    private String user1Id = "user1";
    private String user2Id = "user2";
    private String message1 = "Hello";
    private String message2 = "Hi there";
    private String message3 = "Hello, how are you?";

    @Before
    public void setUp() {
        chat = new ConcreteChat();
    }

    @Test
    public void testSetAndGetId() {
        String expectedId = "chat123";
        chat.setId(expectedId);
        assertEquals(expectedId, chat.getId());
    }

    @Test
    public void testSetAndGetMessages() {
        List<Message> expectedMessages = new ArrayList<>();
        expectedMessages.add(new Message(message1, user1Id));
        expectedMessages.add(new Message(message2, user2Id));

        chat.setMessages(expectedMessages);
        assertEquals(expectedMessages, chat.getMessages());
    }

    @Test
    public void testSetAndGetUserIds() {
        List<String> expectedUserIds = new ArrayList<>();
        expectedUserIds.add(user1Id);
        expectedUserIds.add(user2Id);

        chat.setUserIds(expectedUserIds);
        assertEquals(expectedUserIds, chat.getUserIds());
    }

    @Test
    public void testSendMessage() {
        // Assuming ConcreteChat implements sendMessage
        ConcreteChat concreteChat = (ConcreteChat) chat;

        String senderUserId = user1Id;
        String content = message3;

        concreteChat.sendMessage(senderUserId, content);

        // You may want to assert something specific about the state of the chat or messages
        // For example, you could check that the message was added to the list of messages
        assertTrue(concreteChat.getMessages().size() > 0);
        assertEquals(senderUserId, concreteChat.getMessages().get(0).getSenderID());
        assertEquals(content, concreteChat.getMessages().get(0).getContent());
    }


    // Concrete implementation for testing purposes
    private static class ConcreteChat extends Chat {
        @Override
        public void sendMessage(String senderUserId, String content) {
            // Implement the abstract method
            // For testing purposes, you could add the message to the list of messages
            Message message = new Message(content, senderUserId);
            if (getMessages() == null) {
                setMessages(new ArrayList<>());
            }
            getMessages().add(message);
        }
    }
}