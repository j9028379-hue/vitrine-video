# Journal d'intégration Lot 17

> **Actualisation du parcours :** les descriptions antérieures ci-dessous sont conservées à titre historique. L’ordre courant est questions → introduction aux consignes → exemple de la scène et écoute → « Commencer à filmer » → Parle fort → « Commencer à filmer » → demande caméra native. Voir `LOT17_CORRECTION_COMMENCER_FILMER.md`. Le Retour système avant le premier script reste non résolu.


Base `9f281544d394847d0e49bbda706ca2fd1f668d39`. Changements dans la maquette et son adaptateur web uniquement.

1. Projection inter-documents des IDs natifs, distinction capture provisoire/acceptée, reprise isolée, restauration native avec trous, rendu ordonné et nettoyage de la projection après rendu vérifié. Voir `LOT17_CAPTURE_ID_CONTINUITY.md`.
2. Retour web centralisé sur `handleBack`, appelé par `handleAndroidBack` et les boutons ; prise en charge de Pays, révision web, scènes, dialogues et écrans secondaires. Chargement anticipé du bridge par `touch.js`, avec fallback Android existant.
3. Restauration des 17 IDs marchands et deux IDs package historiques si spécialité connue ; confirmation avant changement de modèle lorsqu'un brouillon est présent ; même modèle connu sans resélection native destructrice. Restauration des champs depuis la référence native, y compris `promo` et `fin` ; protection contre l'écrasement par un écran sans formulaire.
4. Parcours questions → Parle fort → introduction → scène 1. Présentation textuelle d'accueil clarifiée sans changer l'audio. Guide : indication « GUIDE » et compteur web retirés, exemple étiqueté, accès aux consignes conservé ; retour visible en revue web.
5. Insets natifs exposés en variables CSS sans zoom global ; contrôle navigateur avec valeurs simulées. Message de rendu web générique sans chemin brut et bouton de réessai relié. Pass : erreur/annulation débloque, double clic bloqué ; aucun paiement réel simulé comme succès.

Aucun Kotlin/Java, moteur, ZIP, prix, image, vidéo, MP3 ou association audio n'a été changé. Le code natif affiche néanmoins son propre compteur de scène et peut transmettre des messages d'exception en clair : restrictions et limites documentées dans `LOT17_CAMERA_UI_BOUNDARY.md`. Les termes exacts « Scène prise » et « Continuer ma scène » ne figurent pas dans les sources V17 inspectées ; `,N` existe comme ponctuation de code minifié, pas comme texte visible observé dans les scènes Chromium testées. La cause d'un éventuel texte sur appareil ou ancienne interface n'a pas été identifiée ; ne pas déclarer ce cas corrigé.

Sauvegarde avant reprise : [archive Drive des preuves et du patch initial]([source Google Drive non publiée]), taille et MD5 comparés. Nettoyage limité à des extractions de vérification et archives locales dont la copie Drive correspondante a été vérifiée ; sources et ressources de production conservées.

L'aperçu `tools/v17_preview_server.cjs` sert les mêmes fichiers V17 avec un adaptateur **navigateur seulement**, un bandeau explicite et aucune opération native réussie ; les appels non disponibles retournent une erreur/annulation simulée. Il ne modifie pas l'application Android. Test : `node tools/test_v17_preview.cjs` pendant son exécution.
