# Comparaisons d’écrans V10 — référence et candidate

Captures navigateur Playwright/Chromium, même viewport pour chaque paire, échelle 1 CSS px, sans émulateur Android.

## Préparation du gabarit — avant les questions

La référence est l’illustration officielle localisée (`montre.webp` / `en/montre-en.webp`) affichée à la taille du viewport. La candidate reconstruit l’interface avec des éléments HTML, l’en-tête officiel isolé et le crop du présentateur extrait de l’illustration d’origine; l’image complète et ses zones ne sont pas rendues dans l’interface.

| Langue / taille | Référence officielle | Candidate | Observation visuelle |
|---|---|---|---|
| FR · compacte 360×800 | [Référence](reference-compact-fr-montre.png) | [Candidate](compact-fr-montre.png) | En-tête officiel, présentateur en posture d’écoute, bulle « Écoute bien ! », commande audio orange et Suivant présents. Le fond photo détaillé, les traits d’emphase et les flèches décoratives du poster restent différents; les contrôles sont de vrais boutons. |
| EN · compacte 360×800 | [Reference](reference-compact-en-montre.png) | [Candidate](compact-en-montre.png) | Même composition et localisation EN; commande Listen et Next utilisables. Les éléments décoratifs intégrés à l’image source ne sont pas reproduits comme fausses zones tactiles. |
| FR · large 430×932 | [Référence](reference-large-fr-montre.png) | [Candidate](large-fr-montre.png) | Le crop du présentateur et les contrôles restent dans le viewport; la composition s’étire en hauteur selon le grand format. L’arrière-plan détaillé et les flèches restent une différence connue. |
| EN · large 430×932 | [Reference](reference-large-en-montre.png) | [Candidate](large-en-montre.png) | Texte EN ajusté sans débordement; commandes visibles et voice-over EN vérifié au clic. Différence décorative du fond signalée ci-dessus. |

## Guide avant tournage — symbole audio orange

La maquette source est rendue avec l’adaptation désactivée pour obtenir la référence. La candidate conserve le SVG officiel de haut-parleur orange, le texte localisé et l’action réelle « continuer »; aucun grand portrait ne remplace le symbole.

| Langue / taille | Référence officielle | Candidate | Observation visuelle |
|---|---|---|---|
| FR · compacte 360×800 | [Référence](reference-compact-fr-guide-intro.png) | [Candidate](compact-fr-guide-intro.png) | Symbole, titre, consigne et bouton conservés; retours à la ligne adaptés à 360 px. |
| EN · compacte 360×800 | [Reference](reference-compact-en-guide-intro.png) | [Candidate](compact-en-guide-intro.png) | Icône audio orange conservée; texte EN et CTA réels visibles. |
| FR · large 430×932 | [Référence](reference-large-fr-guide-intro.png) | [Candidate](large-fr-guide-intro.png) | Pas de photo ajoutée; mêmes éléments officiels, espaces et retours à la ligne influencés par la largeur. |
| EN · large 430×932 | [Reference](reference-large-en-guide-intro.png) | [Candidate](large-en-guide-intro.png) | Symbole orange et CTA EN vérifiés visuellement; pas de portrait ajouté. |

## Limites de cette comparaison

La version candidate n’est pas une copie aplatie : l’audio, Suivant et Continuer sont des contrôles DOM indépendants. Le poster « Écoute bien » contient des détails photographiques et des ornements (fond de boutique, rayons/flèches, curseur dessiné) fusionnés dans une seule image. Le ZIP ne fournit pas ces éléments comme calques séparés; le présentateur et la bande d’en-tête ont pu être isolés proprement. Le reste du fond et les gestes décoratifs ne sont donc pas inventés ni présentés comme isolés : leur différence visuelle persiste et est signalée.

Le navigateur a vérifié l’activation des commandes et la requête des voix FR/EN, mais ne remplace pas le test physique Android. L’audit complet et ses limites figurent dans [README.md](README.md) et [audit-results.txt](audit-results.txt).
