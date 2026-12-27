# Rapport de couverture : simulateur d'intégration VITRINE VIDÉO V1.7

> **DOCUMENT HISTORIQUE — 2026-12-23, version 4. Les chiffres ci-dessous ne décrivent pas le simulateur courant.**
> Simulateur courant après la passe 2026-12-27 (retrait de s-fin-abo, renouvellement intégré, ledger régénéré) : 30 écrans, 157 contrôles (142 source-bound + 4 `BLOCKED_REQUIRED_ANDROID_WIRING` + 11 legacy), 69 transitions (65 résiduelles + 3 actions fondateur + 1 chaîne intercepteur), 16 contrats d’événements, 65 erreurs. Ledger à jour : `docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/` ; pack de comparaison : `docs/APK_SIMULATOR_V17_COMPARISON/` (Addendum §8). Ce document est conservé pour traçabilité.

Date : 2026-12-23. Version 4, après les décisions et les corrections du fondateur.

- Simulateur : `VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html`, fichier unique de 45245881 octets, utilisable hors ligne.
- SHA-256 : `7680d76afdb4d5ac970da03a437bd48e5b8920e25c4e2ea502439b4a295a2688`
- Base : `architecture/v17-wiring-map` @ `3b2de8bb87ab201799fda86ec7dd93e3f7f2f15f`
- Pont unique, maquette et produit, SHA-256 : `2bd69096275016d518b9a60a2da54bb685be21ca01795de501a1b92b102dd50b`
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
| Champs obligatoires | Maquette, page du produit et 11 paquets ZIP. Huit ZIP corrigés avec leurs empreintes ; `tools/enforce_required_questions.py --check` le vérifie. |
| Commerce T1 à T4 | 6, 6, 6 et 7 questions. Plans `COMMERCE-T1` à `COMMERCE-T4`. |
| « Recommencer » | Aperçu final : tout est effacé, puis modèles du même secteur. Abonnement, fin de Pass et offres : mêmes modèles, rien n'est effacé. |
| Choix du modèle | Aucune fenêtre de confirmation. Avant la première scène, les réponses restent écrites. Une scène filmée n'est jamais remplacée : si la vidéo attend, l'aperçu final se rouvre. |
| Reprise | Tous les écrans, caméra comprise, après fermeture complète. |
| Retour pendant les scènes | Caméra 1 seulement : la prise est supprimée et on sort. Ensuite, aucun retour ; « Refaire » rouvre directement la caméra de la scène regardée. |
| Nettoyage du parcours | Après une copie vérifiée ou au retour du partage, jamais à l'ouverture du menu. Android indique l'application choisie, pas l'envoi réel. |
| Stockage | Prises, montage et vidéo dans l'espace privé de l'application. Copie vers la galerie seulement avec « Enregistrer ». Après une sortie, la vidéo privée reste pour l'autre bouton ; elle est supprimée par « Recommencer gratuitement » ou dès qu'un modèle est choisi pour une nouvelle création. |
| Point « Fin d'abonnement » | Test temporaire, visible avec un Pass simulé actif. |
| Pont, régression corrigée | Depuis la fusion des ponts (`16092aa`), toucher un modèle provoquait une erreur dans le produit et n'ouvrait rien. Corrigé et couvert par un test. |
| Fin d'un Pass payé | `renouvellement/` copié dans le produit. Jamais ouvert après les trois vidéos gratuites. |
| Écran complet et décor | Décor fixe en haut à droite, sans bande de défilement, dans la maquette et le produit. |
| Produits physiques de beauté | Commerce général. Beauté garde trois modèles. |
| Achat non confirmé | « Réessayer » ouvre directement les offres. |
| Offre Boutique | Supprimée de tous les documents de WIRING_MAP. |
| Style du produit | Pages identiques à la maquette. `tools/sync_mockup_to_product.py --check` le vérifie. Images comparées en 390 × 844 et 360 × 640. |
| Chargement | `tools/serve_simulator.py` envoie d'abord une page légère (environ 0,5 Mo), puis chaque média à la demande. À 2 Mbit/s simulés, le menu et les décisions s'affichent en moins de 4 secondes. |
| « Tes décisions » | Première page du simulateur, avec la comparaison avant / maintenant. |
| Pont | Un seul fichier, identique dans la maquette et le produit. |

## 3. Non terminé ou non prouvé

1. **Beauté T1** : la prestation est demandée et transmise au montage. Décision du fondateur : elle ne s'affiche sur aucune des 12 vidéos, montages empruntés compris.
2. **Fin d'un Pass** : Android doit encore envoyer `paid_pass_expired` (APK-002).
3. **Retour Android 13 à 15 et plus** : la fonction unique existe dans le pont. `MainActivity.kt` l'appelle hors des scènes ; à prouver sur téléphone (APK-003).
4. **Bord à bord** : pages prêtes, preuve sur téléphone et écrans natifs restants (APK-013).
5. **Relance du montage en arrière-plan** et reprise après fermeture : code écrit, règles testées en JVM avec des substituts de JUnit et org.json ; non compilé avec Gradle, non prouvé sur téléphone (APK-005, 011).
6. Exécution sur appareil, quatre prises CameraX, rendu Media3, contrôle du MP4.
7. Rendu réel des 20 cibles, des neuf alias Beauté et des 240 variantes.
8. Mixage audio (OD-018).
9. Paiement réel et autorisation distante : hors de la phase 1.
10. **Manifeste `SHA256SUMS.txt` de la maquette** : non modifié. Il ne correspond plus aux fichiers corrigés en versions 2 et 3.
11. **Tests Kotlin** : attentes mises à jour, jamais exécutées.
12. **`verify_phase1_protected_core`** échouait déjà et échoue toujours : sa liste d'empreintes est ancienne.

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
| Ouverture des treize sections, deux tailles | Aucune erreur, aucun débordement |
| 29 écrans, deux langues | Aucune image manquante, aucun débordement |
| Contrôles d'interaction | 124 sur 124 |
| Reprise dans le pont | 30 écrans, deux fermetures de suite chacun |
| Tests JVM (sans Gradle) | 99 sur 99 |
| dont parcours complets jusqu'à l'enregistrement | 34 sur 34 : 17 vidéos en français, 17 en anglais |
| Fichiers de voix lisibles | 140 sur 140 |
| Tests du pont `tools/test_v17_*.js` (phase1, phase2, remediation, visibility, restart_and_display) | 5 sur 5 |
| « Recommencer » : 6 cas depuis l'aperçu final, 18 depuis les autres écrans | Effacé dans les 6, conservé dans les 18 |
| Choix du modèle dans le pont, avec et sans création en cours | Suite ouverte, aucune fenêtre |
| Pages de la maquette et du produit en 360 × 640, 390 × 844, 412 × 915 | Aucune bande latérale, décor en place |
| `tools/validate_wiring_map.py` | PASS |

Ces contrôles valident le simulateur et le pont dans un navigateur simulé, pas l'application Android.

## 6. Étape suivante

Version approuvée par le fondateur le 2026-12-23. Aucun APK compilé à ce stade.

## Bouton « Quitter » : validé et appliqué

- Validé par le fondateur dans la maquette, puis appliqué au produit, au pont et à l'écran natif de vérification Android.
- Quitter supprime toutes les prises, garde les réponses et ouvre les modèles du même secteur.
- Maquette : 146 contrôles sur 146, en français et en anglais, à 320, 360 et 412 px.
- Suppression, réponses et réouverture vérifiées par un test JVM ; aller-retour avec Android simulé sur les quatre scènes.
- L'écran natif n'a été ni compilé avec Gradle ni affiché : son rendu reste à vérifier sur téléphone.

## Boutons « Recommencer » : un seul design

- Modèle : l'écran « Bravo ! Tu as terminé ton pass ». Règle unique dans `assets/style-global-vitrine.css`.
- Appliqué à l'aperçu final, à l'abonnement et aux offres, dans la maquette et le produit. Les actions ne changent pas.
- Contrôlé en français et en anglais, à 320, 360, 390 et 412 px, sans débordement. Captures du simulateur refaites.

## Trois garanties : prévisualisation finale, tailles d'écran, retour Android

- Prévisualisation finale : aucun texte technique. « Voir en grand » visible dès que la vidéo est utilisable, puis « Retour ». 110 contrôles sur 110, 8 tailles, deux langues.
- Adaptation : 25 écrans, 8 tailles, de 320 × 568 à 800 × 1280. Les petits écrans défilent.
- Retour Android dans la maquette du produit : 346 ouvertures d'écran, 962 retours, aucune erreur ni « Écran indisponible. ».
- Contrôlé dans un navigateur. Rien n'a été compilé ni vu sur téléphone.

## Prévisualisation finale verrouillée

- Le retour Android ne quitte plus la prévisualisation finale et n'efface rien. Pendant une prise, il ne fait rien.
- « Enregistrer », « Partager » et l'abonnement gardent la vidéo, les scènes et la prévisualisation. Remplace l'ancien nettoyage après export.
- Contrôles : pont 6 tests sur 6, JVM 102 sur 102, simulateur 133 sur 133. Aucun essai sur téléphone.
- Confirmation « Recommencer » : proposée dans `PROPOSITION_RECOMMENCER/`, pas encore appliquée.

## Scènes en grand et règles « Recommencer »

- « Voir en grand » et « Retour » sur les quatre scènes, maquette, produit et écran natif Android. Le bouton est posé sur la vidéo.
- Position de « Quitter », « Refaire » et « Continuer » identique avant et après : 64 cas, 8 tailles, deux langues (320 contrôles sur 320).
- « Recommencer » de la prévisualisation finale : vidéo, scènes et réponses supprimées. Ailleurs : retour à la prévisualisation finale, rien d'effacé.
- Confirmation : toujours une proposition, pas encore appliquée. Écran natif ni compilé avec Gradle ni affiché.

## Confirmation « Recommencer » : validée et appliquée

- Maquette, produit et simulateur. Rien n'est supprimé avant le bouton « Recommencer » de la fenêtre.
- Rester, Échap et le retour Android ferment seulement la fenêtre : 72 contrôles sur 72, 6 tailles, deux langues. Simulateur : 139 sur 139.
- Aucun essai sur téléphone.

## Bouton audio, caméra et moteur de montage (1.13.0)

- « ÉCOUTE L'AUDIO » orange plein sur la scène 1 ; caméra native bleu nuit encadrée ; 3-2-1 et « ON FILME ! » aussi dans le simulateur (140 contrôles sur 140).
- Bug corrigé : l'adaptation des montages plantait avant tout rendu.
- Bug corrigé : les positions 2 à 12 perdaient des textes, et deux modèles étaient bloqués. Les 11 modèles ont maintenant 12 positions avec leurs textes, coupes, vitesses et transitions.
- Musique illisible : passage au titre lisible suivant du cycle.
- Message orange de l'écran de montage : validé et appliqué en 1.14.0.
- Contrôles faits sur les plans de montage, sans produire de MP4. Ni compilation Gradle, ni téléphone.

## Montages d'un autre modèle, audio et chargement (1.14.0)

- Rotation : position 1 originale, puis 7 à 9 montages d'autres modèles selon le modèle, puis des cadrages internes jusqu'à 12. Deux montages visuellement identiques comptent une seule fois.
- Les réponses remplissent les emplacements de texte dans l'ordre ; les deux dernières et le contact sont dans la dernière scène. Aucune réponse perdue sur les 11 modèles et leurs montages empruntés.
- La prise et la voix sont lues au même rythme que dans le montage original.
- « Écoute l'audio » seulement après la scène 1 ; « ÉCOUTER LES CONSIGNES » orange plein ; message orange de montage ; écran allumé pendant le rendu seulement.
- Contrôles sur les plans, sans MP4. Ni compilation Gradle, ni téléphone.

## Contrat 1.15.0

- Un montage emprunté garde sa structure et ses propres polices. 110 couples modèle + montage ont un placement préparé à l'avance ; sans placement valide, le montage n'est pas utilisé.
- Un seul texte à la fois. Dernières réponses, puis contact, avec au moins deux secondes entre chaque. Ceci remplace les règles 1.14.0 sur les textes.
- Mémoire par modèle : titres et montages utilisés, titres illisibles, numéro de tour, retour à 1.
- « Scène N / 4 » est de nouveau affiché avant le tournage.
- Non prouvé : compilation Gradle, rendu Media3, téléphone.

## Contrat 1.16.0

Moteur seulement ; le simulateur ne change pas.

- `transition_moteur` lu en priorité sur la lettre `motif` ; les six transitions nommées de RESTAURATION-T2 ont chacune leur dessin.
- Les 13 `source_effect_events` de BEAUTE-T4 et RESTAURATION-T1 sont lus et dessinés : déplacement, flou directionnel, décalage de couleur, éclat, balayage doré.
- Emprunt : durée et courbes de chaque geste gardées, calage sur les coupes. `MontageEffectsFidelityTest` contrôle les 88 emprunts retenus par la rotation.
- Image figée d'une transition : même zoom, déplacement et angle que l'image affichée.
- Voix : `VoiceCleaner` sur les prises de tous les modèles. Essai synthétique : rapport voix/bruit de 3 à 12,5 dB.
- `PREUVE_EFFETS/effets-moteur.jpg` : shader du moteur exécuté sous WebGL. Media3, CameraX et l'écoute sur téléphone restent à valider.
- `look_pipeline` de RESTAURATION-T1 : appliqué depuis le contrat 1.17.0.

## Contrat 1.17.0

Moteur seulement ; le simulateur ne change pas.

- RESTAURATION-T1, T2, T3, T5 : transitions, caméra, étalonnage, vignette, voiles sous texte et fins repris du JSON livré, puis du moteur Python d'origine quand le JSON ne dit rien.
- Shaders de T1, T2, T5 et étalonnages exécutés sous WebGL et comparés aux Python d'origine : écart moyen inférieur à 1 niveau sur 255.
- Les transitions de RESTAURATION-T3 dessinées par le shader de scène ont été rendues sous WebGL et contrôlées à l'œil face au JSON. La grille d'ouverture, le multi-panneaux (`Canvas` Android) et le fondu doux n'ont été contrôlés qu'à la lecture.
- Aucun zoom ajouté aux modèles sans `plans`, sauf COMMERCE-T1, inchangé.
- Voix : une coupe d'image dans une même prise continue ne coupe plus le son.
- JSON et Python d'origine divergent ; le JSON est gardé : couleur du flash T1, textes T2, durée de la scène 4 de T5, profils T3.
- Tests JVM : moteur 153 réussis, 1 non exécutable ici (pilote SQLite absent) ; application 102 réussis. Types vérifiés avec Media3 1.5.1.
- Non prouvé : Gradle, MP4 réel, CameraX, écoute, téléphone.

## Contrat 1.17.1

- **Quatre formats par secteur, T1 à T4.** Aucun écran n'affiche plus « T5 ». `RESTAURATION-T5` reste le nom interne du paquet du 4e format Restauration.
- **Quatre arbitrages Restauration** : le JSON est gardé, dont la scène 4 du 4e format à 9 secondes.
- **Marchand qui ne parle pas** : le contrôle du mix ne fait plus échouer la vidéo.
- **Beauté T2** : les consignes de tournage suivent les durées du montage, 6-8-7-9 secondes.
- **Commerce T2, comparé à `commerce-t2-nouvel-arrivage`** : polices DejaVu embarquées, position des textes, épaisseur du contour, flou gaussien de 6 px. Une réponse ne passe plus à deux lignes quand un autre texte est juste dessous.
- **Commerce T4, comparé à `commerce-t4-promotion`** : position et tailles des textes, coupures de ligne, dernier mot du produit en couleur, contour de 5 px visible, ombre pleine, prix barré avec son contour. Écart gardé : dans l'original, un mot accentué descend par rapport à son voisin ; ici les deux restent alignés.
- **Commerce T3, comparé à `commerce-t3-regarde-comment-ca-marche`** : rien à corriger.
- **Export** : l'attente sans image écrite passe de 10 à 60 secondes, à cause d'un échec `EXPORT_7002` relevé dans les archives. Sa cause première n'est pas établie.
- Preuves : moteur 153 OK, 1 test SQLite non exécutable ici ; types Media3 sans erreur ; shader compilé dans un navigateur. **Aucun MP4 ni téléphone.**

## Contrat 1.17.2

Beauté T1, T2 et T4 comparés au commit `d26889f` du 7 décembre 2026 : paquets fichier par fichier, puis plan lu par l'ancien moteur et par l'actuel.

- **Identique** : effets et transitions des JSON, durées des scènes, quatre musiques et réglages du mix de chaque modèle.
- **Beauté T1, corrigé** : la phrase de la caméra reprend la prestation saisie (« Filme tes mains pendant la prestation : Coupe homme. »). Elle affichait « ce que tu montres » depuis le commit `a60fac2`. La prestation reste absente de la vidéo, selon la décision du fondateur.
- **Beauté T2, écart gardé** : l'ancien moteur ajoutait un zoom de 5 % et un recadrage par scène, absents du JSON et du Python d'origine. Retirés en 1.17.0.
- **Beauté T4, écart gardé** : les 13 accents du JSON sont maintenant dessinés en entier ; l'ancien moteur n'en dessinait que le zoom, le voile et le flou.
- **Couleurs** : aucun étalonnage Restauration sur Beauté, comme avant.
- **Limite** : au commit `d26889f`, le test Android de l'ancien Beauté T1 échouait (`EXPORT_7002`). Aucun document ne détaille une validation sur téléphone par modèle.
- Preuves : application 103 OK, types Media3 sans erreur, six `test_v17_*` réussis. **Aucun MP4 ni téléphone.**

### Carte des moteurs (code du moteur inchangé)

Section « Le moteur, étape par étape » du simulateur. Données écrites par le code Kotlin partagé, exécuté sur ordinateur : `PREUVE_MOTEURS/engine-map-1.19.1.json`, produites par `PREUVE_MOTEURS/EngineMapTest.kt.txt`. Numéros de ligne relevés à la construction du simulateur.

- **11 modèles × 12 montages** : aucune réponse perdue dans un montage emprunté, prises lues au même moment à une image près, plans et fichiers d'origine inchangés.
- **Corrigé dans le simulateur** : l'ordre des 12 positions n'était plus celui du moteur depuis la 1.17.0. Restauration T3 manquait dans dix modèles, Restauration T1 dans Beauté T4 et Beauté T2 dans Restauration T3 ; il reste donc deux cadrages internes par modèle.
- **Beauté T1** : son montage d'origine ne montre pas la prestation, ses neuf montages empruntés la montraient. Tranché par le fondateur : voir 1.17.3.
- **Bruit fort (essai synthétique)** : l'écart voix et bruit passe de 3,7 à 14 dB, mais le bruit restant dépasse le seuil de voix de -38 dB et la musique reste souvent basse entre les phrases. Seuil non modifié.
- **Non exécuté** : caméra, SQLite, Media3, contrôle du MP4, téléphone.

## Contrat 1.17.3

**Beauté T1 : la prestation n'apparaît sur aucune des 12 vidéos** (décision du fondateur). Elle reste demandée, gardée dans `job.json` et reprise dans la phrase de la caméra.

- `answer-slot-maps-1.0.0.json` : les dix correspondances de Beauté T1 déclarent `not_shown: ["prestation"]` ; les 100 autres sont identiques.
- `AnswerSlotMaps.kt` : une correspondance qui afficherait une réponse masquée est refusée. Le nom du salon occupe la place libérée.
- Preuves sur ordinateur : moteur 153 OK, 1 test SQLite non exécutable ici ; application 103 OK ; types Media3 sans erreur. **Aucun MP4 ni téléphone.**

## Contrat 1.17.4

**Un montage emprunté n'apporte aucun texte** (décision du fondateur) : seulement structure, police, couleurs, transitions et effets.

- Constat avant modification : sur les 110 couples, aucun mot écrit dans le JSON emprunté n'arrivait à l'image. Le moteur ajoutait en revanche « WhatsApp » au contact de Beauté T1 dans ses montages empruntés, alors que son propre modèle ne l'écrit pas. Corrigé dans `AnswerSlotMap.apply`.
- `UniversalMontageAdapter.rebindPlanToTarget` : le JSON brut (`sourcePlanJson`) et le libellé d'état du modèle emprunté ne sont plus transmis.
- `AnswerSlotMap.foreignWording` : verrou appelé avant toute programmation. Texte fixe, modèle de phrase, champ inconnu ou décoration de texte : le montage est refusé.
- `BorrowedMontageCarriesNoTextTest` : 110 couples ; un texte étranger est placé dans chaque emplacement de texte du montage emprunté, le plan de la vidéo reste identique.
- Les JSON d'origine ne sont pas modifiés : chaque modèle garde ses mots fixes dans son propre montage.
- Preuves sur ordinateur : moteur 154 OK, 1 test SQLite non exécutable ici ; application 103 OK ; types Media3 sans erreur. **Aucun MP4 ni téléphone.**

## Contrat 1.17.5

**Fins de Beauté T2 et T4 : une réponse après l'autre, contact en dernier** (décision du fondateur), dans leur propre montage et dans leurs deux cadrages internes.

- Beauté T2 : salon 21 à 23 s, ville 23 à 25 s, prix 25 à 27 s, contact 27 à 30 s. La ville était écrite deux fois sur cette fin : une seule est gardée.
- Beauté T4 : salon 24,1 à 26,6 s, contact 26,6 à 29,6 s.
- Contact agrandi (36 et 34 px vers 66 px), comme dans les montages empruntés. Polices, couleurs, mouvements et réponses inchangés.
- Modifié dans `montage/contrat-candidat.json` des deux paquets par `tools/sequence_endings.py` ; empreintes et correspondances des autres modèles recalculées. Test : `EndingSequenceTest`.
- Les autres modèles ont suivi dans le contrat 1.18.0.
- Preuves sur ordinateur : moteur 155 OK, 1 test SQLite non exécutable ici ; application 103 OK ; six contrats JavaScript OK ; types Media3 sans erreur. **Aucun MP4 ni téléphone.**

## Contrat 1.18.0

**La règle vaut pour les 11 modèles : dans leur propre montage, une réponse à la fois en scène 4, le contact ferme la vidéo.** Les montages empruntés la suivaient déjà.

| Modèle | Ordre et début de chaque réponse (images, 30 par seconde) |
|---|---|
| Restauration T1 | nom 634, quartier 682, produit 728, prix 780, WhatsApp 824 à 900 |
| Restauration T2, T3 | nom 630, produit 676, prix 730, quartier 776, WhatsApp 822 à 900 |
| Restauration T4 affiché (`RESTAURATION-T5`) | nom 642, quartier 704, WhatsApp 766 à 900 |
| Commerce T1 | nom 640, quartier 702, WhatsApp 777 à 879 |
| Commerce T2 | nom 643, quartier 699, WhatsApp 755 à 878 |
| Commerce T3 | prix 635, nom 693, quartier 748, WhatsApp 803 à 900 |
| Commerce T4 | commerce 630, localisation 693, WhatsApp 756 à 900 |
| Beauté T1 | salon 643, ville 699, contact 755 à 878 |
| Beauté T2 | salon 630, ville 690, prix 750, contact 810 à 900 |
| Beauté T4 | salon 724, contact 797 à 887 |

- Commerce T3 et T4 écrivaient le nom et le lieu dans un même texte : ils sont maintenant séparés.
- Restauration T1 écrivait le nom deux fois en scène 4 : une seule fois est gardée. Les appels fixes (« COMMANDER MAINTENANT », « Écris-nous sur WhatsApp ») restent avec le contact.
- Textes trop petits une fois seuls : agrandis à 44 px au moins, prix de Restauration T1 à 58 px, contact de Restauration T1 et T3 à 66 px. Polices, couleurs, mouvements et réponses inchangés.
- **Limite** : Restauration T1, T2 et T3 ont cinq réponses en 9 secondes, soit environ 1,5 seconde pour chacune des quatre premières et 2,5 secondes pour le contact.
- Moteur : `RenderScriptTextLayoutParser` lit plus de deux étapes par scène ; `MontageLook.scrimId` garde l'assombrissement sous chaque réponse de Restauration T1 ; `GoldenParityVerifier` accepte un champ écrit à deux moments.
- `tools/sequence_endings.py` applique la règle aux paquets, `--check` la contrôle ; `EndingSequenceTest` la vérifie image par image avec le vrai lecteur de plans.

## Contrat 1.19.0

**Devise à côté du prix**, dans les 11 formulaires : XOF par défaut, XAF, NGN, GHS, GNF, KES, RWF, UGX, TZS, ZAR, ZMW.

- `suite/devise.js` : la liste montre qu'elle continue (ligne coupée, fondu, « Fais défiler »). Prix habituel et prix en promotion gardent la même devise.
- La devise part dans la même réponse (« 2 500 NGN »). Aucune clé ajoutée, aucun JSON modifié pour elle.
- Moteur : `PriceCurrency` reconnaît la devise. Elle garde la police et le mouvement du montage. Le « FCFA » de Restauration T1 ne sert plus que pour un montant écrit seul.
- `PriceCurrencyTest` : 11 devises, tous les couples modèle et montage livrés, une seule devise affichée, jamais doublée.
- Une devise tapée à la main règle le sélecteur. « FCFA » ou « F » tapé après le montant est remplacé par le code choisi, XOF ou XAF. Un prix sans chiffre ne reçoit pas de devise.

**Fins de Restauration T1, T2 et T3** (remplace le tableau 1.18.0) : ni nom ni produit.

| Modèle | Prix | Quartier | WhatsApp |
|---|---|---|---|
| Restauration T1 | 634 à 708 | 708 à 782 | 782 à 900 |
| Restauration T2, T3 | 630 à 706 | 706 à 782 | 782 à 900 |

- **Limite** : dans son propre montage, Restauration T1 n'écrit plus le nom qu'au début, en 12 px pendant 2 secondes. Il est presque illisible.

**« Recommencer gratuitement »** à l'aperçu final efface aussi les réponses. « Quitter » supprime les scènes et garde les réponses.

- Preuves sur ordinateur : moteur 157 OK, 1 test SQLite non exécutable ici ; application 104 OK ; six contrats JavaScript OK ; types Media3 sans erreur. **Aucun MP4 ni téléphone.**

## Contrat 1.19.1

**Noms de devises à la place des codes**, dans le sélecteur et sur la vidéo. Remplace la liste 1.19.0.

| Affiché | Pays | Codes couverts |
|---|---|---|
| FCFA (par défaut) | Afrique de l'Ouest et centrale | XOF, XAF |
| Naira | Nigeria | NGN |
| Cedi | Ghana | GHS |
| Francs | Guinée, Rwanda | GNF, RWF |
| Shillings | Kenya, Ouganda, Tanzanie | KES, UGX, TZS |
| Rand | Afrique du Sud | ZAR |
| Kwacha | Zambie | ZMW |

- Un code, « F » ou « francs CFA » tapé après le montant est remplacé par le nom. Aucune clé JSON ajoutée.
- **Restauration T1** : nom du début agrandi de 12 à 56 px (34 px au moins si le nom est long), même place, même durée de 2 secondes.
- **Inchangés, décision du fondateur** : textes du début et du milieu des autres modèles ; « Quitter » garde les réponses.
- Preuves sur ordinateur : moteur 157 OK, 1 test SQLite non exécutable ici ; application 104 OK ; six contrats JavaScript OK ; types Media3 sans erreur. **Aucun MP4 ni téléphone.**

## Support client dans le simulateur (24 décembre 2026)

- Écran des secteurs rejoué avec le bouton « Aide » validé : `parcours/support.js` et `support.css` de la maquette, sans copie redessinée. Captures française et anglaise refaites.
- « L'application en vrai » : choix **Connexion** (avec Internet, sans Internet, aucun lien reçu de Cloudflare) et accès direct « Secteurs et support ».
- WhatsApp est simulé : aucun numéro, aucun lien ouvert, rien n'est envoyé.
- Sans Internet, « Enregistrer » et « Partager » ouvrent l'écran de connexion prévu, sans crédit utilisé, comme dans l'application.
- Le bouton n'a pas de ligne dans le CSV : les 156 contrôles historiques ne changent pas.

## Mode « Lecture du système »

- 38 étapes au total : 36 au parcours normal, 38 avec un nouvel essai d'encodage.
- Les 29 branchements de `docs/engineering/assembly-wiring-map.json` 1.2.0 sont parcourus.
- Fichiers, lignes, états et seuils viennent du dépôt. Mise à jour : `python3 tools/build_play_mode.py`. Contrôle : `--check`.
- Le serveur reste affiché « pas en ligne ». Aucune confirmation n'est simulée.
