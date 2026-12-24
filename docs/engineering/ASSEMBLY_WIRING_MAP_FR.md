# VITRINE VIDÉO : cartographie d'assemblage 1.2.0

24 décembre 2026. Contrat d'intégration 1.19.1, contrat serveur 1.2.0.

**Rôle : cette carte est la référence du pipeline GitHub Actions.** L'APK doit contenir exactement ce qui est validé ici.

| Fichier | Pour qui |
|---|---|
| Ce document | Toi |
| `assembly-wiring-map.json` | GitHub Actions |
| `tools/verify_assembly_map.py` | Compare la carte au code, puis l'APK au dépôt, fichier par fichier |

**Règle d'assemblage : le pipeline copie les fichiers validés. Il ne reconstruit jamais un modèle, une page ou une musique.**

## 1. État

Vérifié sur ordinateur : 29 branchements, 29 écrans, 11 modèles, 110 montages croisés. Aucun APK, aucun essai sur téléphone.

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

**Plus aucun blocage connu avant de lancer l'APK de test** (partie 9). Seule la compilation dira s'il reste des erreurs de code Android.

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
