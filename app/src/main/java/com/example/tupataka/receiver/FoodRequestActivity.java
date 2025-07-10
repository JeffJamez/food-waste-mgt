package com.example.tupataka.receiver;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tupataka.DatabaseHelper;
import com.example.tupataka.R;
import com.example.tupataka.models.FoodItem;
import com.example.tupataka.models.FoodRequest;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class FoodRequestActivity extends AppCompatActivity {

    private TextView foodNameText, quantityText, locationText, donorEmailText, datePostedText;
    private Button requestFoodBtn, viewMapBtn, backBtn;
    private DatabaseHelper dbHelper;
    private FoodItem selectedFood;
    private String receiverEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_request);

        selectedFood = (FoodItem) getIntent().getSerializableExtra("food_item");
        receiverEmail = getIntent().getStringExtra("receiver_email");



        initializeViews();

        displayFoodDetails();

        setupClickListeners();
    }


    private void initializeViews() {
        foodNameText = findViewById(R.id.foodNameText);
        quantityText = findViewById(R.id.quantityText);
        locationText = findViewById(R.id.locationText);
        donorEmailText = findViewById(R.id.donorEmailText);
        datePostedText = findViewById(R.id.datePostedText);
        requestFoodBtn = findViewById(R.id.requestFoodBtn);
        viewMapBtn = findViewById(R.id.viewMapBtn);
        backBtn = findViewById(R.id.backBtn);

        setTitle("Food Request Details");
    }


    private void displayFoodDetails() {
        if (selectedFood != null) {
            foodNameText.setText(selectedFood.getFoodName());
            quantityText.setText(selectedFood.getQuantity());
            locationText.setText(selectedFood.getLocation());
            donorEmailText.setText(selectedFood.getDonorEmail());
            datePostedText.setText(selectedFood.getDatePosted());
        }
    }


    private void setupClickListeners() {
        requestFoodBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleFoodRequest();
            }
        });

        viewMapBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleViewMap();
            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }


    private void handleFoodRequest() {
        if (selectedFood == null) {
            Toast.makeText(this, "Error: No food item selected", Toast.LENGTH_SHORT).show();
            return;
        }

        int result = dbHelper.updateFoodStatus(selectedFood.getId(), "requested");

        if (result > 0) {
            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss",
                    Locale.getDefault()).format(new Date());

            FoodRequest request = new FoodRequest(
                    selectedFood.getId(),
                    receiverEmail,
                    selectedFood.getDonorEmail(),
                    currentDate,
                    "pending"
            );

            long requestId = dbHelper.insertFoodRequest(request);

            if (requestId != -1) {
                Toast.makeText(this, "Food requested successfully!\nRequest ID: " + requestId +
                                "\nDonor (" + selectedFood.getDonorEmail() + ") will be notified.",
                        Toast.LENGTH_LONG).show();

                finish();
            } else {
                Toast.makeText(this, "Error creating request record", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Error requesting food. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }


    private void handleViewMap() {
        Intent intent = new Intent(FoodRequestActivity.this, MapActivity.class);
        intent.putExtra("location", selectedFood.getLocation());
        intent.putExtra("food_name", selectedFood.getFoodName());
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}