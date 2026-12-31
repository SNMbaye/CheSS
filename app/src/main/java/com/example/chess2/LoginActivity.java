
package com.example.chess2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import android.widget.EditText;
import android.widget.Toast;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.FirebaseNetworkException;
import androidx.appcompat.app.AlertDialog;
import android.util.Patterns;


public class LoginActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;
    private UserRepository userRepository;
    private EditText email, password;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        mAuth = FirebaseAuth.getInstance();
        userRepository = new UserRepository();
        email = findViewById(R.id.editTextEmail);
        password = findViewById(R.id.editTextTextPassword);
        loginButton = findViewById(R.id.buttonLogin);
        loginButton.setOnClickListener(v -> {
            loginUser();
        });

        TextView textForgotPassword = findViewById(R.id.textForgotPassword);

        textForgotPassword.setOnClickListener(v -> {
            Toast.makeText(this, "Button clicked", Toast.LENGTH_SHORT).show();
            resetPassword();
        });

        TextView textRegister = findViewById(R.id.textRegister);

        textRegister.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    private void resetPassword() {
        String emailInput = email.getText().toString().trim();

        if (emailInput.isEmpty()) {
            email.setError("Enter email");
            email.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(emailInput).matches()) {
            email.setError("Enter a valid email address");
            email.requestFocus();
            return;
        }

        mAuth.sendPasswordResetEmail(emailInput)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()
                            || task.getException() instanceof FirebaseAuthInvalidUserException) {

                        new AlertDialog.Builder(LoginActivity.this)
                                .setTitle("Password Reset")
                                .setMessage("If an account exists with this email address, you will receive a password reset email.")
                                .setPositiveButton("OK", null)
                                .show();

                    } else if (task.getException() instanceof FirebaseNetworkException) {

                        Toast.makeText(this,
                                "Check your internet connection",
                                Toast.LENGTH_SHORT).show();

                    } else {

                        Toast.makeText(this,
                                "Could not send password reset email. Try again later.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loginUser() {
        String emailInput = email.getText().toString().trim();
        String passwordInput = password.getText().toString();

        if (emailInput.isEmpty()) {
            email.setError("Enter email");
            return;
        }

        if (passwordInput.isEmpty()) {
            password.setError("Enter password");
            return;
        }

        mAuth.signInWithEmailAndPassword(emailInput, passwordInput)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()) {

                        String uid = mAuth.getCurrentUser().getUid();

                        userRepository.getUser(uid)
                                .addOnSuccessListener(documentSnapshot -> {

                                    if (documentSnapshot.exists()) {

                                        String username = documentSnapshot.getString("username");

                                        Toast.makeText(this, "Welcome, " + username + "!",
                                                Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                        startActivity(intent);
                                        finish();

                                    } else {
                                        mAuth.signOut();

                                        Toast.makeText(this, "User profile not found",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    mAuth.signOut();

                                    Toast.makeText(this, "Could not load user profile",
                                            Toast.LENGTH_SHORT).show();
                                });

                    } else {

                        if (task.getException() instanceof FirebaseAuthInvalidCredentialsException
                                || task.getException() instanceof FirebaseAuthInvalidUserException) {

                            new AlertDialog.Builder(LoginActivity.this)
                                    .setTitle("Login failed")
                                    .setMessage("Incorrect email or password. Don't have an account yet?")
                                    .setPositiveButton("Register", (dialog, which) -> {
                                        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                                        startActivity(intent);
                                        finish();
                                    })
                                    .setNegativeButton("Try again", null)
                                    .show();

                        } else if (task.getException() instanceof FirebaseNetworkException) {

                            Toast.makeText(this, "Check your internet connection",
                                    Toast.LENGTH_SHORT).show();

                        } else {

                            Toast.makeText(this, "Login failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}