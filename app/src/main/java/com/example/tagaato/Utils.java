package com.example.tagaato;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Utils {
    public static long parseDateToMillis(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date date = sdf.parse(dateStr);
            return date.getTime();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public static boolean isToday(long time) {
        Calendar cal = Calendar.getInstance();
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        cal.setTimeInMillis(time);
        return cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
    }

    public static boolean isThisWeek(long time) {
        Calendar cal = Calendar.getInstance();
        Calendar today = Calendar.getInstance();

        cal.setTimeInMillis(time);
        return cal.get(Calendar.WEEK_OF_YEAR) == today.get(Calendar.WEEK_OF_YEAR) &&
                cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                !isToday(time);
    }

    public static boolean isLastWeek(long time) {
        Calendar cal = Calendar.getInstance();
        Calendar today = Calendar.getInstance();

        today.add(Calendar.WEEK_OF_YEAR, -1);

        cal.setTimeInMillis(time);
        return cal.get(Calendar.WEEK_OF_YEAR) == today.get(Calendar.WEEK_OF_YEAR) &&
                cal.get(Calendar.YEAR) == today.get(Calendar.YEAR);
    }
}
