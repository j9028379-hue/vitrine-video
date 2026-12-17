# Revue des retouches — présentations beauté

**Validation visuelle utilisateur : acceptée pour Coiffeur, Coiffeuse et Esthéticienne, y compris le compromis de la bulle.** Cette validation ne constitue ni une écoute humaine des MP3, ni une vérification Android réelle, ni une autorisation de compilation finale.

## Comparaison à regarder en premier

- `three-specialties-small-large-reference-before-during.png` : Coiffeur, Coiffeuse et Esthéticienne ensemble, en 320×640 et 430×932, avec référence, avant, pendant et après lecture.
- `comparisons/comparison-320x640-coiffeuse.png` et `comparisons/comparison-430x932-estheticienne.png` : vérification détaillée des deux scènes concernées.
- `message-overlap-risk-before-compromise.png` : contrôle de la zone à risque avant le compromis.

## Correction du bas Coiffeuse / Esthéticienne

Le bouton Suivant live couvre désormais toute l'emprise du bouton bleu aplati de la référence. Il reprend le traitement bleu/orange de la référence, reste un vrai bouton fonctionnel et ne laisse plus apparaître un second bouton bleu derrière lui.

Pour Coiffeur, le rendu de la référence choisie Drive reste distinct de l'affiche embarquée.

## Décision de retouche

Les fichiers de référence restent inchangés dans `vitrine-video-app/src/main/assets/mockup/v10/assets/images/presentation-references/`.

Les éléments aplatis sont masqués par de vrais éléments DOM séparés : badge, retour, bouton d'écoute, lecteur en lecture et bouton Suivant. Le message live a été légèrement agrandi et recalé pour couvrir entièrement le texte et les bords imprimés.

Pour Coiffeuse et Esthéticienne, la bulle aplatie passe sous une main, une cape ou une serviette. Une suppression par inpainting aurait pu déformer une personne ou un détail important. Ce compromis conserve donc la photo originale et recouvre la zone avec la carte fonctionnelle existante, sans créer de nouveau personnage, décor ou design.

## Vérifications exécutées

- Captures finales : `320x640-*` et `430x932-*` en états avant, pendant et après lecture.
- Six combinaisons écran/spécialité contrôlées : Coiffeur, Coiffeuse, Esthéticienne × petit/grand téléphone.
- Aucun `pageErrors`.
- Aucun chevauchement lecteur/Suivant.
- Les positions de Suivant restent fixes avant, pendant et après lecture.
- Le Suivant Coiffeuse/Esthéticienne est bien le contrôle live bleu unique attendu.
- Les hit-tests des vrais contrôles sont positifs et `pointerEvents` est actif.
- Les fichiers audio démarrent et atteignent leur durée native dans le contrôle navigateur.
- Le test de flux natif/bridge `npm run test:v10-native-flow` passe.
- Ce test natif ne remplace pas un essai sur appareil Android réel.
- Aucune compilation locale ni compilation finale autorisée n'a été lancée volontairement par l'agent. Un workflow CI automatique du push `e193fc0` a toutefois exécuté `Assemble Release APK` puis échoué à la signature/audit; aucune livraison approuvée n'a été produite.

La correspondance humaine des voix n'est pas déclarée vérifiée par ce dossier : la lecture humaine reste à faire séparément.
