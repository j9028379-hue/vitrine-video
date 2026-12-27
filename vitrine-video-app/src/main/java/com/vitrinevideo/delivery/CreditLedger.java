package com.vitrinevideo.delivery;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Local demonstration ledger: three gift credits, one per rendered video.
 * This is not a payment provider and never claims a server transaction.
 */
final class CreditLedger {
    enum Status { RESERVED, FREE, PENDING, NO_CREDIT, ERROR }

    private static final String PREFS = "delivery_credits_v1";
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{8,80}");
    private final SharedPreferences preferences;
    private final Set<String> pending = new HashSet<>();

    CreditLedger(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        pending.clear();
    }

    synchronized Status begin(String videoId) {
        if (!valid(videoId)) return Status.ERROR;
        if (pending.contains(videoId)) return Status.PENDING;
        if (unlocked().contains(videoId)) {
            // Repeat exports are free, but still need the same single-flight
            // guard and completion/cancellation path as a paid export.
            pending.add(videoId);
            return Status.FREE;
        }
        if (credits() - reservedCount() <= 0) return Status.NO_CREDIT;
        pending.add(videoId);
        return Status.RESERVED;
    }

    /** Complete exactly once. A cancelled/failed output never decrements credits. */
    synchronized boolean complete(String videoId, boolean success) {
        if (!valid(videoId) || !pending.remove(videoId)) return false;
        if (!success) return true;
        Set<String> unlocked = unlocked();
        if (!unlocked.contains(videoId)) {
            int remaining = credits();
            if (remaining <= 0) return false;
            remaining -= 1;
            preferences.edit().putInt("credits", remaining).commit();
            unlocked.add(videoId);
            preferences.edit().putString("unlocked", new JSONArray(unlocked).toString()).commit();
        }
        return true;
    }

    synchronized void cancel(String videoId) { pending.remove(videoId); }
    synchronized int credits() { return Math.min(3, Math.max(0, preferences.getInt("credits", 3))); }
    synchronized boolean unlocked(String videoId) { return unlocked().contains(videoId); }

    private int reservedCount() {
        Set<String> unlocked = unlocked();
        int count = 0;
        for (String videoId : pending) if (!unlocked.contains(videoId)) count += 1;
        return count;
    }

    private Set<String> unlocked() {
        Set<String> result = new HashSet<>();
        String value = preferences.getString("unlocked", "[]");
        try {
            JSONArray array = new JSONArray(value);
            for (int i = 0; i < array.length(); i++) result.add(array.getString(i));
        } catch (Exception ignored) { }
        return result;
    }

    private static boolean valid(String value) {
        return value != null && ID.matcher(value).matches();
    }
}
