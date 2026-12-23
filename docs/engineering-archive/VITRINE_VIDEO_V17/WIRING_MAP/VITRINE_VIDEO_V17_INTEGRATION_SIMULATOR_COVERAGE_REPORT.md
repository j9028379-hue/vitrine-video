# Rapport de couverture : simulateur d'intégration VITRINE VIDÉO V1.7

Date : 2026-12-23. Version 2, après les corrections du fondateur.

- Simulateur : `VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html`, fichier unique de 44001474 octets, utilisable hors ligne.
- SHA-256 : `ac26eed487f939327a605fbfc9bf94bbc2d999884c1e36f3c84059cffc5fafd8`
- Base : `architecture/v17-wiring-map` @ `3b2de8bb87ab201799fda86ec7dd93e3f7f2f15f`
- Pont unique, maquette et produit, SHA-256 : `ee6e15f94bfad7170777141699802e8119278298a01ea51304903a65cd3848b1`
- Compilation, test de l'application, exécution sur appareil : **aucun**.
- Statut CONFORME attribué : **0**.

« Représenté » veut dire visible dans le simulateur. Cela ne veut jamais dire que la fonction marche sur Android.

## 1. Représenté

| Élément | Présent |
|---|---:|
| Écrans de la maquette, vraies pages HTML rejouées | 29 |
| Lignes de contrôle du CSV | 156 |
| dont NON_PROUVE / A_CORRIGER / BLOQUANT_APK | 138 / 13 / 5 |
| Boutons « Écouter » recensés, français et anglais | 70, soit 140 lectures |
| Paquets / cibles / variantes statiques | 11 / 20 / 240 |
| Titres de musique / versions audio | 30 / 31 |
| Transitions analysées | 71 |
| Situations de reprise / codes internes | 30 / 65 |
| Travaux du backlog / décisions OD | 15 / 20 |

## 2. Les corrections demandées

| Demande | État |
|---|---|
| Ancien écran « Fin d'abonnement » | Supprimé du CSV, du contrat et du simulateur. Seul l'écran `renouvellement/` de la maquette reste. |
| Voix off | Chaque bouton « Écouter » de la maquette joue son propre fichier. Une page les réunit toutes. |
| Scènes 1 à 4 | Guide avec sa voix, caméra, puis prévisualisation avec tous ses boutons après chaque prise. |
| Montage | Le cercle de la maquette compte de 1 à 100 %, puis le résultat s'ouvre. |
| Crédits | Premier partage ou enregistrement réussi : 1 crédit. L'autre bouton est ensuite gratuit. Partage fermé : rien. |
| Bandeau de démonstration dans l'écran du commerçant | Retiré. |
| Bouton temporaire « Fin d'abonnement » | Visible hors de l'écran du commerçant dès qu'un Pass est actif. |
| « Parle fort » | Consigne visuelle seulement. La caméra s'ouvre directement. |
| « Continuité & reprise » | Remplace « En cas d'erreur » partout. |
| Retour | Un seul gestionnaire dans le pont. Résultat vers secteurs, tout conservé. |
| Boucles | Une boucle indépendante de 12 montages par modèle, en commençant par la version originale. |
| Champs obligatoires | Maquette et page du produit corrigées. Voir la réserve en section 3. |
| Commerce T1 à T4 | 6, 6, 6 et 7 questions. Plans `COMMERCE-T1` à `COMMERCE-T4`. |
| « Recommencer gratuitement » | Une seule destination : la même vidéo conservée. |
| Achat non confirmé | « Réessayer » ouvre directement les offres. |
| Offre Boutique | Supprimée de tous les documents de WIRING_MAP. |
| Pont | Un seul fichier, identique dans la maquette et le produit. |

## 3. Non terminé ou non prouvé

1. **Paquets ZIP** : BEAUTE-T1, T2, T4, COMMERCE-T3, T4 et RESTAURATION-T1, T2, T3 indiquent encore « facultatif » pour une question. Les modifier change leurs empreintes, contrôlées par la chaîne de compilation. Travail inscrit dans APK-007. La page exige déjà toutes les réponses.
2. **Beauté T1** : la maquette demande la prestation, absente du paquet.
3. **Écran de renouvellement** : absent du produit (APK-002). Le pont l'appelle déjà : il faut copier la page avant toute compilation.
4. **Retour Android** : `MainActivity.kt` ne fait rien pendant le montage et peut encore quitter l'application (APK-003). Le code Kotlin n'a pas été modifié.
5. **Relance du montage en arrière-plan**, reprise après fermeture et écran bord à bord : exigences inscrites, non réalisées (APK-005, 011, 013).
6. Exécution sur appareil, quatre prises CameraX, rendu Media3, contrôle du MP4.
7. Rendu réel des 20 cibles, des neuf alias Beauté et des 240 variantes.
8. Mixage audio (OD-018).
9. Paiement réel et autorisation distante : hors de la phase 1.
10. **Manifeste `SHA256SUMS.txt` de la maquette** : non modifié. Il ne correspond plus aux quatre fichiers corrigés.
11. **`tools/validate_wiring_map.py`** s'arrête sur `NATIVE-CAMERA-BACK:payload`. La même erreur existe sur la version d'avant ces corrections ; les contrôles suivants du script ne sont donc pas prouvés.

## 4. Ce qui est simulé

- La caméra, l'autorisation et la liste de partage sont redessinées : ce sont des écrans Android absents de la maquette.
- L'image de la caméra est la vidéo d'exemple de la scène. Rien n'est filmé.
- La vidéo finale est la suite des quatre exemples, sans musique ni effet. Ce n'est pas un montage Media3.
- Les voix et vidéos sont compressées pour tenir dans un seul fichier.
- Quand la même vidéo est déjà partagée ou enregistrée, le simulateur écrit « Gratuitement » sous l'autre bouton.
- La fenêtre « Simulation de paiement » vient de la maquette elle-même.
- 33 contrôles du CSV ne sont pas repérés dans la maquette et 80 y portent un autre identifiant. 11 contrôles historiques restent tracés, jamais actifs.

## 5. Contrôles réalisés

Navigateur Chromium, hors ligne, 1440 × 1000, 1440 × 900 et 390 × 844. **Aucun téléphone Android réel.**

| Contrôle | Résultat |
|---|---|
| Ouverture des douze sections, deux tailles | Aucune erreur, aucun débordement |
| 29 écrans, deux langues | Aucune image manquante, aucun débordement |
| Contrôles d'interaction | 69 sur 69 |
| dont parcours complets jusqu'à l'enregistrement | 34 sur 34 : 17 vidéos en français, 17 en anglais |
| Fichiers de voix lisibles | 140 sur 140 |
| Tests du pont `tools/test_v17_*.js` (phase1, phase2, remediation, visibility) | 4 sur 4 |

Ces contrôles valident le simulateur et le pont dans un navigateur simulé, pas l'application Android.

## 6. Étape suivante

Validation par le fondateur. Aucune intégration Android ni compilation avant son approbation explicite.
