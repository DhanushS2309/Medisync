package com.example.healthtracker;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.os.SystemClock;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class HealthMonitoringService extends Service {

    private static final String TAG = "HealthMonitoringService";
    private static final String CHANNEL_ID = "HealthAlerts";
    private DatabaseReference databaseReference;
    private String deviceId, patientName;
    private MediaPlayer mediaPlayer;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "STOP_ALARM".equals(intent.getAction())) {
            stopAlarm();
            return START_NOT_STICKY;
        }

        deviceId = intent.getStringExtra("deviceId");
        patientName = intent.getStringExtra("patientName");

        if (deviceId != null) {
            startRealTimeMonitoring();
        } else {
            Log.e(TAG, "Device ID is null, cannot fetch data.");
        }

        // Start Foreground Service to Keep it Alive
        startForeground(2, createPersistentNotification());

        return START_STICKY; // Ensures Service Restarts if Killed
    }

    private void startRealTimeMonitoring() {
        databaseReference = FirebaseDatabase.getInstance().getReference("Devices");

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot deviceSnapshot : snapshot.getChildren()) {
                    String deviceId = deviceSnapshot.getKey();

                    Long ecg = deviceSnapshot.child("ecg").getValue(Long.class);
                    Long oxygen = deviceSnapshot.child("oxygen").getValue(Long.class);
                    Long pulseRate = deviceSnapshot.child("pulserate").getValue(Long.class);
                    Long temperature = deviceSnapshot.child("temperature").getValue(Long.class);
                    Long dbp = deviceSnapshot.child("Dbp").getValue(Long.class);
                    Long sbp = deviceSnapshot.child("Sbp").getValue(Long.class);

                    fetchPatientName(deviceId, ecg, oxygen, pulseRate, temperature, dbp, sbp);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to fetch device data: " + error.getMessage());
            }
        });
    }

    private void fetchPatientName(String deviceId, Long ecg, Long oxygen, Long pulseRate, Long temperature, Long dbp, Long sbp) {
        DatabaseReference patientRef = FirebaseDatabase.getInstance().getReference("Patients");

        patientRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String fetchedName = "Unknown Patient";  // Default name

                for (DataSnapshot patientSnapshot : snapshot.getChildren()) {
                    String storedDeviceId = patientSnapshot.child("deviceId").getValue(String.class);
                    if (storedDeviceId != null && storedDeviceId.equals(deviceId)) {
                        fetchedName = patientSnapshot.child("name").getValue(String.class);
                        break; // Exit loop once we find a match
                    }
                }

                Log.d(TAG, "Fetched patient name: " + fetchedName);
                checkAndNotify(fetchedName, ecg, oxygen, pulseRate, temperature, dbp, sbp);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to fetch patient name: " + error.getMessage());
                checkAndNotify("Unknown Patient", ecg, oxygen, pulseRate, temperature, dbp, sbp);
            }
        });
    }



    private void checkAndNotify(String patientName, Long ecg, Long oxygen, Long pulseRate, Long temperature, Long dbp, Long sbp) {
        StringBuilder warningMessage = new StringBuilder();

        if (ecg != null && (ecg < 50 || ecg > 120)) {
            warningMessage.append("ECG out of range: ").append(ecg).append(" BPM\n");
        }

        if (oxygen != null && oxygen < 90) {
            warningMessage.append("Low Oxygen: ").append(oxygen).append("%\n");
        }

        if (pulseRate != null && (pulseRate < 50 || pulseRate > 120)) {
            warningMessage.append("Abnormal Pulse Rate: ").append(pulseRate).append(" BPM\n");
        }

        if (temperature != null && (temperature < 36 || temperature > 38.5)) {
            warningMessage.append("Abnormal Temperature: ").append(temperature).append("°C\n");
        }

        if (sbp != null && (sbp < 90 || sbp > 140)) {
            warningMessage.append("Systolic BP out of range: ").append(sbp).append(" mmHg\n");
        }

        if (dbp != null && (dbp < 60 || dbp > 90)) {
            warningMessage.append("Diastolic BP out of range: ").append(dbp).append(" mmHg\n");
        }

        if (warningMessage.length() > 0) {
            sendNotification(patientName, warningMessage.toString());
            playAlarm();
        }
    }

    private void sendNotification(String patientName, String message) {
        Log.d(TAG, "Sending notification for patient: " + patientName);

        Intent stopIntent = new Intent(this, HealthMonitoringService.class);
        stopIntent.setAction("STOP_ALARM");

        PendingIntent stopPendingIntent = PendingIntent.getService(
                this,
                0,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.warning)
                .setContentTitle("🚨 Health Alert for " + patientName)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .addAction(R.drawable.logo, "Stop Alarm", stopPendingIntent)
                .setAutoCancel(true);

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.notify(1, builder.build());
    }

    private void playAlarm() {
        if (mediaPlayer == null) {
            mediaPlayer = MediaPlayer.create(this, R.raw.alarm_sound);
            mediaPlayer.setLooping(false);
        }
        mediaPlayer.start();
    }

    private void stopAlarm() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }

        // Remove notification but keep service running
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            notificationManager.cancel(1); // Cancel alert notification
        }
    }


    private Notification createPersistentNotification() {
        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo)
                .setContentTitle("Health Monitoring Active")
                .setContentText("Monitoring patient vitals in real-time.")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setContentIntent(PendingIntent.getActivity(
                        this, 0, new Intent(this, MainActivity.class),
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                ))
                .build();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Health Alerts",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public void onDestroy() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        // Restart service if killed
        Intent restartService = new Intent(getApplicationContext(), HealthMonitoringService.class);
        restartService.putExtra("deviceId", deviceId);
        restartService.putExtra("patientName", patientName);

        PendingIntent restartPending = PendingIntent.getService(
                this, 1, restartService, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.set(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + 5000, // Restart in 5 sec
                    restartPending
            );
        }

        super.onDestroy();
    }
}
