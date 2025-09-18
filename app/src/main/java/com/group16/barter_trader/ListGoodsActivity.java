package com.group16.barter_trader;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class ListGoodsActivity extends AppCompatActivity {
    private Button btnFilter;
    static final int FILTER_REQUEST_CODE = 1;
    private RecyclerView goodsRecyclerView;
    private GoodsAdapter goodsAdapter;
    private List<Good> goodsList;
    GoodsAdapter adapter;
    private FirebaseDBHelper dbHelper;
    private List<String> providedGoodsListCategory;
    private List<String> userGoodsPreferences;
    String currentUserId;

    protected void setDB(){
        this.dbHelper = ((BarterTraderApplication) getApplication()).getOrCreateDBHelper();
        this.currentUserId = ((BarterTraderApplication) getApplication()).getOrCreateAuthHelper().getUserId();
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_goods);
        setDB();

        goodsRecyclerView = findViewById(R.id.goods_recycler_view);
        goodsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        goodsAdapter = new GoodsAdapter(goodsList);
        goodsRecyclerView.setAdapter(goodsAdapter);
        goodsList = new ArrayList<>();
        providedGoodsListCategory = new ArrayList<>();
        userGoodsPreferences = new ArrayList<>();

        btnFilter = findViewById(R.id.filter_button);

        Toolbar myToolbar = (Toolbar) findViewById(R.id.ListGoodToolbar);
        setTitle("List Goods");
        setSupportActionBar(myToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        Button btnMapView = findViewById(R.id.btn_map_view);
        btnMapView.setOnClickListener(v -> {
            Intent intent = new Intent(ListGoodsActivity.this, ListGoodsMapActivity.class);
            startActivity(intent);
        });
        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent filterIntent = new Intent(ListGoodsActivity.this, ReceiverSearchActivity.class);
                startActivityForResult(filterIntent, FILTER_REQUEST_CODE);
            }
        });
        loadUserPreferences();
        collectCurrentUserGoodsCategory();
    }

    private void loadUserPreferences() {
        String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        dbHelper.getUserPreferencesFromDB(currentUserId).addOnSuccessListener(new OnSuccessListener<List<String>>() {
            @Override
            public void onSuccess(List<String> preferences) {
                userGoodsPreferences.clear();
                userGoodsPreferences.addAll(preferences);
                loadGoodsFromDatabase();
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
                    good.setId(postSnapshot.getKey());
                    if (good != null && good.getUserId().equals(currentUserId)) {
                        if (!providedGoodsListCategory.contains(good.getGoodCategory())) {
                            providedGoodsListCategory.add(good.getGoodCategory());
                        }
                    }
                }
                loadGoodsFromDatabase();
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }


    private void loadGoodsFromDatabase() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference("goods");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                goodsList.clear();
                for (DataSnapshot postSnapshot: dataSnapshot.getChildren()) {
                    Good good = postSnapshot.getValue(Good.class);
                    good.setId(postSnapshot.getKey());
                    good.setStatus(postSnapshot.child("goodStatus").getValue(String.class));
                    List<String> goodExchangePreferences = good.getExchangePreferences();
                    if (good != null && !good.getUserId().equals(currentUserId) && (!"SOLD".equals(good.getStatus())) &&
                            hasCommonElements(goodExchangePreferences, providedGoodsListCategory) && userGoodsPreferences.contains(good.getGoodCategory())) {
                        goodsList.add(good);
                    }
                }
                goodsAdapter.notifyDataSetChanged();
                updateRecyclerView((List<Good>) goodsList);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(ListGoodsActivity.this, "Error fetching data", Toast.LENGTH_LONG).show();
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
        goodsRecyclerView.setAdapter(adapter);
    }


    }
