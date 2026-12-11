package com.example.fridgebuddy;

import android.content.Intent;
import android.util.Log;
import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final String BASE_URL =
            "https://ruabytes.pythonanywhere.com/api/";

    private LinearLayout foodListContainer;
    private TextView foodCount;
    private Button addFoodButton;

    private final ArrayList<FoodItem> foods =
            new ArrayList<>();

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private String authToken = null;

    static class FoodItem {
        int id;
        String name;
        int quantity;
        String status;

        FoodItem(int id, String name,
                 int quantity, String status) {
            this.id = id;
            this.name = name;
            this.quantity = quantity;
            this.status = status;
        }
    }

    interface ApiCallback {
        void onResult(int code, String body);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        foodListContainer =
                findViewById(R.id.foodListContainer);

        foodCount =
                findViewById(R.id.foodCount);

        addFoodButton =
                findViewById(R.id.addFoodButton);

        addFoodButton.setEnabled(false);

        addFoodButton.setOnClickListener(
                v -> showAddFoodDialog()
        );

        Button galleryButton = new Button(this);

        galleryButton.setText("VIEW FRIDGE PHOTOS");
        galleryButton.setAllCaps(false);

        android.view.ViewGroup parent =
                (android.view.ViewGroup) addFoodButton.getParent();

        parent.addView(
                galleryButton,
                parent.indexOfChild(addFoodButton)
        );

        galleryButton.setOnClickListener(v -> {
            if (authToken == null || authToken.isEmpty()) {
                Toast.makeText(
                        this,
                        "Please log in first",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            Intent intent = new Intent(
                    MainActivity.this,
                    ImageGalleryActivity.class
            );

            intent.putExtra("auth_token", authToken);
            startActivity(intent);
        });


        foodCount.setText("Please log in");

        showLoginDialog();
    }

    private void request(
            String method,
            String endpoint,
            String body,
            String contentType,
            ApiCallback callback) {

        executor.execute(() -> {

            int code = -1;
            String response = "";
            HttpURLConnection connection = null;

            try {
                URL url = new URL(BASE_URL + endpoint);

                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod(method);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                connection.setRequestProperty(
                        "Accept", "application/json"
                );

                if (authToken != null) {
                    connection.setRequestProperty(
                            "Authorization",
                            "Token " + authToken
                    );
                }

                if (body != null) {
                    connection.setDoOutput(true);

                    connection.setRequestProperty(
                            "Content-Type", contentType
                    );

                    try (OutputStream out =
                                 connection.getOutputStream()) {
                        out.write(
                                body.getBytes(StandardCharsets.UTF_8)
                        );
                    }
                }

                code = connection.getResponseCode();

                InputStream stream =
                        code >= 200 && code < 400
                                ? connection.getInputStream()
                                : connection.getErrorStream();

                if (stream != null) {
                    try (InputStream input = stream;
                         ByteArrayOutputStream output =
                                 new ByteArrayOutputStream()) {

                        byte[] buffer = new byte[4096];
                        int n;

                        while ((n = input.read(buffer)) != -1) {
                            output.write(buffer, 0, n);
                        }

                        response = output.toString("UTF-8");
                    }
                }

            } catch (Exception e) {
                Log.e("FridgeBuddyNetwork", "API request failed", e);

                response = e.getMessage() != null
                        ? e.getMessage()
                        : "Connection failed";

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }

            final int resultCode = code;
            final String resultBody = response;

            runOnUiThread(
                    () -> callback.onResult(
                            resultCode, resultBody
                    )
            );
        });
    }

    private void showLoginDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 15, 40, 0);

        EditText usernameInput = new EditText(this);
        usernameInput.setHint("Django Username");

        EditText passwordInput = new EditText(this);
        passwordInput.setHint("Django Password");
        passwordInput.setInputType(129);

        layout.addView(usernameInput);
        layout.addView(passwordInput);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle("FridgeBuddy Login")
                        .setView(layout)
                        .setPositiveButton("Login", null)
                        .setNegativeButton("Cancel", null)
                        .create();

        dialog.setOnShowListener(ignored -> {
            dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener(v -> {

                String username =
                        usernameInput.getText()
                                .toString().trim();

                String password =
                        passwordInput.getText()
                                .toString();

                if (username.isEmpty()
                        || password.isEmpty()) {
                    showMessage(
                            "Enter username and password"
                    );
                    return;
                }

                login(username, password, dialog);
            });
        });

        dialog.show();
    }

    private void login(
            String username,
            String password,
            AlertDialog dialog) {

        try {
            String data =
                    "username=" + URLEncoder.encode(
                            username, "UTF-8"
                    )
                            + "&password=" + URLEncoder.encode(
                            password, "UTF-8"
                    );

            request(
                    "POST",
                    "token/",
                    data,
                    "application/x-www-form-urlencoded",
                    (code, response) -> {

                        if (code == 200) {
                            try {
                                JSONObject json =
                                        new JSONObject(response);

                                authToken =
                                        json.getString("token");

                                dialog.dismiss();

                                addFoodButton.setEnabled(true);

                                showMessage("Login successful");

                                loadFoods();

                            } catch (Exception e) {
                                showMessage(
                                        "Invalid login response"
                                );
                            }

                        } else {
                            showMessage(
                                    "Login failed: " +
                                            code + " " + response
                            );
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Login error");
        }
    }

    private void loadFoods() {

        foodCount.setText("Loading foods...");

        request(
                "GET",
                "foods/",
                null,
                null,
                (code, response) -> {

                    if (code == 200) {

                        try {
                            JSONArray array =
                                    new JSONArray(response);

                            foods.clear();

                            for (int i = 0;
                                 i < array.length(); i++) {

                                JSONObject item =
                                        array.getJSONObject(i);

                                foods.add(
                                        new FoodItem(
                                                item.getInt("id"),
                                                item.getString("name"),
                                                item.getInt("quantity"),
                                                item.getString("status")
                                        )
                                );
                            }

                            displayFoods();
                            loadDetections();

                        } catch (Exception e) {
                            showMessage(
                                    "Cannot read food data"
                            );
                        }

                    } else {
                        foodCount.setText("Connection error");
                        showMessage(
                                "Load failed: " +
                                        code + " " + response
                        );
                    }
                }
        );
    }

    private void loadDetections() {

        request(
                "GET",
                "detections/",
                null,
                null,
                (code, response) -> {

                    if (code != 200) {
                        showMessage(
                                "Detection history failed: " + code
                        );
                        return;
                    }

                    try {
                        JSONArray array = new JSONArray(response);

                        TextView title = new TextView(this);
                        title.setText("AI Detection History");
                        title.setTextSize(22);
                        title.setTextColor(
                                Color.rgb(179, 77, 120)
                        );
                        title.setPadding(0, 35, 0, 20);

                        foodListContainer.addView(title);

                        if (array.length() == 0) {
                            TextView empty = new TextView(this);
                            empty.setText("No detection history yet");
                            foodListContainer.addView(empty);
                            return;
                        }

                        for (int i = 0; i < array.length(); i++) {

                            JSONObject event = array.getJSONObject(i);

                            String foodName =
                                    event.getString("food_name");

                            int before =
                                    event.getInt("before_count");

                            int after =
                                    event.getInt("after_count");

                            int changed =
                                    event.getInt("quantity_changed");

                            String status =
                                    event.getString("status");

                            TextView item = new TextView(this);

                            item.setText(
                                    "Detected Food: " + foodName +
                                            "\nBefore: " + before +
                                            " | After: " + after +
                                            "\nChange: " + changed +
                                            "\nPrediction: " + status
                            );

                            item.setTextSize(16);
                            item.setTextColor(
                                    Color.rgb(90, 55, 70)
                            );

                            item.setPadding(25, 22, 25, 22);
                            item.setBackgroundColor(
                                    Color.rgb(252, 228, 236)
                            );

                            LinearLayout.LayoutParams params =
                                    new LinearLayout.LayoutParams(
                                            LinearLayout.LayoutParams.MATCH_PARENT,
                                            LinearLayout.LayoutParams.WRAP_CONTENT
                                    );

                            params.bottomMargin = 16;
                            item.setLayoutParams(params);

                            foodListContainer.addView(item);

                            Button syncButton = new Button(this);
                            syncButton.setText("SYNC INVENTORY");
                            syncButton.setTextColor(Color.WHITE);
                            syncButton.setBackgroundColor(Color.rgb(179, 77, 120));

                            syncButton.setOnClickListener(v -> {

                                FoodItem matchedFood = null;

                                String lookupName = foodName.trim().replaceFirst("_0341$", "");

                                for (FoodItem food : foods) {
                                    if (food.name.trim().equalsIgnoreCase(lookupName)) {

                                        if (matchedFood != null) {
                                            showMessage("Multiple matching foods. Please check inventory.");
                                            return;
                                        }
                                        matchedFood = food;
                                    }
                                }

                                if (matchedFood == null) {
                                    showMessage("Please register " + foodName + " first.");
                                    return;
                                }

                                final FoodItem selectedFood = matchedFood;

                                new AlertDialog.Builder(this)
                                        .setTitle("Confirm Inventory Sync")
                                        .setMessage(
                                                "Food: " + foodName +
                                                        "\nCurrent quantity: " + selectedFood.quantity +
                                                        "\nAI detected quantity: " + after +
                                                        "\n\nPlease verify the actual quantity before updating."
                                        )
                                        .setPositiveButton("Confirm Update", (dialog, which) ->
                                                syncFoodQuantity(selectedFood.id, after))
                                        .setNegativeButton("Cancel", null)
                                        .show();
                            });

                            foodListContainer.addView(syncButton);

                        }

                    } catch (Exception e) {
                        Log.e(
                                "FridgeBuddyNetwork",
                                "Cannot read detection history",
                                e
                        );

                        showMessage(
                                "Cannot read detection history"
                        );
                    }
                }
        );
    }

    private void displayFoods() {

        foodListContainer.removeAllViews();

        foodCount.setText(
                "Food Types: " + foods.size()
        );

        for (FoodItem food : foods) {

            TextView item = new TextView(this);

            item.setText(
                    food.name +
                            " (x" + food.quantity + ")" +
                            "\nStatus: " + food.status
            );

            item.setTextSize(17);

            item.setTextColor(
                    Color.rgb(90, 55, 70)
            );

            item.setPadding(25, 22, 25, 22);

            item.setBackgroundColor(
                    Color.rgb(252, 228, 236)
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.bottomMargin = 15;
            item.setLayoutParams(params);

            item.setOnClickListener(
                    v -> showStatusDialog(food)
            );

            foodListContainer.addView(item);
        }
    }

    // Add food name AND quantity using the existing Django API.
    private void showAddFoodDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, 0, padding, 0);

        EditText nameInput = new EditText(this);
        nameInput.setHint("Food Name");
        layout.addView(nameInput);

        EditText quantityInput = new EditText(this);
        quantityInput.setHint("Quantity");
        quantityInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        quantityInput.setText("1");
        layout.addView(quantityInput);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add New Food")
                .setView(layout)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(ignored ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setOnClickListener(v -> {
                            String name = nameInput.getText().toString().trim();
                            if (name.isEmpty()) {
                                showMessage("Enter a food name");
                                return;
                            }

                            int quantity;
                            try {
                                quantity = Integer.parseInt(
                                        quantityInput.getText().toString().trim()
                                );
                            } catch (NumberFormatException e) {
                                showMessage("Enter a valid quantity");
                                return;
                            }

                            if (quantity < 1) {
                                showMessage("Quantity must be at least 1");
                                return;
                            }

                            addFood(name, quantity);
                            dialog.dismiss();
                        })
        );
        dialog.show();
    }

    private void addFood(String name, int quantity) {
        try {
            JSONObject json = new JSONObject();
            json.put("name", name);
            json.put("quantity", quantity);
            json.put("status", "ADDED");

            request(
                    "POST", "foods/", json.toString(), "application/json",
                    (code, response) -> {
                        if (code == 201) {
                            showMessage("Food saved!");
                            loadFoods();
                        } else {
                            showMessage("Add failed: " + code + " " + response);
                        }
                    }
            );
        } catch (Exception e) {
            showMessage("Invalid food data");
        }
    }

    // Tap a food item to update its status or delete it permanently.
    private void showStatusDialog(FoodItem food) {
        String[] options = {"AVAILABLE", "ADDED", "REMOVED"};

        new AlertDialog.Builder(this)
                .setTitle(food.name + " (x" + food.quantity + ")")
                .setItems(options, (dialog, which) ->
                        updateStatus(food.id, options[which]))
                .setNeutralButton("Delete Food", (dialog, which) ->
                        confirmDelete(food))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(FoodItem food) {
        new AlertDialog.Builder(this)
                .setTitle("Delete " + food.name + "?")
                .setMessage("This permanently removes this food from the Django database.")
                .setPositiveButton("Delete", (dialog, which) -> deleteFood(food.id))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteFood(int id) {
        request("DELETE", "foods/" + id + "/", null, null,
                (code, response) -> {
                    if (code == 204) {
                        showMessage("Food deleted!");
                        loadFoods();
                    } else {
                        showMessage("Delete failed: " + code + " " + response);
                    }
                });
    }

    private void updateStatus(int id, String status) {

        try {
            JSONObject json = new JSONObject();

            json.put("status", status);

            request(
                    "PATCH",
                    "foods/" + id + "/",
                    json.toString(),
                    "application/json",
                    (code, response) -> {

                        if (code == 200) {
                            showMessage("Status updated!");
                            loadFoods();
                        } else {
                            showMessage(
                                    "Update failed: " +
                                            code + " " + response
                            );
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Update error");
        }
    }

    private void syncFoodQuantity(int foodId, int detectedQuantity) {
        if (detectedQuantity < 0) {
            showMessage("Invalid detected quantity");
            return;
        }

        try {
            JSONObject json = new JSONObject();
            json.put("quantity", detectedQuantity);

            request(
                    "PATCH",
                    "foods/" + foodId + "/",
                    json.toString(),
                    "application/json",
                    (code, response) -> {
                        if (code == 200) {
                            showMessage("Inventory synced successfully!");
                            loadFoods();
                        } else {
                            showMessage("Inventory sync failed: " + code);
                        }
                    }
            );

        } catch (Exception e) {
            showMessage("Inventory sync error");
        }
    }

    private void showMessage(String message) {
        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
