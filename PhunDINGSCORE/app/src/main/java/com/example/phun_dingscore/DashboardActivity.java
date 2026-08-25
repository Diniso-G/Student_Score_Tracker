package com.example.phun_dingscore;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phun_dingscore.adaptor.SubjectAdapter;
import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;
import com.example.phun_dingscore.model.Subject;
import com.example.phun_dingscore.notifications.NotificationHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;


public class DashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvSummary, tvEmptyState;
    private SubjectRepository repository;

    private SubjectAdapter adapter;

    private final ActivityResultLauncher<String> notificationPermissionLancher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {

            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        NotificationHelper.createNotificationChannel(this);

        repository = new SubjectRepository(this);
        recyclerView = findViewById(R.id.recyclerSubjects);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        FloatingActionButton fab = findViewById(R.id.fabAdSubject);

        Button btnSummary = findViewById(R.id.btnSummary);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubjectAdapter(subject -> {
            Intent intent = new Intent(DashboardActivity.this, SubjectDetailActivity.class);
            intent.putExtra(SubjectDetailActivity.EXTRA_SUBJECT_ID, subject.getId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        fab.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, AddSubjectActivity.class)));

        btnSummary.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, SummaryActivity.class);
            startActivity(intent);
        });

        requestNotificationPermissionIfNeeded();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData(){
        List<Subject> subjects = repository.getAllSubjects();
        adapter.setSubjects(subjects, repository);

        tvEmptyState.setVisibility(subjects.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(subjects.isEmpty() ? View.GONE : View.VISIBLE);

        List<Assessment> upcoming = repository.getUpcomingAssessments();

        NotificationHelper.scheduleAllReminders(this);

        int dueSoonCount = 0;
        long weekFromNow = System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000);
        for (Assessment assessment : upcoming) {
            if (assessment.getDueDateMillis() != null && assessment.getDueDateMillis() <= weekFromNow) {
                dueSoonCount++;
            }
        }

        String summary = subjects.size() + (subjects.size() == 1 ? " subject" : " subjects") +
                " \u00b7 " + dueSoonCount + (dueSoonCount == 1 ? " item" : " items") + " due within 7 days.";
        tvSummary.setText(summary);

    }

    private void requestNotificationPermissionIfNeeded(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLancher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }
}