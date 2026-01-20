package com.example.myapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TimelineAdapter extends RecyclerView.Adapter<TimelineAdapter.ViewHolder> {

    private final List<TimelineItem> itemList;

    public TimelineAdapter(List<TimelineItem> itemList) {
        this.itemList = itemList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_timeline_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimelineItem item = itemList.get(position);
        holder.textTime.setText(item.getTime());
        holder.textCategory.setText(item.getCategory());
        holder.textContent.setText(item.getContent());
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textTime, textCategory, textContent;

        ViewHolder(View itemView) {
            super(itemView);
            textTime = itemView.findViewById(R.id.text_time);
            textCategory = itemView.findViewById(R.id.text_category);
            textContent = itemView.findViewById(R.id.text_content);
        }
    }
}
