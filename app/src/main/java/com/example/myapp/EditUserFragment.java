package com.example.myapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

public class EditUserFragment extends Fragment {

    private EditText nameEditText;
    private EditText emailEditText;
    private EditText weightEditText;
    private EditText heightEditText;
    private EditText ageEditText;
    private SharedPreferences userInfoPrefs;
    private SharedPreferences userStatusPrefs;
    private TextView initialSetupMessage;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_user, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userInfoPrefs = requireActivity().getSharedPreferences("user_info", Context.MODE_PRIVATE);
        userStatusPrefs = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);

        nameEditText = view.findViewById(R.id.edit_text_name);
        emailEditText = view.findViewById(R.id.edit_text_email);
        weightEditText = view.findViewById(R.id.edit_text_weight);
        heightEditText = view.findViewById(R.id.edit_text_height);
        ageEditText = view.findViewById(R.id.edit_text_age);
        initialSetupMessage = view.findViewById(R.id.text_initial_setup_message);

        // Show the initial setup message only on the first run
        if (!userStatusPrefs.getBoolean("user_info_saved", false)) {
            initialSetupMessage.setVisibility(View.VISIBLE);
        }

        loadUserInfo();

        Button saveButton = view.findViewById(R.id.button_save);
        saveButton.setOnClickListener(v -> {
            if (validateInput()) {
                saveUserInfo();
                Toast.makeText(requireContext(), "保存しました", Toast.LENGTH_SHORT).show();

                // Check if it's the first time saving user info
                if (!userStatusPrefs.getBoolean("user_info_saved", false)) {
                    userStatusPrefs.edit().putBoolean("user_info_saved", true).apply();
                    NavHostFragment.findNavController(this).navigate(R.id.action_edit_user_to_home);
                } else {
                    NavHostFragment.findNavController(this).popBackStack();
                }
            }
        });

        Button clearAllButton = view.findViewById(R.id.button_clear_all);
        clearAllButton.setOnClickListener(v -> {
            nameEditText.setText("");
            emailEditText.setText("");
            weightEditText.setText("");
            heightEditText.setText("");
            ageEditText.setText("");
        });
    }

    private void loadUserInfo() {
        nameEditText.setText(userInfoPrefs.getString("name", ""));
        emailEditText.setText(userInfoPrefs.getString("email", ""));
        float weight = userInfoPrefs.getFloat("weight", 0f);
        if (weight > 0) {
            weightEditText.setText(String.valueOf(weight));
        }
        float height = userInfoPrefs.getFloat("height", 0f);
        if (height > 0) {
            heightEditText.setText(String.valueOf(height));
        }
        int age = userInfoPrefs.getInt("age", 0);
        if (age > 0) {
            ageEditText.setText(String.valueOf(age));
        }
    }

    private boolean validateInput() {
        boolean isValid = true;

        if (TextUtils.isEmpty(nameEditText.getText())) {
            nameEditText.setError("名前を入力してください");
            isValid = false;
        }

        String email = emailEditText.getText().toString();
        if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.setError("有効なメールアドレスを入力してください");
            isValid = false;
        }

        try {
            float weight = Float.parseFloat(weightEditText.getText().toString());
            if (weight <= 0) {
                weightEditText.setError("0より大きい数値を入力してください");
                isValid = false;
            }
        } catch (NumberFormatException e) {
            weightEditText.setError("数値を入力してください");
            isValid = false;
        }

        try {
            float height = Float.parseFloat(heightEditText.getText().toString());
            if (height <= 0) {
                heightEditText.setError("0より大きい数値を入力してください");
                isValid = false;
            }
        } catch (NumberFormatException e) {
            heightEditText.setError("数値を入力してください");
            isValid = false;
        }

        try {
            int age = Integer.parseInt(ageEditText.getText().toString());
            if (age <= 0) {
                ageEditText.setError("0より大きい数値を入力してください");
                isValid = false;
            }
        } catch (NumberFormatException e) {
            ageEditText.setError("数値を入力してください");
            isValid = false;
        }

        return isValid;
    }

    private void saveUserInfo() {
        SharedPreferences.Editor editor = userInfoPrefs.edit();
        editor.putString("name", nameEditText.getText().toString());
        editor.putString("email", emailEditText.getText().toString());
        editor.putFloat("weight", Float.parseFloat(weightEditText.getText().toString()));
        editor.putFloat("height", Float.parseFloat(heightEditText.getText().toString()));
        editor.putInt("age", Integer.parseInt(ageEditText.getText().toString()));
        editor.apply();
    }
}
