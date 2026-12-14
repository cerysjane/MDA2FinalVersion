
package com.example.mda2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_film_listings extends AppCompatActivity {

    // Array containing the information for each film.
    private final Film[] films = {
            new Film("The Hunger Games", "Action", "12A", "142 min",
                    "Katniss volunteers in place of her sister and enters an arena with Peeta.",
                    R.drawable.image3, "Now showing"),

            new Film("Catching Fire", "Adventure", "12A", "146 min",
                    "A special edition of the Games forces past winners back into the arena.",
                    R.drawable.image4, "Now showing"),

            new Film("Mockingjay – Part 1", "Drama", "12A", "123 min",
                    "In District 13, Katniss must decide if she will speak for the rebellion.",
                    R.drawable.image5, "Now showing"),

            new Film("The Ballad of Songbirds and Snakes", "Drama", "12A", "157 min",
                    "A young Snow mentors Lucy Gray, a singer from District 12.",
                    R.drawable.image2, "Next week"),

            new Film("Sunrise on the Reaping", "Action", "12A", "158 min",
                    "Haymitch faces the second Quarter Quell, with twice as many tributes.",
                    R.drawable.image1, "Next week")
    };

    // Variables used to display the films.
    private LinearLayout filmCards;
    private boolean favouritesOnly = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_film_listings);

        // Stops the layout overlapping the phone's system bars.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    view.setPadding(bars.left, bars.top,
                            bars.right, bars.bottom);

                    return insets;
                });

        // Find the layout where the film cards will be displayed.
        filmCards = findViewById(R.id.filmCards);

        // Restore the favourites view if the activity is recreated.
        if (savedInstanceState != null) {
            favouritesOnly = savedInstanceState.getBoolean("savedOnly");
        }

        // Display all films when this button is clicked.
        findViewById(R.id.btnClearSearch).setOnClickListener(view -> {
            favouritesOnly = false;
            displayFilms();
        });

        // Only display films that have been saved to favourites.
        findViewById(R.id.btnFavourites).setOnClickListener(view -> {
            favouritesOnly = true;
            displayFilms();
        });

        // Open the cinema information page.
        findViewById(R.id.navCinemaInfo).setOnClickListener(view ->
                openPage(activity_cinema_info.class));

        // Open the ticket calculator page.
        findViewById(R.id.navTicketCalculator).setOnClickListener(view ->
                openPage(activity_ticket_calculator.class));

        // Disable this button as the user is already on film listings.
        findViewById(R.id.navFilmListings).setEnabled(false);

        // Open the help page.
        findViewById(R.id.navHelp).setOnClickListener(view ->
                startActivity(new Intent(this, HelpActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh the films in case a favourite has been changed.
        displayFilms();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);

        // Remember whether the user is viewing their favourites.
        state.putBoolean("savedOnly", favouritesOnly);
    }

    // Creates a card for each film using the film card XML.
    private void addFilmCard(LinearLayout container, Film film) {

        View card = getLayoutInflater().inflate(
                R.layout.item_film_card, container, false);

        // Find the views inside the film card.
        ImageView poster = card.findViewById(R.id.ivPoster);
        TextView title = card.findViewById(R.id.tvFilmTitle);
        TextView genre = card.findViewById(R.id.tvFilmGenre);
        TextView age = card.findViewById(R.id.tvFilmAge);
        TextView runtime = card.findViewById(R.id.tvFilmRuntime);
        TextView programme = card.findViewById(R.id.tvProgramme);

        // Display the information for the film.
        poster.setImageResource(film.posterId);
        poster.setContentDescription(film.title + " poster");

        title.setText(film.title);
        genre.setText(film.genre);
        age.setText(film.age);
        runtime.setText(film.runtime);
        programme.setText(film.programme);

        // Show a saved label if the film is in favourites.
        if (isSaved(film)) {
            programme.setText(film.programme + "  ★ Saved");
        }

        // Open the film details when the card is clicked.
        card.setOnClickListener(view -> openFilm(film));

        // Add the card to the film listings layout.
        container.addView(card);
    }

    // Check if the film has been saved to favourites.
    private boolean isSaved(Film film) {

        return getSharedPreferences("favourites", MODE_PRIVATE)
                .getBoolean(film.title, false);
    }

    // Display the films on the page.
    private void displayFilms() {

        // Remove the old cards to stop duplicates appearing.
        filmCards.removeAllViews();

        // Loop through each film in the array.
        for (Film film : films) {

            if (favouritesOnly) {

                // Only add the card if the film has been saved.
                if (isSaved(film)) {
                    addFilmCard(filmCards, film);
                }

            } else {

                // Display all films.
                addFilmCard(filmCards, film);
            }
        }

        // Show a message if there are no saved films.
        if (filmCards.getChildCount() == 0) {

            TextView message = new TextView(this);

            message.setText("No favourites yet. Save a film from its details page.");
            message.setTextColor(getColor(android.R.color.white));
            message.setTextSize(17);

            filmCards.addView(message);
        }
    }

    // Send the selected film's information to the details page.
    private void openFilm(Film film) {

        Intent intent = new Intent(this, activity_film_details.class);

        intent.putExtra("filmTitle", film.title);
        intent.putExtra("filmGenre", film.genre);
        intent.putExtra("filmAge", film.age);
        intent.putExtra("filmRuntime", film.runtime);
        intent.putExtra("filmDescription", film.description);
        intent.putExtra("filmPoster", film.posterId);

        startActivity(intent);
    }

    // Open another page using the bottom navigation.
    private void openPage(Class<?> page) {

        Intent intent = new Intent(this, page);

        // Prevent multiple copies of the same page building up.
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        startActivity(intent);
    }

    // Class used to store the information for each film.
    private static class Film {

        final String title;
        final String genre;
        final String age;
        final String runtime;
        final String description;
        final int posterId;
        final String programme;

        // Constructor used to create each film.
        Film(String title, String genre, String age,
             String runtime, String description,
             int posterId, String programme) {

            this.title = title;
            this.genre = genre;
            this.age = age;
            this.runtime = runtime;
            this.description = description;
            this.posterId = posterId;
            this.programme = programme;
        }
    }
}
