# Cartographie complète « reverse » — comment les choses doivent fonctionner

Reverse ingénierie écrite le 25/12/2026 à la demande du fondateur, **sans
compilation**. Méthode : partir de la vision posée par le fondateur (lots
§§1–27 de `ASSEMBLY_WIRING_MAP_FR.md`, consignes des 24–25/12), la réécrire
comme logique complète attendue, puis relire le code actuel ligne par ligne
contre elle, croiser l’historique des échecs GitHub, corriger les
imperfections constatées, et rejouer la simulation complète de bout en bout.

**Statut : aucune compilation lancée.** Le dernier run GitHub reste celui de
l’APK testée par le fondateur sur téléphone (`test-d020f69`, succès).

---

## 1. Vision du moteur — principes non négociables

1. **Source unique = la maquette interactive validée.** L’application ne
   contient que ces écrans ; aucun écran parasite, aucun faux serveur, aucune
   confirmation inventée. L’entrée de l’app charge la page langue de la
   maquette (`ENTRY_URL`), le pont `android-v17-bridge.js` est la seule
   couche d’intégration.
2. **Le parcours se termine toujours par la vidéo.** « Quand tu lances une
   vidéo, tu dois réussir ta vidéo. Chez nous, il n’y a pas d’échec. » Le
   commerçant ne voit jamais les mots échec/réessayer pour le montage, ni
   de bouton de réessai (retrait §26 côté Web, §28 côté natif). Vocabulaire
   officiel : *parcours terminé → vidéo enregistrée → parcours suivant*.
3. **Tournage 1 → 2 → 3 → 4, sans retour.** Avant validation, on peut refaire
   la scène en cours (« Refaire »). Une fois une scène validée et qu’on est
   passé à la suivante, il n’y a plus de retour en arrière. Après la scène 4
   validée, compilation directe vers le résultat.
4. **Chaque gabarit a son propre débit — montage et musique séparément.**
   Le prochain montage d’un gabarit ne dépend que de ce gabarit ; idem pour
   la musique. Aucun compteur global, aucun aléa (§5).
5. **Moteur adaptatif selon le téléphone.** Téléphone puissant → rendu de
   très bonne qualité ; téléphone peu puissant → adaptation automatique,
   toujours professionnelle. Une seule APK, simple.
6. **Retour exactement à la même place.** Reprise après interruption sans
   perte : réponses, prises validées ou en attente, écran courant (§7).
7. **Honnêteté serveur.** Tant que le serveur réel n’existe pas, l’app le dit
   (« pas de connexion / serveur pas encore là ») et ne simule rien. Le seul
   point futur de branchement est `GET /v2/support` (§8).
8. **Fluidité et lisibilité absolues.** Aucun texte sélectionnable parasite,
   aucune zone bleue au toucher long, grosse police partout (un commerçant
   sans lunettes doit lire), design validé jamais dégradé (§9).

## 2. Le parcours complet, écran par écran

| # | Étape | Écran (fichier maquette) | Comportement attendu | Code qui le réalise |
|---|---|---|---|---|
| 1 | Langue | `etapes/index.html?ecran=langue` | Phrase d’accueil en grosse police (22 px mesurés), choix FR/EN, bouton Continuer | `etapes.js`, §21 |
| 2 | Accueil | `etapes/index.html?ecran=accueil` | Personnage animé en boucle 4 s sans fond (détouré fond blanc, §23), chip durée, bouton Écouter (orange vif, seek cliquable §21) | `etapes.js/css`, WebP `etapes/assets/welcome-*.webp` |
| 3 | Secteurs | `parcours/index.html?ecran=secteurs` | 3 cartes (Commerce, Coiffeur & Beauté, Restauration) avec photos **instantanées** dès l’affichage ; en-tête pastille + mot en bande orange (§24) ; bouton WhatsApp haut = message honnête hors-ligne | `parcours.js`, §24 |
| 4 | Présentation métier | `presentations/index.html?ecran=commerce\|restauration\|beaute` | Photo métier, titre motion (pastille + bande), bouton Écouter avec pause/continuer + barre cliquable, Suivant | `presentation.js`, §§20–21 |
| 5 | Spécialités (Beauté) | `parcours/index.html?ecran=specialites` | Cartes Coiffeur/Coiffeuse/Esthéticienne, même architecture d’en-tête (§24) | `parcours.js` (titre scindé `heading`/`highlight`) |
| 6 | Modèles (formats) | `formats/index.html?secteur=…` | Cartes modèles du secteur avec photos, en-tête harmonisé (§24) | `formats.js`, `style-modeles-proposition.css` |
| 7 | Écoute des consignes du modèle | `index.html?format=t1…` (« Écoute bien ») | Image du modèle, texte 22 px (§25), écoute de la voix du modèle avec barre cliquable (§21), puis démarrage du tournage | `preview.js`, `style.css` |
| 8 | Questions | `suite/index.html?ecran=questions` | Exactement les champs exigés par le gabarit choisi (§4), devise selon pays, jamais de valeur inventée | `questions-v10.js` + pont (`saveResponses`) |
| 9 | Guide de scène | `scenes/guide.html`, `avant-tournage/guide-intro.html` | Consigne de la scène en cours (texte réellement dit par la voix, §3), bouton Tourner | pages maquette + pont |
| 10 | Caméra | overlay natif Android | Vraie caméra, plein écran scène 1, bouton Quitter connecté au même gestionnaire que le retour système, durée cible affichée, audio guide | `MainActivity` (`cameraOverlay`, CameraX) |
| 11 | Vérification | overlay natif Android | Lecture de la prise (plein écran possible), « Revenir avec le son », Pause/Lecture, **Refaire** (refilme la scène en cours), puis validation → scène suivante ; scène 4 validée → **Passer au montage** | `MainActivity` (`reviewOverlay`) |
| 12 | Montage | overlay natif Android + page `suite?ecran=chargement` | Progression permanente dès le départ (0 % puis moteur), aucune sortie pendant le rendu, écran allumé | `launchRealMontageRender`, `sendHostRenderProgress` |
| 13 | Résultat | `resultat/index.html` | La vidéo créée s’affiche directement (jamais d’écran d’erreur « ne peut pas être ouverte » : la vidéo est servie en HTTPS local avec plages 206) ; sauvegarde galerie / partage WhatsApp ; crédit restant affiché | `showFinalResult`, `webVideoUri()` |
| 14 | Aperçu démo | `resultat/apercu.html` / `previsualisation/vue.html` | Vidéo d’exemple des modèles (17 `__final/*.mp4` de simulation uniquement) | maquette |
| 15 | Abonnement / Pass | `etapes` (`abonnement`, `actif-express`, `actif-pro`, `expire`), `renouvellement/` | Pass test local tant que le serveur n’existe pas ; **bouton test « Fin d’abonnement »** visible quand un Pass est actif, jusqu’à l’arrivée du serveur réel | `LocalTestEntitlementStore`, pont `syncTestPassEnd` |
| 16 | Aide / support | bouton WhatsApp flottant (secteurs) | Hors-ligne ou serveur absent → message d’indisponibilité honnête, aucun faux contact ; seul branchement futur : `GET /v2/support` | `SupportDesk` |
| 17 | Hors-ligne | `etapes?ecran=hors-ligne` | Reconnexion possible, réessai connexion légitime (à ne pas confondre avec le réessai montage supprimé) | `etapes.js` |

Règles transverses de navigation : chaque écran est lié au précédent (retour)
et au suivant ; le bouton Retour de la scène 1 caméra est connecté à Android
(même traitement que le retour système) ; aucun retour arrière après
validation d’une scène.

## 3. Les quatre scènes

Buts et consignes (familles Commerce/Restauration, repli natif
`getSceneGuideSpec`) :

| Scène | But | Consigne à l’écran (repli) | Voix modèle 1 (FR, réellement dite) |
|---|---|---|---|
| 1 | Accueil | « Montre ton produit en entier. » | « Bienvenue chez nous, on prend bien soin de toi » |
| 2 | Travail | « Montre bien la partie à utiliser. » | « Regarde comment on travaille proprement ici » |
| 3 | Geste | « Fais une seule fois le geste choisi. » | « Regarde comment ça avance bien » |
| 4 | Résultat | « Montre le résultat jusqu’à la fin. » | « Voici le résultat final, viens te faire belle ou te faire beau ici » |

Beauté : consignes adaptées par sous-type (T4 : large → changement de cadrage →
approche stable → place pour le texte de fin ; T2 et T1/T3 : variantes
« montre ton salon / geste / détail / résultat »).

**Durées minimales exigées par gabarit (secondes)** — guides du paquet du
gabarit quand il est chargé, sinon replis éprouvés :

| Gabarit | S1 | S2 | S3 | S4 |
|---|---:|---:|---:|---:|
| COMMERCE-T1 | 8 | 10 | 9 | 11 |
| BEAUTÉ (T4) | 5 | 12 | 7 | 6 |
| BEAUTÉ (T1, T2 guides) | 6 | 7 | 7 | 7 |
| Tous les autres | 6 | 8 | 7 | 9 |

Validation d’une prise (`SceneCaptureValidator` + progression) : scène dans
l’ordre (la précédente doit être validée), source caméra réelle en mode
application réelle, durée ≥ cible (tolérance fluide prévue par la politique
de durée), fichier lisible. « Refaire » ne remplace que la scène en cours ;
les autres scènes validées sont intactes.

## 4. Gabarits, champs et rotation des réponses

11 gabarits livrés. Les questions posées au commerçant sont **exactement**
les champs exigés par le moteur pour le gabarit choisi (vérifié le 25/12
champ par champ entre `questions-v10.js` et les clés moteur, alias du pont
`FORM_INPUT_ALIASES` compris) :

| Gabarit (format UI) | Champs demandés (UI → clés moteur) |
|---|---|
| COMMERCE-T1 (`t1`), T2 (`t2`) | nom, produit, prix, accroche, quartier, whatsapp |
| COMMERCE-T3 (`t3`) | nom, produit, prix, accroche (=`demonstration`), quartier, whatsapp |
| COMMERCE-T4 (`t4`) | nom (=`commerce`), produit, prix (=`habituel`), promo, fin, quartier (=`localisation`), whatsapp |
| RESTAURATION-T1/T2/T3 (`r1/r2/r3`) | nom, produit, prix, whatsapp, quartier, accroche |
| RESTAURATION-T5 (`r4`) | nom, produit (=`offre`), accroche (=`contenu`), prix, whatsapp, quartier |
| BEAUTÉ b1 (`BEAUTE-*-T1-ADAPTE`) | nom (=`salon`), produit (=`prestation`, non montrée dans la vidéo), quartier (=`ville`), whatsapp (=`contact`), prix |
| BEAUTÉ b2/b4 (`T2`, `T4-ADAPTE`) | nom (=`salon`), quartier (=`ville`), whatsapp (=`contact`), prix |

Règles : un champ requis manquant refuse le montage (jamais de valeur
inventée — ex. `fin` de COMMERCE-T4 et prix de BEAUTÉ-T4 ne sont jamais
fabriqués) ; les réponses sont adaptées au gabarit de montage tourné par la
rotation via `answer-slot-maps-1.0.0.json` (**110 entrées = 11 gabarits
sources × 10 montages cibles**, chaque entrée figeant les cases de texte
empruntées). Les alias Beauté T1/T4 ont des espaces de noms séparés malgré
des octets partagés : leurs rotations restent indépendantes.

## 5. Le moteur : deux débits séparés, un commit atomique

**Débit montage** (`RenderRotationCoordinator`) : par `targetTemplateId`
uniquement. Profils dédupliqués par empreinte créative (SHA-256) ; le plan
natif du gabarit est exigé en premier (slot 1) ; les plans donneurs suivent
dans l’ordre du registre — **aucune branche aléatoire**, les deux listes et
les deux pointeurs sont persistés par gabarit. Couverture minimale exigée :
**≥ 12 empreintes distinctes**, sinon blocage complet (fail-closed).
L’identifiant de réservation est stable (`rotation_` + SHA du couple
gabarit/création) : rejouer la même création ne consomme pas deux fois.

**Débit musique** (même réservation atomique) : le pool éligible est calculé
par gabarit + paquet + durée requise ; pool vide → blocage explicite.
Le cycle historique (`SharedMusicCycle`) garde un curseur propre par
gabarit, évite la dernière piste jouée, et n’autorise qu’une réservation
active par gabarit.

**Commit** : uniquement après rendu vérifié — SHA-256 final valide et les
**4 prises validées distinctes** exigées. Échec musique ⇒ montage relâché
et inversement. `release()` ne libère que les réservations en attente.

**Adaptativité téléphone** : le moteur déclare ses capacités à l’avance
(fail-fast) et adapte encodeur/effets ; la qualité suit l’appareil, le
parcours et les règles ci-dessus ne changent jamais.

## 6. Crédits et Pass (test local, honnête)

`LocalTestEntitlementStore` (chemin réel `flow/`) : départ **3 crédits
cadeau**. Sémantique vérifiée le 25/12 dans le code :

- une **réservation** est créée par vidéo au premier essai de
  sauvegarde/partage ; sauvegarde et partage de la même vidéo partagent
  la même réservation ;
- le **débit n’a lieu qu’à la sortie confirmée** (acceptable accepté) :
  jamais pour un échec, jamais deux fois (fin idempotente, identifiants
  bornés) ;
- Express : 6 opérations / 24 h **simulées** (×60) ; Pro : 30 jours ;
  bouton test « Fin d’abonnement » (`expirePass`) et `resetGiftCredits()` =
  3, conservés jusqu’au serveur réel.

## 7. Reprise, restauration et données locales

- **Session native** : checkpoint persistant (création, gabarit, réponses,
  prises validées/en attente, écrans visités). Restauration des prises
  validées **et** en attente (une prise non validée retrouve son écran de
  vérification, pas la caméra). Si une prise restaurée ne passe plus la
  validation de durée du gabarit configuré, elle est reprise proprement
  (retake de cette seule scène) — documenté, jamais silencieux côté code.
- **Restauration Web** : checkpoint d’UI + instantané natif (captures
  connues avec identifiants `capture-<création>-<scène>-<sha16>`), écran
  restauré à la place exacte, réponses retapées jamais écrasées par un
  instantané vide.
- **Mort du renderer WebView** : `onRenderProcessGone` recrée le WebView
  (détaché + détruit proprement) et recharge l’entrée ; la restauration
  ci-dessus remet l’écran en place et rend la visibilité. Sans ce handler,
  Android tuait tout le processus (« Process crashed » des essais 7/7b/7c).
- **Événements locaux** (`LocalFoundations`) : journal local avec
  identifiants d’opération dédupliqués (même événement livré deux fois =
  enregistré une fois), rien n’est envoyé nulle part.

## 8. Serveur : fondations prêtes, aucun faux serveur

- `CloudContract` v1.2 : les chemins futurs sont écrits (`/v2/support`
  pour l’aide) ; rien n’est exécuté.
- `SupportDesk` : lit `GET /v2/support` — **seul point à brancher quand le
  serveur réel arrivera**. En attendant : pas de connexion, réponse
  « indisponible » honnête, aucun numéro inventé (les liens WhatsApp ne
  sont acceptés que s’ils viennent de la copie du téléphone et matchent
  `wa.me/...`).
- Aucun autre appel réseau dans le code applicatif (vérifié le 25/12 : seuls
  le canal HTTPS local des assets et les motifs de validation ci-dessus
  contiennent `https://`). Permission INTERNET absente et signature de
  release absente : ce sont les **2 bloqueurs ouverts assumés** du
  vérifieur, pas des oublis.

## 9. Design, lisibilité et fluidité (où chaque règle est réalisée)

- **Maquette unique source** : SRC → synchronisation produit octet pour
  octet (459 fichiers) → simulateur `vf` = SRC (392 fichiers réels vérifiés,
  17 vidéos `__final` virtuelles de simulation assumées). Toute retouche se
  fait dans la maquette d’abord.
- **Roboto partout côté Web** : mesuré le 25/12 au navigateur sur
  secteurs/spécialités/formats/présentation/Écoute bien/langue/accueil/
  résultat — première famille calculée = Roboto partout (les anciennes
  déclarations Poppins des fichiers sont masquées par les règles globales
  chargées après ; les restes « Segoe UI » des racines se résolvent en
  sans-serif système = Roboto sur Android). **Écart restant natif** :
  les écrans caméra/vérification/montage Android utilisent Poppins
  (`usePoppins`) — signalé au §11, décision du fondateur requise avant de
  toucher au design natif validé.
- **Grosse police** : aucun petit texte toléré (§25, mesuré : description
  Écoute bien 22 px/600, avantages 17 px, horodatages 16 px).
- **En-têtes motion** (§§20/24) : pastille claire icône + titre navy 800 +
  mot-clé en bande orange, appliqués partout où ils doivent l’être.
- **Fluidité §18** : peintures suspendues pendant le geste (`.vv-scrolling`),
  `content-visibility` sur les cartes, décodage async/lazy contrôlé,
  `hardwareAccelerated="true"` explicite. Preuve §18 = affichage seulement
  (aucun FPS téléphone mesuré — verdict téléphone requis, §12).
- **Écran qui tient = pas de défilement** (25/12 bis) : compression des
  écrans audio/langue/accueil sous 821 px de hauteur + verrou
  `.vv-fit-locked` mesuré (débordement 0 px à 411×915, 411×800, 360×740,
  barre audio comprise). Les listes longues défilent normalement.
- **Haut d’écran** (25/12 bis) : bande blanche en vraie surface
  (`::before`) au lieu d’une ombre portée repeinte en retard.
- **Sélection interdite** : `touch.css` global + protections audio
  (§27, mesuré : surbrillance transparente, `::selection` transparent).

## 10. Audit GitHub croisé avec le code (historique des échecs)

| Run / essai | Résultat | Cause (prouvée) | Barrière désormais en place |
|---|---|---|---|
| Essai 6 | annulé | message de commit avec motif `[skip ci]` / `test-<sha>` : GitHub annule le run visé | règle écrite (§26 + ce document) : jamais ces motifs dans un commit déclencheur ; le déclenchement passe uniquement par `.github/ASSEMBLY_REQUEST` |
| `test-d6bdd01` (51763050586) | succès, APK testée au téléphone | — (défauts rapportés : photos exclues de l’APK, progression figée, vidéo `content://` illisible) | corrections §16 (exclusions nommées + `REQUIRED_ASSETS`, progression pont, HTTPS local) vérifiées au code |
| Essai 7 (51781829787) | job 3 rouge | test instrumenté attendant `.intro-space`, élément supprimé au §22 | sélecteur aligné `.welcome-art .welcome-base` ; sélecteurs revérifiés en simulation (§12) |
| Essai 7b (51783409142) | job 3 rouge | même zone ; rapport d’émulateur **illisible** depuis le sandbox (`EOF` blob GitHub) pendant 2 essais | annotations GitHub affichant `failure.txt`/`result.txt` (ajoutées à l’essai 7c) : la cause est désormais lisible sans artefacts |
| Essai 7c (51785016155) | job 3 rouge | **« Process crashed »** : le renderer WebView était tué sur émulateur limité, aucun handler | `onRenderProcessGone` + recréation du WebView dans l’app (§27) ; test re-résout le WebView après chaque route |
| Essai 7d (7067981) | job 2 rouge | **mes propres erreurs de compilation Kotlin** (import manquant + méthode non appelée) dans le correctif renderer | relecture systématique des diffs Kotlin + annotations job 2 ; limite assumée : pas de compilation locale possible dans cet environnement (§11) |
| Essai 7e (51787525155) | **succès complet** | correctifs compilés, émulateur vert, release publiée | — |
| Retour téléphone 25/12 | montage muet | chaîne de lancement fragile (§11) | garde-fou natif §27 + acquittements §28 |

Chrono mesuré des runs réussis : `test-827649d` 10 min 06 s ;
`test-d6bdd01` 12 min 30 s ; essai 7e 11 min 41 s. **Règle d’annonce
corrigée** : un run réussi ≈ 12 min ; chaque relance repart de zéro
(build + émulateur) et coûte ~10–12 min — les deux chiffres seront toujours
donnés avant un lancement.

## 11. Audit code ↔ vision : conforme, corrigé ce jour, restant fragile

**Conforme (vérifié code + mesures ce jour)** : parcours et écrans (§2) ;
ordre des scènes et validations (§3) ; champs UI ↔ clés moteur pour les
11 gabarits (§4) ; rotation 110 entrées, débit séparé montage/musique,
≥12 empreintes, commit atomique (§5) ; crédits (§6) ; reprise (§7) ;
serveur honnête, aucun faux appel (§8) ; Roboto Web, grosses polices,
en-têtes, personnage, fluidité d’affichage (§9) ; aucun réseau parasite.

**Corrigé au fil des retours (déjà commité)** : §16 (photos, progression,
HTTPS local), §18 (fluidité), §27 (bande haute réelle, verrou
sans-défilement + compressions, sélection audio, garde-fou montage).

**Corrigé ce jour (25/12, §28, aucune compilation)** :

1. **Bouton natif « Réessayer le montage » supprimé** (il subsistait dans
   l’overlay natif d’erreur alors que le Web l’avait retiré au §26) :
   remplacé par « Quitter », qui ramène à la vérification de la scène 4
   (scènes gardées) ; textes d’erreur réécrits sans langage
   d’échec/réessai. Le garde-fou de relance ajouté au §27 est retiré avec
   lui (devenu inutile).
2. **Acquittements Web avec réessais** : `goToSceneGuide`,
   `setBeautyCaptureComplete` et l’envoi du résultat final (deux chemins)
   passent par des appels qui vérifient la réponse du pont et réessaient
   jusqu’à 6 fois — un appel perdu pendant un rechargement du WebView
   n’est plus silencieux.
3. **Sélecteurs du test instrumenté revérifiés** par simulation complète
   (§12) : tous présents et fonctionnels sur le DOM actuel.

**Restant fragile / à trancher (liste honnête)** :

1. **Compilation Kotlin non vérifiable localement** (pas de Java/SDK dans
   cet environnement) : la première compilation reste la preuve sur ce
   point ; barrières = relecture des diffs + annotations job 2. Le run
   7d a coûté un essai pour cette raison.
2. **Écrans natifs en Poppins** (`usePoppins`) contre la règle Roboto
   founder : non touchés ce jour (design natif validé, aucune preuve
   téléphone possible sans compilation). À trancher explicitement.
3. **« Réessayer la caméra »** (permission refusée) subsiste dans
   l’overlay caméra : contexte permission système, légitime au même titre
   que le réessai de connexion hors-ligne ; distinct du réessai montage.
4. **Mort du renderer pendant le rendu** : le WebView recréé recharge
   l’entrée ; le résultat final est désormais réémis jusqu’à acquittement
   (§28.2), mais la page Web sous l’overlay peut repartir au checkpoint —
   l’écran natif de progression, lui, ne dépend pas du WebView.
5. **FPS téléphone non mesurés** : §18 prouve l’affichage en navigateur,
   pas la fluidité sur téléphone d’entrée de gamme. Seul le téléphone du
   fondateur tranche.
6. **Artefacts/logs GitHub non téléchargeables** depuis cet environnement
   (`EOF`) : les annotations du job 3 sont le canal de diagnostic fiable ;
   ne pas promettre de lecture d’artefact.
7. **Harnais de simulation** : l’injection statique du pont par le serveur
   de test ne s’exécute pas sur la page présentation (artefact du harnais,
   l’injection dynamique — celle de l’app — fonctionne) ; la simulation
   §12 injecte donc dynamiquement, comme l’application.

## 12. Simulation complète rejouée (25/12, navigateur)

Rejeu de bout en bout dans Chromium (411×915), clics réels, mêmes
sélecteurs que le test instrumenté Android :

- **Langue → Accueil** : bouton présent, personnage `.welcome-art
  .welcome-base` présent, audio accueil joue puis pause.
- **Secteurs** : 3 cartes, première image chargée (`complete` +
  `naturalWidth>0`).
- **Présentation commerce** : titre non vide (« Fais connaître tes
  produits et augmente… »), audio joue/pause.
- **Formats commerce** : 4 cartes, images chargées.
- **Écoute bien** : titre non vide, aucun écran parasite
  (`#questions/#s-*` absents), audio joue/pause, `preview.js` chargé,
  voix racine `vo-montre-t1.mp3` demandée.
- **Spécialités beauté** : 3 cartes, titre « Quelle est votre
  spécialité ? » ; **formats beauté** : 4 cartes, images chargées.
- **Aucune erreur console ni `pageerror`** sur tout le parcours.

Limites assumées de la simulation : tournage caméra, rendu Media3 et
écrans natifs ne se rejouent pas dans un navigateur (preuve = émulateur
GitHub + téléphone). Le verrou sans-défilement et la bande haute ont été
mesurés séparément (§9, captures `apercus/*verrouillee*` et
`*hauteur-courte*`).

## 13. Checklist avant tout prochain « go » compilation

- [x] Cartographie vision complète écrite (ce document) et relue contre le
      code, ligne par ligne sur les chemins critiques.
- [x] Erreurs GitHub croisées et barrières en place (§10).
- [x] Simulation complète rejouée, sélecteurs vérifiés, zéro erreur (§12).
- [x] Vérification officielle locale PASS (tests JS + carte + sync).
- [x] Aucun commit de déclenchement sans relecture du message
      (ni `[skip ci]`, ni motif d’étiquette de version).
- [ ] Tranché par le fondateur : Poppins natif vs Roboto (§11.2).
- [ ] « Go » explicite du fondateur, avec chrono annoncé en deux chiffres
      (run réussi ≈ 12 min ; coût d’une relance ≈ 10–12 min).
- [ ] Après compilation : installation téléphone par le fondateur =
      seule preuve finale (montage complet, fluidité réelle, caméra).

## 14. Deuxième passe (25/12) : trajet vidéo complet revérifié, résidus retirés

Relecture encore plus détaillée demandée par le fondateur, toujours
sans compilation (détail : historique §29) :

- Trajet complet d’une vidéo retracé : caméra → fichier de session →
  contrôle de prise (réelle, durée, géométrie) → checkpoint (SHA-256,
  durée, identifiant par prise) → entrées vérifiées → montage →
  fichier publié → HTTPS local 206 → écran final → agrandir → sorties
  et crédits. Le clic « Passer au montage » ne peut plus mourir en
  silence : demande forcée, garde-fou 1,5 s, acquittements, et refus
  de validation rattrapé avec message clair (lecteur intact).
- **222 contrôles sur les 11 paquets** (règles du chargeur : contrats,
  formulaires, guides, schémas, audio, versions, 4 scènes, couleurs,
  effets/étalonnage, polices, musique) : 0 échec.
- Ancienne action interne de réessai du montage et ses sélecteurs CSS
  morts : **supprimés** de la source, du produit et du simulateur ;
  champ natif renommé pour son libellé « Quitter ». Aucun bouton de
  réessai montage ne subsiste, visible ou interne, dans le livré.
- Crédits, bouton test de fin d’abonnement et lot de test revérifiés :
  débit uniquement à la sortie confirmée ; aucun bouton de lot visible.
- Simulation complète rejouée après retraits : verte, zéro erreur
  console. Vérification officielle : PASS (voir §13). Aucune
  compilation lancée ; le prochain pas reste le « go » du fondateur
  avec le chrono annoncé (§13).

## 15. Traçage de flux et conformité (25/12, troisième passé)

Document complet : `docs/engineering/TRACAGE_FLUX_DATA_FLOW_FR.md`.

- Flux vidéo prouvé bout à bout (caméra → session → contrôle interne →
  checkpoint → entrées vérifiées → assemblage → rotation montage et
  musique par gabarit → pré-vol → audio → rendu → vérification →
  commit atomique → HTTPS local → écran final → agrandir → sorties et
  crédits). Chaque saut nomme son émetteur, son récepteur et son
  exécutant ; aucun raccourci, aucun trou.
- **Durées** : le chargeur refuse les paquets guide≠partition ; la
  caméra arrête à la durée cible + 250 ms. Une « prise trop courte »
  est impossible en parcours conforme — l’alerte inventée au §29 est
  retirée (retour silencieux au guide si le filet interne se
  déclenchait). Le commerçant ne voit ni pause ni alerte de durée.
- **Boutons** : inventaire conforme écran par écran (§2 du traçage) ;
  aucun bouton mort ; aucun réessai montage visible ou interne.
- **Hors parcours** : `inspection/` orphelin supprimé du livré,
  3 pages de proposition/index non livrées dans l’APK, garde-fou
  anti-orphelins dans la synchronisation (456 fichiers livrés).
- **Police des écrans natifs** : laissée telle quelle (décision du
  fondateur) — le point ouvert du §11/§13 sur Poppins est clos.
- Toujours sans compilation ; le « go » du fondateur reste le
  prochain pas, avec le chrono annoncé (run réussi ≈ 12 min,
  relance ≈ 10–12 min).

---

## §16 — Passe 4 : batterie logique (325 contrôles, code lu)

- **Prise filmée** : fichier de session → attente → validation (checkpoint durée+empreinte+id) →
  emballage au clic scène 4. Rien ne part avant la validation ; rien ne sort du téléphone avant
  l'appui Enregistrer/Partager.
- **Refaire** : scène courante seule retirée ; fichier supprimé seulement s'il est dans la session
  et non référencé ; création inchangée ; caméra de la même scène rouverte directement.
- **Scène 4** : montage déclenché au même clic (forcé + garde-fou 1,5 s), unique montage à la
  fois, progression dès 0 % monotone bornée 99 %, écran allumé.
- **Moteurs** : caméra arrêt auto, rotation montage/musique par gabarit séparées, pré-vol,
  vérification MP4 avant commit, profil adaptatif téléphone faible/puissant.
- **Sorties — bug corrigé** : verrou « connexion validée » retiré devant Enregistrer/Partager
  (sorties locales) ; il ne sert plus qu'à l'honnêteté du support. Débit une fois à la
  confirmation ; annulation sans débit ; zéro sortie avant appui.
- Détail : `TRACAGE_FLUX_DATA_FLOW_FR.md` §6. Preuve : 325 contrôles script 0 échec + lectures
  citées. Aucune compilation (règle « go » explicite).

---

## §17 — Décision fondateur 25/12 : Internet obligatoire pour Enregistrer et Partager

- Sans connexion Internet validée : **aucun partage, aucun enregistrement** — la vidéo ne sort
  pas du téléphone, aucun crédit n'est débité, la réservation est libérée.
- Le serveur, quand il arrivera, prendra le contrôle de ce même verrou ; d'ici là, cette partie
  ne se modifie pas.
- Code restauré à l'identique de `95b6a23` pour les sorties (`finishOffline` + garde
  `hasValidatedNetwork()` dans les deux fonctions) ; carte OUT-1 restaurée. Remplace le §6.5 de
  `TRACAGE_FLUX_DATA_FLOW_FR.md` et le point « sorties » du §16 ci-dessus.

---

## §18 — Registre anti-erreur : les erreurs passées ne peuvent plus revenir en silence

À la demande du fondateur (25/12) : analyse des causes pour lesquelles les erreurs n'étaient
constatées qu'à son retour téléphone, et verrouillage permanent. Registre complet E-01…E-17
(photos APK, « — % » figé, vidéo illisible, clic montage sans effet, haut qui traverse, scroll
parasite, sélection bleue, renderer tué, Kotlin non compilable, sélecteur périmé, petit texte,
confirmations sans preuve, alertes inventées, verrou Internet passe 4, [skip ci]) :
`docs/engineering/GARDE_FOU_VISION_ANTI_ERREUR_FR.md`. Les 6 causes système y sont nommées
(simulation ≠ téléphone, joints Web↔natif sans acquittement, affirmations sans mesure, tests sur
ancien code, pas de compilation locale, ajouts « au cas où » déconnectés de la vision).
Application : `tools/verify_vision_guardrails.py` (35 contrôles, dans la vérification officielle),
déclaration de preuves obligatoire avec liste NON PROUVÉ SUR TÉLÉPHONE RÉEL, checklist pré-go.

---

## §19 — Jalon M1 : première arrivée du commerçant = enregistrement local unique et reconnaissable

- Au premier lancement (`LocalFoundations.prepare` en arrière-plan), `identity.json` reçoit
  `installation_id` + `local_user_id` + **`device_mark`** (SHA-256 salé de l'identifiant Android
  par app ; réinstallation ⇒ même valeur ⇒ même empreinte ; le brut n'est jamais stocké).
  Génération unique, restauration depuis `identity.backup.json`, aucun identifiant matériel lu
  au-delà de ce mark prévu dès la fondation.
- Le serveur (jalon M3) dédoublonne sur `installation_id` puis `device_mark` : prise unique,
  offre gratuite non redoublée après réinstallation. Événements déjà idempotents (`event_id` +
  accusés). Détail et jalons verticaux M0→M5 : `MILESTONES_VERTICAL_SLICES_FR.md`.
- Garde-fou E-18 (41 contrôles) + test unitaire dédié. Règle anti-ajout du fondateur inscrite au
  plan : rien n'entre dans le code sans décision fondateur préalable.

---

## §20 — Preuve moteur : 4 vidéos de la maquette → 12 variances du vrai moteur (harnais prêt)

Parcours Beauté Coiffeur T1 (`BEAUTE-T1-ADAPTE`) : fixtures S1–S4 copiées dans
`androidTest/assets/engine-proof/beaute-t1/` (durées mesurées 8/7/8/8 s ≥ minimums 6/7/7/7 s,
SHA-256 au dossier `ENGINE_PROOF_FR.md`). `EngineProofInstrumentedTest` rejoue le chemin réel
(session → prises validées → `buildVerifiedRenderInputs` → `renderPackage` ×12), affirme
12 vidéos distinctes, 12 profils de montage distincts, musique jamais répétée consécutivement ;
les sorties sont récupérées dans l'artefact device-report. Non exécuté ici (pas de JVM/SDK sur
ce poste — prouvé) : tournera au job device de l'assemblage, au « go ». Trajet caméra→moteur
rappelé fichier par fichier au §4 du document de preuve.
