package com.group16.barter_trader;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SearchView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.widget.NestedScrollView;


public class ReceiverSearchActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receiver_filter);
        Button applyFilterButton = findViewById(R.id.filter_apply_button);

        Toolbar myToolbar = (Toolbar) findViewById(R.id.FilterToolbar);
        setTitle("Filter");
        setSupportActionBar(myToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    @Override
    public boolean onOptionsItemSelected (MenuItem item){
        switch (item.getItemId()) {
            // Respond to the action bar's Up/Home button
            case android.R.id.home:
                onBackPressed();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void onClick(View view) {

        String productName = ((EditText) findViewById(R.id.filter_product_name)).getText().toString();
        String availabilityDate = ((EditText) findViewById(R.id.filter_available_date)).getText().toString();
        String vicinity = ((EditText) findViewById(R.id.filter_vicinity)).getText().toString();


        Intent searchIntent = new Intent(ReceiverSearchActivity.this, SearchResultsActivity.class);
        searchIntent.putExtra("productName", productName);
        searchIntent.putExtra("availabilityDate", availabilityDate);
        searchIntent.putExtra("vicinity", vicinity);
        startActivity(searchIntent);
        finish();
    }



}
