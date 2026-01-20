package com.example.myapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.TextInputLayout;
import java.util.List;

public class MealItemAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnItemDeleteListener {
        void onDeleteClick(int position);
    }

    private static final int VIEW_TYPE_DISPLAY = 0;
    private static final int VIEW_TYPE_INPUT = 1; // This might not be needed with the new flow

    private final List<MealItem> mealItems;
    private final OnItemDeleteListener deleteListener;

    public MealItemAdapter(List<MealItem> mealItems, OnItemDeleteListener deleteListener) {
        this.mealItems = mealItems;
        this.deleteListener = deleteListener;
    }

    @Override
    public int getItemViewType(int position) {
        // For now, all items in the list are for display
        return VIEW_TYPE_DISPLAY;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_meal_display, parent, false);
        return new MealDisplayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MealDisplayViewHolder displayViewHolder = (MealDisplayViewHolder) holder;
        MealItem item = mealItems.get(position);
        displayViewHolder.mealNameTextView.setText(item.name);
        displayViewHolder.quantityTextView.setText(item.quantity + "個");
    }

    @Override
    public int getItemCount() {
        return mealItems.size();
    }

    // ViewHolder for displaying registered meals
    static class MealDisplayViewHolder extends RecyclerView.ViewHolder {
        TextView mealNameTextView;
        TextView quantityTextView;

        public MealDisplayViewHolder(@NonNull View itemView) {
            super(itemView);
            mealNameTextView = itemView.findViewById(R.id.text_meal_name_display);
            quantityTextView = itemView.findViewById(R.id.text_quantity_display);
        }
    }
}

// Simple data class for a meal item
class MealItem {
    String name;
    int quantity;

    public MealItem(String name, int quantity) {
        this.name = name;
        this.quantity = quantity;
    }
}
