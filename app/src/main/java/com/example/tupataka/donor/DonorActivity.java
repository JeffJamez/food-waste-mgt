package com.example.tupataka.donor;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tupataka.DatabaseHelper;
import com.example.tupataka.MainActivity;
import com.example.tupataka.NotificationsActivity;
import com.example.tupataka.R;
import com.example.tupataka.receiver.ReceiverActivity;
import com.example.tupataka.models.FoodItem;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;



public class DonorActivity extends AppCompatActivity {

    private EditText foodNameInput, quantityInput, locationInput;
    private Button postFoodBtn, viewDonationsBtn, notificationsBtn, logoutBtn;
    private DatabaseHelper dbHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor);

        userEmail = getIntent().getStringExtra("user_email");

        dbHelper = new DatabaseHelper(this);

        initializeViews();

        setupClickListeners();
    }



    private void initializeViews() {
        foodNameInput = findViewById(R.id.foodName);
        quantityInput = findViewById(R.id.quantity);
        locationInput = findViewById(R.id.location);
        postFoodBtn = findViewById(R.id.postFood);
        viewDonationsBtn = findViewById(R.id.viewDonations);
        logoutBtn = findViewById(R.id.logoutBtn);
        notificationsBtn = findViewById(R.id.notificationsBtn);

        setTitle("Donor Dashboard - " + userEmail);
    }


    private void setupClickListeners() {
        postFoodBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handlePostFood();
            }

        });

        viewDonationsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleViewDonations();
            }
        });

        notificationsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleViewNotifications();
            }
        });

        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleLogout();
            }
        });
    }



    private void handleViewNotifications() {
        Intent intent = new Intent(DonorActivity.this, NotificationsActivity.class);
        intent.putExtra("user_email", userEmail);
        intent.putExtra("user_type", "donor");
        startActivity(intent);
    }



    private void handlePostFood() {
        String foodName = foodNameInput.getText().toString().trim();
        String quantity = quantityInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();

        if (foodName.isEmpty() || quantity.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()).format(new Date());

        FoodItem foodItem = new FoodItem(foodName, quantity, location, userEmail, currentDate);

        long result = dbHelper.insertFoodItem(foodItem);

        if (result != -1) {
            Toast.makeText(this, "Food posted successfully! ID: " + result, Toast.LENGTH_LONG).show();
            clearInputFields();
        } else {
            Toast.makeText(this, "Error posting food. Please check your connection and try again.", Toast.LENGTH_LONG).show();
        }
    }



    private void handleViewDonations() {
        Intent intent = new Intent(DonorActivity.this, ReceiverActivity.class);
        intent.putExtra("user_email", userEmail);
        intent.putExtra("user_type", "donor_viewing"); // Special flag to show donor is viewing
        intent.putExtra("show_back_button", true);
        startActivity(intent);
    }


    private void handleLogout() {
        Intent intent = new Intent(DonorActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }


    private void clearInputFields() {
        foodNameInput.setText("");
        quantityInput.setText("");
        locationInput.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Close database connection
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}