package com.example.healthtracker;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NetworkChangeReceiver extends BroadcastReceiver {

    public interface ConnectivityReceiverListener {
        void onNetworkConnectionChanged(boolean isConnected);
    }

    public static ConnectivityReceiverListener listener;

    @Override
    public void onReceive(Context context, Intent intent) {
        boolean isConnected = isInternetAvailable(context);

        // Notify in-app listener
        if (listener != null) {
            listener.onNetworkConnectionChanged(isConnected);
        }

        // If app is not open or user isn't listening, still notify
        if (!isConnected) {
            showNotification(context);
        }
    }

    private boolean isInternetAvailable(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnected();
    }

    private void showNotification(Context context) {
        String channelId = "network_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Network Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.stat_notify_error)
                .setContentTitle("No Internet Connection")
                .setContentText("Please turn on Wi-Fi or Mobile Data.")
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
        }
    }
}
