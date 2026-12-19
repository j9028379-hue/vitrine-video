# Revue publique des écrans V10 — série de validation

> **Statut actuel : les trois présentations beauté (Coiffeur, Coiffeuse, Esthéticienne), y compris le compromis de la bulle, sont validées visuellement par l’utilisateur.** Toutes les nouvelles captures restent des rendus Chromium/Playwright à tailles mobiles émulées — **pas des captures Android**. Aucune compilation locale ni compilation finale autorisée n’a été lancée volontairement par l’agent; un workflow CI automatique du push `e193fc0` a toutefois exécuté `Assemble Release APK` avant d’échouer à la signature/audit, sans livraison approuvée.
>
> Les images n’incluent pas de vidéo tournée ni de données personnelles. Chaque PNG est statique; le prototype HTML conserve de vrais boutons et commandes audio distincts, mais cette galerie n’est pas une démo web interactive. GitHub Pages n’est pas configuré.
>
> Cette page conserve les états historiques et les limites de preuve des écrans A à E. L’audit responsive global des autres écrans est maintenu dans `README.md` et `audit-results.txt` de ce dossier; les captures beauté post-correction et les liens Drive accessibles sont dans `../v10-presentation-retouch-review/`.

## A — Accueil et présentation après choix de langue

Les trois états utilisent exactement les mêmes dimensions, échelle CSS 1, langue française et cadrage. « En cours » montre le vrai MP3 de présentation avec le lecteur remplaçant le bouton d’écoute dans le même emplacement. Pour vérifier le retour d’état sans attendre les 45,9 secondes complètes, le test navigateur a lu la voix, puis sauté près de la fin et accéléré la dernière seconde; l’événement audio `ended` s’est produit et l’interface est revenue à l’état initial.

| Format / état | Capture publique | Origine |
|---|---|---|
| Téléphone 430×932 — avant lecture | [PNG](intro-fr-phone-before.png) | Navigateur Chromium |
| Téléphone 430×932 — pendant lecture | [PNG](intro-fr-phone-playing.png) | Navigateur Chromium; vrai lecteur audio en lecture |
| Téléphone 430×932 — après fin | [PNG](intro-fr-phone-after.png) | Navigateur Chromium; fin audio constatée puis commandes réinitialisées |
| Petit écran 320×640 — avant lecture | [PNG](intro-fr-small-before.png) | Navigateur Chromium |
| Petit écran 320×640 — pendant lecture | [PNG](intro-fr-small-playing.png) | Navigateur Chromium; vrai lecteur audio en lecture |
| Petit écran 320×640 — après fin | [PNG](intro-fr-small-after.png) | Navigateur Chromium; fin audio constatée puis commandes réinitialisées |

**Contrôle de géométrie automatisé :** Suivant garde exactement la même position et taille dans les trois états : `y=868, h=54 CSS px` à 430×932; `y=576, h=54 CSS px` à 320×640. Il reste dans l’écran et cliquable. Le lecteur occupe le même emplacement réservé que le bouton d’écoute; le décor inférieur est limité à la zone de contenu, séparée du pied de page des commandes. Les deux vues tiennent sans défilement initial (`scrollTop=0`). Ce sont des preuves navigateur, pas Android.

| État A antérieur (pour comparaison) | Capture | Statut |
|---|---|---|
| Ancienne capture au repos | [PNG](compact-fr-intro.png) | Capture précédente conservée; les six images datées des états ci-dessus sont les références de cette correction. |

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
| « Écoute bien ! » — composition et commandes | [Rendu officiel proportionnel](compact-fr-montre.png) · [Affiche de référence](reference-compact-fr-montre.png) · [Pilote 320/360/430](../v10-montre-pilot/README.md) | Navigateur Chromium + ZIP officiel | La composition officielle localisée reste la couche visuelle; audio, lecteur et Suivant sont de vrais contrôles opaques avec les IDs historiques. | Les états dynamiques ne peuvent pas reprendre exactement la typographie imprimée tout en affichant la valeur/lecture réelle. Les éléments décoratifs restent ceux de l’image officielle; aucun calque inventé ni hotspot transparent. |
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

## Diagnostic plein écran et raccords

Le diagnostic reproductible des dimensions natives, de la surface réellement mesurée, du cadre proportionnel, des gutters et de la stratégie de prolongement par famille est documenté dans [EDGE-SURFACE-DIAGNOSTIC.md](./EDGE-SURFACE-DIAGNOSTIC.md). Pour « Écoute bien », la composition officielle unique atteint maintenant la largeur utile à son ratio natif ; lorsque sa hauteur dépasse la surface, le viewport défile verticalement. Aucune bande latérale ni répétition de bulle ou de pointeur n’est fabriquée. Les actions des posters sont des contrôles DOM peints et visibles ; l’audit rejette les hitboxes transparentes.

## Ce que cette page valide — et ne valide pas

- Les captures et liens pointent vers le dépôt public; les pages d’image GitHub ont répondu sans session connectée (`logged_in=no`) lors du contrôle. GitHub Pages n’est pas configuré (endpoint Pages : 404), donc cette page est un index de revue dans le dépôt, pas une galerie hébergée autonome.
- La documentation de l’audit recense désormais 158 captures Chromium/Playwright sur 320×640, 360×800 et 430×932, en français et en anglais; elle indique aussi zéro erreur JavaScript et zéro ressource essentielle en échec dans ce run. Cela ne constitue pas une validation Android.
- Les interactions doivent encore être examinées sur le prototype avec ses vrais contrôles. Les images PNG seules sont statiques.
- Le partage Android, le signal de sélection d’application, le rendu natif, la caméra, la vidéo montée et la reprise au retour nécessitent des preuves natives ciblées; ils ne sont pas démontrés par cette galerie.
- **Compilation automatique constatée sur la galerie précédente :** le push du commit `849bf9c2c169ecc3c0a28a5a902f3c923935328f` a lancé le workflow Beauté T4 (run `49998986820`), qui a réussi ses tests, exécuté `Assemble Release APK` et téléversé une candidate signée par une clé temporaire de vérification CI. Cette candidate n’est pas une livraison approuvée ni une signature de production; elle n’est pas à installer. Le workflow Vitrine Video CI associé (run `49998986839`) a échoué avant l’exécution des jobs, signalé comme problème de fichier workflow.
- **Garde-fou actuel :** les workflows ignorent les changements limités à `docs/**`, aux assets de la maquette responsive V10, aux fichiers de workflow et aux outils d’audit V10 non générateurs d’APK. Les tests/candidates restent déclenchables manuellement (`workflow_dispatch`) après approbation.
- La validation visuelle beauté est enregistrée dans `../v10-presentation-retouch-review/REVIEW.md`; elle ne remplace ni l’écoute humaine des voix ni un essai Android réel.
