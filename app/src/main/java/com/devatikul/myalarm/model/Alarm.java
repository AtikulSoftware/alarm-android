package com.devatikul.myalarm.model;

public class Alarm {
   public int id;
   public int hour;
   public int minute;
   public boolean isActive;

   public Alarm(int id, int hour, int minute, boolean isActive) {
      this.id = id;
      this.hour = hour;
      this.minute = minute;
      this.isActive = isActive;
   }
}

