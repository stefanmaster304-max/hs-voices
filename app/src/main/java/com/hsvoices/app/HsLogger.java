package com.hsvoices.app;

import android.util.Log;

import com.github.olga_yakovleva.rhvoice.LogLevel;
import com.github.olga_yakovleva.rhvoice.Logger;

public final class HsLogger implements Logger {
    public static final HsLogger INSTANCE = new HsLogger();

    private HsLogger() {}

    @Override
    public void log(String tag, LogLevel level, String message) {
        if (level == LogLevel.ERROR) Log.e(tag, message);
        else if (level == LogLevel.WARNING) Log.w(tag, message);
        else Log.i(tag, message);
    }
}
