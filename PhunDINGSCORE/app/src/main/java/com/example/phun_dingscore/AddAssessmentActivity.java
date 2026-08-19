package com.example.phun_dingscore;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Subject;
import com.google.android.material.button.MaterialButton;

public class AddAssessmentActivity extends AppCompatActivity {
    public static final String EXTRA_SUBJECT_ID = "subject_id";
    public static final String EXTRA_ASSESSMENT_ID = "assessment_id";

    private SubjectRepository repository;
    private long subjectId;
    private long assessmentId = -1;

    private EditText etName, etWeight, etScore;
    private CheckBox cbCompleted;
    private TextView tvDueDate;

    private Long dueDateMillis = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_assessment);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        repository = new SubjectRepository(this);

        etName = findViewById(R.id.etAssessmentName);
        etWeight = findViewById(R.id.etWeight);
        etScore = findViewById(R.id.etScore);
        cbCompleted = findViewById(R.id.cbCompleted);
        tvDueDate = findViewById(R.id.tvDueDate);
        MaterialButton btnSave = findViewById(R.id.btnSaveAssessment);

        subjectId = getIntent().getLongExtra(EXTRA_SUBJECT_ID, -1);
        assessmentId = getIntent().getLongExtra(EXTRA_ASSESSMENT_ID, -1);
    }

    private void save() {
        String name = etName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            etName.setError("Give this subject a name");
            return;
        }

        //double passMark = parseOrDefault(etPassMark.getText().toString(), 50);
        //passMark = Math.max(0, Math.min(100, passMark));

        Double targetMark = null;
        //String targetText = etTargetMark.getText().toString().trim();
        //if (!TextUtils.isEmpty(targetText)) {
            //targetMark = Math.max(0, Math.min(100, parseOrDefault(targetText, passMark)));
       // }

        //Subject subject = new Subject(subjectId == -1 ? 0 : subjectId, name, passMark, targetMark);
        //if (subjectId == -1) {
           // repository.addSubject(subject);
           // Toast.makeText(this, "Subject added", Toast.LENGTH_SHORT).show();
        //} else {
          //  repository.updateSubject(subject);
            //Toast.makeText(this, "Subject updated", Toast.LENGTH_SHORT).show();
        //}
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
