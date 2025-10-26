package com.example.healthtracker;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class AboutAppActivity extends BaseActivity {

    private EditText feedbackEditText;
    private SeekBar ratingSeekBar;
    private TextView averageRatingText, selectedRatingText;
    private Button submitFeedbackButton, submitRatingButton;
    private ArrayList<Integer> ratings = new ArrayList<>();
    private int currentRating = 3; // Default rating (center of SeekBar)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.about_app_activity);

        feedbackEditText = findViewById(R.id.feedbackEditText);
        ratingSeekBar = findViewById(R.id.ratingSeekBar);
        selectedRatingText = findViewById(R.id.selectedRatingText);
        submitFeedbackButton = findViewById(R.id.submitFeedbackButton);
        submitRatingButton = findViewById(R.id.submitRatingButton);

        // Initialize SeekBar listener
        ratingSeekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentRating = progress + 1; // Convert 0-4 range to 1-5
                selectedRatingText.setText("Selected Rating: " + currentRating);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        // Handle button clicks
        submitFeedbackButton.setOnClickListener(v -> submitFeedback());
        submitRatingButton.setOnClickListener(v -> submitRating());
    }

    private void submitFeedback() {
        String feedback = feedbackEditText.getText().toString().trim();

        if (feedback.isEmpty()) {
            Toast.makeText(this, "Please enter feedback", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Feedback submitted! Thank you!", Toast.LENGTH_SHORT).show();
        feedbackEditText.setText(""); // Clear feedback box
    }

    private void submitRating() {
        ratings.add(currentRating);

        Toast.makeText(this, "Rating submitted! Thank you!", Toast.LENGTH_SHORT).show();
    }

}