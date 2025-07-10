package com.example.tupataka;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.tupataka.models.FoodItem;
import com.example.tupataka.models.FoodRequest;

import java.util.ArrayList;
import java.util.List;



public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String TAG = "DatabaseHelper";


    private static final String DATABASE_NAME = "tupataka.db";
    private static final int DATABASE_VERSION = 1;


    private static final String TABLE_FOOD = "food_items";
    private static final String COL_ID = "id";
    private static final String COL_FOOD_NAME = "food_name";
    private static final String COL_QUANTITY = "quantity";
    private static final String COL_LOCATION = "location";
    private static final String COL_DONOR_EMAIL = "donor_email";
    private static final String COL_DATE_POSTED = "date_posted";
    private static final String COL_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            // Create food items table
            String createTable = "CREATE TABLE " + TABLE_FOOD + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_FOOD_NAME + " TEXT NOT NULL, " +
                    COL_QUANTITY + " TEXT NOT NULL, " +
                    COL_LOCATION + " TEXT NOT NULL, " +
                    COL_DONOR_EMAIL + " TEXT NOT NULL, " +
                    COL_DATE_POSTED + " TEXT NOT NULL, " +
                    COL_STATUS + " TEXT DEFAULT 'available'" +
                    ")";
            db.execSQL(createTable);

            // Create food requests table
            String createRequestsTable = "CREATE TABLE food_requests (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "food_item_id INTEGER NOT NULL, " +
                    "receiver_email TEXT NOT NULL, " +
                    "donor_email TEXT NOT NULL, " +
                    "request_date TEXT NOT NULL, " +
                    "status TEXT DEFAULT 'pending'" +
                    ")";
            db.execSQL(createRequestsTable);


            Log.d(TAG, "Database table created successfully");
        } catch (SQLException e) {
            Log.e(TAG, "Error creating database table: " + e.getMessage());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_FOOD);
            onCreate(db);
            Log.d(TAG, "Database upgraded successfully");
        } catch (SQLException e) {
            Log.e(TAG, "Error upgrading database: " + e.getMessage());
        }
    }



    public boolean isDatabaseAccessible() {
        SQLiteDatabase db = null;
        try {
            db = this.getReadableDatabase();
            return db != null && db.isOpen();
        } catch (SQLiteException e) {
            Log.e(TAG, "Database connection test failed: " + e.getMessage());
            return false;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }



    public long insertFoodItem(FoodItem foodItem) {
        SQLiteDatabase db = null;
        long result = -1;

        try {
            db = this.getWritableDatabase();

            if (db == null || !db.isOpen()) {
                Log.e(TAG, "Failed to get writable database");
                return -1;
            }

            ContentValues values = new ContentValues();
            values.put(COL_FOOD_NAME, foodItem.getFoodName());
            values.put(COL_QUANTITY, foodItem.getQuantity());
            values.put(COL_LOCATION, foodItem.getLocation());
            values.put(COL_DONOR_EMAIL, foodItem.getDonorEmail());
            values.put(COL_DATE_POSTED, foodItem.getDatePosted());
            values.put(COL_STATUS, foodItem.getStatus());

            result = db.insert(TABLE_FOOD, null, values);

            if (result != -1) {
                Log.d(TAG, "Food item inserted successfully with ID: " + result);
            } else {
                Log.w(TAG, "Failed to insert food item");
            }

        } catch (SQLiteException e) {
            Log.e(TAG, "Error inserting food item: " + e.getMessage());
            result = -1;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error inserting food item: " + e.getMessage());
            result = -1;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }

        return result;
    }



    public List<FoodItem> getAllAvailableFood() {
        List<FoodItem> foodList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();

            if (db == null || !db.isOpen()) {
                Log.e(TAG, "Failed to get readable database");
                return foodList; // Return empty list instead of null
            }

            String selectQuery = "SELECT * FROM " + TABLE_FOOD +
                    " WHERE " + COL_STATUS + " = 'available'" +
                    " ORDER BY " + COL_DATE_POSTED + " DESC";

            cursor = db.rawQuery(selectQuery, null);

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    try {
                        FoodItem food = new FoodItem();
                        food.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                        food.setFoodName(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_NAME)));
                        food.setQuantity(cursor.getString(cursor.getColumnIndexOrThrow(COL_QUANTITY)));
                        food.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)));
                        food.setDonorEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_DONOR_EMAIL)));
                        food.setDatePosted(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_POSTED)));
                        food.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));

                        foodList.add(food);
                    } catch (Exception e) {
                        Log.w(TAG, "Error reading food item from cursor: " + e.getMessage());
                        // Continue to next item instead of failing completely
                    }
                } while (cursor.moveToNext());
            }

            Log.d(TAG, "Retrieved " + foodList.size() + " food items");

        } catch (SQLiteException e) {
            Log.e(TAG, "Error retrieving food items: " + e.getMessage());
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error retrieving food items: " + e.getMessage());
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }

        return foodList;
    }



    public int updateFoodStatus(int foodId, String newStatus) {
        SQLiteDatabase db = null;
        int result = -1;

        try {
            db = this.getWritableDatabase();

            if (db == null || !db.isOpen()) {
                Log.e(TAG, "Failed to get writable database for update");
                return -1;
            }

            ContentValues values = new ContentValues();
            values.put(COL_STATUS, newStatus);

            result = db.update(TABLE_FOOD, values, COL_ID + " = ?",
                    new String[]{String.valueOf(foodId)});

            if (result > 0) {
                Log.d(TAG, "Food item status updated successfully. Rows affected: " + result);
            } else {
                Log.w(TAG, "No rows updated. Food item with ID " + foodId + " may not exist");
            }

        } catch (SQLiteException e) {
            Log.e(TAG, "Error updating food status: " + e.getMessage());
            result = -1;
        } catch (Exception e) {
            Log.e(TAG, "Unexpected error updating food status: " + e.getMessage());
            result = -1;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }

        return result;
    }



    public int getFoodItemCount() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        int count = -1;

        try {
            db = this.getReadableDatabase();
            if (db != null && db.isOpen()) {
                cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_FOOD, null);
                if (cursor != null && cursor.moveToFirst()) {
                    count = cursor.getInt(0);
                }
            }
        } catch (SQLiteException e) {
            Log.e(TAG, "Error getting food item count: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return count;
    }



    public long insertFoodRequest(FoodRequest foodRequest) {
        SQLiteDatabase db = null;
        long result = -1;

        try {
            db = this.getWritableDatabase();

            if (db == null || !db.isOpen()) {
                Log.e(TAG, "Failed to get writable database for food request");
                return -1;
            }

            ContentValues values = new ContentValues();
            values.put("food_item_id", foodRequest.getFoodItemId());
            values.put("receiver_email", foodRequest.getReceiverEmail());
            values.put("donor_email", foodRequest.getDonorEmail());
            values.put("request_date", foodRequest.getRequestDate());
            values.put("status", foodRequest.getStatus());

            result = db.insert("food_requests", null, values);

            if (result != -1) {
                Log.d(TAG, "Food request inserted successfully with ID: " + result);
            } else {
                Log.w(TAG, "Failed to insert food request");
            }

        } catch (SQLiteException e) {
            Log.e(TAG, "Error inserting food request: " + e.getMessage());
            result = -1;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }

        return result;
    }




    public List<FoodRequest> getFoodRequestsForDonor(String donorEmail) {
        List<FoodRequest> requests = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();

            if (db == null || !db.isOpen()) {
                Log.e(TAG, "Failed to get readable database");
                return requests;
            }

            String query = "SELECT * FROM food_requests WHERE donor_email = ? ORDER BY request_date DESC";
            cursor = db.rawQuery(query, new String[]{donorEmail});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    FoodRequest request = new FoodRequest();
                    request.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                    request.setFoodItemId(cursor.getInt(cursor.getColumnIndexOrThrow("food_item_id")));
                    request.setReceiverEmail(cursor.getString(cursor.getColumnIndexOrThrow("receiver_email")));
                    request.setDonorEmail(cursor.getString(cursor.getColumnIndexOrThrow("donor_email")));
                    request.setRequestDate(cursor.getString(cursor.getColumnIndexOrThrow("request_date")));
                    request.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));

                    requests.add(request);
                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            Log.e(TAG, "Error getting food requests for donor: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return requests;
    }



    public List<FoodRequest> getFoodRequestsByReceiver(String receiverEmail) {
        List<FoodRequest> requests = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();

            if (db == null || !db.isOpen()) {
                Log.e(TAG, "Failed to get readable database");
                return requests;
            }

            String query = "SELECT * FROM food_requests WHERE receiver_email = ? ORDER BY request_date DESC";
            cursor = db.rawQuery(query, new String[]{receiverEmail});

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    FoodRequest request = new FoodRequest();
                    request.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                    request.setFoodItemId(cursor.getInt(cursor.getColumnIndexOrThrow("food_item_id")));
                    request.setReceiverEmail(cursor.getString(cursor.getColumnIndexOrThrow("receiver_email")));
                    request.setDonorEmail(cursor.getString(cursor.getColumnIndexOrThrow("donor_email")));
                    request.setRequestDate(cursor.getString(cursor.getColumnIndexOrThrow("request_date")));
                    request.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));

                    requests.add(request);
                } while (cursor.moveToNext());
            }

        } catch (Exception e) {
            Log.e(TAG, "Error getting food requests by receiver: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return requests;
    }



    public FoodItem getFoodItemById(int foodItemId) {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        FoodItem foodItem = null;

        try {
            db = this.getReadableDatabase();

            if (db == null || !db.isOpen()) {
                Log.e(TAG, "Failed to get readable database");
                return null;
            }

            String query = "SELECT * FROM " + TABLE_FOOD + " WHERE " + COL_ID + " = ?";
            cursor = db.rawQuery(query, new String[]{String.valueOf(foodItemId)});

            if (cursor != null && cursor.moveToFirst()) {
                foodItem = new FoodItem();
                foodItem.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                foodItem.setFoodName(cursor.getString(cursor.getColumnIndexOrThrow(COL_FOOD_NAME)));
                foodItem.setQuantity(cursor.getString(cursor.getColumnIndexOrThrow(COL_QUANTITY)));
                foodItem.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)));
                foodItem.setDonorEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_DONOR_EMAIL)));
                foodItem.setDatePosted(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_POSTED)));
                foodItem.setStatus(cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)));
            }

        } catch (Exception e) {
            Log.e(TAG, "Error getting food item by ID: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }

        return foodItem;
    }
}