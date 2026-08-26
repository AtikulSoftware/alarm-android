package com.devatikul.myalarm.helper;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;

import com.devatikul.myalarm.AlarmReceiver;
import com.devatikul.myalarm.MainActivity;
import com.devatikul.myalarm.model.Alarm;

import java.util.Calendar;
import java.util.Collections;
import java.util.List;

public class AlarmScheduler {

    @SuppressLint("ScheduleExactAlarm")
    public static void setAlarm(Context context, Alarm alarm) {
        long triggerTime = alarm.timeInMillis;
        
        if (alarm.isRepeating()) {
            triggerTime = getNextRepeatingTime(alarm);
        } else if (triggerTime <= System.currentTimeMillis()) {
            // If it's a one-shot alarm and time passed, don't set
            return;
        }

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.putExtra("alarmId", alarm.id);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            AlarmManager.AlarmClockInfo alarmClockInfo = new AlarmManager.AlarmClockInfo(
                    triggerTime,
                    getPendingIntentToOpenApp(context)
            );
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent);
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
            );
        }
    }

    private static long getNextRepeatingTime(Alarm alarm) {
        List<Integer> days = alarm.getRepeatingDays();
        Collections.sort(days);

        Calendar now = Calendar.getInstance();
        int today = now.get(Calendar.DAY_OF_WEEK);

        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, alarm.hour);
        next.set(Calendar.MINUTE, alarm.minute);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);

        // Check if today is one of the days and the time hasn't passed
        if (days.contains(today) && next.getTimeInMillis() > now.getTimeInMillis()) {
            return next.getTimeInMillis();
        }

        // Find the next day in the list
        int daysUntilNext = -1;
        for (int day : days) {
            if (day > today) {
                daysUntilNext = day - today;
                break;
            }
        }

        // If no day found later this week, take the first day of next week
        if (daysUntilNext == -1) {
            daysUntilNext = (7 - today) + days.get(0);
        }

        next.add(Calendar.DAY_OF_YEAR, daysUntilNext);
        return next.getTimeInMillis();
    }

    public static void cancelAlarm(Context context, Alarm alarm) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                alarm.id,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
    }

    private static PendingIntent getPendingIntentToOpenApp(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        return PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }
}
