package com.cart3r.fcmobileoverlay;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQUEST_NOTIFICATIONS = 41;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showHome();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, dp(8), 0, dp(8));
        return t;
    }

    private void showHome() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(24), dp(36), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(13, 18, 27));

        TextView title = label("FC MOBILE OVERLAY", 25, Color.rgb(239, 195, 83));
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = label(
            "CART3R.JAILBREAK  •  ANDROID EDITION\n\n" +
            "A floating, draggable demo dashboard.\n" +
            "Currency figures are examples only; this app does not read or modify EA account balances.",
            15, Color.WHITE);
        root.addView(subtitle);

        Button start = new Button(this);
        start.setText("ACTIVATE FLOATING MENU");
        start.setOnClickListener(v -> activateOverlay());
        root.addView(start);

        Button stop = new Button(this);
        stop.setText("STOP FLOATING MENU");
        stop.setOnClickListener(v ->
            stopService(new Intent(this, OverlayService.class)));
        root.addView(stop);

        TextView note = label(
            "First activation: allow “Display over other apps” in Android settings. " +
            "A persistent notification is used while the overlay is running.",
            12, Color.LTGRAY);
        root.addView(note);

        setContentView(root);
    }

    private void activateOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Intent permission = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
            startActivity(permission);
            Toast.makeText(this, "Enable Display over other apps, then return and tap Activate.", Toast.LENGTH_LONG).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
            return;
        }

        startOverlayService();
    }

    private void startOverlayService() {
        Intent service = new Intent(this, OverlayService.class);
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(service);
        } else {
            startService(service);
        }
        Toast.makeText(this, "Overlay started", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_NOTIFICATIONS) {
            // Notification permission may be denied; the service still attempts to start.
            startOverlayService();
        }
    }
}
