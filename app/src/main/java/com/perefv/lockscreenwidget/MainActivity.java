package com.perefv.lockscreenwidget;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);

        Button openSettings = findViewById(R.id.open_settings);
        openSettings.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        Button testLock = findViewById(R.id.test_lock);
        testLock.setOnClickListener(v -> LockAccessibilityService.lockScreen());
    }

    @Override
    protected void onResume() {
        super.onResume();
        status.setText(LockAccessibilityService.isRunning()
                ? R.string.status_enabled
                : R.string.status_disabled);
    }
}
