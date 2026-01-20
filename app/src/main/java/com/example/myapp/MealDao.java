package com.example.myapp;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface MealDao {

    @Insert
    void insertAll(List<MealRecord> mealRecords);

    @Query("SELECT * FROM meal_records WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    List<MealRecord> getMealsBetween(long startTime, long endTime);

    @Query("SELECT * FROM meal_records WHERE timestamp BETWEEN :startTime AND :endTime AND type = :type ORDER BY timestamp DESC")
    List<MealRecord> getMealsBetween(long startTime, long endTime, String type);

    @Query("DELETE FROM meal_records WHERE id = :recordId")
    void deleteById(int recordId);

    @Query("DELETE FROM meal_records")
    void deleteAll();
}
