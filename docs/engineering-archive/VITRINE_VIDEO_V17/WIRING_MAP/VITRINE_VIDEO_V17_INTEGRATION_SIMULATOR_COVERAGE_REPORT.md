# Rapport de couverture : simulateur d'intégration VITRINE VIDÉO V1.7

Date : 2026-12-23. Travail documentaire et visuel uniquement.

- Simulateur : `VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html`, fichier unique de 8250354 octets.
- SHA-256 : `751a3e9531bfa1aa5126c02aa8438f087934da16bf258be30ade4116a7d3a1ac`
- Base : `architecture/v17-wiring-map` @ `3b2de8bb87ab201799fda86ec7dd93e3f7f2f15f`
- Code Android, assets, moteurs, workflows, maquette et sept livrables sources : **non modifiés**.
- Compilation, test de l'application, exécution sur appareil : **aucun**.
- Statut CONFORME attribué : **0**.

« Représenté » veut dire visible et consultable dans le simulateur. Cela ne veut jamais dire que la fonction marche sur Android.

## 1. Intégralement représenté

| Élément | Attendu | Présent |
|---|---:|---:|
| Écrans de la maquette | 30 | 30 |
| Lignes de contrôle du CSV, une par une | 160 | 160 |
| dont NON_PROUVE / A_CORRIGER / BLOQUANT_APK | 137 / 17 / 6 | 137 / 17 / 6 |
| Paquets de gabarits | 11 | 11 |
| Cibles | 20 | 20 |
| Identifiants d'exécution | 19 | 19 |
| Variantes statiques (20 × 12, empreintes distinctes par cible) | 240 | 240 |
| Titres de musique (`stableTrackId`) | 30 | 30 |
| Versions audio | 31 | 31 |
| Transitions analysées | 71 | 71 |
| Codes d'erreur | 65 | 65 |
| Situations d'erreur exigées | 30 | 30 |
| Travaux du backlog | 15 | 15 |
| Décisions et écarts OD | 20 | 20 |

Également complets :

- Page d'accueil « Voir les câbles » : 17 blocs, 20 câbles et le câble du bouton touché, 25 étapes au plus par vidéo. Elle résume le schéma détaillé et ne le remplace pas. « Vision finale » montre la cible, « Aujourd'hui » montre le statut de chaque câble.
- Arbre « Les branches » : les 17 vidéos que le commerçant peut choisir, trois secteurs, un seul moteur.
- Schéma général : 45 blocs et 56 liaisons, chacun rattaché à une source.
- Parcours français et anglais séparés, avec leur propre état.
- Crédits et Pass : 3 crédits, Express à 500 FCFA, Pro à 3 000 FCFA, et les deux causes `FREE_CREDITS_EXHAUSTED` et `PAID_PASS_EXPIRED`.
- Sept scénarios d'enregistrement et de partage, dix scénarios de reprise.
- Un encadré « Fonctionnement final attendu » à la fin de chaque section.

## 2. Partiellement représenté

| Élément | Ce qui manque et pourquoi |
|---|---|
| Caméra CameraX, enregistrement et partage Android | Dessinés comme schémas : la maquette ne contient pas de capture de ces écrans natifs. |
| Voix, musiques et vidéos d'exemple | Référencées par leur fichier, mais non jouées et non incluses. |
| Animations de la maquette | Les écrans sont des captures fixes de 390 pixels de large, faites dans un navigateur. Les symboles « あ » et « ⛶ » y utilisent une police de remplacement. |
| Écran `s-splash` | Même visuel que l'écran de langue : c'est la route déclarée. Aucune ligne CSV pour `s-splash` ni `s-loading`. |
| Textes incrustés de COMMERCE-T2 et BEAUTE-T1-ADAPTE | Leur fichier de montage ne liste pas de calques séparés. |
| Réglages bruts des paquets longs | Extrait des 9 000 premiers caractères ; scènes, plans, effets et calques restent complets. |
| Effets et 240 variantes | Montrés par chronologie, paramètres et empreintes. Aucun rendu vidéo. |
| 33 contrôles du CSV | Non repérés comme contrôles nommés dans la maquette rendue : lecture, avance, recul et curseur des lecteurs audio de `s-intro`, des trois présentations, de `s-montre`, `s-abonnement` et `s-abo-choix`, plus `[data-beauty-audio-format]`. Lignes conservées, position non affichée. |
| 80 contrôles du CSV | Présents dans la maquette sous un autre identifiant que celui du CSV. |
| 15 contrôles historiques | Conservés et visibles, jamais présentés comme actifs. |

## 3. Non prouvé

1. Tout le fonctionnement sur appareil : aucune exécution Android n'est attestée ici.
2. Blocage natif de la caméra avant « Parle fort » (APK-001).
3. Écran de renouvellement dans le produit (APK-002) : présent dans la maquette, absent du produit.
4. Quatre prises, rendu Media3, contrôle du MP4 et reprise après fermeture (APK-004, 005, 011).
5. Rotation musicale, PCM et mixage à l'exécution (APK-006). Le mixage n'est pas approuvé (OD-018).
6. Rendu réel des 20 cibles, dont les neuf alias Beauté et Coiffure, et des 240 variantes.
7. Les 65 messages d'erreur en français et en anglais : aucun texte approuvé.
8. Contrôle des 30 images par seconde et des 900 images : prévu par les plans, non vérifié par le `PostRenderVerifier` lu.
9. Cas « six vidéos Express utilisées avant 24 h » : aucun écran ni aucune cause définis.
10. Chemin exact pour rouvrir une vidéo conservée après un retour aux secteurs : non défini. Le simulateur a un bouton dédié, signalé comme tel.
11. Paiement réel et autorisation distante : HORS_PERIMETRE_PHASE_1.

## 4. Contradictions laissées visibles

La section « Preuves et écarts » en liste 20. Les principales :

- **Beauté T1** : la maquette demande la prestation, absente du paquet. Ses données marquent la ville et le contact facultatifs, le paquet les exige.
- **Champs facultatifs** : la page HTML bloque pourtant tous les champs vides.
- **Retour depuis le résultat** : la règle demande les secteurs avec tout conservé ; le code actuel ne l'applique pas (OD-007).
- **« Recommencer gratuitement »** depuis l'abonnement : secteurs dans le CSV, même vidéo dans le diagramme.
- **« Parle fort »** : une fois avant la scène 1 dans le diagramme, avant les quatre scènes dans APK-001.
- **Droits** : le code débite avant la fin de l'enregistrement ou du partage et exige Internet, contrairement à la phase 1.
- **Offre « Boutique »** : citée par un diagramme, exclue de la liste approuvée (OD-014).

### Choix faits par la simulation quand les sources divergent

| Sujet | Choix, signalé dans le journal ou les écarts |
|---|---|
| Retour depuis l'aperçu | Formats du secteur réellement choisi, et non toujours Commerce. |
| « Recommencer gratuitement » | Même vidéo, comme le diagramme. |
| Après une activation non confirmée | Offres, comme le CSV. |
| Champs obligatoires | Règle du paquet. Toutes les réponses sont exigées si le paquet ne précise rien. |
| « Parle fort » | Avant chacune des quatre scènes. |

Ces choix ne tranchent pas les décisions ouvertes.

## 5. Contrôles réalisés sur le fichier HTML

Navigateur Chromium, hors ligne, tailles 1440 × 900 et 390 × 844 avec écran tactile simulé. **Le fichier n'a pas été ouvert sur un téléphone Android réel.**

| Contrôle | Résultat |
|---|---|
| Ouverture des onze sections sur les deux tailles | Aucune erreur, aucune requête réseau, aucun débordement de page |
| Contrôles automatiques d'interaction, en taille ordinateur | 136 sur 136 |
| Parcours complets jusqu'au premier enregistrement | 34 sur 34 : 17 choix de vidéo en français, 17 en anglais |
| Vue des câbles | 25 étapes suivies en touchant le téléphone, 37 détails de blocs et câbles ouverts, 17 branches allumées |
| Passage par « Parle fort » | 4 fois par parcours |
| Pannes dans le parcours | 8 sur 8 : même création poursuivie, un seul débit |
| Épuisement, Pass, expiration, renouvellement | Même `videoId` conservé |
| Rotation | Curseur inchangé après échec, version 2 du titre 17 utilisée en secours, cycle complet, cibles indépendantes |
| Détail des 160 lignes, 30 écrans, 71 transitions, 45 blocs, 56 liaisons | Tous ouverts sans donnée manquante |
| Toucher sur la taille téléphone | Schéma, fermeture du détail, navigation et bouton d'écran vérifiés |

Ces contrôles valident le simulateur, pas l'application Android.

## 6. Étape suivante

Validation par le fondateur. Aucune intégration Android ni compilation avant son approbation explicite.
