package com.example.phun_dingscore;

import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.phun_dingscore.data.SubjectRepository;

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
    }
}
