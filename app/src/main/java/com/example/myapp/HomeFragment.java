package com.example.myapp;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView greetingTextView;
    private TextView dateTimeTextView;
    private Handler handler;
    private Runnable updateTimeRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        greetingTextView = view.findViewById(R.id.text_greeting);
        dateTimeTextView = view.findViewById(R.id.text_date_time);
        handler = new Handler(Looper.getMainLooper());
        updateTimeRunnable = new Runnable() {
            @Override
            public void run() {
                updateWelcomeMessage();
                handler.postDelayed(this, 60000); // 1分ごとに更新
            }
        };
    }

    @Override
    public void onResume() {
        super.onResume();
        handler.post(updateTimeRunnable); // 画面が表示されたときに更新を開始
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(updateTimeRunnable); // 画面が非表示になったときに更新を停止
    }

    private void updateWelcomeMessage() {
        // SharedPreferencesからユーザー名を取得
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_info", Context.MODE_PRIVATE);
        String name = sharedPreferences.getString("name", "");

        // あいさつを設定
        if (name != null && !name.isEmpty()) {
            greetingTextView.setText("こんにちは、" + name + "さん！");
        } else {
            greetingTextView.setText("ようこそ！");
        }

        // 現在の日時を取得・フォーマットして設定
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("M月d日(E) HH:mm", Locale.JAPAN);
        String dateTime = dateFormat.format(calendar.getTime());
        dateTimeTextView.setText("今は" + dateTime + "です。");
    }
}
