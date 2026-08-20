package com.example.phun_dingscore.adaptor;

import android.location.GnssAntennaInfo;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phun_dingscore.R;
import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;
import com.example.phun_dingscore.model.Subject;
import com.example.phun_dingscore.util.DateFormatUtil;

import java.util.ArrayList;
import java.util.List;

public class AssessmentAdapter extends RecyclerView.Adapter<AssessmentAdapter.ViewHolder> {

    public interface Listener {
        void onAssessmentClick(Assessment assessment);

        void onCompletedToggled(Assessment assessment, boolean completed);

        void onDeleteClick(Assessment assessment);
    }

    private final List<Assessment> assessments = new ArrayList<>();
    private final Listener listener;

    public AssessmentAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setAssessments(List<Assessment> newAssessments) {
        assessments.clear();
        assessments.addAll(newAssessments);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assessment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Assessment assessment = assessments.get(position);
        holder.tvName.setText(assessment.getName());
        holder.tvWeight.setText(trim(assessment.getWeight()) + "%");

        if (assessment.isCompleted()) {
            holder.tvScore.setVisibility(View.VISIBLE);
            holder.tvScore.setText("Scored " + trim(assessment.getScore() == null ? 0 : assessment.getScore()) + "%");
        } else {
            holder.tvScore.setVisibility(View.VISIBLE);
        }

        if (assessment.getDueDateMillis() != null) {
            holder.tvDueDate.setVisibility(View.VISIBLE);
            String label = DateFormatUtil.formatDate(assessment.getDueDateMillis());
            if(!assessment.isCompleted()) {
                int days = DateFormatUtil.daysUntil(assessment.getDueDateMillis());
                if (days < 0) label += " - oveerdue";
                else if (days == 0) label += " - due today";
                else if (days == 1) label += " - due tommorrow";
                else label += " - " + days + " days left";
            }
            holder.tvDueDate.setText(label);
        } else {
            holder.tvDueDate.setVisibility(View.GONE);
        }

        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(assessment.isCompleted());
        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) ->
                listener.onCompletedToggled(assessment, isChecked));
        holder.itemView.setOnClickListener(v -> listener.onAssessmentClick(assessment));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(assessment));
    }

    @Override
    public int getItemCount() {
        return assessments.size();
    }
    private String trim(double d) {
        if (d == Math.floor(d)) return String.valueOf((long) d);
        return String.valueOf(Math.round(d * 10) / 10.0);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvWeight, tvScore, tvDueDate;
        CheckBox cbCompleted;
        ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvAssessmentName);
            tvWeight = itemView.findViewById(R.id.tvAssessmentWeight);
            tvScore = itemView.findViewById(R.id.tvAssessmentScore);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            cbCompleted = itemView.findViewById(R.id.cbCompleted);
            btnDelete = itemView.findViewById(R.id.btnDeleteAssessment);
        }
    }
}

