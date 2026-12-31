package com.hsvoices.app;

import android.app.job.JobParameters;
import android.app.job.JobService;

/**
 * Periodic background update check. Scheduled by
 * UpdateManager.scheduleBackgroundChecks (12 h, persisted, network
 * required); posts at most one notification per new version.
 */
public class UpdateCheckJobService extends JobService {
    @Override
    public boolean onStartJob(JobParameters params) {
        new Thread(() -> {
            UpdateManager.checkInBackground(this);
            jobFinished(params, false);
        }, "hs-update-background").start();
        return true; // work continues on the thread above
    }

    @Override
    public boolean onStopJob(JobParameters params) {
        return true; // reschedule if the system stops us early
    }
}
