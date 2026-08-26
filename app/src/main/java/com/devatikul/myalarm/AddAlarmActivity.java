package com.devatikul.myalarm;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TimePicker;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.devatikul.myalarm.helper.AlarmDBHelper;
import com.devatikul.myalarm.helper.AlarmScheduler;
import com.devatikul.myalarm.model.Alarm;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class AddAlarmActivity extends AppCompatActivity {

    private TimePicker timePicker;
    private EditText etLabel;
    private CheckBox cbSun, cbMon, cbTue, cbWed, cbThu, cbFri, cbSat;
    private SwitchCompat switchVibrate;
    private AlarmDBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_alarm);

        db = new AlarmDBHelper(this);

        timePicker = findViewById(R.id.timePicker);
        etLabel = findViewById(R.id.etLabel);
        cbSun = findViewById(R.id.cbSun);
        cbMon = findViewById(R.id.cbMon);
        cbTue = findViewById(R.id.cbTue);
        cbWed = findViewById(R.id.cbWed);
        cbThu = findViewById(R.id.cbThu);
        cbFri = findViewById(R.id.cbFri);
        cbSat = findViewById(R.id.cbSat);
        switchVibrate = findViewById(R.id.switchVibrate);
        Button btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> saveAlarm());
    }

    private void saveAlarm() {
        int hour = timePicker.getHour();
        int minute = timePicker.getMinute();
        
        String label = etLabel.getText().toString();
        boolean vibrate = switchVibrate.isChecked();

        List<String> selectedDays = new ArrayList<>();
        if (cbSun.isChecked()) selectedDays.add("1");
        if (cbMon.isChecked()) selectedDays.add("2");
        if (cbTue.isChecked()) selectedDays.add("3");
        if (cbWed.isChecked()) selectedDays.add("4");
        if (cbThu.isChecked()) selectedDays.add("5");
        if (cbFri.isChecked()) selectedDays.add("6");
        if (cbSat.isChecked()) selectedDays.add("7");

        String days = TextUtils.join(",", selectedDays);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        // If it's a one-shot alarm and the time has already passed today, set it for tomorrow
        if (days.isEmpty() && calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        long id = db.insertAlarm(calendar.getTimeInMillis(), hour, minute, label, vibrate, days);
        Alarm alarm = new Alarm((int) id, calendar.getTimeInMillis(), hour, minute, true, label, vibrate, days);
        
        AlarmScheduler.setAlarm(this, alarm);
        
        finish();
    }
}
