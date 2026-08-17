package com.example.phun_dingscore;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toolbar;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.phun_dingscore.data.SubjectRepository;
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
    }

    private void setSupportActionBar(Toolbar toolbar) {
    }

    private void save() {
        String name = etName.getText().toString().trim();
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
