package com.example.mda2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.CheckBox;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class activity_ticket_calculator extends AppCompatActivity {

    private CheckBox earlyBird;
    private String film;
    private String time;
    // Keep the amounts in pence so the summary uses the exact figures on screen.
    private int subtotal;
    private int saving;
    private int adultCount;
    private int studentCount;
    private int seniorCount;
    private int childCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ticket_calculator);

        // Open Cinema Info when its bottom button is tapped.
        findViewById(R.id.navCinemaInfo).setOnClickListener(view -> {
            Intent intent = new Intent(this, activity_cinema_info.class);
            // Go back to the existing screen if it is already open.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        // Stay on this screen when its own tab is selected.
        findViewById(R.id.navTicketCalculator).setEnabled(false);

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

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // A film fixes the time. From Home the user can compare both prices.
        film = getIntent().getStringExtra("filmTitle");
        time = getIntent().getStringExtra("time");
        earlyBird = findViewById(R.id.cbEarlyBird);
        earlyBird.setText("Early Bird (2–5 pm) • " + TicketPrice.EARLY_PERCENT + "% off");
        earlyBird.setSaveEnabled(false);
        if (film != null) {
            TextView selection = findViewById(R.id.tvSelection);
            selection.setText(film + "\n" + time);
            earlyBird.setChecked(getIntent().getBooleanExtra("early", false));
            earlyBird.setEnabled(false);
        } else {
            film = "General cinema visit";
            time = null;
        }

        // Bring back the quantities when the phone rotates.
        if (savedInstanceState != null) {
            adultCount = savedInstanceState.getInt("adults");
            studentCount = savedInstanceState.getInt("students");
            seniorCount = savedInstanceState.getInt("seniors");
            childCount = savedInstanceState.getInt("children");
            earlyBird.setChecked(savedInstanceState.getBoolean("early"));
        }
        updateCounts();
        if (savedInstanceState != null && savedInstanceState.getBoolean("calculated")) {
            calculatePrice();
        }
        earlyBird.setOnCheckedChangeListener((button, checked) -> updateCounts());
        // Reset the tickets but keep the screening chosen on the film page.
        findViewById(R.id.btnReset).setOnClickListener(view -> {
            adultCount = 0;
            studentCount = 0;
            seniorCount = 0;
            childCount = 0;
            if (time == null) {
                earlyBird.setChecked(false);
            }
            updateCounts();
        });
        findViewById(R.id.btnEstimate).setOnClickListener(view -> reviewEstimate());

        // The minus buttons check for zero so quantities cannot go negative.
        findViewById(R.id.btnAdultPlus).setOnClickListener(view -> {
            adultCount++;
            updateCounts();
        });

        findViewById(R.id.btnAdultMinus).setOnClickListener(view -> {
            if (adultCount > 0) {
                adultCount--;
            }
            updateCounts();
        });

        findViewById(R.id.btnStudentPlus).setOnClickListener(view -> {
            studentCount++;
            updateCounts();
        });

        findViewById(R.id.btnStudentMinus).setOnClickListener(view -> {
            if (studentCount > 0) {
                studentCount--;
            }
            updateCounts();
        });

        findViewById(R.id.btnSeniorPlus).setOnClickListener(view -> {
            seniorCount++;
            updateCounts();
        });

        findViewById(R.id.btnSeniorMinus).setOnClickListener(view -> {
            if (seniorCount > 0) {
                seniorCount--;
            }
            updateCounts();
        });

        findViewById(R.id.btnChildPlus).setOnClickListener(view -> {
            childCount++;
            updateCounts();
        });

        findViewById(R.id.btnChildMinus).setOnClickListener(view -> {
            if (childCount > 0) {
                childCount--;
            }
            updateCounts();
        });

        findViewById(R.id.btnCalculateTotal)
                .setOnClickListener(view -> calculatePrice());
    } // End of onCreate()

    private void updateCounts() {
        TextView adultLabel = findViewById(R.id.tvAdultCount);
        TextView studentLabel = findViewById(R.id.tvStudentCount);
        TextView seniorLabel = findViewById(R.id.tvSeniorCount);
        TextView childLabel = findViewById(R.id.tvChildCount);

        adultLabel.setText(String.valueOf(adultCount));
        studentLabel.setText(String.valueOf(studentCount));
        seniorLabel.setText(String.valueOf(seniorCount));
        childLabel.setText(String.valueOf(childCount));

        // If the ticket numbers change the previous total is no longer valid.
        subtotal = 0;
        saving = 0;
        findViewById(R.id.btnEstimate).setEnabled(false);
        findViewById(R.id.tvDiscountNote).setVisibility(View.GONE);
        TextView subtotalLabel = findViewById(R.id.tvSubtotal);
        TextView total = findViewById(R.id.tvFinalTotal);
        subtotalLabel.setText("Subtotal: —");
        total.setText("Total: —");
    }

    private void calculatePrice() {
        subtotal = TicketPrice.subtotal(adultCount, studentCount, seniorCount, childCount);
        if (subtotal == 0) {
            Toast.makeText(this, "Add at least one ticket", Toast.LENGTH_SHORT).show();
            return;
        }

        saving = TicketPrice.discount(subtotal, earlyBird.isChecked());
        TextView subtotalLabel = findViewById(R.id.tvSubtotal);
        TextView totalLabel = findViewById(R.id.tvFinalTotal);
        TextView note = findViewById(R.id.tvDiscountNote);
        subtotalLabel.setText("Subtotal: " + TicketPrice.money(subtotal));
        totalLabel.setText("Total: " + TicketPrice.money(subtotal - saving));
        note.setText("Early Bird saving: " + TicketPrice.money(saving));
        note.setVisibility(saving > 0 ? View.VISIBLE : View.GONE);
        findViewById(R.id.btnEstimate).setEnabled(true);
    }

    private void reviewEstimate() {
        // From Home the user can estimate a price without picking a film time.
        String screening = time;
        if (screening == null) {
            screening = "Standard price";
            if (earlyBird.isChecked()) {
                screening = "Early Bird";
            }
        }

        Intent intent = new Intent(this, Summary.class);
        intent.putExtra("filmTitle", film);
        intent.putExtra("time", screening);
        intent.putExtra("adults", adultCount);
        intent.putExtra("students", studentCount);
        intent.putExtra("seniors", seniorCount);
        intent.putExtra("children", childCount);
        intent.putExtra("subtotal", subtotal);
        intent.putExtra("saving", saving);
        startActivity(intent);
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("adults", adultCount);
        state.putInt("students", studentCount);
        state.putInt("seniors", seniorCount);
        state.putInt("children", childCount);
        state.putBoolean("early", earlyBird.isChecked());
        state.putBoolean("calculated", subtotal > 0);
    }
}
