# 13 — Form contract and RenderJob assembly trace

## Qualification

This is a static trace of the current checkout at `0077b02a52245adbe5fb0f7ddd1d7e7e7b24143b`. It describes source relationships and declared package contracts. It does not claim that a WebView form was submitted or that a job was rendered on Android.

The authoritative machine map is [`12_FUNCTIONAL_DEPENDENCY_MAP.json`](12_FUNCTIONAL_DEPENDENCY_MAP.json). Phase-one package field and archive records remain in [`02_PACKAGE_INVENTORY.json`](02_PACKAGE_INVENTORY.json).

## Boundaries and ownership

```text
V17 form controls
  -> VitrineJsBridge.saveResponses
  -> MockupResponseMapper
  -> SessionLifecycleManager.responses + checkpoint
  -> package-specific LoadedTemplatePackage
  -> TemplateJobAssembler
       -> jobJson
       -> GuidedCaptureSession
       -> RenderRequest
  -> VitrineRenderEngine.renderPackage
```

The form is not the RenderJob. The form supplies merchant-authored strings; the package supplies the field vocabulary, requiredness, payload key, capture schema, and optional conditional rules. The renderer consumes the validated response map and the real capture descriptors rather than UI labels.

## Input contract

### WebView to native

`VitrineJsBridge.saveResponses` receives a JSON string and delegates to `MockupResponseMapper.parseFromWebJson` ([`MainActivity.kt:3095-3099`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt#L3095-L3099)). The mapper requires every value to be a string. It does not coerce numbers, objects, or arrays into merchant text. The normalized map is stored in the current `creation_id` by `SessionLifecycleManager.updateResponses`.

`MockupResponseMapper.normalizeRawResponses` has a small, explicit compatibility layer ([`AppCaptureContract.kt:96-169`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/AppCaptureContract.kt#L96-L169)):

| Session template family | Static normalization |
|---|---|
| `COMMERCE-T1`, `COMMERCE-T2` | legacy `demonstration` may become `accroche` |
| `COMMERCE-T3` | legacy `accroche` may become `demonstration` |
| `COMMERCE-T4` | missing `fin` is inserted as an empty value |
| `RESTAURATION-T2` | legacy `demonstration` may become `accroche` |
| Beauty T1 | shared `nom/produit/quartier/whatsapp` aliases become `salon/service/ville/contact`; unrelated residue is removed |
| Beauty T2/T4 | only `salon/ville/contact/prix` are retained |

This layer changes keys, not the merchant meaning or value text. It is an adapter for the current shared UI; it is not a replacement for package schema validation.

### Package to form specification

`TemplatePackageLoader` parses `form/questions.json` through `TemplateFormParser.parseQuestions` and, when present, parses `schemas/render-job.json` through `parseRenderJobSchema` ([`TemplatePackageLoader.kt:196-220,256-265`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt#L196-L265)). The form parser accepts the currently shipped shapes:

- root array of question groups with `champs`;
- object with `fields`;
- object with `champs` or `questions`;
- legacy flat string object.

The result is a `TemplateFormSpec` containing ordered questions, keys, required flags, and value types. The render-job schema contributes:

- expected `template_id` and `template_version` constants when present;
- payload key `merchant_payload` or `reponses`;
- required response keys;
- allowed response keys and `additionalProperties` policy;
- required scene IDs and SHA pattern;
- expected screen numbers;
- capture object/array shape and capture URI constants;
- `x-vitrine-conditional-responses` rules.

`TemplatePackageLoader` also checks form-schema required-key equality when a separate form schema declares `required` ([`TemplatePackageLoader.kt:205-220`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt#L205-L220)). This is package load-time coherence; it is not evidence that a live form submission succeeded.

## Response validation order

`TemplateJobAssembler.validateResponses` ([`TemplateJobAssembler.kt:145-204`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt#L145-L204)) applies this order:

1. Select allowed keys from the job schema when present, otherwise from the form.
2. If `additionalProperties` is false, reject every raw key not in the allowed set with `UNKNOWN_RESPONSE_KEY`.
3. Union form-required keys and schema-required response keys.
4. Walk form order followed by any schema-only keys.
5. Reject null or blank values for required keys with `MISSING_REQUIRED_RESPONSE`.
6. Preserve the merchant string as text. Historical regex and length annotations are deliberately not compiled or enforced.
7. Apply conditional rules. A non-blank trigger can require a non-blank value, membership in `one_of`, or equality to a declared value.
8. Return an ordered `Map<String,String>` with empty strings for absent optional keys.

The free-text policy is intentional in current source: schema shape, allowed names, and requiredness remain enforced, but merchant prose is not rewritten by legacy patterns or maximum lengths. This distinction must be retained in any runtime report.

## Static contract tension: Commerce T4 `fin`

The current adapter comment treats `fin` as optional and inserts `fin = ""` when it is omitted. The job schema inventory reports `fin` in the required response list for Commerce T4. Because `TemplateJobAssembler` unions schema-required keys into `requiredKeys`, an empty inserted value can still produce `MISSING_REQUIRED_RESPONSE`.

This is a **static contract/orchestration discrepancy**, not a proven runtime failure. It must be resolved by an explicit package test or by reconciling the form/schema before a release claim. The phase-two mapping deliberately does not reinterpret the schema or silently mark the form as valid.

## Capture input to assembly

`TemplateJobAssembler.validateCaptures` ([`TemplateJobAssembler.kt:206-301`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt#L206-L301)) requires:

- package schema scene IDs, when declared, to equal the plan scene IDs;
- one descriptor per plan scene;
- current session ownership when an expected session ID is supplied;
- a template ID accepted by the loaded package, including declared aliases;
- `COMPLETED` recording status and merchant validation;
- existing, readable, non-empty local file;
- unique canonical file path;
- descriptor SHA equal to a recomputed file SHA when supplied;
- SHA-256 shape and uniqueness;
- package-derived duration, except where frozen-tail policy is declared.

The function returns descriptors with the recomputed lowercase SHA and the loaded package template ID. It does not replace the later `PreFlightValidator`; the render path runs another gate against the actual `CaptureClip` files.

## Three assembled products

`TemplateJobAssembler.assemble` ([`TemplateJobAssembler.kt:31-143`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt#L31-L143) produces one `AssembledTemplateJob` containing three related but non-identical products.

### 1. `jobJson`

```json
{
  "template_id": "...",
  "template_version": "...",
  "reponses or merchant_payload": { "package_key": "merchant text" },
  "captures": "schema-shaped object or array with scene, validation and sha256",
  "ecrans": [1, 2, 3]
}
```

The capture object uses schema-provided URI constants or a fallback such as `S1.mp4`. It records the descriptor SHA but not the `File` object used by the renderer. Consequently, `job.json` is a canonical audit/job envelope; in the current implementation the executable local media binding is in `RenderRequest.captures`, not inferred from the JSON URI string.

### 2. `GuidedCaptureSession`

The session carries package files, output directory, rotation database, validated responses/descriptors, permissions, visited screens, expected screen count, rejected previous IDs/hashes, and preparsed plan/profile/layered spec. Its state is set to `READY_FOR_RENDER` by the assembler.

### 3. `RenderRequest`

The request carries the same package identity and resources, plus `CaptureClip(sceneId, file, expectedSha256, validated, sessionId)` entries. It is the object used by `VitrineRenderEngine` and `PreFlightValidator` for actual local file inspection.

## Consumer sequence

`VitrineRenderEngine.renderPackage` assembles the job, writes `job.json`, and calls `renderGuidedSession` ([`VitrineRenderEngine.kt:98-132`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt#L98-L132)). The guided validator can re-map the session, then `render` interprets/prepares the plan, resolves audio, and runs pre-flight before Media3 ([`VitrineRenderEngine.kt:162-218`](../../vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt#L162-L218)).

In the Android host path, `SessionLifecycleManager.buildVerifiedRenderInputs` runs `RealSessionGuard` before this assembly ([`SessionLifecycleManager.kt:218-259`](../../vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt#L218-L259)). That preceding guard is what supplies the production-flow guarantees that a descriptor came from real CameraX, was merchant-accepted, belongs to the current private session directory, and is not a consumed hash.

## Static acceptance checklist

| Check | Source contract | Fresh runtime result in this phase |
|---|---|---|
| all WebView values are text | mapper | not run |
| package aliases map to the expected keys | mapper + package catalogue | statically inspected |
| required/unknown/conditional response policy | `TemplateJobAssembler` | not executed |
| T4 `fin` optionality is coherent | form/schema/mapper | **open discrepancy** |
| job JSON and local media binding are understood separately | assembler | statically established |
| four accepted real captures reach `RenderRequest` | session guard + assembler | not run on Android |
| failed assembly/render preserves the session | session lifecycle | source fact; no process/device run |

## Evidence limit

A valid `TemplateFormSpec`, a source-level mapper, or a generated `job.json` is not proof of a merchant-completed form. A valid `RenderRequest` is not proof that the four files were produced by a camera unless the `RealSessionGuard` path was used and device evidence is retained.
