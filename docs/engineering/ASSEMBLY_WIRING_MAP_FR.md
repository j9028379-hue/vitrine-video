# VITRINE VIDÉO : cartographie d'assemblage 1.3.0

25 décembre 2026. Contrat d'intégration 1.19.1, contrat serveur 1.2.0. §13 : vérification écran par écran après les mises à jour du 25/12 (photos métier, Roboto partout, voix Drive, miniatures de simulation régénérées).

**Rôle : cette carte est la référence du pipeline GitHub Actions.** L'APK doit contenir exactement ce qui est validé ici.

| Fichier | Pour qui |
|---|---|
| Ce document | Toi |
| `assembly-wiring-map.json` | GitHub Actions |
| `tools/verify_assembly_map.py` | Compare la carte au code, puis l'APK au dépôt, fichier par fichier |

**Règle d'assemblage : le pipeline copie les fichiers validés. Il ne reconstruit jamais un modèle, une page ou une musique.**

## 1. État

Inventaire source relu : 29 écrans catalogue, les surfaces runtime/natives et 11 modèles, avec 110 correspondances de rotation. Aucun APK ni essai sur téléphone n’a été produit dans cette passe. La carte est complète comme inventaire, mais elle n’est pas une autorisation de compilation : les écarts de routes listés au §40 restent ouverts.

**Contrôle du code Android** (sans produire d'APK) :

| Contrôle | Résultat |
|---|---|
| Moteur, application et tous leurs tests, avec Kotlin 2.0.21 et les sources Media3 1.5.1 | ✅ Aucune erreur |
| Tests du moteur | ✅ 161 réussis sur les 162 relancés après l'ajout du moteur adaptatif ; 12 autres, inchangés, seront relancés sur GitHub ; celui en échec demande un composant SQLite présent sur GitHub |
| Tests de l'application | ✅ 136 sur 136 |
| Tests du serveur | ✅ 39 sur 39 |
| 20 appels des pages vers Android, 18 retours d'Android vers les pages | ✅ Tous reliés |

CameraX et AndroidX ont été contrôlés avec leurs définitions publiques, dont certaines sont des versions bêta très proches. Le vrai assemblage Gradle reste à faire.

| Signe | Sens |
|---|---|
| ✅ | Branché et testé sur ordinateur |
| 📱 | Branché, à prouver sur Android |
| 🔌 | Préparé, pas encore branché |

**La cartographie ne vaut pas feu vert pour l'APK de test.** Le contrôle source du §39 est vert pour les schémas et les paquets ; les écarts de routes du §40 restent à trancher avant toute compilation Candidate.

## 2. Vue d'ensemble

```mermaid
flowchart LR
  E[Écrans de la maquette] --> P[Pont unique<br/>android-v17-bridge.js]
  P --> A[MainActivity]
  A --> J[11 modèles ZIP + JSON]
  J --> Q[Questions et devise]
  Q --> C[CameraX : 4 prises]
  C --> M[Moteur + Media3<br/>montage et musique en rotation]
  J --> M
  M --> V[Vidéo privée vérifiée]
  V --> S{Partager ou Enregistrer}
  S -->|crédit ou Pass, avec Internet| OK[Vidéo sortie]
  S -->|sans Internet| N[Écran connexion<br/>rien lancé, rien débité]
  S -->|aucun droit| AB[Abonnement]
  A -.-> F[Identité et journal locaux]
  F -. pas encore branché .-> W[Serveur Cloudflare]
```

De l'écran jusqu'à la vidéo privée, rien ne dépend du serveur.

## 3. Écrans et logique

| Étape | Écrans | Ce que le bouton déclenche | État |
|---|---|---|---|
| Départ | langue, accueil | Langue gardée, voix dans la bonne langue | ✅ |
| Choix | secteurs, spécialités, présentations, formats | Secteur, métier, modèle | ✅ |
| Aide | bouton « Aide » des secteurs | WhatsApp ; aucun lien écrit dans l'application | 🔌 |
| Modèle | écoute bien | Charge le ZIP et contrôle son empreinte | ✅ |
| Réponses | questions | Réponses gardées à chaque champ, devise à côté du prix | ✅ |
| Tournage | préparation, guide, parle fort, caméra, vérification | Une prise par scène, dans l'ordre | 📱 |
| Montage | chargement | Quatre prises validées, puis Media3 | 📱 |
| Résultat | prévisualisation finale | Partager, Enregistrer, Recommencer | 📱 |
| Droits | abonnement, pays, offres, activation, Pass actif, renouvellement, échec | Simulation, active seulement dans l'APK de test | 🔌 |
| Sans Internet | connexion indisponible | « Réessayer » ramène à la vidéo | ✅ |

**Règles à respecter**

- **Quitter** : supprime les scènes, garde les réponses.
- **Recommencer** à la prévisualisation finale : supprime la vidéo, les scènes et les réponses, après confirmation. Les autres « Recommencer » n'effacent rien.
- **Retour** : un seul gestionnaire. Il ferme d'abord la fenêtre d'aide. Pendant les scènes, il marche seulement depuis la caméra 1.
- **Reprise** : même écran, mêmes réponses, mêmes scènes après une fermeture.
- La liste exacte des 29 écrans et de leurs pages est dans le JSON.

## 4. Les 11 modèles

Chaque modèle fait 30 secondes et 4 scènes. Il a 12 montages, dans cet ordre :

- position 1 : le sien ;
- positions 2 à 10 : neuf montages empruntés aux autres modèles ;
- positions 11 et 12 : deux variantes internes, avec ses propres textes ;
- puis il revient à la position 1.

Il emprunte neuf montages et non dix, car Beauté T1 et Commerce T2 ont le même montage : la rotation ne le montre pas deux fois.

| Modèle | Réponses demandées | Règle particulière |
|---|---|---|
| Commerce T1 | nom, produit, prix, accroche, quartier, WhatsApp | |
| Commerce T2 | nom, produit, prix, accroche, quartier, WhatsApp | |
| Commerce T3 | nom, produit, prix, démonstration, quartier, WhatsApp | |
| Commerce T4 | commerce, produit, prix habituel, prix promo, fin, lieu, WhatsApp | Deux prix, même devise |
| Restauration T1 | nom, produit, prix, WhatsApp, quartier, accroche | Nom à 56 px au début ; ni nom ni produit à la fin |
| Restauration T2 | nom, produit, prix, WhatsApp, quartier, accroche | Ni nom ni produit à la fin |
| Restauration T3 | nom, produit, prix, WhatsApp, quartier, accroche | Ni nom ni produit à la fin |
| Restauration T4 (fichier T5) | nom, offre, contenu, prix, WhatsApp, quartier | |
| Beauté T1 | salon, **prestation**, ville, contact, prix | **Prestation demandée, jamais affichée, dans aucun montage** |
| Beauté T2 | salon, ville, contact, prix | Fin : salon, ville, prix, puis contact seul |
| Beauté T4 | salon, ville, contact, prix | Fin séquencée, contact seul en dernier |

Les trois modèles Beauté servent aux trois métiers : coiffeur, coiffeuse, esthéticienne.

**JSON croisés**

- Un modèle qui emprunte un montage prend sa structure, sa police, ses couleurs et ses transitions. **Jamais ses textes ni ses exemples.**
- Les 110 croisements possibles entre modèles sont contrôlés : toutes les réponses apparaissent, sauf la prestation de Beauté T1.
- Fin de vidéo : une réponse à la fois, le contact en dernier.
- Musique : 30 titres, sans répétition avant la fin de la liste. Un montage raté ne fait avancer ni le montage ni la musique.
- « Recommencer » n'efface pas cette mémoire de rotation.

## 5. Devises

`FCFA` par défaut, puis `Naira`, `Cedi`, `Francs`, `Shillings`, `Rand`, `Kwacha`. Jamais les codes XOF ou NGN. ✅

La même liste existe dans la page `suite/devise.js` et dans le moteur `PriceCurrency.kt`. La devise voyage dans la réponse du prix, avec la police et la transition du montage.

## 6. Caméra et montage, sans Internet 📱

1. « Commencer à filmer » ouvre CameraX, après la permission de la caméra et du micro.
2. Décompte, prise, vérification. « Refaire » remplace seulement cette scène.
3. Quatre prises validées, sinon le montage ne part pas.
4. Le moteur assemble les prises, les réponses, le montage et la musique du tour.
5. Le moteur lit le téléphone, puis Media3 produit la vidéo à 30 images par seconde (tableau ci-dessous).
6. La vidéo est contrôlée avant d'apparaître. En cas d'échec, les quatre prises restent.

### Lot de 4 scènes, seulement dans l'APK de test

Le testeur filme ses 4 scènes avec la vraie caméra, puis les garde (`flow/TestSceneLot.kt`). Il peut relancer un montage sans refilmer, après avoir choisi un modèle ou depuis le résultat. Aucune scène n'est fournie. Un modèle qui demande une scène plus longue la refuse et donne la durée nécessaire. Les points de test n'apparaissent pas dans l'APK commerciale.

### Une seule APK, un moteur qui s'adapte seul

| Téléphone | Vidéo produite | Débit vidéo maximal |
|---|---|---|
| Bon téléphone | 720 × 1280 | 4 Mb/s, comme avant |
| 2 Go ou moins, 4 cœurs ou moins, mémoire presque pleine, ou encodeur trop faible | 576 × 1024 | 2,6 Mb/s |
| 1,2 Go ou moins | 432 × 768 | 1,6 Mb/s |

- Le choix se fait au moment du montage. Il ne dépend pas de « 32 bits » ou « 64 bits », mais des capacités réelles.
- Montage, textes, effets, musique et voix restent identiques. Seule l'image finie est réduite, à la fin.
- Si une étape technique échoue, le moteur recommence seul avec un profil plus léger.
- Si Android arrête l'application pendant le montage, l'essai suivant commence plus léger. Après deux arrêts sans réussite normale entre les deux, le téléphone garde ce profil.
- La vidéo est contrôlée à la taille choisie. Rotation et crédit gardent les mêmes règles.
- Limite : les effets sont encore calculés en 720 × 1280. Un petit téléphone gagne sur l'encodage, pas sur ce calcul. Durée et mémoire sont à mesurer sur un vrai modèle.

Code : `video/RenderProfile.kt`, `api/VitrineRenderEngine.kt`, `export/Media3RenderPipeline.kt`, `export/PostRenderVerifier.kt`. Branchement `ADAPT-1`.

## 7. Partager et Enregistrer

| Situation | Résultat |
|---|---|
| Crédit ou Pass, avec Internet | La sortie part ; le crédit est utilisé après la réussite |
| Même vidéo déjà sortie | Gratuit |
| Aucun droit | Abonnement |
| Sans Internet | Rien n'est lancé, rien n'est débité, **aucune file d'attente** |
| Enregistrement raté | La copie incomplète est supprimée, rien n'est débité |

Aujourd'hui, ces droits sont locaux et fictifs. La règle du serveur (`OutputGate`) est écrite mais débranchée. **Il ne faut jamais activer les deux ensemble.**

## 8. Serveur

| Élément | État |
|---|---|
| `installation_id` et `local_user_id` créés sur le téléphone | ✅ |
| Journal local, un seul `event_id` par fait | ✅ |
| Événements de test jamais envoyés | ✅ |
| Envoi au serveur | 🔌 |
| `user_id` officiel, réservation du crédit, résultat compté une seule fois | 🔌 écrit et testé sur ordinateur |
| Code partenaire, prix, paiement, activation du Pass | 🔌 aucun prestataire branché |
| Support client réglable à distance | 🔌 |

**Ce qui est collecté**

| Donnée | Aujourd'hui | Avec le serveur |
|---|---|---|
| Date et heure de chaque fait | Heure du téléphone | Heure du téléphone + heure du serveur, qui fait foi pour les droits |
| Ouverture, modèle choisi (donc secteur et métier), scène validée, abandon, recommencement | Gardé sur le téléphone | Envoyé |
| Montage demandé, réussi, raté | Gardé sur le téléphone | Envoyé |
| Enregistrement et partage demandés, réussis, bloqués | Gardé sur le téléphone | Envoyé |
| Installation, code partenaire, pays d'achat, paiement, Pass | — | Tables prêtes |
| Nom, prix, numéro, adresse, vidéos du commerçant | **Jamais dans ce journal** | **Jamais envoyés** |

La langue choisie n'est pas collectée. Rien n'est envoyé tant que le serveur n'est pas en ligne.

**Test et commercial**

| | APK de test | APK commerciale |
|---|---|---|
| Nom technique | `com.vitrinevideo.app.founderqa` | `com.vitrinevideo.app` |
| Pass fictif, point « Fin d'abonnement » | Actifs | Refusés |
| Bouton de diagnostic | Aucun aujourd'hui | **Aucun, contrôlé par le pipeline** |
| Captures d'écran | Permises | Bloquées |

**Limite importante :** sans serveur, l'APK commerciale donne les 3 essais, puis personne ne peut acheter de Pass. Elle ne doit donc pas sortir avant le serveur.

## 9. Ce qui bloque

### Avant l'APK de test : corrigé

| Problème | Correction |
|---|---|
| D'anciens scripts effaçaient les fins validées de Beauté T1, T2, T4 et Restauration T3 | Ils refusent maintenant de remplacer un modèle validé. La nouvelle chaîne ne les appelle jamais. |
| Anciens compteurs, ancien test V10, mauvaise branche | Les 8 anciennes chaînes et 4 anciens tests sont rangés dans `OLD_PIPELINE_BEFORE_ASSEMBLY`. Une seule chaîne reste : `.github/workflows/assembly.yml`. |
| Deux voix de renouvellement en WAV nommées `.mp3` | Vrais MP3 de même durée : 1,4 Mo au lieu de 11,5 Mo. Les WAV validés restent dans la maquette. |
| Téléphones 32 bits refusés à l'installation | `armeabi-v7a` ajouté à côté de `arm64-v8a`. La chaîne refuse l'APK si un composant manque pour un type de téléphone. |
| Page de revue interne `inspection/` copiée dans l'APK | Exclue de toutes les APK, gardée dans le dépôt. La chaîne refuse une APK qui la contient. |
| 3 autres pages de revue et 61 fichiers inutiles (anciennes images, anciennes voix, notes) copiés dans l'APK | Exclus de toutes les APK, gardés dans le dépôt. Seuls les 29 écrans et la page `vue.html` (revoir sa scène) sont autorisés : la chaîne refuse toute autre page. |
| APK trop lourd | Environ 96,8 Mo pour une limite de 110 Mo. Poids réel à lire sur l'APK. |
| L'essai des 11 modèles aurait pu échouer : R8 renomme ou retire du code dont il a besoin | Règle ajoutée pour l'APK de test seulement. Poids ajouté estimé à moins de 2 Mo. |

**La chaîne ne démarre pas toute seule.** Elle démarre seulement quand le fichier `.github/ASSEMBLY_REQUEST` est envoyé. Il n'existe pas encore : il sera créé sur ta demande.

### Avant l'APK commerciale

- Clé de signature à créer et à garder dans les secrets GitHub. **Si elle est perdue, l'application ne pourra plus être mise à jour facilement.**
- Numéro de version à faire monter à chaque livraison ; il est à 1.
- Serveur, prestataire de paiement, permission Internet, politique de confidentialité.

### Risques qui restent

- **Téléphones 32 bits** : maintenant acceptés, à partir d'Android 6. Beaucoup ont peu de mémoire : le moteur allège maintenant la vidéo, mais le montage doit être essayé sur un vrai modèle 32 bits, car l'émulateur de GitHub est en 64 bits.
- Le code est contrôlé, mais pas encore l'assemblage Gradle, la réduction R8, ni le démarrage sur Android.
- L'essai sur émulateur suit seulement Commerce jusqu'à « Écoute bien ». **Il ne prouve ni la caméra ni le montage.**
- L'empreinte « noyau protégé » de la phase 1 est ancienne : quatre fichiers ont changé depuis avec les demandes validées. Elle est à renouveler, pas à utiliser comme blocage.
- Le nom de Restauration T4 reste en français quand l'application est en anglais, sur les écrans Android.

## 10. Pipeline

| Étape | Travail | Arrêt si |
|---|---|---|
| 1. Carte | `verify_assembly_map.py --ready test` | Un branchement, une empreinte ou un test diffère |
| 2. Tests | 174 tests du moteur, 136 de l'application, 39 du serveur | Un échec |
| 3. Assemblage | APK de test une seule fois | Erreur de compilation |
| 4. Fidélité | `verify_assembly_map.py --links-only --apk <APK>` | **Un seul fichier manque, change ou s'ajoute**, ou un type de téléphone n'est pas couvert |
| 5. Émulateur | Même APK, code gardé lisible pour l'essai : 11 modèles chargés, parcours Commerce jusqu'à « Écoute bien » | Un échec |
| 6. Lien | Publie le même APK en téléchargement direct (préversion GitHub) | Une étape précédente en échec |
| 6. Montage réel (à écrire) | Vidéos produites par Media3 sur émulateur | Une vidéo refusée par le contrôle |
| 7. Téléphone | Caméra, son, partage, enregistrement | Ton avis |

L'étape 4 prouve que les pages, modèles, voix et musiques sont exactement ceux du dépôt. Elle ne prouve pas leur comportement : les étapes 5 à 7 servent à cela.

## 11. Temps sur GitHub Actions

**Mesuré sur ce dépôt**, chaîne « Lot 17 Android CI » : 21 réussites sur 60 lancements.

| Partie | Durée mesurée |
|---|---|
| Contrôles | 1 min à 1 min 20 |
| Tests, assemblage et vérification | 3 min 25 à 5 min |
| Émulateur, parcours court | 4 min 30 à 6 min 20 |
| **Total d'une réussite** | **11 min 40 en général, 13 min 35 au plus** |
| Essai de montage réel, ancienne chaîne | Environ 18 min, terminé en échec |

**Estimé pour nous**

| Cas | Temps de GitHub |
|---|---|
| Un lancement qui passe : contrôles, tests, APK, émulateur | 10 à 14 min |
| **Prévision prudente : 1 à 3 lancements** | **15 à 45 min** |
| Montage réel sur émulateur (essai à écrire d'abord) | 15 à 20 min de plus par lancement |
| APK commerciale signée, une fois tout prêt | 6 à 10 min |

- Le code passe déjà le compilateur : la première cause d'échec attendue est écartée. C'est pourquoi la prévision baisse.
- Peuvent encore l'allonger : un téléchargement ou un émulateur en panne chez GitHub, une erreur d'assemblage Gradle ou R8. Sur l'ancienne chaîne, 38 lancements sur 60 avaient échoué.
- Le dépôt est public : les machines standard de GitHub sont gratuites. Le code, les modèles et les APK joints y sont aussi visibles par tous.

## 12. Ordre conseillé

1. **Préparer** : fait. Aucune compilation.
2. **Assembler l'APK de test** : étapes 1 à 5.
3. **Prouver le montage** : étape 6.
4. **Essayer sur ton téléphone** : étape 7.
5. **Mettre le serveur en ligne**, avec le support et un premier prestataire.
6. **Assembler l'APK commerciale signée.**

Rien n'est lancé. L'étape 2 attend ton accord.

## 13. Mise à jour du 25 décembre 2026 — vérification écran par écran

Version 1.3.0. **Aucun écran parasite** : l'app charge uniquement la maquette validée
(`ENTRY_URL` = `etapes/index.html?ecran=langue`), le produit est synchronisé depuis
`VALIDATED_MOCKUP` (456 fichiers), le pont Android ne connaît que les écrans ci-dessous,
et la simulation (`VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html`) a été resynchronisée
intégralement : audit fichier par fichier = **0 différence** avec la maquette, et les
321 miniatures des écrans + 7 images d'accueil ont été **recapturées depuis les pages à jour**.

### 13.1 Les écrans, un par un (vérifiés le 25/12/2026)

| Écran | Route validée | Android / moteur |
|---|---|---|
| s-splash, s-lang | `etapes/index.html?ecran=langue` | Choix de langue, checkpoint UI, Continuer |
| s-intro | `etapes/index.html?ecran=accueil` | Audio de présentation, Suivant |
| s-sector | `parcours/index.html?ecran=secteurs` | 3 secteurs (photos régénérées), bouton Aide WhatsApp via SupportDesk |
| s-specialty | `parcours/index.html?ecran=specialites` | Coiffeur / Coiffeuse / Esthéticienne (images régénérées) |
| s-presentation-commerce/resto/beaute | `presentations/index.html` | Photo réaliste du métier + pastille catégorie, Écouter l'audio, Suivant (`presentation-action`) |
| s-formats-commerce, s-formats-resto | `formats/index.html?secteur=…` | Choix du modèle, adaptation automatique par secteur |
| s-formats-beaute | `parcours/index.html?ecran=formats-beaute` | 9 images de modèles régénérées (3 métiers × travail/salon/résultat) |
| s-montre | `index.html?format=t1` | « Écoute bien » : photo de la personne qui écoute, bouton Écouter orange, Suivant |
| s-questions | `suite/index.html?ecran=questions` | Formulaire adapté au gabarit (5 ou 4 champs), validation, devise par pays |
| s-guide-intro | `avant-tournage/guide-intro.html` | Écoute des consignes avant de filmer |
| s-capture + s-review | `scenes/guide.html` | Voix du modèle (b1 : voix Drive FR/EN, volume maximum), caméra réelle CameraX, retour scène 1 via `scene-action` (même gestionnaire que le retour système) ; **après validation d'une scène : aucun retour** |
| s-film-intro | `avant-tournage/parle-fort.html` | Conseil « parle fort » avant chaque prise |
| montage | — | « Passer au montage » → moteur → résultat. **Aucun retour en arrière, aucune refonte de scène** (règle fondateur) |
| s-result, s-result-express, s-result-pro | `resultat/index.html` | Aperçu final, partage WhatsApp / enregistrement (1 crédit), crédits |
| s-pays | `pays/index.html` | Choix du pays et de la devise d'affichage des prix |
| s-abo-choix, s-payer | `pass/index.html` | Cartes Pass Express / Pass Pro (contours orange), achat |
| s-active-express, s-active-pro, s-abonnement, s-renouvellement | `etapes/…`, `renouvellement/…` | États d'abonnement (s-fin-abo archivé ; renouvellement/ est le seul écran de fin de Pass payé) |
| s-loading | `suite/index.html?ecran=chargement` | Progression du rendu |
| s-echec | `suite/index.html?ecran=echec` | Échec + reprise ciblée |
| s-no-network | `etapes/index.html?ecran=hors-ligne` | Hors-ligne : message honnête, aucune fausse confirmation |

Partout : Roboto (titres Bold, textes Regular, boutons Bold, catégories Medium), adaptation
automatique à toutes les tailles d'écran, plein écran scène 1, boutons Android natifs.

### 13.2 Adaptation JSON ↔ réponses saisies (définie pour les 11 gabarits)

Chaque gabarit déclare ses champs ; le pont et `MockupResponseMapper.normalizeRawResponses`
convertissent les réponses du formulaire partagé vers les clés exactes du contrat du gabarit.
**Aucune valeur n'est jamais inventée** : un champ requis manquant est refusé par
`TemplateJobAssembler`.

| Gabarit(s) | Champs du rendu après adaptation | Règle spéciale |
|---|---|---|
| BEAUTE (b1) Coiffeur/Coiffeuse/Esthéticienne → `BEAUTE-T1-ADAPTE` | salon, prestation, ville, contact, prix | Alias nom→salon, quartier→ville, whatsapp→contact, produit→prestation ; prestation = texte du commerçant, jamais déduite de la spécialité |
| BEAUTE (b2) → `BEAUTE-T2` | salon, ville, contact, prix | Contrat 4 réponses, tout autre champ est retiré |
| BEAUTE (b4) → `BEAUTE-T4-ADAPTE` | salon, ville, contact, prix | Prix exigé par le contrat, jamais synthétisé |
| COMMERCE-T1, COMMERCE-T2 | nom, produit, prix, accroche, quartier, whatsapp | Alias demonstration→accroche |
| COMMERCE-T3 | nom, produit, prix, demonstration, quartier, whatsapp | Alias accroche→demonstration |
| COMMERCE-T4 | idem + `fin` | `fin` requis, jamais fabriqué |
| RESTAURATION-T1, T3, T5 | clés du formulaire partagé (validation par le schéma du paquet) | Passe-plat sans alias |
| RESTAURATION-T2 | idem | Alias demonstration→accroche si présent |

Au-delà des champs, `answer-slot-maps-1.0.0.json` (moteur) définit, pour **chacun des
11 gabarits × 10 plans de montage = 110 combinaisons**, où chaque réponse s'affiche
(créneau, frames à 30 ips, position, taille, lignes). Durées de tournage par famille :
Beauté T4 = 5/12/7/6 s ; Beauté T1 = 6/7/7/7 s ; Commerce T1 = 8/10/9/11 s ;
autres = 6/8/7/9 s. Résolution des spécialités : b1/b2/b4 + spécialité →
`BEAUTE-COIFFEUR/COIFFEUSE/ESTHETICIENNE-T1/T2/T4` → paquets livrés
(`BEAUTE-T1-ADAPTE`, `BEAUTE-T2`, `BEAUTE-T4-ADAPTE`).

### 13.3 Fondations serveur — déjà dans l'app, prêtes pour le serveur

- `LocalFoundations` instanciées au démarrage (identité locale, journal d'événements local,
  stockage privé, connectivité) — `MainActivity`.
- `CloudContract` v1.2 : `POST /v2/installations`, `POST /v2/events/batch`, `GET /v2/rights`,
  `GET /v2/support`, `POST /v2/outputs/authorize` ; décision distante limitée à 5 minutes.
- `EventSync` : statuts honnêtes `NOT_CONFIGURED` / `OFFLINE` tant que le serveur n'est pas en ligne.
- Bouton **Aide WhatsApp** (écran secteurs) : `SupportDesk` reçoit la connectivité réelle ;
  hors-ligne ou serveur absent → message d'indisponibilité, **aucun faux serveur, aucune fausse confirmation**.
  Le jour où le serveur arrive, seul le point de branchement `GET /v2/support` est à raccorder — aucun écran à refaire.

### 13.4 Points ouverts avant compilation

- Signature de production (**SIGNING**) et décision sur la permission **INTERNET**.
- Preuve caméra sur appareil réel (l'émulateur restait bloqué à l'écran « Écoute bien »).
- Taille de l'APK à mesurer au build (limite historique 110 Mo ; une seule APK avec adaptations 32/64 bits).
- Cosmétique : libellé d'accessibilité « aperçu uniquement » sur l'écran s-montre (invisible à l'écran).

## 14. Fluidité, reprise exacte et moteur adaptatif (vérifié le 25/12/2026)

### Fluidité tactile — plus aucun geste parasite
- `assets/touch.css` (chargé sur tous les écrans) : **aucun texte ne se sélectionne**
  (`user-select:none`, `touch-callout:none`) sauf dans les champs à remplir ;
  images non déplaçables ; surbrillance de tap supprimée ; `touch-action:manipulation`
  (réponse immédiate, pas d'attente de double-tap) ; retour visuel à l'appui
  (`brightness(.94)`) ; contour de focus visible au clavier.
- WebView : zoom désactivé (`setSupportZoom(false)`, contrôles masqués) — pas de pincement parasite.

### Retour et reprise — on revient exactement où on était, sans perdre de données
- Un seul gestionnaire de retour pour tout (bouton écran = retour système) ;
  le retour de la scène 1 passe par le même chemin (`vitrine:scene-action` → `back`).
- Après validation d'une scène filmée : **aucun retour, aucune refonte** (règle fondateur) ;
  le montage ne démarre qu'après la scène 4.
- `V10UiCheckpointStore` : à chaque écran, le numéro de création + l'écran + l'état
  du formulaire sont écrits **atomiquement** (fichier temporaire + renommage) ;
  un identifiant d'écran inconnu n'est jamais écrit ; un checkpoint illisible échoue
  explicitement (message), jamais par effacement silencieux.
- Au démarrage, l'écran et les textes saisis sont restaurés **avant** tout nouveau signal ;
  les réponses et captures relèvent de `SessionLifecycleManager` (durabilité séparée).
- Prouvé par tests : `test_v17_resume_and_scenes` (30 écrans restaurés deux fois, création
  linéaire unique, retour sur guide/pré-caméra) et `test_v17_restart_and_display`
  (24 redémarrages, un seul gestionnaire Back, seul l'aperçu final efface).

### Moteur adaptatif — la qualité suit la puissance du téléphone (« on l'avait dit »)
Le montage (textes, effets, coupes, son) est **toujours calculé sur le plan approuvé
720×1280** ; seul le poids du fichier exporté change (`RenderProfile`) :

| Palier | Export | Débit vidéo max | Quand |
|---|---|---|---|
| NORMAL | 720×1280 (×1.0) | plan d'origine | Téléphone puissant |
| LIGHT | 576×1024 (×0.8) | 2,6 Mb/s | RAM basse, ≤4 processeurs, mémoire courte, ou encodeur H.264 incapable du plan |
| ESSENTIAL | 432×768 (×0.6) | 1,6 Mb/s | RAM totale ≤ 1,2 Go |

- Choix fait **depuis le téléphone** (RAM totale, mode mémoire courte, processeurs,
  capacité réelle de l'encodeur H.264), jamais depuis le gabarit.
- Échec technique → **réessai automatiquement un palier plus léger** ; si Android arrête
  un rendu sans prévenir deux fois de suite, le téléphone reste durablement sur le palier
  inférieur ; un rendu réussi à pleine charge efface cet historique.
- Résultat : même montage professionnel partout, fichier adapté à la machine — une seule APK.

### Garde-fous d'adaptativité des écrans
Viewport + `100svh`, largeur max 480 px centrée, zones sûres (`env(safe-area-inset-*)`),
hauteurs courtes/paysage traitées par media queries, aucun défilement horizontal
(prouvé par `sel.mjs` : 17 écrans × 3 tailles sans débordement), plein écran géré par Android.

## 15. Build du 25/12/2026 — rotation par gabarit, crédits, bouton fin (test)

- **Rotation propre à chaque gabarit** (vérifié dans le code) : la boutique musicale
  (`SharedMusicRotationStore`) réserve la piste suivante **par `targetTemplateId`** — chaque
  JSON garde son curseur et son ordre ; utiliser Commerce T1 avance le compteur de T1
  uniquement, les autres gabarits gardent leur état. Les plans de montage sont eux aussi
  propres à chaque paire (110 cartes `answer-slot-maps`, identifiées par SHA-256).
  Même logique pour les musiques : chacun a sa propre variance.
- **Crédits (logique des 3)** : 3 crédits cadeau au départ ; Pass Express = 6 vidéos / 24 h ;
  Pass Pro = illimité 30 jours (horloge locale simulée ×60 tant que le serveur n'est pas là).
  Enregistrer et partager la **même** vidéo ne compte qu'un seul crédit (réservation idempotente par identifiant vidéo).
- **Bouton « Fin d'abonnement (test) »** : déjà en place dans le pont (TEST_ONLY, visible
  uniquement sur l'APK de test candidat, Pass actif) — il termine le Pass simulé et ouvre
  immédiatement l'écran de fin d'abonnement pour tester le cycle sans attendre.
  **Il disparaîtra quand le serveur décidera les fins de Pass.**
- **Temps GitHub mesuré** : dernier run complet réussi = 10 min 06 s (24/12, 21:27→21:37 UTC).
  Annonce pour ce build : **12 minutes maximum**, chrono suivi sur le run.

## 16. Corrections du 25/12/2026 après test sur téléphone (photos, progression, aperçu, écoute)

Retour terrain sur l'APK `test-d6bdd01` : design validé, quatre dysfonctionnements corrigés.

- **Photos de présentation invisibles — cause racine** : la tâche `prepareLot17Assets`
  (build.gradle.kts) excluait `mockup/v17/presentations/assets/*.webp|*.png` pour écarter
  d'anciennes images inutilisées ; les 5 photos réellement ouvertes par
  `presentations/presentation.js` (`assets/<mode>.webp`) étaient donc absentes de l'APK
  (navigateur/simulateur : fichiers présents, téléphone : image cassée). Correctif :
  exclusions précises sur les seules variantes inutilisées (`*-header.webp`,
  `*-sans-logo.png`, `*-sans-soulignement.webp`) dans Gradle **et** dans
  `assembly-wiring-map.json` (packaging.excluded) ; garde-fou `REQUIRED_ASSETS` dans
  `tools/verify_assembly_map.py` : sans ces 5 photos, la vérification échoue.
- **Pastille qui recouvrait le titre** : `.vv-eyebrow` en `top:266px` alors que la photo
  (250px + padding 14px) se termine à 264px et que le titre n'avait aucune marge.
  Correctif CSS : pastille centrée sur le bas de la photo (`top:238px`) et
  `.vv-art h2{margin-top:48px}`.
- **Progression « — % » figée** : le moteur émet bien 0→100 (préflight 1-20, encodage
  Media3 mappé 30→88, vérification 88-96, finalisation 100), mais les premiers
  événements se perdaient pendant la navigation vers l'écran de chargement et le pont
  affichait l'indéterminé (« — % ») tant que `progress` était null. Correctif en trois
  points : natif envoie `rendering 0 %` dès l'acceptation de la demande ; le pont
  (`syncLoadingSurface`) affiche 0 tant que le moteur n'a pas encore parlé ; la
  progression est persistée à chaque événement (déjà le cas) et restaurée après
  changement de page. L'anneau et le chiffre suivent donc le moteur en continu.
- **Aperçu « Cette vidéo ne peut pas être ouverte »** : le résultat était exposé au
  `<video>` WebView en URI `content://` FileProvider, que le lecteur multimédia
  WebView ne lit pas sur téléphone. Correctif : les vidéos de l'utilisateur
  (`vitrine_exports/`, `captures/`) sont servies par `AssetWebViewClient` sous
  `https://appassets.vitrinevideo.local/mockup/v17/localmedia/{exports,captures}/…`
  avec support des plages d'octets (`FileAssetDataSource`), exactement comme les voix
  des guides. `webVideoUri()` remplace `privateContentUri()` pour tous les écrans
  (résultat, restauration, aperçus de scènes) ; `content://`subsiste uniquement pour
  l'Intent de partage WhatsApp. Test phase2 mis à jour vers ce nouveau contrat.
- **Lecteur audio Android par défaut** : sur les présentations et sur « Écoute bien »,
  le clic sur Écouter masquait le bouton et montrait `<audio controls>`. Correctif :
  l'audio reste caché sans `controls` ; le bouton orange devient lecture/pause avec
  barres animées pendant la lecture (`.is-playing`), libellés Écouter/En cours d'écoute/
  Continuer et barre de progression + temps réel sous le bouton
  (`presentations/presentation.js`, `preview.js`, CSS des deux écrans).
- **Bouton « Refaire un montage (test) » visible** sur l'écran résultat : injection
  retirée du pont (`syncTestLot` ne fait plus que nettoyer l'élément). Le bouton
  « Fin d'abonnement (test) » demandé par le fondateur reste, lui, en place.
- Empreintes Lot 17 (`test_v17_phase1.js`) mises à jour pour les six fichiers modifiés
  (présentations ×3, index.html, style.css, preview.js) sur la copie produit.
  Vérification complète : `RESULT links=PASS`, APK estimée 101 398 730 o.

## 17. Fluidité du défilement — diagnostic du 25/12/2026 (cartographié, non appliqué)

Retour fondateur sur téléphone : application rapide dans l'ensemble, mais le
**défilement** (scroll) manque de la fluidité d'une application native (iPhone/Samsung),
avec une impression de « nonchalance ». Décision du fondateur : **identifier et
cartographier d'abord**, agir ensuite. Aucun correctif de fluidité n'est appliqué dans
ce lot ; cette section est le diagnostic vérifié dans le code.

### Comment le défilement fonctionne chez nous

- Les écrans défilent dans la **WebView** (`https://appassets…/mockup/v17/…`) : le corps
  de page défile (`touch.css` : `html body > .screen {height:auto;overflow:visible}`,
  `overscroll-behavior:none`), pas des listes natives Android.
- Seuls deux conteneurs internes défilent : `.review-scroll` (avant-tournage/revue)
  et `.currency-list` (pays). Tous les autres écrans défilent au niveau de la fenêtre.
- L'accélération matérielle est **active** : aucun `android:hardwareAccelerated="false"`,
  aucun `LAYER_TYPE_SOFTWARE` dans l'application (vérifié par recherche sur tout le code).
- Le tactile ne bloque pas le défilement : `touch-action:manipulation` sur les boutons,
  `touch.js` ne fait que le menu contextuel ; **aucun écouteur `scroll` ni
  `requestAnimationFrame`** dans le pont ni dans `touch.js` (vérifié par recherche).
- Aucun `backdrop-filter` (0 occurrence CSS).

### Causes retenues (classées par impact probable sur téléphone d'entrée de gamme)

1. **Coût de peinture à chaque image du défilement.** Le WebView repeint les tuiles
   visibles pendant le scroll ; notre CSS contient **156 `box-shadow`** (dont de grands
   flous colorés 18-35px sur cartes et boutons), **81 dégradés** (70 linéaires, 11 radiaux),
   10 `filter:` (anneau de chargement, flèches), 6 `clip-path` (décor orange fixe),
   un en-tête `sticky` avec ombre qui se repeint à chaque frame sous le contenu qui défile.
   Sur un GPU mobile d'entrée de gamme, chaque frame de défilement coûte cher :
   c'est la « nonchalance » ressentie, là où une liste native défile des textures déjà
   rasterisées.
2. **Décodage d'images synchrone pendant le scroll.** Aucun attribut `decoding=`
   dans tout le SRC (0 occurrence) : les images 800-900px affichées à ~390px se décodent
   au moment où elles entrent à l'écran, ce qui crée des micro-arrêts sur les pages
   à images (secteurs, spécialités, formats, présentations).
3. **Animations infinies localisées** (6) : anneau de chargement, coche de succès,
   icône devise — et désormais les barres d'égalisation pendant une lecture audio.
   Impact faible hors leurs écrans, à surveiller seulement.
4. **Pages longues sans `content-visibility`** : le navigateur peint l'ensemble des
   cartes même hors écran ; aucun saut de rendu n'est demandé (`content-visibility:auto`
   absent du CSS).

### Causes écartées (vérifiées, à ne pas poursuivre)

- Accélération logicielle forcée : non (voir ci-dessus).
- JavaScript qui écoute le scroll ou qui force des reflows : non.
- `touch-action` ou le JS tactile qui retient le geste : non.
- Images manquantes qui se rechargent en boucle pendant le scroll : non (corrigé §16).

### Plan d'action proposé (NON appliqué — en attente d'accord du fondateur)

- **P0 (sans changer le design visible)** : `decoding="async"` + dimensions explicites
  sur les images d'écrans ; `content-visibility:auto` + `contain-intrinsic-size` sur les
  longues listes de cartes ; alléger les flous d'ombre les plus lourds pendant le
  défilement (rendu identique au repos) ; décor fixe en `border-radius` plutôt qu'en
  `clip-path:circle` ; en-tête sticky sans ombre repaintée en continu.
- **P1 (mesure)** : profil de rendu GPU/fluidité **sur le téléphone du fondateur**
  avant/après P0 (secteurs, formats, pass, questions) — le seul juge accepté.
- **P2 (si P0 insuffisant, changement majeur — accord explicite requis)** :
  basculer les pages les plus longues en listes natives Android. Hors périmètre actuel.

### Rappel moteur (demande du fondateur, 25/12)

Les trois erreurs du build `test-d6bdd01` sont reconnues et bloquées par la vérification :
photos exclues de l'APK (garde-fou `REQUIRED_ASSETS`), aperçu `content://` illisible
(contrat phase2 mis à jour vers `webVideoUri`), progression perdue au changement d'écran
(0 % immédiat + persistance). Si l'une réapparaît, `verify_assembly_map.py` et la CI
GitHub échouent **avant** livraison — ce n'est plus une promesse, c'est un verrouillage.

## 18. Fluidité du défilement — ingénierie appliquée le 25/12/2026 (sans compilation)

Suite du diagnostic §17, sur accord explicite du fondateur : « la meilleure ingénierie
possible, qualité des écrans inchangée, cartographier et mettre en place — pas de
compilation pour l'instant ». Le téléphone du fondateur reste le juge (P1 §17) ;
en attendant son verdict sur la prochaine APK, voici ce qui est en place dans le code.

### Principe : le repos ne change pas, le geste est allégé

Le défilement se fait dans la WebView (corps de page). Sur téléphone d'entrée de gamme,
le coût par image vient de la **peinture** (ombres floues, filtres, dégradés repeints
quand de nouvelles tuiles entrent à l'écran) et du **décodage synchrone** des images.
Les mesures ci-dessous n'enlèvent rien au design au repos : elles suspendent le coûteux
**uniquement pendant le geste de défilement**, ou déplacent le travail hors du thread
principal.

### Mesures appliquées

1. **Suspension des peintures pendant le geste** (`assets/touch.css` + pont) :
   à chaque événement `scroll` (écoute **passive**, jamais bloquante), le pont ajoute
   `vv-scrolling` sur `<html>` et la retire 140 ms après le dernier événement.
   Pendant ce temps : `box-shadow:none`, `filter:none`,
   `animation-play-state:paused` (sélecteur à triple classe pour dépasser en
   spécificité les ombres `!important` des cartes secteurs/pass, sans toucher à
   leurs règles). Au repos (140 ms après l'arrêt), le design complet revient.
2. **Décodage d'images hors thread principal** (pont, au chargement de chaque page) :
   `decoding="async"` sur toutes les images ; `loading="lazy"` seulement pour celles
   situées **sous** 1,5 écran — l'image du haut de chaque écran reste immédiate.
3. **Priorité à l'image du haut** : la photo de présentation
   (`presentations/presentation.js` : `fetchPriority="high"` + `loading="eager"` avant
   l'affectation du `src`) et la photo « Écoute bien » (`index.html` :
   `decoding="async" fetchpriority="high"`) se chargent en premier, décodées en
   arrière-plan. Règle du fondateur respectée : l'image vient avec l'écran.
4. **Rendu sauté hors écran** (`touch.css`) : `content-visibility:auto` +
   `contain-intrinsic-size:auto …` sur `.cards > *` (240px), `.vv-cards > *` (190px),
   `.currency-list > *` (64px). Le navigateur ne peint ni ne décode ces cartes avant
   qu'elles approchent ; `auto` mémorise leur vraie hauteur après premier rendu,
   donc pas de saut de barre de défilement durable.
5. **Accélération matérielle explicite** : `android:hardwareAccelerated="true"` ajouté
   dans `AndroidManifest.xml` (elle était déjà active par défaut ; on la fige contre
   tout réglage constructeur).

### Ce qui n'a volontairement pas été fait

- Aucune optimisation qui change le rendu au repos (ombres, dégradés, décor fixe en
  `clip-path` : inchangés — leur coût est payé une fois à la peinture initiale).
- Pas de listes natives Android (P2 §17) : changement majeur, hors accord actuel.
- Aucun écouteur de scroll non passif, aucun `requestAnimationFrame` permanent.

### Validation attendue (P1)

Sur la prochaine APK (sur le « go » du fondateur), comparer sur **son** téléphone,
avant/après, le défilement de : secteurs, formats, pass, questions, pays.
Critère : geste « iPhone/Samsung » perçu, sans aucun changement visuel à l'arrêt.
Retour arrière trivial si besoin : retirer le bloc §18 de `touch.css` et le bloc
fluidité du pont (aucune donnée, aucun écran n'en dépend).

### Bouton de test « montage »

Rappel strict (§16) : l'injection « Refaire un montage (test) » /
« Utiliser mes 4 scènes (test) » a été **retirée du pont** ; `syncTestLot` ne fait que
nettoyer d'éventuels restes. Aucun bouton de réessai n'existe sur les écrans du
commerçant ; le seul bouton conservé est « Fin d'abonnement (test) », demandé
explicitement par le fondateur pour tester vite (< serveur).

## 19. Langage commerçant du moteur — correction du 25/12/2026 (aucun « réessai », aucun échec)

Correction explicite du fondateur sur ma formulation précédente (« réessayer la même
création redonne la même sélection ») : **chez nous, il n'y a pas de création à
réessayer.** La logique exacte, telle qu'elle doit être décrite et vécue :

- Tu prends un parcours, tu le termines → **ta vidéo est réussie et enregistrée**.
  Elle ne revient plus te déranger.
- Tu prends un **autre** parcours → l'algorithme enchaîne avec le **débit propre du
  gabarit choisi** (§18 du 25/12 : compteur de montage et compteur de musique par
  gabarit, indépendants).
- Le temps de rendu dépend du téléphone : c'est lui qui donne le rendu final,
  toujours terminé, toujours enregistré.
- **Aucun échec n'est présenté au commerçant**, aucun bouton « réessaie » n'existe
  sur ses écrans (le seul bouton de reprise est « Recommencer une nouvelle
  publicité », une nouvelle création, pas une réparation).

Les mots « échec technique → réessai automatique d'un palier plus léger » du §14
décrivent une **protection interne invisible du moteur** (qualité adaptée si le
téléphone étouffe, intégrité de la sélection si le processus est coupé) : elle ne
produit jamais d'écran, de message ni de bouton pour le commerçant, et ne doit plus
être présentée comme un « réessai ». Le vocabulaire officiel de la cartographie est
celui ci-dessus : *parcours terminé → vidéo enregistrée → parcours suivant*.

## 20. Architecture titre « motion » + icônes lecture/pause — 25/12/2026

Retour fondateur sur captures annotées (écran « Écoute bien », en-tête des secteurs) :
l’architecture graphique validée ensemble doit être **la même partout**, et le bouton
d’écoute doit montrer **comment l’utiliser**.

- **Grammaire titre unique** (référence fournie par le fondateur : pastille claire
  orange avec icône, titre navy très gras, mot-clé en **bande orange** texte blanc) —
  déjà en place sur les présentations (`.vv-hl`), maintenant généralisée :
  - *Écoute bien* (`style.css` + `preview.js`) : pastille « TON MODÈLE » avec icône
    casque, titre « Écoute **bien** » dont le mot-clé est en bande orange
    (`.hero-title-hl`, même patron que `.vv-hl`), description en 22px Roboto 500
    bleu `#16399B`.
  - *Parcours* (`parcours.js` + `parcours.css` + `style-secteurs-proposition.css`) :
    la pastille `#banner` affiche une icône boutique + le texte (rendu en
    `innerHTML` contrôlé, textes internes uniquement), fond clair `#FFF1E3`,
    bordure `#FFD9B8`, texte `#E85D04` — y compris sur les secteurs, où une
    ancienne proposition l’avait réduite à un texte nu. Le mot-clé du titre
    (`.highlight`) devient une bande orange texte blanc (spécificité `(0,2,1)` +
    `!important` pour dépasser l’aplatissement historique de `style-global`),
    titre secteurs en `clamp(34px,9vw,42px)` Roboto 800. Les variantes de la
    pastille « blue » (spécialités) restent bleues en fond clair.
- **Bouton d’écoute qui s’explique** (`preview.js`, `presentation.js`, CSS des deux
  écrans) : au repos, icône haut-parleur ; **pendant la lecture, icône pause**
  (deux barres — toucher pour arrêter) avec les barres animées et le libellé
  « En écoute… » ; **en pause, triangle lecture** (toucher pour continuer) avec le
  libellé « Continuer l’écoute ». Fin de lecture : retour à l’état initial.
  Le geste est le même qu’avant (un appui lecture/pause), seule l’icône apprend
  désormais l’action à l’utilisateur.
- Simulateur resynchronisé (9 fichiers) ; miniatures recapturées : i0–i5
  (formats beauté), i305/i306 (écoute), i317–i320 (secteurs/spécialités),
  `avant.secteurs` et `avant.montre`.

## 21. Écran langue en grosse police + barre audio cliquable — 25/12/2026

Retour fondateur sur captures annotées (premier écran « Choisis ta langue »,
présentation Commerce) : le petit texte de l’écran langue est « interdit » —
c’est la première chose que la personne voit ; et sur le lecteur audio, la
personne doit pouvoir **aller où elle veut** (avancer vers la fin, revenir
en arrière) en touchant la barre.

- **Cause prouvée du petit texte langue** : `assets/style-global-vitrine.css`
  (`p{font-size:14px}`) est chargé **après** `etapes/etapes.css` et écrasait
  le paragraphe à 14px.
- **Correction langue** (`etapes/etapes.js` + `etapes/etapes.css`) : la phrase
  devient `.lang-note` en Roboto **22px/600 bleu `#16399B`** (`!important`
  ciblé sur `[data-view="langue"]` seulement), et le mot-clé du titre passe
  en bande orange `.lang-hl` — même grammaire qu’en §20. Police calculée
  vérifiée dans le navigateur : 22px/600, `rgb(22,57,155)`.
- **Barre de progression cliquable** (les deux lecteurs sur mesure de la
  maquette — vérifié par recherche `playFill`/`syncPlayTime` sur tout SRC :
  `preview.js` « Écoute bien » et `presentations/presentation.js`) :
  `pointerdown` + glisser (`pointermove`/`pointerup`) pose
  `currentTime = ratio × duration`, pendant la lecture comme en pause ;
  zone de toucher 28px, barre visible inchangée (8px) ; clavier : curseur
  ARIA (`role=slider`), flèches ±5s, Début/Fin ; classe `is-seeking` coupe
  la transition du remplissage pendant le glisser. Aucun autre lecteur
  sur mesure n’existe dans la maquette.
- **Prérequis serveur déjà en place dans l’application** : `AssetWebRequestHandler`
  sert les MP3 en HTTP 206 avec plages d’octets (`isAudio → buildRangePayload`),
  donc sauter dans l’audio fonctionne sur le téléphone. La preuve navigateur
  a dû doter le serveur de test local du même comportement (206) : sans
  plages, Chromium repart au début au lieu de sauter.
- **Preuves navigateur mesurées** : présentation Commerce (41s) — clic à 75 %
  → 31,7s, clic à 15 % → 6,8s (libellé `0:06 / 0:41`) ; « Écoute bien » —
  clic à 60 % → 8,3s, clic à 20 % → 3,1s. Captures :
  `docs/engineering/apercus/langue-grosse-police-2026-12-25.png`,
  `docs/engineering/apercus/presentation-barre-cliquable-2026-12-25.png`.
- Simulateur resynchronisé (6 blocs `vf`) ; 14 miniatures recapturées
  (i301/i302 langue, i313–i316 + i144–i149 présentations, i305/i306 écoute).

## 22. Personnage d’accueil animé — 25/12/2026

Retour fondateur (capture annotée : zone **vide** au-dessus du titre de
l’écran « Écoute d’abord la présentation ») : mettre un personnage — un homme
bien fait, professionnel, les mains sur la rambarde vers la partie écoute —
avec une animation en boucle discrète qui impressionne le commerçant sans
bouger les textes ni les boutons. Cause de la zone vide : l’écran ne contenait
plus que `.intro-space{display:none!important}` (anciennes compositions
retirées) ; les règles CSS `.intro-art*` historiques sont des vestiges
inoffensifs — cette décision « aucune illustration, ni personnage » est
**renversée sur instruction expresse du fondateur** ce jour.

- **Choix technique (décidé ensemble)** : pas de Lottie (aucun asset vectoriel
  fiable à produire) — **3 cadres photo réalistes générés du même homme**
  (base : avant-bras et mains croisées sur la rambarde, sourire vers la
  caméra ; clignement : yeux fermés ; bienvenue : une main levée ouverte,
  tête légèrement inclinée), recadrés au même ratio 1.80 en WebP 1000px
  (`etapes/assets/welcome-man.webp` 47 798 o, `welcome-blink.webp` 45 950 o,
  `welcome-wave.webp` 45 140 o), superposés en couches et fondus en CSS.
- **Boucle de 9 s** (`etapes/etapes.css`) : apparition en douceur (0,8 s),
  respiration discrète ±4px (4,6 s alternée), clignements naturels vers
  3,2 s et 6,3 s, signe de bienvenue en fondu vers 6,8–8,7 s. Le personnage
  (`.welcome-art`, pleine largeur sous le logo) est un élément indépendant :
  `.intro-chip`, le titre, le texte, la carte audio et les boutons sont hors
  de son flux d’animation. `prefers-reduced-motion` coupe la boucle (image
  de base seule), et la suspension d’animations pendant le défilement de §18
  (`.vv-scrolling`, globale) s’applique aussi à lui.
- **Alignement §20 sur le même écran** : le mot-clé « la présentation » du
  titre devient une bande orange texte blanc (un `!important` ciblé remplace
  l’aplatissement historique `h1 span` de `style-global` sur cet écran
  seulement) et la pastille « Environ 1 minute » passe en 17px.
- **Preuves navigateur mesurées** : clignement naturel atteint (opacité 1)
  vers 2,9 s pendant un cycle complet sondé ; signe de bienvenue à opacité 1
  en attente naturelle à 7,9 s. Captures `docs/engineering/apercus/`
  `accueil-personnage-2026-12-25.png` (base), `…-clignement-…`, `…-bienvenue-…`.
  Test phase1 mis à jour (assertions `.welcome-art` = 3 cadres).
- Simulateur resynchronisé : blocs `etapes.js`/`etapes.css` réécrits + 3
  nouveaux blocs `vf` pour les WebP du personnage ; miniatures i299/i300 et
  `avant.accueil` recapturées.

## 23. Personnage détouré, petit, boucle rapide de 4 s — 25/12/2026

Retour fondateur sur la version §22 : enlever l’arrière-plan (blanc, comme la
page), rétrécir le personnage et le poser sur la zone « Environ 1 minute »,
animation rapide — en 3–4 secondes la scène est terminée (il cligne des yeux,
il fait la main), fini l’attente.

- **Trois nouveaux cadres générés** du même homme sur **fond blanc pur, sans
  rambarde** : base (avant-bras croisés au bord inférieur du cadre), clignement
  (yeux fermés), bienvenue (main levée, autre avant-bras au bord inférieur).
  Détourage par clé de luminance sur le blanc (alpha adouci entre 205 et 246),
  puis normalisation sur un canvas commun 1420×1007 **aligné sur le visage**
  détecté (peau du haut du cadre, échelles ≈1,0) — les cadrages sources
  diffèrent entre poses. WebP avec alpha : 75 622 / 69 954 / 80 032 o
  (coins vérifiés à alpha=0).
- **Affichage** : `.welcome-art` en `min(240px,64vw)` centrée, fond transparent
  (= fond de page), `margin-bottom:-16px` pour que les avant-bras reposent sur
  le bord supérieur de la pastille « Environ 1 minute » (z-index au-dessus).
  Le grand bloc photo pleine largeur de §22 et son fondu inférieur sont
  remplacés.
- **Boucle rapide de 4 s** : apparition 0,55 s (une fois) ; clignement en fondu
  entre 26 % et 34 % (≈1,2 s) ; signe de bienvenue entre 48 % et 94 %
  (opacité pleine 54–86 %, ≈2,2–3,4 s), pendant lequel la couche de base passe
  à opacité 0 — la pose tête inclinée prend le relais sans jamais montrer de
  personnage dédoublé. La respiration lente de §22 est supprimée.
  `prefers-reduced-motion` coupe toute la boucle avec une règle dédiée à la
  couche de base (elle ne peut jamais disparaître seule).
- **Preuves navigateur** : cycle sondé de 100 ms en 100 ms — clignement vu à
  opacité >0,9 et bienvenue vue à opacité 1,00 dans le même cycle de 4 s ;
  captures `accueil-personnage-2026-12-25.png` (base), `…-clignement-…`,
  `…-bienvenue-…` régénérées, un seul personnage par capture.
- Simulateur resynchronisé : `etapes.css` + les 3 WebP détourés (blocs
  b398–b400) ; miniatures i299/i300 et `avant.accueil` recapturées.

## 24. En-têtes formats/spécialités harmonisés — 25/12/2026

Retour fondateur (captures annotées des écrans formats commerce/restauration
et spécialités beauté) : la mise en page des secteurs validée (§20) doit être
la même partout — couleurs, grosseur, jolie présentation. Diagnostic mesuré
avant correction (`/tmp/diag24-*.png`, navigateur 390×844) :

- **Spécialités / formats-beaute** (`parcours/`) : la pastille `#banner` était
  une barre rectangulaire transparente à bordure fine — la règle globale
  `.banner{background:transparent!important;padding:0!important}` +
  `palette-vitrine` écrasaient la pastille §20 (chargée avant elles), ne
  laissant que la bordure. Le titre des spécialités n’avait aucun mot-clé
  (variable `highlight` absente pour cette vue).
- **Formats commerce/restauration** (`formats/`, application distincte qui ne
  charge pas `parcours.css`) : `.vv-sector` et le `span` du titre étaient
  aplatis en texte orange nu 14px par `style-global` (chargé après
  `formats.css`) ; le sous-titre `.vv-subtitle` était en ~14px.

Corrections (même grammaire §20 partout) :

- `parcours/parcours.css` : pastille imposée en `!important` à spécificité
  supérieure (`.page[data-view] .banner`, variante `.blue` bleue claire pour
  spécialités/formats-beaute), bande orange du mot-clé resserrée
  (`display:inline-block!important`). Les secteurs gardent leurs règles
  dédiées de `style-secteurs-proposition.css` (mêmes valeurs, chargées après).
- `parcours/parcours.js` : la vue spécialités reçoit son mot-clé
  (« spécialité ? » / « specialty? ») et l’espace avant le span
  (`view!=='formats-beaute'` ; formats-beaute garde sa marge historique).
- `formats/style-modeles-proposition.css` (chargé en dernier sur cet écran) :
  pastille claire orange avec icône boutique (ajoutée dans `formats.js`,
  même SVG que le parcours), bande orange pleine du mot-clé, sous-titre en
  19px bleu `#2A4A8F`, pastille ancrée à gauche en paysage.
- Les écrans de présentation (`.vv-hl`, pastille catégorie) étaient déjà la
  référence et sont inchangés ; vérifiés par capture.

Preuves : `docs/engineering/apercus/{specialites,formats-beaute,
formats-commerce,formats-resto}-en-tete-harmonise-2026-12-25.png`.
Simulateur resynchronisé (`parcours.css`, `parcours.js`, `formats.js`,
`style-modeles-proposition.css`) ; 14 miniatures recapturées
(i317–i320, i0–i5, i293–i296).

## 25. Audit « aucun petit texte » — description Écoute bien enfin en 22px — 25/12/2026

Retour fondateur (capture annotée) : la description « Écoute les explications
sur le modèle choisi. » est encore petite ; exigence — **plus aucun petit
texte dans Vitrine Vidéo, partout**.

- **Cause prouvée** : dans `style.css`, l’ancienne règle
  `.hero-new p#hero-description{font-size:15px}` (spécificité **1,1,1**) battait
  les règles §20 et Roboto `.hero-new #hero-description` (**1,1,0**),
  quelle que soit leur position. La règle §20 (22px) ne s’appliquait donc
  jamais : police calculée mesurée à **15px/400 #071558** avant correction.
  Leçon appliquée : toute correction de police est désormais vérifiée par
  `getComputedStyle` dans le navigateur, pas seulement à l’œil.
- **Correction** : `.hero-new p#hero-description` imposée en
  **22px/600 bleu `#16399B` en `!important`** (même spécificité 1,1,1 +
  importance), `max-width:340px`. Mesure après : **22px/600/rgb(22,57,155)**.
- **Audit des autres textes lisibles** (mesures navigateur 390px avant →
  après) : sous-titres de présentation 19px ✓ déjà conformes ; lead secteurs
  19px ✓ ; sous-titres formats 19px ✓ (depuis §24) ; phrase langue 22px ✓
  (depuis §21). Restants corrigés dans ce lot :
  - horodatages des deux lecteurs audio : 13px → **16px** (`style.css`,
    `presentations/presentation.css`) ;
  - textes d’avantages de l’écran abonnement (`.abo-benefits p`) :
    ≈14,4px → **17px** ; `.pass-note` → 16px ; `.abo-kicker` → 13px ;
    `.chip` → 14px ; `.info-card p` → **17px** mesuré ;
    `.audio-error` → 16px (tous dans `etapes/etapes.css`).
  Les micro-libellés purement décorrélés du contenu (numéros de cartes,
  drapeaux en paysage compact) restent petits par construction et ne portent
  aucune information à lire.
- **Preuves** : `docs/engineering/apercus/ecoute-bien-grosse-police-2026-12-25.png`
  (description 22px en pause d’écoute), `abonnement-grosse-police-2026-12-25.png`
  (avantages en 17px, mise en page intacte, écran défilant comme avant).
- Simulateur resynchronisé (`style.css`, `presentations/presentation.css`,
  `etapes/etapes.css`) ; miniatures i305/i306, i280/i281 et `avant.montre`
  recapturées.

## 26. Audit pré-compilation complet — 25/12/2026 (compilation non lancée)

Après validation à 100 % du fondateur, vérification intégrale avant tout
lancement — compilation **non** déclenchée, en attente du « go » explicite.

- **Vérification officielle complète : PASS** — 29 liens / 29 écrans /
  11 gabarits, tous les tests (phase1/2, remediation, visibility, resume &
  scenes, answers, restart & display, `npm test`), APK estimée
  101 637 302 o (< 110 000 000). Seuls points ouverts : SIGNING (production)
  et INTERNET (serveur) — connus et assumés.
- **Cohérence des copies** : SRC == produit (459 fichiers, 0 écart via
  `sync_mockup_to_product.py`) ; simulateur == SRC (392 fichiers réels du
  `vf`, 0 écart ; les 17 entrées `__final/*.mp4` sont les vidéos virtuelles
  de la simulation). Aucun `[skip ci]` dans le commit de tête.
- **Moteur revérifié dans le code** : rotation montage **et** musique par
  gabarit (`RenderRotationCoordinator` par `targetTemplateId`, ≥12 empreintes
  distinctes, slot 1 natif ; `SharedMusicCycle` par `target_template_id`) ;
  commit atomique après rendu vérifié uniquement (SHA final + 4 prises) ;
  crédits test `LocalTestEntitlementStore` (`flow/`, départ 3,
  `resetGiftCredits`, `expirePass`) ; progression de rendu poussée en continu
  au pont, vidéo résultat servie en HTTPS local avec plages d’octets 206 —
  les trois défauts de `test-d6bdd01` restent corrigés (§16).
- **Bouton test fin d’abonnement présent** (`syncTestPassEnd` du pont,
  visible quand un Pass est actif hors écran résultat, `expirePass` natif) —
  conservé jusqu’à l’arrivée du serveur réel, comme demandé.
- **Audit langage commerçant (§19)** : trouvé et **retiré** le bouton
  « Réessayer le montage » (`#render-retry`) des écrans résultat et aperçu
  démo, ainsi que sa ligne dans `resultat.js` — il n’était visible que sur
  l’état d’erreur interne, jamais sur un parcours réussi, mais sa présence
  contredisait §19 ; le handler du pont devient inaccessible. Restent
  légitimes et inchangés : « Réessayer » de l’écran hors-ligne (reconnexion)
  et de l’écran d’activation non confirmée (paiement). Aucun
  « Refaire un montage (test) » dans le produit.
- **Corrections gardées revérifiées** : photos de présentation dans l’APK
  (`REQUIRED_ASSETS` du vérifieur) ; lecteur sur mesure pause + barre
  cliquable (§21) ; fluidité §18 (`hardwareAccelerated="true"`,
  `.vv-scrolling`) ; personnage d’accueil (§§22–23) ; en-têtes harmonisés
  (§24) ; aucun petit texte (§25, 22px mesuré).
- **Compilation — chrono annoncé à partir de runs réels GitHub** :
  `test-827649d` = 10 min 06 s ; `test-d6bdd01` (25/12, 09:28→09:40 UTC)
  = 12 min 30 s. Annonce au fondateur : **≈13 minutes maximum**.
  Déclenchement au « go » via `.github/ASSEMBLY_REQUEST` (push), comme les
  fois précédentes — jamais de push ordinaire.

## 27. Retour téléphone 25/12 (APK d020f69) : diagnostic complet, corrections locales, aucune compilation

Retour du fondateur après installation de l'APK `test-d020f69` : l'accueil
animé est validé, mais trois défauts sont signalés (avec captures annotées).
Consigne : **pas de compilation**, comprendre d'abord, corrections ensuite.
Diagnostic prouvé dans le code + mesures navigateur (411×915, 411×800,
360×740), correctifs appliqués en local, vérification complète relancée.
**Aucune compilation lancée** : la suite se fera selon la méthode que le
fondateur définira.

- **« Passer au montage » sans effet, vidéo figée (critique)** — cause :
  au clic sur la 4e scène, le natif arrêtait le lecteur puis demandait le
  lancement à la page Web cachée derrière l'overlay
  (`window.vitrineParcours.requestRender()` en JS). Cette chaîne avait
  plusieurs sorties silencieuses sans aucun passage à l'écran de montage :
  ancien rendu « en attente » restauré depuis l'essai précédent (le pont
  renvoyait l'ancien identifiant sans rien émettre), réponses ou prises
  jugées incomplètes (navigation de la page cachée), rejet natif sans
  rappel visible. Correctifs : (1) le pont accepte un appel forcé
  (`requestRender(true)`) qui ignore l'ancien rendu restauré ; (2) garde-fou
  natif dans `MainActivity.onAcceptCurrentScene` — si l'overlay de
  vérification est toujours affiché 1,5 s après l'appel, le natif lance
  directement le montage depuis la session validée (le lancement direct
  termine déjà jusqu'à l'écran résultat : `showFinalResult` sans
  identifiant d'hôte est géré). Même garde-fou sur le bouton natif de
  relance d'erreur de montage. Aucun crédit n'est réservé au démarrage du
  montage (la réservation ne concerne que sauvegarde/partage), donc le
  lancement direct ne change aucune règle métier.
- **Haut d'écran qui « traverse » sous l'horloge (secteurs)** — cause : la
  bande blanche au-dessus de l'en-tête collant était une ombre portée
  (`box-shadow` négative dans `touch.css`) ; sur téléphone lent elle se
  repeint en retard pendant le défilement, le contenu apparaît brièvement
  dans la bande sous la barre d'état puis la zone se repeint (« trou »).
  Correctif : vraie surface blanche en pseudo-élément `::before` liée à
  l'en-tête collant (même géométrie, aucune ombre) ; l'ombre de l'écran de
  chargement ne garde que son élévation. Le décor orange ancré en haut à
  droite (design validé le 23/12) est inchangé. Mesuré navigateur : ombre
  de bande = `none`, `::before` absolu blanc, en-tête toujours collé.
- **Écrans qui défilent alors qu'ils tiennent (Écoute bien, présentation)**
  — cause : débordements réels mesurés avant correctif (Écoute bien :
  19 px à 411×800, 69 px à 360×740 ; présentation : 50 px à 360×740) et
  aucun verrou : le moindre glissement déplaçait tout l'écran et cachait
  les commandes audio. Correctifs : (1) `touch.js` pose `.vv-fit-locked`
  (défilement document verrouillé) quand le débordement mesuré est ≤ 2 px,
  revérifié au redimensionnement, à l'orientation, aux chargements, aux
  touches et aux apparitions de contenu (barre audio) ; quand l'écran est
  réellement trop court, le défilement revient. (2) Compression des écrans
  audio sous 821 px de hauteur (photo en `clamp(...dvh)`, espacements
  resserrés ; pastille de présentation recalée sur la photo compressée) —
  inchangé dès 821 px, design validé préservé. Même traitement discret
  pour langue/accueil. Mesuré après correctif : débordement 0 px et
  verrouillé à 411×915, 411×800 et 360×740, **barre audio affichée
  comprise** ; les listes longues (secteurs) restent défilantes.
- **Sélection bleue au toucher long sur la barre audio** — cause : les
  pistes de progression (divs `role=slider`) n'avaient ni
  `-webkit-tap-highlight-color` ni protection propre ; le surlignage bleu
  par défaut d'Android s'affichait pendant le glisser. Correctif dans
  `touch.css` : surbrillance transparente, `user-select:none`,
  `-webkit-touch-callout:none`, `touch-action:none` sur les barres audio,
  et `::selection` transparent partout. Mesuré : surbrillance
  `rgba(0,0,0,0)`, sélection `none`.
- **Preuves** : `docs/engineering/apercus/{ecoute-bien,presentation}-
  verrouillee-2026-12-25.png` (411×915, design inchangé) et
  `...-hauteur-courte-2026-12-25.png` (360×740, tient avec barre audio).
  Simulateur resynchronisé (blocs style.css, presentation.css,
  etapes.css, touch.css, touch.js vérifiés par décodage ; miniatures
  inchangées, le viewport miniature 390×844 n'active pas les
  compressions). Empreintes des tests ré-épinglées (phase1 JS +
  androidTest). Vérification officielle complète relancée en local.

### Amendement maquette — captures image-82, image-83 et image-88 (sans compilation)

Les captures ont été revues et les comportements ont été mesurés dans Chromium,
avec des marges système simulées de 24 px. Le verrou était mesuré pendant que
`overflow:hidden` était actif et la barre audio passait de `display:none` à
`display:flex`, ce qui pouvait déplacer le bouton de 36 px. La correction limite
est dans `assets/touch.css` et `assets/touch.js`, dans la maquette source et sa
copie produit :

- le débordement est mesuré après retrait temporaire de `.vv-fit-locked`, puis le
  verrou est réappliqué seulement si l'écran tient réellement ;
- un écran verrouillé utilise un en-tête relative, pour ne pas doubler la marge
  haute dans le WebView ; les listes longues comme les secteurs restent défilantes ;
- les barres audio masquées gardent leur place avec `visibility:hidden`, sans
  déplacer le bouton ni « Suivant » à l'apparition de la progression ;
- `::selection` et `::-moz-selection` sont des règles séparées, et tous les
  descendants des deux barres conservent la protection tactile.

Mesures après correction à 411×915 et 360×740 : coordonnées du bouton identiques
avant/après lecture sur « Écoute bien » et la présentation, en-tête des secteurs
à 24 px pendant le défilement, sélection transparente. Les MP3 validés existants
sont toujours ceux référencés ; aucun son nouveau n'a été généré. Un balayage de
11 routes à deux formats ne trouve aucun écran verrouillé avec débordement réel.
Ces mesures valent pour la maquette dans Chromium, pas pour une preuve sur
téléphone réel. Les contrôles `test_v17_remediation_contract.js` et
`verify_vision_guardrails.py` (49 contrôles) sont verts.

## 28. Audit reverse complet 25/12 : cartographie vision, code relu, simulation rejouée — aucune compilation

À la demande du fondateur (« pas de go compilation, d'abord le fond »),
audit complet en trois temps, documenté dans
`docs/engineering/CARTOGRAPHIE_COMPLETE_REVERSE_FR.md` :

- **Cartographie reverse** : logique complète attendue (moteur, 4 scènes,
  champs des 11 gabarits, parcours écran par écran, crédits, reprise,
  serveur, design/fluidité) écrite depuis la vision, puis relue contre le
  code actuel chemin par chemin.
- **Audit GitHub croisé** : essai 6 annulé par motif de commit
  (`[skip ci]` / étiquette) → règle de message écrite ; essai 7 sélecteur
  périmé → sélecteurs revérifiés ; 7b rapport illisible (`EOF`) →
  annotations job 3 ; 7c renderer tué → handler + recréation ; 7d mes
  erreurs de compilation Kotlin → relecture de diffs + limite assumée
  (pas de Java local) ; 7e succès. Chrono : run réussi ≈ 12 min, relance
  ≈ 10–12 min — les deux chiffres seront toujours annoncés avant un go.
- **Parités vérifiées ce jour** : champs des questions ↔ clés moteur pour
  les 11 gabarits (alias compris, `questions-v10.js` vs
  `answer-slot-maps` 110 entrées) ; Roboto calculé partout côté Web
  (mesures navigateur) ; aucun appel réseau parasite (seul branchement
  serveur futur : `GET /v2/support`) ; crédits débités à la sortie
  confirmée uniquement, jamais à l’échec.
- **Corrigé ce jour (local, aucune compilation)** : bouton natif
  « Réessayer le montage » supprimé au profit de « Quitter » (retour à la
  vérification scène 4, scènes gardées ; textes sans langage
  d’échec/réessai ; le garde-fou de relance du §27 est retiré avec lui) ;
  acquittements avec réessais sur les rappels Web critiques
  (`goToSceneGuide`, fin de capture beauté, envoi du résultat final ×2
  chemins). Simulation complète rejouée au navigateur (langue → accueil →
  secteurs → présentation → formats → Écoute bien, audio réel, zéro erreur
  console) avec les sélecteurs exacts du test instrumenté.
- **Restant fragile assumé** (détail §11 de la cartographie reverse) :
  compilation Kotlin non vérifiable ici ; écrans natifs en Poppins contre
  la règle Roboto (à trancher) ; FPS téléphone non mesurés ; artefacts
  GitHub illisibles depuis le sandbox. **Aucune compilation lancée** :
  la suite attend la méthode et le « go » du fondateur.

## 29. Deuxième passe d’audit 25/12 : trajet complet de chaque vidéo, 222 contrôles paquets, résidus supprimés — aucune compilation

À la demande du fondateur : revérification encore plus détaillée, sans
compilation. Chaque vidéo reçue de la caméra a été retracée de bout en
bout, le code a été relu contre la cartographie reverse, les écrans et
boutons annulés encore présents ont été effacés, et les erreurs passées
restent inscrites ci-dessous pour ne plus jamais se reproduire.

- **Trajet caméra → montage → écran final (relu en entier)** :
  `CameraXSceneRecorder` écrit `<sceneId>_take_<millis>.mp4` dans le
  dossier de la session (arrêt auto à la durée cible plus marge
  d’amorçage, garde-fou temps dépassé) → `onRecordingFinished` →
  `SessionLifecycleManager.onSceneRecordingCompleted` (empreinte déjà
  consommée refusée) → écran de vérification natif → validation par
  `SceneCaptureValidator` (fichier réel, piste vidéo, durée ≥ requise
  moins 150 ms de tolérance sauf queue gelée autorisée, géométrie
  portrait 480/720 px et ratio 0,52–0,68) → `acceptScene` persiste
  prise, durée, SHA-256 et identifiant
  `capture-<création>-<scène>-<sha16>` dans le checkpoint →
  `buildVerifiedRenderInputs` revérifie session, prises validées et
  empreintes non consommées → rendu Media3/OpenGL →
  `onRenderSucceededAndVerified` (fichier final existant et publié,
  nouvelle identité de création) → vidéo servie en HTTPS local avec
  plages 206 → `showFinalResult` acquitté avec réessais (§28) → écran
  résultat avec la même `<video>` ; le bouton **agrandir** bascule
  `.is-full` (CSS, aucune recharge) et émet
  `vitrine:result-fullscreen` → `setVideoFullscreen` natif masque les
  barres système. Même mécanisme côté vérification
  (`vitrine:review-fullscreen`).
- **Clic « Passer au montage »** : validation scène 4 → appel forcé
  `requestRender(true)` (ignore un ancien rendu restauré) + garde-fou
  natif 1,5 s qui lance le montage directement depuis la session
  validée si la page cachée n’a rien démarré (§27) + acquittements
  (§28). **Nouvelle sortie silencieuse trouvée et fermée ce lot** :
  `acceptScene` lève quand le validateur refuse la prise ; le clic
  attrapait l’exception nulle part et le lecteur était relâché avant
  l’appel (plantage ou écran figé sans explication). Correctif :
  lecteur relâché seulement après acceptation réussie ; sur refus,
  message clair FR/EN selon le code (`CAPTURE_DURATION_TOO_SHORT`,
  `INVALID_CAPTURE_GEOMETRY`, défaut) et retour possible à « Refaire »
  pour la scène en cours. Même protection aux deux arrivées
  `onRecordingFinished` (fichier supprimé, retour au guide de la
  scène, aucun plantage). Le validateur lève avant toute mutation
  d’état, donc la prise en attente reste intacte après un refus.
- **Pourcentage exact** : progression poussée en continu par l’hôte ;
  le pont refuse toute valeur inférieure à la précédente et tout
  100 % pendant le rendu ; l’écran de montage affiche la vraie
  progression puis l’écran résultat reçoit 100 % avec la vidéo — plus
  aucun « — % » figé.
- **Musique et montage, débits séparés par gabarit** (confirmés dans
  le code) : montage par `targetTemplateId` uniquement (slot 1 natif,
  plans donneurs dans l’ordre du registre, au moins 12 empreintes
  distinctes exigées, commit atomique après rendu vérifié : SHA final
  + 4 prises) ; musique par gabarit/paquet/durée via
  `MusicCatalogueRegistry.eligiblePool` puis `reserveMusic` — pool
  vide = blocage explicite interne, jamais une piste inventée.
- **Paquets des 11 gabarits** : script de contrôle rejouant les
  règles du chargeur réel (chemins par défaut et replis par gabarit :
  contrat/`montage/partition.json`, formulaire, guide, schéma de
  commande, audio, versions manifeste/catalogue/partition identiques,
  4 scènes, couleurs hex ou rgb, effets ou étalonnage/raccords selon
  le gabarit, polices présentes — forme fichier→SHA-256 ou rôle→
  fichier — et éléments musique/audio). Résultat : **222 contrôles,
  0 échec**. Le repli polices moteur (DejaVu embarqué) couvre le
  gabarit dont le paquet ne contient pas de fichier de police
  (Commerce T2, chemin de police vide côté chargeur). Le chargeur
  réel a en outre été exercé sur émulateur GitHub (job appareils,
  Essai 7e vert).
- **Crédits / Pass / bouton de fin** : réservation par vidéo au
  premier enregistrement ou partage, débit unique seulement à la
  sortie confirmée (`finishOperation` idempotent), jamais au montage
  ni à l’échec. Le bouton test « Fin d’abonnement » n’apparaît que
  si un Pass est actif hors écran résultat et sur les builds de test
  (`syncTestPassEnd` → `expireTestPass`) — conservé jusqu’au serveur
  réel, comme demandé. **Lot de test** : aucun bouton visible ;
  `syncTestLot` supprime même tout ancien élément, et les scènes du
  testeur sont conservées automatiquement après la scène 4.
- **Résidus annulés supprimés ce lot** : l’ancienne action interne
  de réessai du montage (`requestRenderRetry`, action
  `render-retry`, export public du pont) et ses trois sélecteurs CSS
  morts `#render-retry` (palettes, style global, résultat) ont été
  retirés de la source validée, de la copie produit (4 fichiers
  resynchronisés) et du simulateur (3 blocs réécrits et vérifiés par
  décodage). Le champ natif `rndRetryBtn` devient `rndQuitBtn` (il
  affiche « Quitter » depuis §28). Les deux tests JS qui appelaient
  encore l’ancienne API utilisent maintenant `requestRender(true)`
  (la demande forcée déjà utilisée par le natif). Recherche finale :
  aucun `requestRenderRetry`, `render-retry` ou `rndRetryBtn` dans la
  source, le produit, le Kotlin ni les tests. Les archives
  historiques et la copie de référence (non livrées dans l’APK) sont
  inchangées : ce sont des archives, pas du code produit. Restent
  légitimes et inchangés, car hors montage : « Réessayer » de la
  reconnexion hors-ligne, de l’activation de paiement non confirmée,
  de la lecture audio, du support indisponible, de la reprise
  d’écran et de la permission caméra.
- **Lisibilité native** : les phrases natives encore sous 16sp sont
  relevées à 16sp (note de validation déjà corrigée, étape du montage,
  détails de l’encadré d’erreur interne, résumé de vérification,
  carte de confirmation de suppression). Les micro-libellés
  (badges, chronomètres, ratio « 9:16 ») et les boutons en pastilles
  fixes restent comme validés sur téléphone, même logique que les
  micro-libellés exemptés au §25 côté Web.
- **Erreurs passées — inscrites pour ne pas les refaire** : motif de
  commit qui annule le run visé (jamais de `[skip ci]` ni d’étiquette
  de version dans un commit de déclenchement) ; test d’émulateur au
  sélecteur périmé (Essai 7 : resynchroniser les sélecteurs dans le
  même lot que le visuel) ; rapports GitHub illisibles `EOF` (Essai
  7b : annotations du workflow) ; renderer WebView tué (Essai 7c :
  `onRenderProcessGone` + recréation) ; erreurs de compilation Kotlin
  du correctif lui-même (Essai 7d : relecture des diffs, la première
  compilation GitHub reste la preuve) ; regex de test fragile au nom
  d’une fonction (§28 : relire les regex avant tout renommage) ;
  confirmation « au point » sans preuve exacte interdite — chaque
  affirmation cite fichier, test ou mesure. Artefact de harnais prouvé
  : l’injection statique du pont dans la simulation ne s’exécute pas
  sur la page présentation ; les simulations utilisent l’injection
  dynamique, un clic sans effet dans le harnais n’est pas un défaut
  produit.
- **Preuves de ce lot** : simulation complète rejouée après retraits
  (langue → accueil → secteurs → présentation → formats → Écoute bien,
  audios réels, zéro erreur console) ; vérification officielle relancée
  et **PASS** (tous les tests JS, `npm test`, synchronisation
  maquette/produit, empreintes des paquets et catalogue musique ;
  APK estimée 101 638 727 o < 110 000 000 ; seuls points ouverts :
  SIGNING et INTERNET, assumés). **Aucune compilation lancée.**
- **Restant avant le « go »** (inchangé) : trancher Poppins natif vs
  Roboto partout ; compilation Kotlin non vérifiable dans cet
  environnement ; FPS téléphone non mesurés. Au « go », chrono annoncé
  en deux chiffres avant lancement : run réussi ≈ 12 min, relance
  ≈ 10–12 min.

## 30. Traçage de flux complet et conformité bouton par bouton — 25/12/2026 (compilation non lancée)

À la demande du fondateur : aller encore en profondeur, tracer le flux
exact de la vidéo filmée (émetteur → récepteur → travailleur à chaque
saut), vérifier chaque écran et chaque bouton contre la vision, et
supprimer tout ce qui n’est pas dans le parcours — y compris les
inventions de l’assistant. Document complet :
`docs/engineering/TRACAGE_FLUX_DATA_FLOW_FR.md`.

- **« Prise trop courte » : invention reconnue et retirée.** Le
  fondateur : la caméra se coupe toute seule au temps prévu, il n’y a
  pas d’alerte de durée pour le commerçant. Preuve d’alignement dans
  les 11 paquets : le chargeur refuse tout paquet dont la durée du
  guide diffère de la durée exigée par la partition
  (`CAPTURE_GUIDE_DURATION_MISMATCH`) ; l’enregistreur arrête à
  `cible + 250 ms` avec garde-fou à `cible + 3,5 s` ; tolérance codec
  150 ms. Commerce T1 filme 8/10/9/11 s pour 6/8/7/9 s conservées :
  jamais plus court. Les messages de validation ajoutés au §29 sont
  retirés ; un refus interne (impossible en parcours conforme) repart
  silencieusement au guide de la même scène. Le validateur moteur
  reste une garde interne du contrat paquet, invisible du commerçant.
- **Écrans caméra et police natifs : inchangés** (décision du
  fondateur ce jour). La question Poppins/Roboto du §11 de la
  cartographie est close : on laisse la police en place sur les
  écrans natifs.
- **Hors parcours supprimé du livré** : le dossier `inspection/`
  (outillage de développement orphelin : présent dans le produit,
  absent de la maquette source et du simulateur, atteint par aucun
  bouton) est supprimé ; `suite/exemple-questions-orange.html`,
  `scenes/index.html` et `previsualisation/index.html` (pages de
  proposition/index de la maquette, atteintes par aucune navigation)
  ne sont plus livrées dans l’APK (SKIP de synchronisation, comme
  `parcours-demo`). Garde-fou : `sync_mockup_to_product.py --check`
  signale désormais tout fichier livré absent de la source
  (`MOCKUP_PRODUCT_EXTRAS`) et la synchronisation supprime les
  orphelins. Livré : 456 fichiers, 0 orphelin, 0 manquant.
- **Langage commerçant nettoyé** : dialogue de reprise reformulé
  (« On reprend ton parcours… Reprendre », fini « a échoué /
  Réessaie ») ; texte de repli du montage aligné sur « Ton montage
  est en pause » (détails au journal seulement).
- **Chaque bouton conforme** : inventaire complet émetteur →
  récepteur → exécutant dans le traçage §2 (dispatch unique du pont,
  requêtes hôte corrélées, écouteurs natifs un par un). Aucun bouton
  mort dans le parcours ; les seuls « Réessayer » restants sont hors
  montage et légitimes (permission caméra, reconnexion, paiement,
  audio, reprise).
- **Preuves** : simulation complète rejouée verte après retraits
  (zéro erreur console) ; vérification officielle PASS (tous tests JS,
  `npm test`, synchronisation avec garde-fou, empreintes paquets,
  catalogue musique ; APK estimée 101 638 727 o ; blockers assumés
  SIGNING + INTERNET). **Aucune compilation lancée.**

---

## §31 — Passe 4 : 325 contrôles logiques + verrou connexion retiré des sorties

Batterie script contre le code livré réel (paquets 11×~20, caméra/session, Refaire, scène 4↔moteur,
rotation/cadres, sorties/crédits, boutons/parcours) : **325 contrôles, 0 échec** ; les 3 formulations
initiales du script revérifiées vraies au code. **Une correction** : `requestVideoSaveForHost` et
`requestVideoShareForHost` ne sont plus gatées par `hasValidatedNetwork()` (suppression de
`finishOffline` ) — Enregistrer (copie MediaStore vérifiée) et Partager (FileProvider + chooser)
fonctionnent dès l'appui, hors-ligne compris ; le serveur réglementera plus tard ;
`vitrineSupport.isOnline` reste le seul usage du signal réseau (support). INTERNET toujours absent
du manifeste. Aucune compilation (attente du « go »). Détail : `TRACAGE_FLUX_DATA_FLOW_FR.md` §6,
`CARTOGRAPHIE_COMPLETE_REVERSE_FR.md` §16.

Note passe 4 : `tools/test_v10_native_flow.js` échoue déjà sur le code d'origine (2 assertions
périmées : ordre crédit/réseau devenu sans objet après le retrait du verrou réseau des sorties,
et distance `privateContentUri`→`showFinalResult`) — signalé dans `TRACAGE_FLUX_DATA_FLOW_FR.md`
§6.6, à réécrire au lot tests suivant, hors périmètre assemblage.

---

## §32 — Correction fondateur : verrou Internet des sorties restauré (OUT-1 d'origine)

Décision du fondateur du 25/12, postérieure à `cf72100` : sans connexion Internet validée,
Enregistrer et Partager ne démarrent pas du tout (vidéo non sortie, zéro crédit, réservation
libérée) ; le serveur prendra le contrôle de ce verrou plus tard, et cette partie ne se modifie
plus d'ici là. Le garde `hasValidatedNetwork()` + `finishOffline` est donc restauré à l'identique
dans `requestVideoSaveForHost` et `requestVideoShareForHost` (diff vide par rapport à `95b6a23`),
OUT-1 et les versions de carte (1.3.0 / 1.19.1) sont restaurés. Cela remplace l'interprétation du
§31 ; le reste de la batterie passe 4 (325 contrôles) demeure valable. Aucune compilation.

---

## §33 — Garde-fou vision anti-erreur branché dans la vérification officielle

Nouveau gate `python3 tools/verify_vision_guardrails.py` ajouté aux `gate_commands` (13 commandes) :
chaque contrôle correspond à une erreur réelle rapportée au téléphone (registre E-01…E-17 dans
`GARDE_FOU_VISION_ANTI_ERREUR_FR.md`) — photos livrées, progression dès 0 % monotone, vidéo en
HTTPS local, aucun bouton réessai/réessai-test, lancement montage forcé + watchdog 1,5 s +
acquittements, bande haute réelle, fit-lock, anti-sélection, recréation WebView si rendu tué,
sélecteurs de tests à jour, aucun textSize natif < 16, aucune alerte « trop courte », verrou
Internet des sorties restauré et gelé (×2, ordre crédit→réseau), déclenchement par
`ASSEMBLY_REQUEST` seul, hors-parcours non livré, rotation par gabarit + vérification MP4 avant
commit. Le script imprime aussi la liste NON PROUVÉ SUR TÉLÉPHONE RÉEL (UI-2, UI-3, CAM-1, CAM-2,
OUT-1, OUT-2, SHOP-1, ADAPT-1) : toute annonce de fin doit la recopier. Règle permanente : nouvelle
erreur téléphone → entrée registre + contrôle AVANT toute correction déclarée terminée. Aucune
compilation (attente du « go »).

---

## §34 — Jalons verticaux M0→M5 + device_mark branchée (E-18)

Plan `MILESTONES_VERTICAL_SLICES_FR.md` : tranches verticales (parcours complet par périmètre),
portes bloquantes alignées sur les étapes existantes (`STAGES` test→shop→server, jobs 1–4 du
workflow qui vérifient avant de construire), liste NON PROUVÉ qui ne peut que décroître par
preuves téléphone nommées. Lot M1 : `DeviceMark` enfin branché — `MainActivity` lit
`Settings.Secure.ANDROID_ID` une fois, `LocalIdentityStore` persiste le SHA-256 (`device_mark`)
dans `identity.json` avec les deux identités (génération unique, restauration backup, upgrade des
anciens fichiers), `LocalFoundations.get` transmet le fournisseur. Aucune autre addition.
Garde-fou E-18 (41/41), test unitaire `deviceMarkIsStoredOnceWithTheIdentity` (CI job 2 au « go »),
diff Kotlin relu ligne par ligne (imports et API vérifiés un à un — leçon E-11), vérification
officielle relancée. Aucune compilation (attente du « go »).

---

## §35 — Harnais preuve moteur E-19 : fixtures maquette + 12 rendus réels au job device

Fixtures `engine-proof/beaute-t1/S1..S4.mp4` dans le dépôt ; `EngineProofInstrumentedTest`
(installe les 4 prises via le chemin du lot de test, appelle `VitrineRenderEngine.renderPackage`
12 fois avec la base de rotation partagée, exige 12 SHA-256 distincts + 12 profils distincts +
musique non répétée) ajouté à la liste du script device, qui `adb pull` les variances dans
l'artefact. Garde-fou E-19 (41 contrôles). Ce poste n'a ni Java ni SDK Android (mesuré) : aucune
variance fabriquée localement ; exécution réelle au prochain assemblage (« go »), job 3
émulateur. Détail : `ENGINE_PROOF_FR.md`. Aucune compilation lancée ce jour.

---

## §36 — Audit pré-go du 25/12 : diff Kotlin relu depuis Essai 7e, un angle mort E-13 trouvé et fermé

Relecture complète du diff Kotlin depuis le dernier essai compilé (`d020f69`, Essai 7e) :
`MainActivity` (157 lignes : garde-fou montage 1,5 s, acquittements `dispatchWebCallback` /
`showFinalResultWithRetry`, filet d'acceptation silencieux, `rndQuitBtn`, textes reprise/pause),
fondations identité (E-18), harnais moteur (E-19), épingles SHA du test V5. Aucun appelAPI
inexistant, aucun reste `rndRetryBtn`/`onRenderRetryClick`. **Trouvé par l'audit** : l'ancienne
regex E-13 ratait la forme `textSize = 15f` ; 9 textes de visualisation/pause sous 16sp bloqués
puis relevés à 16f (overlay caméra `cam*` exempté, décision fondateur Poppins inchangée) ;
regex durcie avec exemption `cam*` nommée. Vérification officielle relancée : **PASS** (13 gates
dont garde-fous 41/41, APK estimée 101 638 727 o). Web produit inchangé depuis la simulation
verte de la passe 3 (`95b6a23`, diff vide) ; simulation non rejouable sur ce poste (Chromium sans
`libnspr4.so`, mesuré) — dit tel quel. Chrono annoncé au fondateur : runs réussis mesurés
10:06 / 12:30 / 11:41 (≈12 min) ; inconnu nouveau = les 12 rendus du job device (plafond workflow
30 min, jobs séquentiels 10/30/30/10) ; relance = retour à zéro +10–12 min hors rendus.
`ASSEMBLY_REQUEST` non touché : l'Essai 8 sera inscrit au « go » explicite. Aucune compilation.

---

## §37 — Parenthèse design fermée par le fondateur : retour exact, rien n'a bougé

Le 25/12, le fondateur a ouvert une parenthèse démo design (copie séparée `design-demo/`),
puis l'a fermée lui-même : *« annulé… on garde exactement notre mode maquette comme ça et on
continue là où on était »*. Preuve de non-éloignement : depuis le commit d'audit pré-go
`88942d3`, seuls les 3 fichiers `design-demo/` ont changé ; le diff sur les assets livrés, le
Kotlin, le moteur, les outils et le workflow est **vide**. Le dossier démo reste dans le dépôt
comme copie inerte (non livré — la synchronisation le prouve) ; serveur démo arrêté.
Revérification complète après fermeture : garde-fous vision **41/41**, vérification officielle
**PASS** (13 gates, APK estimée 101 638 727 o, blockers assumés SIGNING + INTERNET).
Chrono rappelé au fondateur : runs réussis mesurés 10:06 / 12:30 / 11:41 (≈12 min) ; les 12
rendus du job device sont l'inconnu borné par le plafond workflow de 30 min ; relance = retour
à zéro +10–12 min hors rendus. `ASSEMBLY_REQUEST` toujours intact : Essai 8 au « go » explicite.

---

## §38 — Correctif des voix embarquées : 200 complet pour tous les MP3

Le bug « Écouter » a été localisé dans le chemin média WebView, pas dans les fichiers :
les MP3 sont présents dans l'APK et le contournement existant ne servait en 200 complet
que les deux guides de scène 1 (FR/EN). Dans `AssetResponseBuilder`, les ranges sont
maintenant réservés aux vidéos (`.mp4`/`.webm`) ; tout `.mp3` reçoit le clip complet en
`200 OK`, même si la requête entrante contient `Range`. Le contournement conditionnel
`isSceneOneGuide` est retiré, les diagnostics existants sont conservés.

Preuves locales : `assetResponseBuilder_servesMp3VoicesCompleteNever206` couvre les plages
milieu, suffixe, hors bornes et `HEAD` (200 complet, jamais 206/416 pour un MP3) ; le test
MP4 avec ranges 206 reste présent. Garde-fous vision **44/44 PASS**, dont les trois contrôles
E-20 ; test négatif E-20 prouvé (`FAIL E-20`, 43/44) puis restauration byte-identique et
retour 44/44. Vérification officielle relancée avec `NODE_PATH=/tmp/jt/node_modules` :
**PASS**, 13 gates, `links=PASS open_blockers=2` (SIGNING + INTERNET assumés), APK estimée
101 638 727 o. La première tentative sans ce `NODE_PATH` avait échoué sur `MODULE_NOT_FOUND`,
cause d'environnement seulement.

Limite honnête : aucune compilation Android ni test Kotlin n'a été exécuté sur ce poste
(toolchain absent). La lecture réelle, l'absence du message « La voix n'a pas pu être
chargée. » et le seek de la barre restent à prouver sur Android WebView au prochain run.
Le critère de seek du §21 reste donc une validation appareil obligatoire, pas une affirmation
fabriquée ici. Aucune compilation lancée ; `ASSEMBLY_REQUEST` et le verrou Internet des
sorties sont inchangés.

---

## §39 — Contrat exécutable de la porte d’assemblage — 23/12/2026

Cette section fige les règles lues par `tools/verify_assembly_contract.py` et par
`assembly-wiring-map.json` (`assembly_contract`, version 1.0.0). Elle ne change ni les ZIP
approuvés, ni le verrou Internet des sorties, ni `design-demo/`. **Aucune compilation Android
n’a été lancée pour cette section.**

### 39.1 Preuves et limites

- Un contrôle Python, un test Node, une lecture d’APK ou une simulation ne prouve pas le
  fonctionnement sur Android. Les tests Kotlin et les tests device restent nécessaires.
- Les voix off doivent être des fichiers validés embarqués et lus localement. À « Écouter » :
  absence d’erreur de chargement, voix jouable et barre avançable. Le correctif `ee49331`
  n’est pas déclaré prouvé sur Android par cette porte. Ne pas restaurer l’ancienne exigence
  de réponses 206 pour les voix.
- L’acquisition est native CameraX dans l’application, in situ, sans scène fournie. La caméra
  doit s’arrêter à la durée écrite pour la scène. Le montage utilise directement les prises et
  la logique enregistrées ; il ne rejoue pas une simulation et ne refait pas le montage.
- Parcours obligatoire : langue → scènes **1→2→3→4** → montage → vidéo créée affichée. Zéro
  échec visible et zéro réessai du montage. `Refaire` est possible uniquement avant validation
  de la scène en cours. Enregistrer et Partager conservent leur verrou Internet au moment de
  l’appui : hors connexion, rien ne démarre, aucun crédit n’est débité, aucune vidéo de sortie
  n’est produite et la réservation en attente est libérée. Le chemin réel utilise
  `beginOutput()` puis `finishOperation()` ; `acceptOutput()` existe dans le store et ses tests,
  mais n’est pas appelé par `MainActivity`.

### 39.2 Moteurs et algorithmes propres aux gabarits

Le contrat de chaque paquet est sa partition/contrat déclaré, ses plans ou effets, son profil
audio et son `schemas/render-job.json`. Les algorithmes et les simulations propres à chaque
gabarit sont ceux de ces artefacts immuables, épinglés par SHA-256 dans la carte ; aucun
algorithme générique ne les remplace et aucun texte d’un gabarit donneur n’est injecté. Un
montage emprunté apporte la structure visuelle, jamais les réponses du commerçant. Le
vérificateur contrôle l’identité, les chemins, les scènes, les formulaires et les empreintes ;
il ne prétend pas valider visuellement un rendu. Les rendus et leurs algorithmes doivent être
exécutés par les tests Kotlin/device avant toute affirmation de conformité.

| Paquet | Contrat lu | Profil audio déclaré | Clés de formulaire exactes |
|---|---|---|---|
| BEAUTE-T1-ADAPTE | `montage/partition.json` | `beauty_t1_commerce_t2_cycle_v1` | salon, prestation, ville, contact, prix |
| BEAUTE-T2 | `templates/beauty/beaute-t2/montage/contrat-candidat.json` | `beaute_T2_t3_afrobeat_v1_0_0` | salon, ville, contact, prix |
| BEAUTE-T4-ADAPTE | `templates/beauty/beaute-t4/montage/contrat-candidat.json` | `beaute_t4_t1_music_cycle_v1` | salon, ville, contact, prix |
| COMMERCE-T1 | `templates/commerce/commerce-t1/montage/contrat-candidat.json` | `afrobeat_amapiano_commerce` | nom, produit, prix, accroche, quartier, whatsapp |
| COMMERCE-T2 | `reverse-engineering/effets.json` | `afrobeat_arrivage_commerce` | nom, produit, prix, accroche, quartier, whatsapp |
| COMMERCE-T3 | `montage/partition.json` | `afrobeat_demo_commerce` | nom, produit, prix, demonstration, quartier, whatsapp |
| COMMERCE-T4 | `montage/partition.json` | `promo_afrobeats` | commerce, produit, habituel, promo, fin, localisation, whatsapp |
| RESTAURATION-T1 | `templates/restauration/restauration-t1/montage/contrat-candidat.json` | `restaurants_maquis_T1_afrobeat_amapiano_v1_0_0` | nom, produit, prix, whatsapp, quartier, accroche |
| RESTAURATION-T2 | `templates/restauration/restauration-t2/montage/contrat-candidat.json` | `afrobeat_restaurants_maquis` | nom, produit, prix, whatsapp, quartier, accroche |
| RESTAURATION-T3 | `templates/restauration/restauration-t3/montage/contrat-candidat.json` | `restauration_T3_afrobeat_music_v1_0_0` | nom, produit, prix, whatsapp, quartier, accroche |
| RESTAURATION-T5 | `templates/restauration/restauration-t5/montage/contrat-candidat.json` | `restauration_T5_afrobeat_music_v1_0_0` | nom, offre, contenu, prix, whatsapp, quartier |

Pour chaque paquet, les quatre scènes doivent être exactement `S1`, `S2`, `S3`, `S4`, dans
cet ordre, avec des intervalles continus et une durée de capture positive déclarée. Le guide
et le schéma de commande doivent couvrir les mêmes quatre scènes. Les formes `champs`/`fields`,
`cle`/`id`, les objets de prompts et les groupes sont lus selon le chargeur réel ; aucune clé
n’est inventée. Les réponses du job doivent avoir les mêmes propriétés et les mêmes clés
requises que le formulaire. **La porte exige `additionalProperties: false` pour le schéma du formulaire et pour ces réponses.**

### 39.3 Devise, boutons de test et Cloudflare

- `FCFA` est la première devise et l’initialisation du champ ; le choix explicite d’une autre
  devise reste possible. Le pont et `PriceCurrency.kt` sont contrôlés séparément.
- Aucun bouton de test commercial est admissible. Le point local `vitrine-lot17-test-pass-end`
  n’est pas un bouton commercial : il ne peut apparaître que dans un build debuggable
  Candidate, avec un Pass actif et hors `s-result`, derrière
  `callNative('isCandidateTestBuild') === true` et `ApplicationInfo.FLAG_DEBUGGABLE`. Le build
  commercial release ne doit pas être debuggable. Aucun second bouton de fin d’abonnement de
  test et aucun bouton visible du lot de test ne sont autorisés.
- Une commande Cloudflare effective (`wrangler deploy`, `pages deploy`, `workers deploy` ou
  action équivalent), une étape CI de déploiement ou `workers_dev`/`preview_urls` activé est
  bloquant. `--dry-run` ne déploie rien. Les sources/prototypes, les README et les configurations
  inertes ne sont pas assimilés à un déploiement et ne sont pas supprimés par cette règle. Les
  ZIP livrés et les ZIP imbriqués sont lus récursivement ; la porte teste aussi les actions et
  commandes de déploiement dans ces archives, ainsi que les boutons de test génériques.

### 39.4 Ordre du pipeline et contrôle APK

1. `map` exécute la carte et les 15 commandes de gate, dont le nouveau vérificateur et ses tests négatifs ;
2. `build` réexécute le vérificateur avant Java/Gradle et avant toute fabrication ;
3. `assembleCandidate` et `assembleCandidateAndroidTest` exigent `success()` : tout échec
   antérieur bloque l’APK ;
4. après génération, `verify_assembly_contract.py --apk delivery/VitrineVideo-test.apk` lit
   les assets et les ZIP imbriqués en lecture seule, avant l’artifact et la publication.

**Résultat du contrôle source après la révision T1 autorisée :** 11 paquets lus, quatre scènes par
paquet, `FCFA` exécuté par Node et aucun déploiement Cloudflare effectif détecté.
**`RESULT contract=PASS errors=0`**. Les deux schémas T1 sont fermés, le builder produit les mêmes
valeurs, les empreintes du manifest sont recalculées et les **7 tests hôtes passent**. Le nouveau SHA
du paquet est `7a73bea67e37002852df9e05c783fd0c7bc00110b7c4a642620a586a3e59bc96` ; le contrat de
montage conserve son SHA `153f156f2850908b1307fee9518350a83cbb10eec2f60cd1ec7e7a73ea66a9bb`.
Les écarts de routes du §40 restent séparément ouverts.

Toujours **NON PROUVÉ SUR TÉLÉPHONE RÉEL (8 liens) : UI-2, UI-3, CAM-1, CAM-2, OUT-1, OUT-2,
SHOP-1, ADAPT-1.**

---

## §40 — Cartographie complète actuelle du câblage — 23/12/2026

**Statut : `INVENTORY_COMPLETE_WITH_OPEN_GATES`, pas `READY_TO_BUILD`.** Cette section
finit l’inventaire demandé à partir du code actuel, pas à partir du seul archive V17.
HEAD audité : `c3dc8165f949d7cdc3bbf248fcc3277dcad96fe4`. Aucun build, APK, rendu Android,
test sur téléphone ou déploiement Cloudflare n’a été lancé pour cette passe. Les cinq
chemins de travail déjà présents ne sont pas annulés.

### 40.1 Comment lire les états

- **S** : source relue et lien statique présent ; ce n’est pas une preuve d’exécution Android.
- **D** : source relue, mais preuve téléphone/CameraX/Media3/sortie manquante.
- **O** : écart de route ou décision produit encore ouverte ; il ne faut pas le masquer pour
  déclarer la carte verte.

La carte distingue les **29 écrans catalogue**, les états runtime et les surfaces natives.
Un alias n’est pas une page supplémentaire. Les 157 contrôles et les 69 transitions de
historique restent dans `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/` (s-free-preview et
s-renouvellement inclus ; s-fin-abo archivé), mais leurs chiffres ne sont pas repris comme preuves
du HEAD actuel.

### 40.2 Écrans, routes et sorties

| ID | Page / surface | Sortie ou handler relu | État |
|---|---|---|---|
| `s-splash` | `etapes/index.html?ecran=langue` | alias de boot vers `s-lang` | S |
| `s-lang` | `etapes/index.html?ecran=langue` | FR/EN puis `s-intro` | S |
| `s-intro` | `etapes/index.html?ecran=accueil` | audio local puis `s-sector` | S |
| `s-sector` | `parcours/index.html?ecran=secteurs` | Commerce/Restauration → présentation ; Beauté → spécialités | S |
| `s-presentation-commerce` | `presentations/index.html?ecran=commerce` | audio local puis `s-formats-commerce` | S |
| `s-formats-commerce` | `formats/index.html?secteur=commerce` | choix du modèle → `s-montre` | S |
| `s-presentation-resto` | `presentations/index.html?ecran=restauration` | audio local puis `s-formats-resto` | S |
| `s-formats-resto` | `formats/index.html?secteur=restauration` | choix du modèle → `s-montre` | S |
| `s-specialty` | `parcours/index.html?ecran=specialites` | coiffeur/coiffeuse/esthéticienne → présentation Beauté | S |
| `s-presentation-beaute` | `presentations/index.html?ecran=…` | audio local puis `s-formats-beaute` | S |
| `s-formats-beaute` | `parcours/index.html?ecran=formats-beaute` | choix du modèle → `s-montre` | S |
| `s-montre` | `index.html?format=…` | « Écoute bien » local puis `s-questions` | S |
| `s-questions` | `suite/index.html?ecran=questions` | validation des réponses, `saveResponses`, puis continuation des scènes | D |
| `s-guide-intro` | `avant-tournage/guide-intro.html` | `next` → `s-capture` | S |
| `s-capture` | `scenes/guide.html` | `start-filming` → `s-film-intro`, puis CameraX | D |
| `s-film-intro` | `avant-tournage/parle-fort.html` | `start` → `camera.open` dans `MainActivity` | D |
| `s-review` | `previsualisation/vue.html` + overlay natif | Refaire cette scène, scène suivante ou `render.prepare` | D |
| `s-loading` | `suite/index.html?ecran=chargement` + overlay natif | progression, puis `s-result` seulement après vérification | D |
| `s-result` | `resultat/index.html` | Enregistrer, Partager, Recommencer, plein écran | D |
| `s-abonnement` | `etapes/index.html?ecran=abonnement` | `next` → `s-pays` ; recommencer conserve la sortie | S |
| `s-pays` | `pays/index.html` | pays → `s-abo-choix` | S |
| `s-abo-choix` | `pass/index.html` | Express/Pro → `s-payer` | D |
| `s-payer` | `pass/index.html?ecran=payer` | `payment.request` TEST_ONLY → activation ou `s-echec` | D |
| `s-active-express` | `etapes/index.html?ecran=actif-express` | retour au résultat ou aux offres | D |
| `s-active-pro` | `etapes/index.html?ecran=actif-pro` | retour au résultat ou aux offres | D |
| `s-echec` | `suite/index.html?ecran=echec` | offres ou retour à la vidéo existante | S |
| `s-result-express` | alias catalogue de `s-result` | même page résultat ; route de restauration à trancher | O |
| `s-result-pro` | alias catalogue de `s-result` | même page résultat ; route de restauration à trancher | O |
| `s-no-network` | `etapes/index.html?ecran=hors-ligne` | Réessayer → reprises existante, sans file d’attente | D |
| `s-renouvellement` | `renouvellement/index.html` | audio local, `next` → `s-pays`, ou retour au résultat | D |
| `s-expire` | `etapes/index.html?ecran=expire` (état autorisé par `etapes.js`) | plans/recommencer dans la page ; mapping du pont absent | O |
| `native-camera` | overlay CameraX de `MainActivity` | permissions, décompte, enregistrement, arrêt à la durée du paquet | D |
| `native-review` | overlay de revue de `MainActivity` | lecture, Refaire, valider, quitter ; pas de retour après validation | D |
| `native-render` | overlay de rendu de `MainActivity` | progression, pause/Quitter interne, résultat vérifié | D |

**Écarts runtime à ne pas perdre dans une version courte :**

1. `s-review` est bien dans le pont actuel (`RESTORABLE_SCREENS`, `screenForLocation` et
   `routeForScreen`) mais absent des 29 lignes catalogue : il est ajouté ci-dessus comme état
   runtime, sans inventer une nouvelle page.
2. `s-result-express` et `s-result-pro` sont dans les ensembles restaurables Web et natif, mais
   `routeForScreen` n’a pas de `case` pour eux ; le `default` renvoie la langue. C’est un écart
   statique à corriger avec un test, ou à trancher en retirant ces alias des ensembles si le
   produit les abandonne. Je ne choisis pas silencieusement entre les deux.
3. `s-splash` est un alias de boot ; son `default` vers la langue est compatible avec cet usage,
   mais le mapper explicitement serait plus lisible. `s-expire` est un état autorisé par la page
   `etapes.js`, pas le chemin actuel de `paid_pass_expired`, qui va vers `renouvellement`.
   Il faut décider s’il s’agit d’un ancien état à retirer de la carte ou d’un écran à relier.

### 40.3 Gabarits, formulaires et rotation

Les chemins de contrat et les empreintes SHA-256 des 11 paquets sont ceux du tableau §39.2 et
du champ `templates` du JSON. Les clés de formulaire sont :

| Gabarit | Clés exactes |
|---|---|
| BEAUTE-T1-ADAPTE | salon, prestation, ville, contact, prix (`prestation` jamais affichée) |
| BEAUTE-T2 | salon, ville, contact, prix |
| BEAUTE-T4-ADAPTE | salon, ville, contact, prix |
| COMMERCE-T1 / T2 | nom, produit, prix, accroche, quartier, whatsapp |
| COMMERCE-T3 | nom, produit, prix, demonstration, quartier, whatsapp |
| COMMERCE-T4 | commerce, produit, habituel, promo, fin, localisation, whatsapp |
| RESTAURATION-T1 / T2 / T3 | nom, produit, prix, whatsapp, quartier, accroche |
| RESTAURATION-T5 | nom, offre, contenu, prix, whatsapp, quartier |

La rotation est bien câblée dans les sources :

- `rotation/answer-slot-maps-1.0.0.json` contient **110 paires** : 11 cibles × 10 autres
  paquets physiques. T1 a 10 maps en cible et 10 maps comme donneur.
- Dans cette passe, les **110 `montage_plan_sha256`** ont été comparés aux octets du contrat
  déclaré dans les ZIP : **0 divergence**. Cela ne valide pas un rendu.
- Le registre déduplique les plans identiques. Le slot 1 est le plan natif de la cible ; les
  donneurs et les recettes internes complètent le cycle à 12 empreintes distinctes. Les captures,
  les réponses et les scènes restent celles de la cible ; un donneur ne fournit que son style.
- Les tests Kotlin qui doivent vérifier cette adaptation et les 12 positions ne sont pas
  exécutés sur ce poste. Leur présence dans le dépôt n’est pas déclarée comme un PASS local.

#### Restauration T1 : schéma corrigé, montage conservé

Le paquet actuel conserve des faits de montage lisibles dans son contrat : canvas 720 × 1280,
30 fps, 900 images, quatre scènes de 6/8/7/9 s, 14 plans de prise, 32 effets visuels, les polices
`DMSerifDisplay-Regular.ttf`, `Montserrat-Variable.ttf` et `PlusJakartaSans-Variable.ttf`.
La fin actuelle est `prix` frames 634–708, `quartier` 708–782, puis le contact et l’appel fixe
782–900 ; le nom d’ouverture est à 56 px avec minimum 34 px. **Ce sont des valeurs JSON relues,
pas une preuve visuelle du rendu.**

**Révision contrôlée appliquée : « Corriger le schéma seul ».** Dans `form/schema.json` et
`schemas/render-job.json`, les deux drapeaux `additionalProperties` sont maintenant `false` ; les
six clés required et leurs propriétés sont inchangées. Le builder
`tools/build_restauration_t1_package.py` produit également ces deux valeurs `false`.

Le `MANIFEST.json` a été recalculé pour ces deux fichiers. Le nouveau SHA du paquet est
`7a73bea67e37002852df9e05c783fd0c7bc00110b7c4a642620a586a3e59bc96`. La comparaison avec l’archive
avant révision confirme que seuls les deux schémas et le manifest ont changé ; les **19 autres
membres sont identiques**, notamment `contrat-candidat.json`, les plans, les polices, les effets et
l’audio. Le SHA du contrat de montage reste
`153f156f2850908b1307fee9518350a83cbb10eec2f60cd1ec7e7a73ea66a9bb`.

Le contrôle source est donc **`RESULT contract=PASS errors=0`** et les **7 tests hôtes passent**.
Les routes `s-result-express`, `s-result-pro` et `s-expire` restent des décisions séparées listées
au §40.2 ; elles ne sont pas masquées par cette correction.

### 40.4 Flux de données et sorties réelles

| Étape | Émetteur → récepteur / travailleur | Limite de preuve |
|---|---|---|
| Événement UI | page → `android-v17-bridge.js` → `MainActivity` | source relue ; WebView Android à tester |
| Formulaire | réponses → `TemplateFormContract` → `TemplateJobAssembler` | clés relues ; validation device à tester |
| Capture | guide → `camera.open` → CameraX → `SessionLifecycleManager` | CameraX et arrêt de durée non prouvés sur téléphone |
| Montage | `renderPackage` → rotation → pré-vol → audio → `Media3RenderPipeline` | code relu, aucun rendu local |
| Vérification | `PostRenderVerifier` → publication privée → `onRenderSucceededAndVerified` | MP4 réel et lecture device à tester |
| Commit rotation | `commitAfterVerifiedRender` après SHA final et quatre prises distinctes | comportement device/idempotence à tester |
| Serveur | fondations et contrats écrits, `OutputGate` non branché | aucun déploiement ni paiement réel |

### 40.5 Crédits, Enregistrer et Partager — chemin réellement appelé

Le chemin de production est `beginOutput()` puis `finishOperation()` dans
`MainActivity`/`LocalTestEntitlementStore`. `acceptOutput()` existe dans le store et ses tests,
mais **n’est pas appelé par `MainActivity`** ; son commentaire ne doit pas être pris pour le
comportement du chemin réel.

| Action | Ordre réel relu | Débit / libération |
|---|---|---|
| Première sortie d’une vidéo | `beginOutput(operationId, videoId)` réserve par `videoId`, partagée Save/Partage | réservation, pas encore de débit définitif |
| Enregistrer | contrôle réseau → copie MediaStore → longueur copiée → relecture → publication → visibilité | `finishOperation(success=true)` après ces vérifications |
| Échec Enregistrer | suppression de la copie incomplète et `failOutputOperation` | `finishOperation(success=false)` libère la réservation en attente |
| Partager | contrôle réseau → chooser Android → application choisie | `finishOperation(success=true)` au choix ; ce n’est pas une preuve de livraison |
| Annulation/inconnu du partage | `failOutputOperation` | réservation libérée, aucun crédit consommé |
| Hors connexion | `finishOffline` avant toute copie/partage | réservation libérée, aucune file d’attente, aucun débit |
| Même vidéo déjà sortie | la vidéo est dans `unlockedVideos` | sorties suivantes gratuites |
| Pass de test | Express : 6 opérations/24 h simulées ; Pro : 30 jours | TEST_ONLY, pas un paiement réel |

### 40.6 Blocages et suite avant le feu vert

| Élément | Statut actuel | Action requise |
|---|---|---|
| T1 `additionalProperties` | **corrigé**, deux schémas fermés et gate source vert | conserver la révision limitée au schéma et ses empreintes |
| Alias `s-result-express` / `s-result-pro` | **O**, routes de restauration absentes | correction avec test, ou retrait délibéré des alias |
| `s-expire` | **O**, état de page non mappé au pont actuel | décider s’il est historique ou à relier ; ne pas confondre avec `renouvellement` |
| UI-2, UI-3, CAM-1, CAM-2, OUT-1, OUT-2, SHOP-1, ADAPT-1 | **D**, huit preuves device manquantes | tests Candidate sur téléphone/émulateur autorisé |
| Compilation Candidate et comparaison au rendu validé | **non exécutée** | seulement après gates verts et ton feu vert explicite |
| Signature release / Internet serveur | blockers commerciaux/serveur, distincts du gate T1 | ne pas les déclarer résolus par une compilation Candidate |

**Ordre convenu :** d’abord cette restitution des écrans et du câblage, puis les corrections ou
décisions nécessaires, puis seulement les gates hôtes. Je ne modifierai pas
`.github/ASSEMBLY_REQUEST`, ne lancerai pas Gradle/APK/run CI et ne publierai rien tant que les
gates ne sont pas verts et que tu n’as pas donné ton feu vert.
