package com.example.phun_dingscore;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;
import com.example.phun_dingscore.notifications.NotificationHelper;
import com.example.phun_dingscore.util.DateFormatUtil;
import com.google.android.material.button.MaterialButton;

import java.util.Calendar;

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
        MaterialButton btnDelete = findViewById(R.id.btnDeleteAssessment);
        MaterialButton btnPickDate = findViewById(R.id.btnPickDate);

        subjectId = getIntent().getLongExtra(EXTRA_SUBJECT_ID, -1);
        assessmentId = getIntent().getLongExtra(EXTRA_ASSESSMENT_ID, -1);

        cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> etScore.setEnabled(isChecked));

        btnPickDate.setOnClickListener(v -> showDatePicker());
        tvDueDate.setOnClickListener(v -> showDatePicker());

        if (assessmentId != -1) {
            setTitle("Edit assessment");
            Assessment existing = repository.getAssessment(assessmentId);
            if (existing != null) {
                etName.setText(existing.getName());
                etWeight.setText(String.valueOf(existing.getWeight()));
                cbCompleted.setChecked(existing.isCompleted());
                etScore.setEnabled(existing.isCompleted());
                if (existing.getScore() != null) {
                    etScore.setText(String.valueOf(existing.getScore()));
                }
                dueDateMillis = existing.getDueDateMillis();
                updateDueDateLabel();
            }
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setOnClickListener(v -> confrimDelete());
        } else {
            setTitle("Add assessment");
            etScore.setEnabled(false);
            btnDelete.setVisibility(View.GONE);
        }
        btnSave.setOnClickListener(v -> save());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        if (dueDateMillis != null) {
            cal.setTimeInMillis(dueDateMillis);
        }
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, dayOfMonth, 12, 0, 0);
            picked.set(Calendar.MILLISECOND, 0);
            dueDateMillis = picked.getTimeInMillis();
            updateDueDateLabel();
        },
        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(System.currentTimeMillis());
        dialog.show();
    }

    private void updateDueDateLabel() {
        if (dueDateMillis == null) {
            tvDueDate.setText("No due date set \u2014 tap to choose one");
        } else {
            tvDueDate.setText(DateFormatUtil.formatDate(dueDateMillis) + " \u00b7 reminders will be scheduled automatically.");
        }
    }

    private void save() {
        String name = etName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            etName.setError("Give this assessment a name");
            return;
        }

        double weight = parseOrDefault(etWeight.getText().toString(), 0);
        weight = Math.max(0, Math.min(100, weight));

        boolean completed = cbCompleted.isChecked();
        Double score = null;
        if (completed) {
            score = Math.max(0, Math.min(100, parseOrDefault(etScore.getText().toString(), 0)));
        }

        Assessment assessment = new Assessment(assessmentId == -1 ? 0 : assessmentId, subjectId, name, weight, completed, score, dueDateMillis);
        if (assessmentId == -1) {
            repository.addAssessment(assessment);
            NotificationHelper.createNotificationChannel(this);
            NotificationHelper.scheduleOrCancelReminder(this, assessment);
            Toast.makeText(this, "Assessment added", Toast.LENGTH_SHORT).show();
        } else {
            repository.updateAssessment(assessment);

            NotificationHelper.createNotificationChannel(this);
            NotificationHelper.scheduleOrCancelReminder(this, assessment);
            Toast.makeText(this, "Assessment updated", Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private void confrimDelete() {
        new AlertDialog.Builder(this).setTitle("Delete Assessment?").setMessage("This can't be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    NotificationHelper.cancelReminder(this, assessmentId);
                    repository.deleteAssessment(assessmentId);
                    finish();
                }).setNegativeButton("Cancel", null).show();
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
