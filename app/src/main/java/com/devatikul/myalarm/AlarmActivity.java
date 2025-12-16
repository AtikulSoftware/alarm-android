package com.devatikul.myalarm;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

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

      alarmId = getIntent().getIntExtra("alarmId", 0);
      findViewById(R.id.btnDismiss).setOnClickListener(v -> dismissAlarm());
      findViewById(R.id.btnSnooze).setOnClickListener(v -> snoozeAlarm());

   } // onCreate bundle end here ==========

   private void dismissAlarm() {
      if (AlarmReceiver.mediaPlayer != null) {
         AlarmReceiver.mediaPlayer.stop();
         AlarmReceiver.mediaPlayer.release();
         AlarmReceiver.mediaPlayer = null;
      }
      finish();
   }

   @SuppressLint("ScheduleExactAlarm")
   private void snoozeAlarm() {
      if (AlarmReceiver.mediaPlayer != null) {
         AlarmReceiver.mediaPlayer.stop();
         AlarmReceiver.mediaPlayer.release();
         AlarmReceiver.mediaPlayer = null;
      }

      Calendar c = Calendar.getInstance();
      c.add(Calendar.MINUTE, 5); // 5 min snooze

      Intent intent = new Intent(this, AlarmReceiver.class);
      intent.putExtra("alarmId", alarmId);
      PendingIntent pi = PendingIntent.getBroadcast(
              this,
              alarmId,
              intent,
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

      AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
      am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pi);
      finish();
   }

} // public class end here ================