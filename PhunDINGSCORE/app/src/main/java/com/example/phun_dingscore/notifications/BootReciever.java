package com.example.phun_dingscore.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.phun_dingscore.data.SubjectRepository;
import com.example.phun_dingscore.model.Assessment;

import java.util.List;

public class BootReciever extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        NotificationHelper.createNotificationChannel(context);

        SubjectRepository repo = new SubjectRepository(context);
        List<Assessment> pending = repo.getAllPendingAssessmentsWithDueDates();
        for (Assessment assessment : pending) {
            NotificationHelper.scheduleOrCancelReminder(context, assessment);
        }
    }
}
