# Comparaisons d’écrans V10 — référence et candidate

Captures navigateur Playwright/Chromium, même viewport pour chaque paire, échelle 1 CSS px, sans émulateur Android.

## Préparation du gabarit — avant les questions

La référence et la candidate utilisent l’illustration officielle localisée (`montre.webp` / `en/montre-en.webp`) avec le même facteur proportionnel. La candidate garde cette composition comme couche visuelle et couvre uniquement les commandes imprimées avec de vrais contrôles HTML opaques : audio, lecteur et Suivant. L’image n’est pas une surface interactive et aucun hotspot transparent ne la remplace. Quand la hauteur native dépasse la surface, le même cadre unique est rendu à sa largeur utile et le viewport défile verticalement ; aucune copie latérale n’est utilisée. Voir [EDGE-SURFACE-DIAGNOSTIC.md](./EDGE-SURFACE-DIAGNOSTIC.md).

| Langue / taille | Référence officielle | Candidate | Observation visuelle |
|---|---|---|---|
| FR · compacte 360×800 | [Référence](reference-compact-fr-montre.png) | [Candidate](compact-fr-montre.png) | Composition officielle, bulle, audio et Suivant conservés; les contrôles live couvrent les commandes imprimées sans hitbox transparente. La typographie de l’état lecteur reste la différence dynamique documentée. |
| EN · compacte 360×800 | [Reference](reference-compact-en-montre.png) | [Candidate](compact-en-montre.png) | Même composition et localisation EN; les contrôles Listen, lecteur et Next sont opaques, réels et utilisables. Les éléments décoratifs intégrés à l’image source ne sont pas traités comme zones tactiles. |
| FR · large 430×932 | [Référence](reference-large-fr-montre.png) | [Candidate](large-fr-montre.png) | La composition officielle reste proportionnelle dans le viewport; les contrôles live couvrent les commandes imprimées et restent accessibles. La typographie de l’état dynamique du lecteur reste une différence attendue. |
| EN · large 430×932 | [Reference](reference-large-en-montre.png) | [Candidate](large-en-montre.png) | Texte EN ajusté sans débordement; commandes visibles et voice-over EN vérifié au clic. Aucun fond latéral n’est ajouté; le bas reste accessible par le scroll vertical si nécessaire. |

## Guide avant tournage — symbole audio orange

La maquette source est rendue avec l’adaptation désactivée pour obtenir la référence. La candidate conserve le SVG officiel de haut-parleur orange, le texte localisé et l’action réelle « continuer »; aucun grand portrait ne remplace le symbole.

| Langue / taille | Référence officielle | Candidate | Observation visuelle |
|---|---|---|---|
| FR · compacte 360×800 | [Référence](reference-compact-fr-guide-intro.png) | [Candidate](compact-fr-guide-intro.png) | Symbole, titre, consigne et bouton conservés; retours à la ligne adaptés à 360 px. |
| EN · compacte 360×800 | [Reference](reference-compact-en-guide-intro.png) | [Candidate](compact-en-guide-intro.png) | Icône audio orange conservée; texte EN et CTA réels visibles. |
| FR · large 430×932 | [Référence](reference-large-fr-guide-intro.png) | [Candidate](large-fr-guide-intro.png) | Pas de photo ajoutée; mêmes éléments officiels, espaces et retours à la ligne influencés par la largeur. |
| EN · large 430×932 | [Reference](reference-large-en-guide-intro.png) | [Candidate](large-en-guide-intro.png) | Symbole orange et CTA EN vérifiés visuellement; pas de portrait ajouté. |

## Résultat après montage — WebView et lecteur Android distincts

La paire `reference-compact-fr-result.png` / `compact-fr-result.png` (et les paires EN, ainsi que les captures `large-*-result.png`) compare uniquement la maquette d’origine à la page adaptative Web. Elle ne représente pas l’écran Android qui s’affiche après un rendu réussi. Le code de `MainActivity` vérifie le succès, réinitialise la WebView sur `s-result`, puis place `FINAL_PLAYER` au premier plan avec un vrai `TextureView` alimenté par le MP4. Les actions natives déclenchent le lecteur, le sélecteur Android de partage, l’enregistrement local et la création d’une nouvelle session. La WebView n’est derrière que le contexte, pas la preuve de l’écran post-rendu. La capture navigateur montre au contraire un panneau placeholder avec une commande d’ouverture; elle ne prouve ni un montage réussi, ni une lecture Android.

La candidate Web résultat a été rapprochée de la référence sans y plaquer l’affiche : titre et sous-titre officiels localisés, panneau vidéo sombre proportionné selon le cadre de la maquette, compteur de crédits test actuel séparé, partage vert, enregistrement orange et recommencement en bouton contour. Les commandes restent des éléments HTML distincts. Pour le lecteur natif, la composition a été rapprochée du même titre/sous-titre et de la hiérarchie des actions, avec les vraies commandes de lecture/seek/relecture, boutons natifs colorés, solde « crédits test » local dynamique et copie musique/aperçu. L’étiquette native « Partager la vidéo » est volontairement plus exacte que « WhatsApp » : l’action réelle ouvre le sélecteur Android et laisse choisir l’application.

| Vue et paire | Différence corrigée | Écart conservé / pourquoi |
|---|---|---|
| Résultat FR, Web compact · [référence](reference-compact-fr-result.png) / [candidate](compact-fr-result.png) | Titre, sous-titre, noir du lecteur, crédits dynamiques, code couleur des 3 actions. | La candidate Web garde logo, statut de simulation et notes de crédits en haut; ces informations obligatoires n’apparaissent pas dans l’affiche officielle. Le contenu dépasse le premier écran compact et reste défilable. |
| Résultat EN, Web compact · [référence](reference-compact-en-result.png) / [candidate](compact-en-result.png) | Même structure et libellés anglais, compteur dynamique. | Mêmes notes de simulation/scroll; aucune allégation qu’un partage Android ou un rendu a été testé dans Chromium. |
| Résultats FR/EN larges · `large-*-result.png` et variantes Pass | Titre/sous-titre officiels restaurés aussi pour Express/PRO; leurs durées simulées (24 h / 30 jours), compteur de crédits générique, sauvegarde, partage et reprise sont distincts et localisés. | Les affiches Pass gardent leur fond illustré bleu fusionné; la candidate ne le plaque pas comme écran. Les bénéfices sont affichés comme texte d’information; le détail Pass, lire, partager, enregistrer et recommencer restent des commandes séparées. Les durées sont simulées et accélérées, pas des durées réelles. |
| Lecteur Android `FINAL_PLAYER` post-rendu | Titre/sous-titre et hiérarchie visuelle d’actions rapprochés; lecture, seek, replay, partage, sauvegarde et redémarrage restent des commandes natives existantes. | Aucun screenshot Android n’est revendiqué par cette galerie. La vidéo réelle, l’échelle du `TextureView`, la barre système, la densité et le sélecteur de partage dépendent de l’appareil; validation sur appareil requise. |

### Audit des ressources du poster résultat et de « Écoute bien ! »

Les deux posters FR/EN (dont `video-result.webp`) sont bien les ressources officielles présentes dans le ZIP de la maquette et identiques octet pour octet à celles empaquetées. Le ZIP fournit ces écrans comme illustrations aplaties : aucun calque séparé pour le ruban de crédits, les boutons, les vagues de bas de page, le décor ou les ornements n’a été trouvé. Le bandeau de marque de « Écoute bien ! » et le crop approuvé du présentateur peuvent être isolés; le fond photographique et traits/flèches sont fusionnés dans l’image d’origine. Aucune ressource existante ne permet de reconstruire fidèlement ces éléments comme couches indépendantes. Les ajouter avec un tracé inventé ou réutiliser le poster complet créerait précisément le faux décor / les hotspots factices exclus par la demande; cet écart demeure explicitement documenté.

Les vues restantes de la galerie sont comparées dans `comparison.html`: accueil, secteurs, spécialités, présentations et formats par branche, questions, guides, Pass, réseau, chargement, résultat et fin de Pass, en FR/EN et vues compactes/larges. Les écarts qui persistent sont ceux de mode de rendu (HTML responsive vs illustration aplatie), des retours à la ligne/hauteur du viewport, des affordances dessinées qui ne sont pas des contrôles, du statut de test et du contenu plus long défilable; aucun artwork aplati n’est réutilisé comme écran interactif. Les différences propres à « Écoute bien ! » sont détaillées plus haut.

## Limites de cette comparaison

La version candidate n’est pas une copie aplatie : l’audio, Suivant et Continuer sont des contrôles DOM indépendants. Le poster « Écoute bien » contient des détails photographiques et des ornements (fond de boutique, rayons/flèches, curseur dessiné) fusionnés dans une seule image. Le ZIP ne fournit pas ces éléments comme calques séparés; le présentateur et la bande d’en-tête ont pu être isolés proprement. Le reste du fond et les gestes décoratifs ne sont donc pas inventés ni présentés comme isolés : leur différence visuelle persiste et est signalée.

Le navigateur a vérifié l’activation des commandes et la requête des voix FR/EN, mais ne remplace pas le test physique Android. L’audit complet et ses limites figurent dans [README.md](README.md) et [audit-results.txt](audit-results.txt).
