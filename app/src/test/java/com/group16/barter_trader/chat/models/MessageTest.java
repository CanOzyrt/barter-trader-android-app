package com.group16.barter_trader.chat.models;

import junit.framework.TestCase;

import org.junit.Test;

public class MessageTest extends TestCase {
    //Variables
    private String user1Id = "user1";
    private String user2Id = "user2";
    private String message1 = "Hello";
    private String message2 = "Hi there";

    @Test
    public void testDefaultConstructor() {
        Message message = new Message();

        assertNull(message.getContent());
        assertNull(message.getSenderID());
    }

    @Test
    public void testParameterizedConstructor() {
        String content = message1;
        String senderID = user1Id;

        Message message = new Message(content, senderID);

        assertEquals(content, message.getContent());
        assertEquals(senderID, message.getSenderID());
    }

    @Test
    public void testSetAndGetContent() {
        Message message = new Message();

        String content = message2;
        message.setContent(content);

        assertEquals(content, message.getContent());
    }

    @Test
    public void testSetAndGetSenderID() {
        Message message = new Message();

        String senderID = user2Id;
        message.setSenderID(senderID);

        assertEquals(senderID, message.getSenderID());
    }
}