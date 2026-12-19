package com.example.projectfinal;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class HomeActivity extends Activity {

    DBHelper db;
    int userId;

    LinearLayout roomContainer;
    Button myBookingsButton, logoutButton;

    int navy = Color.rgb(38, 58, 80);
    int beige = Color.rgb(161, 132, 101);
    int cream = Color.rgb(244, 241, 234);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = new DBHelper(this);
        userId = getIntent().getIntExtra("USER_ID", -1);

        roomContainer = findViewById(R.id.roomContainer);
        myBookingsButton = findViewById(R.id.myBookingsButton);
        logoutButton = findViewById(R.id.logoutButton);

        loadRooms();

        myBookingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    MyBookingsActivity.class
            );
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        logoutButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    HomeActivity.this,
                    MainActivity.class
            );
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (roomContainer != null && db != null) {
            loadRooms();
        }
    }

    private void loadRooms() {

        roomContainer.removeAllViews();

        Cursor cursor = db.getRooms();

        if (cursor == null) return;

        if (cursor.getCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText("No rooms available.");
            empty.setTextColor(navy);
            empty.setGravity(Gravity.CENTER);
            roomContainer.addView(empty);
            cursor.close();
            return;
        }

        while (cursor.moveToNext()) {

            int roomId = cursor.getInt(0);
            String roomName = cursor.getString(1);
            String location = cursor.getString(2);
            int capacity = cursor.getInt(3);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(22, 22, 22, 22);
            card.setClickable(true);
            card.setFocusable(true);

            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.WHITE);
            background.setCornerRadius(25);
            background.setStroke(2, Color.rgb(228, 222, 211));
            card.setBackground(background);
            card.setElevation(5);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 0, 0, 20);
            card.setLayoutParams(cardParams);

            TextView category = new TextView(this);
            category.setText("✦  LIBRARY STUDY SPACE");
            category.setTextSize(10);
            category.setTextColor(beige);
            category.setTypeface(null, Typeface.BOLD);

            TextView name = new TextView(this);
            name.setText(roomName);
            name.setTextSize(22);
            name.setTextColor(navy);
            name.setTypeface(null, Typeface.BOLD);
            name.setPadding(0, 12, 0, 10);

            TextView locationText = new TextView(this);
            locationText.setText("⌖  " + location);
            locationText.setTextSize(13);
            locationText.setTextColor(Color.rgb(119, 115, 109));

            TextView capacityText = new TextView(this);
            capacityText.setText("♧  Capacity: " + capacity + " people");
            capacityText.setTextSize(13);
            capacityText.setTextColor(Color.rgb(119, 115, 109));
            capacityText.setPadding(0, 10, 0, 15);

            TextView availability = new TextView(this);
            availability.setText("VIEW ROOM & CHECK TIME AVAILABILITY");
            availability.setTextSize(10);
            availability.setTextColor(Color.rgb(72, 104, 91));
            availability.setTypeface(null, Typeface.BOLD);
            availability.setPadding(13, 12, 13, 12);

            GradientDrawable statusBackground = new GradientDrawable();
            statusBackground.setColor(Color.rgb(235, 242, 235));
            statusBackground.setCornerRadius(20);
            availability.setBackground(statusBackground);

            Button bookButton = new Button(this);
            bookButton.setText("VIEW ROOM  →");
            bookButton.setTextColor(Color.WHITE);
            bookButton.setTextSize(12);
            bookButton.setTypeface(null, Typeface.BOLD);
            bookButton.setAllCaps(false);
            bookButton.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(navy)
            );

            LinearLayout.LayoutParams buttonParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            52
                    );

            buttonParams.setMargins(0, 16, 0, 0);
            bookButton.setLayoutParams(buttonParams);

            View.OnClickListener click = v -> {

                Intent intent = new Intent(
                        HomeActivity.this,
                        BookingActivity.class
                );

                intent.putExtra("USER_ID", userId);
                intent.putExtra("ROOM_ID", roomId);
                intent.putExtra("ROOM_NAME", roomName);
                intent.putExtra("CAPACITY", capacity);

                startActivity(intent);
            };

            card.setOnClickListener(click);
            bookButton.setOnClickListener(click);

            card.addView(category);
            card.addView(name);
            card.addView(locationText);
            card.addView(capacityText);
            card.addView(availability);
            card.addView(bookButton);

            roomContainer.addView(card);
        }

        cursor.close();
    }
}
