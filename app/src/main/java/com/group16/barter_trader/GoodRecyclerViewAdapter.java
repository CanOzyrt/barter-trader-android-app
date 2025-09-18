package com.group16.barter_trader;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class GoodRecyclerViewAdapter extends RecyclerView.Adapter<GoodRecyclerViewAdapter.ViewHolder> {
    private List<Good> goodList;
    private LayoutInflater inflater;
    public GoodRecyclerViewAdapter(Context context, List<Good> goodList){
        this.inflater = LayoutInflater.from(context);
        this.goodList = goodList;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.good_item, parent, false);
        return new GoodRecyclerViewAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Good good = goodList.get(position);
        holder.setDetail(good.getDetail(), good.getGoodCategory(), good.getApproxValue());
    }

    @Override
    public int getItemCount() {
        return goodList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        TextView goodDetail;
        TextView goodCat;
        TextView goodValue;

        public ViewHolder(View itemView){
            super(itemView);
            goodDetail = itemView.findViewById(R.id.goodDetail);
            goodCat = itemView.findViewById(R.id.goodCat);
            goodValue = itemView.findViewById(R.id.goodValue);
        }

        void setDetail(String detail, String category, float value){
            goodDetail.setText("Detail: " + detail);
            goodCat.setText("Category: " + category);
            goodValue.setText("Value " + value);
        }
    }
}
