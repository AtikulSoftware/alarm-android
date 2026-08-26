package com.devatikul.myalarm;

import android.Manifest;
import android.app.AlarmManager;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.devatikul.myalarm.helper.AlarmDBHelper;
import com.devatikul.myalarm.model.Alarm;

import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

   AlarmDBHelper db;
   RecyclerView recyclerView;
   private TextView tvNoAlarms;
   AlarmAdapter adapter;

   private final ActivityResultLauncher<String> requestPermissionLauncher =
           registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
              if (!isGranted) {
                 Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
              }
           });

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
      findViewById(R.id.btn_add_alarm).setOnClickListener(v -> checkPermissionsAndOpenAddActivity());

      checkNotificationPermission();

   } // onCrete bundle end here =========

   @Override
   protected void onResume() {
      super.onResume();
      loadAlarms();
   }

   private void checkNotificationPermission() {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
         if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
         }
      }
   }

   private void checkPermissionsAndOpenAddActivity() {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
         AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
         if (!alarmManager.canScheduleExactAlarms()) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
            intent.setData(Uri.parse("package:" + getPackageName()));
            startActivity(intent);
            return;
         }
      }
      startActivity(new Intent(this, AddAlarmActivity.class));
   }

   private void loadAlarms() {
      List<Alarm> list = db.getAllAlarmsList();
      if (list.isEmpty()) {
         tvNoAlarms.setVisibility(View.VISIBLE);
         recyclerView.setVisibility(View.GONE);
      } else {
         tvNoAlarms.setVisibility(View.GONE);
         recyclerView.setVisibility(View.VISIBLE);

         adapter = new AlarmAdapter(this, list, db);
         recyclerView.setAdapter(adapter);
      }
   }

   // Removed openDateTimePicker method

} // public class end here ==============