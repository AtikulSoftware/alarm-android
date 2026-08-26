package com.devatikul.myalarm.helper;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.devatikul.myalarm.model.Alarm;

import java.util.ArrayList;
import java.util.List;

public class AlarmDBHelper extends SQLiteOpenHelper {

   private static final String DB_NAME = "alarmDB";
   private static final int DB_VERSION = 2;
   public static final String TABLE = "alarms";

   public AlarmDBHelper(Context context) {
      super(context, DB_NAME, null, DB_VERSION);
   }

   @Override
   public void onCreate(SQLiteDatabase db) {
      db.execSQL("CREATE TABLE " + TABLE + " (" +
              "id INTEGER PRIMARY KEY AUTOINCREMENT," +
              "timeInMillis LONG," +
              "hour INTEGER," +
              "minute INTEGER," +
              "isOn INTEGER," +
              "label TEXT," +
              "vibrate INTEGER," +
              "days TEXT)");
   }

   @Override
   public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
      db.execSQL("DROP TABLE IF EXISTS " + TABLE);
      onCreate(db);
   }

   public long insertAlarm(long timeInMillis, int hour, int minute, String label, boolean vibrate, String days) {
      SQLiteDatabase db = getWritableDatabase();
      ContentValues cv = new ContentValues();
      cv.put("timeInMillis", timeInMillis);
      cv.put("hour", hour);
      cv.put("minute", minute);
      cv.put("isOn", 1);
      cv.put("label", label);
      cv.put("vibrate", vibrate ? 1 : 0);
      cv.put("days", days);
      return db.insert(TABLE, null, cv);
   }

   public void updateAlarm(Alarm alarm) {
      SQLiteDatabase db = getWritableDatabase();
      ContentValues cv = new ContentValues();
      cv.put("timeInMillis", alarm.timeInMillis);
      cv.put("hour", alarm.hour);
      cv.put("minute", alarm.minute);
      cv.put("isOn", alarm.isActive ? 1 : 0);
      cv.put("label", alarm.label);
      cv.put("vibrate", alarm.vibrate ? 1 : 0);
      cv.put("days", alarm.days);
      db.update(TABLE, cv, "id=?", new String[]{String.valueOf(alarm.id)});
   }

   public void updateAlarmStatus(int id, int isOn) {
      SQLiteDatabase db = getWritableDatabase();
      ContentValues cv = new ContentValues();
      cv.put("isOn", isOn);
      db.update(TABLE, cv, "id=?", new String[]{String.valueOf(id)});
   }

   public void deleteAlarm(int id) {
      SQLiteDatabase db = getWritableDatabase();
      db.delete(TABLE, "id=?", new String[]{String.valueOf(id)});
   }

   public List<Alarm> getAllAlarmsList() {
      List<Alarm> alarms = new ArrayList<>();
      SQLiteDatabase db = getReadableDatabase();
      Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY hour, minute", null);

      if (cursor.moveToFirst()) {
         int idCol = cursor.getColumnIndexOrThrow("id");
         int timeCol = cursor.getColumnIndexOrThrow("timeInMillis");
         int hourCol = cursor.getColumnIndexOrThrow("hour");
         int minCol = cursor.getColumnIndexOrThrow("minute");
         int isOnCol = cursor.getColumnIndexOrThrow("isOn");
         int labelCol = cursor.getColumnIndexOrThrow("label");
         int vibCol = cursor.getColumnIndexOrThrow("vibrate");
         int daysCol = cursor.getColumnIndexOrThrow("days");

         do {
            int id = cursor.getInt(idCol);
            long timeInMillis = cursor.getLong(timeCol);
            int hour = cursor.getInt(hourCol);
            int minute = cursor.getInt(minCol);
            boolean isActive = cursor.getInt(isOnCol) == 1;
            String label = cursor.getString(labelCol);
            boolean vibrate = cursor.getInt(vibCol) == 1;
            String days = cursor.getString(daysCol);
            
            alarms.add(new Alarm(id, timeInMillis, hour, minute, isActive, label, vibrate, days));
         } while (cursor.moveToNext());
      }
      cursor.close();
      return alarms;
   }
}



