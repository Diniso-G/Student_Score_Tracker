package com.example.phun_dingscore;

import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;
import com.example.phun_dingscore.model.Subject;

import java.util.Calendar;
import java.util.List;

public class SummaryActivity extends AppCompatActivity {
    private TextView tvSummaryStats, tvUpcoming, tvMessage;

    private SubjectRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_summary);

        repository = new SubjectRepository(this);

        tvSummaryStats = findViewById(R.id.tvSummaryStats);
        tvUpcoming = findViewById(R.id.tvUpcoming);
        tvMessage = findViewById(R.id.tvMessage);

        generateSummary();
    }

    private void generateSummary() {
        List<Subject> subjects = repository.getAllSubjects();
        List<Assessment> assessments = repository.getUpcomingAssessments();

        int totalAssessments = repository.getUpcomingAssessments().size();

        int completed = 0;
        int dueToday = 0;
        int dueWithinSevenDays = 0;

        Calendar today = Calendar.getInstance();

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        long todayMillis = today.getTimeInMillis();
        long sevenDaysMillis = todayMillis + (7L * 24L * 60L * 60L * 1000L);

        for (Subject subject : subjects) {
            List<Assessment> subjectAssessments = repository.getAssessmentsForSubject(subject.getId());
            for (Assessment assessment : subjectAssessments) {
                if (assessment.isCompleted()) completed++;

                if (assessment.getDueDateMillis() == null) continue;

                long due = assessment.getDueDateMillis();
                if (due >= todayMillis && due < todayMillis + (24L * 60L * 60L * 1000L)) dueToday++;

                if (due >= todayMillis && due <= sevenDaysMillis && !assessment.isCompleted()) dueWithinSevenDays++;
            }
        }

        String stats = subjects.size() + (subjects.size() == 1 ? " subject" : " subjects") + "\n\n" + totalAssessments + (totalAssessments == 1 ? " assessment" : " assessments") + "\n\n" + completed + " assessments completed" + "\n\n" + dueToday + (dueToday == 1 ? " assessment due today" : " assessments due today") + "\n\n" + dueWithinSevenDays + (dueWithinSevenDays == 1 ? " assessment due within 7 days" : " assessments due within 7 days");

        tvSummaryStats.setText(stats);
        generateUpcomingText(assessments);
        generateMessage(subjects, dueToday, dueWithinSevenDays);
    }

    private void generateUpcomingText(List<Assessment> assessments) {
        if (assessments.isEmpty()) {
            tvUpcoming.setText("You have no upcoming assessments");
            return;
        }

        StringBuilder builder = new StringBuilder();
        builder.append("Upcomming Assessments\n\n");

        for (Assessment assessment : assessments) {
            if (assessment.getDueDateMillis() == null) continue;

            builder.append("* ").append(assessment.getName()).append("\n");
            builder.append(" Due: ").append(android.text.format.DateFormat.format("dd MMM yyyy", assessment.getDueDateMillis())).append("\n\n");
        }

        tvUpcoming.setText(builder.toString());
    }

    private void generateMessage(List<Subject> subjects, int dueToday, int dueWithinSevenDays) {
        String message;

        if (subjects.isEmpty()) {
            message = "Add your subjects and assessments to start tracking your progress.";
        } else if (dueToday > 0) {
            message = "You have an assessment due today. " + "Focus on completing what is most important first.";
        } else if (dueWithinSevenDays > 0) {
            message = "You have an assessment coming up this week. " + "Keep working consistently so you are ready before the deadlines.";
        } else {
            message = "You're currently clear of immediate deadlines. " + "This is a good opportunity to stay ahead and prepare early.";
        }

        tvMessage.setText(message);
    }
}
