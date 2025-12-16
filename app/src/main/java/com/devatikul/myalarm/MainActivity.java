package com.devatikul.myalarm;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devatikul.myalarm.helper.AlarmDBHelper;
import com.devatikul.myalarm.model.Alarm;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

   AlarmDBHelper db;
   RecyclerView recyclerView;
   private TextView tvNoAlarms;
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

      tvNoAlarms = findViewById(R.id.tvNoAlarms);
      recyclerView = findViewById(R.id.recyclerView);
      recyclerView.setLayoutManager(new LinearLayoutManager(this));

      loadAlarms();
      findViewById(R.id.btn_add_alarm).setOnClickListener(v -> openDateTimePicker());

   } // onCrete bundle end here =========

   private void loadAlarms() {
      if (db.getAllAlarmsList().isEmpty()) {
         tvNoAlarms.setVisibility(View.VISIBLE);
         recyclerView.setVisibility(View.GONE);
      } else {
         tvNoAlarms.setVisibility(View.GONE);
         recyclerView.setVisibility(View.VISIBLE);

         adapter = new AlarmAdapter(this, db.getAllAlarmsList(), db);
         recyclerView.setAdapter(adapter);
      }
   }

   private void openDateTimePicker() {
      Calendar calendar = Calendar.getInstance();

      // Step 1: Pick Date
      DatePickerDialog datePicker = new DatePickerDialog(this,
              (view, year, month, dayOfMonth) -> {
                 calendar.set(Calendar.YEAR, year);
                 calendar.set(Calendar.MONTH, month);
                 calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                 // Step 2: Pick Time
                 TimePickerDialog timePicker = new TimePickerDialog(this,
                         (tp, hourOfDay, minute) -> {
                            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                            calendar.set(Calendar.MINUTE, minute);
                            calendar.set(Calendar.SECOND, 0);

                            // Insert into DB
                            long id = db.insertAlarm(calendar.getTimeInMillis());

                            // Reload alarms
                            loadAlarms();

                            // Set system alarm
                            Alarm alarm = new Alarm((int) id, calendar.getTimeInMillis(), true);
                            adapter.setSystemAlarm(alarm);

                         },
                         calendar.get(Calendar.HOUR_OF_DAY),
                         calendar.get(Calendar.MINUTE),
                         false);
                 timePicker.show();

              },
              calendar.get(Calendar.YEAR),
              calendar.get(Calendar.MONTH),
              calendar.get(Calendar.DAY_OF_MONTH));
      datePicker.show();
   }

} // public class end here ==============