package com.example.projectfinal;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class BookingActivity extends Activity {

    DBHelper db;

    int userId, roomId, capacity;

    EditText dateInput;
    Spinner timeSpinner;
    SeekBar participantSeekBar;

    TextView participantText, roomTitle, capacityText;
    Button confirmButton;

    String[] slots = {
            "09:00 - 11:00",
            "11:00 - 13:00",
            "13:00 - 15:00",
            "15:00 - 17:00",
            "17:00 - 19:00"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        db = new DBHelper(this);

        userId = getIntent().getIntExtra("USER_ID", -1);
        roomId = getIntent().getIntExtra("ROOM_ID", -1);
        capacity = getIntent().getIntExtra("CAPACITY", 1);

        String roomName = getIntent().getStringExtra("ROOM_NAME");

        if (capacity < 1) {
            capacity = 1;
        }

        roomTitle = findViewById(R.id.roomTitle);
        capacityText = findViewById(R.id.capacityText);
        dateInput = findViewById(R.id.dateInput);
        timeSpinner = findViewById(R.id.timeSpinner);
        participantSeekBar = findViewById(R.id.participantSeekBar);
        participantText = findViewById(R.id.participantText);
        confirmButton = findViewById(R.id.confirmButton);

        TextView backButton = findViewById(R.id.backButton);

        roomTitle.setText(
                roomName != null ? roomName : "Study Room"
        );

        capacityText.setText(
                "Maximum capacity: " + capacity + " people"
        );

        backButton.setOnClickListener(v -> finish());

        // DATE PICKER
        dateInput.setFocusable(false);
        dateInput.setClickable(true);

        dateInput.setOnClickListener(v -> openDatePicker());

        // TIME SLOTS
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                slots
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        timeSpinner.setAdapter(adapter);

        // PARTICIPANTS
        participantSeekBar.setMax(capacity - 1);
        participantSeekBar.setProgress(0);

        updateParticipantText(1);

        participantSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        updateParticipantText(progress + 1);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // CONFIRM BOOKING
        confirmButton.setOnClickListener(v -> confirmBooking());
    }

    private void openDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {

                    String selectedDate = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            dayOfMonth
                    );

                    dateInput.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.getDatePicker().setMinDate(
                System.currentTimeMillis() - 1000
        );

        dialog.show();
    }

    private void updateParticipantText(int count) {

        participantText.setText(
                "Number of participants: " + count
        );
    }

    private void confirmBooking() {

        String date = dateInput.getText().toString().trim();

        String slot = timeSpinner.getSelectedItem().toString();

        int participants = participantSeekBar.getProgress() + 1;

        if (userId == -1 || roomId == -1) {

            Toast.makeText(
                    this,
                    "Invalid user or room information",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (date.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select your booking date",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            SimpleDateFormat format =
                    new SimpleDateFormat("yyyy-MM-dd", Locale.US);

            format.setLenient(false);

            Calendar selected = Calendar.getInstance();
            selected.setTime(format.parse(date));

            Calendar today = Calendar.getInstance();

            selected.set(Calendar.HOUR_OF_DAY, 0);
            selected.set(Calendar.MINUTE, 0);
            selected.set(Calendar.SECOND, 0);
            selected.set(Calendar.MILLISECOND, 0);

            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            if (selected.before(today)) {

                Toast.makeText(
                        this,
                        "Please choose today or a future date",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Invalid booking date",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (participants > capacity) {

            Toast.makeText(
                    this,
                    "Participants exceed room capacity",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        confirmButton.setEnabled(false);

        boolean success = db.addBooking(
                userId,
                roomId,
                date,
                slot,
                participants
        );

        confirmButton.setEnabled(true);

        if (success) {

            Toast.makeText(
                    this,
                    "Reservation successfully created!",
                    Toast.LENGTH_LONG
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "This room is already booked for this date and time.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
