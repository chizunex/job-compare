package edu.gatech.seclass.jobcompare6300;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

public class EditJobOfferActivity extends AppCompatActivity {

    public static final String EXTRA_JOB_ID = "extra_job_id";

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

    private AppDatabase db;
    private JobOffer jobOfferToEdit;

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

        TextView titleTextView = findViewById(R.id.addJobOfferTitleTextView);
        titleTextView.setText("Edit Job Offer");

        db = AppDatabase.getDatabase(getApplicationContext());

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

        int jobId = getIntent().getIntExtra(EXTRA_JOB_ID, -1);
        if (jobId == -1) {
            Toast.makeText(this, "Error: Job not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        new Thread(() -> {
            jobOfferToEdit = db.jobOfferDao().getJobOfferById(jobId);
            runOnUiThread(this::populateUI);
        }).start();

        Button saveButton = findViewById(R.id.saveButton);
        saveButton.setOnClickListener(v -> saveJobOffer());

        Button cancelButton = findViewById(R.id.cancelButton);
        cancelButton.setOnClickListener(v -> finish());
    }

    private void populateUI() {
        if (jobOfferToEdit != null) {
            titleEditText.setText(jobOfferToEdit.getTitle());
            companyEditText.setText(jobOfferToEdit.getCompany());
            cityEditText.setText(jobOfferToEdit.getCity());
            stateEditText.setText(jobOfferToEdit.getState());
            costOfLivingEditText.setText(String.valueOf(jobOfferToEdit.getCostOfLiving()));
            yearlySalaryEditText.setText(String.valueOf(jobOfferToEdit.getYearlySalary()));
            yearlyBonusEditText.setText(String.valueOf(jobOfferToEdit.getYearlyBonus()));
            match401kEditText.setText(String.valueOf(jobOfferToEdit.getMatch401k()));
            internetStipendEditText.setText(String.valueOf(jobOfferToEdit.getInternetStipend()));
            accidentInsuranceEditText.setText(String.valueOf(jobOfferToEdit.getAccidentInsurance()));
            tuitionReimbursementEditText.setText(String.valueOf(jobOfferToEdit.getTuitionReimbursement()));
        }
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

        jobOfferToEdit.setTitle(titleEditText.getText().toString().trim());
        jobOfferToEdit.setCompany(companyEditText.getText().toString().trim());
        jobOfferToEdit.setCity(cityEditText.getText().toString().trim());
        jobOfferToEdit.setState(stateEditText.getText().toString().trim());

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
            jobOfferToEdit.setCostOfLiving(costOfLiving);
            jobOfferToEdit.setYearlySalary(yearlySalary);
            jobOfferToEdit.setYearlyBonus(yearlyBonus);
            jobOfferToEdit.setMatch401k(match401kPercent);
            jobOfferToEdit.setInternetStipend(internetStipend);
            jobOfferToEdit.setAccidentInsurance(accidentInsurance);
            jobOfferToEdit.setTuitionReimbursement(tuitionReimbursement);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            db.jobOfferDao().update(jobOfferToEdit);
            runOnUiThread(() -> {
                Toast.makeText(this, "Job offer updated", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(EditJobOfferActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        }).start();
    }
}
