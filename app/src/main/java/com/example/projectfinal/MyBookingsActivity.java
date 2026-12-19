package com.example.projectfinal;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MyBookingsActivity extends Activity {

    DBHelper db;
    int userId;
    LinearLayout bookingContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_bookings);

        db = new DBHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);
        bookingContainer = findViewById(R.id.bookingContainer);

        loadBookings();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null && bookingContainer != null) {
            loadBookings();
        }
    }

    private void loadBookings() {
        bookingContainer.removeAllViews();

        Cursor cursor = db.getUserBookings(userId);

        if (cursor.getCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText("You have no reservations yet.");
            empty.setTextSize(16);
            bookingContainer.addView(empty);
        }

        while (cursor.moveToNext()) {
            int bookingId = cursor.getInt(0);
            String roomName = cursor.getString(1);
            String location = cursor.getString(2);
            String date = cursor.getString(3);
            String slot = cursor.getString(4);
            int participants = cursor.getInt(5);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(16, 16, 16, 16);

            TextView details = new TextView(this);
            details.setText(
                    roomName +
                            "\nLocation: " + location +
                            "\nDate: " + date +
                            "\nTime: " + slot +
                            "\nParticipants: " + participants
            );
            details.setTextSize(16);

            Button cancelButton = new Button(this);
            cancelButton.setText("CANCEL RESERVATION");

            cancelButton.setOnClickListener(v -> {
                boolean cancelled =
                        db.cancelBooking(bookingId, userId);

                if (cancelled) {
                    Toast.makeText(this, "Reservation cancelled",
                            Toast.LENGTH_SHORT).show();
                    loadBookings();
                } else {
                    Toast.makeText(this, "Unable to cancel reservation",
                            Toast.LENGTH_SHORT).show();
                }
            });

            card.addView(details);
            card.addView(cancelButton);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMargins(0, 8, 0, 16);
            bookingContainer.addView(card, params);
        }

        cursor.close();
    }
}
