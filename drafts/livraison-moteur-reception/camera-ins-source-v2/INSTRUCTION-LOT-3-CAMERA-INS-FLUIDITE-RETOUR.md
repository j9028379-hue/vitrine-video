# INSTRUCTION LOT 3 — Caméra INS originale + fluidité du défilement + retour instantané

**À :** agent de compilation + agent de maquette. **De :** le fondateur (via l'analyse du moteur).
**Date :** 26/12/2026. **Priorité : MAXIMALE — « illico presto ».**
**Pipeline :** garde ton workflow GitHub Actions habituel et tes étapes de build AUCUNE modification
(dépendances, AGP, versions : ne rien toucher). Le moteur reste gelé : SHA `ee7799c1…30488f` inchangé.

**Preuves du fondateur (captures du 26/12, 12:38–12:40) :**
- La build actuelle : écran caméra NU recodé (surtout « ● ON FILME » + « ANNULER LA PRISE » noirs) →
  **crash « a cessé » à 8,0 s / 8,0 s** à la fin de la première prise.
- L'APK originale sur le MÊME téléphone : **la caméra native complète fonctionne** — « Scene 1 / 4 »,
  pill « CAMERA READY », titre de consigne, chip « 9:16 · Micro ouvert », chrono « 00:00 / 00:06 »,
  bouton orange de tournage. **C'est CETTE caméra (l'INS) qu'il faut greffer, pas réinventer.**

---

## A. (P0) — REMPLACER l'écran caméra custom par la CAMÉRA INS ORIGINALE, telle quelle

La caméra originale est **entièrement codée dans `MainActivity`** de l'app originale. Les sources
de référence sont dans `LIVRAISON-MOTEUR.zip` → `moteur/sources-reference/com/vitrinevideo/app/MainActivity.java`
(+ la référence binaire `moteur/vitrine-app-reference.jar`). Carte exacte (numéros de lignes du
fichier de référence) :

| Méthode à copier | Lignes | Contenu |
|---|---|---|
| `buildCameraOverlay()` | **590 → ~1060** | TOUT l'écran : fond `#050505`, bouton `←` (pill `#222636`, `handleCameraBackClick`), badge « Scène 1 / 4 » (16sp, gras, centré), pill « CAMÉRA PRÊTE / CAMERA READY » (`#2D3347`, 13sp), zone consigne (`#FFF4E6`) — c'est là que s'affiche le titre du guide de la scène du pack (« FILME TON PRODUIT »), cadre preview (pill `#0B0B10` bordure `#33FFFFFF`, radius 18), **chip « 9:16 · Micro ouvert »** (pill `#80000000`, l.682), chrono « 00:00 / 00:XX » (l.707/994), **bouton orange de tournage (pill `#FF5F00`)**, boutons secondaires (orange `#FF5F00` + blanc `#FFFFFF`/texte `#0A1550`) |
| `bindCameraPreview()` | **1861 → ~2050** | badge « Scène/Scene x / 4 » dynamique (l.1778 : fr()/en()), chrono initialisé avec la DURÉE DU PACK `00:00 / 00:` + padStart(durée) (l.1793), pill « CAMÉRA PRÊTE » (l.1805), mise à jour du chrono au tick (l.1915) |
| `beginCameraRecording()` | **2067 → ~2130** | countdown.start (l.2053) → « ● ON FILME / ● FILMING » (l.2091) → « ANNULER LA PRISE / CANCEL TAKE » (l.2109) → `cameraRecorder.startRecording(index, sceneId, durée, sessionCaptureDir, callback)` (l.2117) |
| Bloc REVIEW (relecture) | **2700 → 2830** | lecteur + SeekBar + « 🔊 Revoir depuis le début avec le son » (l.2731) + boutons accepter/refaire |
| `enum OverlayState` | **206–211** | NONE → CAMERA → REVIEW → RENDERING → FINAL_PLAYER — le machine à états du flux, à reproduire |

**Règles de la greffe :**
1. **COPIER le code, NE PAS le réécrire** : mêmes méthodes, mêmes couleurs, mêmes tailles, mêmes
   libellés (fr/en), même machine à états. Les libellés de boutons sont dynamiques
   (`fr() ? "…" : "…"` + durée du pack) — garde-les dynamiques comme l'original.
2. **Le titre de consigne** (« FILME TON PRODUIT ») vient du GUIDE DE LA SCÈNE DANS LE PACK
   (`ecrans.json` → entrée guide de la scène) — l'original l'affiche dans la zone consigne de
   l'overlay ; reprendre exactement cette source.
3. **Garde ton backend existant** : `CaptureStore`, `CaptureRecord`, `PackContract`, `CreditLedger`
   et le retour `finishWithTake(...)` vers DeliveryMainActivity ne changent PAS. Tu remplaces
   UNIQUEMENT la couche UI/flux (buildUi + les callbacks) par les méthodes originales ci-dessus.
   Les durées continuent de venir de `PackContract.durationSec(scene)` — identiques au pack.
4. **Le jar de capture (`vitrine-capture-chain.jar`) reste tel quel** : `CameraXSceneRecorder`,
   `RecordingCountdown`, `VitrineMediaPlayer` — c'est déjà le code original compilé.
   ⚠️ N'APPELLE PAS `VitrineMediaPlayer` différemment que l'original : pour la relecture, copie le
   bloc REVIEW original (loop + `replayWithSound` au retour du son, SeekBar, bouton ⏸/▶).
5. **INTERDIT** : modifier le jar moteur, les dépendances, ajouter une lib d'UI, réécrire un écran
   « inspiré » — copié, point.

**Pourquoi ce remplacement règle aussi le crash** : le crash « a cessé » à 8,0 s survient dans la
couche custom actuelle (fin de prise → affichage de la relecture). Le code original exécute le MÊME
jar sur le MÊME téléphone **sans crash** (capture 3). En greffant le flux original d'un bout à
l'autre (prise → relecture → acceptation), on remplace tout le code non éprouvé par le code éprouvé.
**Si malgré tout un crash persiste APRÈS la greffe** (improbable) : pendant une prise, brancher le
téléphone et lancer `adb logcat -b crash` puis photographier la ligne — la cause sera nommée en une
seconde. (Garder aussi le Toast `CAMERA_ERROR` déjà en place.)

## B. (P0) — FLUIDITÉ du défilement : les « petits sursauts » — 3 correctifs web

Cause identifiée dans le code actuel (agent de maquette) :

1. **Supprimer le toggle `.vv-scrolling`** (`android-v17-bridge.js`, bloc « Fluidité (25/12, §18) »,
   lignes ~1880–1904 : le listener `scroll` qui ajoute la classe puis la retire 140 ms après le
   dernier événement). **Vérification faite : AUCUNE règle CSS n'utilise `.vv-scrolling`** (ni
   style.css, ni touch.css, ni palette) — c'est donc du travail DOM + un `clearTimeout/setTimeout`
   à CHAQUE frame de scroll (60–120×/s) pour aucun effet visuel : jank + pressions GC = les micro-sursauts.
   Supprimer le bloc et le timer. (Si tu veux le garder pour plus tard : d'abord définir la règle CSS,
   jamais de toggle sans règle.)
2. **Réserver la place de TOUTES les images** : chaque `<img>` doit avoir ses dimensions déclarées
   (attributs `width`/`height` dans le HTML, ou `aspect-ratio` en CSS, constantes connues des
   fichiers webp fournis). Le lazy loading actuel (`img.loading='lazy'` sous 1,5 écran) charge des
   images pendant le défilement ; sans dimensions réservées, chaque arrivée d'image pousse le
   contenu = LE « sursaut 0,2–0,3 s » que le fondateur décrit. Avec dimensions réservées, zéro
   décalage. (Alternative complémentaire : `content-visibility:auto; contain-intrinsic-size:…`
   sur les sections basses.)
3. **Ne rien toucher d'autre** : `decoding=async`, le hero en `eager`/`fetchPriority=high`, et les
   écouteurs `passive:true` sont bons — garde-les.

## C. (P0) — RETOUR instantané (bouton web ET bouton Android) : plus de « rechargement » ni d'écran qui plonge

Cause identifiée : `navigate()` (`android-v17-bridge.js` l.797–806) fait `location.replace(target)`
→ **rechargement complet de la page à CHAQUE retour**, et **aucune position de défilement n'est
mémorisée ni restaurée** (aucun `scrollRestoration`/`scrollTo` dans le code — vérifié). Le contenu
se re-rend à une hauteur provisoire, puis les images/états arrivent et la hauteur change → l'écran
« plonge » puis remonte (le bug 0,2–0,3 s que le fondateur voit).

Correctifs (agent de maquette) :
1. **Mémoriser la position de défilement par écran** : dans le listener `scroll` (throttle ~200 ms),
   `sessionStorage['vv-scroll:'+écran] = window.scrollY` (clé = chemin d'écran). 
2. **Restaurer AVANT le premier paint** : au chargement de chaque page, un petit script inline en
   tête de `<body>` fait `history.scrollRestoration='manual'` puis lit la clé et fait
   `window.scrollTo(0, y)` **immédiatement** (pas dans `DOMContentLoaded`, pas dans le §18) — le
   contenu doit apparaître DÉJÀ à la bonne position. Si la page se reconstruit avec la même hauteur
   (voir B.2), il n'y a plus de plongée.
3. **Pas d'animation d'entrée au retour** : poser un flag `sessionStorage['vv-back']='1'` quand
   `handleBack()`/navigate arrière est déclenché ; au chargement, si le flag est présent, ajouter
   une classe `no-anim` sur `<html>` (transitions/fades d'entrée désactivés) puis l'effacer.
4. Rester en navigation multi-pages (location.replace) — **ne pas refactorer en single-page** pour
   l'instant ; les correctifs 1–3 suffisent à l'œil.

## D. Tests de validation (à passer avant livraison du lot)

| # | Test | Attendu |
|---|---|---|
| T1 | Parcours complet, S1→S4, avec le NOUVEL écran caméra INS | même rendu visuel que la capture 3 du fondateur (badge Scène x/4, CAMERA READY, chip 9:16·Micro ouvert, chrono, bouton orange) ; **plus aucun crash à la fin des prises** ; relecture avec son puis ACCEPTER/REFAIRE comme l'original |
| T2 | Fin de chaque prise | chrono atteint la durée du pack → arrêt auto → REVIEW originale — aucune fermeture d'app |
| T3 | Défilement | balayages haut/bas répétés sur tous les écrans : AUCUN sursaut ; vérifier qu'aucune image ne pousse le contenu |
| T4 | Retour (bouton web et bouton Android) | retour immédiat, à la MÊME position de défilement, sans rechargement visible ni plongée |
| T5 | Recommencer gratuitement | purge scènes + vidéo privée, crédits intacts (déjà validé V2 — re-tester après la greffe caméra) |
| T6 | Enregistrer / Partager | 1 débit unique, re-partage gratuit, échec = 0 débit (inchangé) |

## E. Livraison

- Même canal : release GitHub (`delivery-motor-…`), même APK de test.
- Le moteur sera revérifié par l'analyse (SHA du jar inchangé + ensemble des classes) à chaque
  livraison — toute modification du jar serait détectée immédiatement.

**Résumé d'une ligne : copier la caméra INS originale (méthodes et lignes listées en A), supprimer
le toggle .vv-scrolling et réserver les images (B), mémoriser/restaurer le scroll avant paint + no-anim au retour (C), puis T1→T6.**
