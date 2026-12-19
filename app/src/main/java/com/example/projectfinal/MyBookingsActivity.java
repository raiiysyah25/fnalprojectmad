package com.example.projectfinal;

import android.app.Activity;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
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

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        loadBookings();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null && bookingContainer != null) {
            loadBookings();
        }
    }

    private int dp(int value) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }

    private void loadBookings() {
        bookingContainer.removeAllViews();

        Cursor cursor = db.getUserBookings(userId);

        if (cursor.getCount() == 0) {
            LinearLayout emptyCard = new LinearLayout(this);
            emptyCard.setOrientation(LinearLayout.VERTICAL);
            emptyCard.setGravity(Gravity.CENTER);
            emptyCard.setBackgroundResource(R.drawable.bg_booking_card);
            emptyCard.setPadding(dp(24), dp(28), dp(24), dp(28));

            TextView emptyTitle = new TextView(this);
            emptyTitle.setText("No reservations yet");
            emptyTitle.setTextSize(17);
            emptyTitle.setTypeface(null, Typeface.BOLD);
            emptyTitle.setTextColor(Color.parseColor("#263A50"));
            emptyTitle.setGravity(Gravity.CENTER);

            TextView emptyDesc = new TextView(this);
            emptyDesc.setText("Your booked slots will appear here once you make a reservation.");
            emptyDesc.setTextSize(13);
            emptyDesc.setTextColor(Color.parseColor("#6B7280"));
            emptyDesc.setGravity(Gravity.CENTER);

            LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            descParams.topMargin = dp(6);

            emptyCard.addView(emptyTitle);
            emptyCard.addView(emptyDesc, descParams);

            bookingContainer.addView(emptyCard);
            cursor.close();
            return;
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
            card.setBackgroundResource(R.drawable.bg_booking_card);
            card.setPadding(dp(18), dp(18), dp(18), dp(18));

            // Baris judul + badge CONFIRMED
            LinearLayout headerRow = new LinearLayout(this);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView titleView = new TextView(this);
            titleView.setText(roomName);
            titleView.setTextSize(18);
            titleView.setTypeface(null, Typeface.BOLD);
            titleView.setTextColor(Color.parseColor("#263A50"));
            titleView.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ));

            TextView badgeView = new TextView(this);
            badgeView.setText("CONFIRMED");
            badgeView.setTextSize(11);
            badgeView.setTypeface(null, Typeface.BOLD);
            badgeView.setTextColor(Color.parseColor("#065F46"));
            badgeView.setPadding(dp(10), dp(4), dp(10), dp(4));

            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setColor(Color.parseColor("#D1FAE5"));
            badgeBg.setCornerRadius(dp(999));
            badgeView.setBackground(badgeBg);

            headerRow.addView(titleView);
            headerRow.addView(badgeView);

            TextView details = new TextView(this);
            details.setText(
                    "Location: " + location +
                            "\nDate: " + date +
                            "\nTime: " + slot +
                            "\nParticipants: " + participants
            );
            details.setTextSize(14);
            details.setLineSpacing(dp(4), 1f);
            details.setTextColor(Color.parseColor("#4B5563"));

            LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            detailsParams.topMargin = dp(10);

            Button cancelButton = new Button(this);
            cancelButton.setText("Cancel Reservation");
            cancelButton.setAllCaps(false);
            cancelButton.setTextColor(Color.WHITE);
            cancelButton.setTextSize(14);
            cancelButton.setTypeface(null, Typeface.BOLD);
            cancelButton.setBackgroundResource(R.drawable.bg_booking_button);

            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(46)
            );
            btnParams.topMargin = dp(14);

            cancelButton.setOnClickListener(v -> {
                boolean cancelled = db.cancelBooking(bookingId, userId);

                if (cancelled) {
                    Toast.makeText(this, "Reservation cancelled", Toast.LENGTH_SHORT).show();
                    loadBookings();
                } else {
                    Toast.makeText(this, "Unable to cancel reservation", Toast.LENGTH_SHORT).show();
                }
            });

            card.addView(headerRow);
            card.addView(details, detailsParams);
            card.addView(cancelButton, btnParams);

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, dp(14));
            bookingContainer.addView(card, cardParams);
        }

        cursor.close();
    }
}