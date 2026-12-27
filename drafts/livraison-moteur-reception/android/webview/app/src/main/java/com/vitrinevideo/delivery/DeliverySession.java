package com.vitrinevideo.delivery;

import android.content.Context;
import android.content.SharedPreferences;

import com.vitrinevideo.app.flow.AppExecutionMode;
import com.vitrinevideo.app.flow.SessionLifecycleManager;
import com.vitrinevideo.app.flow.TemplateCatalogue;

/**
 * Process-wide access to the frozen session owner.
 *
 * DeliveryMainActivity and CaptureActivity run in the same application process.
 * Keeping one manager here avoids two independent in-memory sessions while the
 * frozen manager remains responsible for checkpoints and private capture files.
 */
final class DeliverySession {
    private static final String PREFS = "delivery_session_v1";
    private static final String TEMPLATE_KEY = "template_id";
    private static SessionLifecycleManager manager;

    private DeliverySession() { }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static void rememberTemplate(Context context, String templateId) {
        if (templateId != null && !templateId.isEmpty()) {
            preferences(context).edit().putString(TEMPLATE_KEY, templateId).apply();
        }
    }

    static synchronized SessionLifecycleManager get(Context context) {
        Context application = context.getApplicationContext();
        if (manager == null) {
            manager = new SessionLifecycleManager(
                    application.getFilesDir(), AppExecutionMode.REAL_APPLICATION);
            boolean restored = manager.initialize();
            String savedTemplate = preferences(application).getString(TEMPLATE_KEY, "");
            // A completed frozen session has no active checkpoint. Restore the
            // last delivery template without touching the frozen manager itself.
            if (!restored && savedTemplate != null
                    && TemplateCatalogue.INSTANCE.isSupported(savedTemplate)
                    && (savedTemplate.startsWith("COMMERCE-") || savedTemplate.startsWith("RESTAURATION-"))
                    && !savedTemplate.equals(manager.getTemplateId())) {
                manager.startNewBlankSession(savedTemplate);
            }
            // Persist even a blank/restored identity so a process restart cannot
            // silently allocate a second creation while Web and Capture agree.
            manager.persistActiveCheckpoint();
        }
        rememberTemplate(application, manager.getTemplateId());
        return manager;
    }
}
