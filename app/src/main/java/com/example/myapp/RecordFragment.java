package com.example.myapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class RecordFragment extends Fragment {

    private boolean isFabMenuOpen = false;
    private FloatingActionButton fabMain, fabSleep, fabMeal, fabExercise;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_daily_record, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // --- Tab and ViewPager Setup ---
        RecordTabsAdapter adapter = new RecordTabsAdapter(this);
        ViewPager2 viewPager = view.findViewById(R.id.view_pager);
        viewPager.setAdapter(adapter);

        TabLayout tabLayout = view.findViewById(R.id.tabs);
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == 0) {
                tab.setText("履歴");
            } else {
                tab.setText("提案");
            }
        }).attach();

        // --- FAB Setup ---
        fabMain = view.findViewById(R.id.fab_main);
        fabSleep = view.findViewById(R.id.fab_sleep);
        fabMeal = view.findViewById(R.id.fab_meal);
        fabExercise = view.findViewById(R.id.fab_exercise);

        fabSleep.setVisibility(View.GONE);
        fabMeal.setVisibility(View.GONE);
        fabExercise.setVisibility(View.GONE);

        fabMain.setOnClickListener(v -> {
            if (!isFabMenuOpen) {
                showFabMenu();
            } else {
                closeFabMenu();
            }
        });

        fabSleep.setOnClickListener(v -> {
            Toast.makeText(getContext(), "睡眠を記録します", Toast.LENGTH_SHORT).show();
            closeFabMenu();
        });

        fabMeal.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).navigate(R.id.action_record_to_add_meal);
            closeFabMenu();
        });

        fabExercise.setOnClickListener(v -> {
            Toast.makeText(getContext(), "運動を記録します", Toast.LENGTH_SHORT).show();
            closeFabMenu();
        });
    }

    private void showFabMenu() {
        isFabMenuOpen = true;
        fabSleep.show();
        fabMeal.show();
        fabExercise.show();
        fabMain.animate().rotation(45f);
    }

    private void closeFabMenu() {
        isFabMenuOpen = false;
        fabSleep.hide();
        fabMeal.hide();
        fabExercise.hide();
        fabMain.animate().rotation(0f);
    }
}
