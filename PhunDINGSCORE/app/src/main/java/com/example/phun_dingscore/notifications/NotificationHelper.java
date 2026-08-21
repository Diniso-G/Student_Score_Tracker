package com.example.phun_dingscore.notifications;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.phun_dingscore.model.Assessment;

import java.util.Calendar;

public class NotificationHelper {
    public static final String CHANNEL_ID = "phunding_reminders";

    private static final int REMINDER_DAYS_BEFORE = 1;
    private static final int REMINDER_HOUR = 9;

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Assignment and exam reminders", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("reminders fro upcoming assignments, tests and exams.");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    public static void scheduleOrCancelReminder(Context context, Assessment assessment) {
        cancelReminder(context, assessment.getId());

        if (assessment.isCompleted() || assessment.getDueDateMillis() == null) return;

        long triggerAt = reminderTimeFor(assessment.getDueDateMillis());
        if (triggerAt <= System.currentTimeMillis()) return;

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        PendingIntent pendingIntent = buildPendingIntent(context, assessment);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
        }
    }

    public static void cancelReminder(Context context, long assessmentId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCodeFor(assessmentId), new Intent(context, ReminderReciever.class), PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);

        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent);
            pendingIntent.cancel();
        }
    }

    private static PendingIntent buildPendingIntent(Context context, Assessment assessment){
        Intent intent = new Intent(context, ReminderReciever.class);
        intent.putExtra(ReminderReciever.EXTRA_ASSESSMENT_ID, assessment.getId());
        intent.putExtra(ReminderReciever.EXTRA_ASSESSMENT_NAME, assessment.getName());
        intent.putExtra(ReminderReciever.EXTRA_SUBJECT_ID, assessment.getSubjectId());
        return PendingIntent.getBroadcast(context, requestCodeFor(assessment.getId()), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static int requestCodeFor(long assessmentId) {
        return (int) assessmentId;
    }

    private static long reminderTimeFor(long dueDateMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dueDateMillis);
        cal.add(Calendar.DAY_OF_YEAR, -REMINDER_DAYS_BEFORE);
        cal.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();

    }
}
