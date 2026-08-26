package com.devatikul.myalarm;

import android.annotation.SuppressLint;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.devatikul.myalarm.helper.AlarmDBHelper;
import com.devatikul.myalarm.helper.AlarmReceiverHelper;
import com.devatikul.myalarm.helper.AlarmScheduler;
import com.devatikul.myalarm.model.Alarm;

import java.util.Calendar;

public class SnoozeReceiver extends BroadcastReceiver {
   @SuppressLint("UnsafeProtectedBroadcastReceiver")
   @Override
   public void onReceive(Context context, Intent intent) {
      int alarmId = intent.getIntExtra("alarmId", 0);
      if (AlarmReceiverHelper.mediaPlayer != null) {
         AlarmReceiverHelper.mediaPlayer.stop();
         AlarmReceiverHelper.mediaPlayer.release();
         AlarmReceiverHelper.mediaPlayer = null;
      }
      if (AlarmReceiverHelper.vibrator != null) {
         AlarmReceiverHelper.vibrator.cancel();
         AlarmReceiverHelper.vibrator = null;
      }

      // Cancel notification
      NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
      manager.cancel(alarmId);

      Calendar c = Calendar.getInstance();
      c.add(Calendar.MINUTE, 5); // snooze 5 min

      AlarmDBHelper db = new AlarmDBHelper(context);
      Alarm originalAlarm = null;
      for (Alarm a : db.getAllAlarmsList()) {
         if (a.id == alarmId) {
            originalAlarm = a;
            break;
         }
      }

      if (originalAlarm != null) {
         Alarm snoozeAlarm = new Alarm(
                 alarmId,
                 c.getTimeInMillis(),
                 c.get(Calendar.HOUR_OF_DAY),
                 c.get(Calendar.MINUTE),
                 true,
                 "Snooze: " + (originalAlarm.label != null ? originalAlarm.label : ""),
                 originalAlarm.vibrate,
                 "" // One-shot
         );
         AlarmScheduler.setAlarm(context, snoozeAlarm);
      }
   }
}


