package com.example.phun_dingscore;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.phun_dingscore.adaptor.SubjectAdapter;
import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Subject;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;


public class DashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvSummary, tvEmptyState;
    private SubjectRepository repository;

    private SubjectAdapter adapter;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        repository = new SubjectRepository(this);
        recyclerView = findViewById(R.id.recyclerSubjects);
        tvSummary = findViewById(R.id.tvSummary);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        FloatingActionButton fab = findViewById(R.id.fabAdSubject);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        //adapter = new SubjectAdapter(subject -> {
            //Intent intent = Intent(DashboardActivity.this, SubjectDetail)
        //})

        fab.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, AddSubjectActivity.class)));


    }

    @Override
    protected void onResume() {
        super.onResume();
        //loadData();
    }

    private void loadData(){

    }
}