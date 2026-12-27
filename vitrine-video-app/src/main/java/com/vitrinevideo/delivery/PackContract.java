package com.vitrinevideo.delivery;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Pack metadata read from the generated contract, never from V17 aliases. */
final class PackContract {
    private PackContract() { }

    static final class Contract {
        final String formatId;
        final String templateId;
        final String version;
        final String asset;
        final String sha256;
        final JSONArray durations;
        final JSONArray fields;

        Contract(JSONObject object, String formatId) throws JSONException {
            this.formatId = formatId;
            this.templateId = object.getString("templateId");
            this.version = object.getString("version");
            this.asset = object.getString("asset");
            this.sha256 = object.getString("packSha256");
            this.durations = object.getJSONArray("durations");
            this.fields = object.getJSONArray("fields");
            if (durations.length() != 4) throw new JSONException("four scene durations are required");
        }

        int durationSec(int scene) throws JSONException {
            if (scene < 1 || scene > 4) throw new JSONException("invalid scene");
            int value = durations.getInt(scene - 1);
            if (value <= 0) throw new JSONException("invalid capture duration");
            return value;
        }

        /** Convert the WebView q-* fields to the exact engine response keys. */
        Map<String, String> responses(JSONObject request) throws JSONException {
            JSONObject supplied = request.optJSONObject("engineFields");
            JSONObject uiFields = request.optJSONObject("fields");
            Map<String, String> result = new HashMap<>();
            for (int i = 0; i < fields.length(); i++) {
                JSONObject field = fields.getJSONObject(i);
                String key = field.getString("engineKey");
                String uiId = field.getString("id");
                String value = "";
                if (supplied != null && supplied.has(key) && !supplied.isNull(key)) {
                    value = supplied.optString(key, "");
                } else if (uiFields != null && uiFields.has(uiId) && !uiFields.isNull(uiId)) {
                    value = uiFields.optString(uiId, "");
                }
                value = value == null ? "" : value.trim();
                boolean required = field.optBoolean("required", false);
                boolean requiredKey = field.optBoolean("requiredKey", false);
                if (required && value.isEmpty()) {
                    throw new JSONException("missing response: " + key);
                }
                if (!value.isEmpty() || requiredKey) result.put(key, value);
            }
            // The pack schemas use additionalProperties=false.  Do not silently
            // forward an unknown engine key supplied by a compromised page.
            if (supplied != null) {
                Iterator<String> keys = supplied.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    if (!hasEngineKey(key)) throw new JSONException("unknown response key: " + key);
                }
            }
            return result;
        }

        private boolean hasEngineKey(String wanted) throws JSONException {
            for (int i = 0; i < fields.length(); i++) {
                if (fields.getJSONObject(i).getString("engineKey").equals(wanted)) return true;
            }
            return false;
        }

        /** Map native engine responses back to the stable WebView q-* field IDs. */
        JSONObject webFields(Map<String, String> responses) throws JSONException {
            JSONObject result = new JSONObject();
            for (int i = 0; i < fields.length(); i++) {
                JSONObject field = fields.getJSONObject(i);
                String engineKey = field.getString("engineKey");
                if (responses.containsKey(engineKey)) {
                    result.put(field.getString("id"), responses.get(engineKey));
                }
            }
            return result;
        }

        /** Copy and verify the exact ZIP asset before handing it to the engine. */
        File copyPackage(Context context, File destination, String requestedSha) throws Exception {
            String expected = sha256(context, asset);
            if (!expected.equals(sha256)) throw new Exception("pack contract hash mismatch");
            if (requestedSha != null && !requestedSha.isEmpty() && !requestedSha.equals(expected)) {
                throw new Exception("pack hash does not match the WebView contract");
            }
            if (destination.isFile() && destination.length() > 0 && expected.equals(sha256(destination))) {
                return destination;
            }
            File parent = destination.getParentFile();
            if (parent != null && !parent.mkdirs() && !parent.isDirectory()) throw new Exception("cannot create package directory");
            File temporary = new File(parent, destination.getName() + ".tmp");
            MessageDigest digest = newDigest();
            try (InputStream input = context.getAssets().open(asset);
                 OutputStream output = new FileOutputStream(temporary)) {
                byte[] buffer = new byte[32 * 1024];
                int count;
                while ((count = input.read(buffer)) >= 0) {
                    if (count == 0) continue;
                    output.write(buffer, 0, count);
                    digest.update(buffer, 0, count);
                }
            }
            String actual = hex(digest.digest());
            if (!actual.equals(expected)) {
                //noinspection ResultOfMethodCallIgnored
                temporary.delete();
                throw new Exception("pack asset hash mismatch");
            }
            if (destination.exists() && !destination.delete()) {
                //noinspection ResultOfMethodCallIgnored
                temporary.delete();
                throw new Exception("cannot replace package asset");
            }
            if (!temporary.renameTo(destination)) {
                //noinspection ResultOfMethodCallIgnored
                temporary.delete();
                throw new Exception("cannot finalize package asset");
            }
            return destination;
        }
    }

    static Contract load(Context context, JSONObject request) throws Exception {
        JSONObject root = new JSONObject(readAsset(context, "pack-contracts.json"));
        JSONObject templates = root.getJSONObject("templates");
        String templateId = request.optString("templateId", "");
        Iterator<String> keys = templates.keys();
        while (keys.hasNext()) {
            String format = keys.next();
            Contract candidate = new Contract(templates.getJSONObject(format), format);
            if (!candidate.templateId.equals(templateId)) continue;
            String requestedAsset = request.optString("packAsset", "");
            String requestedSha = request.optString("packSha256", "");
            if (!requestedAsset.isEmpty() && !requestedAsset.equals(candidate.asset)) {
                throw new Exception("pack asset does not match template");
            }
            if (!requestedSha.isEmpty() && !requestedSha.equals(candidate.sha256)) {
                throw new Exception("pack SHA-256 does not match template");
            }
            // Only the eight approved Commerce/Restauration packages cross this
            // boundary. Beauty remains visible in V17 but is never operational.
            BaselineScope.requireOperational(candidate.templateId);
            // Verify the bytes as well as the metadata on every new session/render.
            if (!sha256(context, candidate.asset).equals(candidate.sha256)) {
                throw new Exception("embedded pack is corrupted");
            }
            return candidate;
        }
        throw new Exception("unknown template: " + templateId);
    }

    static Contract loadForTemplate(Context context, String templateId) throws Exception {
        JSONObject request = new JSONObject();
        request.put("templateId", templateId);
        return load(context, request);
    }

    static String readAsset(Context context, String name) throws Exception {
        try (InputStream input = context.getAssets().open(name);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) >= 0) if (count > 0) output.write(buffer, 0, count);
            return new String(output.toByteArray(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    static String sha256(Context context, String asset) throws Exception {
        MessageDigest digest = newDigest();
        try (InputStream input = context.getAssets().open(asset)) {
            byte[] buffer = new byte[32 * 1024];
            int count;
            while ((count = input.read(buffer)) >= 0) {
                if (count > 0) digest.update(buffer, 0, count);
            }
        }
        return hex(digest.digest());
    }

    static String sha256(File file) throws Exception {
        MessageDigest digest = newDigest();
        try (InputStream input = new FileInputStream(file)) {
            byte[] buffer = new byte[32 * 1024];
            int count;
            while ((count = input.read(buffer)) >= 0) {
                if (count > 0) digest.update(buffer, 0, count);
            }
        }
        return hex(digest.digest());
    }

    private static MessageDigest newDigest() throws Exception {
        return MessageDigest.getInstance("SHA-256");
    }

    private static String hex(byte[] bytes) {
        StringBuilder result = new StringBuilder(bytes.length * 2);
        for (byte value : bytes) result.append(String.format("%02x", value & 0xff));
        return result.toString();
    }
}
