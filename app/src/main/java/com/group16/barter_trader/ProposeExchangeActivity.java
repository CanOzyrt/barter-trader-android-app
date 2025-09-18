package com.group16.barter_trader;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.group16.barter_trader.ListGoodsActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.content.Intent;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;


import java.util.ArrayList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProposeExchangeActivity extends AppCompatActivity {

    private Good selectedGood;
    private Spinner goodsSpinner;
    private FirebaseDBHelper dbHelper;
    private String currentUserId;

    private Map<String, Good> detailsToGoodMap = new HashMap<>();
    protected void setDB(){
        this.dbHelper = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
        this.currentUserId = ((BarterTraderApplication) getApplication()).getOrCreateAuthHelper().getUserId();
    }

    protected void setupOptions(){
        goodsSpinner = findViewById(R.id.goods_spinner);
        selectedGood = (Good) getIntent().getSerializableExtra("selectedGood");
        goodsSpinner = (Spinner) findViewById(R.id.goods_spinner);

        List<String> preferences = selectedGood.getExchangePreferences();
        if (preferences == null) {
            return;
        }
        List<GoodsCategories> goodsCategories = new ArrayList<>();
        for(String name : preferences){
            goodsCategories.add(new GoodsCategories(name));
        }
        if (dbHelper == null || goodsCategories.isEmpty()) {
            return;
        }
        dbHelper.getUserGoodsWithCategory(currentUserId, goodsCategories, userGoods -> {
            if (userGoods == null) {
                return;
            }
            List<String> goodNames = new ArrayList<>();
            for(Good good : userGoods){
                Log.d("ProposeExchangeActivity", "Good: " + good.getDetail() + ", Status: " + good.getStatus());
                if(!"SOLD".equals(good.getStatus())) {
                    goodNames.add(good.getDetail());
                    detailsToGoodMap.put(good.getDetail(), good);
                }
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, goodNames);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            goodsSpinner.setAdapter(adapter);
        });
    }

    protected void populateGoodDetails(){
        ((TextView) findViewById(R.id.selected_good_details)).setText(selectedGood.getDetail());
        ((TextView) findViewById(R.id.selected_good_location)).setText("Latitude: " + selectedGood.getLocation().getLatitude() + ", Longitude: "
                + selectedGood.getLocation().getLongitude());
        ((TextView) findViewById(R.id.selected_good_category)).setText(selectedGood.getGoodCategory());
        ((TextView) findViewById(R.id.selected_good_approx_value)).setText(String.valueOf(selectedGood.getApproxValue()));
        TextView textViewStatus = findViewById(R.id.selected_good_status);
        textViewStatus.setText(selectedGood.getStatus());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_propose_exchange);

        setDB();
        setupOptions();
        populateGoodDetails();

        Button submitOfferButton = findViewById(R.id.submit_offer_button);
        submitOfferButton.setOnClickListener(v -> {
            String selectedDetail = (String) goodsSpinner.getSelectedItem();
            Good offeredGood = detailsToGoodMap.get(selectedDetail);

            dbHelper.addExchange(currentUserId, selectedGood.getUserId(), selectedGood, offeredGood, selectedGood.getId(), offeredGood.getId(), offeredGood.getUserId());
            Toast.makeText(ProposeExchangeActivity.this, "Offer submitted!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProposeExchangeActivity.this, ReceiverActivity.class); // Replace ListActivity with your actual list activity
            startActivity(intent);
        });
    }


    public void onBackButtonClicked(View view) {
        finish();
    }

}