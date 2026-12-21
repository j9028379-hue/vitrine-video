# Retour — état de réception front-end

> **Actualisation du parcours :** les descriptions antérieures ci-dessous sont conservées à titre historique. L’ordre courant est questions → introduction aux consignes → exemple de la scène et écoute → « Commencer à filmer » → Parle fort → « Commencer à filmer » → demande caméra native. Voir `LOT17_CORRECTION_COMMENCER_FILMER.md`. Le Retour système avant le premier script reste non résolu.


## Implémentation

`handleBack()` dans `android-v17-bridge.js` est appelé par `handleAndroidBack` et par les événements web `action=back`. Le bouton Pays émet désormais l'événement au lieu de naviguer directement. Dialogue HTML ouvert d'abord ; puis route précédente. Kotlin traite déjà les overlays natifs caméra/revue avant l'appel Web ; ce code n'est pas modifié. Le chargement via `assets/touch.js` installe le bridge dès l'exécution des scripts différés ; l'injection Android existante reste le repli.

| Parcours | Retour web / système simulé |
|---|---|
| Accueil, secteurs, spécialités, présentation, formats | Même destination dans les cas de navigateur testés |
| Exemple Beauté | Formats Beauté de la spécialité conservée |
| Questions | Exemple ; les champs sont enregistrés avant la navigation |
| Parle fort → consignes → S1 | Retour vers questions, puis Parle fort, puis consignes respectivement |
| S2, S3, S4 | Scène précédente ; références non supprimées par ce retour |
| Révision web | Retour visible réactivé vers la scène concernée |
| Pays, Pass, résultat | Routes communes dans les cas testés |
| Dialogue de changement de modèle | Premier retour ferme le dialogue sans effacer la création |
| Montage en cours | Retour Web absorbé avec message d'attente ; overlays natifs restent prioritaires |

`tools/test_v17_browser.cjs` compare flèche et appel `handleAndroidBack` sur 17 scénarios, vérifie le dialogue et les positions des quatre flèches à 320×640, 390×844, 412×892 et 831×1893. Les insets 24/32 px ont été simulés. 42 contrôles passent en Chromium ; des captures sont dans `work-evidence/captures-navigateur/`.

## Réserves

Chromium ne prouve ni retour système réel, ni geste Android, ni overlay natif, ni timing exact avant installation du bridge. En particulier un retour système émis avant que le premier script différé ne s'exécute ne peut pas être garanti par le code web seul ; aucun changement Kotlin n'a été fait. Les cas non listés et l'accessibilité réelle doivent être vérifiés sur WebView/appareil. Réception Android : **non effectuée**.
