package com.group16.barter_trader;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class HandleExchangeActivity extends AppCompatActivity {
    private Button acceptExchangeButton;
    private Button cancelExchangeButton;
    private TextView goodDetailsTextView;
    private FirebaseDBHelper dbHelper;
    private String currentUserId;
    protected void setDB(){
        this.dbHelper = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
        this.currentUserId = ((BarterTraderApplication) getApplication()).getOrCreateAuthHelper().getUserId();


    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_handle_exchange);

        setDB();

        Toolbar myToolbar = (Toolbar) findViewById(R.id.ExchangeToolbar);
        setTitle("Exchange");
        setSupportActionBar(myToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        DatabaseReference exchangesRef = dbHelper.getExchanges();
        Query query = exchangesRef.orderByChild("providerId").equalTo(currentUserId);
        query.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot exchangeSnapshot : dataSnapshot.getChildren()) {
                    Exchange exchange = exchangeSnapshot.getValue(Exchange.class);
                    if (exchange != null) {
                        exchange.setId(exchangeSnapshot.getKey());

                        String exchangeId = exchange.getId();
                        displayGoodDetails(exchange.getProviderGood(), exchange.getReceiverGood());
                        acceptExchangeButton.setOnClickListener(v -> {
                            updateStatus(exchange.getProviderGood(), exchange.getReceiverGood(), "SOLD", exchange.getId());
                            navigateBackToProviderPage();
                        });

                        cancelExchangeButton.setOnClickListener(v -> {

                            updateStatus(exchange.getProviderGood(), exchange.getReceiverGood(), "AVAILABLE", exchange.getId());
                            navigateBackToProviderPage();
                        });
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });




        acceptExchangeButton = findViewById(R.id.accept_exchange_button);
        cancelExchangeButton = findViewById(R.id.cancel_exchange_button);



    }

    private void updateStatus(Good providerGood, Good receiverGood, String newStatus, String exchangeId) {
        if (providerGood.getId() != null && receiverGood.getId() != null) {
            dbHelper.updateGoodStatus(providerGood.getId(), newStatus);
            dbHelper.updateGoodStatus(receiverGood.getId(), newStatus);
            if (newStatus.equals("SOLD")) {
                dbHelper.updateExchangeStatus(exchangeId,"Done");
                Toast.makeText(this, "Exchange successfully.", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.updateExchangeStatus(exchangeId,"Rejected");
                Toast.makeText(this, "Exchange cancelled.", Toast.LENGTH_SHORT).show();
            }
            Intent returnIntent = new Intent();
            returnIntent.putExtra("exchangeId", exchangeId);
            setResult(Activity.RESULT_OK, returnIntent);
            finish();
            navigateBackToProviderPage();
        } else {
            Log.e("HandleExchangeActivity", "One of the Good IDs is null");
        }
    }


    private void navigateBackToProviderPage() {
        Intent intent = new Intent(this, ProviderActivity.class);
        intent.putExtra("shouldRefreshExchanges", true);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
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

    private void displayGoodDetails(Good providerGood, Good receiverGood) {
        ((TextView) findViewById(R.id.provider_good_details)).setText("Detail: " + providerGood.getDetail());
        ((TextView) findViewById(R.id.provider_good_location)).setText("            Location: " + "\nLatitude: " + providerGood.getLocation().getLatitude() + ", \nLongitude: "
                + providerGood.getLocation().getLongitude());
        ((TextView) findViewById(R.id.provider_good_category)).setText("Category: " + providerGood.getGoodCategory());
        ((TextView) findViewById(R.id.provider_good_approx_value)).setText("Approx. Value: " + providerGood.getApproxValue());

        ((TextView) findViewById(R.id.receiver_good_details)).setText("Detail: " + receiverGood.getDetail());
        ((TextView) findViewById(R.id.receiver_good_location)).setText("            Location: " + "\nLatitude: " + receiverGood.getLocation().getLatitude() + ", \nLongitude: "
                + receiverGood.getLocation().getLongitude());
        ((TextView) findViewById(R.id.receiver_good_category)).setText("Category: " + receiverGood.getGoodCategory());
        ((TextView) findViewById(R.id.receiver_good_approx_value)).setText("Approx. Value: " + receiverGood.getApproxValue());
    }
}