package com.group16.barter_trader;

import com.group16.barter_trader.chat.IChatRepository;

public class TestApplication extends BarterTraderApplication{
    public void setDBHelper(FirebaseDBHelper db){
        this.dbHelper = db;
    }

    public void setAuthHelper(FirebaseAuthHelper auth){
        this.auth = auth;
    }
    public void setChatRepository(IChatRepository chatRepo){ this.chatRepository = chatRepo; }
}
