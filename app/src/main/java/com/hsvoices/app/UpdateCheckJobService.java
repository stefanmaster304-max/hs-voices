package com.hsvoices.app;

import android.app.job.JobParameters;
import android.app.job.JobService;

/**
 * Periodic background update check. Scheduled by
 * UpdateManager.scheduleBackgroundChecks (12 h, persisted, network
 * required); posts at most one notification per new version.
 * Hardened 2026-12-31: a failure here must never crash the app/TTS.
 */
public class UpdateCheckJobService extends JobService {
    @Override
    public boolean onStartJob(JobParameters params) {
        try {
            new Thread(() -> {
                try {
                    UpdateManager.checkInBackground(this);
                } catch (Throwable ignored) {
                } finally {
                    try { jobFinished(params, false); } catch (Throwable ignored) {}
                }
            }, "hs-update-background").start();
            return true; // work continues on the thread above
        } catch (Throwable t) {
            return false;
        }
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true; // reschedule if the system stops us early
    }
}
