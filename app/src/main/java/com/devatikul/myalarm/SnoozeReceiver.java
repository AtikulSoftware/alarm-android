package com.devatikul.myalarm;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.devatikul.myalarm.helper.AlarmReceiverHelper;

import java.util.Calendar;

public class SnoozeReceiver extends BroadcastReceiver {
   @SuppressLint({"ScheduleExactAlarm", "UnsafeProtectedBroadcastReceiver"})
   @Override
   public void onReceive(Context context, Intent intent) {
      int alarmId = intent.getIntExtra("alarmId", 0);
      if (AlarmReceiverHelper.mediaPlayer != null) {
         AlarmReceiverHelper.mediaPlayer.stop();
         AlarmReceiverHelper.mediaPlayer.release();
         AlarmReceiverHelper.mediaPlayer = null;
      }

      Calendar c = Calendar.getInstance();
      c.add(Calendar.MINUTE, 5); // snooze 5 min

      Intent alarmIntent = new Intent(context, AlarmReceiver.class);
      alarmIntent.putExtra("alarmId", alarmId);

      PendingIntent pi = PendingIntent.getBroadcast(context, alarmId, alarmIntent,
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
      am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pi);
   }
}


