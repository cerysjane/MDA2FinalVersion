package com.example.mda2;

import android.view.View;
import android.widget.Button;
import android.content.SharedPreferences;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_film_details extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_film_details);

        // Open Cinema Info when its bottom button is tapped.
        findViewById(R.id.navCinemaInfo).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_cinema_info.class);
            // Go back to the existing screen if it is already open.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Open Ticket Calculator when its bottom button is tapped.
        findViewById(R.id.navTicketCalculator).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_ticket_calculator.class);
            // Go back to the existing screen if it is already open.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Open Film Listings when its bottom button is tapped.
        findViewById(R.id.navFilmListings).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_film_listings.class);
            // Go back to the existing screen if it is already open.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Keep this screen underneath Help so Back restores it.
        findViewById(R.id.navHelp).setOnClickListener(view ->
                startActivity(new Intent(this, HelpActivity.class)));

        // Keep the layout clear of the status and navigation bars.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Read the film information sent from Film Listings.
        Intent filmIntent = getIntent();
        String title = filmIntent.getStringExtra("filmTitle");
        String description = filmIntent.getStringExtra("filmDescription");

        // Find the labels in the layout and display the film information.
        TextView titleLabel = findViewById(R.id.tvDetailTitle);
        TextView descriptionLabel = findViewById(R.id.tvDetailDescription);
        titleLabel.setText(title);
        descriptionLabel.setText(description);

        // I use the same keys here as the ones in openFilm().
        TextView genre = findViewById(R.id.tvDetailGenre);
        TextView age = findViewById(R.id.tvDetailAge);
        TextView runtime = findViewById(R.id.tvDetailRuntime);
        ImageView poster = findViewById(R.id.ivFilmPoster);
        genre.setText(filmIntent.getStringExtra("filmGenre"));
        age.setText(filmIntent.getStringExtra("filmAge"));
        runtime.setText(filmIntent.getStringExtra("filmRuntime"));
        poster.setImageResource(filmIntent.getIntExtra("filmPoster", 0));
        poster.setContentDescription(title + " poster");

        // The title stays the same even if searching changes the order of the cards.
        SharedPreferences saved = getSharedPreferences("favourites", MODE_PRIVATE);
        Button favourite = findViewById(R.id.btnFavourite);
        //check if film is saved
        if (saved.getBoolean(title, false)) {
            favourite.setText("Removed from Favourites");
        } else {
            favourite.setText("Save to Favourites");

        }
        //save or remove film when button pressed
        favourite.setOnClickListener(view -> {
            if (saved.getBoolean(title, false)){
                saved.edit().putBoolean(title, false).apply();
                favourite.setText("Save to Favourites");
            } else {
                saved.edit().putBoolean(title, true).apply();
                favourite.setText("Remove from Favourites");
            }
        });



        TextView offer = findViewById(R.id.tvFilmOffer);
        offer.setText(getString(R.string.offer, TicketPrice.EARLY_PERCENT));


    }
}
