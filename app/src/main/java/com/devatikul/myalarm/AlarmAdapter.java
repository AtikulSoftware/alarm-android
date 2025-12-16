package com.devatikul.myalarm;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SwitchCompat;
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

      h.tvTime.setText(formatDateTime(alarm.timeInMillis));
      h.switchAlarm.setOnCheckedChangeListener(null);
      h.switchAlarm.setChecked(alarm.isActive);

      h.switchAlarm.setOnCheckedChangeListener((buttonView, isChecked) -> {
         alarm.isActive = isChecked;
         if (isChecked) setSystemAlarm(alarm);
         else cancelSystemAlarm(alarm);
         db.updateAlarmStatus(alarm.id, isChecked ? 1 : 0);
      });

      h.btnCancel.setOnClickListener(v -> {
         cancelSystemAlarm(alarm);
         db.deleteAlarm(alarm.id);
         list.remove(i);
         notifyItemRemoved(i);
      });

      h.btnEdit.setOnClickListener(v -> {
         Calendar c = Calendar.getInstance();
         c.setTimeInMillis(alarm.timeInMillis);

         // Pick Date
         DatePickerDialog datePicker = new DatePickerDialog(context,
                 (view, year, month, dayOfMonth) -> {
                    c.set(Calendar.YEAR, year);
                    c.set(Calendar.MONTH, month);
                    c.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    // Pick Time
                    TimePickerDialog timePicker = new TimePickerDialog(context,
                            (tp, hourOfDay, minute) -> {
                               c.set(Calendar.HOUR_OF_DAY, hourOfDay);
                               c.set(Calendar.MINUTE, minute);
                               c.set(Calendar.SECOND, 0);

                               alarm.timeInMillis = c.getTimeInMillis();
                               db.updateAlarmTime(alarm.id, alarm.timeInMillis);
                               cancelSystemAlarm(alarm);
                               if (alarm.isActive) setSystemAlarm(alarm);
                               notifyItemChanged(i);

                            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false);
                    timePicker.show();

                 }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
         datePicker.show();
      });
   }

   @Override
   public int getItemCount() {
      return list.size();
   }

   static class ViewHolder extends RecyclerView.ViewHolder {
      TextView tvTime;
      SwitchCompat switchAlarm;
      ImageView btnCancel, btnEdit;

      ViewHolder(View v) {
         super(v);
         tvTime = v.findViewById(R.id.tvTime);
         switchAlarm = v.findViewById(R.id.switchAlarm);
         btnCancel = v.findViewById(R.id.btnCancel);
         btnEdit = v.findViewById(R.id.btnEdit);
      }
   }

   private String formatDateTime(long millis) {
      return new SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.getDefault()).format(millis);
   }

   @SuppressLint("ScheduleExactAlarm")
   void setSystemAlarm(Alarm alarm) {
      Intent intent = new Intent(context, AlarmReceiver.class);
      intent.putExtra("alarmId", alarm.id);
      PendingIntent pi = PendingIntent.getBroadcast(context, alarm.id, intent,
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

      AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
      am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, alarm.timeInMillis, pi);
   }

   private void cancelSystemAlarm(Alarm alarm) {
      Intent intent = new Intent(context, AlarmReceiver.class);
      PendingIntent pi = PendingIntent.getBroadcast(context, alarm.id, intent,
              PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
      AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
      am.cancel(pi);
   }
}


