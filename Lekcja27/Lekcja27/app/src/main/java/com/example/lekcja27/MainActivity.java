package com.example.lekcja27;


import android.graphics.Color;
import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Switch swReminders, swAdaptiveBreak;
    private SeekBar sbSession;
    private TextView tvSessionValue, tvSummary;
    private SessionPreferencesHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsHelper = new SessionPreferencesHelper(this);
        initViews();
        loadSettings();
        setupListeners();
        updateSummary();
    }

    private void initViews() {
        swReminders = findViewById(R.id.switchReminders);
        swAdaptiveBreak = findViewById(R.id.switchAdaptiveBreak);
        sbSession = findViewById(R.id.seekBarSession);
        tvSessionValue = findViewById(R.id.tvSessionValue);
        tvSummary = findViewById(R.id.tvSummary);
    }

    private void setupListeners() {
        swReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.saveRemindersEnabled(isChecked);
            updateSummary();
        });

        swAdaptiveBreak.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefsHelper.saveAdaptiveBreak(isChecked);
            updateSummary();
        });

        sbSession.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int minutes = progressToMinutes(progress);
                tvSessionValue.setText(minutes + " min");
                updateSummary();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int minutes = progressToMinutes(seekBar.getProgress());

                if (minutes > 70 && !swReminders.isChecked()) {
                    Toast.makeText(MainActivity.this, "Długi czas sesji! Włączono przypomnienia.", Toast.LENGTH_SHORT).show();
                    swReminders.setChecked(true);
                    prefsHelper.saveRemindersEnabled(true);
                }

                prefsHelper.addToHistory(minutes);
                prefsHelper.saveSessionMinutes(minutes);
                updateSummary();
            }
        });
    }

    private void updateSummary() {
        int minutes = progressToMinutes(sbSession.getProgress());
        applyLoadLevelStyle(minutes);

        StringBuilder sb = new StringBuilder();
        sb.append("Plan sesji:\n");
        sb.append("- Czas: ").append(minutes).append(" min\n");

        if (swAdaptiveBreak.isChecked()) {
            int breakMin = (int) Math.ceil(minutes * 0.2);
            sb.append("- Rekomendowana przerwa: ").append(breakMin).append(" min\n");
        }

        double avg = prefsHelper.getAverageHistory();
        sb.append(String.format("- Średnia historia: %.1f min", avg));

        tvSummary.setText(sb.toString());
    }

    private void applyLoadLevelStyle(int minutes) {
        if (minutes >= 65) {
            tvSummary.setTextColor(Color.RED);
            return;
        }
        if (minutes >= 40) {
            tvSummary.setTextColor(Color.parseColor("#FFA500")); // Pomarańczowy
            return;
        }
        if (minutes >= 15) {
            tvSummary.setTextColor(Color.GREEN);
            return;
        }
        tvSummary.setTextColor(Color.BLACK);
    }

    private void loadSettings() {
        swReminders.setChecked(prefsHelper.loadRemindersEnabled());
        swAdaptiveBreak.setChecked(prefsHelper.loadAdaptiveBreak());
        int minutes = prefsHelper.loadSessionMinutes();
        sbSession.setProgress(minutesToProgress(minutes));
        tvSessionValue.setText(minutes + " min");
    }

    private int progressToMinutes(int progress) {
        return 15 + (progress * 5);
    }

    private int minutesToProgress(int minutes) {
        return (minutes - 15) / 5;
    }
}