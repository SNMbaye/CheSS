package com.example.chess2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import android.widget.TextView;
import com.google.firebase.auth.FirebaseUser;

public class SettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        TextView textUsername = findViewById(R.id.textUsername);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        textUsername.setText("Loading...");

        if (currentUser != null) {
            UserRepository userRepository = new UserRepository();

            userRepository.getUser(currentUser.getUid())
                    .addOnSuccessListener(documentSnapshot -> {
                        String username = documentSnapshot.getString("username");

                        if (documentSnapshot.exists() && username != null) {
                            textUsername.setText(username);
                        } else {
                            textUsername.setText("Unknown user");
                        }
                    })
                    .addOnFailureListener(e -> {
                        textUsername.setText("Could not load username");
                    });
        } else {
            textUsername.setText("Not signed in");
        }

        Button buttonLogout = findViewById(R.id.buttonLogout);

        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(SettingsActivity.this, MainActivity.class);
                // Alle offenen Screens schließen, damit man nach dem Logout
                // mit "Zurück" nicht wieder eingeloggt ist
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }
}
