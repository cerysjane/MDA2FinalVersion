
package com.example.mda2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_ticket_calculator extends AppCompatActivity {

    private CheckBox earlyBird;

    // Variables used to store the number of tickets.
    private int adultCount = 0;
    private int studentCount = 0;
    private int seniorCount = 0;
    private int childCount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ticket_calculator);

        // Keep the layout clear of the phone's system bars.
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (view, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    view.setPadding(systemBars.left, systemBars.top,
                            systemBars.right, systemBars.bottom);

                    return insets;
                });

        // Open the cinema information page.
        findViewById(R.id.navCinemaInfo).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_cinema_info.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Disable the calculator navigation button.
        findViewById(R.id.navTicketCalculator).setEnabled(false);

        // Open the film listings page.
        findViewById(R.id.navFilmListings).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_film_listings.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Open the help page.
        findViewById(R.id.navHelp).setOnClickListener(view ->
                startActivity(new Intent(this, HelpActivity.class)));

        // Find the Early Bird checkbox.
        earlyBird = findViewById(R.id.cbEarlyBird);

        earlyBird.setText("Early Bird (2–5 pm) • "
                + TicketPrice.EARLY_PERCENT + "% off");

        // Restore the ticket quantities if the phone rotates.
        if (savedInstanceState != null) {

            adultCount = savedInstanceState.getInt("adults");
            studentCount = savedInstanceState.getInt("students");
            seniorCount = savedInstanceState.getInt("seniors");
            childCount = savedInstanceState.getInt("children");

            earlyBird.setChecked(savedInstanceState.getBoolean("early"));
        }

        // Add an adult ticket.
        findViewById(R.id.btnAdultPlus).setOnClickListener(view -> {
            adultCount++;
            updateCounts();
        });

        // Remove an adult ticket if the quantity is above zero.
        findViewById(R.id.btnAdultMinus).setOnClickListener(view -> {
            if (adultCount > 0) {
                adultCount--;
            }
            updateCounts();
        });

        // Add a student ticket.
        findViewById(R.id.btnStudentPlus).setOnClickListener(view -> {
            studentCount++;
            updateCounts();
        });

        // Remove a student ticket.
        findViewById(R.id.btnStudentMinus).setOnClickListener(view -> {
            if (studentCount > 0) {
                studentCount--;
            }
            updateCounts();
        });

        // Add a senior ticket.
        findViewById(R.id.btnSeniorPlus).setOnClickListener(view -> {
            seniorCount++;
            updateCounts();
        });

        // Remove a senior ticket.
        findViewById(R.id.btnSeniorMinus).setOnClickListener(view -> {
            if (seniorCount > 0) {
                seniorCount--;
            }
            updateCounts();
        });

        // Add a child ticket.
        findViewById(R.id.btnChildPlus).setOnClickListener(view -> {
            childCount++;
            updateCounts();
        });

        // Remove a child ticket.
        findViewById(R.id.btnChildMinus).setOnClickListener(view -> {
            if (childCount > 0) {
                childCount--;
            }
            updateCounts();
        });

        // Reset all ticket quantities and the discount.
        findViewById(R.id.btnReset).setOnClickListener(view -> {

            adultCount = 0;
            studentCount = 0;
            seniorCount = 0;
            childCount = 0;

            earlyBird.setChecked(false);

            updateCounts();
        });

        // Calculate the price and open the estimate page.
        findViewById(R.id.btnEstimate).setOnClickListener(view ->
                reviewEstimate());

        updateCounts();
    }

    // Update the ticket quantities shown on the screen.
    private void updateCounts() {

        TextView adultLabel = findViewById(R.id.tvAdultCount);
        TextView studentLabel = findViewById(R.id.tvStudentCount);
        TextView seniorLabel = findViewById(R.id.tvSeniorCount);
        TextView childLabel = findViewById(R.id.tvChildCount);

        adultLabel.setText(String.valueOf(adultCount));
        studentLabel.setText(String.valueOf(studentCount));
        seniorLabel.setText(String.valueOf(seniorCount));
        childLabel.setText(String.valueOf(childCount));
    }

    // Calculate the ticket prices and send them to the summary page.
    private void reviewEstimate() {

        // Check that the user has selected at least one ticket.
        if (adultCount + studentCount + seniorCount + childCount == 0) {

            Toast.makeText(this, "Add at least one ticket",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Calculate the total price before the discount.
        int subtotal = TicketPrice.subtotal(
                adultCount, studentCount, seniorCount, childCount);

        // Calculate the saving if Early Bird is selected.
        int saving = TicketPrice.discount(
                subtotal, earlyBird.isChecked());

        // Store which price option the user selected.
        String screening = "Standard price";

        if (earlyBird.isChecked()) {
            screening = "Early Bird";
        }
        // Apply a 40% family discount for exactly 2 adults and 2 children.
        if (adultCount == 2 && childCount == 2
                && studentCount == 0 && seniorCount == 0) {

            saving = subtotal * 40 / 100;
            screening = "Family Discount";
        }

        // Apply a student discount if Early Bird is not selected.
        if (studentCount > 0 && !earlyBird.isChecked()) {
            saving = studentCount * 800 * 10 / 100;
            screening = "Student Discount";
        }

        // Send the ticket information to the summary page.
        Intent intent = new Intent(this, Summary.class);

        intent.putExtra("filmTitle", "General cinema visit");
        intent.putExtra("time", screening);

        intent.putExtra("adults", adultCount);
        intent.putExtra("students", studentCount);
        intent.putExtra("seniors", seniorCount);
        intent.putExtra("children", childCount);

        intent.putExtra("subtotal", subtotal);
        intent.putExtra("saving", saving);

        startActivity(intent);
    }

    // Save the ticket quantities if the phone rotates.
    @Override
    protected void onSaveInstanceState(Bundle state) {

        super.onSaveInstanceState(state);

        state.putInt("adults", adultCount);
        state.putInt("students", studentCount);
        state.putInt("seniors", seniorCount);
        state.putInt("children", childCount);

        state.putBoolean("early", earlyBird.isChecked());
    }
}
