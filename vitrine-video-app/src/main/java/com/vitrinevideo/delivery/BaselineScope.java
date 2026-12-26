package com.vitrinevideo.delivery;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Operational boundary of the main APK.  The V17 Beauty screens remain available,
 * but no Beauty template can enter the historical camera/session/render pipeline.
 */
final class BaselineScope {
    private static final Set<String> OPERATIONAL = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4",
            "RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5"
    )));

    private BaselineScope() { }

    static boolean isOperational(String templateId) {
        return templateId != null && OPERATIONAL.contains(templateId);
    }

    static boolean isBeauty(String templateId) {
        return templateId != null && templateId.toUpperCase().startsWith("BEAUTE");
    }

    static void requireOperational(String templateId) throws Exception {
        if (!isOperational(templateId)) {
            throw new Exception("Gabarit non opérationnel dans l’APK principale : " + templateId);
        }
    }

    static Set<String> operationalIds() {
        return OPERATIONAL;
    }
}
