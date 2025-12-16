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
   private static final int DB_VERSION = 1;
   public static final String TABLE = "alarms";

   public AlarmDBHelper(Context context) {
      super(context, DB_NAME, null, DB_VERSION);
   }

   @Override
   public void onCreate(SQLiteDatabase db) {
      db.execSQL("CREATE TABLE " + TABLE + " (" +
              "id INTEGER PRIMARY KEY AUTOINCREMENT," +
              "timeInMillis LONG," +
              "isOn INTEGER)");
   }

   @Override
   public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
      db.execSQL("DROP TABLE IF EXISTS " + TABLE);
      onCreate(db);
   }

   public long insertAlarm(long timeInMillis) {
      SQLiteDatabase db = getWritableDatabase();
      ContentValues cv = new ContentValues();
      cv.put("timeInMillis", timeInMillis);
      cv.put("isOn", 1);
      return db.insert(TABLE, null, cv);
   }

   public void updateAlarmTime(int id, long timeInMillis) {
      SQLiteDatabase db = getWritableDatabase();
      ContentValues cv = new ContentValues();
      cv.put("timeInMillis", timeInMillis);
      db.update(TABLE, cv, "id=?", new String[]{String.valueOf(id)});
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
      Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE + " ORDER BY timeInMillis", null);

      if (cursor.moveToFirst()) {
         int idCol = cursor.getColumnIndexOrThrow("id");
         int timeCol = cursor.getColumnIndexOrThrow("timeInMillis");
         int isOnCol = cursor.getColumnIndexOrThrow("isOn");

         do {
            int id = cursor.getInt(idCol);
            long timeInMillis = cursor.getLong(timeCol);
            boolean isActive = cursor.getInt(isOnCol) == 1;
            alarms.add(new Alarm(id, timeInMillis, isActive));
         } while (cursor.moveToNext());
      }
      cursor.close();
      return alarms;
   }
}



