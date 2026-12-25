# Traçage de flux (data-flow trace) et revue de conformité — 25/12/2026

Demande du fondateur : montrer exactement où part la vidéo filmée, où
elle arrive, comment le moteur la traite étape par étape, et prouver
que le code suit la vision sans raccourci ni trou — pour le montage,
pour la maquette, pour chaque bouton et chaque écran. Tout ce qui
n’est pas dans le parcours défini par la vision est supprimé du livré.
Toujours **sans compilation** (le dernier run reste l’Essai 7e,
`test-d020f69`, succès).

Conventions : **Émetteur** = qui envoie la donnée ; **Récepteur** = qui
la reçoit ; **Travaille** = qui exécute réellement le travail. Les
références sont `fichier : fonction` (lignes du 25/12 après ce lot).

---

## 0. Verdict de conformité (résumé)

| Point de la vision | État prouvé ce jour |
|---|---|
| Caméra se coupe toute seule au temps du gabarit ; aucune « prise trop courte » pour le commerçant | ✅ Prouvé §1.3 : alignement guide↔partition imposé au chargement du paquet, arrêt auto + 250 ms de marge, tolérance 150 ms. L’alerte inventée hier est **retirée** (§4). |
| Aucun montage qui échoue pour le commerçant, aucun bouton réessai montage | ✅ Aucun libellé ni action de réessai montage dans le livré (visible ou interne). Seul encadré interne : « Ton montage est en pause » + **Quitter** (scènes gardées). |
| Chaque fonction émet, reçoit et travaille pour de vrai | ✅ §1 et §2 : chaque saut est nommé avec son émetteur, son récepteur et son exécutant ; aucun bouton mort dans le parcours. |
| Débits montage et musique propres à chaque gabarit | ✅ §1.4 : réservations par `targetTemplateId`, commit atomique après rendu vérifié. |
| Crédits débités uniquement à la sortie confirmée | ✅ §1.5. |
| Aucun écran hors parcours dans l’APK | ✅ §3 : 14 pages atteintes livrées ; l’orphelin `inspection/` et 3 pages non atteintes retirés du livré ; garde-fou de synchronisation ajouté. |
| Écrans caméra et leur police | ✅ Inchangés, comme demandé (« il faut laisser la police là »). Web = Roboto mesuré, inchangé. |
| Serveur honnête, aucun faux serveur | ✅ Seul branchement futur : `GET /v2/support` (`SupportDesk`). |

---

## 1. Flux du montage, étape par étape (la vidéo filmée)

### 1.0 Vue d’ensemble

```
doigt commerçant
  → pont JS (requestCapture) → hôte Android (camera.open)
  → CameraX enregistre le fichier de la scène (arrêt auto)
  → callback onRecordingFinished → session (prise en attente)
  → écran de vérification natif → validation commerçant (Refaire possible AVANT)
  → acceptScene (contrôle moteur interne, invisible) → checkpoint persistant
  → clic scène 4 : requestRender(true) → hôte (render.prepare)
  → entrées vérifiées (buildVerifiedRenderInputs)
  → moteur : assemblage → rotation (montage+musique) → pré-vol → audio
             → rendu Media3 → vérification du MP4 → commit atomique → 100 %
  → fichier privé publié → HTTPS local 206 → écran résultat (même <video>)
  → agrandir / enregistrer / partager (crédit seulement si confirmé)
```

### 1.1 Capture : émetteur, récepteur, travailleur

| Étape | Émetteur | Récepteur | Travaille (preuve) |
|---|---|---|---|
| Demande de caméra | Pont `requestCapture(scene)` (`android-v17-bridge.js`) émet l’événement hôte `camera.open` avec `requestId` | Hôte `handleHostRequest` → `processHostCameraRequest` (`MainActivity.kt`) | L’hôte vérifie identifiants, ordre des scènes (`canOpenSceneCamera`), une seule prise à la fois. Refus éventuel = réponse `error` corrélée, jamais d’attente muette. |
| Compte à rebours | Bouton guide/parle-fort → `requestCapture` | Overlay caméra natif | `RecordingCountdown` 3-2-1 **avant** le départ réel ; la durée du gabarit ne commence qu’à l’enregistrement réel (`onCameraActionClick` → `beginCameraRecording`). |
| Enregistrement | `CameraXSceneRecorder.startRecording(sceneIndex, sceneId, targetDurationSec, capturesDir)` | Fichier `<sceneId>_take_<millis>.mp4` dans le dossier de la session | Arrêt **automatique** dès que `recNs ≥ cible + 250 ms` (`WARMUP_HEADROOM_NS`) ; garde-fou temps dépassé à `cible + 3500 ms`. Garde espace libre ≥ 40 Mo. Audio si permission micro. |
| Fin d’enregistrement | Événement `Finalize` CameraX | `onRecordingFinished(take)` (deux points d’appel dans `MainActivity`) | Le fichier est sondé (durée réelle du conteneur, sinon statistiques CameraX). Fichier illisible = supprimé + panneau caméra (jamais de prise fantôme). |
| Entrée en session | Callback natif | `SessionLifecycleManager.onSceneRecordingCompleted` → `CaptureProgressionStateMachine.onRecordingCompleted` | Ordre des scènes et provenance caméra réelle exigés ; empreinte SHA-256 déjà consommée refusée. **Filet ajouté** : toute exception ici supprime le fichier, annule la demande et revient au guide de la scène — aucun plantage, aucun message. |

### 1.2 Vérification et validation (avant le montage)

| Étape | Qui | Preuve |
|---|---|---|
| Visualisation | Écran de vérification natif (`openSceneReview`) : lecture de la prise, plein écran 9:16 jamais étiré, « Revenir avec le son », Écoute consignes (scène 1) | `MainActivity` overlay REVIEW ; même écran côté Web `previsualisation/vue.html` (récepteur des actions `review-action`). |
| Refaire (avant validation uniquement) | Bouton **Refaire** → `onRetakeCurrentScene` → `sessionManager.retakeScene` | Supprime **uniquement** la scène en cours (état + fichier) ; les autres scènes validées, les réponses et l’identifiant de création sont intacts. C’est le seul retour arrière du parcours. |
| Validation | Bouton scène suivante / **Passer au montage** → `onAcceptCurrentScene` → `sessionManager.acceptScene` | Voir §1.3 : le contrôle est interne ; s’il refusait (cas impossible en parcours conforme), retour silencieux au guide de la même scène, **aucune alerte** pour le commerçant. |
| Persistance | Checkpoint de session | Par prise : `duration_us`, `sha256`, `video_id = capture-<création>-<scène>-<sha16>` ; registre des empreintes consommées. Reprise après interruption sans perte (§2, écran par écran). |
| Scène 4 validée | `onAcceptCurrentScene` (branche scène 4) | Envoi au pont `requestRender(true)` (forcé : ignore un ancien rendu restauré) ; garde-fou 1,5 s : si l’écran de vérification est toujours là, le natif lance le montage directement depuis la session validée (`launchRealMontageRender`). Lot de test conservé en arrière-plan sur les builds de test uniquement (aucun écran). |

### 1.3 Preuve : impossible d’avoir une « prise trop courte » dans le parcours

La vision du fondateur : « tu appuies, ça décompte, quand tu termines
ça se coupe en même temps ». Le code le garantit en trois verrous
indépendants, tous dans le livré :

1. **Le paquet est refusé au chargement si les durées ne correspondent
   pas.** `TemplatePackageLoader` croise le guide de capture
   (`ecrans.json` / `guide.json` du paquet) avec la partition du moteur
   et lève `CAPTURE_GUIDE_DURATION_MISMATCH` si la durée du guide
   diffère de la durée exigée (à 150 ms près quand le paquet fixe
   `minCaptureDurationUs`, à 0,05 s près sinon). Un paquet mal aligné
   ne peut donc jamais arriver jusqu’à la caméra.
2. **La caméra vise exactement cette durée, plus une marge.**
   `CameraXSceneRecorder` arrête l’enregistrement à
   `cible + 250 ms` de marge d’amorçage, avec garde-fou à
   `cible + 3,5 s`. La durée filmée est donc **toujours ≥ cible**.
3. **Tolérance codec.** `CaptureDurationPolicy.DURATION_TOLERANCE_US
   = 150 000` (une image à 24 fps) absorbe la finalisation du codec.

Alignement extrait des 11 paquets livrés (guide = durée filmée,
requise = fenêtre utilisée par le moteur) :

| Gabarit | Filmé (guide) | Requis (partition) |
|---|---|---|
| COMMERCE-T1 | 8 / 10 / 9 / 11 s | conservé 6 / 8 / 7 / 9 s (filmé **plus long**, jamais plus court) |
| COMMERCE-T2 | 6 / 8 / 7 / 9 s | fenêtres source des plans (mêmes durées au chargement) |
| COMMERCE-T3 | 6 / 8 / 7 / 9 s | 180/240/210/270 images à 30 fps = 6/8/7/9 s |
| COMMERCE-T4 | 6 / 8 / 7 / 9 s (repli) | fenêtres source des plans |
| BEAUTÉ-T1 (adapté) | contrôle du chargeur | idem |
| BEAUTÉ-T2 | 6 / 8 / 7 / 9 s | capture_s 6 / 8 / 7 / 9 s |
| BEAUTÉ-T4 (adapté) | 5 / 12 / 7 / 6 s | capture_s 5 / 12 / 7 / 6 s |
| RESTAURATION-T1/T2/T3/T5 | 6 / 8 / 7 / 9 s | capture_s 6 / 8 / 7 / 9 s |

Le repli de durées codé en dur dans `MainActivity` (commerce/beauté)
n’est utilisé que si le paquet n’a pas pu être chargé ; il recopie les
mêmes valeurs pour Commerce T1 (8/10/9/11) et Beauté T4 (5/12/7/6).

Conséquence : le validateur moteur (`SceneCaptureValidator`,
`CAPTURE_DURATION_TOO_SHORT`) reste ce qu’il doit être — une **garde
interne du contrat du paquet**, exercée aussi au pré-vol du rendu —
mais en parcours conforme il ne peut pas se déclencher, et le
commerçant ne le voit jamais. L’alerte « prise trop courte » ajoutée
hier était une invention hors vision : elle est retirée (§4).

### 1.4 Moteur : assemblage, rotation, rendu, vérification, commit

| # | Étape | Émetteur → Récepteur | Travaille / preuve |
|---|---|---|---|
| 1 | Entrées vérifiées | Hôte → `buildVerifiedRenderInputs(pkg)` | Session non clôturée, dossier de session, empreintes non consommées, réponses complètes exigées par le schéma du gabarit (`RealSessionGuard`). Aucune valeur inventée. |
| 2 | Assemblage du job | `TemplateJobAssembler.assemble` (moteur) | Un `RenderJob` corrélé (`requestId`, `creationId`, 4 prises validées distinctes exigées). |
| 3 | Rotation montage | `RenderRotationCoordinator.reserve` par `targetTemplateId` | Débit **propre au gabarit** : slot 1 natif d’abord, plans donneurs dans l’ordre du registre, au moins 12 empreintes distinctes exigées (fail-closed), réservation stable dérivée SHA(gabarit/création). Le prochain montage ne dépend que de ce gabarit. |
| 4 | Rotation musique | Même coordinateur, `MusicCatalogueRegistry.eligiblePool(gabarit, paquet, durée)` → `reserveMusic` | Pool propre au gabarit/paquet/durée ; pool vide = blocage interne explicite. Une piste illisible est remplacée par la suivante du même cycle (`MusicSongFallback.firstPlayable`) : « un morceau abîmé n’arrête jamais la vidéo du commerçant ». |
| 5 | Pré-vol | `PreFlightValidator.validate` (étape 12 %) | Intégrité des captures (SHA-256 recalculé), stockage, polices et pistes du paquet. |
| 6 | Audio | Décodage musique 48 kHz stéréo (20 %) + compositeurs d’audio de prise | Voix de la prise nettoyée et duckée sous la musique principale (± voix modèle 1 selon la partition). |
| 7 | Rendu vidéo | `Media3RenderPipeline` (30 % → %) | Plans découpés dans les fichiers des prises, effets/étalonnage du gabarit, textes animés (polices du paquet), transitions ; moteur **adaptatif** : profil de rendu selon la puissance du téléphone (mémoire, résolution d’encodage), toujours professionnel. Progression remontée en continu. |
| 8 | Vérification du MP4 | `PostRenderVerifier` (88 %) | Le fichier produit est rouvert et contrôlé (durée, pistes, dimensions) avant toute publication. |
| 9 | Finalisation + commit | Écriture atomique du MP4 privé (96 %), puis `commitAfterVerifiedRender` | SHA-256 final (64 hex) + 4 identifiants de prises distincts exigés ; commit **unique et idempotent** des deux réservations (montage + musique). Un échec avant ce point libère les réservations en attente (`release` ne touche jamais les commits). |
| 10 | Publication app | Callback `onCompleted` → `LatestPrivateVideoStore.record` + `onRenderSucceededAndVerified` | Nouvelle identité de création publiée (`READY_FOR_RENDER`), résultat conservé en privé hors galerie tant qu’aucune sortie n’est confirmée. Échec interne éventuel = encadré « Ton montage est en pause » + **Quitter** (scènes et réponses gardées, reprise du parcours) ; les détails techniques restent dans le journal, jamais à l’écran du commerçant. |

Progression affichée : l’hôte borne l’affichage à 0–99 % pendant le
rendu (`merchantRenderStage`, mots commerciaux identiques FR/EN),
l’anneau natif et l’écran de chargement Web reçoivent la même valeur ;
le pont refuse toute baisse. À 100 %, l’écran résultat reçoit la vidéo.

### 1.5 Après le montage : écran final, agrandir, sorties, crédits

| Action | Émetteur | Récepteur | Travaille / preuve |
|---|---|---|---|
| Ouverture du résultat | Hôte `showFinalResult` acquitté (`showFinalResultWithRetry`, 6 essais) | Pont → page `resultat/index.html` | Payload contrôlé (identifiants, URI HTTPS locale, durée) ; la vidéo est servie par `AssetWebRequestHandler` avec plages 206. La page vérifie le média réel (`loadeddata`) avant d’activer les boutons. |
| **Agrandir** | Bouton page résultat → `setFull(true)` | Même page + pont (`vitrine:result-fullscreen`) | La **même** `<video>` passe en `.is-full` (fixed plein écran, aucune recharge) ; le natif masque les barres système (`setVideoFullscreen`). Fermer = inverse, `Escape` aussi. |
| Enregistrer | `data-action="save"` → événement `vitrine:result-action` → pont `requestOutputAction('export.save')` | Hôte `processHostActionRequest` | Copie dans la galerie (MediaStore) via le magasin privé. |
| Partager | `data-action="share"` → `share.whatsapp` | Hôte | Feuille de partage du système avec le fichier privé. La livraison n’est jamais affirmée (« fenêtre ouverte », pas « envoyé »). |
| Crédit | Réservation au premier Enregistrer/Partager (`beginOutput`) | `LocalTestEntitlementStore` | **Débit unique seulement à la sortie confirmée** (`finishOperation`, idempotent) ; jamais au montage, jamais sur échec, jamais deux fois pour la même vidéo. La copie privée dans l’app reste gratuite. |
| Recommencer | Bouton restart → dialogue local (Rester / Recommencer) | Pont `startNewCreation` | Nouvelle création propre ; l’ancienne vidéo conservée reste accessible par la reprise. |

### 1.6 Reprise et Retour (le même gestionnaire partout)

- **Retour système Android** et **boutons Retour visibles** passent par
  le même traitement (`handleBack` côté pont ; `OnBackPressedCallback`
  côté natif, même règles par état d’overlay).
- Caméra scène 1 : sortie seulement si aucun enregistrement en cours
  et aucune prise relisible — sinon on reste (on ne perd rien).
- Vérification : le retour ferme d’abord le plein écran.
- Montage en cours : retour sans effet (une fois validé, on ne revient
  pas — la vision).
- Reprise après interruption : vidéo finie en attente → aperçu final ;
  sinon première scène non validée (prise relisible → vérification,
  sinon guide) ; réponses et prises restaurées depuis le checkpoint.
  Le rendu WebView tué est recréé (`onRenderProcessGone`) et le
  résultat final est réémis jusqu’à acquittement (§28).

---

## 2. Conformité bouton par bouton (chaque écran, chaque feuille)

Règles communes prouvées : tout événement part d’un bouton réel ;
le pont `dispatchRoute` reçoit **tous** les événements
`vitrine:*-action` (un seul aiguillage, `android-v17-bridge.js`) ;
l’hôte natif ne reçoit que les requêtes corrélées
(`camera.open`, `render.prepare`, `export.save`, `share.whatsapp`,
`payment.request`) ; aucun bouton du parcours n’appelle le natif en
direct. Les actions audio/lecture sont locales aux pages (même
contrat : lecture réelle, pause, barre cliquable/déplaçable §21),
sauf pause globale du pont quand la caméra native s’ouvre.

### 2.1 Écrans Web (maquette validée, source unique)

| Écran (page) | Bouton / zone | Émet | Reçoit | Exécute |
|---|---|---|---|---|
| Langue (`etapes`) | Cartes FR / EN | `vitrine:etapes-action` `language` | Pont | Persiste la langue + `setLanguage` natif |
| Langue | Continuer (`next`) | idem | Pont | Navigation accueil |
| Accueil (`etapes`) | Écouter + barre | local (`etapes.js`) | — | Audio réel, pause/continuer, seek cliquable |
| Accueil | Suivant (`next`) ; Plans (`plans`) | `etapes-action` | Pont | Secteurs ; Abonnement |
| Secteurs (`parcours`) | Cartes Commerce / Beauté / Restauration (`select`) | `vitrine:parcours-action` | Pont | Spécialités (Beauté) ou Présentation métier |
| Secteurs | **Aide** (WhatsApp) | `parcours/support.js` (`vitrineSupport.contact()`) | Pont → `SupportDesk` natif | Hors-ligne ou serveur absent = message honnête « momentanément indisponible » ; aucun numéro inventé ; futur `GET /v2/support` |
| Spécialités (`parcours`) | Cartes Coiffeur / Coiffeuse / Esthéticienne (`select`) | `parcours-action` | Pont | Présentation de la spécialité |
| Présentation (`presentations`) | Écouter + barre | local | — | Audio réel pause/seek |
| Présentation | Suivant (`next`) | `vitrine:presentation-action` | Pont | Formats du secteur (ou formats-beaute en parcours) |
| Formats (`formats` + parcours formats-beaute) | Cartes modèles (`select`) | `vitrine:formats-action` / `parcours-action` | Pont `chooseTemplate` | Choix natif du gabarit (`selectTemplate`), navigation Écoute bien |
| Écoute bien (`index.html` racine) | Écouter + barre | local (`preview.js`) | — | Voix du modèle réelle, seek §21 |
| Écoute bien | Suivant (`next`) | `vitrine:montre-action` | Pont | Questions du gabarit |
| Questions (`suite`) | Champs + Continuer (`next`) | `vitrine:suite-action` | Pont | Validation par la carte des champs du gabarit (champ manquant = focus, aucun changement d’écran) → réponses persistées au natif → suite des scènes |
| Chargement (`suite`) | — (aucun bouton) | — | Pont (`receiveRender`) | Anneau % réel ; écran allumé ; aucune sortie |
| Guide d’intro (`avant-tournage/guide-intro`) | Continuer (`next`) | `vitrine:avant-tournage-action` | Pont | Guide de la scène 1 |
| Parle-fort (`avant-tournage/parle-fort`) | Commencer (`start`) | idem | Pont | Garde réponses manquantes → `requestCapture` → caméra native |
| Guide de scène (`scenes/guide`) | Vidéo d’exemple + audio consigne (lecture, ±10 s, barre) | local (`guide.js`) | — | Exemple réel + voix réellement dite (§3 cartographie) |
| Guide de scène | COMMENCER À FILMER (`flow-start` / `start-filming`) | `vitrine:scene-action` | Pont | Navigation parle-fort — **jamais** la caméra directement (contrat phase 2 épinglé) |
| Guide de scène | Retour (`guide-back`) | `scene-action` `back` | Pont `handleBack` | Même gestionnaire que le Retour Android |
| Vérification Web (`previsualisation/vue`) | Lecture/Pause, son, récap audio | local | — | Média réel de la prise |
| Vérification Web | Plein écran / Fermer | local → `vitrine:review-fullscreen` | Pont → natif | Même `<video>`, barres système masquées |
| Vérification Web | Refaire (`flow-redo` → `retake`) | `vitrine:review-action` | Pont | Invalide **cette** scène puis `requestCapture` |
| Vérification Web | Suivant (`next-scene`) / Montage (`editing`) | idem | Pont | Marque la scène validée puis guide suivant / `requestRender` |
| Vérification Web | Quitter (`flow-quit` → `quit`, dialogue Rester/Partir) | idem | Pont → natif `quitTemplateFromUi` | Suppression des prises au natif puis retour aux gabarits |
| Résultat (`resultat`) | Partager / Enregistrer | `vitrine:result-action` | Pont `requestOutputAction` | §1.5 (crédit à la sortie confirmée) |
| Résultat | Recommencer (`restart` → dialogue Rester/Recommencer) | `result-action` | Pont `startNewCreation` | Nouvelle création |
| Résultat | Agrandir / Fermer | local → `vitrine:result-fullscreen` | Pont → natif | §1.5. **Aucun bouton retour** sur cette page (contrat épinglé). |
| Pays (`pays`) | Cartes pays (`select`) | `vitrine:pays-action` | Pont | Offres du Pass avec devise du pays |
| Pass (`pass`) | Choisir Express/Pro (`choose`) | `vitrine:pass-action` | Pont | Surface payer de la même page |
| Pass | Simuler le paiement (modale, libellé « Test uniquement ») | `pass-action` `choose/pay` | Pont `requestPayment` → natif | Pass **test local** tant que le serveur n’existe pas ; rien n’est activé sans confirmation corrélée |
| Pass | Ne pas payer (`decline`) ; Recommencer (`restart`) | `pass-action` | Pont | Écran d’activation non confirmée ; retour aperçu final |
| Abonnement (`etapes`) | Continuer (`next`) | `etapes-action` | Pont | Pays |
| Pass actif Express/Pro (`etapes`) | Recommencer / Plans | `etapes-action` | Pont | Retour aperçu final ; offres |
| Pass actif | **Point test « Fin d’abonnement »** (pont `syncTestPassEnd`) | natif `expireTestPass` | `LocalTestEntitlementStore.expirePass` | Visible seulement si Pass actif hors résultat sur build de test — conservé jusqu’au serveur réel, comme demandé |
| Renouvellement (`renouvellement`) | Écouter ; Suivant (`next`) ; Recommencer (`restart`) | local ; `vitrine:renouvellement-action` | Pont | Audio réel ; Pays ; aperçu final |
| Échec d’activation (`suite?ecran=echec`) | Réessayer (`retry`) ; Continuer gratuitement (`restart`) | `suite-action` | Pont | Offres du Pass ; retour au parcours vidéo gardé. (Paiement, pas montage.) |
| Hors-ligne (`etapes`) | Réessayer (`retry`) | `etapes-action` | Pont | Reprend le parcours existant. (Connexion, pas montage.) |
| Toutes pages | Bouton Retour visible | actions `back` des pages | Pont `handleBack` | §1.6 — même règle que le Retour Android |

Pages livrées atteintes par le parcours : 14 fichiers HTML
(`etapes`, `parcours`, `presentations`, `formats`, `index` racine,
`suite`, `avant-tournage/guide-intro`, `avant-tournage/parle-fort`,
`scenes/guide`, `previsualisation/vue`, `resultat`, `pays`, `pass`,
`renouvellement`).

### 2.2 Écrans natifs (caméra, vérification, montage) — inchangés

| Écran | Bouton | Exécute pour de vrai |
|---|---|---|
| Caméra | Quitter / Retour (scène 1) | `exitFromSceneOneCamera` — même fonction que le retour système ; sortie seulement sans enregistrement ni prise relisible |
| Caméra | Bouton principal | Avant prise : décompte 3-2-1 puis enregistrement réel. Pendant : annule la prise (fichier supprimé, retour au même écran prêt à refilmer) |
| Caméra | Panneau permission — AUTORISER CAMÉRA & MICRO | Lanceur de permissions système |
| Caméra | Panneau caméra indisponible — RÉESSAYER LA CAMÉRA | Relie la caméra ou relance les permissions. (Matériel caméra, pas le montage.) |
| Vérification | Quitter | Dialogue de confirmation (rester / supprimer mes scènes) puis suppression au natif |
| Vérification | Lecture/Pause (+ toucher sur l’image) | Lecteur natif de la prise réelle |
| Vérification | Plein écran / retour | Cadre 9:16 jamais étiré ; barres système masquées |
| Vérification | ÉCOUTE L’AUDIO (scène 1) ; Revenir avec le son | Audio de consigne / son de la prise, boutons Pause/Réécouter |
| Vérification | Refaire | Re-filme **la scène en cours uniquement** |
| Vérification | Scène suivante / PASSER AU MONTAGE | `onAcceptCurrentScene` (§1.2) |
| Montage | — pendant le rendu | Aucun bouton, écran allumé, retour système sans effet |
| Montage (pause interne) | **Quitter** (seul bouton) | Ferme l’overlay, scènes gardées, reprise du parcours à la vérification de la scène 4 |
| Dialogue de reprise (rare) | Reprendre / Fermer | Réessaie la restauration de l’écran gardé / ferme l’app ; données conservées quoi qu’il arrive |

---

## 3. Écrans hors parcours : supprimés du livré

| Élément | Statut | Action |
|---|---|---|
| `inspection/` (6 fichiers : catalogue d’écrans, inventaires audio/ressources, page d’inspection) | **Orphelin du produit** : absent de la maquette source, absent du simulateur, atteint par aucun bouton ni navigation | **Supprimé du livré** (25/12). Garde-fou ajouté : `sync_mockup_to_product.py --check` échoue désormais si un fichier du produit n’existe pas dans la source (`MOCKUP_PRODUCT_EXTRAS`), et la synchronisation supprime les orphelins. |
| `suite/exemple-questions-orange.html`, `scenes/index.html`, `previsualisation/index.html` | Pages de proposition/index de la maquette de validation, atteintes par **aucun** bouton ni navigation du parcours (vérifié pont + pages + simulateur) | **Non livrées dans l’APK** (ajoutées au `SKIP` de synchronisation, comme `parcours-demo` et `resultat/apercu` avant elles) ; conservées dans la maquette de validation du fondateur, hors produit. |
| `assets/parcours-demo.js`, `resultat/apercu.html/js` | Déjà non livrés (même mécanisme SKIP, historique) | Inchangés. |
| `reference-maquette-v17/`, `docs/checkpoints/`, `docs/LOT17_*` | Archives de référence dans le dépôt, jamais dans l’APK | Inchangées (historique, pas du code produit). |

Livré = **456 fichiers** synchronisés depuis la maquette source
(459 avant ce lot), zéro orphelin, zéro manquant (`--check` vert).

---

## 4. Inventions retirées ce lot (« tout ce qui vient de moi-même, tu les enlèves »)

1. **Alertes de validation inventées** (« Cette prise est trop
   courte… », « tient ton téléphone droit… ») ajoutées au lot
   précédent sur l’écran de vérification : **retirées**. La caméra se
   coupe toute seule à la durée exacte (§1.3) ; en cas de refus
   interne impossible en parcours conforme, l’application repart
   simplement au guide de la même scène, sans aucun message.
2. **Dialogue de reprise** reformulé : fini « a échoué / Réessaie » →
   « On reprend ton parcours … Touche Reprendre ». Même filet de
   sécurité, mots de la vision.
3. **Filet du montage** : le texte de repli « Le montage n'a pas pu
   aboutir. Réessaie. » (qui ne s’affichait déjà pas, journal
   seulement) devient « Ton montage est en pause. »
4. **Dossier `inspection/` orphelin** supprimé du livré + garde-fou
   anti-orphelins dans la synchronisation.
5. **Trois pages hors parcours** non livrées dans l’APK (§3).

Classés **légitimes et gardés** (hors montage, jamais inventés contre
la vision) : panneau de permission caméra et « Réessayer la caméra »
(matériel), reconnexion hors-ligne, réessai d’activation de paiement,
erreurs de lecture audio honnêtes, support indisponible honnête,
encadré « pause » du montage avec Quitter, lot de test invisible
(builds de test uniquement, aucun bouton), modale de simulation de
paiement explicitement libellée « Test uniquement ».

Écrans caméra et police des écrans natifs : **inchangés**, décision du
fondateur reçue ce jour (« il faut laisser la police là »). La
question Poppins natif vs Roboto est donc **close** : on laisse tel
quel.

---

## 5. Preuves et limites (honnêtes)

- Alignement des durées : extraction directe des 11 paquets (§1.3) +
  refus au chargement `CAPTURE_GUIDE_DURATION_MISMATCH` exercé sur
  émulateur GitHub pour les 11 gabarits (Essai 7e vert).
- 222 contrôles paquets (§29 historique) : contrats, formulaires,
  guides, schémas, audio, versions, couleurs, effets, polices,
  musique — 0 échec, revérifiés ce jour pour les durées.
- Chaque bouton du parcours : inventaire émetteur/récepteur/exécutant
  §2 relu dans `dispatchRoute`, les émetteurs des pages et les
  écouteurs natifs ; aucun bouton mort trouvé dans le parcours.
- Synchronisation maquette→produit : `--check` vert avec garde-fou
  anti-orphelins (456 fichiers livrés).
- Limites inchangées : compilation Kotlin non vérifiable ici (la
  première compilation GitHub reste la preuve) ; le tournage et le
  rendu réels ne se rejouent pas dans un navigateur (simulation =
  écrans Web jusqu’à Écoute bien) ; FPS téléphone non mesurés ;
  l’installation téléphone du fondateur reste la preuve finale du
  parcours complet.

---

## 6. Passe 4 — batterie de 325 contrôles logiques vérifiés dans le code

Exécution : scripts de contrôle automatisés lisant le code livré réel (paquets, Kotlin, pont JS,
manifestes, XML), plus les lectures ligne par ligne citées ci-dessous. **Total : 325 contrôles,
0 échec** (3 échecs initiaux de formulation du script, revérifiés vrais dans le code : `function
invalidateCapture(scene)` pont l.149 ; `retakeScene` ne change ni `creationId` ni `storageId` ;
plafond Express `expressUsed + réservations < 6`).

### 6.1. Où va automatiquement une prise filmée ?

1. L'enregistreur écrit `<sceneId>_take_<millis>.mp4` dans le dossier de capture de session
   (`captures`), sonde le fichier final avant livraison, coupe seul à la durée cible + 250 ms
   (garde-fou temps +3,5 s), audio si permission micro, garde 40 Mo libres.
2. La prise arrive en **attente** (`pendingTakes[sceneId]`) : rien n'est validé ni envoyé.
3. À la validation (« Suivant » après visualisation), la prise passe en **validée** avec son
   `duration_us`, son `sha256` et son `video_id` persistés dans le checkpoint de création.
4. Au clic scène 4, les 4 prises validées sont emballées (« image demandée ») et envoyées au
   montage ; le moteur re-vérifie la correspondance 4 identifiants avant tout rendu.

### 6.2. « Refaire » avant validation

- Seule la prise de la scène **courante** sort de l'état (attente et validée retirées) ; les
  autres scènes ne bougent pas ; ni `creationId` ni `storageId` ne tournent (la création continue).
- Le fichier de l'ancienne prise est supprimé seulement s'il est dans la session et n'est plus
  référencé (`stillReferenced`) — jamais le fichier d'une autre scène.
- Le pont Web oublie la prise (`invalidateCapture`) et l'écran rouvre directement la caméra de la
  même scène. Aucun retour possible après validation (règle déjà en place, revérifiée).

### 6.3. Clic scène 4 « Passer au montage »

- La demande est **déclenchée au même clic**, en mode forcé côté pont (ignore un ancien état
  restauré), avec un garde-fou natif à 1,5 s qui relance si la page ne démarre rien.
- Un seul rendu à la fois (même `requestId` ignoré, autre id refusé), progression émise dès 0 %,
  monotone côté pont, bornée à 99 % pendant le rendu, écran allumé pendant le montage.
- Après rendu vérifié : ancienne création clôturée, nouvelle création née, checkpoint `s-result`.

### 6.4. Moteurs Android reliés (revérifié)

- Caméra arrêt auto, rotation, pré-vol d'intégrité, vérification du MP4 produit **avant** commit,
  profil adaptatif selon le téléphone (`RenderProfileSelector`/`LowRamEncoderFactory`), rotation
  montage et musique **séparées par gabarit** (≥12 empreintes, piste illisible → suivante), commit
  atomique unique après vérification.

### 6.5. Enregistrer / Partager — correction passe 4

**Bug trouvé et corrigé dans cet audit** : les deux sorties étaient verrouillées par
`hasValidatedNetwork()` alors que :
- la sauvegarde galerie est une copie **locale** (MediaStore, publication seulement après copie
  complète vérifiée et relue ; repli document sur anciens téléphones) ;
- le partage est **local** (FileProvider + feuille de partage système).

Sans connexion, l'appui libérait la réservation et naviguait vers l'écran hors-ligne : **les
boutons ne fonctionnaient pas dès l'appui**, contraire à la consigne. Correctif : verrou retiré
des deux sorties (commentaires dans le code), `finishOffline` supprimé ; `hasValidatedNetwork()`
conserve un seul usage — l'honnêteté du support (`vitrineSupport.isOnline`), seul point futur du
serveur. La permission INTERNET reste absente du manifeste : aucun faux réseau ne peut exister.

Revérifié inchangé et correct :
- aucune sortie avant appui explicite (le MP4 reste en copie privée) ;
- débit **une seule fois** à la confirmation (copie vérifiée / app destinataire choisie) ;
- annulation (chooser fermé, appui pendant une opération) = réserve libérée, **zéro débit** ;
- réservations orphelines nettoyées au démarrage (`releaseAllPending`) ;
- vidéo débloquée une fois = sorties suivantes gratuites ; cadeau 3, Express 6, Pro même réserve.

### 6.6. Trace restante relevée — test de contrat périmé (pas un défaut produit)

`tools/test_v10_native_flow.js` échoue **déjà avant ce lot** (vérifié par stash/restauration du
code d'origine : même échec). Deux assertions décrivent l'ancien code et non le produit actuel :
(1) « le crédit manquant est prioritaire sur le contrôle réseau » — le contrôle réseau devant les
sorties a été **retiré volontairement en passe 4** (sorties locales) ; le crédit reste vérifié
d'abord dans les deux fonctions ; (2) « `privateContentUri(mp4File)` doit précéder
`showFinalResult` dans un rayon de 1200 caractères » — la chaîne réelle construit l'URI par
l'autre chemin (vidéo déjà publiée) et la distance a grandi avec les lots §§27–28. Ces deux
assertions doivent être réécrites au prochain lot tests, **après décision**, et ne prouvent
aucun défaut du produit. Le test est donc signalé et non exécuté comme preuve dans ce lot ;
`verify_assembly_map.py` exécute les tests du périmètre assemblage et fait foi pour ce lot.

### 6.7. Correction du fondateur (25/12, après cf72100) — Internet obligatoire pour Enregistrer/Partager

Décision explicite du fondateur, qui **remplace** l'interprétation du §6.5 ci-dessus : *« Quand tu
n'as pas de connexion Internet, tu n'as pas le droit de faire de partage du tout. Il faut avoir la
connexion Internet quand tu appuies sur partager ou enregistrer. Le serveur viendra seulement
prendre le contrôle de cela. Il ne faut pas modifier cette partie-là. »*

- Le verrou `hasValidatedNetwork()` devant `requestVideoSaveForHost` et
  `requestVideoShareForHost` est **restauré à l'identique** (avec `finishOffline`) : sans connexion
  validée, rien ne démarre, aucun crédit n'est utilisé, la vidéo ne sort pas du téléphone.
- Fichiers restaurés au bit près par rapport à `95b6a23` : `MainActivity.kt` (diff vide) et
  `assembly-wiring-map.json` OUT-1 (versions 1.3.0 / contrat 1.19.1 restaurées).
- Conséquence pour §6.6 : l'assertion ordonnant le contrôle crédit avant le contrôle réseau dans
  `test_v10_native_flow.js` redevient satisfaite par le code restauré ; seule l'assertion de
  distance `privateContentUri`→`showFinalResult` reste à réécrire au lot tests.
- Cette règle ne doit plus être modifiée : seul le serveur réel la reprendra plus tard.
