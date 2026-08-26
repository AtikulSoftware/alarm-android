package com.devatikul.myalarm.model;

import java.util.ArrayList;
import java.util.List;

public class Alarm {
   public int id;
   public long timeInMillis; // For one-shot alarms, or the start time for repeating
   public int hour;
   public int minute;
   public boolean isActive;
   public String label;
   public boolean vibrate;
   public String days; // Comma separated indices "1,2,3" (1=Sun, 7=Sat)

   public Alarm(int id, long timeInMillis, int hour, int minute, boolean isActive, String label, boolean vibrate, String days) {
      this.id = id;
      this.timeInMillis = timeInMillis;
      this.hour = hour;
      this.minute = minute;
      this.isActive = isActive;
      this.label = label;
      this.vibrate = vibrate;
      this.days = days;
   }

   public boolean isRepeating() {
      return days != null && !days.isEmpty();
   }

   public List<Integer> getRepeatingDays() {
      List<Integer> list = new ArrayList<>();
      if (days != null && !days.isEmpty()) {
         String[] split = days.split(",");
         for (String s : split) {
            try {
               list.add(Integer.parseInt(s.trim()));
            } catch (NumberFormatException ignored) {}
         }
      }
      return list;
   }
}
