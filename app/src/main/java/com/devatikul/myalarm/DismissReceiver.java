package com.devatikul.myalarm;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.devatikul.myalarm.helper.AlarmReceiverHelper;

public class DismissReceiver extends BroadcastReceiver {
   @Override
   public void onReceive(Context context, Intent intent) {
      int alarmId = intent.getIntExtra("alarmId", 0);

      // Stop looping sound
      if (AlarmReceiverHelper.mediaPlayer != null) {
         AlarmReceiverHelper.mediaPlayer.stop();
         AlarmReceiverHelper.mediaPlayer.release();
         AlarmReceiverHelper.mediaPlayer = null;
      }

      // Stop vibration
      if (AlarmReceiverHelper.vibrator != null) {
         AlarmReceiverHelper.vibrator.cancel();
         AlarmReceiverHelper.vibrator = null;
      }

      // Cancel notification
      NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
      manager.cancel(alarmId);
   }
}


