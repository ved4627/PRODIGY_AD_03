package com.example.prodigy_ad_03;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvTime;
    private Button btnStart, btnPause, btnReset, btnLap;
    private LinearLayout lapsContainer;

    private Handler handler = new Handler();
    private long startTime = 0L, timeInMs = 0L, timeSwapBuff = 0L, updateTime = 0L;
    private boolean isRunning = false;
    private int lapCount = 1;

    private Runnable updateTimeThread = new Runnable() {
        public void run() {
            timeInMs = SystemClock.uptimeMillis() - startTime;
            updateTime = timeSwapBuff + timeInMs;

            int secs = (int) (updateTime / 1000);
            int mins = secs / 60;
            secs = secs % 60;
            int milliseconds = (int) (updateTime % 1000);

            tvTime.setText(String.format(Locale.getDefault(), "%02d:%02d:%03d", mins, secs, milliseconds));
            handler.postDelayed(this, 10);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTime = findViewById(R.id.tvTime);
        btnStart = findViewById(R.id.btnStart);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
        btnLap = findViewById(R.id.btnLap);
        lapsContainer = findViewById(R.id.lapsContainer);

        btnStart.setOnClickListener(v -> {
            if (!isRunning) {
                startTime = SystemClock.uptimeMillis();
                handler.postDelayed(updateTimeThread, 0);
                isRunning = true;
            }
        });

        btnPause.setOnClickListener(v -> {
            if (isRunning) {
                timeSwapBuff += timeInMs;
                handler.removeCallbacks(updateTimeThread);
                isRunning = false;
            }
        });

        btnLap.setOnClickListener(v -> {
            if (isRunning) {
                String lapTime = tvTime.getText().toString();
                TextView lapTextView = new TextView(MainActivity.this);
                lapTextView.setText("Lap " + lapCount + " : " + lapTime);
                lapTextView.setTextColor(Color.WHITE);
                lapTextView.setTextSize(20);
                lapTextView.setPadding(0, 10, 0, 10);
                lapsContainer.addView(lapTextView, 0); // Adds new lap at the top
                lapCount++;
            }
        });

        btnReset.setOnClickListener(v -> {
            startTime = 0L;
            timeInMs = 0L;
            timeSwapBuff = 0L;
            updateTime = 0L;
            tvTime.setText("00:00:000");
            lapsContainer.removeAllViews();
            lapCount = 1;
            handler.removeCallbacks(updateTimeThread);
            isRunning = false;
        });
    }
}