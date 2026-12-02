package com.group2.mc02;
import android.Manifest;
import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

// Runs when the alarm goes off, then shows the notification
public class ReminderReceiver extends BroadcastReceiver {

    @SuppressLint("MissingPermission")
    @Override
    public void onReceive(Context context, Intent intent) {
        ReservationReminder.createChannel(context);

        // On Android 13+ the user has to allow notifications
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        int restaurantId = intent.getIntExtra(RestaurantDetailActivity.RESTAURANT_ID_KEY, 0);
        String name = intent.getStringExtra(ReservationReminder.EXTRA_NAME);
        String time = intent.getStringExtra(ReservationReminder.EXTRA_TIME);
        int reminderId = intent.getIntExtra(ReservationReminder.EXTRA_REMINDER_ID, restaurantId);

        // Tapping the notification opens that restaurant
        Intent open = new Intent(context, RestaurantDetailActivity.class);
        open.putExtra(RestaurantDetailActivity.RESTAURANT_ID_KEY, restaurantId);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent tap = PendingIntent.getActivity(context, reminderId, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, ReservationReminder.CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_popup_reminder)
                        .setContentTitle("Reservation reminder")
                        .setContentText("Your table at " + name + " is at " + time)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(tap)
                        .setAutoCancel(true);

        NotificationManagerCompat.from(context).notify(reminderId, builder.build());
    }
}