package com.devatikul.myalarm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.devatikul.myalarm.helper.AlarmDBHelper;
import com.devatikul.myalarm.helper.AlarmScheduler;
import com.devatikul.myalarm.model.Alarm;

import java.util.List;

public class RebootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()) ||
            "android.intent.action.QUICKBOOT_POWERON".equals(intent.getAction())) {
            
            AlarmDBHelper db = new AlarmDBHelper(context);
            List<Alarm> alarms = db.getAllAlarmsList();
            
            for (Alarm alarm : alarms) {
                if (alarm.isActive) {
                    AlarmScheduler.setAlarm(context, alarm);
                }
            }
        }
    }
}
