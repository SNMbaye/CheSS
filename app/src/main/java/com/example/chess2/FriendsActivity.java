package com.example.chess2;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.widget.ImageButton;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;

public class FriendsActivity extends AppCompatActivity {

    private LinearLayout layoutPlayers, layoutFriends, layoutRequests;
    private Button buttonPlayers, buttonMyFriends, buttonRequests;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_friends);

        layoutPlayers = findViewById(R.id.layoutPlayers);
        layoutFriends = findViewById(R.id.layoutFriends);
        layoutRequests = findViewById(R.id.layoutRequests);

        buttonPlayers = findViewById(R.id.buttonPlayers);
        buttonMyFriends = findViewById(R.id.buttonMyFriends);
        buttonRequests = findViewById(R.id.buttonRequests);

        buttonPlayers.setOnClickListener(v -> showTab(0));
        buttonMyFriends.setOnClickListener(v -> showTab(1));
        buttonRequests.setOnClickListener(v -> showTab(2));
        ImageButton buttonHome = findViewById(R.id.buttonHome);
        ImageButton buttonSettings = findViewById(R.id.buttonSettings);

        buttonHome.setOnClickListener(v -> {
            Intent intent = new Intent(FriendsActivity.this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        buttonSettings.setOnClickListener(v -> {
            Intent intent = new Intent(FriendsActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        int selectedTab = getIntent().getIntExtra("selectedTab", 0);
        showTab(selectedTab);
    }

    private void showTab(int tab) {
        layoutPlayers.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        layoutFriends.setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        layoutRequests.setVisibility(tab == 2 ? View.VISIBLE : View.GONE);

        updateButton(buttonPlayers, tab == 0);
        updateButton(buttonMyFriends, tab == 1);
        updateButton(buttonRequests, tab == 2);
    }

    private void updateButton(Button button, boolean selected) {
        button.setBackgroundTintList(ColorStateList.valueOf(
                Color.parseColor(selected ? "#6750A4" : "#E9DCF7")));

        button.setTextColor(
                Color.parseColor(selected ? "#FFFFFF" : "#6750A4"));
    }
}