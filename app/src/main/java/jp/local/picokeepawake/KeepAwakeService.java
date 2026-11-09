package jp.local.picokeepawake;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

public final class KeepAwakeService extends Service {
    private static final String CHANNEL_ID = "keep_awake";
    private static final int NOTIFICATION_ID = 1;
    private static final long WAKE_INTERVAL_MS = 2_000L;
    private static final long WAKE_DURATION_MS = 1_000L;

    private static volatile boolean running;
    private static Runnable stateListener;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock screenWakeLock;

    private final Runnable wakePulse = new Runnable() {
        @Override
        public void run() {
            if (screenWakeLock != null) {
                screenWakeLock.acquire(WAKE_DURATION_MS);
            }
            handler.postDelayed(this, WAKE_INTERVAL_MS);
        }
    };

    public static boolean isRunning() {
        return running;
    }

    static void setStateListener(Runnable listener) {
        stateListener = listener;
    }

    private static void setRunning(boolean value) {
        running = value;
        if (stateListener != null) {
            stateListener.run();
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();

        PowerManager powerManager = (PowerManager) getSystemService(POWER_SERVICE);
        int flags = PowerManager.SCREEN_BRIGHT_WAKE_LOCK
                | PowerManager.ACQUIRE_CAUSES_WAKEUP;
        screenWakeLock = powerManager.newWakeLock(flags, getPackageName() + ":screen-pulse");
        screenWakeLock.setReferenceCounted(false);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIFICATION_ID, createNotification());
        handler.removeCallbacks(wakePulse);
        handler.post(wakePulse);
        setRunning(true);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(wakePulse);
        if (screenWakeLock != null && screenWakeLock.isHeld()) {
            screenWakeLock.release();
        }
        screenWakeLock = null;
        setRunning(false);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel),
                NotificationManager.IMPORTANCE_LOW);
        channel.setDescription(getString(R.string.notification_channel_description));
        getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    private Notification createNotification() {
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        return new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(getString(R.string.notification_text))
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setCategory(Notification.CATEGORY_SERVICE)
                .build();
    }
}
