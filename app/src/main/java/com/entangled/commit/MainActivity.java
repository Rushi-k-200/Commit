package com.entangled.commit;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private LinearLayout commitmentsContainer;
    private TextView tvTotalCount;
    private TextView tvCompletedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        commitmentsContainer =
                findViewById(
                        R.id.commitmentsContainer);

        tvTotalCount =
                findViewById(
                        R.id.tvTotalCount);

        tvCompletedCount =
                findViewById(
                        R.id.tvCompletedCount);

        Button btnNewCommitment =
                findViewById(
                        R.id.btnNewCommitment);

        btnNewCommitment.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            MainActivity.this,
                            NewCommitmentActivity.class);

            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCommitments();
    }

    private void loadCommitments() {

        commitmentsContainer.removeAllViews();

        SharedPreferences prefs =
                getSharedPreferences(
                        "commit_data",
                        MODE_PRIVATE);

        String data =
                prefs.getString(
                        "commitments",
                        "");

        TextView tvSubText =
                findViewById(
                        R.id.tvSubText);

        int completedCount =
                prefs.getInt(
                        "completed_count",
                        0);

        tvCompletedCount.setText(
                String.valueOf(
                        completedCount));

        if (data.isEmpty()) {

            tvTotalCount.setText("0");

            tvSubText.setVisibility(
                    TextView.VISIBLE);

            TextView empty =
                    new TextView(this);

            empty.setText(
                    "No commitments yet");

            empty.setTextSize(16);

            empty.setGravity(
                    Gravity.CENTER);

            empty.setTextAlignment(
                    TextView.TEXT_ALIGNMENT_CENTER);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);

            params.bottomMargin = 48;

            empty.setLayoutParams(
                    params);

            commitmentsContainer.addView(
                    empty);

            return;
        }

        tvSubText.setVisibility(
                TextView.GONE);

        String[] entries =
                data.split("\n###\n");

        ArrayList<Commitment> commitments =
                new ArrayList<>();

        for (String entry : entries) {

            Commitment commitment =
                    Commitment.deserialize(
                            entry);

            if (commitment != null) {

                commitments.add(
                        commitment);
            }
        }

        tvTotalCount.setText(
                String.valueOf(
                        commitments.size()));

        commitments.sort((a, b) ->
                Integer.compare(
                        getPriorityValue(
                                b.priority),
                        getPriorityValue(
                                a.priority)));

        for (Commitment commitment :
                commitments) {

            addCommitmentCard(
                    commitment);
        }
    }

    private int getPriorityValue(
            String priority) {

        if ("Critical".equals(
                priority)) {
            return 3;
        }

        if ("Important".equals(
                priority)) {
            return 2;
        }

        return 1;
    }

    private void addCommitmentCard(
            Commitment commitment) {

        LinearLayout card =
                new LinearLayout(this);

        card.setOrientation(
                LinearLayout.VERTICAL);

        card.setPadding(
                32,
                32,
                32,
                32);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        params.topMargin = 20;
        params.bottomMargin = 24;

        card.setLayoutParams(
                params);

        GradientDrawable bg =
                new GradientDrawable();

        bg.setCornerRadius(
                56);

        if (commitment.priority.equals(
                "Critical")) {

            bg.setColor(
                    Color.parseColor(
                            "#3A2020"));

            bg.setStroke(
                    2,
                    Color.parseColor(
                            "#8B3A3A"));

        } else if (commitment.priority.equals(
                "Important")) {

            bg.setColor(
                    Color.parseColor(
                            "#3A3420"));

            bg.setStroke(
                    2,
                    Color.parseColor(
                            "#B38F3A"));

        } else {

            bg.setColor(
                    Color.parseColor(
                            "#2A2A2A"));

            bg.setStroke(
                    2,
                    Color.parseColor(
                            "#404040"));
        }

        card.setBackground(
                bg);

        TextView priority =
                new TextView(this);

        priority.setText(
                commitment.priority);

        priority.setTextSize(
                14);

        TextView title =
                new TextView(this);

        title.setText(
                commitment.title);

        title.setTextSize(
                22);

        title.setPadding(
                0,
                12,
                0,
                12);

        TextView reason =
                new TextView(this);

        reason.setText(
                "Why: " +
                        commitment.reason);

        Button complete =
                new Button(this);

        complete.setText(
                "Complete");

        complete.setOnClickListener(v -> {

            SharedPreferences prefs =
                    getSharedPreferences(
                            "commit_data",
                            MODE_PRIVATE);

            String data =
                    prefs.getString(
                            "commitments",
                            "");

            StringBuilder updated =
                    new StringBuilder();

            String[] entries =
                    data.split(
                            "\n###\n");

            boolean removed =
                    false;

            for (String entry :
                    entries) {

                Commitment c =
                        Commitment.deserialize(
                                entry);

                if (c == null) {
                    continue;
                }

                if (!removed
                        && c.title.equals(
                        commitment.title)
                        && c.reason.equals(
                        commitment.reason)
                        && c.priority.equals(
                        commitment.priority)) {

                    removed = true;
                    continue;
                }

                if (updated.length() > 0) {

                    updated.append(
                            "\n###\n");
                }

                updated.append(
                        entry);
            }

            int completed =
                    prefs.getInt(
                            "completed_count",
                            0);

            prefs.edit()
                    .putString(
                            "commitments",
                            updated.toString())
                    .putInt(
                            "completed_count",
                            completed + 1)
                    .apply();

            loadCommitments();
        });

        card.addView(priority);
        card.addView(title);
        card.addView(reason);
        card.addView(complete);

        commitmentsContainer.addView(
                card);
    }
}