package com.example.tupataka;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tupataka.donor.DonorActivity;
import com.example.tupataka.receiver.ReceiverActivity;


public class MainActivity extends AppCompatActivity {

    private EditText emailInput, passwordInput;
    private Button loginBtn, registerBtn;


    private final String VALID_DONOR_EMAIL = "donor@tupataka.com";
    private final String VALID_DONOR_PASSWORD = "donor123";
    private final String VALID_RECEIVER_EMAIL = "receiver@tupataka.com";
    private final String VALID_RECEIVER_PASSWORD = "receiver123";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initializeViews();

        setupClickListeners();
    }


    private void initializeViews() {
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginBtn);
        registerBtn = findViewById(R.id.registerBtn);
    }



    private void setupClickListeners() {
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogin();
            }
        });

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleRegister();
            }
        });
    }



    private void handleLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (email.equals(VALID_DONOR_EMAIL) && password.equals(VALID_DONOR_PASSWORD)) {
            Toast.makeText(this, "Login successful - Welcome Donor!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, DonorActivity.class);
            intent.putExtra("user_email", email);
            intent.putExtra("user_type", "donor");
            startActivity(intent);
            finish();
        } else if (email.equals(VALID_RECEIVER_EMAIL) && password.equals(VALID_RECEIVER_PASSWORD)) {
            Toast.makeText(this, "Login successful - Welcome Receiver!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, ReceiverActivity.class);
            intent.putExtra("user_email", email);
            intent.putExtra("user_type", "receiver");
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid email or password!", Toast.LENGTH_SHORT).show();
        }
    }



    private void handleRegister() {
        Toast.makeText(this, "Test Credentials:\nDonor: donor@tupataka.com / donor123\nReceiver: receiver@tupataka.com / receiver123", Toast.LENGTH_LONG).show();
    }
}