package com.entangled.commit;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class IntroActivity extends AppCompatActivity {

    private TextView tvTitle;
    private TextView tvDescription;
    private Button btnNext;

    private int page = 0;

    private final String[] titles = {
            "Welcome",
            "Create",
            "Prioritize",
            "Complete",
            "Start"
    };

    private final String[] descriptions = {
            "Turn intentions into commitments.",
            "Create meaningful commitments.",
            "Critical, Important or Normal.",
            "Complete commitments and move forward.",
            "Ready to begin?"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
                getSharedPreferences(
                        "commit_data",
                        MODE_PRIVATE);

        if (prefs.getBoolean(
                "intro_seen",
                false)) {

            startActivity(
                    new Intent(
                            IntroActivity.this,
                            MainActivity.class));

            finish();

            return;
        }

        setContentView(
                R.layout.activity_intro);

        tvTitle =
                findViewById(
                        R.id.tvIntroTitle);

        tvDescription =
                findViewById(
                        R.id.tvIntroDescription);

        btnNext =
                findViewById(
                        R.id.btnNext);

        updatePage();

        btnNext.setOnClickListener(v -> {

            page++;

            if (page >= titles.length) {

                prefs.edit()
                        .putBoolean(
                                "intro_seen",
                                true)
                        .apply();

                startActivity(
                        new Intent(
                                IntroActivity.this,
                                MainActivity.class));

                finish();

                return;
            }

            updatePage();
        });
    }

    private void updatePage() {

        tvTitle.setText(
                titles[page]);

        tvDescription.setText(
                descriptions[page]);

        if (page == titles.length - 1) {

            btnNext.setText(
                    "Get Started");

        } else {

            btnNext.setText(
                    "Next");
        }
    }
}