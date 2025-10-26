package com.example.healthtracker;

import android.app.AlertDialog;
import android.content.IntentFilter;
import android.media.AudioManager;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public abstract class BaseActivity extends AppCompatActivity {

    private NetworkChangeReceiver networkReceiver = new NetworkChangeReceiver();
    private RingerModeReceiver ringerReceiver = new RingerModeReceiver();
    private AlertDialog internetDialog;
    private AlertDialog silentDialog;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Register internet listener
        NetworkChangeReceiver.listener = isConnected -> {
            if (!isConnected) {
                showInternetAlert();
            } else {
                dismissInternetAlert();
            }
        };

        // Register silent/vibrate listener
        RingerModeReceiver.listener = isSilent -> {
            if (isSilent) {
                showSilentAlert();
            } else {
                dismissSilentAlert();
            }
        };
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerReceiver(networkReceiver, new IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"));
        registerReceiver(ringerReceiver, new IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION));

        // Manually trigger check for silent mode
        checkSilentStatus();
    }

    @Override
    protected void onPause() {
        super.onPause();
        unregisterReceiver(networkReceiver);
        unregisterReceiver(ringerReceiver);
    }

    private void showInternetAlert() {
        if (internetDialog == null || !internetDialog.isShowing()) {
            internetDialog = new AlertDialog.Builder(this)
                    .setTitle("No Internet Connection")
                    .setMessage("Please enable Wi-Fi or Mobile Data.")
                    .setCancelable(false)
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void dismissInternetAlert() {
        if (internetDialog != null && internetDialog.isShowing()) {
            internetDialog.dismiss();
        }
    }

    private void showSilentAlert() {
        if (silentDialog == null || !silentDialog.isShowing()) {
            silentDialog = new AlertDialog.Builder(this)
                    .setTitle("Silent Mode Enabled")
                    .setMessage("Please disable Silent or Vibrate mode for full app functionality.")
                    .setCancelable(false)
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void dismissSilentAlert() {
        if (silentDialog != null && silentDialog.isShowing()) {
            silentDialog.dismiss();
        }
    }

    private void checkSilentStatus() {
        try {
            AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
            if (audioManager != null) {
                int mode = audioManager.getRingerMode();
                boolean isSilent = (mode == AudioManager.RINGER_MODE_SILENT || mode == AudioManager.RINGER_MODE_VIBRATE);
                if (RingerModeReceiver.listener != null) {
                    RingerModeReceiver.listener.onRingerModeChanged(isSilent);
                }
            }
        } catch (SecurityException e) {
            e.printStackTrace(); // Log it or show a safe fallback
        }
    }

}
