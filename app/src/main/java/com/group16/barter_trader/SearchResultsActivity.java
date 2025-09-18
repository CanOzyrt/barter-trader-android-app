package com.group16.barter_trader;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.group16.barter_trader.GoodsAdapter;
import com.group16.barter_trader.Good;

import java.util.ArrayList;
import java.util.List;

public class SearchResultsActivity extends AppCompatActivity {
    RecyclerView recyclerView;
    GoodsAdapter adapter;
    List<Good> goodsList;
    String currentUserId;
    private List<String> providedGoodsListCategory;
    private List<String> userGoodsPreferences;
    private FirebaseDBHelper dbHelper;

    protected void setDB(){
        this.dbHelper = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
        this.currentUserId = ((BarterTraderApplication) getApplication()).getOrCreateAuthHelper().getUserId();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_results);
        setDB();


        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        goodsList = new ArrayList<>();
        adapter = new GoodsAdapter(goodsList);
        recyclerView.setAdapter(adapter);
        providedGoodsListCategory = new ArrayList<>();
        userGoodsPreferences = new ArrayList<>();

        Toolbar myToolbar = (Toolbar) findViewById(R.id.SearchResultToolbar);
        setTitle("Search Result");
        setSupportActionBar(myToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        String productName = getIntent().getStringExtra("productName");
        String availabilityDate = getIntent().getStringExtra("availabilityDate");
        String vicinity = getIntent().getStringExtra("vicinity");

        collectCurrentUserGoodsCategory();
        loadUserPreferences();
    }


    private void loadUserPreferences() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String productName = getIntent().getStringExtra("productName");
        String availabilityDate = getIntent().getStringExtra("availabilityDate");
        String vicinity = getIntent().getStringExtra("vicinity");
        dbHelper.getUserPreferencesFromDB(currentUserId).addOnSuccessListener(new OnSuccessListener<List<String>>() {
            @Override
            public void onSuccess(List<String> preferences) {
                userGoodsPreferences.clear();
                userGoodsPreferences.addAll(preferences);
                searchProviderGoods(productName, availabilityDate, vicinity);
            }
        });
    }

    private void collectCurrentUserGoodsCategory() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("goods");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                providedGoodsListCategory.clear();
                for (DataSnapshot postSnapshot: dataSnapshot.getChildren()) {
                    Good good = postSnapshot.getValue(Good.class);
                    if (good != null && good.getUserId().equals(currentUserId)) {
                        if (!providedGoodsListCategory.contains(good.getGoodCategory())) {
                            providedGoodsListCategory.add(good.getGoodCategory());
                        }
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }


    void searchProviderGoods(String productName, String availabilityDate, String vicinity) {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("goods");
        Query query;

        if (productName != null && !productName.isEmpty()) {
            query = databaseReference.orderByChild("goodCategory").equalTo(productName);
        } else {

            query = databaseReference;
        }

        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                goodsList.clear();
                if (dataSnapshot.exists()) {
                    for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
                        Good good = childSnapshot.getValue(Good.class);
                        good.setStatus(childSnapshot.child("goodStatus").getValue(String.class));
                        if (good != null && !good.getUserId().equals(currentUserId)) {

                            boolean matchesDetail = productName == null || productName.isEmpty() || good.getGoodCategory().equalsIgnoreCase(productName);
                            boolean matchesDate = availabilityDate == null || availabilityDate.isEmpty() || good.getAvailabilityDate().equalsIgnoreCase(availabilityDate);
                            boolean matchesLocation = vicinity == null || vicinity.isEmpty() || good.getLocation().equals(vicinity);
                            List<String> goodExchangePreferences = good.getExchangePreferences();
                            if (matchesDetail && matchesDate && matchesLocation && (!"SOLD".equals(good.getStatus())) &&
                                    hasCommonElements(goodExchangePreferences, providedGoodsListCategory) &&
                                    userGoodsPreferences.contains(good.getGoodCategory())) {
                                goodsList.add(good);
                            }
                        }
                    }


                    if (goodsList.isEmpty()) {
                        Toast.makeText(SearchResultsActivity.this, "No matching goods found", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(SearchResultsActivity.this, "Goods found: " + goodsList.size(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(SearchResultsActivity.this, "No goods found", Toast.LENGTH_LONG).show();
                }

                adapter.notifyDataSetChanged();
                updateRecyclerView((List<Good>) goodsList);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(SearchResultsActivity.this, "Error fetching data", Toast.LENGTH_LONG).show();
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

    public boolean hasCommonElements(List<String> list1, List<String> list2) {
        if (list1 == null || list2 == null) {
            return false;
        }
        List<String> commonElements = new ArrayList<>(list1);

        commonElements.retainAll(list2);

        return !commonElements.isEmpty();
    }
    private void updateRecyclerView(List<Good> goodsList) {
        adapter = new GoodsAdapter(goodsList);
        recyclerView.setAdapter(adapter);
    }



}
