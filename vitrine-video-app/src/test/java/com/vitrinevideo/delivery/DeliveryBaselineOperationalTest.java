package com.vitrinevideo.delivery;

import org.json.JSONObject;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Host-side contract for the surfaces actually shipped by the main APK.
 * This suite does not read the archived pre-V17 fixture and is not a device test.
 */
public final class DeliveryBaselineOperationalTest {
    private static final Set<String> OPERATIONAL = new HashSet<>(Arrays.asList(
            "COMMERCE-T1", "COMMERCE-T2", "COMMERCE-T3", "COMMERCE-T4",
            "RESTAURATION-T1", "RESTAURATION-T2", "RESTAURATION-T3", "RESTAURATION-T5"
    ));

    private static Path projectFile(String relative) {
        Path directory = Paths.get(System.getProperty("user.dir", ".")).toAbsolutePath().normalize();
        for (int depth = 0; depth < 8 && directory != null; depth++) {
            Path candidate = directory.resolve(relative);
            if (Files.exists(candidate)) return candidate;
            directory = directory.getParent();
        }
        throw new IllegalStateException("Project file not found: " + relative);
    }

    private static String readText(Path file) throws Exception {
        // Local Android unit tests compile against the Android API stubs, which
        // do not expose Java 11's Files.readString on every runner.
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }

    private static String sha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] bytes = Files.readAllBytes(file);
        StringBuilder result = new StringBuilder();
        for (byte value : digest.digest(bytes)) result.append(String.format("%02x", value & 0xff));
        return result.toString();
    }

    @Test
    public void operationalScopeIsExactlyEightAndBeautyCannotEnterIt() throws Exception {
        assertEquals(OPERATIONAL, BaselineScope.operationalIds());
        for (String templateId : OPERATIONAL) {
            assertTrue(BaselineScope.isOperational(templateId));
            BaselineScope.requireOperational(templateId);
        }
        for (String templateId : Arrays.asList(
                "BEAUTE-COIFFEUR-T1", "BEAUTE-COIFFEUSE-T2", "BEAUTE-ESTHETICIENNE-T4")) {
            assertFalse(BaselineScope.isOperational(templateId));
            assertTrue(BaselineScope.isBeauty(templateId));
            try {
                BaselineScope.requireOperational(templateId);
                fail("Beauty must not enter the operational pipeline: " + templateId);
            } catch (Exception expected) {
                assertTrue(expected.getMessage().contains("non opérationnel"));
            }
        }
    }

    @Test
    public void productionAssetsContainExactlyEightMatchingPackages() throws Exception {
        Path assets = projectFile("vitrine-video-app/src/main/assets");
        Path packages = assets.resolve("packages");
        List<String> names;
        try (Stream<Path> files = Files.list(packages)) {
            names = files.filter(Files::isRegularFile)
                    .map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".zip"))
                    .sorted()
                    .collect(Collectors.toList());
        }
        Set<String> expected = new HashSet<>(Arrays.asList(
                "COMMERCE-T1-2.0.0.zip", "COMMERCE-T2-1.0.0.zip",
                "COMMERCE-T3-1.0.0.zip", "COMMERCE-T4-1.0.0.zip",
                "RESTAURATION-T1-1.0.0.zip", "RESTAURATION-T2-1.0.0.zip",
                "RESTAURATION-T3-1.0.0.zip", "RESTAURATION-T5-1.0.0.zip"
        ));
        assertEquals(expected, new HashSet<>(names));
        assertEquals(8, names.size());
        assertFalse(names.stream().anyMatch(name -> name.toUpperCase().contains("BEAUTE")));

        JSONObject contracts = new JSONObject(readText(assets.resolve("pack-contracts.json")));
        JSONObject templates = contracts.getJSONObject("templates");
        assertEquals(8, templates.length());
        java.util.Iterator<String> formats = templates.keys();
        while (formats.hasNext()) {
            String format = formats.next();
            JSONObject pack = templates.getJSONObject(format);
            Path zip = assets.resolve(pack.getString("asset"));
            assertTrue(Files.isRegularFile(zip));
            assertEquals(pack.getString("packSha256"), sha256(zip));
        }
    }

    @Test
    public void deliveredHostUsesV17AndOperationalBoundaryWithoutHistoricalAssets() throws Exception {
        String host = readText(projectFile(
                "vitrine-video-app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java"));
        String packContract = readText(projectFile(
                "vitrine-video-app/src/main/java/com/vitrinevideo/delivery/PackContract.java"));
        String gradle = readText(projectFile("vitrine-video-app/build.gradle.kts"));
        Path assets = projectFile("vitrine-video-app/src/main/assets");

        assertTrue(host.contains("file:///android_asset/mockup/v17/etapes/index.html"));
        assertTrue(host.contains("injectBaselineWebAdapter()"));
        assertTrue(host.contains("pack-contracts.js"));
        assertTrue(host.contains("livraison-moteur-native.js"));
        assertTrue(host.contains("livraison-moteur-adapter.js"));
        assertTrue(packContract.contains("BaselineScope.requireOperational(candidate.templateId)"));
        assertFalse(gradle.contains("test-fixtures/historical-app-assets"));
        assertFalse(Files.exists(assets.resolve("mockup/vitrine-video-maquette.html")));
        assertFalse(Files.exists(assets.resolve("mockup/android-bridge.js")));
        assertFalse(Files.exists(assets.resolve("mockup/android-host.css")));
    }

    @Test
    public void captureBackUsesDispatcherAndManagerOwnedReviewTake() throws Exception {
        String capture = readText(projectFile(
                "vitrine-video-app/src/main/java/com/vitrinevideo/delivery/CaptureActivity.java"));
        String host = readText(projectFile(
                "vitrine-video-app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java"));

        assertTrue(capture.contains("getOnBackPressedDispatcher().addCallback"));
        assertTrue(capture.contains("private void handleBackPressed()"));
        assertTrue(capture.contains("CapturedSceneTake take = reviewableTake(activeSceneIndex);"));
        assertTrue(capture.contains("if (take == null)"));
        assertTrue(host.contains("private boolean androidBackInFlight"));
        assertTrue(host.contains("webNavigationGeneration"));
        assertTrue(host.contains("return 'HANDLED';})()"));
        assertFalse(host.contains("return 'EXIT_APP';})()"));
    }
}
