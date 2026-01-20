package com.example.myapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddMealFragment extends Fragment {

    private TextInputEditText dateEditText;
    private TextInputEditText mealNameEditText;
    private TextInputEditText quantityEditText;
    private TextInputLayout mealNameInputLayout;
    private TextInputLayout quantityInputLayout;
    private RecyclerView registeredMealsRecyclerView;
    private MealItemAdapter registeredMealAdapter;
    private final List<MealItem> registeredMeals = new ArrayList<>();
    private final Calendar calendar = Calendar.getInstance();
    private boolean hasUnsavedChanges = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_meal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- View Initialization ---
        dateEditText = view.findViewById(R.id.edit_text_date);
        mealNameEditText = view.findViewById(R.id.edit_text_meal_name);
        quantityEditText = view.findViewById(R.id.edit_text_quantity);
        mealNameInputLayout = view.findViewById(R.id.text_input_layout_meal_name);
        quantityInputLayout = view.findViewById(R.id.text_input_layout_quantity);
        registeredMealsRecyclerView = view.findViewById(R.id.recycler_view_registered_meals);

        // --- Toolbar and Back Navigation ---
        MaterialToolbar toolbar = view.findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> handleNavigateBack());
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                handleNavigateBack();
            }
        });

        // --- UI Setup ---
        dateEditText.setOnClickListener(v -> showDateTimePicker());
        updateDateLabel();

        setupRecyclerView();

        // --- Button Listeners ---
        Button addToListButton = view.findViewById(R.id.button_add_meal_to_list);
        addToListButton.setOnClickListener(v -> addMealToList());

        Button saveButton = view.findViewById(R.id.button_save);
        saveButton.setOnClickListener(v -> saveRegisteredMeals());
    }

    private void setupRecyclerView() {
        registeredMealAdapter = new MealItemAdapter(registeredMeals, null);
        registeredMealsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        registeredMealsRecyclerView.setAdapter(registeredMealAdapter);
    }

    private void addMealToList() {
        if (validateInput()) {
            String name = mealNameEditText.getText().toString();
            int quantity = Integer.parseInt(quantityEditText.getText().toString());

            registeredMeals.add(new MealItem(name, quantity));
            registeredMealAdapter.notifyItemInserted(registeredMeals.size() - 1);

            mealNameEditText.setText("");
            quantityEditText.setText("");
            mealNameInputLayout.setError(null);
            quantityInputLayout.setError(null);
            mealNameEditText.requestFocus();

            hasUnsavedChanges = true;
        }
    }

    private boolean validateInput() {
        // ... (validation logic from previous step)
        boolean isValid = true;
        mealNameInputLayout.setError(null);
        quantityInputLayout.setError(null);

        if (TextUtils.isEmpty(mealNameEditText.getText())) {
            mealNameInputLayout.setError("必須");
            isValid = false;
        }

        String quantityStr = quantityEditText.getText().toString();
        if (TextUtils.isEmpty(quantityStr)) {
            quantityInputLayout.setError("必須");
            isValid = false;
        } else {
            try {
                int quantity = Integer.parseInt(quantityStr);
                if (quantity <= 0) {
                    quantityInputLayout.setError("> 0");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                quantityInputLayout.setError("無効");
                isValid = false;
            }
        }
        return isValid;
    }

    private void saveRegisteredMeals() {
        if (registeredMeals.isEmpty()) {
            Toast.makeText(getContext(), "登録された食事がありません", Toast.LENGTH_SHORT).show();
            return;
        }

        long timestamp = calendar.getTimeInMillis();
        List<MealRecord> recordsToSave = new ArrayList<>();
        for (MealItem item : registeredMeals) {
            recordsToSave.add(new MealRecord(timestamp, item.name, item.quantity, "MEAL"));
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            // Background work
            AppDatabase db = AppDatabase.getInstance(requireContext());
            db.mealDao().insertAll(recordsToSave);

            // Post-execution on main thread
            handler.post(() -> {
                Toast.makeText(getContext(), "保存しました", Toast.LENGTH_SHORT).show();
                hasUnsavedChanges = false;
                NavHostFragment.findNavController(this).popBackStack();
            });
        });
    }
    
    // --- Helper methods for UI ---
    private void handleNavigateBack() {
        if (hasUnsavedChanges) {
            new AlertDialog.Builder(requireContext())
                .setTitle("確認")
                .setMessage("まだ保存していませんが戻ってもよろしいですか？")
                .setPositiveButton("はい", (dialog, which) -> NavHostFragment.findNavController(this).popBackStack())
                .setNegativeButton("いいえ", null)
                .show();
        } else {
            NavHostFragment.findNavController(this).popBackStack();
        }
    }

    private void showDateTimePicker() {
        // Implementation from previous steps...
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            new TimePickerDialog(requireContext(), (v, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                updateDateLabel();
                hasUnsavedChanges = true;
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.JAPAN);
        dateEditText.setText(sdf.format(calendar.getTime()));
    }
}
