package com.vitrinevideo.delivery;

import android.content.Context;

import com.vitrinevideo.app.flow.AppExecutionMode;
import com.vitrinevideo.app.flow.SessionLifecycleManager;

/**
 * Process-wide access to the frozen session owner.
 *
 * DeliveryMainActivity and CaptureActivity run in the same application process.
 * Keeping one manager here avoids two independent in-memory sessions while the
 * frozen manager remains responsible for checkpoints and private capture files.
 */
final class DeliverySession {
    private static SessionLifecycleManager manager;

    private DeliverySession() { }

    static synchronized SessionLifecycleManager get(Context context) {
        if (manager == null) {
            Context application = context.getApplicationContext();
            manager = new SessionLifecycleManager(
                    application.getFilesDir(), AppExecutionMode.REAL_APPLICATION);
            manager.initialize();
            // Persist even a blank/restored identity so a process restart cannot
            // silently allocate a second creation while Web and Capture agree.
            manager.persistActiveCheckpoint();
        }
        return manager;
    }
}
