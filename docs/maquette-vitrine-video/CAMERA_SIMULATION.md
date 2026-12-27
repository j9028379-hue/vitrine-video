# Écran de caméra — état actuel (simulation) et raccordement futur

**Ne pas transformer en caméra native pour cette mission.** Objectif : décrire ce qui EXISTE dans la maquette, ce qui est visuel, ce qui est persistant, ce qui est consommé ensuite, et le point de raccordement CameraX.

## 1. Ce qui existe réellement dans la maquette (OBSERVÉ / SIMULÉ)

| Étape | Source réelle | Statut |
|---|---|---|
| Guide introductif (`K`) | `avant-tournage/guide-intro.html` (+ `guide-intro.js`, `.css`) — « Instructions de tournage », progression A→D | OBSERVÉ |
| « Parle fort » (`M`) | `avant-tournage/parle-fort.html` (+ `parle-fort.js`) — **aucun capteur, aucune gate** : bouton qui ouvre la caméra native | OBSERVÉ |
| Scènes guidées S1..S4 (`O`→`V`) | `scenes/guide.html` + `guide.js` + `donnees-scenes.js` (11 scènes, vidéos d'exemple embarquées) — **aucune capture** : c'est un aperçu/guide + exemple | SIMULÉ / OBSERVÉ |
| Revue d'une prise (`P`→`V`) | `previsualisation/vue.html` (+ `vue.js`) : lecteur, Refaire / Scène suivante / Passer au montage — **rejoue la vidéo d'exemple**, la « prise » n'existe pas | SIMULÉ |
| Compte à rebours / état prêt / enregistrement / arrêté / accepté / rejeté / permission refusée | **absents de la maquette** — implémentés uniquement côté natif (`CaptureActivity.java`, `CameraXSceneRecorder.kt`) | ABSENT (natif) |

La maquette ne contient donc **aucune simulation interactive de caméra** (pas de compte à rebours factice ni de flux vidéo). La « caméra simulée » documentée ici = la chaîne guide → vidéo d'exemple → revue, plus le contrat déjà présent pour l'adaptateur natif.

`duree` des scènes, identifiants de prise, session : voir `donnees-scenes.js` (scènes S1..S4 avec vidéo d'exemple associée) et `vue.js` (`requestId/creationId/videoId` en entrée).

## 2. Structure de l'écran guide (OBSERVÉ)

- `scenes/guide.html` : conteneur scène ; `guide.js` affiche titre, script, durée cible, boutons « Commencer à filmer / Scène suivante / Recommencer » ; audio d'exemple par scène.
- Données : `window.vitrineSceneData` = `{ source, scenes[11], videos[17], audios[12] }`.
- Persistance : progression des scènes acceptées non modélisée en localStorage côté maquette (état en mémoire de page). Le natif persiste les prises via `SessionLifecycleManager`.

## 3. Contrat d'état (cible d'intégration — DÉDUIT depuis WIRING_MAP/06_CAMERA_SESSION_CAPTURE_FLOW.json)

```json
{
  "camera_state": "idle|ready|countdown|recording|stopped|review|accepted|rejected|error|permission_denied",
  "session_id": "string", "template_id": "string",
  "scene_index": 1, "take_id": "string",
  "capture_uri": "string|null", "duration_ms": 0,
  "can_start": true, "can_stop": false, "can_accept": false, "can_retry": false,
  "events": []
}
```

**Implémentation réelle (Android) :** `CaptureActivity` (overlays caméra/revue) + `CameraXSceneRecorder` (permissions, bind, compte à rebours natif à l'ordre « Parle fort » → `openSceneCamera`). Callbacks : `onCameraReady`, `onCameraError`, `onRecordingTick`, `onRecordingFinished`, `onRecordingAborted`. Codes d'erreur : `PERMISSIONS_MISSING`, `NO_CAMERA_FOUND`, `CAMERA_INIT_FAILED`, `CAMERA_NOT_READY`, `INSUFFICIENT_STORAGE`, `RECORDING_ENCODE_ERROR`, `INCOMPLETE_RECORDING`, `PERMISSIONS_DENIED → settings`.

## 4. Ce qui devra être remplacé/adapté (FUTUR — hors mission)

- `scenes/` (guide + vidéo d'exemple) **conservé** comme interface de référence.
- Le bouton « Commencer à filmer » continue d'ouvrir CameraX ; l'adaptateur natif doit produire **le même contrat** (`creationId/requestId/videoId/sceneIndex`) que consomme aujourd'hui `previsualisation/vue.js`.
- Rattachement : `MainActivity.processHostCameraRequest` / `VitrineJsBridge.openSceneCamera` / `MainActivity.openSceneCamera` — voir WIRING_MAP/06 (EV004/EV016/EV017). Attention : `processHostCameraRequest` ne vérifie pas que l'écran précédent est `s-film-intro` ; lisibilité à traiter lors d'un futur chantier sécurité.
- Protection pendant une prise : `CaptureActivity.handleCameraBackClick()` annule le compte à rebours puis la prise active ; `onPause` annule la prise si l'app part en arrière-plan (comportement existant à préserver).

## 5. Distinction explicite

| Catégorie | Exemples |
|---|---|
| Réellement implémenté (local) | guide + vidéo d'exemple, revue interactive, navigation WebView |
| Simulé | capture (inexistante), validation de prise (inexistante), « enregistrement » |
| Visuel seulement | badges/overlays natifs dans CaptureActivity (Android), pas dans la maquette |
| Persisté | décompte `vv-scroll*` (sessionStorage défilement) ; le reste en mémoire de page ; natif = fichiers privés Android |
| Consommé ensuite | `vue.js` (prévisualisation) lit `requestId/creationId/videoId` ; `resultat.js` lit l'URL/bridge |
| À remplacer par adaptateur | ouverture CameraX, validation file, MediaExtractor, SHA-256 de prise — **féderating futur** |

## 6. Événements entrants / sortants (mockup)

- Sortants WebView → hôte : via `android-v17-bridge.js` (`vitrine:host-request` avec `operation` — voir COMMUNICATION_CONTRACTS.md) ; `scene-action`, `review-action` (portées maquette).
- Entrants hôte → WebView : `window.VitrineNativeCallback.*` (ex. `handleAndroidBack`, `applySystemInsets`).
