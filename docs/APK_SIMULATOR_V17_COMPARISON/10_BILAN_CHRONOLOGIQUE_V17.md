# Bilan chronologique — simulateur officiel V17

## Statut et périmètre

**Résultat de cette passe : parcours navigateur complet du simulateur officiel V17, en simulation uniquement.** Le parcours principal FR / Commerce / T1 a atteint les quatre scènes, le loading, le résultat, Enregistrer, Partager et Recommencer. Il ne constitue **ni une preuve Android, ni une capture, un montage Media3, un MP4 produit, un paiement, un stockage ou un partage réel**.

- Branche : `arena/e215e9ae-vitrine-video`
- Base : `3b2de8bb87ab201799fda86ec7dd93e3f7f2f15f`
- HEAD du checkout : `15403f738621c77056f5f7cf035608989fe23efb`
- Simulateur : `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html`
- SHA-256 du simulateur : `8f8f7ca5f97593a98100f7008b5a34ca6d3b9f39895db4481fed7738e8915470`
- Serveur utilisé : `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/tools/serve_simulator.py`, port `8080`, SHA-256 `21f674ec962aec25de2782830c2b165f23e76c645afbdc0a833960b98a6d3482`
- Aucun fichier produit, simulateur, moteur, ZIP ou fixture n’a été modifié dans cette passe. Seuls le pilote de test temporaire et ce bilan ont été adaptés ou ajoutés ; les fichiers préexistants du worktree n’ont pas été réécrits.

### Légende des preuves

| Marque | Signification |
|---|---|
| **P** | Clic ou remplissage Playwright sur les vrais contrôles de la maquette dans l’iframe. |
| **S** | Aide du simulateur : overlay `.lov`, permission/caméra simulée, saut direct `#cj`, contrôles de test `#c0`, `#cend`, `#cx`, `#cb`, `#cf`/`#cq`, ou attente d’un timer du simulateur. |
| **M** | Commande programmatique de média utilisée par le pilote, ici la pause de l’audio d’introduction pour rendre la suite déterministe. |
| **A** | Lecture purement statique du HTML, des scripts extraits, du serveur ou des annexes ; aucune exécution déduite de cette lecture. |

Les événements `vitrine:*` observés sont des événements émis par les pages de maquette dans l’iframe. Leur présence ne prouve pas l’appel d’un pont Android ou d’un composant natif.

## 1. Chronologie des essais

| Ordre | Essai | Issue et statut de la preuve |
|---:|---|---|
| 1 | Premiers runs accélérés | Deux arrêts du pilote (`#listen` masqué pendant la lecture, puis attente du loading) ont été corrigés dans le pilote. Ce sont des erreurs de scénarios Playwright, pas des échecs produit établis. |
| 2 | Run accéléré `/tmp/pw/trace-official-v17.json` | `TRACE_COMPLETED_BROWSER_SIMULATION_ONLY`, 42 snapshots, erreurs page/console vides, 13 requêtes `net::ERR_ABORTED`. Il utilise `__fast=true`, `#cz0`, `#cfill` et les aides `.lov` : il n’est pas retenu comme preuve temps réel. |
| 3 | Premier run temps réel `/tmp/pw/trace-official-v17-realtime.out` | `TRACE_FAILED` après 39 étapes, en attendant `#SC .lov [data-app]` après l’overlay de partage. Loading et résultat avaient été atteints, mais Partager et Recommencer n’étaient pas validés par ce run. |
| 4 | Analyse de l’arrêt temps réel | Le pilote ouvrait Partager alors que la simulation Enregistrer attend encore 900 ms. Les snapshots montrent ensuite le crédit consommé et la vidéo débloquée, avec l’overlay refermé. Le code statique de `output()` confirme que la fin d’Enregistrer efface aussi cet overlay. C’est une course du pilote cohérente avec les observations, pas la preuve d’un défaut Android. |
| 5 | Run temps réel corrigé et remplissage réel `/tmp/pw/trace-official-v17-final.json` | `TRACE_COMPLETED_BROWSER_SIMULATION_ONLY`, 43 snapshots, `__fast=false`, six champs remplis avec Playwright `fill`, attente explicite de la fin d’Enregistrer. C’est la trace principale de référence de cette passe. |
| 6 | Tests ciblés secondaires | Trois rapports distincts couvrent navigation/formulaire, lecture/resultat et Pass/reprise. Ils ne sont pas fusionnés avec le parcours principal et ne rendent pas la couverture exhaustive. |

## 2. Parcours principal temps réel — FR / Commerce / T1

La table suivante est la chronologie unique du run de référence. Les quatre boucles de scènes sont regroupées sans changer leur ordre ; les 43 observations complètes sont dans `/tmp/pw/trace-official-v17-final.json`.

| Ordre | Étape observée | État ou événement notable | Preuve |
|---:|---|---|---|
| 1 | `s-lang` initial | Langue `fr`, trois crédits, prises `[0,0,0,0]`, aucune vidéo. | observation **P** |
| 2 | Sélection Français puis introduction | Événements `vitrine:etapes-action:language`, puis `next` ; écran `s-intro`. | **P** |
| 3 | Audio d’introduction | Lecture lancée par le bouton, puis pause programmatique du pilote pour continuer. | **P + M** |
| 4 | Secteur | `s-sector`, événement `next` de l’introduction. | **P** |
| 5 | Commerce, présentation, modèle | Choix `commerce`, présentation Commerce, choix `t1`, puis questions ; événements `parcours:select`, `presentation:next`, `formats:select`, `montre:next`. | **P** |
| 6 | Questions T1 | Six valeurs réelles saisies : nom, produit, prix `8 000 FCFA`, accroche, quartier et WhatsApp. Les six réponses sont présentes dans `LV.ans.t1`. | **P** |
| 7 | Préparation de la scène 1 | Soumission des questions, `s-guide-intro`, puis `s-capture` scène 1. | **P** |
| 8 | Scène 1 | `s-film-intro`, demande de permission, overlay caméra, enregistrement simulé, puis `s-review` avec prises `[1,0,0,0]`. | **P + S** |
| 9 | Validation de la scène 1 | `vitrine:review-action:next-scene` ; retour au guide de la scène 2 avec prises `[2,0,0,0]`. | **P** |
| 10 | Scènes 2, 3 et 4 | Répétition ordonnée film intro → caméra simulée → revue → validation. La revue de la scène 4 a les prises `[2,2,2,1]`. | **P + S** |
| 11 | Validation de la scène 4 | Événement `vitrine:review-action:editing` ; `s-loading`, prises finales `[2,2,2,2]`. Progression observée à 3 %, puis 24 % dans le snapshot temps réel. | **P + S** |
| 12 | Résultat | `s-result`, vidéo `video-…` créée par le simulateur, élément vidéo avec `readyState=4` dans le snapshot, trois crédits avant sortie. | observation **S** |
| 13 | Enregistrer | Événement `vitrine:result-action:save`, statut « Enregistrement en cours… ». Après l’attente de fin du simulateur : deux crédits et la vidéo dans `LV.unlocked`. Aucun fichier n’est exporté. | **P + S** |
| 14 | Partager | Événement `vitrine:result-action:share` ; overlay avec WhatsApp, Facebook, TikTok et Bluetooth. Le crédit est déjà à deux après Enregistrer. | **P + S** |
| 15 | Retour du partage | Clic sur l’aide `.lov [data-app="WhatsApp"]` ; overlay refermé, deux crédits, même vidéo. Aucun partage externe n’est exécuté. | **S** |
| 16 | Recommencer — Rester | Boîte de confirmation ouverte, puis « Rester » ; la vidéo, les réponses et les prises sont conservées. | **P** |
| 17 | Recommencer — confirmation | Nouvel événement `vitrine:result-action:restart` ; retour à `s-formats-commerce`, prises `[0,0,0,0]`, réponses vides, vidéo courante absente et nouvelle `creationId`. Les deux crédits restants et l’ancienne vidéo dans `unlocked` sont conservés par l’état du simulateur. | **P + S** |

**Contrôle du run :** 43 snapshots ; `errors=[]` et `consoleErrors=[]`. Treize requêtes média ont échoué avec `net::ERR_ABORTED`. Le rapport ne transforme pas ces annulations en erreurs JavaScript, mais leur cause individuelle reste à établir.

## 3. Tests ciblés — résultats et limites

Ces scénarios sont des observations supplémentaires du même simulateur. Ils ne doivent pas être lus comme des parcours Android ni comme une validation exhaustive des 156 contrôles.

| Rapport | Observations | Couverture constatée | Erreurs JS / console | Requêtes annulées |
|---|---:|---|---:|---:|
| `/tmp/pw/targeted-ui.json` | 81 | Parcours initial FR/EN et retours ; secteurs Commerce, Restauration, Beauté ; spécialités Coiffeur/Coiffeuse/Esthéticienne ; modèles T2–T4, R1–R4, B1/B2/B4 ; échantillons audio présentation/modèle ; aide en ligne/hors ligne ; champs vides/partiels ; devise Naira/FCFA ; retours Questions/Guide. | 0 / 0 | 23 |
| `/tmp/pw/secondary-ui.json` | 60 | Plein écran résultat/revue ; annulation du partage ; quatre destinations simulées ; Enregistrer puis Partager sans second débit ; hors ligne et Réessayer ; guide audio ; lecture/pause revue ; Refaire et Quitter. La partie caméra/revue est explicitement accélérée avec `__fast=true`. | 0 / 0 | 14 |
| `/tmp/pw/pass-ui.json` | 59 | Crédits gratuits à zéro, abonnement, pays BJ, refus et confirmation simulés de paiement, Pass Pro/Express, renouvellement, continuation gratuite après échec, fermeture/réouverture et plein écran du simulateur. Les sauts directs et contrôles de test sont marqués **S**. | 0 / 0 | 18 |

### Observations particulières à ne pas sur-interpréter

- **Navigation et formulaires :** les retours et les choix de secteurs/modèles ont produit les écrans attendus du simulateur. Les champs requis vides restent sur `s-questions` avec validation native du navigateur. Le sélecteur de devise transforme bien le prix en `8 000 Naira`, puis revient à `8 000 FCFA`. Cela ne valide pas les contrats `requiredKey` des paquets ni leur injection Android.
- **Aide :** le parcours en ligne affiche l’overlay de support qui dit explicitement qu’aucun vrai numéro n’est utilisé et que rien n’est envoyé. Le mode hors ligne affiche le message de connexion. Aucun appel Cloudflare ou WhatsApp réel n’est prouvé.
- **Lecture :** les pistes de présentation, de modèle, du guide et de la revue ont avancé en lecture ; les commandes pause, avance/recul du guide et plein écran ont changé l’état du lecteur. La pause de l’audio d’introduction du parcours principal est une commande **M**, pas un clic de pause.
- **Partage :** l’annulation par le bouton Retour Android du simulateur laisse trois crédits et aucune vidéo débloquée. Dans des runs neufs, WhatsApp, Facebook, TikTok et Bluetooth consomment chacun un crédit simulé. Après Enregistrer puis Partager la même vidéo, le solde reste à deux crédits. Ce sont des règles de l’overlay V17, pas des envois réels.
- **Hors ligne :** avec la connexion du simulateur réglée sur `off`, Enregistrer ouvre `s-no-network` sans consommer de crédit ; Réessayer revient au résultat avec trois crédits.
- **Pass :** le refus du paiement simulé ouvre `s-echec`. La confirmation simule Pro ou Express, sans argent. Pro affiche « Illimité » ; Express passe de six places à cinq après Enregistrer, puis le partage de la même vidéo est gratuit dans la maquette. Le bouton de test `#cend` ouvre l’écran de renouvellement ; la vidéo et sa `creationId` sont conservées lors du retour au résultat.
- **Reprise du simulateur :** `#cx` referme puis rouvre l’iframe ; dans le scénario testé, écran, vidéo et `creationId` sont retrouvés. Cela ne prouve pas la persistance native Android.
- **Erreurs :** l’écran `s-echec` du refus de paiement ne constitue pas une exécution des 65 classes d’erreur du registre statique.

## 4. Lecture statique et annexes

### Catalogue du simulateur

Les annexes existantes restent des instantanés provisoires, pas un bilan Android :

- `05_ECRANS_ET_INDEX.json` : **29** entrées d’écran, **156** contrôles, **71** transitions et **65** erreurs marquées `NOT_EXECUTED`.
- Destinations déclarées par les transitions : **43 concordantes**, **27 différentes**, **1 non comparable**. Ce sont des comparaisons statiques, pas des observations runtime.
- `s-splash`, `s-result-express` et `s-result-pro` sont des alias/entrées legacy. `s-renouvellement` a un statut spécifique.
- Anomalie non résolue : `s-review` apparaît dans les traces du navigateur et dans le mapping statique des pages, mais n’apparaît pas dans la liste `screens` des 29 entrées consultée dans `05_ECRANS_ET_INDEX.json`. Il faut réconcilier le catalogue sans déduire qu’une route est absente du produit.
- Le HTML embarqué contient les têtes `e28933a8bc66c92781b760546ae4f2fa6f5d2a1b` et `f88defa50bc4f08c9cb77687ba4a25725ed61261`, alors que le HEAD Git du checkout est `15403f738621c77056f5f7cf035608989fe23efb`. L’empreinte du fichier courant ne supprime pas cet écart d’identité des instantanés.

### Requêtes annulées

Les rapports contiennent respectivement 13, 23, 14 et 18 requêtes `/f/8f8f7ca5f975/m/...` avec `net::ERR_ABORTED`, tout en ayant `pageErrors=[]` et `consoleErrors=[]`. Le serveur contient un commentaire statique indiquant que les lecteurs média peuvent annuler leurs requêtes Range lors de la fermeture d’une page (`BrokenPipeError` / `ConnectionResetError`). Cela donne une explication plausible pour certains annulations, mais **aucune cause n’est assignée individuellement aux requêtes** sans trace resource-type/timing supplémentaire. Les médias ont parfois `readyState=4` dans les snapshots ; cela ne résout pas l’écart des requêtes annulées.

### Écarts encore à arbitrer

`08_ECARTS_A_ARBITRER.csv` conserve quinze écarts `GAP-01` à `GAP-15` : lanceur, ponts/hôtes, identités des snapshots, paquets Beauté, formulaires, identifiants, injection V17, capture, publication/stockage, crédits/pass, corrélation, renouvellement/retour, erreurs, routes/legacy et absence de validation Android. En particulier :

- `GAP-02` et `GAP-07` : les ponts et l’injection restent bloquants pour une intégration native ;
- `GAP-09` : le moment de publication MediaStore et la destination doivent être arbitrés ;
- `GAP-13` : les 65 erreurs et leurs copies FR/EN restent non exécutées ;
- `GAP-15` : aucune capture navigateur ne remplace les tests CameraX, Media3, MP4, stockage, paiement et appareil.

Les tests de cette passe peuvent documenter le comportement de la maquette, mais ne ferment pas ces écarts sans validation native correspondante.

## 5. Identités historiques conservées

Ces identités sont des références d’audit, pas une nouvelle comparaison ou une exécution :

- Référence Git : `781b3b2667ae18704f0f1ceaa3ceb06646556b37`.
- APK historique : `google_drive/VitrineVideo-APK-ORIGINALE-reference.apk`.
- SHA-256 de l’APK : `8f1f704888ac3006d59beefb4e2afffc165cd4b63911a1d99c15bcd8ffc7df78`.

## 6. Artefacts et suites recommandées

- Trace principale : `/tmp/pw/trace-official-v17-final.mjs`, `/tmp/pw/trace-official-v17-final.json`, `/tmp/pw/trace-official-v17-final.out` et captures `/tmp/pw/trace-final-*.png`.
- Traces ciblées : `/tmp/pw/targeted-ui.json`, `/tmp/pw/secondary-ui.json`, `/tmp/pw/pass-ui.json`, avec leurs `.out` et captures associées.
- Catalogue et extraction statique : `/tmp/simulator-data.json`, `/tmp/v17-sim-current-data.json`, `/tmp/v17-sim-current-vf.json`, `/tmp/v17-sim-source/`.
- Annexes provisoires : `01_SOURCES.json`, `03_ROUTES_SIMULATEUR.csv`, `04_CONTROLES_SIMULATEUR.csv`, `05_ECRANS_ET_INDEX.json`, `06_PAQUETS_FORMULAIRES.json`, `08_ECARTS_A_ARBITRER.csv`, `09_VALIDATION_ARTEFACTS.json`.

Prochaines validations, à exécuter séparément et datées :

1. instrumenter les requêtes annulées avec resource type, frame et timing, puis vérifier le serveur sans modifier le simulateur pendant l’audit ;
2. réconcilier `s-review` et les destinations/écarts du catalogue sur une même identité de commit ;
3. arbitrer les `GAP-01` à `GAP-15`, en commençant par les ponts, l’injection, la publication et les erreurs ;
4. faire une validation Android distincte : build, lancement, CameraX, quatre prises, Media3, MP4, stockage privé/publication, droits/crédits, paiement TEST_ONLY, partage/Enregistrer, persistance, retours et copies FR/EN des erreurs.

## 7. Addendum 2026-12-23 — resynchronisation du simulateur avec le produit V17

Cette section remplace, pour l’APK de comparaison, les identités et comptages figés ci-dessus. Elle ne constitue pas une nouvelle validation Android.

- Branche `arena/e215e9ae-vitrine-video`, HEAD `6ba31751956be15faa84383f869c2854141c6e74`.
- Simulateur : `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html`  131 265 485 octets  SHA-256 `6b6ca950810f619db671b537bcddbf7506deb80d5eaa6b111ce66a792f21f232`.
- Resynchronisation produit → simulateur : `python3 tools/sync_simulator_to_product.py` puis `--check` → `SIMULATOR_PRODUCT_IDENTICAL: 481 files, 469 blobs; data=canonical`.
- Le payload embarqué contient désormais **30 écrans, 157 contrôles, 72 transitions et 65 erreurs** (étaient 29 / 156 / 71).
  - Nouvel écran `s-free-preview` (« Aperçu gratuit », `apercu-gratuit/index.html?lang=fr`, `RUNTIME_SCREEN_CONTRACT`, 1 contrôle `#ok-voir-video`, captures `i409`/`i410`, ligne CSV 158). Le montage terminé y mène via `ROUTE-17-01` (`NATIVE_RENDER_SUCCESS_PROVEN`) ; `ROUTE-17-03` (`BRIDGE_CHAIN`, `CONDITIONAL_ROUTE_PROVEN`) décrit « OK, voir ma vidéo » → `s-result`.
  - Destinations déclarées : **44 concordantes**, 27 différentes, 1 non comparable (était 43 / 27 / 1).
  - `route_proof_disposition` : `EXACT_ROUTE_PROVEN` 31, `CONDITIONAL_ROUTE_PROVEN` 7 (était 6).
  - `control_status` : `NON_PROUVE` 139, `A_CORRIGER` 13, `BLOQUANT_APK` 5 (était 138 / 13 / 5).
  - `screen_status` : 26 `RUNTIME_SCREEN_CONTRACT`, 3 `ALIAS_OR_LEGACY_CATALOGUE_RECORD`, 1 `VALIDATED_UPDATED_MOCKUP_REQUIRED_ANDROID_WIRING`.
  - Captures `i393`–`i408` (écran résultat, 16 variantes FR/EN × crédits 0/1/2/3, erreur, expiration, Express, PRO) recapturées depuis le rendu produit courant (serveur statique local de la maquette validée, guides tactiles masqués) ; rectangles `keys` réécrits dans l’espace 390 × H attendu par l’overlay du simulateur.
  - Sélecteurs `s-result` alignés sur le DOM produit : `#video-play`, `#balance-value`, `#share`, `#save`, `#restart` (respectivement ex-`#result-play`, `#credit-digit`, `#result-whatsapp`, `#result-save`, `#result-restart`) ; libellés Enregistrer unifiés sur « Enregistrer sur le téléphone » / « Save on your phone » (captures, CSV de câblage, matrices `01`/`03`/`26`, contrat, `04_ROUTE_CATALOG_29`). Les lignes alias catalogue (`s-result-express`, `s-result-pro`) conservent leurs sélecteurs historiques en `LEGACY` / « ne pas binder », avec libellés actualisés.
  - `03_ROUTES_SIMULATEUR.csv` (72 lignes), `04_CONTROLES_SIMULATEUR.csv` (157 lignes), `01_SOURCES.json`, `05_ECRANS_ET_INDEX.json`, `09_VALIDATION_ARTEFACTS.json` régénérés avec l’empreinte courante.
- Vérification navigateur : harnais `/tmp/pw/v17-free-preview.mjs` **12/12** (erreurs page/console vides) sur `127.0.0.1:4262` ; fumée simulateur `:8080` — 16 sections, écran « Aperçu gratuit » cliquable avec capture et point chaud 158, écran `s-result` avec captures et points chauds 94–98, 0 erreur JS/console.
- Reste ouvert (inchangé) : `GAP-01` à `GAP-15` — notamment `GAP-02`/`GAP-07` (ponts), `GAP-09` (publication MediaStore), `GAP-13` (65 erreurs, copie FR/EN à approuver), `GAP-15` (aucune validation appareil). L’écart d’identité des instantanés (`data.heads` `e28933a8…` / `f88defa5…` vs HEAD Git) demeure.
- `s-review` apparaît dans les traces navigateur mais pas dans la liste `screens` du catalogue : à réconcilier séparément (voir §4).

## 8. Addendum 2026-12-27 — retrait de s-fin-abo et ledger renouvellement

Cette section remplace, pour l’APK de comparaison, l’identité et les comptages figés du §7. Elle ne constitue ni une nouvelle validation Android ni une exécution navigateur.

- Branche `arena/e215e9ae-vitrine-video`, HEAD `6ba31751956be15faa84383f869c2854141c6e74` (base `3b2de8bb87ab201799fda86ec7dd93e3f7f2f15f`).
- Simulateur : `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html` — 131 265 540 octets — SHA-256 `049cbd346ae91f4c483feb22cf3128ee99967f8d847a30a79f5dc491d14d89d0`. L’identité `6b6ca950810f619db671b537bcddbf7506deb80d5eaa6b111ce66a792f21f232` (131 265 485 octets) enregistrée au §7 est conservée à titre historique et ne correspond plus au fichier courant.
- Resynchronisation produit → simulateur : `python3 tools/sync_simulator_to_product.py --check` → `SIMULATOR_PRODUCT_IDENTICAL: 481 files, 469 blobs; data=canonical`. Les blocs de données pilotés (écrans, états, tête, backlog, décisions, lignes CSV produit) étaient déjà canoniques ; seuls `od`/`rows` avaient dérivé lors de la régénération du ledger, les transitions embarquées (`trans`, `transSum`), les événements embarqués (`events`) et les libellés UI associés ont été réécrits par cette passe.
- Le fondateur a tranché (directive consignée dans la tâche) : `s-fin-abo` est retiré ; `renouvellement/` est le **seul** écran de fin de Pass payé. L’onglet transitions du simulateur liste désormais **69 lignes** : 65 déclarations catalogue résiduelles (les 6 déclarations `ROUTE-26-01`, `ROUTE-27-01`, `ROUTE-28-01…04` archivées), les 3 actions fondateur (`ROUTE-30-01…03`, `CONDITIONAL_RENEWAL_WEB_ROUTE_SOURCE_PROVEN`, portée source uniquement) et la chaîne intercepteur `ROUTE-17-03`.
  - Destinations déclarées : **47 concordantes**, **21 divergentes**, **1 non comparable** (alias de démarrage).
  - `route_proof_disposition` embarqué : `EXACT_ROUTE_PROVEN` 31, `CONDITIONAL_ROUTE_PROVEN` 7, `CONDITIONAL_RENEWAL_WEB_ROUTE_SOURCE_PROVEN` 3 (et les dispositions non listées ci-dessus selon la matrice FORWARD).
  - Contrat d’événements embarqué : **16** (étaient 14) — ajout de `vitrine:free-preview-action` et `vitrine:renouvellement-action` ; libellé UI « Les 16 contrats d’événements du pont ».
  - 30 écrans, 157 contrôles, 65 erreurs inchangés ; `control_status` : `NON_PROUVE` 139, `A_CORRIGER` 13, `BLOQUANT_APK` 5 ; 11 anciens sélecteurs conservés barrés.
- Régénération du pack APK de comparaison : `03_ROUTES_SIMULATEUR.csv` (69 lignes + colonnes `source_scope`/`source_sha256`), `04_CONTROLES_SIMULATEUR.csv` (157 lignes, empreinte courante), `01_SOURCES.json`, `05_ECRANS_ET_INDEX.json` (transitions 69, concordant 47 / différent 21 / non comparable 1), `09_VALIDATION_ARTEFACTS.json` (`route_rows` 69, `active_product_source_diff_from_HEAD` = 20 fichiers `vitrine-video-app/` modifiés vs HEAD). `06_PAQUETS_FORMULAIRES.json` et `08_ECARTS_A_ARBITRER.csv` inchangés (aucune dépendance au simulateur). `04_ROUTE_CATALOG_29.json` marqué `SUPERSEDED_BY_CURRENT_WIRING_LEDGER` (identité historique conservée).
- Ledger documentaire régénéré et aligné (`WIRING_MAP/`) : `01`, `02`, `FORWARD_TRANSITION_PROOF_MATRIX`, `03`, `13`, `15`, `16` (EV001–EV069), `26`, `00`, `MAPPING_COMPLETION_REPORT`, `04_BUSINESS_RULES`, `12_ERROR_RECOVERY`, READMEs FR/EN, `19_SCREEN_TO_FEATURE_WIRING.mmd`. Exécution locale du validateur : `python3 tools/validate_wiring_map.py` → **`DOCUMENTATION_VALIDATION=PASS`** (contrôle structurel ; paquet `jsonschema` absent, donc pas d’affirmation de validation JSON Schema). `G1–G9` des gates consignées dans `MAPPING_COMPLETION_REPORT.json` sont à jour (30/157/142 bound +4 `BLOCKED_REQUIRED_ANDROID_WIRING`/11 legacy ; 69 lignes forward ; 41 retours UI/système ; OD-007/OD-014 clos fondateur 2026-12-23).
- **Validation navigateur NON exécutée dans cette passe** — aucun binaire navigateur n’est disponible dans cet environnement ; les tests Playwright précédemment archivés (12/12 aperçu gratuit, voix renouvellement FR/EN) restent des preuves archivées et ne couvrent pas les modifications de cette passe. Vérification statique uniquement (parse JSON embarqué, `--check` du synchronisateur, cohérence des compteurs). Toute revendication d’exécution doit être re-prouvée avant commercialisation.
- Reste ouvert et inchangé : le bridge Android ne livre toujours pas `paid_pass_expired` (`MainActivity.handleRenewalAction` absent) — la surface renouvellement est intégrée et source-mappée mais **non prouvée sur appareil** ; les 65 copies UX FR/EN restent à approuver ; Save/Share local dépend encore du réseau et du débit anticipé ; décision d’arbitrage R7 (nom exact de l’événement hôte) toujours ouverte ; aucune carte/ZIP source n’a été réanalysée.
- Écart d’identité des instantanés (`data.heads` `e28933a8…` / `f88defa5…` vs HEAD Git) demeure et est consigné dans `GAP-03` (`08_ECARTS_A_ARBITRER.csv`) : les matrices restent des instantanés, pas une identité HEAD.
