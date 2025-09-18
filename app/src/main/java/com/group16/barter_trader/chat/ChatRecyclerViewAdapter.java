package com.group16.barter_trader.chat;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.group16.barter_trader.R;
import com.group16.barter_trader.chat.models.Message;

import java.util.List;
import java.util.Map;

public class ChatRecyclerViewAdapter extends RecyclerView.Adapter<ChatRecyclerViewAdapter.ViewHolder> {
    private List<Message> messageList;
    private LayoutInflater inflater;
    private Map<String, String> userId2NameMap;
    public ChatRecyclerViewAdapter(Context context, List<Message> messageList, Map<String, String> userId2NameMap){
        this.inflater = LayoutInflater.from(context);
        this.messageList = messageList;
        this.userId2NameMap = userId2NameMap;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.chat_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Message message = messageList.get(position);
        holder.setMessage(message.getContent(), userId2NameMap.get(message.getSenderID()));
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{
        TextView messageTextView;

        public ViewHolder(View itemView){
            super(itemView);
            messageTextView = itemView.findViewById(R.id.chatMessage);
        }

        void setMessage(String content, String username){
            messageTextView.setText(username + ": "+content);
        }
    }
}
