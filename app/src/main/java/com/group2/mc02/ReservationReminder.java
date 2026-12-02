package com.group2.mc02;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

// Creates the notification channel and sets the alarm for a reservation reminder
public class ReservationReminder {

    public static final String CHANNEL_ID = "reservation_reminders";
    public static final String EXTRA_NAME = "REMINDER_RESTAURANT_NAME";
    public static final String EXTRA_TIME = "REMINDER_TIME_TEXT";
    public static final String EXTRA_REMINDER_ID = "REMINDER_ID";

    // On newer Android the reminder can be at most this many minutes late
    public static final int WINDOW_MINUTES = 10;

    // How long before the reservation we remind the user
    public static final int MINUTES_BEFORE = 60;

    // Notification channels only exist on Android 8 and up
    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Reservation reminders", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Reminds you before your restaurant reservations");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    // date looks like 2026-12-05, time looks like 14:30
    // canScheduleExactAlarms() is checked before the exact alarm, lint just can't tell
    @SuppressLint("MissingPermission")
    public static void schedule(Context context, int restaurantId, String restaurantName,
                                String date, String time) {
        createChannel(context);
        try {
            String[] d = date.split("-");
            String[] t = time.split(":");
            Calendar reservation = Calendar.getInstance();
            reservation.set(Integer.parseInt(d[0]), Integer.parseInt(d[1]) - 1,
                    Integer.parseInt(d[2]), Integer.parseInt(t[0]), Integer.parseInt(t[1]), 0);
            reservation.set(Calendar.MILLISECOND, 0);

            long now = System.currentTimeMillis();
            long triggerAt = reservation.getTimeInMillis() - MINUTES_BEFORE * 60 * 1000L;
            if (triggerAt <= now) {
                // The reminder time already passed, so remind in 10 seconds
                triggerAt = now + 10 * 1000L;
            }

            String niceTime = new SimpleDateFormat("h:mm a", Locale.US)
                    .format(reservation.getTime());

            // Each reservation gets its own id, so 2 bookings at the same place both get reminded
            int reminderId = (restaurantId + " " + date + " " + time).hashCode();

            Intent intent = new Intent(context, ReminderReceiver.class);
            intent.putExtra(RestaurantDetailActivity.RESTAURANT_ID_KEY, restaurantId);
            intent.putExtra(EXTRA_REMINDER_ID, reminderId);
            intent.putExtra(EXTRA_NAME, restaurantName);
            intent.putExtra(EXTRA_TIME, niceTime);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(context, reminderId,
                    intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            AlarmManager alarmManager =
                    (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

            // setAndAllowWhileIdle let Android push the alarm up to an hour late,
            // so the reminder could show up right at the reservation time.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent);
            } else {
                // Android 12+ without exact alarms: it can still be late, but at most 10 minutes
                alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAt,
                        WINDOW_MINUTES * 60 * 1000L, pendingIntent);
            }
        } catch (Exception e) {
            // If anything is wrong with the date or time, skip the reminder instead of crashing
        }
    }
}