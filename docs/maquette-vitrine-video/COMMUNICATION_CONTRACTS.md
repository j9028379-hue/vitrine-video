# Contrats de communication interne (maquette) — OBSERVÉ

## 1. DOM / CustomEvents (document)

| Événement | Source → Cible | Payload (detail) | Consommateur |
|---|---|---|---|
| `vitrine:etapes-action` | etapes/* | `{action, ...}` (next/back/restart…) | Bridge + écouteurs internes page |
| `vitrine:parcours-action` | parcours/* | `{action, sector, language}` | Bridge → navigation |
| `vitrine:formats-action` | formats/* | `{action, sector, format, language}` | Bridge (ex. `select` → ouvre la question) |
| `vitrine:presentation-action` | presentations/* | `{action, presentationId, language}` | Bridge |
| `vitrine:pays-action` | pays/* | `{action, countryCode, language}` | Bridge (paiement PSPILL Simulator côté Android) |
| `vitrine:pass-action` | pass/* | `{action, passType?, language}` | Bridge |
| `vitrine:suite-action` | suite/* | `{action, format, language}` (questions) | Bridge |
| `vitrine:avant-tournage-action` | avant-tournage/* | `{action, ...}` | Bridge |
| `vitrine:scene-action` | scenes/guide.js | `{action:'start'|'next'|'retry', sceneIndex}` | Bridge |
| `vitrine:review-action` | previsualisation/vue.js | `{action, requestId, creationId, videoId}` | Bridge |
| `vitrine:review-fullscreen` / `vitrine:result-fullscreen` | vue/resultat | `{active:bool}` | Hôte natif (cache barres) |
| `vitrine:result-action` | resultat/resultat.js | `{action:'share'|'save'|'restart', requestId, creationId, videoId, mode, credits}` | Bridge |
| `vitrine:renouvellement-action` | renouvellement/* | `{action, ...}` | Bridge |
| `vitrine:montre-action` | montre (écran s-montre) | `{action,...}` | Bridge |
| `vitrine:pass-audio-error` | pass/* | `{}` | écoute interne |
| `vitrine:host-request` | android-v17-bridge.js | `{operation, requestId, creationId, …}` | Hôte natif (Android) |
| `vitrine:result-action` (detail 'share'/'save') | resultat | … | natif → partage système / sauvegarde entitlement |

`bubbles: true, cancelable: true` ; écouteurs via document/window — voir `touch.js` double-tap guard : certains clics rapides sont absorbés côté produit (adaptateur tactile).

## 2. WebView ↔ Android

- Entrant (JS → native) : `VitrineJsBridge.openSceneCamera(sceneIndex)` ; bridge collecte `vitrine:*-action` selon mapping opérateur; `android-v17-bridge.js` émet `vitrine:host-request` avec `operation`.
- Entrant (native → JS) : `window.VitrineNativeCallback.*` (`handleAndroidBack`, `applySystemInsets` — déclarés dans `android-v17-bridge.js`; `handleBackDispatcheded` n'existe nulle part) ; WebView expose sans aucun token privé; hôte legacy `appassets.vitrinevideo.local` intercepté par `AssetWebViewClient` (AssetWebRequestHandler.kt, restauré 781b3b2, branché par MainActivity, `ENTRY_URL` legacy) ; l'hôte de livraison V17 actif (DeliveryMainActivity) charge directement `file:///android_asset/mockup/v17/etapes/index.html?ecran=langue&lang=fr`.
- Sortants vers serveur : **aucun** (maquette = hors-ligne) — voir SIMULATION_AND_SERVER_BOUNDARY.md.

## 3. postMessage / callbacks

- Iframe↔parent : **aucun postMessage** dans la maquette actuelle (toutes les pages sont soeurs, pas d'iframes) — OBSERVÉ.
- Callbacks camera → revue : non branchés côté maquette ; le natif appelle `render.prepare` via bridge (voir WIRING_MAP/06).

## 4. sessionStorage / localStorage

- `vv-scroll:<path+search>` : position de défilement sauvegardée (avec anti-anim `no-anim` au retour arrière) — OBSERVÉ.
- `vv-back` : marqueur de retour arrière (anti-animation) — OBSERVÉ.
- Réponses questionnaire : mémoire de page ; **pas de réhydratation** au rechargement dans la maquette.
- Natif : `SessionLifecycleManager` (fichiers privés) ; **jamais exposé en JS**.
- WebViewAssetLoader : pas de partage de Vault/Token avec navigateur normal.

## 5. URL params (entrées)

`lang` (fr|en), `secteur` (commerce|restauration), `ecran` (etapes: langue|accueil|abonnement|actif-express|actif-pro|hors-ligne), `format` (t1..t4,r1..r4,b1,b2,b4), `requestId`, `creationId`, `videoId`, `progress`, `mode`, `credits`, `specialite` (beauté), `pass` (pass). Aucun secret en URL.

## 6. IDs de corrélation

- `creationId` : chaîne opaque session courante (conservée de bout en bout) ; `requestId` : unique par demande bridge ; `videoId` : résultat rendu ; `sceneIndex` : 1..4. Persistance des GIDs : côté natif ; la maquette ne génère pas de GID réel (placeholders/fixtures).

## 7. Échec

- Bridge call sans hôte : `vitrine:host-request` non consommé ; la page reste fonctionnelle en solo.
- `result-action` sans natif : message d'état affiché (partagé simulé via dialogue web) ; jamais de faux succès natif.
- Sources : `android-v17-bridge.js`, `resultat/resultat.js`, `previsualisation/vue.js`, validation tooling.
