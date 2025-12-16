package com.devatikul.myalarm;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devatikul.myalarm.helper.AlarmDBHelper;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

   AlarmDBHelper db;
   RecyclerView recyclerView;
   AlarmAdapter adapter;

   @Override
   protected void onCreate(Bundle savedInstanceState) {
      super.onCreate(savedInstanceState);
      EdgeToEdge.enable(this);
      setContentView(R.layout.activity_main);
      ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
         Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
         v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
         return insets;
      });

      db = new AlarmDBHelper(this);

      recyclerView = findViewById(R.id.recyclerView);
      recyclerView.setLayoutManager(new LinearLayoutManager(this));

      loadAlarms();

      findViewById(R.id.btn_add_alarm).setOnClickListener(v -> openPicker());

   } // onCrete bundle end here =========

   private void openPicker() {
      Calendar now = Calendar.getInstance();

      new TimePickerDialog(this, (tp, h, m) -> {
         long alarmId = db.insertAlarm(h, m); // 🔥 insert() থেকে ID নাও
         setSystemAlarm(h, m, (int) alarmId); // 🔥 ID ব্যবহার করে alarm set
         loadAlarms();
      },
              now.get(Calendar.HOUR_OF_DAY),
              now.get(Calendar.MINUTE),
              false).show(); // AM/PM
   }

   @SuppressLint("ScheduleExactAlarm")
   private void setSystemAlarm(int hour, int minute, int id) {
      Calendar calendar = Calendar.getInstance();
      calendar.set(Calendar.HOUR_OF_DAY, hour);
      calendar.set(Calendar.MINUTE, minute);
      calendar.set(Calendar.SECOND, 0);

      if (calendar.before(Calendar.getInstance())) {
         calendar.add(Calendar.DATE, 1);
      }

      Intent intent = new Intent(this, AlarmReceiver.class);
      PendingIntent pendingIntent = PendingIntent.getBroadcast(
              this, id, intent,
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
      );

      AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
      am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
   }


   private void loadAlarms() {
      adapter = new AlarmAdapter(this, db.getAllAlarms(), db);
      recyclerView.setAdapter(adapter);
   }

} // public class end here ==============