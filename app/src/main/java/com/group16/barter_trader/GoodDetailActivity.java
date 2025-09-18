package com.group16.barter_trader;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class GoodDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_good_detail);

        Toolbar myToolbar = (Toolbar) findViewById(R.id.GoodDetailToolbar);
        setTitle("Good Details");
        setSupportActionBar(myToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }


        Good good = (Good) getIntent().getSerializableExtra("GOOD_DATA");


        TextView Category = findViewById(R.id.category);
        TextView Details = findViewById(R.id.details);
        TextView Location = findViewById(R.id.location);
        TextView ApproxValue = findViewById(R.id.approx_value);
        TextView AvailabilityDate = findViewById(R.id.availabilityDate);
        TextView UserName = findViewById(R.id.user_name);

        Category.setText(good.getGoodCategory());
        Details.setText(String.valueOf(good.getDetail()));
        Location.setText("Latitude: " + good.getLocation().getLatitude() + ", Longitude: " + good.getLocation().getLongitude());
        ApproxValue.setText(String.valueOf(good.getApproxValue()));
        AvailabilityDate.setText(good.getAvailabilityDate());
        String userIdOfGoodOwner = good.getUserId();
        DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
        usersRef.child(userIdOfGoodOwner).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                String userName = dataSnapshot.child("name").getValue(String.class);
                UserName.setText(userName);
            }
            @Override

            public void onCancelled(DatabaseError databaseError) {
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
}

