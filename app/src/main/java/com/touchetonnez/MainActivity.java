package com.touchetonnez;

import android.Manifest;
import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;

public class MainActivity extends Activity {

    private SharedPreferences prefs;
    private Button btnStart;
    private Button btnEnd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        prefs = getSharedPreferences(AlarmScheduler.PREFS, Context.MODE_PRIVATE);
        btnStart = findViewById(R.id.btnStart);
        btnEnd = findViewById(R.id.btnEnd);
        Switch sw = findViewById(R.id.switchActive);

        refreshLabels();
        sw.setChecked(prefs.getBoolean(AlarmScheduler.KEY_ACTIVE, false));

        btnStart.setOnClickListener(v -> pick(AlarmScheduler.KEY_START, 8));
        btnEnd.setOnClickListener(v -> pick(AlarmScheduler.KEY_END, 22));

        sw.setOnCheckedChangeListener((b, checked) -> {
            prefs.edit().putBoolean(AlarmScheduler.KEY_ACTIVE, checked).apply();
            AlarmScheduler.scheduleNext(this);
        });
    }

    private void pick(String key, int defaultHour) {
        int current = prefs.getInt(key, defaultHour);
        new TimePickerDialog(this, (view, hour, minute) -> {
            prefs.edit().putInt(key, hour).apply();
            refreshLabels();
            AlarmScheduler.scheduleNext(this);
        }, current, 0, true).show();
    }

    private void refreshLabels() {
        btnStart.setText("Début : " + prefs.getInt(AlarmScheduler.KEY_START, 8) + "h");
        btnEnd.setText("Fin : " + prefs.getInt(AlarmScheduler.KEY_END, 22) + "h");
    }
}
