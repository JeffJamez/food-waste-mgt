package com.example.tupataka;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tupataka.models.FoodItem;
import com.example.tupataka.models.FoodRequest;
import com.example.tupataka.models.Notification;
import com.example.tupataka.models.NotificationAdapter;

import java.util.ArrayList;
import java.util.List;


public class NotificationsActivity extends AppCompatActivity {

    private ListView notificationsListView;
    private TextView headerText, emptyText;
    private Button backBtn, clearAllBtn;
    private DatabaseHelper dbHelper;
    private List<Notification> notifications;
    private NotificationAdapter adapter;
    private String userEmail;
    private String userType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        userEmail = getIntent().getStringExtra("user_email");
        userType = getIntent().getStringExtra("user_type");

        dbHelper = new DatabaseHelper(this);

        initializeViews();

        loadNotifications();

        setupClickListeners();
    }


    private void initializeViews() {
        notificationsListView = findViewById(R.id.notificationsListView);
        headerText = findViewById(R.id.headerText);
        emptyText = findViewById(R.id.emptyText);
        backBtn = findViewById(R.id.backBtn);
        clearAllBtn = findViewById(R.id.clearAllBtn);

        if ("donor".equals(userType)) {
            setTitle("Donor Notifications");
            headerText.setText("Food Donation Updates");
        } else {
            setTitle("Receiver Notifications");
            headerText.setText("Food Request Updates");
        }

        notifications = new ArrayList<>();
        adapter = new NotificationAdapter(this, notifications);
        notificationsListView.setAdapter(adapter);
    }


    private void loadNotifications() {
        notifications.clear();

        if ("donor".equals(userType)) {
            loadDonorNotifications();
        } else {
            loadReceiverNotifications();
        }

        adapter.notifyDataSetChanged();

        if (notifications.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            emptyText.setText("No notifications at the moment");
            clearAllBtn.setVisibility(View.GONE);
        } else {
            emptyText.setVisibility(View.GONE);
            clearAllBtn.setVisibility(View.VISIBLE);
        }

        Toast.makeText(this, "Loaded " + notifications.size() + " notifications", Toast.LENGTH_SHORT).show();
    }


    private void loadDonorNotifications() {
        List<FoodRequest> requests = dbHelper.getFoodRequestsForDonor(userEmail);

        for (FoodRequest request : requests) {
            FoodItem foodItem = dbHelper.getFoodItemById(request.getFoodItemId());

            if (foodItem != null) {
                String message = "New request for your " + foodItem.getFoodName() +
                        " from " + request.getReceiverEmail();
                String time = request.getRequestDate();

                Notification notification = new Notification(
                        "Food Request",
                        message,
                        time,
                        "unread",
                        "request"
                );
                notifications.add(notification);
            }
        }

        if (notifications.isEmpty()) {
            addSampleDonorNotifications();
        }
    }


    private void loadReceiverNotifications() {
        List<FoodRequest> userRequests = dbHelper.getFoodRequestsByReceiver(userEmail);

        for (FoodRequest request : userRequests) {
            FoodItem foodItem = dbHelper.getFoodItemById(request.getFoodItemId());

            if (foodItem != null) {
                String message = "Your request for " + foodItem.getFoodName() +
                        " is " + request.getStatus();
                String time = request.getRequestDate();

                Notification notification = new Notification(
                        "Request Update",
                        message,
                        time,
                        "unread",
                        "update"
                );
                notifications.add(notification);
            }
        }

        if (notifications.isEmpty()) {
            addSampleReceiverNotifications();
        }
    }


    private void addSampleDonorNotifications() {
        notifications.add(new Notification(
                "Food Request",
                "New request for your Rice and Beans from receiver@tupataka.com",
                "2025-01-15 16:30:00",
                "unread",
                "request"
        ));

        notifications.add(new Notification(
                "Food Collected",
                "Your Ugali and Sukuma Wiki has been collected successfully",
                "2025-01-15 14:15:00",
                "read",
                "completed"
        ));

        notifications.add(new Notification(
                "New Request",
                "Someone requested your Chapati and Beans",
                "2025-01-15 12:45:00",
                "unread",
                "request"
        ));
    }


    private void addSampleReceiverNotifications() {
        notifications.add(new Notification(
                "Request Approved",
                "Your request for Rice and Beans has been approved by donor@tupataka.com",
                "2025-01-15 15:20:00",
                "unread",
                "approved"
        ));

        notifications.add(new Notification(
                "New Food Available",
                "Fresh Ugali and Sukuma Wiki posted near your location",
                "2025-01-15 13:10:00",
                "read",
                "new_food"
        ));

        notifications.add(new Notification(
                "Pickup Reminder",
                "Don't forget to collect your Chapati and Beans today",
                "2025-01-15 11:30:00",
                "unread",
                "reminder"
        ));
    }


    private void setupClickListeners() {
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Go back to previous screen
            }
        });

        clearAllBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleClearAllNotifications();
            }
        });

        notificationsListView.setOnItemClickListener((parent, view, position, id) -> {
            Notification notification = notifications.get(position);
            handleNotificationClick(notification, position);
        });
    }


    private void handleClearAllNotifications() {
        notifications.clear();
        adapter.notifyDataSetChanged();
        emptyText.setVisibility(View.VISIBLE);
        emptyText.setText("All notifications cleared");
        clearAllBtn.setVisibility(View.GONE);
        Toast.makeText(this, "All notifications cleared", Toast.LENGTH_SHORT).show();
    }


    private void handleNotificationClick(Notification notification, int position) {
        notification.setStatus("read");
        adapter.notifyDataSetChanged();

        Toast.makeText(this, "Notification: " + notification.getMessage(), Toast.LENGTH_LONG).show();

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.close();
        }
    }
}