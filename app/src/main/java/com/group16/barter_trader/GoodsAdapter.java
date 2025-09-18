package com.group16.barter_trader;

import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.content.Intent;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.group16.barter_trader.Good;

import java.util.List;
import java.util.Objects;

public class GoodsAdapter extends RecyclerView.Adapter<GoodsAdapter.GoodViewHolder> {

    private List<Good> goodsList;

    public GoodsAdapter(List<Good> goodsList) {
        this.goodsList = goodsList;
    }



    @Override
    public GoodViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_good, parent, false);
        return new GoodViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(GoodViewHolder holder, int position) {
        Good good = goodsList.get(position);
        FirebaseLatLng location = good.getLocation();
        String locationString = "latitude: " + location.getLatitude() + ",\n                 " +
                "longitude: " + location.getLongitude();


        holder.detail.setText("Category: " + good.getGoodCategory());
        holder.availabilityDate.setText("Date: " + good.getAvailabilityDate());
        holder.location.setText("Location: " + locationString);
        holder.buttonViewDetails.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String userIdOfGoodOwner = good.getUserId();

                DatabaseReference usersRef = FirebaseDatabase.getInstance().getReference("users");
                usersRef.child(userIdOfGoodOwner).addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot dataSnapshot) {
                        String userName = dataSnapshot.child("name").getValue(String.class);

                        Intent intent = new Intent(view.getContext(), GoodDetailActivity.class);
                        intent.putExtra("GOOD_DATA", good);
                        intent.putExtra("USER_NAME", userName);
                        view.getContext().startActivity(intent);
                    }@Override
                    public void onCancelled(DatabaseError databaseError) {
                        Toast.makeText(view.getContext(), "Error fetching user name", Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
        holder.buttonExchange.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Context context = view.getContext();
                if ("SOLD".equals(good.getStatus())) {
                    Toast.makeText(context, "The item is sold out", Toast.LENGTH_LONG).show();
                }else {
                    Intent intent = new Intent(context, ProposeExchangeActivity.class);
                    intent.putExtra("selectedGood", good);
                    context.startActivity(intent);
                }
            }
        });


    }



    @Override
    public int getItemCount() {
        return goodsList != null ? goodsList.size() : 0;
    }


    public static class GoodViewHolder extends RecyclerView.ViewHolder {
        public TextView detail, availabilityDate, location;
        public Button buttonViewDetails, buttonExchange, submit_offer_button;

        public GoodViewHolder(View view) {
            super(view);
            detail = view.findViewById(R.id.detail);
            availabilityDate = view.findViewById(R.id.availabilityDate);
            location = view.findViewById(R.id.location);
            buttonViewDetails = view.findViewById(R.id.button_view_details);
            buttonExchange = view.findViewById(R.id.buttonProposeExchange);
            submit_offer_button = view.findViewById(R.id.submit_offer_button);
        }
    }
}
