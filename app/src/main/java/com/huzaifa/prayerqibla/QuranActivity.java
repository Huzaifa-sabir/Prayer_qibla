package com.huzaifa.prayerqibla;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.huzaifa.prayerqibla.adapter.SurahAdapter;
import com.huzaifa.prayerqibla.db.PrayerDbHelper;
import com.huzaifa.prayerqibla.model.Surah;

import java.util.List;

public class QuranActivity extends AppCompatActivity {

    private PrayerDbHelper dbHelper;
    private SurahAdapter adapter;
    private TextView tvProgressPercent;
    private TextView tvProgressSubtext;
    private LinearProgressIndicator progressIndicator;
    private List<Surah> surahList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quran);

        dbHelper = PrayerDbHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar_quran);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvProgressPercent = findViewById(R.id.tv_progress_percent);
        tvProgressSubtext = findViewById(R.id.tv_progress_subtext);
        progressIndicator = findViewById(R.id.progress_quran);

        RecyclerView rvSurahList = findViewById(R.id.rv_surah_list);
        rvSurahList.setLayoutManager(new LinearLayoutManager(this));

        adapter = new SurahAdapter();
        rvSurahList.setAdapter(adapter);

        adapter.setOnSurahStatusChangeListener((surah, isCompleted, position) -> {
            dbHelper.updateSurahCompletion(surah.getId(), isCompleted);
            String message = isCompleted ? "Marked " + surah.getNameEnglish() + " as completed" : "Marked as in progress";
            Toast.makeText(QuranActivity.this, message, Toast.LENGTH_SHORT).show();
            updateProgress();
        });

        loadSurahs();
    }

    private void loadSurahs() {
        surahList = dbHelper.getAllSurahs();
        adapter.setSurahs(surahList);
        updateProgress();
    }

    private void updateProgress() {
        if (surahList == null || surahList.isEmpty()) return;

        int total = surahList.size();
        int completedCount = 0;
        for (Surah s : surahList) {
            if (s.isCompleted()) {
                completedCount++;
            }
        }

        int percent = (int) (((float) completedCount / total) * 100);
        progressIndicator.setProgress(percent);
        tvProgressPercent.setText(percent + "%");
        tvProgressSubtext.setText(completedCount + " of " + total + " Surahs Completed");
    }
}