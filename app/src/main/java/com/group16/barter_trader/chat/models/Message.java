package com.group16.barter_trader.chat.models;

import com.group16.barter_trader.User;

import java.io.Serializable;

public class Message implements Serializable {
    private String content;
    private String senderID;

    public Message() {
    }

    public Message(String content, String senderID){
        this.content = content;
        this.senderID = senderID;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSenderID() {
        return senderID;
    }

    public void setSenderID(String senderID) {
        this.senderID = senderID;
    }
}
