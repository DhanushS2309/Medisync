package com.example.healthtracker;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import androidx.core.app.NotificationCompat;

import java.util.Calendar;

public class ReminderService extends Service {

    private static final String CHANNEL_ID = "BP_UPDATE_REMINDER";
    private static final int NOTIFICATION_ID = 1;
    private static final int REQUEST_CODE = 101;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        scheduleReminder();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        String patientName = intent.getStringExtra("patientName");

        // If intent does not have the name, fetch it from SharedPreferences
        if (patientName == null) {
            patientName = getStoredPatientName();
        } else {
            savePatientName(patientName); // Save it when received first time
        }

        sendReminderNotification(patientName);
        return START_STICKY;
    }

    private void savePatientName(String patientName) {
        getSharedPreferences("HealthTrackerPrefs", MODE_PRIVATE)
                .edit()
                .putString("patient_name", patientName)
                .apply();
    }

    private String getStoredPatientName() {
        return getSharedPreferences("HealthTrackerPrefs", MODE_PRIVATE)
                .getString("patient_name", "Unknown Patient");
    }



    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "BP Update Reminder",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void sendReminderNotification(String patientName) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo)
                .setContentTitle("BP Update Reminder")
                .setContentText("Update BP Values of Patients | Ignore notification if already updated")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, builder.build());
        }
    }

    private void scheduleReminder() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderService.class);
        PendingIntent pendingIntent = PendingIntent.getService(this, REQUEST_CODE, intent, PendingIntent.FLAG_IMMUTABLE);

        // Schedule first notification at 9 AM
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 10);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        long firstTriggerTime = calendar.getTimeInMillis();
        long repeatInterval = 60 * 60 * 1000; // 1 hour

        if (alarmManager != null) {
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, firstTriggerTime, AlarmManager.INTERVAL_DAY, pendingIntent);

            for (int i = 1; i <= 3; i++) {
                long nextTriggerTime = firstTriggerTime + (i * repeatInterval);
                PendingIntent repeatIntent = PendingIntent.getService(this, REQUEST_CODE + i, intent, PendingIntent.FLAG_IMMUTABLE);
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, nextTriggerTime, repeatIntent);
            }
        }
    }



    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
