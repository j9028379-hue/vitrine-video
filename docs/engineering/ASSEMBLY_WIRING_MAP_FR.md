# VITRINE VIDÉO : cartographie d'assemblage 1.0.0

24 décembre 2026. Contrat d'intégration 1.19.1, contrat serveur 1.2.0.

**Rôle : cette carte est la référence du pipeline GitHub Actions.** L'APK doit contenir exactement ce qui est validé ici.

| Fichier | Pour qui |
|---|---|
| Ce document | Toi |
| `assembly-wiring-map-1.0.0.json` | GitHub Actions |
| `tools/verify_assembly_map.py` | Compare la carte au code, puis l'APK au dépôt, fichier par fichier |

**Règle d'assemblage : le pipeline copie les fichiers validés. Il ne reconstruit jamais un modèle, une page ou une musique.**

## 1. État

Vérifié sur ordinateur : 24 branchements, 29 écrans, 11 modèles, 110 montages croisés. Aucune compilation, aucun APK, aucun essai sur téléphone.

| Signe | Sens |
|---|---|
| ✅ | Branché et testé sur ordinateur |
| 📱 | Branché, à prouver sur Android |
| 🔌 | Préparé, pas encore branché |

**7 points bloquent l'APK de test** (partie 9). Ils sont tous réparables avant de lancer GitHub.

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
5. Media3 produit une vidéo 720 × 1280 à 30 images par seconde.
6. La vidéo est contrôlée avant d'apparaître. En cas d'échec, les quatre prises restent.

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

**Test et commercial**

| | APK de test | APK commerciale |
|---|---|---|
| Nom technique | `com.vitrinevideo.app.founderqa` | `com.vitrinevideo.app` |
| Pass fictif, point « Fin d'abonnement » | Actifs | Refusés |
| Bouton de diagnostic | Aucun aujourd'hui | **Aucun, contrôlé par le pipeline** |
| Captures d'écran | Permises | Bloquées |

**Limite importante :** sans serveur, l'APK commerciale donne les 3 essais, puis personne ne peut acheter de Pass. Elle ne doit donc pas sortir avant le serveur.

## 9. Ce qui bloque

### Avant l'APK de test

| N° | Problème constaté | Correction prévue |
|---|---|---|
| 1 | **APK trop lourd** : environ 113,3 Mo pour une limite de 100 Mo fixée par notre dépôt. Le dernier APK faisait 99,2 Mo. | Points 2 et 3 |
| 2 | Les deux voix de renouvellement sont des WAV nommés `.mp3` : 11,5 Mo pour 87 secondes. Un téléphone peut aussi mal les lire. | Vrai MP3, même voix : environ 10 Mo gagnés |
| 3 | Il restera environ 103 Mo. | Porter notre limite à 110 Mo. **À toi de décider.** |
| 4 | La CI attend 437 fichiers ; il y en a 461. | Remplacer ces compteurs par cette carte |
| 5 | La CI lance un ancien test de la maquette V10, qui n'est plus dans l'APK. Il échoue. | Le retirer de l'assemblage |
| 6 | **L'ancienne chaîne « Vitrine Video CI » reconstruit quatre modèles.** Essayé sur une copie : les fins validées de Beauté T1, Beauté T2, Beauté T4 et Restauration T3 sont remplacées. | Ne jamais l'utiliser pour l'assemblage et retirer ces étapes |
| 7 | La chaîne démarre seulement sur l'ancienne branche et ne lit pas encore cette carte. | La brancher sur la branche actuelle |

Tant que le point 6 reste ouvert, tout envoi de code doit porter `[skip ci]` : cette chaîne démarre sur toutes les branches.

### Avant l'APK commerciale

- Clé de signature à créer et à garder dans les secrets GitHub. **Si elle est perdue, l'application ne pourra plus être mise à jour facilement.**
- Numéro de version à faire monter à chaque livraison ; il est à 1.
- Serveur, prestataire de paiement, permission Internet, politique de confidentialité.

### Risques qui restent

- `MainActivity.kt` a beaucoup changé et n'a pas été compilé depuis. C'est le premier risque de la compilation.
- L'ancien essai sur émulateur suit seulement Commerce jusqu'à « Écoute bien ». **Il ne prouve ni la caméra ni le montage.**
- L'empreinte « noyau protégé » de la phase 1 est ancienne : quatre fichiers ont changé depuis avec les demandes validées. Elle est à renouveler, pas à utiliser comme blocage.
- Le nom de Restauration T4 reste en français quand l'application est en anglais, sur les écrans Android.

## 10. Pipeline proposé

| Étape | Travail | Arrêt si |
|---|---|---|
| 1. Carte | `verify_assembly_map.py --ready test` | Un branchement, une empreinte ou un test diffère |
| 2. Tests | 170 tests du moteur, 136 de l'application, 39 du serveur | Un échec |
| 3. Assemblage | APK de test une seule fois | Erreur de compilation |
| 4. Fidélité | `verify_assembly_map.py --links-only --apk <APK>` | **Un seul fichier manque, change ou s'ajoute** |
| 5. Émulateur | Même APK : ouverture, 11 modèles chargés, reprise | Un échec |
| 6. Montage réel | Vidéos produites par Media3 sur émulateur | Une vidéo refusée par le contrôle |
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
| Une compilation qui passe, sans montage réel | 10 à 14 min |
| La même, avec montage réel sur émulateur | 25 à 35 min |
| **Cas probable : 2 à 4 lancements pour corriger, puis montage réel** | **1 h à 1 h 30** |
| APK commerciale signée, une fois tout prêt | 6 à 10 min |

- L'historique compte plus d'échecs que de réussites : prévoir des corrections est réaliste.
- Les corrections des 7 points avant le premier lancement : 15 à 30 minutes de mon côté.
- Le dépôt est public : les machines standard de GitHub sont gratuites. Le code, les modèles et les APK joints y sont aussi visibles par tous.

## 12. Ordre conseillé

1. **Préparer** : corriger les 7 points. Aucune compilation.
2. **Assembler l'APK de test** : étapes 1 à 5.
3. **Prouver le montage** : étape 6.
4. **Essayer sur ton téléphone** : étape 7.
5. **Mettre le serveur en ligne**, avec le support et un premier prestataire.
6. **Assembler l'APK commerciale signée.**

Rien n'est lancé. La première partie attend ton choix.
