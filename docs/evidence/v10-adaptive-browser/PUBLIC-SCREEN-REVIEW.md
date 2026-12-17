# Revue publique des écrans V10 — série de validation

> **Statut : à examiner, aucune approbation d’écran enregistrée.** Cette galerie contient uniquement des captures Chromium/Playwright dans un navigateur simulant des tailles mobiles; **ce ne sont pas des captures Android**. Aucun APK candidat ou final n’a été compilé pour cette revue.
>
> Les images ne contiennent pas de vidéo tournée ni de données personnelles. Les liens ouvrent les fichiers PNG du dépôt public. Les captures sont statiques : elles ne rendent pas les commandes interactives dans cette page. Le prototype HTML utilise des boutons/champs/lecteurs distincts, mais il n’existe pas ici de démo web publique interactive ni de site GitHub Pages activé.

**Tailles relevées :** compact 360×800 et large 430×932 CSS px. Cette première page privilégie les captures compactes en français. Comparaison avec les références officielles : [rapport et planches](SCREEN-COMPARISONS.md).

## A — Accueil et présentation après choix de langue

| Écran / place | Capture | Origine | Interactions montrées et état de la preuve | Écarts ou limites connus |
|---|---|---|---|---|
| Présentation d’accueil — après le choix de langue, avant lecture | [Ouvrir l’image PNG](compact-fr-intro.png) | Navigateur Chromium | Capture de repos seulement. La maquette HTML comporte un vrai bouton de lecture, un lecteur de transport et Suivant. | Aucune capture distincte « audio en cours » ou « audio terminé » dans cette série. La position fixe de Suivant pendant la lecture n’est donc pas démontrée par cette image. |

## B — Secteur → présentation vocale du secteur → formats

| Écran / place | Capture | Origine | Interactions montrées et état de la preuve | Écarts ou limites connus |
|---|---|---|---|---|
| Choix du secteur | [PNG](compact-fr-sector.png) | Navigateur Chromium | Image seule; les choix du prototype sont de vrais contrôles HTML. | Pas une capture Android. |
| Commerce — présentation officielle après le choix du secteur | [PNG](compact-fr-presentation-commerce.png) | Navigateur Chromium | Capture visuelle au repos; la page du prototype possède un lecteur vocal et Suivant réels. | L’image ne prouve ni l’écoute complète ni le positionnement de Suivant pendant la lecture. |
| Commerce — formats disponibles | [PNG](compact-fr-formats-commerce.png) | Navigateur Chromium | Image seule; sélection de format non exécutée depuis cette galerie. | À comparer avec la maquette officielle; ne pas traiter cette vue reconstruite comme une capture Android. |
| Beauté — choix de spécialité | [PNG](compact-fr-specialty.png) | Navigateur Chromium | Image seule. | Les trois spécialités sont séparément couvertes ci-dessous; aucun statut Android. |
| Beauté — Coiffeur : présentation puis formats | [Présentation](compact-fr-presentation-beaute-coiffeur.png) · [Formats](compact-fr-formats-beaute-coiffeur.png) | Navigateur Chromium | Captures au repos; aucun état audio pendant/après n’est joint. | Association de la voix avec spécialité et format à vérifier avant validation. |
| Beauté — Coiffeuse : présentation puis formats | [Présentation](compact-fr-presentation-beaute-coiffeuse.png) · [Formats](compact-fr-formats-beaute-coiffeuse.png) | Navigateur Chromium | Captures au repos; aucun état audio pendant/après n’est joint. | Association de la voix avec spécialité et format à vérifier avant validation. |
| Beauté — Esthéticienne : présentation puis formats | [Présentation](compact-fr-presentation-beaute-estheticienne.png) · [Formats](compact-fr-formats-beaute-estheticienne.png) | Navigateur Chromium | Captures au repos; aucun état audio pendant/après n’est joint. | Association de la voix avec spécialité et format à vérifier avant validation. |
| Restauration — présentation puis formats | [Présentation](compact-fr-presentation-resto.png) · [Formats](compact-fr-formats-resto.png) | Navigateur Chromium | Captures au repos; lecteur vocal présent dans la maquette interactive, pas pilotable depuis cette page. | L’écoute et l’association de la voix ne sont pas attestées par ces images. |

## C — Format choisi → présentation du modèle → informations

| Écran / place | Capture | Origine | Interactions montrées et état de la preuve | Écarts ou limites connus |
|---|---|---|---|---|
| Aperçu/préparation du gabarit sélectionné, avant les questions | [PNG](compact-fr-template-preview.png) | Navigateur Chromium | Capture statique; la maquette HTML prévoit les commandes séparées « Écouter le conseil » et « Continuer vers les questions ». | Cette image seule ne prouve pas que la voix correspond au secteur, à la spécialité et au modèle choisis. Vérification de cette association encore requise. |
| « Écoute bien ! » avant les questions | [PNG](compact-fr-montre.png) · [Référence officielle aplatie](reference-compact-fr-montre.png) | Navigateur Chromium + référence ZIP | Capture statique. Le bouton d’écoute et Suivant sont des contrôles distincts dans le prototype. | Voir D : l’affiche officielle est aplatie; la reconstruction ne prétend pas en posséder les calques. |
| Informations obligatoires | [Haut du formulaire](compact-fr-questions-top.png) · [Clavier / défilement](compact-fr-questions-keyboard-scroll.png) | Navigateur Chromium | Champs HTML et bouton visibles dans le prototype; contrôle de hauteur simulé dans le navigateur. | Le clavier est simulé par réduction de hauteur, pas testé sur un clavier Android réel. |

## D — « Écoute bien ! », consigne et revue de la scène 1

| Écran / place | Capture | Origine | Interactions montrées et état de la preuve | Écarts ou limites connus |
|---|---|---|---|---|
| « Écoute bien ! » — présentateur et commandes | [Reconstruction](compact-fr-montre.png) · [Affiche aplatie de référence](reference-compact-fr-montre.png) | Navigateur Chromium + ZIP officiel | Les commandes visibles dans la reconstruction sont de vrais éléments de l’interface, mais l’image est un instantané. | L’affiche source est une image aplatie. Le présentateur original est isolé pour le cadrage; les ornements fusionnés ne sont pas séparés ni présentés comme des calques officiels. Le cadrage adaptatif diffère donc de l’affiche complète. |
| Introduction de la consigne de scène 1 | [PNG](compact-fr-guide-intro.png) | Navigateur Chromium | Image seule; le lecteur de consigne n’est pas montré en lecture ici. | Ne prouve ni lecture audio terminée ni comportement caméra. |
| Scène 1 — écran de guide | [PNG](compact-fr-scene-1-guide.png) | Navigateur Chromium | État de mise en page seulement. | Pas de preuve native de lecture/capture vidéo. |
| Scène 1 — revue | [PNG](compact-fr-scene-1-review-layout.png) | Navigateur Chromium | Revue de disposition uniquement; la capture du navigateur ne valide pas le moteur caméra. | La coordination demandée reste à confirmer en exécution : mettre la vidéo en pause avant le conseil, reprendre seulement sur action volontaire, et arrêter le conseil sur refaire/continuer/quitter, sans sons simultanés. |

## E — « Dans cette scène, parle fort ! » avant le tournage

| Écran / place | Capture | Origine | Interactions montrées et état de la preuve | Écarts ou limites connus |
|---|---|---|---|---|
| Préparation avant lancement de la caméra | [PNG navigateur](compact-fr-film-intro.png) · [Affiche française aplatie](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/images/scene-film-intro.webp) | Navigateur Chromium + ressource du ZIP | Le bouton de démarrage est un vrai contrôle dans le prototype; cette galerie ne lance pas la caméra et ne démontre pas une prise. | L’affiche officielle est aplatie. L’inventaire par nom de fichier n’a pas permis d’identifier avec certitude une voix disant « parle fort »; une ressource audio portant un autre nom n’a pas encore été écoutée/attribuée. Aucune voix officielle n’est revendiquée. |
| Retour / guide de scène 2 (repère visuel existant uniquement) | [PNG navigateur](compact-fr-scene-2-guide.png) | Navigateur Chromium | Capture de guide, pas l’écran de retour que tu veux faire identifier. | **À examiner après réception de ta capture d’écran** : ne pas remplacer ni effacer une prise, et ne pas déduire que cette capture existante est l’écran concerné. |

## Résultat et retour dans l’application

| Écran / place | Capture | Origine | Interactions montrées et état de la preuve | Écarts ou limites connus |
|---|---|---|---|---|
| Résultat / lecteur après montage | [PNG](compact-fr-result.png) · [Pass Express](compact-fr-result-express.png) · [Pass PRO](compact-fr-result-pro.png) | Navigateur Chromium | Maquette visuelle statique avec commandes dessinées comme composants HTML séparés; aucun partage ni enregistrement déclenché depuis la galerie. | Ce n’est **pas** une vidéo réellement montée ni un résultat Android. La reprise native et le retour immédiat dans l’application ne sont pas prouvés ici; aucune promesse de restauration n’est faite sur cette seule preuve navigateur. |

## Ce que cette page valide — et ne valide pas

- Les captures et liens pointent vers le dépôt public; les pages d’image GitHub ont répondu sans session connectée (`logged_in=no`) lors du contrôle. GitHub Pages n’est pas configuré (endpoint Pages : 404), donc cette page est un index de revue dans le dépôt, pas une galerie hébergée autonome.
- La documentation de l’audit recense 160 images Chromium/Playwright, des vues compactes et larges, en français et en anglais; elle indique aussi zéro erreur JavaScript et zéro ressource essentielle en échec dans ce run. Cela ne constitue pas une validation Android.
- Les interactions doivent encore être examinées sur le prototype avec ses vrais contrôles. Les images PNG seules sont statiques.
- Le partage Android, le signal de sélection d’application, le rendu natif, la caméra, la vidéo montée et la reprise au retour nécessitent des preuves natives ciblées; ils ne sont pas démontrés par cette galerie.
- **Aucune compilation finale ou candidate n’est lancée pour cette revue.** Merci de valider ou annoter les écrans concernés; toute correction sera remontrée avant assemblage.
