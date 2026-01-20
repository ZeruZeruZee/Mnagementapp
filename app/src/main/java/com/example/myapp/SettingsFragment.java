package com.example.myapp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SettingsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("theme_prefs", Context.MODE_PRIVATE);

        if (!sharedPreferences.contains("night_mode")) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            sharedPreferences.edit().putInt("night_mode", AppCompatDelegate.MODE_NIGHT_NO).apply();
        }

        SwitchMaterial darkModeSwitch = view.findViewById(R.id.switch_dark_mode);
        int currentNightMode = sharedPreferences.getInt("night_mode", AppCompatDelegate.MODE_NIGHT_NO);
        darkModeSwitch.setChecked(currentNightMode == AppCompatDelegate.MODE_NIGHT_YES);

        darkModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            int newNightMode = isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            AppCompatDelegate.setDefaultNightMode(newNightMode);
            sharedPreferences.edit().putInt("night_mode", newNightMode).apply();
        });

        TextView editUserInfo = view.findViewById(R.id.text_edit_user_info);
        editUserInfo.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.action_settings_to_edit_user);
        });

        Button deleteAllDataButton = view.findViewById(R.id.button_delete_all_data);
        deleteAllDataButton.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("すべての記録を削除")
                .setMessage("すべての食事と運動の記録を完全に削除します。この操作は元に戻せません。よろしいですか？")
                .setPositiveButton("はい、削除します", (dialog, which) -> deleteAllData())
                .setNegativeButton("いいえ", null)
                .show();
    }

    private void deleteAllData() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            Context context = getContext();
            if (context == null) return;

            AppDatabase.getInstance(context.getApplicationContext()).mealDao().deleteAll();

            handler.post(() -> {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "すべての記録が削除されました", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
