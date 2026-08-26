package com.devatikul.myalarm;

import android.app.AlarmManager;
import android.app.KeyguardManager;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.devatikul.myalarm.helper.AlarmDBHelper;
import com.devatikul.myalarm.helper.AlarmReceiverHelper;
import com.devatikul.myalarm.helper.AlarmScheduler;
import com.devatikul.myalarm.model.Alarm;

import java.util.Calendar;

public class AlarmActivity extends AppCompatActivity {

   private int alarmId;

   @Override
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      EdgeToEdge.enable(this);
      setContentView(R.layout.activity_alarm);
      ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
         Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
         v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
         return insets;
      });

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
         setShowWhenLocked(true);
         setTurnScreenOn(true);
         KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
         if (keyguardManager != null) {
            keyguardManager.requestDismissKeyguard(this, null);
         }
      } else {
         getWindow().addFlags(
                 WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                         WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                         WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                         WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
         );
      }

      alarmId = getIntent().getIntExtra("alarmId", 0);
      String label = getIntent().getStringExtra("label");
      
      TextView tvLabel = findViewById(R.id.tvLabelRinging);
      if (tvLabel != null) {
          tvLabel.setText(label == null || label.isEmpty() ? "Alarm Ringing" : label);
      }

      Button btnDismiss = findViewById(R.id.btnDismiss);
      Button btnSnooze = findViewById(R.id.btnSnooze);

      btnDismiss.setOnClickListener(v -> dismissAlarm());
      btnSnooze.setOnClickListener(v -> snoozeAlarm());

      getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
         @Override
         public void handleOnBackPressed() {}
      });

   } // onCreate bundle end here ==========

   private void dismissAlarm() {
      stopAlarmSound();
      cancelNotification();
      finish();
   }

   private void snoozeAlarm() {
      stopAlarmSound();
      cancelNotification();
      
      Calendar c = Calendar.getInstance();
      c.add(Calendar.MINUTE, 5);

      AlarmDBHelper db = new AlarmDBHelper(this);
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
          AlarmScheduler.setAlarm(this, snoozeAlarm);
      }

      finish();
   }

   private void stopAlarmSound() {
      if (AlarmReceiverHelper.mediaPlayer != null) {
         AlarmReceiverHelper.mediaPlayer.stop();
         AlarmReceiverHelper.mediaPlayer.release();
         AlarmReceiverHelper.mediaPlayer = null;
      }
      if (AlarmReceiverHelper.vibrator != null) {
         AlarmReceiverHelper.vibrator.cancel();
         AlarmReceiverHelper.vibrator = null;
      }
   }

   private void cancelNotification() {
      NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
      manager.cancel(alarmId);
   }

} // public class end here ================