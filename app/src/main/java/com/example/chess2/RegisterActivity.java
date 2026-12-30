package com.example.chess2;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import androidx.appcompat.app.AlertDialog;
import android.widget.TextView;


public class RegisterActivity extends AppCompatActivity {
    private UserRepository userRepository;
    private FirebaseAuth mAuth;
    private EditText username, email, password, confirmPassword;
    private Button registerButton;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        mAuth = FirebaseAuth.getInstance();
        userRepository = new UserRepository();
        username = findViewById(R.id.registerUsername);
        email = findViewById(R.id.registerEmail);
        password = findViewById(R.id.registerPassword);
        registerButton = findViewById(R.id.buttonRegister);
        registerButton.setOnClickListener(v -> {
            registerUser();
        });
        confirmPassword = findViewById(R.id.registerConfirmPassword);

        TextView textLogin = findViewById(R.id.textLogin);

        textLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void registerUser() {
        String usernameInput = username.getText().toString().trim();
        String emailInput = email.getText().toString().trim();
        String passwordInput = password.getText().toString();
        String confirmPasswordInput = confirmPassword.getText().toString();

        if (usernameInput.isEmpty()) {
            username.setError("Enter username");
            return;}

        if (emailInput.isEmpty()) {
            email.setError("Enter email");
            return;}

        if (passwordInput.isEmpty()) {
            password.setError("Enter password");
            return;}

        if (confirmPasswordInput.isEmpty()) {
            confirmPassword.setError("Confirm your password");
            return;}

        if (passwordInput.length() < 6) {
            password.setError("Password must have at least 6 characters");
            return;}

        if (!passwordInput.equals(confirmPasswordInput)) {
            confirmPassword.setError("Passwords do not match");
            return;}

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailInput).matches()) {
            email.setError("Enter a valid email address");
            return;}

        mAuth.createUserWithEmailAndPassword(emailInput, passwordInput)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String uid = mAuth.getCurrentUser().getUid();

                        User user = new User(uid, usernameInput);

                        userRepository.saveUser(user)
                                .addOnCompleteListener(this, saveTask -> {
                                    if (saveTask.isSuccessful()) {

                                        Toast.makeText(this, "Registration successful",
                                                Toast.LENGTH_SHORT).show();

                                        Intent intent = new Intent(RegisterActivity.this,
                                                HomeActivity.class);
                                        startActivity(intent);
                                        finish();

                                    } else {
                                        Toast.makeText(this, "Profile could not be saved",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                });

                    } else {
                        if (task.getException() instanceof FirebaseAuthUserCollisionException) {

                            new AlertDialog.Builder(RegisterActivity.this)
                                    .setTitle("Account already exists")
                                    .setMessage("Would you like to log in instead?")
                                    .setPositiveButton("Login", (dialog, which) -> {
                                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                        startActivity(intent);
                                        finish();
                                    })
                                    .setNegativeButton("Cancel", null)
                                    .show();

                        } else {
                            Toast.makeText(this, "Registration failed",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });

    }
}

