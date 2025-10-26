package com.example.healthtracker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class RingerModeReceiver extends BroadcastReceiver {

    public interface RingerModeListener {
        void onRingerModeChanged(boolean isSilent);
    }

    public static RingerModeListener listener;

    @Override
    public void onReceive(Context context, Intent intent) {
        AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        int mode = audioManager.getRingerMode();

        boolean isSilent = (mode == AudioManager.RINGER_MODE_SILENT || mode == AudioManager.RINGER_MODE_VIBRATE);

        // In-app alert
        if (listener != null) {
            listener.onRingerModeChanged(isSilent);
        }

        // Show notification if app not in foreground
        if (isSilent) {
            showNotification(context);
        }
    }

    private void showNotification(Context context) {
        String channelId = "ringer_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Silent Mode Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_lock_silent_mode)
                .setContentTitle("Phone in Silent Mode")
                .setContentText("Please turn off silent mode for important alerts.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ (API 33+): Requires POST_NOTIFICATIONS permission
            if (context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                NotificationManagerCompat.from(context).notify(1001, builder.build());
            }
            // Else: you can optionally request permission from user if app is in foreground
        } else {
            // For older Android versions, permission is granted by default
            NotificationManagerCompat.from(context).notify(1001, builder.build());
        }    }
}
