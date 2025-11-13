package edu.gatech.seclass.jobcompare6300;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

public class ComparisonSettingsActivity extends AppCompatActivity {

    private TextInputEditText yearlySalaryWeightEditText;
    private TextInputEditText yearlyBonusWeightEditText;
    private TextInputEditText match401kWeightEditText;
    private TextInputEditText internetStipendWeightEditText;
    private TextInputEditText accidentInsuranceWeightEditText;
    private TextInputEditText tuitionReimbursementWeightEditText;

    private ComparisonSettings comparisonSettings;

    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_comparison_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.edit_comparison_settings_main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getDatabase(getApplicationContext());

        yearlySalaryWeightEditText = findViewById(R.id.yearlySalaryWeightEditText);
        yearlyBonusWeightEditText = findViewById(R.id.yearlyBonusWeightEditText);
        match401kWeightEditText = findViewById(R.id.match401kWeightEditText);
        internetStipendWeightEditText = findViewById(R.id.internetStipendWeightEditText);
        accidentInsuranceWeightEditText = findViewById(R.id.accidentInsuranceWeightEditText);
        tuitionReimbursementWeightEditText = findViewById(R.id.tuitionReimbursementWeightEditText);

        new Thread(() -> {
            comparisonSettings = db.comparisonSettingsDao().getComparisonSettings();
            if (comparisonSettings == null) {
                comparisonSettings = new ComparisonSettings();
                comparisonSettings.setId(1);

                db.comparisonSettingsDao().insert(comparisonSettings);
            }
            runOnUiThread(this::populateUI);
        }).start();

        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> saveEditedComparisonSettings());

        Button resetButton = findViewById(R.id.resetButton);
        resetButton.setOnClickListener(v -> resetComparisonSettingsWeights());

        Button cancelButton = findViewById(R.id.cancelButton);
        cancelButton.setOnClickListener(v -> finish());
    }

    private void populateUI() {
        yearlySalaryWeightEditText.setText(String.valueOf(comparisonSettings.getYearlySalaryWeight()));
        yearlyBonusWeightEditText.setText(String.valueOf(comparisonSettings.getYearlyBonusWeight()));
        match401kWeightEditText.setText(String.valueOf(comparisonSettings.getMatch401kWeight()));
        internetStipendWeightEditText.setText(String.valueOf(comparisonSettings.getInternetStipendWeight()));
        accidentInsuranceWeightEditText.setText(String.valueOf(comparisonSettings.getAccidentInsuranceWeight()));
        tuitionReimbursementWeightEditText.setText(String.valueOf(comparisonSettings.getTuitionReimbursementWeight()));
    }

    private void saveEditedComparisonSettings() {
        if (TextUtils.isEmpty(yearlySalaryWeightEditText.getText()) ||
                TextUtils.isEmpty(yearlyBonusWeightEditText.getText()) ||
                TextUtils.isEmpty(match401kWeightEditText.getText()) ||
                TextUtils.isEmpty(internetStipendWeightEditText.getText()) ||
                TextUtils.isEmpty(accidentInsuranceWeightEditText.getText()) ||
                TextUtils.isEmpty(tuitionReimbursementWeightEditText.getText())) {
            Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int yearlySalaryWeight = Integer.parseInt(yearlySalaryWeightEditText.getText().toString());
            int yearlyBonusWeight = Integer.parseInt(yearlyBonusWeightEditText.getText().toString());
            int match401kWeight = Integer.parseInt(match401kWeightEditText.getText().toString());
            int internetStipendWeight = Integer.parseInt(internetStipendWeightEditText.getText().toString());
            int accidentInsuranceWeight = Integer.parseInt(accidentInsuranceWeightEditText.getText().toString());
            int tuitionReimbursementWeight = Integer.parseInt(tuitionReimbursementWeightEditText.getText().toString());

            if (yearlySalaryWeight > 9 || yearlyBonusWeight > 9 || match401kWeight > 9 || internetStipendWeight > 9 || accidentInsuranceWeight > 9 || tuitionReimbursementWeight > 9) {
                Toast.makeText(this, "Weights must be between 0 and 9", Toast.LENGTH_SHORT).show();
                return;
            }

            comparisonSettings.setYearlySalaryWeight(Integer.parseInt(yearlySalaryWeightEditText.getText().toString()));
            comparisonSettings.setYearlyBonusWeight(Integer.parseInt(yearlyBonusWeightEditText.getText().toString()));
            comparisonSettings.setMatch401kWeight(Integer.parseInt(match401kWeightEditText.getText().toString()));
            comparisonSettings.setInternetStipendWeight(Integer.parseInt(internetStipendWeightEditText.getText().toString()));
            comparisonSettings.setAccidentInsuranceWeight(Integer.parseInt(accidentInsuranceWeightEditText.getText().toString()));
            comparisonSettings.setTuitionReimbursementWeight(Integer.parseInt(tuitionReimbursementWeightEditText.getText().toString()));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            db.comparisonSettingsDao().update(comparisonSettings);
            updateJobScores();
            runOnUiThread(() -> {
                Toast.makeText(this, "Comparison Settings Updated", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ComparisonSettingsActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }).start();
    }

    private void updateJobScores() {
        new Thread(() -> {
            List<JobOffer> allJobs = db.jobOfferDao().getAllJobOffers();
            for (JobOffer job : allJobs) {
                double score = calculateJobScore(job, comparisonSettings);
                job.setJobScore(score);
                db.jobOfferDao().update(job);
            }
        }).start();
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

    private void resetComparisonSettingsWeights() {
        comparisonSettings.resetWeights();

        new Thread(() -> {
            runOnUiThread(this::populateUI);
        }).start();
    }

}
