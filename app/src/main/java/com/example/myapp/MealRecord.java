package com.example.myapp;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "meal_records")
public class MealRecord {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public long timestamp;
    public String mealName;
    public int quantity;
    public String type; // e.g., "MEAL", "EXERCISE"

    public MealRecord(long timestamp, String mealName, int quantity, String type) {
        this.timestamp = timestamp;
        this.mealName = mealName;
        this.quantity = quantity;
        this.type = type;
    }
}
