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
import com.devatikul.myalarm.helper.AlarmScheduler;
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

      h.tvTime.setText(formatTime(alarm.hour, alarm.minute));
      h.tvLabel.setText(alarm.label == null || alarm.label.isEmpty() ? "No Label" : alarm.label);
      h.tvDays.setText(getDaysText(alarm.days, alarm.timeInMillis));
      
      h.switchAlarm.setOnCheckedChangeListener(null);
      h.switchAlarm.setChecked(alarm.isActive);

      h.switchAlarm.setOnCheckedChangeListener((buttonView, isChecked) -> {
         alarm.isActive = isChecked;
         if (isChecked) AlarmScheduler.setAlarm(context, alarm);
         else AlarmScheduler.cancelAlarm(context, alarm);
         db.updateAlarmStatus(alarm.id, isChecked ? 1 : 0);
      });

      h.btnCancel.setOnClickListener(v -> {
         AlarmScheduler.cancelAlarm(context, alarm);
         db.deleteAlarm(alarm.id);
         list.remove(i);
         notifyItemRemoved(i);
      });

      h.btnEdit.setVisibility(View.GONE); // Temporary hide edit
   }

   @Override
   public int getItemCount() {
      return list.size();
   }

   static class ViewHolder extends RecyclerView.ViewHolder {
      TextView tvTime, tvLabel, tvDays;
      SwitchCompat switchAlarm;
      ImageView btnCancel, btnEdit;

      ViewHolder(View v) {
         super(v);
         tvTime = v.findViewById(R.id.tvTime);
         tvLabel = v.findViewById(R.id.tvLabel);
         tvDays = v.findViewById(R.id.tvDays);
         switchAlarm = v.findViewById(R.id.switchAlarm);
         btnCancel = v.findViewById(R.id.btnCancel);
         btnEdit = v.findViewById(R.id.btnEdit);
      }
   }

   private String formatTime(int hour, int minute) {
      Calendar c = Calendar.getInstance();
      c.set(Calendar.HOUR_OF_DAY, hour);
      c.set(Calendar.MINUTE, minute);
      return new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(c.getTime());
   }

   private String getDaysText(String days, long timeInMillis) {
      if (days == null || days.isEmpty()) {
         return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(timeInMillis);
      }
      
      String[] split = days.split(",");
      StringBuilder sb = new StringBuilder();
      for (String s : split) {
         int day = Integer.parseInt(s);
         switch (day) {
            case 1: sb.append("Sun "); break;
            case 2: sb.append("Mon "); break;
            case 3: sb.append("Tue "); break;
            case 4: sb.append("Wed "); break;
            case 5: sb.append("Thu "); break;
            case 6: sb.append("Fri "); break;
            case 7: sb.append("Sat "); break;
         }
      }
      return sb.toString().trim().replace(" ", ", ");
   }

   public void setSystemAlarm(Alarm alarm) {
      AlarmScheduler.setAlarm(context, alarm);
   }
}


