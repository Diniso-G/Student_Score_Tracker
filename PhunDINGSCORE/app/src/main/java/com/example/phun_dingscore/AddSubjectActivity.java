package com.example.phun_dingscore;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Subject;
import com.google.android.material.button.MaterialButton;

public class AddSubjectActivity extends AppCompatActivity {
    public static final String EXTRA_SUBJECT_ID = "subject_id";

    private SubjectRepository repository;
    private EditText etName, etPassMark, etTargetMark;
    private long subjectId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_subject);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        repository = new SubjectRepository(this);
        etName = findViewById(R.id.etSubjectName);
        etPassMark = findViewById(R.id.etPassMark);
        etTargetMark = findViewById(R.id.etTargetMark);
        MaterialButton btnSave = findViewById(R.id.btnSaveSubject);

        subjectId = getIntent().getLongExtra(EXTRA_SUBJECT_ID, -1);
        if (subjectId != -1) {
            setTitle("Edit subject");
            Subject existing = repository.getSubject(subjectId);
            if (existing != null) {
                etName.setText(existing.getName());
                etPassMark.setText(String.valueOf(existing.getPassMark()));
                if (existing.getTargetMark() != null) {
                    etTargetMark.setText(String.valueOf(existing.getTargetMark()));
                }
            }
        } else {
            setTitle("Add subject");
            etPassMark.setText("50");
        }
        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = etName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            etName.setError("Give this subject a name");
            return;
        }

        double passMark = parseOrDefault(etPassMark.getText().toString(), 50);
        passMark = Math.max(0, Math.min(100, passMark));

        Double targetMark = null;
        String targetText = etTargetMark.getText().toString().trim();
        if (!TextUtils.isEmpty(targetText)) {
            targetMark = Math.max(0, Math.min(100, parseOrDefault(targetText, passMark)));
        }

        Subject subject = new Subject(subjectId == -1 ? 0 : subjectId, name, passMark, targetMark);
        if (subjectId == -1) {
            repository.addSubject(subject);
            Toast.makeText(this, "Subject added", Toast.LENGTH_SHORT).show();
        } else {
            repository.updateSubject(subject);
            Toast.makeText(this, "Subject updated", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
    
    private double parseOrDefault(String text, double fallback) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
