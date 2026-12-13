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
        findViewById(R.id.btnFL).setOnClickListener(view ->
                openPage(activity_film_listings.class));

        findViewById(R.id.btnTPC).setOnClickListener(view ->
                openPage(activity_ticket_calculator.class));

        findViewById(R.id.btnCI).setOnClickListener(view ->
                openPage(activity_cinema_info.class));

        // Bottom navigation buttons.
        findViewById(R.id.navInfoHome).setOnClickListener(view ->
                openPage(activity_cinema_info.class));

        findViewById(R.id.navCalculatorHome).setOnClickListener(view ->
                openPage(activity_ticket_calculator.class));

        findViewById(R.id.navListingsHome).setOnClickListener(view ->
                openPage(activity_film_listings.class));

        // Open the same Help screen from every navigation bar.
        findViewById(R.id.btnNavHelp).setOnClickListener(view ->
                showHelp());
    }

    // This method opens the page selected by the user.
    private void openPage(Class<?> page) {

        Intent intent = new Intent(this, page);

        // Avoid opening unnecessary copies of the same page.
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);
    }

    // Display information about how to use the app.
    private void showHelp() {
        startActivity(new Intent(this, HelpActivity.class));
    }

}
