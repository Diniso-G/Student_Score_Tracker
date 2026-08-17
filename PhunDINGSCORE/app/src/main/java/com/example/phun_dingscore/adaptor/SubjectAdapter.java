package com.example.phun_dingscore.adaptor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phun_dingscore.R;
import com.example.phun_dingscore.model.SubjectRepository;

import java.util.ArrayList;
import java.util.List;

import javax.security.auth.Subject;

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
    public void onBindViewHolder(@NonNull SubjectAdapter.ViewHolder holder, int position, @NonNull List<Object> payloads) {
        Subject subject = subjects.get(position);

    }

    @Override
    public int getItemCount() {
        return subjects.size();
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
