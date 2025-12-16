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
      int alarmId = intent.getIntExtra("alarmId", 0);

      // Start Full Screen Activity
      Intent i = new Intent(context, AlarmActivity.class);
      i.putExtra("alarmId", alarmId);
      i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
      context.startActivity(i);

      // Start looping sound
      if (mediaPlayer == null) {
         mediaPlayer = MediaPlayer.create(context, Settings.System.DEFAULT_ALARM_ALERT_URI);
         mediaPlayer.setLooping(true);
         mediaPlayer.start();
      }
   }
}


