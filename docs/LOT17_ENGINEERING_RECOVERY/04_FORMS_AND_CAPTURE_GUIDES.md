# 04 — Forms, guides, and capture boundaries

## Form-to-job path

The native path is contract-first:

1. The V17 page presents a package-specific form.
2. `android-v17-bridge.js` sends the completed form through the host request boundary.
3. `TemplateJobAssembler` resolves the selected package and maps answers through the universal package contract.
4. Required fields are checked; unknown answers and missing required values are not silently converted into usable merchant content.
5. The resulting `TemplateJob` carries field values, scene mappings, source captures, optional audio choices, and the package identity into pre-flight.
6. `RealSessionGuard` rejects a production render if the captures are synthetic, absent, duplicated, outside the session, or not accepted by the merchant.

The form JSON is the source of truth for field names. UI labels may be localized; the renderer consumes field keys and resolved text, not a hard-coded restaurant/beauty schema.

## Current field matrix

| Package | Required | Optional | Notes |
|---|---|---|---|
| Beauty T1 | `salon`, `service` | `ville`, `contact`, `prix` | Inventory resolves its contract through the candidate form reference. |
| Beauty T2 | `salon`, `ville`, `contact` | `prix` | Shared physical package for several Beauty specialty IDs. |
| Beauty T4 | `salon`, `ville`, `contact` | `prix` | Adapted package; alias does not create a new archive. |
| Commerce T1 | six package-declared fields | none in the flat form interpretation | Its contract has a flat object and the parser defaults all six declared prompts to required. |
| Commerce T2 | six package-declared fields | none in the current contract interpretation | Same six-field family; see exact `fields` records in JSON. |
| Commerce T3 | `nom`, `produit`, `demonstration`, `quartier`, `whatsapp` | `prix` | The optional price is not a reason to inject a price into a missing answer. |
| Commerce T4 | `commerce`, `produit`, `habituel`, `promo`, `localisation`, `whatsapp` | `fin` | `fin` is a package field, not a universal end-time rule. |
| Restauration T1/T2/T3 | `nom`, `produit`, `prix`, `whatsapp`, `quartier` | `accroche` | The three package contracts share this core field family. |
| Restauration T5 | `nom`, `offre`, `contenu`, `prix`, `whatsapp`, `quartier` | none | `offre` and `contenu` replace the more generic Restauration fields. |

For exact prompt text, required flags, type/default metadata, source path, and contract evidence, use the `field_requirements` array in `02_PACKAGE_INVENTORY.json` rather than this compact summary.

## Guide state model

The current package guides fall into two broad forms:

- **12 stable states:** scene A/B/C combinations for guide, recording, and verification. Countdown is an ephemeral overlay or state transition rather than a separately persisted scene in many packages.
- **Four scene records:** a scene-level guide declares capture duration, kept output duration, framing, and a small state sequence. Commerce T1 uses this form.

Common semantic states are:

```text
GUIDE / ENREGISTREMENT / VERIFICATION
  scene A, scene B, scene C, scene D
  optional transient COUNTDOWN_3_2_1
```

The guide schema is not itself a camera proof. It is an instruction and validation contract consumed by the WebView/native flow.

## Scene duration matrix

| Package | Output windows | Capture / minimum windows | Difference |
|---|---|---|---|
| Beauty T1 | 180 / 240 / 210 / 270 frames | 6 / 7 / 7 / 7 s minimum | Source-speed mappings and minimums are package-specific. |
| Beauty T2 | 6 / 8 / 7 / 9 s | same declared scene durations | Four 30 fps windows. |
| Beauty T4 | 5 / 12 / 7 / 6 s | same declared scene durations | First scene is shorter, second longer. |
| Commerce T1 | 6 / 8 / 7 / 9 s | 8 / 10 / 9 / 11 s | Source capture has two extra seconds per scene before edit. |
| Commerce T2/T3/T4 | 6 / 8 / 7 / 9 s | 6 / 8 / 7 / 9 s | No separately declared capture extension. |
| Restauration T1/T2/T3/T5 | 6 / 8 / 7 / 9 s | 6 / 8 / 7 / 9 s | Four 30 fps windows. |

At 30 fps, the standard 6 / 8 / 7 / 9 s schedule is 180 / 240 / 210 / 270 output frames. Beauty T1 records a minimum of 6 / 7 / 7 / 7 s, and Commerce T1 records longer source windows; these must not be collapsed into a universal capture rule.

## Native capture boundary

`CameraXSceneRecorder` is the current implementation boundary for real capture. It:

- checks camera and microphone permission state;
- checks available storage against the configured threshold;
- binds a `LifecycleCameraController`/`VideoCapture<Recorder>` path;
- writes a per-scene MP4 to the session directory;
- applies a duration watchdog and finalizes the recording;
- probes the resulting file with `MediaExtractor` for video track and duration;
- computes a SHA-256 and stores file size, duration, camera/lens/facing metadata, and `captureSource=CAMERAX_REAL`;
- records the capture against the active session.

The code contract is stronger than a mock byte file, but this audit did not execute it on a phone. Any report that says a merchant completed four real scenes must attach runtime/device evidence separately.

## Recovery and acceptance behavior

- Session ownership is checked before reading or writing a capture.
- A capture path cannot be reused for a different scene in the same session.
- Hash duplication, unreadable media, absent video tracks, duration violations, and synthetic capture markers are rejected in real mode.
- Review/acceptance is explicit; a recorded file is not automatically merchant-approved merely because it exists.
- Interrupted sessions retain recoverable metadata and can resume, while temporary recording state is not treated as a finished film.
- The render path consumes accepted capture references and preserves the original session when pre-flight or rendering fails.

## Test/evidence distinction

A guide parser test proves that a guide shape can be interpreted. A `CameraXSceneRecorder` unit/fake test can prove lifecycle behavior around a fake recorder. Neither proves camera optics, real microphone audio, device orientation, thermal behavior, or that the package looks correct after a human watches the MP4. Those claims require Android/device evidence and are deliberately left open.
