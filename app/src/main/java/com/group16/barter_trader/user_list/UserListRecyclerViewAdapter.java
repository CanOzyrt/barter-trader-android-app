package com.group16.barter_trader.user_list;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.group16.barter_trader.R;
import com.group16.barter_trader.User;

import java.util.List;
import java.util.function.Consumer;

public class UserListRecyclerViewAdapter extends RecyclerView.Adapter<UserListRecyclerViewAdapter.ViewHolder>{
    private LayoutInflater inflater;
    private List<User> users;
    private Consumer<String> userIdConsumer;

    public UserListRecyclerViewAdapter(Context context, List<User> users, Consumer<String> userIdConsumer) {
        this.inflater = LayoutInflater.from(context);
        this.userIdConsumer = userIdConsumer;
        this.users = users;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.user_list_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.emailTextView.setText(users.get(position).getEmail());
        holder.setClickListener(()->{
            userIdConsumer.accept(users.get(position).getId());
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView emailTextView;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            emailTextView = itemView.findViewById(R.id.userListItemEmail);
        }
        private void setClickListener(Runnable runnable){
            emailTextView.setOnClickListener(view -> runnable.run());
        }
    }
}
