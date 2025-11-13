package edu.gatech.seclass.jobcompare6300;

import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CompareJobOffersActivity extends AppCompatActivity {
    public static final String EXTRA_JOB_ONE_ID = "jobToCompareOne";
    public static final String EXTRA_JOB_TWO_ID = "jobToCompareTwo";

    private JobOffer jobToCompareOne;
    private JobOffer jobToCompareTwo;

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compare_job_offers);

        db = AppDatabase.getDatabase(getApplicationContext());
        int jobToCompareOneId = getIntent().getIntExtra(EXTRA_JOB_ONE_ID, -1);
        int jobToCompareTwoId = getIntent().getIntExtra(EXTRA_JOB_TWO_ID, -1);

        new Thread(() -> {
            jobToCompareOne = db.jobOfferDao().getJobOfferById(jobToCompareOneId);
            jobToCompareTwo = db.jobOfferDao().getJobOfferById(jobToCompareTwoId);
            if (jobToCompareOne == null || jobToCompareTwo == null) {
                finish();
                return;
            }

            jobToCompareOne.setYearlySalary((jobToCompareOne.getYearlySalary() * 100) / jobToCompareOne.getCostOfLiving());
            jobToCompareOne.setYearlyBonus((jobToCompareOne.getYearlyBonus() * 100) / jobToCompareOne.getCostOfLiving());

            jobToCompareTwo.setYearlySalary((jobToCompareTwo.getYearlySalary() * 100) / jobToCompareTwo.getCostOfLiving());
            jobToCompareTwo.setYearlyBonus((jobToCompareTwo.getYearlyBonus() * 100) / jobToCompareTwo.getCostOfLiving());

            JobOffer betterJob;
            JobOffer worseJob;

            if (jobToCompareOne.getJobScore() >= jobToCompareTwo.getJobScore()) {
                betterJob = jobToCompareOne;
                worseJob = jobToCompareTwo;
            } else {
                betterJob = jobToCompareTwo;
                worseJob = jobToCompareOne;
            }

            runOnUiThread(() -> {
                displayJob(R.id.betterJobLayout, betterJob, "Better Job");
                displayJob(R.id.worseJobLayout, worseJob, "Worse Job");
            });
        }).start();

        Button backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(CompareJobOffersActivity.this, MainActivity.class);
            startActivity(intent);
        });
        Button compareAgainButton = findViewById(R.id.compareMoreJobsButton);
        compareAgainButton.setOnClickListener(v -> {
            Intent intent = new Intent(CompareJobOffersActivity.this, ViewJobOffersActivity.class);
            intent.putExtra(ViewJobOffersActivity.EXTRA_MODE, ViewJobOffersActivity.MODE_COMPARE_JOBS);
            startActivity(intent);
        });
    }

    private void displayJob(int layoutId, JobOffer job, String label) {
        LinearLayout layout = findViewById(layoutId);
        layout.removeAllViews();

        addText(layout, label);
        addText(layout, "Title: " + job.getTitle());
        addText(layout, "Company: " + job.getCompany());
        addText(layout, "Location: " + job.getCity() + ", " + job.getState());
        addText(layout, String.format("Yearly Salary(Adjusted for COL): $%.2f", job.getYearlySalary()));
        addText(layout, String.format("Yearly Bonus(Adjusted for COL): $%.2f", job.getYearlyBonus()));
        addText(layout, "401k Match: " + job.getMatch401k() + "%");
        addText(layout, String.format("Internet Stipend: $%.2f", job.getInternetStipend()));
        addText(layout, String.format("Accident Insurance: $%.2f", job.getAccidentInsurance()));
        addText(layout, String.format("Tuition Reimbursement: $%.2f", job.getTuitionReimbursement()));
        addText(layout, String.format("Job Score: %.2f", job.getJobScore()));
    }

    private void addText(LinearLayout layout, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(16);
        layout.addView(tv);
    }
}
