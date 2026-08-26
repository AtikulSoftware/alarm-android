package com.devatikul.myalarm;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Vibrator;
import android.provider.Settings;

import androidx.core.app.NotificationCompat;

import com.devatikul.myalarm.helper.AlarmDBHelper;
import com.devatikul.myalarm.helper.AlarmReceiverHelper;
import com.devatikul.myalarm.helper.AlarmScheduler;
import com.devatikul.myalarm.model.Alarm;

import java.util.List;

public class AlarmReceiver extends BroadcastReceiver {

   @Override
   public void onReceive(Context context, Intent intent) {
      int alarmId = intent.getIntExtra("alarmId", 0);
      
      AlarmDBHelper db = new AlarmDBHelper(context);
      Alarm alarm = null;
      List<Alarm> allAlarms = db.getAllAlarmsList();
      for (Alarm a : allAlarms) {
         if (a.id == alarmId) {
            alarm = a;
            break;
         }
      }

      if (alarm == null || !alarm.isActive) return;

      // Reschedule if repeating
      if (alarm.isRepeating()) {
         AlarmScheduler.setAlarm(context, alarm);
      } else {
         // One-shot alarm should be deactivated
         db.updateAlarmStatus(alarmId, 0);
      }

      // Looping alarm sound
      if (AlarmReceiverHelper.mediaPlayer == null) {
         AlarmReceiverHelper.mediaPlayer = MediaPlayer.create(context, Settings.System.DEFAULT_ALARM_ALERT_URI);
         AlarmReceiverHelper.mediaPlayer.setLooping(true);
         AlarmReceiverHelper.mediaPlayer.start();
      }

      // Vibrate if enabled
      if (alarm.vibrate) {
         Vibrator vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
         if (vibrator != null) {
            long[] pattern = {0, 500, 1000};
            vibrator.vibrate(pattern, 0);
            AlarmReceiverHelper.vibrator = vibrator;
         }
      }

      if (isAppForeground(context)) {
         Intent alarmIntent = new Intent(context, AlarmActivity.class);
         alarmIntent.putExtra("alarmId", alarmId);
         alarmIntent.putExtra("label", alarm.label);
         alarmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
         context.startActivity(alarmIntent);
      } else {
         showFullScreenNotification(context, alarmId, alarm.label);
      }
   }

   private boolean isAppForeground(Context context) {
      ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
      List<ActivityManager.RunningAppProcessInfo> processes = am.getRunningAppProcesses();
      for (ActivityManager.RunningAppProcessInfo process : processes) {
         if (process.processName.equals(context.getPackageName())) {
            return process.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND;
         }
      }
      return false;
   }

   private void showFullScreenNotification(Context context, int alarmId, String label) {
      String channelId = "alarm_channel";
      NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
         NotificationChannel channel = new NotificationChannel(channelId, "Alarm", NotificationManager.IMPORTANCE_HIGH);
         channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
         manager.createNotificationChannel(channel);
      }

      Intent fullScreenIntent = new Intent(context, AlarmActivity.class);
      fullScreenIntent.putExtra("alarmId", alarmId);
      fullScreenIntent.putExtra("label", label);
      fullScreenIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
      PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(
              context, alarmId, fullScreenIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
      );

      // Content Intent (when notification body is clicked)
      Intent contentIntent = new Intent(context, AlarmActivity.class);
      contentIntent.putExtra("alarmId", alarmId);
      contentIntent.putExtra("label", label);
      contentIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
      PendingIntent contentPendingIntent = PendingIntent.getActivity(
              context, alarmId, contentIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
      );

      Intent dismissIntent = new Intent(context, DismissReceiver.class);
      dismissIntent.putExtra("alarmId", alarmId);
      PendingIntent dismissPendingIntent = PendingIntent.getBroadcast(context, alarmId, dismissIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

      Intent snoozeIntent = new Intent(context, SnoozeReceiver.class);
      snoozeIntent.putExtra("alarmId", alarmId);
      PendingIntent snoozePendingIntent = PendingIntent.getBroadcast(context, alarmId, snoozeIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

      NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
              .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
              .setContentTitle("Alarm Ringing")
              .setContentText(label == null || label.isEmpty() ? "Tap to dismiss or snooze" : label)
              .setPriority(NotificationCompat.PRIORITY_HIGH)
              .setCategory(NotificationCompat.CATEGORY_ALARM)
              .setFullScreenIntent(fullScreenPendingIntent, true)
              .setContentIntent(contentPendingIntent)
              .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dismiss", dismissPendingIntent)
              .addAction(android.R.drawable.ic_media_pause, "Snooze", snoozePendingIntent)
              .setOngoing(false) // Changed to false so it can be swiped away if needed
              .setAutoCancel(true); // Changed to true to cancel when tapped

      manager.notify(alarmId, builder.build());
   }
}




