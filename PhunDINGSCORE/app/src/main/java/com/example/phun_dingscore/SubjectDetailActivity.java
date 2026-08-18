package com.example.phun_dingscore;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Subject;

public class SubjectDetailActivity extends AppCompatActivity {
    public static final String EXTRA_SUBJECT_ID = "subject_id";

    private SubjectRepository repository;
    private long subjectId;
    private Subject subject;

    private TextView tvStatusBadge, tvStatusDetai;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_detail);
    }
}
