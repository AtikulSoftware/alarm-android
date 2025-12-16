package com.devatikul.myalarm;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.devatikul.myalarm.helper.AlarmDBHelper;
import com.devatikul.myalarm.model.Alarm;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AlarmAdapter extends RecyclerView.Adapter<AlarmAdapter.ViewHolder> {

   private List<Alarm> list;
   private AlarmDBHelper db;
   private Context context;

   public AlarmAdapter(Context context, List<Alarm> list, AlarmDBHelper db) {
      this.context = context;
      this.list = list;
      this.db = db;
   }

   @NonNull
   @Override
   public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
      View v = LayoutInflater.from(context).inflate(R.layout.item_alarm, parent, false);
      return new ViewHolder(v);
   }

   @Override
   public void onBindViewHolder(@NonNull ViewHolder h, int i) {
      Alarm alarm = list.get(i);
      h.tvTime.setText(formatAMPM(alarm.hour, alarm.minute));
      h.switchAlarm.setChecked(alarm.isActive);

      // Switch ON/OFF
      h.switchAlarm.setOnCheckedChangeListener((buttonView, isChecked) -> {
         alarm.isActive = isChecked;
         if (isChecked) setSystemAlarm(alarm);
         else cancelSystemAlarm(alarm);
         db.updateAlarmStatus(alarm.id, isChecked ? 1 : 0);
      });

      // Cancel Alarm
      h.btnCancel.setOnClickListener(v -> {
         cancelSystemAlarm(alarm);
         db.deleteAlarm(alarm.id);
         list.remove(i);
         notifyItemRemoved(i);
      });

      // Edit Alarm
      h.btnEdit.setOnClickListener(v -> {
         Calendar now = Calendar.getInstance();
         new TimePickerDialog(context, (tp, h1, m1) -> {
            db.updateAlarmTime(alarm.id, h1, m1);
            cancelSystemAlarm(alarm); // cancel old
            alarm.hour = h1;
            alarm.minute = m1;
            if (alarm.isActive) setSystemAlarm(alarm);
            notifyItemChanged(i);
         }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), false).show();
      });
   }

   @Override
   public int getItemCount() { return list.size(); }

   static class ViewHolder extends RecyclerView.ViewHolder {
      TextView tvTime;
      Switch switchAlarm;
      Button btnCancel, btnEdit;

      ViewHolder(View v) {
         super(v);
         tvTime = v.findViewById(R.id.tvTime);
         switchAlarm = v.findViewById(R.id.switchAlarm);
         btnCancel = v.findViewById(R.id.btnCancel);
         btnEdit = v.findViewById(R.id.btnEdit);
      }
   }

   private String formatAMPM(int h, int m) {
      Calendar c = Calendar.getInstance();
      c.set(Calendar.HOUR_OF_DAY, h);
      c.set(Calendar.MINUTE, m);
      return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(c.getTime());
   }

   @SuppressLint("ScheduleExactAlarm")
   private void setSystemAlarm(Alarm alarm) {
      Calendar calendar = Calendar.getInstance();
      calendar.set(Calendar.HOUR_OF_DAY, alarm.hour);
      calendar.set(Calendar.MINUTE, alarm.minute);
      calendar.set(Calendar.SECOND, 0);
      if (calendar.before(Calendar.getInstance())) calendar.add(Calendar.DATE, 1);

      Intent intent = new Intent(context, AlarmReceiver.class);
      intent.putExtra("alarmId", alarm.id);
      PendingIntent pi = PendingIntent.getBroadcast(context, alarm.id, intent,
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

      AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
      am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pi);
   }

   private void cancelSystemAlarm(Alarm alarm) {
      Intent intent = new Intent(context, AlarmReceiver.class);
      PendingIntent pi = PendingIntent.getBroadcast(context, alarm.id, intent,
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
      am.cancel(pi);
   }
}




