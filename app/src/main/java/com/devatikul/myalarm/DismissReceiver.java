package com.devatikul.myalarm;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class DismissReceiver extends BroadcastReceiver {

   @Override
   public void onReceive(Context context, Intent intent) {

      if (AlarmReceiver.mediaPlayer != null) {
         AlarmReceiver.mediaPlayer.stop();
         AlarmReceiver.mediaPlayer.release();
         AlarmReceiver.mediaPlayer = null;
      }

      NotificationManager manager =
              (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
      manager.cancel(1);
   }
}

