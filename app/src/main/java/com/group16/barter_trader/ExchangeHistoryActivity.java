package com.group16.barter_trader;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;

public class ExchangeHistoryActivity extends AppCompatActivity {
    private FirebaseDBHelper dbHelper;
    private String currentUserId;
    protected void setDB(){
        this.dbHelper = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
        this.currentUserId = ((BarterTraderApplication) getApplication()).getOrCreateAuthHelper().getUserId();


    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.exchange_history);

        setDB();

        Toolbar myToolbar = (Toolbar) findViewById(R.id.ExchangeHistoryToolbar);
        setTitle("Exchange History");
        setSupportActionBar(myToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        dbHelper.getUserGoods(currentUserId, goods -> {
            LinearLayout providedGoodsLayout = findViewById(R.id.providedGoodsLayout);
            for (Good good : goods) {
                TextView textView = new TextView(this);
                textView.setText(good.getDetail());
                providedGoodsLayout.addView(textView);
            }
        });
        displayReceivedGoods();
    }




        private void displayReceivedGoods() {
            dbHelper.getAllExchangesAsReceiver(currentUserId, exchanges -> {
                LinearLayout receivedGoodsLayout = findViewById(R.id.receivedGoodsLayout);
                for (Exchange exchange : exchanges) {
                    if (exchange.getStatus().equals("Done")) {
                        Good receivedGood = exchange.getReceiverGood();
                        String providerUserId = exchange.getProviderId();
                        dbHelper.getUser(providerUserId, user -> {
                            String providerUserName = user.getName();
                            String goodDetail = receivedGood.getDetail();

                            runOnUiThread(() -> {
                                TextView textView = new TextView(this);
                                textView.setText("Item: " + goodDetail + ", From: " + providerUserName);
                                receivedGoodsLayout.addView(textView);
                            });
                        });
                    }
                }
            });
        }


    @Override
    public boolean onOptionsItemSelected (MenuItem item){
        switch (item.getItemId()) {
            case android.R.id.home:
                onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void onBackButtonClicked(View view) {
        finish();
    }

}
