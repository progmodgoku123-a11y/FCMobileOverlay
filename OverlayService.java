package com.cart3r.fcmobileoverlay;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {
    private static final String CHANNEL_ID = "fc_overlay_running";
    private WindowManager windowManager;
    private LinearLayout panel;
    private LinearLayout currencyContent;
    private WindowManager.LayoutParams windowParams;
    private boolean minimized = false;

    private final int bg = Color.rgb(15, 20, 30);
    private final int card = Color.rgb(34, 43, 57);
    private final int gold = Color.rgb(242, 199, 91);

    private int dp(float n) {
        return (int) (n * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startAsForeground();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        if (Build.VERSION.SDK_INT >= 23 && !android.provider.Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }
        createOverlay();
    }

    private void startAsForeground() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID, "FC Mobile Overlay", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Shown while your floating dashboard is active");
            nm.createNotificationChannel(channel);
        }

        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
            ? new Notification.Builder(this, CHANNEL_ID)
            : new Notification.Builder(this);

        Notification notification = builder
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("FC Mobile Overlay is active")
            .setContentText("Tap Stop in the app to close the floating dashboard.")
            .setOngoing(true)
            .build();

        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(7, notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(7, notification);
        }
    }

    private TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(dp(9), dp(9), dp(9), dp(9));
        return t;
    }

    private void createOverlay() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(10), dp(12), dp(10));
        panel.setBackgroundColor(bg);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = makeText("FC MOBILE  ⚽", 16, gold);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, dp(46), 1));
        TextView minimize = makeText("—", 20, Color.WHITE);
        TextView close = makeText("✕", 18, Color.WHITE);
        header.addView(title);
        header.addView(minimize);
        header.addView(close);

        currencyContent = new LinearLayout(this);
        currencyContent.setOrientation(LinearLayout.VERTICAL);
        currencyContent.addView(currencyCard("🪙  COINS", "999,999", gold));
        currencyContent.addView(currencyCard("💎  GEMS", "99,999", Color.rgb(198, 151, 255)));
        currencyContent.addView(currencyCard("⭐  FC POINTS", "9,999", Color.rgb(115, 198, 255)));
        currencyContent.addView(makeText("DEMO VALUES • NOT CONNECTED TO EA", 9, Color.LTGRAY));

        panel.addView(header);
        panel.addView(currencyContent);

        minimize.setOnClickListener(v -> {
            minimized = !minimized;
            currencyContent.setVisibility(minimized ? View.GONE : View.VISIBLE);
            title.setText(minimized ? "FC MOBILE  ⚽  +" : "FC MOBILE  ⚽");
        });
        close.setOnClickListener(v -> stopSelf());

        windowParams = new WindowManager.LayoutParams(
            dp(280),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        windowParams.gravity = Gravity.TOP | Gravity.START;
        windowParams.x = dp(16);
        windowParams.y = dp(120);

        attachDrag(header);
        windowManager.addView(panel, windowParams);
    }

    private View currencyCard(String name, String amount, int accent) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(8), dp(5), dp(8), dp(5));
        box.setBackgroundColor(card);

        TextView label = makeText(name, 12, Color.WHITE);
        TextView value = makeText(amount, 21, accent);
        box.addView(label);
        box.addView(value);

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        box.setLayoutParams(lp);
        return box;
    }

    private void attachDrag(View dragHandle) {
        dragHandle.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = windowParams.x;
                        startY = windowParams.y;
                        downX = event.getRawX();
                        downY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        windowParams.x = startX + (int) (event.getRawX() - downX);
                        windowParams.y = startY + (int) (event.getRawY() - downY);
                        if (panel != null && panel.isAttachedToWindow()) {
                            windowManager.updateViewLayout(panel, windowParams);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        return true;
                }
                return false;
            }
        });
    }

    @Override
    public void onDestroy() {
        if (panel != null && panel.isAttachedToWindow()) {
            windowManager.removeView(panel);
        }
        panel = null;
        stopForeground(true);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
