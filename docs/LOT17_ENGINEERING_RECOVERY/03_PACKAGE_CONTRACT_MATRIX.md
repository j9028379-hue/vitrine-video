# 03 — Package and contract matrix

The table below normalizes the current ZIP contracts without pretending that their JSON formats are interchangeable. Exact member-level records are in `02_PACKAGE_INVENTORY.json`.

## Physical package matrix

| Archive / current identity | Effective output | Four scene output windows | Capture requirement / guide | Form contract | Audio/profile | Visual contract inventory |
|---|---|---|---|---|---|---|
| `BEAUTE-T1-ADAPTE@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 6 / 7 / 7 / 7 s minimum; 12 `guide`/`enregistrement`/`verification` states | `salon`, `service` required; `ville`, `contact`, `prix` optional | `beauty_t1_commerce_t2_cycle_v1`; bundled library points to the four COMMERCE-T2 vaults | 13 declared effects; independent Beauty adaptation; no package plaintext music files |
| `BEAUTE-T2@3.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 12 A/B/C stable states; shared countdown is transient | `salon`, `ville`, `contact` required; `prix` optional | `beaute_T2_t3_afrobeat_v1_0_0`; four private vault tracks | 17 source effects, 11 text layers, 3 font hashes, 17 source timeline events |
| `BEAUTE-T4-ADAPTE@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 5 / 12 / 7 / 6 s | 12 stable states; 5 / 12 / 7 / 6 s | `salon`, `ville`, `contact` required; `prix` optional | `beaute_t4_t1_music_cycle_v1`; runtime namespace derives from RESTAURATION-T1 vault bytes | 14 plans, 32 visual effects, 13 source effect events, 5 text layers |
| `COMMERCE-T1@2.0.0` | Parser defaults to 720×1280, 30 fps; 30 s | 6 / 8 / 7 / 9 s | Guide defines source capture 8 / 10 / 9 / 11 s and kept output 6 / 8 / 7 / 9 s; four scene definitions rather than an `ecrans` 12-state array | Flat six-key object; loader parser defaults all six questions required; contract also declares `champs_requis` | `afrobeat_amapiano_commerce`; four plaintext package MP3s with profile hashes | 8 effects, 8 layers; source effect timing is in `contrat-candidat.json` |
| `COMMERCE-T2@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 12 A/B/C states; 6 / 8 / 7 / 9 s | Six fields; raw fields omit per-field booleans but the contract says six required and parser defaults required | `afrobeat_arrivage_commerce`; four private COMMERCE-T2 vaults | 13 declared effects in `reverse-engineering/effets.json` |
| `COMMERCE-T3@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 12 A/B/C states; 6 / 8 / 7 / 9 s | `nom`, `produit`, `demonstration`, `quartier`, `whatsapp` required; `prix` optional | `afrobeat_demo_commerce`; four package MP3s and profile | 3 liaisons plus 4 raccords; 2×2 grid/cut source structure is declarative |
| `COMMERCE-T4@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 12 guide/record/review states; 6 / 8 / 7 / 9 s | `commerce`, `produit`, `habituel`, `promo`, `localisation`, `whatsapp` required; `fin` optional | `promo_afrobeats`; four declared tracks, three package MP3 members and one non-redistributed/reference entry | Structured `effets` object, 26+ cut declarations, source geometry/text/audio fields |
| `RESTAURATION-T1@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 12 guide/record/review states; 6 / 8 / 7 / 9 s | `nom`, `produit`, `prix`, `whatsapp`, `quartier` required; `accroche` optional | `restaurants_maquis_T1_afrobeat_amapiano_v1_0_0`; four private vault tracks | 14 plans, 32 visual effects, 13 source effect events, 12 text layers |
| `RESTAURATION-T2@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 12 A/B/C states; transient countdown; 6 / 8 / 7 / 9 s | `nom`, `produit`, `prix`, `whatsapp`, `quartier` required; `accroche` optional | `afrobeat_restaurants_maquis`; four private vault tracks | 6 effects, 11 text layers, 4 font declarations/hashes |
| `RESTAURATION-T3@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 12 A/B/C states; transient countdown; 6 / 8 / 7 / 9 s | `nom`, `produit`, `prix`, `whatsapp`, `quartier` required; `accroche` optional | `restauration_T3_afrobeat_music_v1_0_0`; four private vault tracks | 17 source effects/events, 12 text layers, 3 font hashes |
| `RESTAURATION-T5@1.0.0` | 720×1280, 30 fps, 900 frames / 30 s | 6 / 8 / 7 / 9 s | 12 A/B/C states; `COUNTDOWN_3_2_1` is transient; 6 / 8 / 7 / 9 s | `nom`, `offre`, `contenu`, `prix`, `whatsapp`, `quartier` all required | `restauration_T5_afrobeat_music_v1_0_0`; four private vault tracks | 3 transition effects, 10 text layers, Playfair declaration, whole-block text fades |

The repeated `6 / 8 / 7 / 9` line means edited output windows, not necessarily the source capture duration. Commerce T1 is the clearest counterexample: its source capture windows are 8 / 10 / 9 / 11 s while the kept output is 6 / 8 / 7 / 9 s. Beauty T1 has source-speed mappings and explicit minimum capture durations in its contract.

## Alias resolution

| Application ID family | Physical archive resolved by `TemplatePackageRepository` |
|---|---|
| `COMMERCE-T1` … `COMMERCE-T4` | matching Commerce ZIP |
| `RESTAURATION-T1`, `T2`, `T3`, `T5` | matching Restauration ZIP; there is no Restauration T4 choice |
| `BEAUTE-T1` and `BEAUTE-{COIFFEUR,COIFFEUSE,ESTHETICIENNE}-T1` | `BEAUTE-T1-ADAPTE-1.0.0.zip` |
| `BEAUTE-T2` and three T2 specialty IDs | `BEAUTE-T2-3.0.0.zip` |
| three Beauty T4 specialty IDs | `BEAUTE-T4-ADAPTE-1.0.0.zip` |

The alias is a session/template identity accepted by the package manifest, not evidence that a separate archive exists for each specialty.

## JSON shape differences that matter

- `MANIFEST.json` uses a `files` array in the current packages; the loader also supports the historical `fichiers` spelling.
- Catalogues use `entries`, with package-specific keys for `contrat`, `partition`, `formulaire`, `cartes`, `audio`, and `schema_job`.
- Form documents appear as a flat key-to-prompt object, an object with `champs`, or a root array of question groups.
- Guides appear as a root `scenes` array, a root `ecrans` array, or a root list of state objects.
- Contracts range from candidate contracts, partition V1, `reverse-engineering/effets.json`, and source-specific layered/effect contracts.
- Audio is either package plaintext/profile based or catalogue/voice JSON paired with a private encrypted library.

`UniversalJsonInterpreter` selects the parser by shape (`ContratCandidatParser`, `PartitionV1Parser`, `EngineeringSpecParser`, or `EvidenceMontageContractParser`) and then validates the resulting render plan. A parser compatibility result is not visual parity.

## Integrity interpretation

The machine inventory records all declared manifest members plus the ZIP archive members. Each declared member is marked with declared bytes/hash, recomputed bytes/hash, and a match boolean. `MANIFEST.json` itself is intentionally not in the package file array; it is recorded as an archive member separately. This mirrors the current loader's validation behavior.
