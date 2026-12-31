package com.example.chess2;

import android.os.Bundle;
import android.content.Intent;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import android.widget.Button;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        ImageButton buttonSettings = findViewById(R.id.buttonSettings);

        buttonSettings.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        Button buttonOnlineGame = findViewById(R.id.buttonOnlineGame);
        Button buttonFriends = findViewById(R.id.buttonFriends);

        buttonOnlineGame.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FriendsActivity.class);
            intent.putExtra("selectedTab", 0);
            startActivity(intent);
        });

        buttonFriends.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FriendsActivity.class);
            intent.putExtra("selectedTab", 1);
            startActivity(intent);
        });

        Button buttonLocalGame = findViewById(R.id.buttonLocalGame);

        buttonLocalGame.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, GameActivity.class);
            startActivity(intent);
        });

        Button buttonStatistics = findViewById(R.id.buttonStatistics);

        buttonStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, StatisticsActivity.class);
            startActivity(intent);
        });
    }
}