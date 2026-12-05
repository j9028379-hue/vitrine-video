# Rapport historique d’audit APK — ancienne enveloppe Beauté T1

> Ce rapport concerne l’ancienne enveloppe dérivée et le commit indiqué ci-dessous. Elle a été remplacée par le paquet normalisé fourni `BEAUTE-T1-1.0.1-INTEGRATEUR-AVEC-MUSIQUES.zip`; ses tailles, chemins et APK ne décrivent pas la livraison actuelle. Voir [`BEAUTE_T1_COMPARATIVE_DIAGNOSTIC.md`](BEAUTE_T1_COMPARATIVE_DIAGNOSTIC.md) pour l’intégration courante.

**Branche :** `arena/dd66abee-vitrine-video`  
**Commit testé pour le code et l’APK :** `781b3b2667ae18704f0f1ceaa3ceb06646556b37`  
**Exécution finale :** [GitHub Actions run 47350885412](https://github.com/j9028379-hue/vitrine-video/actions/runs/47350885412)

## Résultats mesurés

| Catégorie | Avant | Après | Réduction |
|---|---:|---:|---:|
| ZIP runtime `BEAUTE-T1-1.0.1.zip` | 38 709 431 octets | 216 988 octets | 38 492 443 octets (99,44 %) |
| MP4 FMA `reference_only_no_stream` dans ce ZIP | 38 565 093 octets | 0 | 38 565 093 octets |
| Quatre MP3 FMA originaux complets, bytes vérifiés en CI | 23 141 866 octets | — | — |
| Quatre clips FMA scellés réellement utilisés (30 s chacun) | — | 3 941 198 octets | 19 200 668 octets (82,97 % des originaux) |
| APK Release CI signée de vérification | Référence fournie : 134 134 221 octets | **76 433 869 octets** | **57 700 352 octets (43,02 %)** par rapport à la référence fournie |

La comparaison APK utilise la taille de référence communiquée par le fondateur; l’APK de référence n’était pas disponible dans le workspace pour une reconstruction dans le même run. Le ZIP produit localement a le SHA-256 `38333a00c3f6591c25fc8a6ffbadf4f41130c69c1bce3fce50b4f6664fab53ca`.

### Musique : fenêtres, provenance et dérivés

Les fichiers MP3 originaux ont été téléchargés sur le runner CI, vérifiés contre les hashes approuvés, mesurés, puis laissés intacts. Seule la fenêtre approuvée est encodée dans le vault livré. Le SHA d’origine, sa taille/durée, son départ, le SHA/taille/durée dérivée, les paramètres d’encodage, les mesures d’origine et de segment, la licence/crédit, ainsi que les paramètres LUFS/true peak et fondus restent enregistrés. Le décodeur utilise l’extrait depuis 0 s; le départ dans l’original reste documenté ci-dessous et testé séparément.

| Piste | Durée source | Départ source | Queue source non utilisée | Octets source → dérivé | SHA-256 dérivé | LUFS intégré source → segment | True peak source → segment (dBTP) |
|---|---:|---:|---:|---:|---|---:|---:|
| fma-279236 | 75,760 s | 0 s | 45,760 s | 3 032 685 → 995 468 | `c178123f082aacebb693821e9f78a912d737bb343edabdbc783ff2ed26399434` | −9,70 → −10,85 | +0,27 → +0,10 |
| fma-279237 | 233,520 s | 0 s | 203,520 s | 9 342 765 → 979 916 | `fdf09f6d433641228f2d3a96d757296bdedc2dc7bc84f1e05d57c34c0d255a4b` | −9,78 → −13,01 | +0,16 → +0,44 |
| fma-279239 | 238,000 s | 0 s | 208,000 s | 9 522 285 → 1 069 772 | `31b7f62ec3ae82a2faebcd37761b7159c8a061028bc10c39f1946d60fb475d1b` | −10,10 → −12,17 | +0,30 → +0,08 |
| fma-265362 | 77,647075 s | 9,837249 s | 37,809826 s | 1 244 131 → 896 042 | `5f74a021f91a930257e4a0b4d03d8aa7e1a69f2ef57d2925a7614f067e1a684c` | −12,85 → −13,83 | +0,65 → +0,67 |

Chaque extrait a une durée mesurée de 30,000 s. L’encodage est MP3 `libmp3lame`, VBR q=0, taux d’échantillonnage et nombre de canaux d’origine; les vrais départs demeurent ceux de la recette. Les valeurs de LUFS/true peak utilisées par le moteur sont celles mesurées sur les segments dérivés; les cibles approuvées, les fondus (5/550 ms pour A–C; 35/550 ms pour D), l’ordre et la rotation A→B→C→D→A n’ont pas changé. L’écart des mesures plein morceau/segment est explicitement conservé et le moteur se base maintenant sur la mesure du segment réellement encodé.

### MP4 de référence retirés du package runtime

Les MP4 sont déclarés `reference_only_no_stream` / `reference_only_not_a_music_source`. La recherche a identifié leur présence runtime uniquement dans le ZIP Beauté (créé par le générateur), les tests et le vérificateur; aucun chemin de lecture runtime n’a été trouvé. Le ZIP ne contient plus ces quatre gros MP4. Le catalogue metadata-only conserve IDs, auteurs, URLs sources, licences CC BY 4.0, Content ID `non-verifie`, tailles, hashes et chemins vers les sources d’ingénierie. Les originaux locaux `test-fixtures/beauty-t1-source/T1/media/afrobeat/` restent intacts et vérifiés par le générateur.

## Changements et non-régression

- Le générateur du package retire les MP4 runtime mais continue de valider leurs hashes/provenances; le contrat de test et le vérificateur APK interdisent leur réapparition.
- La préparation CI vérifie les MP3 source, mesure durées et loudness source, extrait uniquement la fenêtre 30 s, encode q=0, mesure le dérivé, puis scelle uniquement l’audio dérivé. Les originaux temporaires ne sont ni remplacés ni modifiés.
- Le chargeur de bibliothèque distingue hash/départ de la source d’origine et hash/départ de la ressource dérivée, conserve l’identité et les champs d’approbation, puis valide le vault dérivé avant usage.
- Les plans P01–P12, les 11 raccords, S1–S4 CameraX, 720×1280, 30 fps/900 images/30 s, les cinq champs et les deux champs requis, les spécialités et le cycle musical approuvé restent inchangés. Pas de moteur Beauté séparé ni de maquette substitutive.
- Les 48 MP3 de guidage sont conservés; aucun doublon SHA-256 exact parmi eux. Le doublon image R4 exact (`r4-scene1-portrait.webp` / `r4-scene3-portrait.webp`, 138 848 octets chacun, SHA-256 `e8e6f2b4cb01a5d07dc433467533317f8d87d78dd592297e5ea067da6f869225`) est conservé sans mutualisation faute de contrôle visuel des scènes. Les 11 PNG `beauty-ui` ont été décodés et comparés à des WebP lossless temporaires (pixels identiques); aucune conversion n’a été retenue. Trois vignettes non référencées par recherche ont été laissées intactes faute de preuve suffisante.
- Les vaults musicaux préexistants des autres templates n’ont aucun doublon d’octets exact; les audits et suites multi-template ont été exécutés en CI, sans changement de template hors Beauté T1.

## Vérifications CI et artefact livré

Sur le commit testé `781b3b2667ae18704f0f1ceaa3ceb06646556b37` :

- Préparation des quatre sources exactes et dérivés : **succès**, hashes source/dérivé et mesures validés.
- Tests JVM : **174 réussis, 0 échec, 0 erreur, 0 ignoré**.
- JDK 17, Android SDK Platform 35, Gradle Wrapper 8.10.2; `assembleDebug` et `assembleRelease` : **succès**.
- Vérification APK/signature/hash et audit `tools/verify_beauty_t1_apk.py` sur la véritable APK Release : **succès**. Les audits Restauration T1/T3 et les suites T2/T5 ont réussi; les rendus synthétiques T3/T4 aussi.
- APK Release : `VitrineVideo-release-ci-signed.apk`, **76 433 869 octets**, SHA-256 `8f1f704888ac3006d59beefb4e2afffc165cd4b63911a1d99c15bcd8ffc7df78`.
- Vérification `apksigner` réussie. La clé est temporaire et réservée à la vérification CI; cette APK **n’est pas signée pour une publication Play Store**.
- Artefact direct **`release-apk-transfer`** : [télécharger l’APK et son manifeste depuis le run 47350885412](https://github.com/j9028379-hue/vitrine-video/actions/runs/47350885412/artifacts/15850718756). Le téléchargement de blobs Azure depuis ce sandbox a échoué avec EOF; l’artefact GitHub a bien été créé et les étapes CI de signature, SHA, audit et préparation transfert sont vertes, mais je n’ai pas pu télécharger l’archive localement pour recalculer son SHA hors CI.
- Le run global est **rouge uniquement au job Android émulateur/instrumentation** (échec après environ 17 min 48 s). Ce problème d’émulateur est indépendant; il n’a bloqué ni tests JVM, ni build Release, ni audits APK, ni transfert.

## Limites et suite

La validation physique de cette APK par le fondateur reste requise. Les trois prochaines intégrations n’ont pas été commencées; aucun autre template n’a été modifié. Content ID reste **non vérifié**. La signature CI ne remplace pas une signature officielle de livraison.
