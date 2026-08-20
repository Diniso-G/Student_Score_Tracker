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

import java.util.ArrayList;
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

        Long nextDue = nextDueDate(assessments);
        holder.tvNextDue.setText(nextDue == null ? "No upcoming due date" : "Next due: " + DateFormatUtil.formatDate(nextDue));

        holder.itemView.setOnClickListener(v -> listener.onSubjectClick(subject));
    }

    @Override
    public int getItemCount() {
        return subjects.size();
    }

    private long nextDueDate(List<Assessment> assessments){
        Long next = null;
        long now = System.currentTimeMillis();
        for (Assessment assessment: assessments) {
            if (assessment.isCompleted() || assessment.getDueDateMillis() == null) continue;
            if (assessment.getDueDateMillis() < now) continue;
            if (next == null || assessment.getDueDateMillis() < next) next = assessment.getDueDateMillis();
        }
        return next;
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
