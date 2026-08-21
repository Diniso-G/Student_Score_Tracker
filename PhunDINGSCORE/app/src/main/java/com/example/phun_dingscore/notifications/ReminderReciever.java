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

        Intent openIntent = new Intent(context, SubjectDetailActivity.class);
        openIntent.putExtra(SubjectDetailActivity.EXTRA_SUBJECT_ID, subjectId);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent contentIntent = PendingIntent.getActivity(context, (int) assessmentId, openIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification).setContentTitle("Due soon: " + name).setContentText("Tap to open this subject and check what is needed.").setPriority(NotificationCompat.PRIORITY_HIGH).setAutoCancel(true).setContentIntent(contentIntent);

        boolean canPost = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED;

        if (canPost) {
            NotificationManagerCompat.from(context).notify((int) assessmentId, builder.build());
        }
    }
}
