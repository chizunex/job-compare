package edu.gatech.seclass.jobcompare6300;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private AppDatabase db;
    private Button viewJobOffersButton;
    private Button compareJobOffersButton;
    private Button editCurrentJobButton;
    private JobOffer currentJob;
    private Button editJobOfferButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = AppDatabase.getDatabase(getApplicationContext());

        Button addJobOfferButton = findViewById(R.id.addJobOffer);
        addJobOfferButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddJobOfferActivity.class);
            startActivity(intent);
        });

        viewJobOffersButton = findViewById(R.id.viewJobOffers);
        viewJobOffersButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ViewJobOffersActivity.class);
            intent.putExtra(ViewJobOffersActivity.EXTRA_MODE, ViewJobOffersActivity.MODE_VIEW);
            startActivity(intent);
        });

        editJobOfferButton = findViewById(R.id.editJobOffer);
        editJobOfferButton.setOnClickListener(v -> {
            if (currentJob == null) {
                Toast.makeText(MainActivity.this, "A current job has to be set", Toast.LENGTH_LONG).show();
            } else {
                Intent intent = new Intent(MainActivity.this, ViewJobOffersActivity.class);
                intent.putExtra(ViewJobOffersActivity.EXTRA_MODE, ViewJobOffersActivity.MODE_EDIT_SELECTION);
                startActivity(intent);
            }
        });

        editCurrentJobButton = findViewById(R.id.editCurrentJob);
        compareJobOffersButton = findViewById(R.id.compareJobOffers);

        Button editComparisonSettings = findViewById(R.id.editComparisonSettings);
        editComparisonSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ComparisonSettingsActivity.class);
            startActivity(intent);
        });

        new Thread(() -> {
            ComparisonSettings comparisonSettings = db.comparisonSettingsDao().getComparisonSettings();
            if (comparisonSettings == null) {
                comparisonSettings = new ComparisonSettings();
                comparisonSettings.setId(1);

                db.comparisonSettingsDao().insert(comparisonSettings);
            }
        }).start();

        updateButtonsBasedOnJobCount();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateButtonsBasedOnJobCount();
    }

    private void updateButtonsBasedOnJobCount() {
        new Thread(() -> {
            int jobOffers = db.jobOfferDao().getJobOffersCount();
            currentJob = db.jobOfferDao().getCurrentJob();

            runOnUiThread(() -> {
                if (currentJob != null) {
                    editCurrentJobButton.setText("Edit Current Job Details");
                    editCurrentJobButton.setOnClickListener(v -> {
                        Intent intent = new Intent(MainActivity.this, EditJobOfferActivity.class);
                        intent.putExtra("extra_job_id", currentJob.getId());
                        startActivity(intent);
                    });
                } else {
                    editCurrentJobButton.setText("Enter Current Job Details");
                    editCurrentJobButton.setOnClickListener(v -> {
                        Intent intent = new Intent(MainActivity.this, AddJobOfferActivity.class);
                        intent.putExtra("isCurrentJob", true);
                        startActivity(intent);
                    });
                }
                if (jobOffers < 2) {
                    compareJobOffersButton.setEnabled(false);
                    compareJobOffersButton.setAlpha(0.7f);
                    compareJobOffersButton.setText("Not enough Job Offers to Compare");
                } else {
                    compareJobOffersButton.setEnabled(true);
                    compareJobOffersButton.setAlpha(1.0f);
                    compareJobOffersButton.setText("Compare Job Offers");
                    compareJobOffersButton.setOnClickListener(v -> {
                        Intent intent = new Intent(MainActivity.this, ViewJobOffersActivity.class);
                        intent.putExtra(ViewJobOffersActivity.EXTRA_MODE, ViewJobOffersActivity.MODE_COMPARE_JOBS);
                        startActivity(intent);
                    });
                }

                if (jobOffers < 1) {
                    viewJobOffersButton.setEnabled(false);
                    viewJobOffersButton.setAlpha(0.7f);
                    viewJobOffersButton.setText("No Job Offers to View");
                } else if (jobOffers == 1 && currentJob != null) {
                    viewJobOffersButton.setEnabled(true);
                    viewJobOffersButton.setAlpha(1.0f);
                    viewJobOffersButton.setText("View All Jobs");

                    editJobOfferButton.setEnabled(false);
                    editJobOfferButton.setAlpha(0.7f);
                    editJobOfferButton.setText("No Job Offers to Edit");
                } else {
                    viewJobOffersButton.setEnabled(true);
                    viewJobOffersButton.setAlpha(1.0f);
                    viewJobOffersButton.setText("View All Jobs");

                    editJobOfferButton.setEnabled(true);
                    editJobOfferButton.setAlpha(1.0f);
                    editJobOfferButton.setText("Edit Job Offer");
                }
            });

        }).start();
    }
}

