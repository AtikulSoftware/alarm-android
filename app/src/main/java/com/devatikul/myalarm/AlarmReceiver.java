package com.devatikul.myalarm;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Build;
import android.provider.Settings;

import androidx.core.app.NotificationCompat;

public class AlarmReceiver extends BroadcastReceiver {

   public static MediaPlayer mediaPlayer;

   @Override
   public void onReceive(Context context, Intent intent) {

      if (mediaPlayer == null) {
         mediaPlayer = MediaPlayer.create(
                 context,
                 Settings.System.DEFAULT_ALARM_ALERT_URI
         );
         mediaPlayer.setLooping(true); // 🔁 Loop
         mediaPlayer.start();
      }

      showNotification(context);
   }

   private void showNotification(Context context) {
      NotificationManager manager =
              (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

      String channelId = "alarm_channel";

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
         NotificationChannel channel = new NotificationChannel(
                 channelId,
                 "Alarm",
                 NotificationManager.IMPORTANCE_HIGH
         );
         manager.createNotificationChannel(channel);
      }

      Intent dismissIntent = new Intent(context, DismissReceiver.class);
      PendingIntent dismissPending = PendingIntent.getBroadcast(
              context,
              0,
              dismissIntent,
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
      );

      Notification notification = new NotificationCompat.Builder(context, channelId)
              .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
              .setContentTitle("Alarm Ringing")
              .setContentText("Tap to dismiss")
              .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                      "Dismiss", dismissPending)
              .setOngoing(true)
              .setPriority(NotificationCompat.PRIORITY_HIGH)
              .build();

      manager.notify(1, notification);
   }
}


