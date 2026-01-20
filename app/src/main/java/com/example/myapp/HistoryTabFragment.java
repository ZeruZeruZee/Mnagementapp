package com.example.myapp;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HistoryTabFragment extends Fragment implements HistoryCalendarAdapter.OnItemListener {

    private TextView monthTitle;
    private RecyclerView calendarRecyclerView;
    private Calendar selectedMonth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history_tab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        monthTitle = view.findViewById(R.id.text_month_title);
        calendarRecyclerView = view.findViewById(R.id.calendar_recycler_view);
        ImageButton prevMonthButton = view.findViewById(R.id.button_prev_month);
        ImageButton nextMonthButton = view.findViewById(R.id.button_next_month);

        selectedMonth = Calendar.getInstance();

        prevMonthButton.setOnClickListener(v -> previousMonthAction());
        nextMonthButton.setOnClickListener(v -> nextMonthAction());

        updateCalendar();
    }

    private void updateCalendar() {
        monthTitle.setText(monthFromDate(selectedMonth));
        Context context = getContext();
        if (context == null) return;
        Context appContext = context.getApplicationContext();

        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Handler handler = new Handler(Looper.getMainLooper());
            executor.execute(() -> {
                Calendar monthCalendar = (Calendar) selectedMonth.clone();
                monthCalendar.set(Calendar.DAY_OF_MONTH, 1);
                monthCalendar.set(Calendar.HOUR_OF_DAY, 0); monthCalendar.set(Calendar.MINUTE, 0); monthCalendar.set(Calendar.SECOND, 0);
                long startOfMonth = monthCalendar.getTimeInMillis();

                monthCalendar.set(Calendar.DAY_OF_MONTH, monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH));
                monthCalendar.set(Calendar.HOUR_OF_DAY, 23); monthCalendar.set(Calendar.MINUTE, 59); monthCalendar.set(Calendar.SECOND, 59);
                long endOfMonth = monthCalendar.getTimeInMillis();

                AppDatabase db = AppDatabase.getInstance(appContext);
                List<MealRecord> monthlyRecords = db.mealDao().getMealsBetween(startOfMonth, endOfMonth);
                Set<Integer> daysWithRecords = new HashSet<>();
                Calendar tempCal = Calendar.getInstance();
                for (MealRecord record : monthlyRecords) {
                    tempCal.setTimeInMillis(record.timestamp);
                    daysWithRecords.add(tempCal.get(Calendar.DAY_OF_MONTH));
                }

                handler.post(() -> {
                    if (!isAdded()) return;
                    ArrayList<String> daysInMonth = daysInMonthArray(selectedMonth);
                    HistoryCalendarAdapter calendarAdapter = new HistoryCalendarAdapter(daysInMonth, daysWithRecords, this);
                    calendarRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 7));
                    calendarRecyclerView.setAdapter(calendarAdapter);
                });
            });
        }
    }

    @Override
    public void onItemClick(String dayText) {
        if (!dayText.isEmpty()) {
            int day = Integer.parseInt(dayText);
            Calendar selectedDay = (Calendar) selectedMonth.clone();
            selectedDay.set(Calendar.DAY_OF_MONTH, day);
            showDetailsDialog(selectedDay);
        }
    }

    private void showDetailsDialog(Calendar date) {
        Context context = getContext();
        if (context == null) return;
        Context appContext = context.getApplicationContext();

        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Handler handler = new Handler(Looper.getMainLooper());
            executor.execute(() -> {
                Calendar dayCalendar = (Calendar) date.clone();
                dayCalendar.set(Calendar.HOUR_OF_DAY, 0); dayCalendar.set(Calendar.MINUTE, 0); dayCalendar.set(Calendar.SECOND, 0);
                long startOfDay = dayCalendar.getTimeInMillis();

                dayCalendar.set(Calendar.HOUR_OF_DAY, 23); dayCalendar.set(Calendar.MINUTE, 59); dayCalendar.set(Calendar.SECOND, 59);
                long endOfDay = dayCalendar.getTimeInMillis();

                AppDatabase db = AppDatabase.getInstance(appContext);
                List<MealRecord> mealRecords = db.mealDao().getMealsBetween(startOfDay, endOfDay, "MEAL");
                List<MealRecord> exerciseRecords = db.mealDao().getMealsBetween(startOfDay, endOfDay, "EXERCISE");

                StringBuilder mealBuilder = new StringBuilder();
                mealBuilder.append("食事\n------\n");
                if (mealRecords.isEmpty()) {
                    mealBuilder.append("記録なし\n");
                } else {
                    for (MealRecord record : mealRecords) {
                        mealBuilder.append(record.mealName).append(" ").append(record.quantity).append("個\n");
                    }
                }

                StringBuilder exerciseBuilder = new StringBuilder();
                exerciseBuilder.append("運動\n------\n");
                if (exerciseRecords.isEmpty()) {
                    exerciseBuilder.append("記録なし\n");
                } else {
                    for (MealRecord record : exerciseRecords) {
                        exerciseBuilder.append(record.mealName).append("\n");
                    }
                }

                handler.post(() -> {
                    if (!isAdded()) return;
                    LayoutInflater inflater = requireActivity().getLayoutInflater();
                    View dialogView = inflater.inflate(R.layout.dialog_history_details, null);

                    TextView dialogDate = dialogView.findViewById(R.id.text_dialog_date);
                    TextView mealRecordsDialog = dialogView.findViewById(R.id.text_meal_records_dialog);
                    TextView exerciseRecordsDialog = dialogView.findViewById(R.id.text_exercise_records_dialog);

                    SimpleDateFormat formatter = new SimpleDateFormat("yyyy年 M月 d日", Locale.JAPAN);
                    dialogDate.setText(formatter.format(date.getTime()));
                    mealRecordsDialog.setText(mealBuilder.toString());
                    exerciseRecordsDialog.setText(exerciseBuilder.toString());

                    new AlertDialog.Builder(context)
                            .setView(dialogView)
                            .setPositiveButton("閉じる", null)
                            .show();
                });
            });
        }
    }

    public void previousMonthAction() {
        selectedMonth.add(Calendar.MONTH, -1);
        updateCalendar();
    }

    public void nextMonthAction() {
        selectedMonth.add(Calendar.MONTH, 1);
        updateCalendar();
    }

    private String monthFromDate(Calendar date) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy年 MMMM", Locale.JAPAN);
        return formatter.format(date.getTime());
    }

    private ArrayList<String> daysInMonthArray(Calendar date) {
        ArrayList<String> daysInMonthArray = new ArrayList<>();
        Calendar calendar = (Calendar) date.clone();
        calendar.set(Calendar.DAY_OF_MONTH, 1);

        int daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        int firstDayOffset = dayOfWeek - 1;

        for (int i = 1; i <= 42; i++) {
            if (i <= firstDayOffset || i > daysInMonth + firstDayOffset) {
                daysInMonthArray.add("");
            } else {
                daysInMonthArray.add(String.valueOf(i - firstDayOffset));
            }
        }
        return daysInMonthArray;
    }
}
