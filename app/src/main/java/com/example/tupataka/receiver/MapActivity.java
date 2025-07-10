package com.example.tupataka.receiver;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tupataka.R;


public class MapActivity extends AppCompatActivity {

    private TextView locationTitle, locationDetails, instructionsText;
    private Button backBtn, getDirectionsBtn;
    private String location;
    private String foodName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        location = getIntent().getStringExtra("location");
        foodName = getIntent().getStringExtra("food_name");

        initializeViews();

        displayLocationInfo();

        setupClickListeners();
    }


    private void initializeViews() {
        locationTitle = findViewById(R.id.locationTitle);
        locationDetails = findViewById(R.id.locationDetails);
        instructionsText = findViewById(R.id.instructionsText);
        backBtn = findViewById(R.id.backBtn);
        getDirectionsBtn = findViewById(R.id.getDirectionsBtn);

        setTitle("Pickup Location");
    }


    private void displayLocationInfo() {
        if (location != null && foodName != null) {
            locationTitle.setText("Pickup Location for: " + foodName);
            locationDetails.setText(location);
            instructionsText.setText("Contact the donor before pickup. Be respectful and punctual.");
        }
    }


    private void setupClickListeners() {
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        getDirectionsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleGetDirections();
            }
        });
    }

    private void handleGetDirections() {
        Toast.makeText(this, "Opening directions to: " + location +
                "\n(In real app, this would open Google Maps)", Toast.LENGTH_LONG).show();

    }
}