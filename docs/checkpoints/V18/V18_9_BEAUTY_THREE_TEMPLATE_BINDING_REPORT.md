# V18.9 — RAPPORT D'INTÉGRATION : BEAUTÉ T1 + T2 + T4 — RACCORDEMENT COPY-CALL

**Mission** : raccorder les neuf formats Beauté (Coiffeur / Coiffeuse / Esthéticienne × T1/T2/T4) sur les trois packages sources validés, par COPY-CALL.
**Dépôt** : `j9028379-hue/vitrine-video` — **branche `integration/sandbox-781b3b2`**.
**Point de départ** : commit `b87bc7b` (V18.8.1). **Run #634 `52744542106` = SUCCESS** (248 tests).

## 1. Table des neuf associations (matrice officielle §2)

| Session Beauté | Package canonique | Version | ZIP |
|---|---|---|---|
| BEAUTE-COIFFEUR-T1 | RESTAURATION-T2 | 1.0.0 | packages/RESTAURATION-T2-1.0.0.zip |
| BEAUTE-COIFFEUSE-T1 | RESTAURATION-T2 | 1.0.0 | packages/RESTAURATION-T2-1.0.0.zip |
| BEAUTE-ESTHETICIENNE-T1 | RESTAURATION-T2 | 1.0.0 | packages/RESTAURATION-T2-1.0.0.zip |
| BEAUTE-COIFFEUR-T2 | COMMERCE-T1 | 2.0.0 | packages/COMMERCE-T1-2.0.0.zip |
| BEAUTE-COIFFEUSE-T2 | COMMERCE-T1 | 2.0.0 | packages/COMMERCE-T1-2.0.0.zip |
| BEAUTE-ESTHETICIENNE-T2 | COMMERCE-T1 | 2.0.0 | packages/COMMERCE-T1-2.0.0.zip |
| BEAUTE-COIFFEUR-T4 | RESTAURATION-T5 | 1.0.0 | packages/RESTAURATION-T5-1.0.0.zip |
| BEAUTE-COIFFEUSE-T4 | RESTAURATION-T5 | 1.0.0 | packages/RESTAURATION-T5-1.0.0.zip |
| BEAUTE-ESTHETICIENNE-T4 | RESTAURATION-T5 | 1.0.0 | packages/RESTAURATION-T5-1.0.0.zip |

## 2. SHA-256 des ZIP sources — avant/après identiques

| ZIP | Taille | SHA-256 |
|---|---|---|
| RESTAURATION-T2-1.0.0.zip | 1 948 598 | `15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c` |
| COMMERCE-T1-2.0.0.zip | 2 696 573 | `e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24` |
| RESTAURATION-T5-1.0.0.zip | 329 868 | `6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a` |

**Aucun ZIP réécrit, aucun contenu interne modifié, aucun MP3 brut ajouté, aucun `.vault` cloné.** Manifeste : `docs/checkpoints/BEAUTY_TEMPLATE_BINDING_BASELINE.json` + `_SHA256SUMS.txt`.

## 3. Bibliothèques musicales sources (réutilisées directement)

- **BEAUTÉ T1 → RESTAURATION-T2** : `assets/music/RESTAURATION-T2/1.0.0/` — 4 coffres `.vault` + `library.json` (A→B→C→D→A). Catalogue ZIP : IDs `300340 → 293956 → 300333 → 328624`.
- **BEAUTÉ T2 → COMMERCE-T1** : mécanisme audio réel du ZIP (`audio/profil.json`, `audio/catalogue.json`, 4 pistes `01-Sonican..04-SigmaMusicArt.mp3`, rotation `cycle_1_2_3_4_apres_succes`).
- **BEAUTÉ T4 → RESTAURATION-T5** : `assets/music/RESTAURATION-T5/1.0.0/` — 4 coffres `.vault` + `library.json` (rotation 1→2→3→4→1).
- **Aucune deuxième copie de bibliothèque ni coffre réencrypté** sous identité Beauté.

## 4. Fichiers modifiés

- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/BeautyTemplatePackageBinding.kt` — **nouveau** : table de liaison explicite + vue de validation Beauty (six champs rendus facultatifs en mémoire).
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplatePackageRepository.kt` — 9 IDs Beauty pointant les 3 ZIP sources (version/packageId = source).
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/AppCaptureContract.kt` — trois mappings de réponses (T1/T2/T4).
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt` — condition d'identité étendue (logique de session inchangée).
- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt` — suppression des fallbacks Beauty ; vue de validation pour l'assemblage ; compatibilité via la table.
- `vitrine-video-app/src/main/assets/mockup/vitrine-video-maquette.html` — cinq questions exactement pour b1/b2/b4 (`q-produit` visible, `q-accroche` masqué).
- `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt` — tests A–G.
- `docs/checkpoints/V18/V18_9_BEAUTY_THREE_TEMPLATE_BINDING_REPORT.md` — ce rapport.

## 5. Fichiers protégés non modifiés

`CameraXSceneRecorder.kt`, `RecordingCountdown.kt`, `VitrineMediaPlayer.kt`, `vitrine-render-engine/` (moteur, `TemplateJobAssembler`, `TemplatePackageLoader`, `BeautyT1ContractParser`, shaders), les trois ZIP sources, les bibliothèques musicales, `android-v17-bridge.js`, `scenes/`, `vue.html`/`vue.js`/`vue.css`, les gabarits Commerce/Restauration, workflows, Gradle, contrats de capture.

## 6. Mapping des réponses (cinq questions, pas six — règle complémentaire)

| Réponse Beauté | T1 → RESTAURATION-T2 | T2 → COMMERCE-T1 | T4 → RESTAURATION-T5 |
|---|---|---|---|
| salon | `nom` | `nom` | `nom` |
| service | `produit` | `produit` | `offre` |
| prix | `prix` | `prix` | `prix` |
| ville | `quartier` | `quartier` | `quartier` |
| contact | `whatsapp` | `whatsapp` | `whatsapp` |

Le sixième champ source (`accroche` pour COMMERCE-T1 et RESTAURATION-T2, `contenu` pour RESTAURATION-T5) reste **facultatif et vide** dans la **vue de validation en mémoire** (`LoadedTemplatePackage.copy(formSpec, jobSchemaConstraints)`). **Aucune valeur inventée, copiée ou générée** ; le ZIP source et son JSON restent strictement identiques.

## 7. Durées de capture (guides sources, appliquées par `CaptureDurationPolicy` au RenderPlan réel)

- RESTAURATION-T2 : `[6, 8, 7, 9]` ; RESTAURATION-T5 : `[6, 8, 7, 9]` (guides vérifiés) ; COMMERCE-T1 : `[8, 10, 9, 11]` (guide officiel). **Pas de durée commune hardcodée ; pas de fallback Beauty.**

## 8. Tests V18.9 (A–G)

| Test | Vérification | Statut |
|---|---|---|
| A | Neuf associations exactes + versions + chemins ZIP + contrôles négatifs | **EN COURS (CI)** |
| B | Chargement registre : 3 ZIP sources, identité/version, 9 routes | **EN COURS (CI)** |
| C | Mappings formulaires + vue de validation (required=false, requiredResponses) | **EN COURS (CI)** |
| D | Pas de fallback Beauty ; durées guides ; CaptureDurationPolicy | **EN COURS (CI)** |
| E | Bibliothèques T2/T5 + catalogue COMMERCE-T1 + rotation | **EN COURS (CI)** |
| F | Vue Beauty dans le flux d'assemblage ; montages sources | **EN COURS (CI)** |
| G | Huit gabarits validés + BEAUTE-T1 historique + correctifs V18.5.2/V18.7/V18.8 | **EN COURS (CI)** |

## 9. Run / APK

- **Run** : (numéro après déclenchement)
- **Statut** : (résultat)
- **APK** : (identifiant, nom, taille, SHA-256 — **uniquement si la CI complète est verte**)

## 10. Tests physiques

**Non réalisés** dans ce sandbox (appareil non connecté) ; le diagnostic du bug à 76 % relève d'un essai physique par le fondateur après installation du nouvel APK. Le parcours du bouton « Retour aux scènes » n'a pas été modifié : la destination reste déterminée par l'état réel de la session (les prises validées sont conservées à l'échec de montage — `onRenderFailed` préserve la session).
