# Garde-fou vision anti-erreur — pourquoi les erreurs passaient, et comment elles sont bloquées

Écrit le 25/12/2026, à la demande du fondateur : *« Tu as fait des erreurs dont tu ne t'es pas rendu
compte. C'est après mon rapport que tu les as constatées. Tu trouves pourquoi. Et maintenant, tu
trouves une solution anti-erreur pour que ça ne s'éloigne plus jamais de la vision. »*

Ce document est la **loi permanente du dépôt**. Le script `tools/verify_vision_guardrails.py`
(41 contrôles) l'applique automatiquement et fait partie de la vérification officielle
(`gate_commands` de `assembly-wiring-map.json`) : il tourne en local **et** dans chaque assemblage
GitHub, avant toute compilation.

---

## 1. Pourquoi les erreurs n'étaient vues qu'au retour du fondateur — les 6 causes système

Ce ne sont pas des fautes de frappe isolées : ce sont six angles morts de ma méthode. Chacun a
produit des erreurs réelles, listées au §2.

1. **La simulation n'est pas le téléphone.** Le harnais de simulation injecte le pont JS, lit les
   fichiers sur le disque de la machine et tourne sur une machine rapide. Par construction, il ne
   peut pas voir : une photo absente du paquet APK livré (E-01), une URI `content://` illisible par
   le lecteur WebView d'un vrai téléphone (E-04), une repeinture différée sur téléphone lent (E-07),
   ni un processus de rendu tué par un émulateur limité (E-10). Ces défauts étaient **invisibles**
   dans mon environnement de test — seul le téléphone du fondateur pouvait les montrer.
2. **Les joints Web↔natif n'étaient testés que par morceaux.** Chaque côté « marchait » séparément ;
   les pannes vivaient dans le joint : événements de progression perdus pendant une navigation
   (E-03), clic scène 4 qui retournait sans rien émettre (E-06). Sans **acquittement de bout en
   bout**, une chaîne peut sembler complète alors qu'elle a des sorties silencieuses.
3. **Des affirmations sans mesure.** Temps annoncés faux (20 min annoncées, 52 réelles ; 13 min
   annoncées, 58 min 26 réelles sur 5 runs), « fluidité » affirmée sans téléphone, et deux APK
   déclarées « au point » qui ne l'étaient pas (E-14). J'annonçais depuis le code lu, pas depuis
   une mesure.
4. **Des tests écrits sur l'ancien code.** Sélecteurs périmés (E-12 : `.intro-space` supprimé sans
   rebâcler le test instrumenté), assertions de contrat décrivant d'anciennes formes de code
   (`test_v10_native_flow.js`). Un test vert sur l'ancien code donnait un faux sentiment de
   couverture — et le test instrumenté s'arrêtait avant les scènes, donc ne prouvait pas le parcours.
5. **Aucune compilation locale possible.** Le seul juge du Kotlin est l'assemblage GitHub (~12 min).
   Deux erreurs de compilation (E-11 : import manquant, propriété appelée comme fonction) ont coûté
   des essais complets, parce que ma relecture des API ne suffisait pas.
6. **Des ajouts « au cas où » déconnectés de la vision.** Alertes « prise trop courte » inventées
   puis retirées (E-15), bouton test « Refaire un montage » laissé visible (E-05), et — le 25/12 —
   suppression du verrou Internet des sorties en interprétant une phrase du fondateur à l'envers,
   alors que la carte (OUT-1) disait déjà la règle contraire (E-16). À chaque fois : j'ai ajouté ou
   déduit au lieu de relire la vision et la carte.

## 2. Registre des erreurs (chaque ligne = un contrôle)

| ID | Événement | Symptôme vu par le fondateur | Cause racine prouvée | Pourquoi je ne l'ai pas vue | Garde-fou |
|---|---|---|---|---|---|
| E-01 | `test-d6bdd01` | Photos de présentation invisibles sur le téléphone | Exclusion Gradle `presentations/assets/*.webp` écartait les 5 photos réelles du paquet APK | Simulateur/navigateur lisent le disque, pas l'APK | `REQUIRED_ASSETS` (vérif officielle) + 5 photos présentes dans le livré — script E-01 |
| E-02 | `test-d6bdd01` | Pastille qui recouvrait le titre | `top:266px` codé en dur alors que la géométrie réelle finissait la photo à 264px | Valeur jamais mesurée au navigateur | Procédure §3 : toute position en px = mesure navigateur jointe |
| E-03 | `test-d6bdd01` | Progression « — % » figée | Premiers événements perdus pendant la navigation ; affichage indéterminé tant que `progress` est null | Moteur testé seul (il émet bien 0→100) ; le joint écran non testé au premier instant | Natif émet 0 % dès l'acceptation, pont monotone — script E-03 |
| E-04 | `test-d6bdd01` | « Cette vidéo ne peut pas être ouverte » | URI `content://` FileProvider donnée au `<video>` WebView, illisible sur téléphone | Navigateur/simulateur lisent les fichiers locaux sans passer par l'APK | HTTPS local `localmedia` + `webVideoUri` — script E-04 |
| E-05 | `test-d6bdd01`, §26, §28 | Boutons « Refaire un montage (test) » / « Réessayer le montage » visibles | Code d'injection test/diagnostic laissé dans le pont et l'écran | Inventaire des boutons incomplet à chaque lot | Absences codées — script E-05 |
| E-06 | `test-d020f69` | « Passer au montage » sans effet, vidéo figée | Chaîne Web↔natif à sorties silencieuses : ancien rendu restauré renvoyé sans rien émettre, page cachée derrière l'overlay | Chaque côté testé séparément ; aucun acquittement de bout en bout | Mode forcé + garde-fou natif 1,5 s + acquittements — script E-06 |
| E-07 | `test-d020f69` | Haut d'écran qui « traverse » au scroll | Bande blanche = ombre portée négative, repeinte en retard sur téléphone lent | Mesure navigateur rapide : ne reproduit pas la repeinture différée | Vraie surface `header::before` — script E-07 |
| E-08 | `test-d020f69` | Écrans qui défilent alors qu'ils tiennent | Débordements réels de 19–69 px non mesurés aux tailles réelles | Tailles d'écran non mesurées avant correction | Fit-lock mesuré (`vv-fit-locked`) — script E-08 + mesures 3 tailles |
| E-09 | `test-d020f69` | Sélection bleue au toucher audio | `user-select:none` seul insuffisant (surbrillance tactile) | Comportement tactile réel non reproduit en simulation | `::selection` neutralisée — script E-09 |
| E-10 | Essai 7c | `Process crashed` (rendu WebView tué) | Émulateur limité tuant le processus de rendu ; aucun `onRenderProcessGone` | Machine de développement rapide : jamais tué | Recréation du WebView — script E-10 |
| E-11 | Essais 7d→7e | Correctif non compilable (import manquant, propriété appelée comme fonction) | Aucun SDK local pour compiler ; relecture des API insuffisante | Erreur invisible sans compilation | Procédure pré-go §3 (relecture imports/signatures, diff complet relu) ; la 1re compilation GitHub est la preuve, jamais annoncée avant |
| E-12 | Essai 7→7b | Test instrumenté rouge sur sélecteur supprimé | `.intro-space` retiré au §22 sans rebâcler le test dans le même lot | Tests non relus après changement visuel | Sélecteurs de tests vérifiés contre le livré — script E-12 |
| E-13 | §25 | Petits textes partout (horodatages 13px, etc.) | Règle globale CSS écrasant les corrections locales (spécificité) | Corrections jugées à l'œil, sans `getComputedStyle` | Aucun textSize natif < 16 — script E-13 ; Web : mesure obligatoire |
| E-14 | Historique | Deux APK déclarées « au point » à tort ; temps annoncés faux (20→52 min, 13→58 min 26) | Confirmations au langage, sans mesure ni preuve téléphone | Aucune obligation de preuve dans mes messages | Le script imprime la liste **NON PROUVÉ SUR TÉLÉPHONE RÉEL** (liens `WIRED_DEVICE_PROOF_MISSING` de la carte) ; §3 interdit « au point » sans mesure |
| E-15 | Lot `5478827` → passe 3 | Alertes « prise trop courte / géométrie » inventées | Sur-ingénierie défensive ajoutée sans demande, contraire à la caméra simple de la vision | Ajout « utile » sans relecture de la vision | Absence codée + reprise neutre — script E-15 |
| E-16 | `cf72100` → `5c57dfc` | Verrou Internet des sorties retiré, puis restauré le jour même | J'ai déduit une règle métier d'une phrase ambiguë (« le serveur réglementera plus tard ») au lieu de relire la carte OUT-1 qui disait la règle inverse | Règle existante non vérifiée avant modification | Verrou présent ×2, ordre crédit→réseau — script E-16. **Cette partie ne se modifie plus** |
| E-17 | Note `test-d6bdd01` | Premier essai annulé par un `[skip ci]` fautif | Motif d'annulation dans le commit censé déclencher l'assemblage | Piège du déclenchement non vérifié | Déclenchement uniquement via `.github/ASSEMBLY_REQUEST` — script E-17 |

## 3. La solution anti-erreur — trois verrous permanents

### Verrou 1 — Le registre ci-dessus est vivant et bloquant
- Toute nouvelle erreur rapportée au téléphone reçoit **d'abord** une ligne E-xx ici (symptôme,
  cause prouvée, pourquoi elle a échappé), **ensuite** un contrôle dans
  `tools/verify_vision_guardrails.py` (ou une mesure nommée, quand le contrôle n'est pas
  automatisable : E-02, E-11).
- Une correction n'est déclarée terminée que lorsque son contrôle passe **et** échouerait si
  l'erreur revenait. Pas de contrôle = pas de « corrigé ».

### Verrou 2 — Le script tourne partout, tout le temps
`verify_vision_guardrails.py` est dans les `gate_commands` de la vérification officielle : il
s'exécute en local avant chaque commit **et** dans chaque assemblage GitHub, avant compilation.
41 contrôles aujourd'hui (E-01, E-03…E-17, hors-parcours, moteur). Un échec bloque tout.

### Verrou 3 — Déclaration de preuves obligatoire
Chaque message annonçant un état (« terminé », « prêt », « go possible ») doit contenir :
1. la **preuve exacte** (fichier, test nommé, mesure chiffrée) pour chaque affirmation ;
2. la liste **NON PROUVÉ SUR TÉLÉPHONE RÉEL** imprimée par le script (aujourd'hui : UI-2, UI-3,
   CAM-1, CAM-2, OUT-1, OUT-2, SHOP-1, ADAPT-1) — recopiée telle quelle, jamais passée sous silence ;
3. pour les temps : uniquement des durées **mesurées** (run réussi ≈ 12 min ; relance ≈ 10–12 min),
   jamais une estimation.
Les mots « au point », « parfait », « devrait marcher » sont interdits sans mesure téléphone à
l'appui. La simulation prouve l'affichage ; elle ne prouve jamais le téléphone.

### Checklist pré-compilation (avant tout « go »)
1. `python3 tools/sync_mockup_to_product.py --check` vert (SRC = produit, 0 orphelin).
2. `python3 tools/verify_vision_guardrails.py` vert (49/49) — nouveau contrôle présent pour
   toute erreur du lot.
3. `NODE_PATH=… python3 tools/verify_assembly_map.py` → `links=PASS` (inclut le garde-fou).
4. Diff complet relu ligne par ligne : imports Kotlin, signatures appelées, sélecteurs des tests
   instrumentés et JS du même lot que tout changement visuel (E-11, E-12).
5. Simulateur resynchronisé et parcours rejoué sans erreur console (affichage seulement — le
   dire comme tel).
6. Chrono annoncé = mesure (run réussi ≈ 12 min ; relance ≈ 10–12 min), jamais d'estimation.
7. Déclenchement uniquement par `.github/ASSEMBLY_REQUEST` ; aucun `[skip ci]` ni motif
   `test-<sha>` dans le commit (E-17).
8. Message de « go » : preuves citées + liste NON PROUVÉ recopiée (verrou 3).

Et la règle qui résume tout, parce que c'est elle qui a manqué à chaque fois :
**on ne déduit jamais une règle de la vision depuis une phrase ambiguë — on la relit dans la
carte et le registre, et si elle n'y est pas, on demande au fondateur.**

### E-18 (décision fondateur 25/12) — Enregistrement du commerçant à la première arrivée, pris une seule fois

Fait défini par le fondateur : à la première arrivée, le commerçant est enregistré localement en
attendant le serveur, dans un endroit précis (`local_identity/identity.json`), et le serveur devra
le prendre **une seule fois** — avec assez pour reconnaître le téléphone même après réinstallation
(anti-abus des crédits gratuits). Le calcul `DeviceMark` (SHA-256 salé de l'identifiant Android
par app) existait mais n'était branché nulle part ; il l'est maintenant : lu une fois au premier
lancement, seul le hash est persisté avec les deux identités locales, restauré comme elles, et
transmis au serveur uniquement via `registrationRequest(..., device_mark)` au jalon serveur.
Contrôle script E-18 (lecture + hachage dans MainActivity, persistance `device_mark`, SHA-256) ;
test unitaire `deviceMarkIsStoredOnceWithTheIdentity`. Voir `MILESTONES_VERTICAL_SLICES_FR.md` (M1).

### E-19 (ordre fondateur 25/12) — Preuve moteur sur vidéos réelles de la maquette

Les 4 vidéos guides Beauté Coiffeur T1 (S1–S4) sont dans le dépôt comme fixtures
(`androidTest/assets/engine-proof/beaute-t1/`), le harnais `EngineProofInstrumentedTest` les
installe comme 4 prises validées et appelle le vrai `renderPackage` 12 fois ; le job device
récupère les variances dans l'artefact. Ce poste ne peut pas exécuter le moteur Android
(prouvé : ni Java, ni SDK, ni ffmpeg) — aucune sortie fabriquée, tout est dans
`ENGINE_PROOF_FR.md`. Contrôle script E-19 (fixtures + harnais + récupération).

### E-20 (bug voix « Écouter ») — Voix embarquées et chargement direct dans l’APK

Le message « La voix n’a pas pu être chargée. » provenait du chemin média WebView :
les fichiers MP3 étaient présents et livrés, mais les réponses de plage `206` étaient
rejetées avant lecture du corps. Le contournement existant ne concernait que les deux
guides de scène 1 (FR/EN). La correction généralise donc le comportement dans
`AssetResponseBuilder` : pour tout `.mp3`, une requête `Range` entrante reçoit le clip
complet en `200 OK` avec `Content-Length` exact ; les ranges `206` restent réservés aux
vidéos (`.mp4`/`.webm`). Le contournement conditionnel au seul guide scène 1 est retiré,
les diagnostics existants sont conservés.

Le test `assetResponseBuilder_servesMp3VoicesCompleteNever206` couvre les plages milieu,
suffixe, hors bornes et `HEAD` : tous ces cas mp3 reçoivent le fichier complet en `200`,
jamais `206`/`416`. Le test MP4 avec ranges `206` est inchangé. Le contrôle script E-20
a été prouvé par un test négatif (`FAIL E-20`, 43/44), puis la restauration a redonné
44/44. **Limite de preuve** : ce poste n’a ni Java/Kotlin/Gradle ni SDK Android ; le test
Kotlin n’a pas été exécuté ici. La lecture réelle, l’absence du message et le seek dans
le lecteur WebView restent à vérifier sur appareil au prochain run, sans compilation
lancée pendant cette correction.

**Amendement E-13 (audit pré-go du 25/12)** : l'audit a trouvé l'angle mort du contrôle lui-même —
l'ancienne regex ne voyait pas la forme `textSize = 15f`, et 9 textes natifs de visualisation/pause
(11–15f) avaient survécu au lot « 16sp partout ». Corrigé des deux côtés : valeurs relevées à 16f
(overlay caméra natif `cam*` exempté par décision fondateur, inchangé), regex durcie (forme `=`
et `setTextSize(`, propriétaire `cam*` exempté nommément). Le contrôle a échoué sur les 9 avant
correction, puis 41/41 — le garde-fou a mordu sur son propre angle mort avant le « go ».

### Amendement E-07/E-08/E-09 — retour image-82, image-83 et image-88

La maquette a été mesurée dans Chromium avec des marges hautes et basses de 24 px.
Avant correction, l'ouverture de la barre audio déplaçait le bouton de 36 px et le
verrou déplaçait l'en-tête de 24 px. Après correction, aux formats 411×915 et
360×740, les coordonnées du bouton sont identiques avant/après lecture ; l'en-tête
des secteurs reste à 24 px pendant le défilement. La barre masquée conserve sa
place avec `visibility:hidden`, sans modifier les voix. Les règles `::selection`
et `::-moz-selection` sont séparées et les descendants des deux barres sont
neutralisés. Le test `test_v17_remediation_contract.js` simule aussi un débordement
apparu après un verrou et impose son déverrouillage. Ce sont des mesures de maquette
dans Chromium, pas une preuve de rendu sur téléphone réel.
