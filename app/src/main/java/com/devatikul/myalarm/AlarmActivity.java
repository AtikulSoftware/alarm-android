package com.devatikul.myalarm;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.devatikul.myalarm.helper.AlarmReceiverHelper;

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

      getWindow().addFlags(
              WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON |
                      WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
                      WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
                      WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
      );

      alarmId = getIntent().getIntExtra("alarmId", 0);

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
      finish();
   }

   @SuppressLint("ScheduleExactAlarm")
   private void snoozeAlarm() {
      stopAlarmSound();
      Calendar c = Calendar.getInstance();
      c.add(Calendar.MINUTE, 5);

      Intent intent = new Intent(this, AlarmReceiver.class);
      intent.putExtra("alarmId", alarmId);
      PendingIntent pi = PendingIntent.getBroadcast(this, alarmId, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

      AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
      am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pi);

      finish();
   }

   private void stopAlarmSound() {
      if (AlarmReceiverHelper.mediaPlayer != null) {
         AlarmReceiverHelper.mediaPlayer.stop();
         AlarmReceiverHelper.mediaPlayer.release();
         AlarmReceiverHelper.mediaPlayer = null;
      }
   }

} // public class end here ================