package com.simats.lungsapp.receivers;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationCompat;

import com.simats.lungsapp.MainActivity;
import com.simats.lungsapp.R;
import com.simats.lungsapp.utils.NotificationHelper;

/**
 * Receives the daily alarm and shows a breathing training reminder notification.
 */
public class ReminderReceiver extends BroadcastReceiver {

    private static final String[] MESSAGES = {
            "Time for your breathing exercises! 🫁",
            "Don't forget your daily breathing training! 💪",
            "Your lungs need attention — start a session now! 🌬️",
            "Keep your streak! Practice breathing today. 🔥",
            "A few minutes of breathing can make a big difference! ✨"
    };

    @Override
    public void onReceive(Context context, Intent intent) {
        // Ensure channel exists
        NotificationHelper.createNotificationChannel(context);

        // Pick a random message
        String message = MESSAGES[(int) (Math.random() * MESSAGES.length)];

        // Tap notification → open the app
        Intent openApp = new Intent(context, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_lungs)
                .setContentTitle("BreathSpiro")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NotificationHelper.REMINDER_REQUEST_CODE, builder.build());
        }
    }
}
