package com.example.mda2;

import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.RatingBar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_cinema_info extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cinema_info);

        // Stop the system bars overlapping the layout.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {
                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    view.setPadding(bars.left, bars.top,
                            bars.right, bars.bottom);

                    return insets;
                });

        // Find the feedback inputs.
        EditText feedback = findViewById(R.id.etFeedback);
        RatingBar stars = findViewById(R.id.ratingBar);

        // Load previously saved feedback.
        SharedPreferences reviews = getSharedPreferences(
                "feedback", MODE_PRIVATE);

        feedback.setText(reviews.getString("comment", ""));
        stars.setRating(reviews.getFloat("stars", 0));

        // Clear the saved feedback.
        findViewById(R.id.btnClearFeedback).setOnClickListener(view -> {

            reviews.edit().clear().apply();

            feedback.setText("");
            feedback.setError(null);
            stars.setRating(0);

            showPopup("Feedback cleared",
                    "The saved review has been removed.");
        });

        // Check and save the user's feedback.
        findViewById(R.id.btnSubmitFeedback).setOnClickListener(view -> {

            String comment = feedback.getText().toString().trim();

            if (comment.isEmpty()) {
                feedback.setError("Enter a comment first");

            } else if (stars.getRating() == 0) {
                showPopup("Choose a rating",
                        "Select between one and five stars.");

            } else {
                reviews.edit()
                        .putString("comment", comment)
                        .putFloat("stars", stars.getRating())
                        .apply();

                showPopup("Feedback saved",
                        "Saved on this device only. Nothing was sent.");
            }
        });

        // Get the information from the XML layout.
        TextView contactDetails = findViewById(R.id.panelContactLocation);
        TextView facilities = findViewById(R.id.panelFacilities);
        TextView policies = findViewById(R.id.panelPolicies);

        // Display contact details.
        findViewById(R.id.btnContactLocation).setOnClickListener(view -> {
            showPopup("Contact Details & Location",
                    contactDetails.getText());
        });

        // Display facilities and accessibility information.
        findViewById(R.id.btnFacilities).setOnClickListener(view -> {
            showPopup("Facilities & Accessibility",
                    facilities.getText());
        });

        // Display cinema terms and policies.
        findViewById(R.id.btnPolicies).setOnClickListener(view -> {
            showPopup("Cinema Terms & Policies",
                    policies.getText());
        });

        // Open the help page.
        findViewById(R.id.navHelp).setOnClickListener(view -> {
            Intent intent = new Intent(this, HelpActivity.class);
            startActivity(intent);
        });

        // Disable the current page button.
        findViewById(R.id.navCinemaInfo).setEnabled(false);

        // Open the ticket calculator page.
        findViewById(R.id.navTicketCalculator).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_ticket_calculator.class);
            startActivity(intent);
        });

        // Open the film listings page.
        findViewById(R.id.navFilmListings).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_film_listings.class);
            startActivity(intent);
        });
    }

    // Reusable method to display pop-up messages.
    private void showPopup(String title, CharSequence message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}