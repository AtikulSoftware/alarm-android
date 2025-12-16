package com.devatikul.myalarm.model;

public class Alarm {
   public int id;
   public long timeInMillis;
   public boolean isActive;

   public Alarm(int id, long timeInMillis, boolean isActive) {
      this.id = id;
      this.timeInMillis = timeInMillis;
      this.isActive = isActive;
   }
}


