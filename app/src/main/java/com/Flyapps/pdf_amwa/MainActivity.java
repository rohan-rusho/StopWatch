package com.Flyapps.pdf_amwa;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView textElapsedTime;
    private AppCompatButton btnStart, btnPause, btnReset, btnLap, btnShare, btnResetBottom;
    private CardView lapsCardSpotWatch;
    private LinearLayout lapsListSpotWatch;
    private TextView textLapHint;

    private Handler handler = new Handler();
    private long startTime = 0L;
    private long pauseOffset = 0L;
    private boolean running = false;
    private List<String> laps = new ArrayList<>();
    private Runnable updateTimerRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textElapsedTime = findViewById(R.id.textElapsedTime);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
        btnLap = findViewById(R.id.btnLap);
        btnShare = findViewById(R.id.btnShare);
        btnResetBottom = findViewById(R.id.btnResetBottom);
        lapsCardSpotWatch = findViewById(R.id.lapsCardSpotWatch);
        lapsListSpotWatch = findViewById(R.id.lapsListSpotWatch);
        textLapHint = findViewById(R.id.textLapHint);

        btnStart.setOnClickListener(v -> startStopwatch());
        btnPause.setOnClickListener(v -> pauseStopwatch());
        btnReset.setOnClickListener(v -> resetStopwatch());
        btnLap.setOnClickListener(v -> recordLap());
        btnShare.setOnClickListener(v -> shareTime());
        btnResetBottom.setOnClickListener(v -> resetStopwatch());

        updateTimerRunnable = new Runnable() {
            @Override
            public void run() {
                if (running) {
                    long elapsed = System.currentTimeMillis() - startTime + pauseOffset;
                    textElapsedTime.setText(formatTime(elapsed));
                    handler.postDelayed(this, 10);
                }
            }
        };

        // Show lap hint initially
        showLapHint();
    }

    private void startStopwatch() {
        if (!running) {
            startTime = System.currentTimeMillis();
            running = true;
            handler.post(updateTimerRunnable);
        }
    }

    private void pauseStopwatch() {
        if (running) {
            running = false;
            pauseOffset += System.currentTimeMillis() - startTime;
            handler.removeCallbacks(updateTimerRunnable);
        }
    }

    private void resetStopwatch() {
        running = false;
        startTime = 0L;
        pauseOffset = 0L;
        textElapsedTime.setText("00:00:00.000");
        handler.removeCallbacks(updateTimerRunnable);
        laps.clear();
        lapsListSpotWatch.removeAllViews();
        showLapHint();
    }

    private void recordLap() {
        long elapsed = running ? System.currentTimeMillis() - startTime + pauseOffset : pauseOffset;
        String lapTime = formatTime(elapsed);
        laps.add(lapTime);
        displayLaps();
    }

    private void displayLaps() {
        lapsListSpotWatch.removeAllViews();
        if (laps.isEmpty()) {
            showLapHint();
        } else {
            textLapHint.setVisibility(View.GONE);
            for (int i = 0; i < laps.size(); i++) {
                TextView lapView = new TextView(this);
                lapView.setText(String.format(Locale.getDefault(), "Lap %d: %s", i + 1, laps.get(i)));
                lapView.setTextSize(16f);
                lapView.setTextColor(getResources().getColor(android.R.color.black));
                lapView.setPadding(0, 8, 0, 8);
                lapsListSpotWatch.addView(lapView);
            }
        }
    }

    private void showLapHint() {
        textLapHint.setVisibility(View.VISIBLE);
    }

    private String formatTime(long millis) {
        int ms = (int) (millis % 1000);
        int sec = (int) ((millis / 1000) % 60);
        int min = (int) ((millis / (1000 * 60)) % 60);
        int hr = (int) ((millis / (1000 * 60 * 60)));
        return String.format(Locale.getDefault(), "%02d:%02d:%02d.%03d", hr, min, sec, ms);
    }

    private void shareTime() {
        StringBuilder shareText = new StringBuilder();
        shareText.append("Elapsed Time: ").append(textElapsedTime.getText().toString());
        if (!laps.isEmpty()) {
            shareText.append("\nLaps:\n");
            for (int i = 0; i < laps.size(); i++) {
                shareText.append(String.format(Locale.getDefault(), "Lap %d: %s\n", i + 1, laps.get(i)));
            }
        }
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText.toString());
        startActivity(Intent.createChooser(shareIntent, "Share SpotWatch Time"));
    }
}