package com.group16.barter_trader;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import android.app.Activity;
import android.content.DialogInterface;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


import com.group16.barter_trader.user_list.UserListActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;


public class ProviderActivity extends AppCompatActivity implements View.OnClickListener {

    private FirebaseAuthHelper firebaseAuthHelper;

    private FirebaseDBHelper dbHelper;


    private Good selectedGood;
    private String currentUserId;
    private boolean hasShownExchangeAlert = false;
    private boolean shouldRefreshExchanges = false;
    private List<Exchange> pendingExchanges = new ArrayList<>();
    private final int YOUR_REQUEST_CODE =1;

    protected void setDB(){
        this.dbHelper = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
        this.currentUserId = ((BarterTraderApplication) getApplication()).getOrCreateAuthHelper().getUserId();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.provider_page);
        setDB();
        selectedGood = (Good) getIntent().getSerializableExtra("selectedGood");

        firebaseAuthHelper = new FirebaseAuthHelper();
        firebaseAuthHelper.redirectToLoginIfNotAuthenticated(this);

        shouldRefreshExchanges = getIntent().getBooleanExtra("shouldRefreshExchanges", false);
        this.setupExchangeButton();
        this.setupHandleExchangeButton();

        Toolbar myToolbar = (Toolbar) findViewById(R.id.providerToolbar);
        setSupportActionBar(myToolbar);
        getSupportActionBar().setTitle("Provider Dashboard");
        setupProvideItemButton();

        setupStartChatButton();



        checkForPendingExchanges(currentUserId);
        setupRepositories();
        displayProviderRating();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (shouldRefreshExchanges) {
            checkForPendingExchanges(currentUserId);
            shouldRefreshExchanges = false;
        }
        setupProvidedValue();
        setupNoOfReceivedItems();
        setupNoOfOfferings();
        setupGoodRecycler();
    }

    private void checkForPendingExchanges(String userId) {
        if (hasShownExchangeAlert) {
            return;
        }
        DatabaseReference exchangesRef = dbHelper.getExchanges();
        Query query = exchangesRef.orderByChild("providerId").equalTo(userId);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot exchangeSnapshot : dataSnapshot.getChildren()) {
                    Exchange exchange = exchangeSnapshot.getValue(Exchange.class);
                    if (exchange != null && !exchange.getStatus().equals("Done") && !exchange.getStatus().equals("Rejected")) {
                        pendingExchanges.add(exchange);
                    }
                }
                if (!pendingExchanges.isEmpty()) {
                    hasShownExchangeAlert = true;
                    showExchangeAlert(0);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("ExchangeCheck", "Error checking for exchanges: " + databaseError.getMessage());
            }
        });
    }

    private void showExchangeAlert( int index) {
        if (index >= pendingExchanges.size()) {
            return;
        }

        Exchange currentExchange = pendingExchanges.get(index);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Pending Exchange");
        builder.setMessage("You have a pending exchange");
        builder.setPositiveButton("View", (dialog, which) -> {
            Intent intent = new Intent(ProviderActivity.this, HandleExchangeActivity.class);
            intent.putExtra("exchangeId", currentExchange.getId());
            startActivityForResult(intent, YOUR_REQUEST_CODE);
        });
        builder.setNeutralButton("Cancel", null);
        AlertDialog alert = builder.create();
        alert.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == YOUR_REQUEST_CODE && resultCode == RESULT_OK) {
            String exchangeId = data.getStringExtra("exchangeId");
            pendingExchanges.removeIf(exchange -> exchange.getId().equals(exchangeId));
            checkForPendingExchanges(currentUserId);
        }
    }

    @SuppressLint("SetTextI18n")
    private void displayProviderRating() {
        TextView providerRatingTextView = findViewById(R.id.providerRatingTextView);

        String actualProviderUserId = firebaseAuthHelper.getCurrentUserId();

        dbHelper.getProviderAverageRating(actualProviderUserId).addOnSuccessListener(averageRating -> {
            // Display the average rating on the dashboard
            providerRatingTextView.setText("Average Rating: " + averageRating);
        });
    }



    private void setupProvideItemButton(){
        Button button = findViewById(R.id.provideItem);
        button.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), ProviderSubmitGoodActivity.class);
            startActivity(intent);
        });
    }

    public void setupExchangeButton() {
        Button myButton = findViewById(R.id.exchangeHistory);
        myButton.setOnClickListener((View.OnClickListener) this);
    }


    private void setupHandleExchangeButton() {
        Button handleExchangeButton = findViewById(R.id.handle_exchange_requests_button);
        handleExchangeButton.setOnClickListener(v -> {
            checkAndNavigateToHandleExchanges();
        });
    }

    private void checkAndNavigateToHandleExchanges() {
        DatabaseReference exchangesRef = dbHelper.getExchanges();
        Query query = exchangesRef.orderByChild("providerId").equalTo(currentUserId);
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                boolean hasPendingExchange = false;
                for (DataSnapshot exchangeSnapshot : dataSnapshot.getChildren()) {
                    Exchange exchange = exchangeSnapshot.getValue(Exchange.class);
                    if (exchange != null && !exchange.getStatus().equals("Done") && !exchange.getStatus().equals("Rejected")) {
                        hasPendingExchange = true;
                        break;
                    }
                }
                if (!hasPendingExchange) {
                    Toast.makeText(ProviderActivity.this, "No pending exchange now", Toast.LENGTH_LONG).show();
                } else {
                    Intent intent = new Intent(ProviderActivity.this, HandleExchangeActivity.class);
                    startActivity(intent);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Log.e("ExchangeCheck", "Error checking for exchanges: " + databaseError.getMessage());
            }
        });
    }



    public void exchangeHistory() {
        Intent intent = new Intent(ProviderActivity.this, ExchangeHistoryActivity.class);
        startActivity(intent);
    }

    public void roleSwitch() {
        checkUserHasAssociatedExchangesAndNavigate();
    }


    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.exchangeHistory) {
            exchangeHistory();
        } else if (view.getId() == R.id.toggleRole) {
            roleSwitch();
        } else if (view.getId() == R.id.handle_exchange_requests_button) {
            Intent intent = new Intent(this, HandleExchangeActivity.class);
            intent.putExtra("selectedGood", selectedGood);
            startActivity(intent);
        }

    }
    public boolean existButton(String btnName){
    Button myButton = findViewById(R.id.exchangeHistory);
    return myButton.getText().toString().equals(btnName);

    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.dashboard_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle item selection.
        if (item.getItemId() == R.id.toggleRole) {
            roleSwitch();
            return true;
        } else if (item.getItemId() == R.id.logout) {
            firebaseAuthHelper.logout(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }


    private void setupStartChatButton(){
        findViewById(R.id.buttonChat).setOnClickListener(view -> {
            Intent intent = new Intent(ProviderActivity.this, UserListActivity.class);
            startActivity(intent);
        });
    }


    private void checkUserHasAssociatedExchangesAndNavigate() {
        dbHelper.checkUserHasPostedGoods(currentUserId, hasPostedGoods -> {
            if (hasPostedGoods) {
                Toast.makeText(this, "You've switched to Receiver", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ProviderActivity.this, ReceiverActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(ProviderActivity.this, "You need to have at least one exchange associated with your account before switching to receiver.", Toast.LENGTH_LONG).show();
            }
        });
    }


    private void setupRepositories(){
        dbHelper = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
    }
    private void setupProvidedValue(){
        dbHelper.getUserGoods(firebaseAuthHelper.getUserId(), goods -> {
            float sum = 0;
            for(Good good: goods){
                sum += good.getApproxValue();
            }
            ((TextView) findViewById(R.id.totalProvidedValue)).setText("Total provided value: " + sum);
        });
    }

    private void setupNoOfReceivedItems(){
        dbHelper.getTotalNumberOfReceivedItems(firebaseAuthHelper.getCurrentUserId(), count -> {
            ((TextView) findViewById(R.id.exchangeNumber)).setText("Number of received items: " + count);
        });
    }

    private void setupNoOfOfferings(){
        dbHelper.getUserGoods(firebaseAuthHelper.getCurrentUserId(), goodsList->{
            ((TextView) findViewById(R.id.provideNumbers)).setText("Number of Provided items: " + goodsList.size());
        });
    }

    private void setupGoodRecycler(){
        RecyclerView goodsRecycler = findViewById(R.id.goodsRecycler);
        dbHelper.getAvailableGoodByUser(firebaseAuthHelper.getCurrentUserId(), goodList -> {
            runOnUiThread(()->{
                GoodRecyclerViewAdapter adapter = new GoodRecyclerViewAdapter(this, goodList);
                goodsRecycler.setLayoutManager(new LinearLayoutManager(this));
                goodsRecycler.setAdapter(adapter);
            });
        });
    }
}