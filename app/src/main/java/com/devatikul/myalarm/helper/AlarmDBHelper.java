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

   private static final String DB_NAME = "alarm_db";
   private static final int DB_VERSION = 1;

   public AlarmDBHelper(Context context) {
      super(context, DB_NAME, null, DB_VERSION);
   }

   @Override
   public void onCreate(SQLiteDatabase db) {
      db.execSQL(
              "CREATE TABLE alarm(" +
                      "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                      "hour INTEGER," +
                      "minute INTEGER," +
                      "active INTEGER)"
      );
   }

   @Override
   public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

   // Insert and return ID
   public long insertAlarm(int hour, int minute) {
      SQLiteDatabase db = getWritableDatabase();
      ContentValues cv = new ContentValues();
      cv.put("hour", hour);
      cv.put("minute", minute);
      cv.put("active", 1);
      return db.insert("alarm", null, cv);
   }

   public void updateAlarmStatus(int id, int active) {
      SQLiteDatabase db = getWritableDatabase();
      ContentValues cv = new ContentValues();
      cv.put("active", active);
      db.update("alarm", cv, "id=?", new String[]{String.valueOf(id)});
   }

   public void updateAlarmTime(int id, int hour, int minute) {
      SQLiteDatabase db = getWritableDatabase();
      ContentValues cv = new ContentValues();
      cv.put("hour", hour);
      cv.put("minute", minute);
      db.update("alarm", cv, "id=?", new String[]{String.valueOf(id)});
   }

   public void deleteAlarm(int id) {
      SQLiteDatabase db = getWritableDatabase();
      db.delete("alarm", "id=?", new String[]{String.valueOf(id)});
   }

   public List<Alarm> getAllAlarms() {
      List<Alarm> list = new ArrayList<>();
      Cursor c = getReadableDatabase().rawQuery("SELECT * FROM alarm", null);
      while (c.moveToNext()) {
         list.add(new Alarm(
                 c.getInt(0),
                 c.getInt(1),
                 c.getInt(2),
                 c.getInt(3) == 1
         ));
      }
      c.close();
      return list;
   }
}


