package com.example.mda2;

import android.widget.TextView;

import android.os.Bundle;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        TextView offer = findViewById(R.id.tvOffer);
        offer.setText(getString(R.string.offer, TicketPrice.EARLY_PERCENT));

        // Make sure the phone's system bars don't cover the layout.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    view.setPadding(bars.left, bars.top,
                            bars.right, bars.bottom);

                    return insets;
                });

// Main navigation buttons.
        findViewById(R.id.btnFL).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_film_listings.class);
            startActivity(intent);
        });

        findViewById(R.id.btnTPC).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_ticket_calculator.class);
            startActivity(intent);
        });

        findViewById(R.id.btnCI).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_cinema_info.class);
            startActivity(intent);
        });

// Bottom navigation buttons.
        findViewById(R.id.navInfoHome).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_cinema_info.class);
            startActivity(intent);
        });

        findViewById(R.id.navCalculatorHome).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_ticket_calculator.class);
            startActivity(intent);
        });

        findViewById(R.id.navListingsHome).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_film_listings.class);
            startActivity(intent);
        });

        // Open the help page.
        findViewById(R.id.btnNavHelp).setOnClickListener(view -> {
            Intent intent = new Intent(this, HelpActivity.class);
            startActivity(intent);
        });
    }
}