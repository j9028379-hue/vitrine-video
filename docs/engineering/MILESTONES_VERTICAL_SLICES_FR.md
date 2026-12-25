# Jalons verticaux (vertical slicing / staged rollout) — chaque tranche prouvée avant la suivante

Écrit le 25/12/2026 à la demande du fondateur : ingénierie par **tranches verticales** et
**jalons (milestones)** directement liés à la vision et aux règles strictes déjà définies — pas
d'APK médiocre, chaque étape vérifiée sans perdre de temps, et **rien n'entre dans le périmètre
qui n'ait été défini entre le fondateur et l'ingénierie**.

## Principes (les règles du jeu, permanentes)

1. **Tranche verticale** : chaque jalon livre un parcours commerçant complet de bout en bout pour
   son périmètre (écrans + natif + stockage + preuves), jamais une couche seule
   (« l'UI plus tard », « le stockage plus tard » sont interdits).
2. **Jalon = porte bloquante** : on ne compile pas avant que la porte du jalon soit verte
   (checklist pré-go de `GARDE_FOU_VISION_ANTI_ERREUR_FR.md` §3). Un échec tôt coûte des minutes ;
   un échec tard coûte un essai complet (~12 min) et un retour téléphone.
3. **Pas d'APK médiocre** : la liste NON PROUVÉ SUR TÉLÉPHONE RÉEL (imprimée par
   `verify_vision_guardrails.py` depuis la carte) ne peut que **décroître**, et chaque retrait
   exige une preuve téléphone nommée. Elle ne grossit jamais en silence.
4. **Guidage automatique** : le workflow d'assemblage est déjà étagé en 4 jobs qui vérifient avant
   de construire — job 1 carte + garde-fous + tests JS (`verify --ready test`), job 2 tests Kotlin
   puis APK puis fidélité fichier par fichier, job 3 émulateur (affichage seulement, jamais
   présenté comme preuve du parcours), job 4 lien de téléchargement de l'APK exacte vérifiée.
   Les étapes `test → shop → server` de la carte (`STAGES` dans `verify_assembly_map.py`) portent
   les blockers : SIGNING pour `shop`, INTERNET pour `server` — aucun palier ne peut sauter.
5. **Anti-ajout** : je tends à ajouter des choses non définies ; je me l'interdis. Une idée
   nouvelle n'entre dans le code qu'après décision explicite du fondateur, une ligne au registre
   (`GARDE_FOU_VISION_ANTI_ERREUR_FR.md`), puis seulement le code. Le serveur, le paiement réel,
   la signature : rien avant leur jalon.

## Les jalons

### M0 — Fondations locales (FAIT, prouvé sur ordinateur)
Identités locales, journal d'événements, support prêt à brancher, contrats serveur écrits,
garde-fou vision (41 contrôles). Porte : vérification officielle PASS.

### M1 — Enregistrement local du commerçant à la première arrivée (ce lot, 25/12)
*Décision fondateur : « lorsqu'il arrive à l'application pour la première fois, il s'est enregistré
en attendant le serveur… stocké dans un endroit bien précis… le serveur pourra le prendre une
seule fois, pas deux fois… assez pour reconnaître le téléphone, même en cas de réinstallation,
pour ne pas profiter des crédits malhonnêtement. »*

- **Stockage précis et unique** (dossier privé de l'app, `filesDir`) :

  | Fichier | Contenu | Créé quand |
  |---|---|---|
  | `local_identity/identity.json` (+ `identity.backup.json`) | `installation_id`, `local_user_id`, `created_at_ms`, `device_mark` | Au tout premier lancement, une seule fois (`LocalFoundations.prepare`, arrière-plan) |
  | `local_identity/event_journal.jsonl` | Faits du parcours (aucune donnée personnelle : le catalogue refuse nom/prix/numéro) | En continu, append-only, `event_id` stable |
  | `checkpoints/active_session.json` (`responses`) | Réponses du commerçant (nom, produit, prix, WhatsApp…) pour sa création | À la saisie du formulaire |
  | `support/support-link.json` | Dernier lien support valide reçu du futur serveur | Quand le serveur répondra (source `{ null }` aujourd'hui) |

- **Reconnaissance après réinstallation** : `device_mark` = SHA-256 salé de l'identifiant Android
  par application (`Settings.Secure.ANDROID_ID`, donné par Android sans permission, **même valeur
  après réinstallation** avec la même signature). Seul le hash est stocké ; le brut ne quitte jamais
  le téléphone et n'est écrit nulle part. Cas des téléphones défectueux partageant un identifiant
  constant : rejeté par le calcul (valeur `9774d56d…` → aucun mark), déjà testé.
- **Prise unique par le serveur (sémantique définie, client prêt)** :
  - client : l'identité est générée **une fois**, persistée, restaurée depuis la copie de secours
    si le fichier principal est abîmé ; jamais régénérée silencieusement ;
  - événements : `event_id` stable + clé de dédoublonnage par opération + accusés serveur
    (`processed`/`duplicate`) — un renvoi ne compte jamais deux fois ;
  - enregistrement (`POST /v2/installations`, contrat 1.2 déjà écrit) : le serveur dédoublonne sur
    `installation_id`, puis sur `device_mark` — même téléphone réinstallé ⇒ même `user_id` rendu,
    offre gratuite **non redoublée**. Côté client, `registrationRequest(identité, version,
    device_mark)` existe déjà ; l'identité porte le mark depuis ce lot.
- Porte : garde-fous **41/41** (nouveau contrôle E-18), vérification officielle PASS, test unitaire
  `deviceMarkIsStoredOnceWithTheIdentity` (tourne au job 2 de l'assemblage, au « go »).

### M2 — APK test au « go » (Essai 8)
Porte : checklist pré-go complète (garde-fou §3). Chrono annoncé : run réussi ≈ 12 min, relance
≈ 10–12 min. Sortie exigée : retour du fondateur au téléphone ; chaque lien NON PROUVÉ soldé par
une preuve nommée (capture, mesure, parcours complet filmé) avant retrait de la liste.
Aujourd'hui : UI-2, UI-3, CAM-1, CAM-2, OUT-1, OUT-2, SHOP-1, ADAPT-1.

### M3 — Serveur réel (palier `server`, dans cet ordre, un sous-jalon à la fois)
1. Enregistrement + `user_id` officiel (prise unique ci-dessus) et anti-abus réinstallation.
2. Événements batch idempotents (`/v2/events/batch`) — le client est prêt.
3. Droits/décisions (`/v2/rights`, `/v2/outputs/authorize`) remplacent les droits locaux de test ;
   la sortie garde son verrou Internet (règle fondateur gelée : le serveur prend le contrôle de
   ce même verrou). Le bouton test « Fin d'abonnement » est retiré à ce jalon.
4. Support (`GET /v2/support`) : seul branchement = la source de `SupportDesk` dans `MainActivity`.
La permission INTERNET n'entre qu'ici — jamais avant.

### M4 — Shop (palier `shop`) : signature release, build signé, vérification APK complète.

### M5 — Déploiement progressif (staged rollout)
Fondateur → commerçants pilotes → général. À chaque palier : porte verte + retour téléphone réel
avant le palier suivant ; la liste NON PROUVÉ doit être vide pour le périmètre déployé.

## Ce qui ne changera jamais sans décision du fondateur
La vision et ses règles strictes (parcours langue→…→scènes 1→4→montage→vidéo affichée, caméra qui
se coupe seule, Refaire avant validation seulement, aucune sortie sans appui et sans Internet
validée, aucun réessai pour le commerçant, grosse police, bouton WhatsApp de la fondation),
le registre anti-erreur, et la règle anti-ajout ci-dessus.
