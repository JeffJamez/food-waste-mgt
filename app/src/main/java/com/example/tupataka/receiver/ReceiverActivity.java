package com.example.tupataka.receiver;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tupataka.DatabaseHelper;
import com.example.tupataka.MainActivity;
import com.example.tupataka.NotificationsActivity;
import com.example.tupataka.R;
import com.example.tupataka.models.FoodItem;

import java.util.ArrayList;
import java.util.List;



public class ReceiverActivity extends AppCompatActivity {

    private ListView foodListView;
    private DatabaseHelper dbHelper;
    private List<FoodItem> foodItems;
    private ArrayAdapter<FoodItem> adapter;
    private Button logoutBtn, notificationsBtn;
    private String receiverEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receiver);


        receiverEmail = getIntent().getStringExtra("user_email");  //

        dbHelper = new DatabaseHelper(this);

        initializeViews();

        loadAvailableFood();

        setupClickListeners();
    }


    private void initializeViews() {
        foodListView = findViewById(R.id.foodList);
        logoutBtn = findViewById(R.id.logoutBtn);  //

        setTitle("Available Food");

        foodItems = new ArrayList<>();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, foodItems);
        foodListView.setAdapter(adapter);

        notificationsBtn = findViewById(R.id.notificationsBtn);
    }




    private void loadAvailableFood() {
        foodItems.clear();
        List<FoodItem> availableFood = dbHelper.getAllAvailableFood();
        foodItems.addAll(availableFood);

        adapter.notifyDataSetChanged();

        if (foodItems.isEmpty()) {
            Toast.makeText(this, "No food items available at the moment", Toast.LENGTH_SHORT).show();
        }
    }


    private void setupClickListeners() {
        foodListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                FoodItem selectedFood = foodItems.get(position);
                handleFoodRequest(selectedFood);
            }
        });


        notificationsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ReceiverActivity.this, NotificationsActivity.class);
                intent.putExtra("user_email", receiverEmail);
                intent.putExtra("user_type", "receiver");
                startActivity(intent);
            }
        });

        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                finish(); // Close current activity and go back
                // Navigate back to login screen
                Intent intent = new Intent(ReceiverActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish(); // Close current activity
            }
        });
    }



    private void handleFoodRequest(FoodItem foodItem) {
        Intent intent = new Intent(ReceiverActivity.this, FoodRequestActivity.class);
        intent.putExtra("food_item", foodItem);
        intent.putExtra("receiver_email", receiverEmail);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAvailableFood();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}