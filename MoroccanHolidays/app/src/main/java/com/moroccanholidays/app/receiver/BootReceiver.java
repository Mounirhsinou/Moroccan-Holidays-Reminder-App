package com.moroccanholidays.app.receiver;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import com.moroccanholidays.app.data.local.AppDatabase;
import com.moroccanholidays.app.data.model.Holiday;

import java.util.List;
import java.util.concurrent.Executors;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            SharedPreferences prefs = context.getSharedPreferences("Settings", Context.MODE_PRIVATE);
            if (!prefs.getBoolean("notifications", true)) return;

            NotificationHelper.createNotificationChannel(context);
            
            // Re-schedule all alarms here in background
            Executors.newSingleThreadExecutor().execute(() -> {
                List<Holiday> holidays = AppDatabase.getDatabase(context).holidayDao().getAllHolidays().getValue();
                if (holidays != null) {
                    for (Holiday h : holidays) {
                        NotificationHelper.scheduleAlarmsForHoliday(context, h);
                    }
                }
            });
        }
    }
}
