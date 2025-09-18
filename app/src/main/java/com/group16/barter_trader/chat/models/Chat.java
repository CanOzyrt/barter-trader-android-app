package com.group16.barter_trader.chat.models;

import java.io.Serializable;
import java.util.List;

public abstract class Chat implements Serializable {
    public Chat(){}
    private String id;
    protected List<Message> messages;


    private List<String> userIds;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public List<String> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<String> userIds) {
        this.userIds = userIds;
    }

    public abstract void sendMessage(String senderUserId, String content);
}
