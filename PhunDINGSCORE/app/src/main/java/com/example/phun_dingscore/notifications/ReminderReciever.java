package com.example.phun_dingscore.notifications;

import android.Manifest;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.phun_dingscore.R;
import com.example.phun_dingscore.SubjectDetailActivity;
import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;

import java.util.Calendar;

public class ReminderReciever extends BroadcastReceiver {
    public static final String EXTRA_ASSESSMENT_ID = "assessment_id";
    public static final String EXTRA_ASSESSMENT_NAME = "assessment_name";
    public static final String EXTRA_SUBJECT_ID = "subject_id";

    @Override
    public void onReceive(Context context, Intent intent) {
        long assessmentId = intent.getLongExtra(EXTRA_ASSESSMENT_ID, -1);
        long subjectId = intent.getLongExtra(EXTRA_SUBJECT_ID, -1);
        String name = intent.getStringExtra(EXTRA_ASSESSMENT_NAME);
        if (name == null) name = "An assessment";

        SubjectRepository repository = new SubjectRepository(context);
        Assessment assessment = repository.getAssessment(assessmentId);

        if (assessment == null) return;
        if (assessment.isCompleted()) return;

        Intent openIntent = new Intent(context, SubjectDetailActivity.class);
        openIntent.putExtra(SubjectDetailActivity.EXTRA_SUBJECT_ID, subjectId);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent contentIntent = PendingIntent.getActivity(context, (int) assessmentId, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long now = System.currentTimeMillis();
        long dueDate = assessment.getDueDateMillis() == null ? now : assessment.getDueDateMillis();

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar due = Calendar.getInstance();
        due.setTimeInMillis(dueDate);
        due.set(Calendar.HOUR_OF_DAY, 0);
        due.set(Calendar.MINUTE, 0);
        due.set(Calendar.SECOND, 0);
        due.set(Calendar.MILLISECOND, 0);

        long difference = due.getTimeInMillis() - today.getTimeInMillis();
        long daysRemaning = difference / (24L * 60L * 60L * 1000L);

        String title, message;

        if (daysRemaning <= 0) {
            title = "Due today: " + name;
            message = "This assessment is due today. Make sure you're ready.";
        } else  if (daysRemaning == 1) {
            title = "Due tomorrow: " + name;
            message = "Your assessment is tommorow. Keep preparing.";
        } else  if (daysRemaning <= 7) {
            title = "Assessment coming up: " + name;
            message = "Your assessment is in " + daysRemaning + " days.";
        } else  if (daysRemaning <= 14) {
            title = "Assessment reminder: " + name;
            message = "Your assessment is coming up in " + daysRemaning + " days.";
        } else {
            title = "Upcoming assessment: " + name;
            message = "Your assessment is still " + daysRemaning + " days away. Start preparing early.";
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification).setContentTitle(title).setContentText(message).setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).setContentIntent(contentIntent);

        boolean canPost = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;

        if (canPost) {
            NotificationManagerCompat.from(context).notify((int) assessmentId, builder.build());
        }
        NotificationHelper.scheduleOrCancelReminder(context, assessment);
    }
}
