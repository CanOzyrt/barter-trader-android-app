package com.group16.barter_trader.chat;

import com.group16.barter_trader.chat.models.Chat;

import java.util.function.Consumer;

public interface IChatRepository {
    public void getOrCreateChatBetween(String userId1, String userId2, Consumer<Chat> consumer);
}
