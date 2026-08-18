package com.example.phun_dingscore.util;

import android.text.format.DateFormat;

import java.util.Calendar;

public class DateFormatUtil {
    public static String formatDate(long millis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(millis);
        return DateFormat.format("EEE, d MMM yyyy", cal).toString();
    }

    public static int daysUntil(long millis) {
        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(millis);
        clearTime(target);

        Calendar today = Calendar.getInstance();
        clearTime(today);

        long diff = target.getTimeInMillis() - today.getTimeInMillis();
        return (int) (diff / (24L * 60 * 60 * 1000));
    }

    private static void clearTime(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }
}
