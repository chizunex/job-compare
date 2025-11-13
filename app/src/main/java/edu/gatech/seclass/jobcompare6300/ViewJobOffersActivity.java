package edu.gatech.seclass.jobcompare6300;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.constraintlayout.widget.Guideline;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ViewJobOffersActivity extends AppCompatActivity {

    public static final String EXTRA_MODE = "extra_mode";
    public static final String MODE_VIEW = "mode_view";
    public static final String MODE_EDIT_SELECTION = "mode_edit_selection";
    public static final String MODE_COMPARE_JOBS = "mode_compare_jobs";
    private int jobToCompareOne;
    private int jobToCompareTwo;

    private AppDatabase db;
    private String currentMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_job_offers);

        ConstraintLayout constraintLayout = findViewById(R.id.view_job_offers_main);
        Button compareButton = findViewById(R.id.compareButton);
        Button backButton = findViewById(R.id.backButton);
        Guideline guideline = findViewById(R.id.guideline);
        compareButton.setEnabled(false);
        compareButton.setAlpha(0.7f);

        currentMode = getIntent().getStringExtra(EXTRA_MODE);
        if (currentMode == null) {
            currentMode = MODE_VIEW;
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.view_job_offers_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView titleTextView = findViewById(R.id.viewJobOffersTitleTextView);
        if (MODE_EDIT_SELECTION.equals(currentMode)) {
            titleTextView.setText("Select Job to Edit");
        } else if (MODE_COMPARE_JOBS.equals(currentMode)) {
            titleTextView.setText("Select Jobs to Compare");
            compareButton.setVisibility(View.VISIBLE);
            updateButtons(constraintLayout, backButton, compareButton, guideline);
        } else if (MODE_VIEW.equals(currentMode)) {
            titleTextView.setText("Viewing All Jobs");
        } else {
            titleTextView.setText("Job Offers");
        }

        db = AppDatabase.getDatabase(getApplicationContext());

        RecyclerView recyclerView = findViewById(R.id.jobOffersRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        new Thread(() -> {
            List<JobOffer> jobOffers = db.jobOfferDao().getAllJobOffers();
            JobOffer currentJob = db.jobOfferDao().getCurrentJob();
            if (MODE_EDIT_SELECTION.equals(currentMode)) {
                jobOffers.removeIf(j -> j.getId() == currentJob.getId());
            } else {
                if (currentJob != null) {
                    jobOffers.removeIf(j -> j.getId() == currentJob.getId());
                    jobOffers.add(0, currentJob);
                }
            }
            runOnUiThread(() -> {
                JobOfferAdapter adapter = new JobOfferAdapter(this, jobOffers, currentMode, ((jobSelectedCount, jobToCompareOne, jobToCompareTwo) -> {
                    if (jobSelectedCount == 2) {
                        this.jobToCompareOne = jobToCompareOne.getId();
                        this.jobToCompareTwo = jobToCompareTwo.getId();
                        compareButton.setAlpha(1.0f);
                        compareButton.setEnabled(true);
                    } else {
                        compareButton.setAlpha(0.7f);
                        compareButton.setEnabled(false);
                    }
                }));
                recyclerView.setAdapter(adapter);
            });
        }).start();

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(ViewJobOffersActivity.this, MainActivity.class);
            startActivity(intent);
        });
        compareButton.setOnClickListener(v -> {
            Intent intent = new Intent(ViewJobOffersActivity.this, CompareJobOffersActivity.class);
            intent.putExtra("jobToCompareOne", jobToCompareOne);
            intent.putExtra("jobToCompareTwo", jobToCompareTwo);
            startActivity(intent);
        });
    }

    private void updateButtons(ConstraintLayout constraintLayout, Button backButton, Button compareButton, Guideline guideline) {
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(constraintLayout);

        constraintSet.clear(backButton.getId(), ConstraintSet.START);
        constraintSet.clear(backButton.getId(), ConstraintSet.END);
        constraintSet.connect(backButton.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 32);
        constraintSet.connect(backButton.getId(), ConstraintSet.END, guideline.getId(), ConstraintSet.START, 8);
        constraintSet.constrainWidth(backButton.getId(), ConstraintSet.MATCH_CONSTRAINT);

        constraintSet.clear(compareButton.getId(), ConstraintSet.START);
        constraintSet.clear(compareButton.getId(), ConstraintSet.END);
        constraintSet.connect(compareButton.getId(), ConstraintSet.START, guideline.getId(), ConstraintSet.END, 8);
        constraintSet.connect(compareButton.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 32);
        constraintSet.constrainWidth(compareButton.getId(), ConstraintSet.MATCH_CONSTRAINT);

        constraintSet.applyTo(constraintLayout);
    }
}
