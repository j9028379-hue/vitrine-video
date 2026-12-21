# 05 — Audio, assets, and provenance

## Evidence rule

An audio declaration, file hash, source URL, or historical design note proves provenance metadata only. It does not prove that a phone played the intended waveform, that a voice is audible over music, or that a rendered MP4 contains the expected mix. Those are runtime/audio-output questions.

## Current music inventory

The app music tree contains 31 files. It includes:

- the global catalogue and its associated audio metadata;
- six private versioned sealed music libraries;
- encrypted `.vault` members used by the repository's private-library staging path;
- catalogue/profile JSON records for the package-specific rotations.

The global catalogue remains **30 songs and 31 audio versions**. The extra version is a version of a catalogue song; it must not be described as 31 distinct songs. The current global catalogue SHA-256 recorded by the audit is:

```text
def2158270823ac7d26891a2818c9c90e58c09c674e6b538df80c027a6f9e7fe
```

The exact file/member hashes and package audio declarations are in `02_PACKAGE_INVENTORY.json`.

## Rotation boundary

`SharedMusicRotationStore` and the render path use a reserve/commit/release model:

1. Reserve an eligible track/version for the package or global rotation.
2. Decode or stage the selected audio as required by the current profile.
3. Render and verify the film.
4. Commit the next-rotation state only after verified success.
5. Release the reservation on failure so a broken render does not consume a rotation slot.

This is a local deterministic rotation mechanism, not proof of a server-side playlist or of a production rights-management workflow.

Package profiles include, among others:

- Beauty T1's Commerce T2 cycle;
- Beauty T2's Afrobeat profile;
- Beauty T4's T1 music cycle;
- Commerce T1/T2/T3/T4 profiles;
- Restauration T1/T2/T3/T5 profiles.

Some package ZIPs carry plaintext MP3 members; others refer to private vaults or a reference track that is not redistributed in that package. A declaration that a track is `approved` or `private` is recorded as a contract attribute, not a listening test.

## Private-library boundary

`TemplatePackageRepository` and related audio code stage package-specific private material into a local private app area. The inventory records private-library hashes and library/profile metadata without treating the encrypted vault bytes as publicly inspectable songs. The private boundary matters for:

- no direct public asset URL for the private member;
- deterministic package/profile selection;
- ability to verify bytes/hash without exposing plaintext catalogue contents;
- separating package-bundled audio from the global catalogue.

The presence of six versioned vault families is current source evidence. It is not evidence that a production key service, legal licence, or cloud delivery has been exercised.

## Audio pipeline

The current render-engine path provides:

```text
music profile/catalogue
  -> reservation
  -> selected member or staged private asset
  -> PCM decode / audio source preparation
  -> voice/narration and music composition
  -> Media3/Transformer export
  -> post-render audio/video verification
```

The engine's audio contracts include loudness/duration/profile constraints and package-specific audio declarations. `VoiceAudioService`/voice-related declarations are handled as a distinct layer from music; a voice-file presence does not prove a generated voiceover was heard in the final output.

## Lot 17 visual/media assets

The current V17 tree is 431 files / 80,844,961 bytes. The current Android asset sync excludes the V10 tree and selected historical/development media. The V10 tree remains in the repository as historical/other UI material, not as the active Lot 17 entry path.

Package ZIPs total 11 archives and 12,351,735 bytes. They are independently hashed. The inventory records member hashes, manifest comparisons, fonts, text layers, source effect events, effect declarations, and resolved dimensions. This is the strongest available static asset evidence.

## Provenance labels used in this dossier

| Label | Meaning |
|---|---|
| `CURRENT_SOURCE_PROOF` | Current checkout contains the code/asset/declaration named. |
| `CURRENT_HASH_RECOMPUTED` | Hash was recalculated from current bytes. |
| `CONTRACT_ONLY` | A package or validator declares the behavior but no run was observed. |
| `HISTORICAL_REFERENCE` | Older document/commit/run; not current proof unless independently verified. |
| `ANDROID_DEVICE_UNPROVEN` | Current path requires a device/emulator execution not performed here. |
| `PRODUCTION_UNPROVEN` | No deployment, payment, delivery, or production operation evidence. |

## Historical audio/media claims

Older Lot 17 documents mention phase-one assets, mocked/preview routes, and earlier audio or export milestones. They are useful for lineage and recovery, but the current package tree, current `build.gradle.kts`, current bridge, and current renderer take precedence. A historical claim is not upgraded merely because the same filename still exists.
