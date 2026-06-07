package com.entangled.commit;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;

import androidx.appcompat.app.AppCompatActivity;

public class NewCommitmentActivity
        extends AppCompatActivity {

    private EditText etCommitment;
    private EditText etReason;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(
                R.layout.activity_new_commitment);

        etCommitment =
                findViewById(R.id.etCommitment);

        etReason =
                findViewById(R.id.etReason);

        RadioButton rbCritical =
                findViewById(R.id.rbCritical);

        RadioButton rbImportant =
                findViewById(R.id.rbImportant);

        Button btnCommit =
                findViewById(R.id.btnCommit);

        btnCommit.setOnClickListener(v -> {

            String title =
                    etCommitment.getText()
                            .toString()
                            .trim();

            String reason =
                    etReason.getText()
                            .toString()
                            .trim();

            String priority = "Normal";

            if (rbCritical.isChecked()) {
                priority = "Critical";
            } else if (rbImportant.isChecked()) {
                priority = "Important";
            }

            Commitment commitment =
                    new Commitment(
                            title,
                            reason,
                            priority);

            SharedPreferences prefs =
                    getSharedPreferences(
                            "commit_data",
                            MODE_PRIVATE);

            String existing =
                    prefs.getString(
                            "commitments",
                            "");

            String updated;

            if (existing.isEmpty()) {
                updated =
                        commitment.serialize();
            } else {
                updated =
                        existing
                                + "\n###\n"
                                + commitment.serialize();
            }

            prefs.edit()
                    .putString(
                            "commitments",
                            updated)
                    .apply();

            finish();
        });
    }
}