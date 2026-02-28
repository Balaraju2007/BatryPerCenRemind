package com.example.myapplication;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.VideoView;

public class MainActivity extends AppCompatActivity {

    private int selectedLevel = 50;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SeekBar seekBar = findViewById(R.id.seekBar);
        TextView text = findViewById(R.id.percentText);
        Button startBtn = findViewById(R.id.startBtn);
        Button stopBtn = findViewById(R.id.stopBtn);
        Button selectSongBtn = findViewById(R.id.selectSongBtn);
        Button stopSongBtn = findViewById(R.id.stopSongBtn);
        Button saveBtn = findViewById(R.id.saveBtn);
        Button increaseBtn = findViewById(R.id.increaseBtn);
        Button decreaseBtn = findViewById(R.id.decreaseBtn);
        Button demoBtn = findViewById(R.id.demoBtn);
        Button stopDemoBtn = findViewById(R.id.stopDemoBtn);
        VideoView demoVideoView = findViewById(R.id.demoVideoView);

        // Load saved target
        selectedLevel = Prefs.getTriggerLevel(this) != -1 ? Prefs.getTriggerLevel(this) : 50;
        seekBar.setMax(100);
        seekBar.setProgress(selectedLevel);
        text.setText("Target: " + selectedLevel + "%");

        // SeekBar listener
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int value, boolean fromUser) {
                selectedLevel = value;
                text.setText("Target: " + value + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Increase / Decrease buttons
        increaseBtn.setOnClickListener(v -> {
            if (selectedLevel < 100) selectedLevel++;
            seekBar.setProgress(selectedLevel);
            text.setText("Target: " + selectedLevel + "%");
        });

        decreaseBtn.setOnClickListener(v -> {
            if (selectedLevel > 0) selectedLevel--;
            seekBar.setProgress(selectedLevel);
            text.setText("Target: " + selectedLevel + "%");
        });

        // Save Target
        saveBtn.setOnClickListener(v -> {
            Prefs.saveTriggerLevel(MainActivity.this, selectedLevel);
            Prefs.setMusicStopped(MainActivity.this, false); // reset stop-music flag
            Intent updateIntent = new Intent("com.example.myapplication.UPDATE_TARGET");
            updateIntent.putExtra("target", selectedLevel);
            sendBroadcast(updateIntent);
        });

        // Start Service
        startBtn.setOnClickListener(v -> {
            Prefs.setMusicStopped(MainActivity.this, false); // reset stop-music flag
            Intent i = new Intent(this, AlarmService.class);
            ContextCompat.startForegroundService(this, i);
        });

        // Stop Service
        stopBtn.setOnClickListener(v -> stopService(new Intent(this, AlarmService.class)));

        // Select Song
        selectSongBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("audio/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, 1001);
            Prefs.setMusicStopped(MainActivity.this, false); // reset stop flag
        });

        // Stop Song permanently
        stopSongBtn.setOnClickListener(v -> {
            if (BatteryReceiver.isPlaying && BatteryReceiver.player != null) {
                BatteryReceiver.player.stop();
                BatteryReceiver.player.release();
                BatteryReceiver.player = null;
                BatteryReceiver.isPlaying = false;
                Prefs.setMusicStopped(MainActivity.this, true); // prevent auto restart
            }
        });

        // Demo video play
        demoBtn.setOnClickListener(v -> {
            demoVideoView.setVisibility(View.VISIBLE);
            stopDemoBtn.setVisibility(View.VISIBLE);
            Uri videoUri = Uri.parse("android.resource://" + getPackageName() + "/" + R.raw.demo_video);
            demoVideoView.setVideoURI(videoUri);
            demoVideoView.start();
        });

        // Stop demo video
        stopDemoBtn.setOnClickListener(v -> {
            if (demoVideoView.isPlaying()) {
                demoVideoView.pause();
                demoVideoView.setVisibility(View.GONE);
                stopDemoBtn.setVisibility(View.GONE);
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
                Prefs.saveSongUri(this, uri.toString());
            }
        }
    }
}