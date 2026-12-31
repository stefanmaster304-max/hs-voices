package com.hsvoices.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.LinearLayout;
import android.widget.Toast;

/**
 * Main interface: only two options, per Jardel's alignment.
 * Everything else (voice, volume, rate, pitch, sample, emojis,
 * dictionaries, updates) lives in Settings.
 */
public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!Prefs.welcomeSeen(this)) {
            startActivity(new Intent(this, WelcomeActivity.class));
            finish();
            return;
        }
        setTitle("HS Voices");
        LinearLayout content = Ui.column(this);
        content.addView(Ui.text(this, "HS Voices", 26));
        content.addView(Ui.button(this, "Configurações",
                v -> startActivity(new Intent(this, SettingsActivity.class))));
        content.addView(Ui.button(this,
                "Ir às configurações de texto para fala do sistema", v -> {
                    try {
                        startActivity(new Intent("com.android.settings.TTS_SETTINGS"));
                    } catch (Exception e) {
                        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                    }
                    Toast.makeText(this,
                            "Escolha HS Voices como mecanismo preferido e a Alice como voz.",
                            Toast.LENGTH_LONG).show();
                }));
        setContentView(Ui.scroll(this, content));
        // Update machinery must NEVER crash the app on open (Moto G /
        // Android 14 crash report, 2026-12-31): each call is isolated.
        try { UpdateManager.maybeRequestNotificationPermission(this); }
        catch (Throwable ignored) {}
        try { UpdateManager.scheduleBackgroundChecks(this); }
        catch (Throwable ignored) {}
        try { UpdateManager.checkOnOpen(this); }
        catch (Throwable ignored) {}
        handleUpdateIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleUpdateIntent(intent);
    }

    private void handleUpdateIntent(Intent intent) {
        if (intent != null && intent.getBooleanExtra("hs_open_update", false)) {
            intent.removeExtra("hs_open_update");
            try { UpdateManager.check(this); } catch (Throwable ignored) {}
        }
    }
}
