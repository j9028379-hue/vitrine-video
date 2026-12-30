# V18.7 — RAPPORT DE CORRECTION : SUPPRESSION DU BOUTON QUITTER DE LA PRÉVISUALISATION

**Mission** : retirer le bouton QUITTER du header de la prévisualisation, qui gelait la vidéo.
**Dépôt** : `j9028379-hue/vitrine-video` — **branche `integration/sandbox-781b3b2`**.
**Point de départ** : commit `c21732e` (V18.6, run #626 `52727052082` SUCCESS).
**Périmètre** : `previsualisation/vue.html`, `previsualisation/vue.js`, tests. **Correction chirurgicale** — aucun changement de capture, validation, lecteur natif, navigation ou synchronisation.

## 1. Défaut observé

Dans l'écran de prévisualisation (scènes 1 à 4) : le bouton `#flow-quit` (header `.top`, en haut à gauche) **gele la vidéo** lorsqu'on l'appuie.

## 2. Cause racine

`previsualisation/vue.js` :

```javascript
$('flow-quit').onclick=()=>{
    recap.pause();
    video.pause();
    $('quit-dialog').showModal();
};
```

Le bouton déclenche **immédiatement** `recap.pause()` et `video.pause()` **avant** d'ouvrir la boîte de dialogue. De plus, le chemin `quit-stay` ferme la boîte **sans** jamais relancer la lecture. **La vidéo est suspendue avant d'être « consommée » → gel observé.**

## 3. Corrections

### A. `previsualisation/vue.html` — retrait du bouton

Ajout de l'attribut natif **`hidden`** sur `#flow-quit`. **L'identifiant `flow-quit` est conservé dans le DOM** (pas de renommage, pas de suppression, pas de déplacement). Le bouton n'est plus visible ni accessible sur toutes les prévisualisations (1 à 4). Header, compteur, badge « Vérification », titre « Regarde ta vidéo » : **intacts**.

### B. `previsualisation/vue.js` — neutralisation du gestionnaire

```javascript
// §3-B V18.7 — le bouton Quitter a été retiré de l'interface (hidden).
// Son gestionnaire est neutralisé : il ne peut plus suspendre la vidéo ni
// l'audio ni ouvrir la boîte de dialogue — aucun gel du lecteur possible.
$('flow-quit').onclick=()=>{};
```

- **Aucun** `video.pause()` / `recap.pause()` / `showModal()` possible via ce bouton (neutre), même par événement programmatique.
- **Identifiants conservés** : `flow-quit`, `quit-dialog`, `quit-stay`, `quit-leave`.
- **`action(name)` générale inchangée** ; actions `retake`, `next-scene`, `editing` **inchangées**.

## 4. Commandes du lecteur préservées

- Bouton central Lecture/Pause (`toggle` sur `play` et `pause`), `video.play()`/`video.pause()` accessibles ;
- Bouton « Revoir avec le son » (`sound`) ; barre de progression (`seek`) ; durée ;
- Bouton REFAIRE (`flow-redo` → `retake`) ; SCÈNE SUIVANTE (`flow-next` → `next-scene` / `editing`) ;
- Fonctions `toggle()`, `syncVideo()`, `setCapture()` conservées ; gestion de chargement des médias inchangée.

## 5. Fichiers modifiés

- `vitrine-video-app/src/main/assets/mockup/v17/previsualisation/vue.html` (1 ligne)
- `vitrine-video-app/src/main/assets/mockup/v17/previsualisation/vue.js` (gestionnaire neutralisé)
- `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt` (tests V18.7 A–E)
- `docs/checkpoints/V18/V18_7_CORRECTION_REPORT.md` (ce rapport)

## 6. Protégés intacts

`git diff c21732e --stat` **vide** pour : `CameraXSceneRecorder.kt`, `RecordingCountdown.kt`, `SessionLifecycleManager.kt`, `MainActivity.kt`, `VitrineMediaPlayer.kt`, `vitrine-render-engine/`, `android-v17-bridge.js`, `scenes/`, `vue.css`, workflows, Gradle, gabarits. **Aucun fichier protégé modifié.**

## 7. Tests V18.7 (A–E)

| Test | Vérification | Statut |
|------|--------------|--------|
| A | `flow-quit` masqué (`hidden`), identifiant conservé, header/compteur/badge/titre intacts | **EN COURS (CI)** |
| B | Gestionnaire neutralisé : pas de `video.pause()`/`recap.pause()`/`showModal()`, un seul rattachement, corps neutre | **EN COURS (CI)** |
| C | Lecteur préservé : `toggle` sur play/pause, `video.play()`/`video.pause()` accessibles, `sound` intact, `toggle`/`syncVideo`/`setCapture` conservés | **EN COURS (CI)** |
| D | Navigation préservée : `flow-redo` → `retake`, `flow-next` → `next-scene`/`editing`, conditions `ready`/`capturePending` inchangées | **EN COURS (CI)** |
| E | Non-régression : `setCapture` validation stricte, notifications natives, identifiants dialogue, événement `review-action`, synchronisation V18.5.2 intacte | **EN COURS (CI)** |

## 8. Run / APK

- **Run** : (numéro après déclenchement)
- **Statut** : (résultat)
- **APK** : (identifiant, nom, taille, SHA-256 — **uniquement si le workflow complet est vert**, **nouvel APK issu de ce run**, **pas** l'APK V18.6)

## 9. Tests physiques

**Non réalisés** (émulateur non déclenché par le workflow de cette branche) ; aucune prétention de validation physique sur téléphone.
