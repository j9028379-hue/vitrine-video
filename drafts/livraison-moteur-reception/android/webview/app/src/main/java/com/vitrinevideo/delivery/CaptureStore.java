package com.vitrinevideo.delivery;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Small durable native session store. It is private to the delivery application. */
final class CaptureStore {
    private static final String PREFS = "delivery_session_v1";
    private final SharedPreferences preferences;

    CaptureStore(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        // Incomplete output reservations are intentionally not restored after death.
        preferences.edit().remove("output_pending").commit();
    }

    synchronized void put(CaptureRecord record) {
        JSONArray array = capturesJson();
        for (int i = 0; i < array.length(); i++) {
            JSONObject current = array.optJSONObject(i);
            if (current != null && current.optInt("scene") == record.scene) {
                try {
                    array.put(i, record.toJson());
                } catch (JSONException error) {
                    throw new IllegalStateException("capture metadata is not serializable", error);
                }
                saveCaptures(array);
                return;
            }
        }
        array.put(record.toJson());
        saveCaptures(array);
    }

    synchronized CaptureRecord get(int scene) {
        JSONArray array = capturesJson();
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.optJSONObject(i);
            if (object != null && object.optInt("scene") == scene) {
                try {
                    CaptureRecord record = CaptureRecord.fromJson(object);
                    if (record != null) return record;
                } catch (Exception ignored) { }
            }
        }
        return null;
    }

    synchronized List<CaptureRecord> all() {
        List<CaptureRecord> result = new ArrayList<>();
        JSONArray array = capturesJson();
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.optJSONObject(i);
            if (object == null) continue;
            try {
                CaptureRecord record = CaptureRecord.fromJson(object);
                if (record != null) result.add(record);
            } catch (Exception ignored) { }
        }
        result.sort(Comparator.comparingInt((CaptureRecord record) -> record.scene));
        return result;
    }

    synchronized void remove(int scene) {
        JSONArray array = capturesJson();
        JSONArray kept = new JSONArray();
        for (int i = 0; i < array.length(); i++) {
            JSONObject object = array.optJSONObject(i);
            if (object == null || object.optInt("scene") != scene) kept.put(object);
        }
        saveCaptures(kept);
    }

    synchronized void clearCaptures() { saveCaptures(new JSONArray()); }

    synchronized void setResponses(Map<String, String> responses) {
        try {
            JSONObject object = new JSONObject();
            for (Map.Entry<String, String> entry : responses.entrySet()) object.put(entry.getKey(), entry.getValue());
            preferences.edit().putString("responses", object.toString()).commit();
        } catch (Exception error) {
            throw new IllegalStateException("responses are not serializable", error);
        }
    }

    synchronized Map<String, String> responses() {
        Map<String, String> result = new HashMap<>();
        String value = preferences.getString("responses", "");
        if (value == null || value.isEmpty()) return result;
        try {
            JSONObject object = new JSONObject(value);
            java.util.Iterator<String> keys = object.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                result.put(key, object.optString(key, ""));
            }
        } catch (Exception ignored) { }
        return result;
    }

    synchronized String creationId() {
        String value = preferences.getString("creation_id", "");
        return value == null ? "" : value;
    }
    synchronized void creationId(String value) { preferences.edit().putString("creation_id", value).commit(); }
    synchronized String templateId() {
        String value = preferences.getString("template_id", "");
        return value == null ? "" : value;
    }
    synchronized void templateId(String value) { preferences.edit().putString("template_id", value).commit(); }

    synchronized void clearAll() {
        preferences.edit().clear().commit();
    }

    private JSONArray capturesJson() {
        try {
            return new JSONArray(preferences.getString("captures", "[]"));
        } catch (Exception ignored) {
            return new JSONArray();
        }
    }

    private void saveCaptures(JSONArray array) {
        preferences.edit().putString("captures", array.toString()).commit();
    }

}
