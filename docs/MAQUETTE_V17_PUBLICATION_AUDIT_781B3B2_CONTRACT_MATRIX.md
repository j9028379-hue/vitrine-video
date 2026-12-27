# Audit de la publication VITRINE VIDÉO et matrice de contrats `781b3b2`

## Décision de jalon

**Jalon `publication examinée` : BLOQUÉ pour l'intégration.**

Cet audit est une lecture directe du commit publié, suivie d'une comparaison en lecture seule avec le commit historique exact. Il ne modifie ni la maquette, ni CameraX, ni le moteur Media3, ni les packages historiques. Il ne fusionne pas `origin/arena/e215e9ae-vitrine-video`.

La publication auditée est :

| Élément | Valeur |
|---|---|
| Dépôt | `j9028379-hue/vitrine-video` |
| Branche publiée | `arena/e215e9ae-vitrine-video` |
| Commit publié | `dee688a21320ad11b518c98b8c61dab6ee49f05f` |
| Parent déclaré par la publication | `bfa5515e78cc8d1ecf837ec0eff84684de0c6518` |
| PR | `#2` — ouverte, non fusionnée |
| Référence historique comparée | `781b3b2667ae18704f0f1ceaa3ceb06646556b37` |
| Run APK historique | `47350885412` |

## 1. Vérification directe de la publication

### 1.1 Contrôles réussis

| Contrôle | Résultat | Preuve |
|---|---|---|
| Sources de la maquette | PASS | `SOURCE_MANIFEST.json` annonce 463 fichiers ; le répertoire publié en contient 463. |
| Manifeste des ressources | PASS | Les 463 chemins existent ; les 463 tailles et SHA-256 de `ASSETS_MANIFEST.json` correspondent ; total `87 423 236` octets. |
| Source-manifest / parent | PASS | `git_head_at_generation` vaut `bfa5515e78cc8d1ecf837ec0eff84684de0c6518`, qui est bien le parent du commit publié. |
| Huit packages opérationnels | PASS | Les ZIP Commerce/Restauration publiés sont octet pour octet ceux de `781b3b2` : T1, T2, T3, T4 et T1, T2, T3, T5. Aucun ZIP Beauté opérationnel n'est mélangé à cette frontière. |
| Fixture Beauté historique | PASS | `drafts/separation-baseline-781b3b2/archives-historiques/BEAUTE-T1-1.0.1.zip` correspond au ZIP Beauté de `781b3b2` et reste explicitement hors des huit ZIP opérationnels. |
| Contrats de données présents | PASS | `DATA_CONTRACTS.json` expose 11 questionnaires (`t1..t4`, `r1..r4`, `b1`, `b2`, `b4`), les scènes, vidéos, audios et le résultat. |
| Documentation fonctionnelle | PASS | Écrans/états, parcours, caméra simulée, progression/montage/résultat, templates, communication, passes/crédits, frontière serveur, runbook et matrice de tests sont présents. |

Empreintes exactes des huit packages, déjà confirmées dans `docs/REFERENCE_APK_781B3B2_EXACT_CAMERA_ENGINE_INTEGRATION_GUIDE.md` :

```text
COMMERCE-T1-2.0.0.zip       e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24
COMMERCE-T2-1.0.0.zip       2701b6de07e9446a65cc2b9f928401b12b756147d64ee20f4bdc5411162d4b0e
COMMERCE-T3-1.0.0.zip       8c60f4a4dc3dea3582bafd62a802f0ce242c6c8474adbb9ffc819ce42aaf6871
COMMERCE-T4-1.0.0.zip       7cb0971386d9797e988e8a227ed7fc7447e1ab584852ea41f7f4893b68c88f98
RESTAURATION-T1-1.0.0.zip   ce24c214d3a2e3f95030c80b003ed8b14bed9634d1b6532f161b15f71259ca76
RESTAURATION-T2-1.0.0.zip   15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c
RESTAURATION-T3-1.0.0.zip   b4a257a8888324faa0540610bae8ce04fdbb398cde6e6bee5c46b50689b8fd99
RESTAURATION-T5-1.0.0.zip   6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a
```

### 1.2 Incohérences qui empêchent la promotion

#### A. Manifeste V17 obsolète par rapport au commit publié

`tools/test_baseline_v17.js:115` lit :

```text
drafts/separation-baseline-781b3b2/v17-avant-separation.sha256
```

Le manifeste attend :

```text
98b2293381b6c8e709d045f122d80787436739fefd42f50dd579bf69553010f9
```

pour `android-v17-bridge.js`, alors que le fichier réellement publié vaut :

```text
1db7cb9993c36f1086950975dc5e15b109be0eb4d45483793fcff9993c926bee
```

Le hash attendu correspond au fichier de `aa96f44`. Le fichier publié est identique à celui de `bfa5515` et de `FETCH_HEAD`; `bfa5515` a ajouté le parcours `s-free-preview` et ses règles de retour. Il ne faut donc pas corriger ce résultat en remplaçant silencieusement le bridge : il faut régénérer le manifeste pour le commit que la publication revendique, ou republier une base cohérente.

Conséquence : `npm run test:v17-operational` échoue réellement sur cette assertion et ne peut pas être déclaré PASS.

#### B. Comptage des écrans non réconcilié

- `INDEX.md` annonce **32 écrans** (« 30 catalogue + runtime »).
- `SCREENS_INVENTORY.json` annonce `screen_count: 37`.
- L'inventaire contient 30 écrans principaux, deux états runtime (`s-review`, `s-expire`) mais avec `screen_id`/`title` nuls, puis cinq overlays/états inline : paiement simulé, plein écran résultat, confirmation recommencer, progression inline et états du guide.

Le nombre 37 peut être expliqué par une convention « catalogue + runtime + overlays », mais cette convention n'est pas celle annoncée par `INDEX.md` et les deux entrées runtime sont structurellement incomplètes. Le nombre autoritaire et la taxonomie doivent être fixés avant de générer des adaptateurs d'écran.

#### C. Contrat de qualité de publication non fermé

- `git diff --check FETCH_HEAD^ FETCH_HEAD` signale deux lignes vides finales : `SCREENS_REFERENCE.md:780` et `TEMPLATE_RULES.md:41`.
- `npm run test:v17-phase1` échoue sur les empreintes fixes de 9 sources V17. Le script vérifie encore une génération antérieure, alors que la publication contient les corrections fondateur de `bfa5515`.
- `npm run test:v10-native-flow` échoue par `ENOENT` sur `mockup/v10/android-v10-bridge.js`, volontairement absent de la publication actuelle. Ce test ne doit pas être présenté comme une validation de V17 ; le script ou son statut de surface retirée doit être clarifié.
- `npm test` n'est pas une commande définie dans le `package.json` publié ; le runbook doit utiliser uniquement les scripts existants.

#### D. Portée de preuve

Les tests V17 suivants passent dans l'arbre complet extrait du commit publié :

```text
test:v17-remediation
 test:v17-native-acceptance
test:v17-visibility
test:lot3-static
test:v17-resume-and-scenes
test:v17-restart-and-display
test:v17-delivery-adapter
```

Ils sont des tests host/JSDOM et de contrats statiques. Ils ne prouvent ni compilation APK, ni permission CameraX, ni capture physique, ni revue Media3 sur appareil, ni rendu final sur device. Le succès CI `52023059319` du checkout de travail ne transforme pas ces tests de publication en preuve device de la branche étrangère.

## 2. Comparaison avec le projet historique exact

### 2.1 Ce qui est réutilisable sans le reconstruire

Les sources exactes de `781b3b2` identifiées sont :

```text
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/RecordingCountdown.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/AppCaptureContract.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/SessionLifecycleManager.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplateCatalogue.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/TemplatePackageRepository.kt
vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/timeline/PreFlightValidator.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt
vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/PostRenderVerifier.kt
```

La chaîne historique réelle est :

```text
CameraXSceneRecorder
→ CapturedSceneTake / SceneCaptureValidator
→ CaptureProgressionStateMachine
→ revue native Media3
→ RealSessionGuard
→ TemplateJobAssembler
→ VitrineRenderEngine / Media3RenderPipeline
→ PostRenderVerifier
→ MP4 privé + URI FileProvider
```

Elle impose quatre scènes séquentielles, des prises `CAMERAX_REAL`, une acceptation explicite, un `creationId` de session, des fichiers privés contrôlés et un pré-vol avant le moteur. Ces invariants sont conservés ; aucune implémentation Web ou pseudo-moteur ne peut les remplacer.

### 2.2 Matrice des formats et des questionnaires

| UI publiée | Cible historique exacte | Forme du contrat | Compatibilité | Adaptation autorisée, plus tard |
|---|---|---|---|---|
| `t1` | `COMMERCE-T1` `2.0.0` | `nom`, `produit`, `prix`, `accroche`, `quartier`, `whatsapp` ; capture `8/10/9/11`, conservation `6/8/7/9` | **Compatible après mapping d'identifiants** | Mapper `q-*` vers les clés du package ; conserver la partition et les durées. |
| `t2` | `COMMERCE-T2` `1.0.0` | Six champs ; scènes `6/8/7/9` | **Compatible après mapping** | Réutiliser le package exact ; ne pas copier sa UI dans la maquette. |
| `t3` | `COMMERCE-T3` `1.0.0` | `q-accroche` doit devenir `demonstration`; `prix` est optionnel côté package | **Contrat mixte** | Mapper explicitement `demonstration`; arbitrer l'écart entre validation UI et optionalité moteur. |
| `t4` | `COMMERCE-T4` `1.0.0` | `commerce`, `produit`, `habituel`, `promo`, `fin`, `localisation`, `whatsapp`; `fin` optionnel côté package | **Compatible par mapper, optionalité divergente** | `q-nom→commerce`, `q-prix→habituel`, `q-promo→promo`, `q-fin→fin`, `q-quartier→localisation`; aucun défaut inventé. |
| `r1` | `RESTAURATION-T1` `1.0.0` | Six clés ; `accroche` optionnelle côté package | **Compatible par mapper** | Conserver l'ordre/les clés historiques ; ne pas rendre le moteur dépendant des libellés UI. |
| `r2` | `RESTAURATION-T2` `1.0.0` | Six clés ; `accroche` optionnelle côté package | **Compatible par mapper** | Même règle ; le prix et les règles du ZIP restent autoritaires. |
| `r3` | `RESTAURATION-T3` `1.0.0` | Six clés ; `accroche` optionnelle côté package | **Compatible par mapper** | Même règle ; conserver la partition T3 et son profil audio. |
| `r4` | `RESTAURATION-T5` `1.0.0` | `q-produit→offre`, `q-accroche→contenu`, puis `prix`, `whatsapp`, `quartier` | **Compatible uniquement avec alias explicite** | Ne jamais créer `RESTAURATION-T4`; l'alias `r4→RESTAURATION-T5` doit être testé et visible. |
| `b1` | `BEAUTE-T1-1.0.1.zip` et alias spécialité `BEAUTE-{spécialité}-T1` | Historique : `salon`, `service`, `ville`, `contact`, `prix`; seulement les deux premiers requis | **Capture/render historique partiel, mapping sémantique nécessaire** | Déclarer `q-nom→salon`, `q-produit→service`, `q-quartier→ville`, `q-whatsapp→contact`; ne pas prétendre à une correspondance de clé native implicite. |
| `b2` | Aucun package renderer dans `781b3b2` | La publication décrit quatre scènes, mais la référence historique les traite comme capture-only | **Incompatible pour rendu historique** | Conserver la maquette et la simulation ; bloquer le rendu natif tant qu'un package approuvé n'est pas livré. |
| `b4` | Aucun package renderer dans `781b3b2` | Même situation ; durées publiées `5/12/7/6` non couvertes par un ZIP historique | **Incompatible pour rendu historique** | Ne pas détourner `b4` vers T1/T2/T5 ; attendre un contrat/package explicite. |

Le fichier publié `vitrine-video-app/src/main/assets/pack-contracts.json` contient déjà une table de mapping pour les huit packages opérationnels. Elle doit rester une table de frontière contrôlée, pas devenir une nouvelle source de vérité concurrente aux `MANIFEST.json`, formulaires, guides et partitions des ZIP.

Point interne à résoudre : `suite/suite.js` force tous les champs affichés à `required=true`, alors que le contrat moteur marque notamment `t3.prix`, `t4.fin` et `r1/r2/r3.accroche` comme optionnels. La maquette peut conserver son comportement visuel, mais l'adaptateur ne doit ni réécrire les packages ni inventer des valeurs.

### 2.3 Matrice des contrats runtime

| Contrat | Maquette publiée | Référence `781b3b2` | Statut | Adaptateur futur, sans remplacement d'interface |
|---|---|---|---|---|
| Navigation / écran | Pages HTML sœurs, `vitrine:*`, `sessionStorage`, `android-v17-bridge.js` | `MainActivity` expose une WebView et des méthodes directes `openSceneCamera`, `openSceneReview`, `launchMontage`, `saveResponses`, `getSavedResponsesJson` | **Interface différente** | Garder les routes Web ; adapter uniquement l'appel entrant/sortant vers le natif. |
| Ouverture caméra | `camera.open` version 1 avec `requestId`, `creationId`, scène, format, réponses et langue | `VitrineJsBridge.openSceneCamera(sceneIndex)` puis `CameraXSceneRecorder` | **Raccord requis** | Un dispatcher natif reçoit l'intention, vérifie la session et appelle le code CameraX exact. La WebView ne fournit jamais un chemin vidéo. |
| Fin de capture | `receiveCapture` : `success/error/cancelled`, `videoId`, URI autorisée, durée, ratio | `CapturedSceneTake` après sonde MediaExtractor, SHA-256 et validation | **Raccord de représentation** | Convertir uniquement la donnée native validée en payload opaque ; l'acceptation reste native. |
| Revue / refaire | États `provisional` et `accepted`, promotion par `videoId` natif | `getReviewableTake`, `acceptScene`, `retakeScene`, `CaptureProgressionStateMachine` | **Invariant compatible** | Exposer des callbacks de résultat, sans transformer `sessionStorage` en autorité. |
| Disponibilité montage | `render.prepare` exige quatre prises acceptées et leurs `videoId` | `RealSessionGuard` exige session, source réelle, hashes, scènes et réponses valides | **Invariant compatible, payload différent** | Reconstituer les descripteurs côté natif ; refuser toute URL/prise inventée par le navigateur. |
| Progression | `pending`, `rendering` avec `0..99`, `ready`, `error` ; messages commerciaux côté page | `RenderProgress` avec étapes techniques et `RenderOutcome` | **Traduction seulement** | Traduire les états/percentages vers l'écran de chargement actuel ; conserver les codes techniques dans les diagnostics. |
| Résultat / lecture | Écran résultat de la maquette, `videoId`, `videoUri`, plein écran et reprise | MP4 vérifié, `VitrineMediaPlayer`, URI `FileProvider`, overlay historique | **Raccord URI/identité** | Envoyer une URI autorisée et un identifiant corrélé ; ne pas remplacer l'écran de résultat publié par l'ancien overlay. |
| Partage / sauvegarde | `share.whatsapp` / `export.save`, entitlement et états simulés | Partage Android et sauvegarde `MediaStore`/`FileProvider` de la référence | **Partage compatible, entitlement absent** | Réutiliser les opérations natives pour le fichier vérifié ; garder les règles de crédits/pass de la maquette tant qu'aucun service réel n'est défini. |
| Session / reprise | Snapshot Web pour continuité visuelle ; aucune réponse persistée par le navigateur seul | `SessionLifecycleManager` dans les fichiers privés, `creationId`, captures, réponses et statuts de rendu | **Autorités à hiérarchiser** | Le natif est la source de vérité ; le Web ne restaure qu'une vue après vérification d'identité et de hash. |
| Passes / crédits / paiement | Prix, pays, Express/PRO, crédits, expiration et paiement explicitement simulés | Aucun contrat entitlement/paiement équivalent dans `781b3b2` | **Absent côté historique** | Ne pas inventer d'API serveur ni d'activation historique ; conserver les simulations et documenter un contrat serveur futur séparé. |
| Serveur | Aucun `fetch`/XHR/WebSocket de la maquette ; renderer Cloudflare non câblé | Moteur local Media3 de l'APK historique | **Hors périmètre** | Pas de serveur ajouté à cette étape. |

### 2.4 Ressources et règles de non-mélange

- Les huit ZIP doivent rester ceux de `781b3b2`, y compris leurs `MANIFEST.json`, schémas, partitions, polices, audio, hashes et guides.
- `BEAUTE-T1-1.0.1.zip` est une fixture historique isolée ; les identifiants Beauté de la maquette ne donnent pas automatiquement un renderer historique.
- Le moteur exact et les classes CameraX/Media3 ne doivent pas être remplacés par les scripts de simulation, les vidéos d'exemple ou un moteur Python/HTML.
- La maquette conserve son identité, ses écrans, son parcours, ses questions, ses overlays, ses simulations de paiement, ses états de progression et ses règles d'affichage.

## 3. Définition des adaptateurs — conception uniquement

Aucun de ces adaptateurs n'est implémenté par ce document. La frontière proposée est la suivante :

1. **`V17TemplateSelectionAdapter`**
   - entrée : `sector`, `format`, `specialty` issus des routes existantes ;
   - sortie : identifiant historique explicitement autorisé ;
   - règle : `r4` devient `RESTAURATION-T5`, jamais `RESTAURATION-T4` ; `b2/b4` restent non rendables historiquement.

2. **`V17AnswerAdapter`**
   - entrée : réponses `q-*` conservées par la maquette ;
   - sortie : clés `engineKey` du contrat package ;
   - contrôle : schéma et optionalité du ZIP, refus des clés inconnues, absence de valeur par défaut silencieuse.

3. **`V17CaptureAdapter`**
   - entrée : intention `camera.open` et scène 1..4 ;
   - appel : `SessionLifecycleManager` + `CameraXSceneRecorder` exacts ;
   - sortie : `receiveCapture` corrélé, avec URI `FileProvider` et identifiant opaque ;
   - interdiction : accepter une vidéo fournie par JavaScript ou promouvoir une capture sans décision native.

4. **`V17ReviewAdapter`**
   - entrée : `REFAIRE`, acceptation, scène suivante ;
   - appel : `CaptureProgressionStateMachine`/session historique ;
   - sortie : état `pending` ou `accepted` après vérification du même `creationId` et du même `videoId`.

5. **`V17RenderAdapter`**
   - entrée : les quatre prises acceptées et les réponses mappées ;
   - appel : `RealSessionGuard`, `TemplateJobAssembler`, `VitrineRenderEngine`, `Media3RenderPipeline`, `PostRenderVerifier` ;
   - sortie : seulement `rendering 0..99`, `ready` ou `error` vers les écrans publiés.

6. **`V17ResultOutputAdapter`**
   - entrée : vidéo vérifiée et actions share/save ;
   - appel : opérations Android historiques autorisées ;
   - sortie : état d'opération corrélé, sans exposer de chemin privé absolu.

7. **`V17EntitlementBoundary`**
   - responsabilité limitée à la conservation des simulations actuelles ;
   - aucune activation réelle, API distante, PSP, webhook ou débit de crédit ne doit être déduit de `781b3b2`.

## 4. Conditions de reprise du travail

Avant toute modification de raccordement ou compilation, il faut obtenir une publication corrigée ou une décision explicite sur les points suivants :

1. régénération du manifeste V17 au même commit que les sources publiées ;
2. réconciliation `INDEX.md` / `SCREENS_INVENTORY.json`, avec identifiants des états runtime ;
3. correction ou reclassement de `test:v17-phase1`, des fins de fichier et de la commande `npm test` ;
4. décision sur l'optionalité UI/moteur et validation du mapping `b1` ;
5. contrat/package approuvé pour `b2` et `b4`, ou maintien explicite en simulation/capture-only ;
6. nouvelle exécution complète des tests host, puis preuve séparée compilation/device.

**État final de cette étape :** la publication et ses limites sont documentées, la matrice et la frontière d'adaptateurs sont définies, mais CameraX, le moteur et toute fusion de la branche publiée restent volontairement non intégrés.
