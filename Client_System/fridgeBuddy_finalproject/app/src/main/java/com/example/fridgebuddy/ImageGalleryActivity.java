
package com.example.fridgebuddy;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ImageGalleryActivity extends Activity {

    private static final String BASE_URL =
            "https://ruabytes.pythonanywhere.com";

    private String authToken;
    private LinearLayout imageContainer;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authToken = getIntent().getStringExtra("auth_token");

        ScrollView scrollView = new ScrollView(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(24), dp(18), dp(24));
        root.setBackgroundColor(Color.rgb(255, 247, 250));

        TextView title = new TextView(this);
        title.setText("♡ FridgeBuddy Photo Gallery ♡");
        title.setTextSize(23);
        title.setTextColor(Color.rgb(175, 78, 121));
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(0, 0, 0, dp(12));
        root.addView(title);

        statusText = new TextView(this);
        statusText.setText("Loading images...");
        statusText.setTextSize(14);
        statusText.setTextColor(Color.DKGRAY);
        statusText.setPadding(0, 0, 0, dp(16));
        root.addView(statusText);

        imageContainer = new LinearLayout(this);
        imageContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(imageContainer);

        scrollView.addView(root);
        setContentView(scrollView);

        if (authToken == null || authToken.isEmpty()) {
            statusText.setText("Please log in first.");
            return;
        }

        loadImages();
    }

    private int dp(int value) {
        return (int) (
                value * getResources().getDisplayMetrics().density
        );
    }

    private void loadImages() {
        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(BASE_URL + "/api/images/");
                connection =
                        (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);
                connection.setRequestProperty(
                        "Authorization",
                        "Token " + authToken
                );
                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                int code = connection.getResponseCode();

                if (code != 200) {
                    throw new Exception("API HTTP " + code);
                }

                ByteArrayOutputStream output =
                        new ByteArrayOutputStream();

                try (InputStream input =
                             connection.getInputStream()) {

                    byte[] buffer = new byte[4096];
                    int count;

                    while ((count = input.read(buffer)) != -1) {
                        output.write(buffer, 0, count);
                    }
                }

                String response = output.toString("UTF-8");
                JSONArray images = new JSONArray(response);

                runOnUiThread(() -> showImages(images));

            } catch (Exception e) {
                runOnUiThread(() ->
                        statusText.setText(
                                "Could not load images: "
                                        + e.getMessage()
                        )
                );

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    private void showImages(JSONArray images) {
        imageContainer.removeAllViews();

        statusText.setText(
                "Loaded " + images.length()
                        + " images from Django REST API"
        );

        if (images.length() == 0) {
            statusText.setText("No images uploaded yet.");
            return;
        }

        for (int i = 0; i < images.length(); i++) {
            JSONObject item = images.optJSONObject(i);

            if (item == null) {
                continue;
            }

            String title = item.optString("title", "Food Image");
            String imageUrl = item.optString("image", "");

            TextView imageTitle = new TextView(this);
            imageTitle.setText(title);
            imageTitle.setTextSize(18);
            imageTitle.setTypeface(null, Typeface.BOLD);
            imageTitle.setTextColor(Color.rgb(150, 70, 105));
            imageTitle.setPadding(
                    dp(8), dp(12), dp(8), dp(8)
            );

            imageContainer.addView(imageTitle);

            ImageView imageView = new ImageView(this);
            imageView.setScaleType(
                    ImageView.ScaleType.FIT_CENTER
            );
            imageView.setBackgroundColor(
                    Color.rgb(250, 226, 237)
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(260)
                    );

            params.bottomMargin = dp(16);

            imageContainer.addView(imageView, params);

            if (!imageUrl.isEmpty()) {
                loadPhoto(imageUrl, imageView);
            }
        }
    }

    private void loadPhoto(
            String imageUrl,
            ImageView imageView
    ) {
        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                connection = (HttpURLConnection)
                        new URL(imageUrl).openConnection();

                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                Bitmap bitmap;

                try (InputStream input =
                             connection.getInputStream()) {
                    bitmap = BitmapFactory.decodeStream(input);
                }

                if (bitmap == null) {
                    throw new Exception("Invalid image data");
                }

                runOnUiThread(() ->
                        imageView.setImageBitmap(bitmap)
                );

            } catch (Exception e) {
                runOnUiThread(() ->
                        imageView.setImageResource(
                                android.R.drawable.ic_menu_report_image
                        )
                );

            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }
}
