package com.example.phun_dingscore.notifications;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class NotificationHelper {
    public static final String CHANNEL_ID = "phunding_reminders";

    private static final int QUIET_START = 18;
    private static final int QUIET_END = 8;

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Assignment and exam reminders", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Reminders for upcoming assignments, tests and exams.");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    public static void scheduleAllReminders(Context context){
        SubjectRepository repository = new SubjectRepository(context);

        List<Assessment> assessments = repository.getAllPendingAssessmentsWithDueDates();

        for (Assessment assessment : assessments) {
            scheduleOrCancelReminder(context,assessment);
        }
    }

    public static void scheduleOrCancelReminder(Context context, Assessment assessment) {
        cancelReminder(context, assessment.getId());

        if (assessment.isCompleted() || assessment.getDueDateMillis() == null) return;

        //long triggerAt = reminderTimeFor(assessment.getDueDateMillis());
        long dueDate = assessment.getDueDateMillis();
        long now = System.currentTimeMillis();
        //if (triggerAt <= System.currentTimeMillis()) return;

        Calendar today = Calendar.getInstance();
        Calendar due = Calendar.getInstance();

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        due.setTimeInMillis(dueDate);
        due.set(Calendar.HOUR_OF_DAY, 0);
        due.set(Calendar.MINUTE, 0);
        due.set(Calendar.SECOND, 0);
        due.set(Calendar.MILLISECOND, 0);

        if (due.before(today)) return;

        long difference = due.getTimeInMillis() - today.getTimeInMillis();
        long daysRemaining = difference / (24L * 60L * 60L * 1000L);

        //if (due.get(Calendar.YEAR) < today.get(Calendar.YEAR) || (due.get(Calendar.YEAR) == today.get(Calendar.YEAR) && due.get(Calendar.DAY_OF_YEAR) < today.get(Calendar.DAY_OF_YEAR))) return;

        List<Integer> hours = getRemainingHours(daysRemaining);
        for (int dayOffset = 0; dayOffset <= daysRemaining; dayOffset++) {
            for (int i = 0; i < hours.size(); i++) {
                long reminderTime = createReminderTime(dayOffset, hours.get(i));

                if (reminderTime <= now) continue;

                reminderTime = moveOutOfQuietHours(reminderTime);

                if (reminderTime > now) {
                    scheduleAlarm(context, assessment, reminderTime, dayOffset, i);
                }
            }
        }
    }

    private static List<Integer> getRemainingHours(long daysRemaining) {
        List<Integer> hours = new ArrayList<>();
/*
        Calendar today = Calendar.getInstance();
        Calendar due = Calendar.getInstance();

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        due.setTimeInMillis(dueDate);
        due.set(Calendar.HOUR_OF_DAY, 0);
        due.set(Calendar.MINUTE, 0);
        due.set(Calendar.SECOND, 0);
        due.set(Calendar.MILLISECOND, 0);

        //long now = System.currentTimeMillis();
        //long difference = dueDate - now;
        long difference = due.getTimeInMillis() - today.getTimeInMillis();
        long daysRemaining = difference / (24L * 60L * 60L * 1000L);
*/
        if (daysRemaining <= 1) {
            hours.add(8);
            hours.add(13);
            hours.add(17);
        } else if (daysRemaining <= 7) {
            hours.add(9);
            hours.add(16);
            hours.add(17);
        } else if (daysRemaining <= 14) {
            hours.add(9);
            hours.add(16);
            hours.add(17);
        } else {
            hours.add(9);
            hours.add(16);
        }

        return hours;
    }

    private static long createReminderTime(int dayOffset, int hour) {
        //Calendar calendar = Calendar.getInstance();
        //calendar.setTimeInMillis(dueDate);

        //long now = System.currentTimeMillis();
/*        Calendar now = Calendar.getInstance();
        Calendar due = Calendar.getInstance();
        due.setTimeInMillis(dueDate);

        Calendar reminder = Calendar.getInstance();

        Calendar today = Calendar.getInstance();
        Calendar dueDay = Calendar.getInstance();

        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        dueDay.setTimeInMillis(dueDate);
        dueDay.set(Calendar.HOUR_OF_DAY, 0);
        dueDay.set(Calendar.MINUTE, 0);
        dueDay.set(Calendar.SECOND, 0);
        dueDay.set(Calendar.MILLISECOND, 0);

        long difference = dueDay.getTimeInMillis() - today.getTimeInMillis();

        long daysRemaining = difference / (24L * 60L * 60L * 1000L);


        Calendar reminder;

        if (daysRemaining > 14) {
            reminder = Calendar.getInstance();
            reminder.add(Calendar.DAY_OF_YEAR, 7);
        } else {
            reminder = (Calendar) due.clone();
        }
*/

        Calendar reminder = Calendar.getInstance();

        reminder.add(Calendar.DAY_OF_YEAR, dayOffset);
/*
        if (daysRemaining <= 1) {
            reminder = Calendar.getInstance();
            reminder.setTimeInMillis(dueDate);
        } else if (daysRemaining <= 7) {
            reminder = Calendar.getInstance();
        } else {
            reminder = Calendar.getInstance();
        }
*/
        reminder.set(Calendar.HOUR_OF_DAY, hour);
        reminder.set(Calendar.MINUTE, 0);
        reminder.set(Calendar.SECOND, 0);
        reminder.set(Calendar.MILLISECOND, 0);

        return reminder.getTimeInMillis();
    }

    private static long moveOutOfQuietHours(long time) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(time);

        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if (hour >= QUIET_START || hour < QUIET_END) {
            if (hour >= QUIET_START) {
                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }
            calendar.set(Calendar.HOUR_OF_DAY, QUIET_END);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
        }
        return  calendar.getTimeInMillis();
    }

    private  static void scheduleAlarm(Context context, Assessment assessment, long triggerAt, int dayOffset, int reminderIndex) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        PendingIntent pendingIntent = buildPendingIntent(context, assessment, dayOffset, reminderIndex);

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

        for (int day = 0; day <= 365; day++) {
            for (int i = 0; i < 3; i++){

                PendingIntent pendingIntent = PendingIntent.getBroadcast(context, requestCodeFor(assessmentId, day, i), new Intent(context, ReminderReciever.class), PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);

                if (pendingIntent != null) {
                    alarmManager.cancel(pendingIntent);
                    pendingIntent.cancel();
                }
            }
        }
    }

    private static PendingIntent buildPendingIntent(Context context, Assessment assessment, int dayOffset, int reminderIndex){
        Intent intent = new Intent(context, ReminderReciever.class);
        intent.putExtra(ReminderReciever.EXTRA_ASSESSMENT_ID, assessment.getId());
        intent.putExtra(ReminderReciever.EXTRA_ASSESSMENT_NAME, assessment.getName());
        intent.putExtra(ReminderReciever.EXTRA_SUBJECT_ID, assessment.getSubjectId());
        int requestCode = requestCodeFor(assessment.getId(), dayOffset, reminderIndex);
        return PendingIntent.getBroadcast(context, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static int requestCodeFor(long assessmentId, int dayOffset, int reminderIndex) {
        return (int) (assessmentId * 1000 + dayOffset * 10 + reminderIndex);
    }

    private static long reminderTimeFor(long dueDateMillis) {
       /* Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(dueDateMillis);
        cal.add(Calendar.DAY_OF_YEAR, -REMINDER_DAYS_BEFORE);
        cal.set(Calendar.HOUR_OF_DAY, REMINDER_HOUR);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis() + (60 * 1000);*/
        return System.currentTimeMillis() + (60 * 1000);

    }
}
