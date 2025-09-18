package com.group16.barter_trader.user_list;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;

import com.group16.barter_trader.BarterTraderApplication;
import com.group16.barter_trader.R;
import com.group16.barter_trader.chat.ChatActivity;

public class UserListActivity extends AppCompatActivity {
    private IUserRepository userRepo;

    private RecyclerView recyclerView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        userRepo = ((BarterTraderApplication) getApplication()).getOrCreateUserRepository();

        recyclerView = findViewById(R.id.user_list_recycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        userRepo.getAllUsers(users -> {
            UserListRecyclerViewAdapter adapter = new UserListRecyclerViewAdapter(this, users,userId -> {
                    runOnUiThread(() -> {
                        startChatActivity(userId);
                    });
            });
            recyclerView.setAdapter(adapter);
        });

        findViewById(R.id.user_list_back).setOnClickListener(view->finish());
    }
    private void startChatActivity(String userId){
        Intent intent = new Intent(UserListActivity.this, ChatActivity.class);
        intent.putExtra(ChatActivity.OTHER_USER_ID, userId);
        startActivity(intent);
    }
}