# Rapport de reprise pour l’agent Fonctionnalité — Vitrine Vidéo V17 — voix FR/EN validées

## 1. Décision et périmètre

**Statut général : BLOCKED pour livraison réelle.** La maquette web est une référence d’interface et de parcours simulés ; ce n’est ni un APK, ni la preuve d’une intégration Android, d’un stockage durable ou d’un paiement réel. L’original est conservé. Ne pas modifier les autres textes, structures ou fonctions sans validation.

## 2. Où se trouvent les livrables

- Dossier Drive exact : VITRINE-VIDEO-LOT17 / REFERENCE OFFICIELLE CORRIGÉE — EN COURS
  https://drive.google.com/drive/folders/1DHnScAdsmPoJHd3hDXHQvPlams6CA1Y_
- Maquette mise à jour : https://drive.google.com/file/d/1TWe9FLhUTGapE3NEkc1r8eKty7cnIqpr/view
  ZIP `VITRINE-V17-MAQUETTE-BILINGUE-VOIX-VALIDEES.zip`, 93 562 905 octets ; MD5 `c51ba09d539c9d096099035e39a88b2f` ; SHA-256 `f7f6bd92d5e253210c1537ac6deffb172adf7869f78e3c8e54ed2e183992636f`.
- Plan de fonctionnement : https://docs.google.com/document/d/15xPDBANhY72SpXL0k0EODLJ3BWMQENAQtyc1G-hxe5w/edit
- Captures et preuves : https://drive.google.com/file/d/1ozEja0hhxvUEztdyHOgsvnT2Xq_e02co/view ; fichier `PREUVES-V17-VOIX-BILINGUES-VALIDEES.zip`.
- Cartographie complète `CARTOGRAPHIE-COMPLETE-V17-VOIX-FR-EN-VALIDEES.json` : https://drive.google.com/file/d/1b4L-ekJnfvJn1mJ8S81MFKL46DH-TF77/view ; ce rapport est dans le même dossier. Les anciens JSON inclus dans le ZIP sont historiques, pas des inventaires actualisés.
- L’accès du compte de l’agent n’a pas été vérifié ; lui donner le dossier par un partage approprié si nécessaire.

## 3. Démarrage et repérage

Extraire le ZIP, lancer `node serveur-apercu.cjs`, ouvrir `http://localhost:4262/sommaire?lang=fr` ou `?lang=en`. Cliquer le bloc « Nouveau parcours validé : fin d’un pass ». Node.js requis. Le bandeau signale les fonctions natives indisponibles. En ligne, l’aperçu actif est https://4281-ikvarz2kt8luero3tr7a9.e2b.app/sommaire?lang=fr&miseajour=pass : lien de travail temporaire, Drive reste la référence.

Principaux fichiers : `MAQUETTE-BILINGUE/renouvellement/index.html`, `app.js`, `assets/voix-renouvellement-plus-forte.wav` ; `assets/parcours-demo.js` pour les branchements de démonstration ; `etapes/` première fin des crédits ; `pays/`, `pass/`, `resultat/apercu.html` ; `scenes/donnees-scenes.js` et `suite/questions-v10.js` ; `android-v17-bridge.js` pour le pont web existant. La liste complète et les SHA-256 des **509 fichiers de l’archive** sont dans le JSON.

## 4. Contrat de navigation obligatoire

1. Première fin des crédits gratuits : conserver ancienne présentation et sa voix. Ne pas confondre avec l’expiration payée.
2. Expiration pass payé 24 h ou mensuel : depuis la prévisualisation ou fin de l’abonnement, aller **directement** au nouvel écran, sans montrer ni jouer l’ancienne présentation des trois vidéos gratuites.
3. Écran : « Bravo ! Tu as terminé ton pass. » ; « Ne laisse pas les clients t'oublier. Garde ta place chaque jour. » ; boutons « Suivant » et « Recommencer une vidéo gratuitement ».
4. Suivant → choix pays → choix offre → activation confirmée → **même** prévisualisation. Dans l’aperçu, pays Bénin et offres Express/Pro sont simulés ; aucune transaction n’a lieu.
5. Bouton secondaire → d’abord cette même prévisualisation, pas les secteurs. Gérer l’absence de référence sans effacer les données.
6. S1 à S4 : « Commencer à filmer » → « Parle fort » → validation obligatoire → demande caméra native. Les anciens tests utilisent un faux hôte ; CameraX n’est pas validé.

## 5. Textes, médias et langues

La voix FR fournie a été amplifiée par compression/limitation, sans changer la vitesse ou la hauteur ; la dynamique a été modifiée et le bruit peut aussi être amplifié. Lecteur HTML natif avec positionnement libre testé dans Chromium ; niveau réellement perçu et lecture Android restent à vérifier. La voix EN Mike fournie a reçu le même traitement et a été **validée à l’écoute par l’utilisateur**. `lang=en` charge `voix-renouvellement-en-validee.wav` et `lang=fr` la piste française ; ne jamais substituer l’une à l’autre. La validation de cette piste ne signifie pas validation de tous les textes anglais.

Titres d’onglets et titres accessibles de présentations EN corrigés, ainsi que le libellé audio masqué. Les données textuelles EN des quatre scènes de chacun des formats Beauté B1, B2 et B4, précédemment en français, ont été traduites dans la copie ; clés, paramètres et durées ont été conservés. Ces traductions demandent une relecture humaine. Les médias historiques restent identiques : 386 médias comparés par SHA-256 avec la copie auditée, aucune différence ; voix FR et EN du renouvellement ajoutées hors comparaison. Aucune écoute exhaustive ni validation juridique de licences.

Les métadonnées des 142 MP3, 2 WAV et 49 WebM chargent dans le navigateur de test ; les 49 MP4 n’y sont pas décodés. Ce n’est **pas** une preuve de défaut Android. Contrôler sur appareil et valider les alias de scènes.

## 6. Ce qui a réellement été vérifié

- 38 routes/états × FR/EN × trois tailles (320×568, 390×844, 844×390) = **228 chargements** ; aucune erreur JS/HTTP captée, aucun débordement horizontal détecté ; 76 captures en 390×844. Les écrans peuvent défiler, notamment en très petite hauteur.
- 136 combinaisons de guides chargées sans erreur HTTP détectée ; 36 guides Beauté EN contrôlés pour leur libellé accessible traduit et l’assignation d’un chemin audio EN. Cela ne valide ni le contenu sonore ni chaque transition.
- Archive reconstruite, contrôlée puis extraite ; tests depuis l’extraction : 4 cycles FR/EN × Express/Pro (épuisement gratuit → ancien écran → activation fictive → expiration → nouvel écran → renouvellement → même vidéo d’exemple), et deux routes historiques d’expiration, PASS.
- Le lecteur FR et EN a été testé depuis l’archive extraite : lecture, pause, positionnement 30→5→38→15, fin, erreur réseau simulée puis réessai. Les actions secondaires utilisent une vidéo et des droits fictifs. Autres résultats dans l’archive de preuves. Les preuves sous `audit/` de la maquette sont historiques et ne sont pas prétendues toutes rejouées.
- Les captures `NN-fr.png` / `NN-en.png` correspondent à `E01`–`E38` dans le JSON ; ce sont des captures web, non des captures Android, et pas toutes les variantes d’état.


## 6 bis. Dossier technique complet de l’écran « pass terminé »

- Source d’interface : `MAQUETTE-BILINGUE/renouvellement/index.html`, logique `app.js`, style `style.css` ; branchement fictif `MAQUETTE-BILINGUE/assets/parcours-demo.js`. Le fichier anglais est `renouvellement/assets/voix-renouvellement-en-validee.wav` (SHA-256 `69aeed91421484f1ecfaca747ec040e71b0c761bdc3031b3425ef87ad746bcfb`) ; fichier source Mike Drive : https://drive.google.com/file/d/1NvOZCOkUkZeyKEH7vLTo6dpTYG3L-Uyh/view. Le WAV livré est identique à celui approuvé ; copie séparée : https://drive.google.com/file/d/1gCy8n_f0JNNLnjwMMFVbRLph8p5N_U5i/view.
- États du lecteur : bouton d’écoute → lecteur natif et lecture ; pause et déplacement libre ; en fin de piste, retour au bouton. En erreur, lecteur masqué, message localisé et possibilité de réessayer. Le changement d’écran met l’audio en pause. Le serveur d’aperçu retourne HTTP 206 aux requêtes Range ; compatibilité WebView et supports locaux Android non testée.
- Événement web émis : `vitrine:renouvellement-action`, avec `screen: pass-termine`, `language: fr|en` et `action: next|restart|back`. Il s’agit de la maquette, pas d’un pont Android final. L’hôte doit fournir une cause d’épuisement fiable sans inventer les noms finaux du protocole ; `no_credit` seul est insuffisant.
- Conserver création, identifiant et référence de la vidéo, prises, réponses, langue et contexte de retour à travers pays, offres, échec ou activation. À l’absence de référence, signaler le problème sans effacer ni créer une nouvelle vidéo. Ne pas débiter ni activer par simple navigation. Ces règles restent **à implémenter et valider côté natif**.
- Résultat observé : piste anglaise 43,729 s, 44,1 kHz, WAV 24 bits ; compression 4:1, fenêtre RMS 50 ms, plafond numérique −0,5 dBFS, RMS −10,37 dBFS. Aucun échantillon écrêté ; vitesse et hauteur inchangées mais dynamique modifiée et bruit possiblement augmenté. Mesures et scripts dans les preuves.
- Recette à faire sur appareil : langue FR/EN et voix correspondante, lecture complète et seek tactile, appel/interruption puis reprise, volume acoustique réel, retour système, écran verrouillé, erreur média, activation confirmée et conservation durable, y compris redémarrage ; première fin gratuite et expiration payée doivent rester distinctes.

## 7. Travaux à réaliser avant validation

A. **Cause native** : le pont actuel `no_credit` ne distingue pas crédits gratuits et expiration payée. Définir une cause fiable de droits, raccorder les deux écrans distincts et éviter toute perte de vidéo ou prises. La portée de sauvegarde après expiration reste à arbitrer.

B. **Persistance et caméra** : implémenter et vérifier sur appareils CameraX, permissions et refus, reprise de session, conservation des quatre prises, retour système, montage, même vidéo, export, partage, clavier et insets. `sessionStorage`, faux callbacks et vidéo d’exemple ne prouvent pas la conservation réelle.

C. **Règles métier** : 3 crédits et moment de débit sont issus d’un contrat TEST_ONLY, non validés en production ; conserver l’idée de première action acceptée pour une vidéo finale distincte tant que le contrat est confirmé. Express : 6 vidéos distinctes/24 h selon plan, un partage et un enregistrement de la même vidéo ne font qu’une utilisation. Prix Express 500 FCFA et Pro 3 000 FCFA uniquement selon configuration/pays. Boutique 7 500 FCFA mentionné sous réserve mais absent des offres observées ; ne pas créer une offre sur supposition. Traiter idempotence et échecs.

D. **Qualité et conformité** : relire intégralité FR/EN, écouter les voix et vérifier leurs droits ; valider le contenu des autres voix et les traductions. Tester toutes branches des questionnaires, erreurs, boutons et retours ; valider contraste orange/blanc mesuré 3,20:1 et cibles tactiles. La palette est verrouillée : soumettre tout changement à validation.

E. **Aucun service de production supplémentaire** : aucun serveur/API distante, authentification cloud, Kkiapay ou paiement réel dans ce livrable. Ne pas présenter la simulation comme une intégration terminée.

## 8. Mode d’emploi de la cartographie JSON

`inventaire_archive` énumère chemins, tailles et SHA-256 exacts du ZIP ; `ecrans_et_etats` et `observations_228` contiennent routes, textes et contrôles observés par langue et taille ; `questionnaires` et `guides` contiennent données et manifestes ; `navigation_et_contrats` décrit les transitions et limites ; `medias` comprend les métadonnées ; `blocages_et_limites` répertorie les suites obligatoires. `historique_cartographie_precedente` est uniquement un instantané ancien et ne doit pas primer sur les sections courantes. Un contrôle automatique réussi n’est pas une validation humaine ou native.
