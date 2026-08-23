package com.example.phun_dingscore;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phun_dingscore.adaptor.AssessmentAdapter;
import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;
import com.example.phun_dingscore.model.Subject;
import com.example.phun_dingscore.util.PassMarkCalculator;
import com.example.phun_dingscore.view.GaugeView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class SubjectDetailActivity extends AppCompatActivity {
    public static final String EXTRA_SUBJECT_ID = "subject_id";

    private SubjectRepository repository;
    private long subjectId;
    private Subject subject;

    private TextView tvStatusBadge, tvStatusDetail, tvGaugeReadout, tvEmptyAssessments;
    private GaugeView gaugeView;
    private RecyclerView recyclerAssessments;
    private AssessmentAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_detail);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        repository = new SubjectRepository(this);
        subjectId = getIntent().getLongExtra(EXTRA_SUBJECT_ID, -1);

        gaugeView = findViewById(R.id.gaugeView);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvStatusDetail = findViewById(R.id.tvStatusDetail);
        tvGaugeReadout = findViewById(R.id.tvGaugeReadout);
        recyclerAssessments = findViewById(R.id.recyclerAssessments);
        tvEmptyAssessments = findViewById(R.id.tvEmptyAssessments);
        FloatingActionButton fabAddAssessment = findViewById(R.id.fabAddAssessment);

        recyclerAssessments.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AssessmentAdapter(new AssessmentAdapter.Listener() {
            @Override
            public void onAssessmentClick(Assessment assessment) {
                Intent intent = new Intent(SubjectDetailActivity.this, AddAssessmentActivity.class);
                intent.putExtra(AddAssessmentActivity.EXTRA_SUBJECT_ID, subjectId);
                intent.putExtra(AddAssessmentActivity.EXTRA_ASSESSMENT_ID, assessment.getId());
                startActivity(intent);
            }

            @Override
            public void onCompletedToggled(Assessment assessment, boolean completed) {
                assessment.setCompleted(completed);
                if (completed && assessment.getScore() == null) {
                    assessment.setScore(0.0);
                }
                repository.updateAssessment(assessment);
                loadData();
            }

            @Override
            public void onDeleteClick(Assessment assessment) {
                repository.deleteAssessment(assessment.getId());
                loadData();
            }
        });
        recyclerAssessments.setAdapter(adapter);

        fabAddAssessment.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectDetailActivity.this, AddAssessmentActivity.class);
            intent.putExtra(AddAssessmentActivity.EXTRA_SUBJECT_ID, subjectId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData(){
        subject = repository.getSubject(subjectId);
        if (subject == null) {
            finish();
            return;
        }
        setTitle(subject.getName());

        List<Assessment> assessments = repository.getAssessmentsForSubject(subjectId);
        adapter.setAssessments(assessments);
        tvEmptyAssessments.setVisibility(assessments.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerAssessments.setVisibility(assessments.isEmpty() ? View.GONE : View.VISIBLE);

        PassMarkCalculator.Stats stats = PassMarkCalculator.compute(subject.getPassMark(), subject.getTargetMark(), assessments);
        renderStatus(stats);
    }

    private void renderStatus(PassMarkCalculator.Stats stats) {
        switch (stats.status) {
            case NO_DATA:
                tvStatusBadge.setText("No data");
                tvStatusDetail.setText("Add an assessment with a weight to see your position.");
                gaugeView.setNeutral();
                tvGaugeReadout.setText("\2014");
                break;
            case SECURED:
                tvStatusBadge.setText("Secured");
                tvStatusDetail.setText("Even 0% on everything left would still hit your target.");
                gaugeView.setRequiredMode(0);
                tvGaugeReadout.setText("Secured");
                break;
            case SAFE:
            case WARNING:
            case DANGER:
                tvStatusBadge.setText(stats.status == PassMarkCalculator.Status.SAFE ? "On track" : stats.status == PassMarkCalculator.Status.WARNING ? "Keep pace" : "At risk");
                tvStatusDetail.setText("You need " + trim(stats.requiredOnRemaining) + "% on the remaining " + trim(stats.remainingWeight) + "% to reach " + trim(stats.targetMark) + "%.");
                gaugeView.setRequiredMode(stats.requiredOnRemaining);
                tvGaugeReadout.setText(trim(stats.requiredOnRemaining) + "%");
                break;
            case IMPOSSIBLE:
                tvStatusBadge.setText("Target out of reach");
                tvStatusDetail.setText("Even 100% on what's left (" + trim(stats.remainingWeight) + "%) can't reach " + trim(stats.targetMark) + "% anymore.");
                gaugeView.setRequiredMode(100);
                tvGaugeReadout.setText("100+");
                break;
            case FINAL_PASS:
                tvStatusBadge.setText("Passed");
                tvStatusDetail.setText("Final mark: " + trim(stats.finalMark) + "%. Above your pass mark of " + trim(stats.passMark) + "%.");
                gaugeView.setFinalMode(stats.finalMark, stats.passMark);
                tvGaugeReadout.setText(trim(stats.finalMark) +"%");
                break;
            case FINAL_FAIL:
                tvStatusBadge.setText("Below pass mark");
                tvStatusDetail.setText("Final mark: " + trim(stats.finalMark) + "%. Below your pass mark of " + trim(stats.passMark) + "%.");
                gaugeView.setFinalMode(stats.finalMark, stats.passMark);
                tvGaugeReadout.setText(trim(stats.finalMark) +"%");
                break;
        }
    }

    private String trim(double d) {
        if (d == Math.floor(d)) return String.valueOf((long) d);
        return String.valueOf(Math.round(d * 10) / 10.0);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_subject_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit_subject){
            Intent intent = new Intent(this, AddSubjectActivity.class);
            intent.putExtra(AddSubjectActivity.EXTRA_SUBJECT_ID, subjectId);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_delete_subject) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDelete(){
        new AlertDialog.Builder(this).setTitle("Delete subject").setMessage("This removes " + (subject != null ? subject.getName() : "this subject") +
                " and all of its assessments. This cannot be undone.").setPositiveButton("Delete", (dialog, which) -> {
                    repository.deleteSubject(subjectId);
                    finish();
        }).setNegativeButton("Cancel", null).show();
    }
}
