package edu.gatech.seclass.jobcompare6300;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class JobOfferAdapter extends RecyclerView.Adapter<JobOfferAdapter.JobOfferViewHolder> {

    private List<JobOffer> jobOffers;
    private String currentMode;
    private JobOffer jobToCompareOne;
    private JobOffer jobToCompareTwo;
    private Context context;
    public interface OnSelectionChangedListener{
        void onSelectionChanged(int jobSelectedCount, JobOffer jobToCompareOne, JobOffer jobToCompareTwo);
    }
    private OnSelectionChangedListener onSelectionChangedListener;

    public JobOfferAdapter(Context context, List<JobOffer> jobOffers, String currentMode, OnSelectionChangedListener onSelectionChangedListener) {
        this.context = context;
        this.jobOffers = jobOffers;
        this.currentMode = currentMode;
        this.onSelectionChangedListener = onSelectionChangedListener;
    }

    @NonNull
    @Override
    public JobOfferViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.job_offer_item, parent, false);
        return new JobOfferViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JobOfferViewHolder holder, int position) {
        JobOffer jobOffer = jobOffers.get(position);
        if (jobOffer.getIsCurrentJob()) {
            holder.jobTitleTextView.setText("Title: " + jobOffer.getTitle() + "(Current Job)");
        } else {
            holder.jobTitleTextView.setText("Title: " + jobOffer.getTitle());
        }
        holder.companyTextView.setText("Company: " + jobOffer.getCompany());

        if (ViewJobOffersActivity.MODE_COMPARE_JOBS.equals(currentMode)) {
            if ((jobToCompareOne != null && jobOffer.getId() == jobToCompareOne.getId()) || (jobToCompareTwo != null && jobOffer.getId() == jobToCompareTwo.getId())) {
                holder.itemView.setBackgroundColor(0xFFBBDEFB);
            } else {
                TypedValue typedValue = new TypedValue();
                context.getTheme().resolveAttribute(android.R.attr.colorBackground, typedValue, true);
                holder.itemView.setBackgroundColor(typedValue.data);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (ViewJobOffersActivity.MODE_EDIT_SELECTION.equals(currentMode)) {
                Intent intent = new Intent(v.getContext(), EditJobOfferActivity.class);
                intent.putExtra(EditJobOfferActivity.EXTRA_JOB_ID, jobOffer.getId());
                v.getContext().startActivity(intent);
            } else if (ViewJobOffersActivity.MODE_COMPARE_JOBS.equals(currentMode)) {
                if (jobToCompareOne != null && jobOffer.getId() == jobToCompareOne.getId()) {
                    jobToCompareOne = null;
                } else if (jobToCompareTwo != null && jobOffer.getId() == jobToCompareTwo.getId()) {
                    jobToCompareTwo = null;
                } else {
                    if (jobToCompareOne == null) {
                        jobToCompareOne = jobOffer;
                    } else if (jobToCompareTwo == null) {
                        jobToCompareTwo = jobOffer;
                    }
                }
                notifyDataSetChanged();
                notifyJobSelectionChanged();
            } else {
                showDetailsDialog(holder.itemView.getContext(), jobOffer);
            }
        });
    }

    private void notifyJobSelectionChanged() {
        int jobsSelected = 0;
        if (jobToCompareOne != null) jobsSelected++;
        if (jobToCompareTwo != null) jobsSelected++;
        if (onSelectionChangedListener != null) {
            onSelectionChangedListener.onSelectionChanged(jobsSelected, jobToCompareOne, jobToCompareTwo);
        }
    }

    @Override
    public int getItemCount() {
        return jobOffers.size();
    }

    private void showDetailsDialog(Context context, JobOffer jobOffer) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        LayoutInflater inflater = LayoutInflater.from(context);
        View dialogView = inflater.inflate(R.layout.dialog_job_offer_details, null);
        builder.setView(dialogView);

        TextView detailsTitleTextView = dialogView.findViewById(R.id.detailsTitleTextView);
        TextView detailsCompanyTextView = dialogView.findViewById(R.id.detailsCompanyTextView);
        TextView detailsLocationTextView = dialogView.findViewById(R.id.detailsLocationTextView);
        TextView detailsCostOfLivingTextView = dialogView.findViewById(R.id.detailsCostOfLivingTextView);
        TextView detailsYearlySalaryTextView = dialogView.findViewById(R.id.detailsYearlySalaryTextView);
        TextView detailsYearlyBonusTextView = dialogView.findViewById(R.id.detailsYearlyBonusTextView);
        TextView details401kMatchTextView = dialogView.findViewById(R.id.details401kMatchTextView);
        TextView detailsInternetStipendTextView = dialogView.findViewById(R.id.detailsInternetStipendTextView);
        TextView detailsAccidentInsuranceTextView = dialogView.findViewById(R.id.detailsAccidentInsuranceTextView);
        TextView detailsTuitionReimbursementTextView = dialogView.findViewById(R.id.detailsTuitionReimbursementTextView);

        detailsTitleTextView.setText(jobOffer.getTitle());
        detailsCompanyTextView.setText(jobOffer.getCompany());
        detailsLocationTextView.setText(String.format("Location: %s, %s", jobOffer.getCity(), jobOffer.getState()));
        detailsCostOfLivingTextView.setText(String.format("Cost of Living: %d", jobOffer.getCostOfLiving()));
        detailsYearlySalaryTextView.setText(String.format("Yearly Salary: $%.2f", jobOffer.getYearlySalary()));
        detailsYearlyBonusTextView.setText(String.format("Yearly Bonus: $%.2f", jobOffer.getYearlyBonus()));
        details401kMatchTextView.setText(String.format("401k Match: %d%%", jobOffer.getMatch401k()));
        detailsInternetStipendTextView.setText(String.format("Internet Stipend: $%.2f", jobOffer.getInternetStipend()));
        detailsAccidentInsuranceTextView.setText(String.format("Accident Insurance: $%.2f", jobOffer.getAccidentInsurance()));
        detailsTuitionReimbursementTextView.setText(String.format("Tuition Reimbursement: $%.2f", jobOffer.getTuitionReimbursement()));

        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    static class JobOfferViewHolder extends RecyclerView.ViewHolder {
        TextView jobTitleTextView;
        TextView companyTextView;

        public JobOfferViewHolder(@NonNull View itemView) {
            super(itemView);
            jobTitleTextView = itemView.findViewById(R.id.jobTitleTextView);
            companyTextView = itemView.findViewById(R.id.companyTextView);
        }
    }
}
