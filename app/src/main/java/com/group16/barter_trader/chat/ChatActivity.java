package com.group16.barter_trader.chat;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.group16.barter_trader.BarterTraderApplication;
import com.group16.barter_trader.FirebaseAuthHelper;
import com.group16.barter_trader.FirebaseDBHelper;
import com.group16.barter_trader.R;
import com.group16.barter_trader.User;
import com.group16.barter_trader.chat.models.Chat;

import java.util.HashMap;
import java.util.Map;

public class ChatActivity extends AppCompatActivity {
    public static final String OTHER_USER_ID = "OTHER_USER_ID";

    private FirebaseAuthHelper auth;
    private FirebaseDBHelper db;
    private IChatRepository chatRepo;

    private User otherUser;
    private User currentUser;
    private Chat chat;

    private RecyclerView recyclerView;
    private TextView startChatMessage;
    private Button sendMessageButton;
    private EditText messageEditText;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        setupRepos();
        bindUI();

        fetchData(() -> {
            runOnUiThread(()->{
                showChat();
                bindSendMessage();
            });
        });
    }
    private void setupRepos(){
        auth = ((BarterTraderApplication) getApplication()).getOrCreateAuthHelper();
        db = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
        chatRepo = ((BarterTraderApplication) getApplication()).getOrCreateChatRepository();
    }
    private void bindUI(){
        startChatMessage = findViewById(R.id.startChatMessage);
        recyclerView = findViewById(R.id.chatRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        sendMessageButton = findViewById(R.id.sendButton);
        messageEditText = findViewById(R.id.messageTextBox);
        findViewById(R.id.chat_back).setOnClickListener(view->finish());
    }
    private void fetchData(Runnable runnable){
        Intent intent = getIntent();
        String otherUserId = intent.getStringExtra(ChatActivity.OTHER_USER_ID);
        db.getUser(otherUserId, otherUser -> {
            this.otherUser = otherUser;
            String userId = auth.getUserId();
            db.getUser(userId, currentUser -> {
                this.currentUser = currentUser;
                chatRepo.getOrCreateChatBetween(userId, otherUserId, chat -> {
                    this.chat = chat;
                    runnable.run();
                });
            });
        });
    }

    private void showChat(){
        if(chat.getMessages().size() == 0){
            startChatMessage.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            startChatMessage.setText("Start your chat with " + otherUser.getName() + ".");
        } else {
            startChatMessage.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            ChatRecyclerViewAdapter adapter = new ChatRecyclerViewAdapter(this, chat.getMessages(), getUserId2NameMap());
            recyclerView.setAdapter(adapter);
        }
    }

    private Map<String, String> getUserId2NameMap(){
        Map<String, String> result = new HashMap<>();
        result.put(currentUser.getId(), currentUser.getName());
        result.put(otherUser.getId(), otherUser.getName());
        return result;
    }

    private void bindSendMessage(){
        sendMessageButton.setOnClickListener(view ->{
            chat.sendMessage(currentUser.getId(), messageEditText.getText().toString().trim());
            messageEditText.getText().clear();
        });
    }
}