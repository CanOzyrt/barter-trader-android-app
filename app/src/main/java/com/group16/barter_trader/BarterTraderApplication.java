package com.group16.barter_trader;

import android.app.Application;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.group16.barter_trader.chat.FirebaseChatRepository;
import com.group16.barter_trader.chat.IChatRepository;
import com.group16.barter_trader.user_list.IUserRepository;


public class BarterTraderApplication extends Application {
    FirebaseDatabase database = null;
    FirebaseDBHelper dbHelper = null;
    FirebaseAuthHelper auth = null;
    IChatRepository chatRepository = null;

    private FirebaseDatabase getOrCreateFirebaseDatabase(){
        if(database == null){
            database = FirebaseDatabase.getInstance(getString(R.string.firebaseURL));
        }
        return database;
    }
    public FirebaseDBHelper getOrCreateDBHelper(){
        if(dbHelper == null)
            dbHelper = new FirebaseDBHelper(getOrCreateFirebaseDatabase());
        return dbHelper;
    }

    public FirebaseAuthHelper getOrCreateAuthHelper(){
        if(auth == null)
            auth = new FirebaseAuthHelper(FirebaseAuth.getInstance());
        return auth;
    }

    public IChatRepository getOrCreateChatRepository(){
        if(chatRepository == null)
            chatRepository = new FirebaseChatRepository(getOrCreateFirebaseDatabase());
        return chatRepository;
    }
    public IUserRepository getOrCreateUserRepository(){
        return getOrCreateDBHelper();
    }
}
