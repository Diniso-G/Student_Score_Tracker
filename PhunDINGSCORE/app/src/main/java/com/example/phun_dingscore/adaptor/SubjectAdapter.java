package com.example.phun_dingscore.adaptor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phun_dingscore.R;
import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;
import com.example.phun_dingscore.model.Subject;
import com.example.phun_dingscore.util.DateFormatUtil;
import com.example.phun_dingscore.util.PassMarkCalculator;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.ViewHolder> {

    public interface OnSubjectClickListener {
        void onSubjectClick(Subject subject);
    }

    private final List<Subject> subjects = new ArrayList<>();
    private final OnSubjectClickListener listener;
    private SubjectRepository repository;

    public SubjectAdapter(OnSubjectClickListener listener) {
        this.listener = listener;
    }

    public void setSubjects(List<Subject> newSubjects, SubjectRepository repository) {
        this.repository = repository;
        subjects.clear();
        subjects.addAll(newSubjects);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Subject subject = subjects.get(position);
        holder.tvName.setText(subject.getName());

        List<Assessment> assessments = repository.getAssessmentsForSubject(subject.getId());
        PassMarkCalculator.Stats stats = PassMarkCalculator.compute(subject.getPassMark(), subject.getTargetMark(), assessments);

        holder.tvStatus.setText(statusLabel(stats.status));
        holder.statusDot.setBackgroundResource(statusDotDrawable(stats.status));

        Long nextDue = nextDueDate(assessments);
        holder.tvNextDue.setText(nextDue == null ? "No upcoming due date" : "Next due: " + DateFormatUtil.formatDate(nextDue));

        holder.itemView.setOnClickListener(v -> listener.onSubjectClick(subject));
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    private Long nextDueDate(List<Assessment> assessments){
        Long next = null;
        //long now = System.currentTimeMillis();
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        long starOfToday = today.getTimeInMillis();

        for (Assessment assessment: assessments) {
            if (assessment.isCompleted() || assessment.getDueDateMillis() == null) continue;
            //if (assessment.getDueDateMillis() < now) continue;
            long dueDate = assessment.getDueDateMillis();
            if (dueDate < starOfToday) continue;
            if (next == null || dueDate < next) next = dueDate;
        }
        return next;
    }

    private String statusLabel(PassMarkCalculator.Status status) {
        switch (status) {
            case SAFE: return "On track";
            case SECURED: return "Secured";
            case WARNING: return "Keep pace";
            case DANGER: return "At risk";
            case IMPOSSIBLE: return "Target out of reach";
            case FINAL_PASS: return "Passed";
            case FINAL_FAIL: return "Below pass mark";
            default: return "No data yet";
        }
    }

    private int statusDotDrawable(PassMarkCalculator.Status status){
        switch (status) {
            case SECURED:
            case SAFE:
            case FINAL_PASS:
                return R.drawable.dot_green;
            case WARNING:
                return R.drawable.dot_amber;
            case DANGER:
            case IMPOSSIBLE:
            case FINAL_FAIL:
                return R.drawable.dot_red;
            default:
                return R.drawable.dot_grey;
        }
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvStatus, tvNextDue;
        View statusDot;

        ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvSubjectName);
            tvStatus = itemView.findViewById(R.id.tvSubjectStatus);
            tvNextDue = itemView.findViewById(R.id.tvNextDue);
            statusDot = itemView.findViewById(R.id.statusDot);
        }
    }
}
