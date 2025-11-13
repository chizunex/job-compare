package edu.gatech.seclass.jobcompare6300;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.ConstraintSet;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddJobOfferActivity extends AppCompatActivity {

    private TextInputEditText titleEditText;
    private TextInputEditText companyEditText;
    private TextInputEditText cityEditText;
    private TextInputEditText stateEditText;
    private TextInputEditText costOfLivingEditText;
    private TextInputEditText yearlySalaryEditText;
    private TextInputEditText yearlyBonusEditText;
    private TextInputEditText match401kEditText;
    private TextInputEditText internetStipendEditText;
    private TextInputEditText accidentInsuranceEditText;
    private TextInputEditText tuitionReimbursementEditText;
    private boolean isCurrentJob = false;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_job_offer);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.add_job_offer_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        isCurrentJob = getIntent().getBooleanExtra("isCurrentJob", false);
        db = AppDatabase.getDatabase(getApplicationContext());
        ConstraintLayout constraintLayout = findViewById(R.id.add_job_offer_main);
        Button saveButton = findViewById(R.id.saveButton);
        Button cancelButton = findViewById(R.id.cancelButton);
        Button enterAnotherJobButton = findViewById(R.id.enterAnotherJobButton);
        enterAnotherJobButton.setEnabled(false);

        if (isCurrentJob) {
            TextView addJobOfferTextView = findViewById(R.id.addJobOfferTitleTextView);
            new Thread(() -> {
                JobOffer currentJob = db.jobOfferDao().getCurrentJob();
                runOnUiThread(() -> {
                    if (currentJob == null) {
                        addJobOfferTextView.setText("Enter Current Job Details");
                    } else {
                        addJobOfferTextView.setText("Edit Current Job Details");
                    }
                });
            }).start();
        } else {
            enterAnotherJobButton.setVisibility(View.VISIBLE);
            enterAnotherJobButton.setAlpha(0.7f);
            updateButtons(constraintLayout, cancelButton, enterAnotherJobButton, saveButton);
        }

        titleEditText = findViewById(R.id.titleEditText);
        companyEditText = findViewById(R.id.companyEditText);
        cityEditText = findViewById(R.id.cityEditText);
        stateEditText = findViewById(R.id.stateEditText);
        costOfLivingEditText = findViewById(R.id.costOfLivingEditText);
        yearlySalaryEditText = findViewById(R.id.yearlySalaryEditText);
        yearlyBonusEditText = findViewById(R.id.yearlyBonusEditText);
        match401kEditText = findViewById(R.id.match401kEditText);
        internetStipendEditText = findViewById(R.id.internetStipendEditText);
        accidentInsuranceEditText = findViewById(R.id.accidentInsuranceEditText);
        tuitionReimbursementEditText = findViewById(R.id.tuitionReimbursementEditText);

        TextInputLayout costOfLivingInputLayout = findViewById(R.id.costOfLivingInputLayout);
        costOfLivingInputLayout.setEndIconOnClickListener(v -> {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.expatistan.com/cost-of-living/index"));
            startActivity(browserIntent);
        });

        saveButton.setOnClickListener(v -> saveJobOffer());
        cancelButton.setOnClickListener(v -> {
            Intent intent = new Intent(AddJobOfferActivity.this, MainActivity.class);
            startActivity(intent);
        });
    }

    private void saveJobOffer() {
        if (TextUtils.isEmpty(titleEditText.getText()) ||
                TextUtils.isEmpty(companyEditText.getText()) ||
                TextUtils.isEmpty(cityEditText.getText()) ||
                TextUtils.isEmpty(stateEditText.getText()) ||
                TextUtils.isEmpty(costOfLivingEditText.getText()) ||
                TextUtils.isEmpty(yearlySalaryEditText.getText()) ||
                TextUtils.isEmpty(yearlyBonusEditText.getText()) ||
                TextUtils.isEmpty(match401kEditText.getText()) ||
                TextUtils.isEmpty(internetStipendEditText.getText()) ||
                TextUtils.isEmpty(accidentInsuranceEditText.getText()) ||
                TextUtils.isEmpty(tuitionReimbursementEditText.getText())) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        JobOffer jobOffer = new JobOffer();
        jobOffer.setTitle(titleEditText.getText().toString().trim());
        jobOffer.setCompany(companyEditText.getText().toString().trim());
        jobOffer.setCity(cityEditText.getText().toString().trim());
        jobOffer.setState(stateEditText.getText().toString().trim());
        jobOffer.setIsCurrentJob(isCurrentJob);

        try {
            int costOfLiving = Integer.parseInt(costOfLivingEditText.getText().toString());
            double yearlySalary = Double.parseDouble(yearlySalaryEditText.getText().toString());
            double yearlyBonus = Double.parseDouble(yearlyBonusEditText.getText().toString());
            int match401kPercent = Integer.parseInt(match401kEditText.getText().toString());
            double internetStipend = Double.parseDouble(internetStipendEditText.getText().toString());
            double accidentInsurance = Double.parseDouble(accidentInsuranceEditText.getText().toString());
            double tuitionReimbursement = Double.parseDouble(tuitionReimbursementEditText.getText().toString());

            if (yearlySalary < 1) {
                Toast.makeText(this, "Yearly Salary cannot be less than 1", Toast.LENGTH_SHORT).show();
                return;
            }

            if (costOfLiving < 1) {
                Toast.makeText(this, "Cost of Living cannot be less than 1", Toast.LENGTH_SHORT).show();
                return;
            }

            if (costOfLiving > 229) {
                Toast.makeText(this, "Cost of Living cannot be greater than the maximum", Toast.LENGTH_SHORT).show();
                return;
            }

            if (match401kPercent < 0 || match401kPercent > 6) {
                Toast.makeText(this, "401K Match Percentage must be between 0 and 6", Toast.LENGTH_SHORT).show();
                return;
            }

            if (internetStipend < 0 || internetStipend > 360) {
                Toast.makeText(this, "Internet Stipend must be between $0 and $360", Toast.LENGTH_SHORT).show();
                return;
            }

            if (accidentInsurance < 0 || accidentInsurance > 50000) {
                Toast.makeText(this, "Accident Insurance must be between $0 and $50,000", Toast.LENGTH_SHORT).show();
                return;
            }

            if (tuitionReimbursement < 0 || tuitionReimbursement > 12000) {
                Toast.makeText(this, "Tuition Reimbursement must be between $0 and $12,000", Toast.LENGTH_SHORT).show();
                return;
            }
            jobOffer.setCostOfLiving(costOfLiving);
            jobOffer.setYearlySalary(yearlySalary);
            jobOffer.setYearlyBonus(yearlyBonus);
            jobOffer.setMatch401k(match401kPercent);
            jobOffer.setInternetStipend(internetStipend);
            jobOffer.setAccidentInsurance(accidentInsurance);
            jobOffer.setTuitionReimbursement(tuitionReimbursement);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            ComparisonSettings comparisonSettings = db.comparisonSettingsDao().getComparisonSettings();
            double jobScore = calculateJobScore(jobOffer, comparisonSettings);
            jobOffer.setJobScore(jobScore);
            db.jobOfferDao().insert(jobOffer);
            if (isCurrentJob) {
                Intent intent = new Intent(AddJobOfferActivity.this, MainActivity.class);
                startActivity(intent);
            } else {
                int lastJobOfferId = db.jobOfferDao().getLastInsertedJobOffer().getId();
                JobOffer currentJob = db.jobOfferDao().getCurrentJob();
                runOnUiThread(() -> {
                    Toast.makeText(this, "Job saved", Toast.LENGTH_SHORT).show();
                    Button saveButton = findViewById(R.id.saveButton);
                    saveButton.setText("Compare");
                    if (currentJob == null) {
                        saveButton.setEnabled(false);
                    } else {
                        saveButton.setOnClickListener(v -> {
                            Intent intent = new Intent(AddJobOfferActivity.this, CompareJobOffersActivity.class);
                            intent.putExtra(CompareJobOffersActivity.EXTRA_JOB_ONE_ID, lastJobOfferId);
                            intent.putExtra(CompareJobOffersActivity.EXTRA_JOB_TWO_ID, currentJob.getId());
                            startActivity(intent);
                        });
                    }
                    Button enterAnotherJobButton = findViewById(R.id.enterAnotherJobButton);
                    enterAnotherJobButton.setOnClickListener(v -> {
                        Intent intent = new Intent(AddJobOfferActivity.this, AddJobOfferActivity.class);
                        startActivity(intent);
                    });
                    enterAnotherJobButton.setEnabled(true);
                    enterAnotherJobButton.setAlpha(1.0f);
                });
            }
        }).start();
    }

    private void updateButtons(ConstraintLayout constraintLayout, Button cancelButton, Button enterAnotherJobButton, Button saveButton) {
        ConstraintSet constraintSet = new ConstraintSet();
        constraintSet.clone(constraintLayout);

        constraintSet.clear(cancelButton.getId(), ConstraintSet.START);
        constraintSet.clear(cancelButton.getId(), ConstraintSet.END);
        constraintSet.connect(cancelButton.getId(), ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START, 8);
        constraintSet.connect(cancelButton.getId(), ConstraintSet.END, enterAnotherJobButton.getId(), ConstraintSet.START, 4);
        constraintSet.connect(cancelButton.getId(), ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM, 32);
        constraintSet.constrainWidth(cancelButton.getId(), ConstraintSet.MATCH_CONSTRAINT);

        constraintSet.clear(enterAnotherJobButton.getId(), ConstraintSet.START);
        constraintSet.clear(enterAnotherJobButton.getId(), ConstraintSet.END);
        constraintSet.connect(enterAnotherJobButton.getId(), ConstraintSet.START, cancelButton.getId(), ConstraintSet.END, 2);
        constraintSet.connect(enterAnotherJobButton.getId(), ConstraintSet.END, saveButton.getId(), ConstraintSet.START, 2);
        constraintSet.connect(enterAnotherJobButton.getId(), ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM, 32);
        constraintSet.constrainWidth(enterAnotherJobButton.getId(), ConstraintSet.MATCH_CONSTRAINT);

        constraintSet.clear(saveButton.getId(), ConstraintSet.START);
        constraintSet.clear(saveButton.getId(), ConstraintSet.END);
        constraintSet.connect(saveButton.getId(), ConstraintSet.START, enterAnotherJobButton.getId(), ConstraintSet.END, 4);
        constraintSet.connect(saveButton.getId(), ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END, 8);
        constraintSet.connect(saveButton.getId(), ConstraintSet.BOTTOM, ConstraintSet.PARENT_ID, ConstraintSet.BOTTOM, 32);
        constraintSet.constrainWidth(saveButton.getId(), ConstraintSet.MATCH_CONSTRAINT);

        constraintSet.applyTo(constraintLayout);
    }

    private double calculateJobScore(JobOffer jobOffer, ComparisonSettings comparisonSettings) {
        int totalWeight = comparisonSettings.getTotalWeights();
        if (totalWeight == 0) {
            return 0;
        }
        double AYS = jobOffer.getYearlySalary() != 0 ? (jobOffer.getYearlySalary() * 100) / jobOffer.getCostOfLiving() : 0;
        double AYB = jobOffer.getYearlyBonus() != 0 ? (jobOffer.getYearlyBonus() * 100) / jobOffer.getCostOfLiving() : 0;
        double aysScore = ((double) comparisonSettings.getYearlySalaryWeight() / totalWeight) * AYS;
        double aybScore = ((double) comparisonSettings.getYearlyBonusWeight() / totalWeight) * AYB;
        double match401kCalc = ((double) comparisonSettings.getMatch401kWeight() / totalWeight) * (AYS * jobOffer.getMatch401k() / 100);
        double is = jobOffer.getInternetStipend() != 0 ? ((double) comparisonSettings.getInternetStipendWeight() / totalWeight) * jobOffer.getInternetStipend() : 0;
        double ai = jobOffer.getAccidentInsurance() != 0 ? ((double) comparisonSettings.getAccidentInsuranceWeight() / totalWeight) * jobOffer.getAccidentInsurance() : 0;
        double tr = jobOffer.getAccidentInsurance() != 0 ? ((double) comparisonSettings.getTuitionReimbursementWeight() / totalWeight) * jobOffer.getTuitionReimbursement() : 0;

        return aysScore + aybScore + match401kCalc + is + ai + tr;
    }
}
