package com.example.phun_dingscore.adaptor;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phun_dingscore.R;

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

    public SubjectAdapter(OnSubjectClickListener listener) {this.listener = listener;}

    public void setSubjects(List<Subject> newSubjects, SubjectRepository repository) {
        this.repository = repository;
        subjects.clear();
        subjects.addAll(newSubjects);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SubjectAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_subject, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectAdapter.ViewHolder holder, int position, @NonNull List<Object> payloads) {
        Subject subject = subjects.get(position);
        holder.tvName.set
    }
}
