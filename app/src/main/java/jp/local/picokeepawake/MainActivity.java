package jp.local.picokeepawake;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public final class MainActivity extends Activity {
    private TextView statusView;
    private Button startButton;
    private Button stopButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusView = findViewById(R.id.status);
        startButton = findViewById(R.id.start_button);
        stopButton = findViewById(R.id.stop_button);

        startButton.setOnClickListener(view ->
                startForegroundService(new Intent(this, KeepAwakeService.class)));
        stopButton.setOnClickListener(view ->
                stopService(new Intent(this, KeepAwakeService.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        KeepAwakeService.setStateListener(this::refreshStatus);
        refreshStatus();
    }

    @Override
    protected void onPause() {
        KeepAwakeService.setStateListener(null);
        super.onPause();
    }

    private void refreshStatus() {
        boolean running = KeepAwakeService.isRunning();
        statusView.setText(running ? R.string.status_running : R.string.status_stopped);
        statusView.setTextColor(running ? 0xFFD2F8DF : 0xFFC9CED6);

        startButton.setSelected(running);
        startButton.setEnabled(!running);
        startButton.setText(running ? R.string.notification_title : R.string.start);
        startButton.setTextColor(running ? 0xFFD2F8DF : 0xFFF4F5F7);
        startButton.setBackgroundTintList(ColorStateList.valueOf(
                running ? 0xFF28543D : 0xFF50555E));
        stopButton.setEnabled(running);
    }
}
