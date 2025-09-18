package com.group16.barter_trader.chat;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.group16.barter_trader.chat.models.Chat;
import com.group16.barter_trader.chat.models.Message;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public class FirebaseChatRepository implements IChatRepository{
    DatabaseReference chats;
    DatabaseReference chatIds;

    public FirebaseChatRepository(FirebaseDatabase database) {
        this.chats = database.getReference("chats");
        this.chatIds = database.getReference("chatIds");
    }

    @Override
    public void getOrCreateChatBetween(String userId1, String userId2, Consumer<Chat> consumer) {
        chatExist(userId1, userId2, chatId ->{
            getChatListener(userId1, userId2, chatId, consumer);
        }, ()->{
            createChatBetween(userId1, userId2, chatId ->{
                getChatListener(userId1, userId2, chatId, consumer);
            });
        });
    }

    private void chatExist(String userId1, String userId2, Consumer<String> chatIdConsumer, Runnable notExistRunnable){
        chatIds.child(userId1).child(userId2).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    chatIdConsumer.accept(snapshot.getValue(String.class));
                } else {
                    notExistRunnable.run();
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                System.out.println("firebase error");
            }
        });
    }

    private void createChatBetween(String userId1, String userId2, Consumer<String> chatIdConsumer){
        DatabaseReference chatReference = chats.push();
        String chatId = chatReference.getKey();

        chatReference.setValue(null).addOnSuccessListener(unused ->{
            chatIds.child(userId1).child(userId2).setValue(chatId).addOnSuccessListener(unused1 ->{
                chatIds.child(userId2).child(userId1).setValue(chatId).addOnSuccessListener(unused2 ->{
                   chatIdConsumer.accept(chatId);
                });
            });
        });
    }

    private void getChatListener(String userId1, String userId2, String chatId, Consumer<Chat> chatConsumer){
        chats.child(chatId).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Message> messageList = new ArrayList<>();
                for(DataSnapshot messageSnapshot: snapshot.getChildren()){
                    messageList.add(messageSnapshot.getValue(Message.class));
                }
                Chat chat = new FirebaseChat(chats.child(chatId));
                chat.setMessages(messageList);
                chat.setId(chatId);
                chat.setUserIds(Arrays.asList(userId1,userId2));
                chatConsumer.accept(chat);
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                System.out.println("firebase failed");
            }
        });
    }

}

class FirebaseChat extends Chat{
    private DatabaseReference chatReference;
    public FirebaseChat(DatabaseReference chatReference) {
        this.chatReference = chatReference;
    }

    @Override
    public void sendMessage(String senderUserId, String content) {
        Message message = new Message(content, senderUserId);
        chatReference.push().setValue(message);
    }
}
