package com.moroccanholidays.app.receiver;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.moroccanholidays.app.R;
import com.moroccanholidays.app.data.model.Holiday;

import java.util.Calendar;

public class NotificationHelper {
    public static final String CHANNEL_ID = "holiday_channel";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = context.getString(R.string.notification_channel_name);
            String description = context.getString(R.string.notification_channel_desc);
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    public static void scheduleAlarmsForHoliday(Context context, Holiday holiday) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        // Schedule 7 days before
        scheduleAlarm(context, alarmManager, holiday, 7);
        // Schedule 3 days before
        scheduleAlarm(context, alarmManager, holiday, 3);
        // Schedule on the day
        scheduleAlarm(context, alarmManager, holiday, 0);
    }

    private static void scheduleAlarm(Context context, AlarmManager alarmManager, Holiday holiday, int daysBefore) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(holiday.getDateMillis());
        cal.add(Calendar.DAY_OF_YEAR, -daysBefore);
        cal.set(Calendar.HOUR_OF_DAY, 9); // Alert at 9 AM
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);

        if (cal.getTimeInMillis() < System.currentTimeMillis()) return; // Already passed

        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("holiday_name", holiday.getName());
        intent.putExtra("days_before", daysBefore);
        
        int requestCode = holiday.getId() * 100 + daysBefore;
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pendingIntent);
        }
    }
}
