package com.example.myapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Set;

public class HistoryCalendarAdapter extends RecyclerView.Adapter<HistoryCalendarAdapter.CalendarViewHolder> {

    private final ArrayList<String> daysOfMonth;
    private final OnItemListener onItemListener;
    private final Set<Integer> daysWithRecords;

    public HistoryCalendarAdapter(ArrayList<String> daysOfMonth, Set<Integer> daysWithRecords, OnItemListener onItemListener) {
        this.daysOfMonth = daysOfMonth;
        this.daysWithRecords = daysWithRecords;
        this.onItemListener = onItemListener;
    }

    @NonNull
    @Override
    public CalendarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.calendar_cell, parent, false);
        return new CalendarViewHolder(view, onItemListener);
    }

    @Override
    public void onBindViewHolder(@NonNull CalendarViewHolder holder, int position) {
        String dayText = daysOfMonth.get(position);
        holder.dayOfMonth.setText(dayText);

        if (!dayText.isEmpty() && daysWithRecords.contains(Integer.parseInt(dayText))) {
            holder.markerView.setVisibility(View.VISIBLE);
        } else {
            holder.markerView.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return daysOfMonth.size();
    }

    public interface OnItemListener {
        void onItemClick(String dayText);
    }

    static class CalendarViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView dayOfMonth;
        private final View markerView;
        private final OnItemListener onItemListener;

        public CalendarViewHolder(@NonNull View itemView, OnItemListener onItemListener) {
            super(itemView);
            this.dayOfMonth = itemView.findViewById(R.id.text_day);
            this.markerView = itemView.findViewById(R.id.marker_view);
            this.onItemListener = onItemListener;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            if (onItemListener != null) {
                onItemListener.onItemClick((String) dayOfMonth.getText());
            }
        }
    }
}
