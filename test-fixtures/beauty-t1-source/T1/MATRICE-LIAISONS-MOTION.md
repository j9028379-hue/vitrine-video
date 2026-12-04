# Matrice de liaison — quatre gabarits beauté, révision candidate

La fiche et les 12 écrans de capture précèdent le montage ; les états A/B/C de chacune des quatre prises ne sont pas des plans montés. Les informations commerciales et les éventuels sous-titres de parole sont deux couches différentes. Les fractions de durée ci-dessous se rapportent à la prise correspondante ; images de fin exclues. Aucun de ces gabarits Web ne se présente comme une implémentation Android Media3 du partenaire.

## T1 — 5 champs, 4 prises, 12 plans

Prises : S1 départ 6 s, S2 geste 7 s, S3 détail 7 s, S4 résultat 7 s. `config/t1-beaute.json` porte les questions et le guide ; `ingenierie/plan.json` porte les 12 plans. Les champs sont nettoyés par `assets/fiche-t2.js` et dessinés par `assets/t2-motion.mjs`. Images à 30 i/s ; chemins relatifs à T1.

| Champ | Guide | Rendu effectif |
|---|---|---|
| `salon` obligatoire | contexte S1 | ouverture P01 ; signature finale P12, entrée animée |
| `service` obligatoire | contexte et consigne S1–S4 | ouverture P01, offre P02, geste P03–P05, résultat dérivé en S4 et fin P12 |
| `ville` facultatif | contexte S1 | ouverture et offre ; réservation P10 ; signature P12 si renseignée |
| `prix` facultatif | non | offre P02 ; rappel de P03 jusqu’à P11 ; signature P12 ; préfixe « À partir de » si nécessaire |
| `contact` facultatif | non | réservation/action S4 et signature P12 si renseigné ; ne pas supposer le canal |

Les textes `geste`, `detail`, `resultat` et `cta` peuvent être des textes dérivés/fixes, pas des réponses supplémentaires. P12 démarre à l’image 792 ; ses entrées `nom/service/lieu_prix/action/contact` sont décalées de 0/6/12/18/24 images et durent 12 images chacune, puis restent visibles jusqu’à la fin selon présence du champ. L’entrée par masque et déplacement appartient au code ; les délais sont lus dans `plan.design.motion.lockup_reponses`. Polices : Pinyon Script, DM Serif Display, Plus Jakarta Sans. Les moments de l’ouverture et des autres compositions sont définis dans le moteur ; tout n’est pas encore déclaratif.

## T2 — 6 champs, variantes A/B/C/D

Questions `formulaire/questions.json`, guide `capture/guide.json`, plan de prises `ingenierie/plan.json`, habillage `formulaire/habillage.json`, moteur `assets/render.worker.mjs` et `assets/texte/modele-visuel.mjs`.

| Champ | Guide | Bloc du film |
|---|---|---|
| `salon` obligatoire | — | signature à partir de l’image 830–840 selon la variante, jusqu’à 900 |
| `service` obligatoire | S1–S4 | révélation à partir de 602–607 jusqu’à 714 |
| `outil` facultatif | S2 | geste à partir de 165–172 jusqu’à 270 |
| `ville` facultatif | — | signature avec nom à partir de 830–840 |
| `prix` facultatif | — | signature après formatage « À partir de … FCFA » |
| `contact` facultatif | — | numéro en signature après confirmation et choix du canal |

La musique A/B/C/D choisit aussi les repères éditoriaux de la variante : les entrées, contrôlées dans `habillage.json`, ne sont pas des sous-titres de voix. Les entrées font 7 images dans la configuration courante ; les légendes hors fin ont une sortie de 4 images, la signature tient jusqu’à 900. Dancing Script et Plus Jakarta Sans sont les polices chargées par ce moteur. Le film peut ouvrir sur S4, puis revenir à S1 : la chronologie d’un film n’est pas l’ordre des écrans. Les phrases fixes de transition sont distinctes des données saisies.

## T3 — 6 champs, scènes à durée variable

`formulaire/questions.json` et `capture/guide.json` guident la saisie ; `plan-t3-candidat.json` donne les champs par scène et les paramètres d’animation lus par `animation-reponses.mjs` et `render.worker.mjs`. Chaque prise est lue à 1×. **Attention : `cible` signifie ici numéro de téléphone.**

| Champ | Guide | Film |
|---|---|---|
| `nom` obligatoire | — | S1 et S4 |
| `service` obligatoire | S1, S3, S4 ; repli S2 | S1 |
| `outil` facultatif | S2 | S2 s’il est renseigné |
| `lieu` facultatif | — | S4 |
| `prix` facultatif | — | S4 avec préfixe « À partir de » |
| `cible` facultatif | — | S4 si renseigné et autorisé |

Les blocs commencent à 10 % de la prise, sont révélés par masque de gauche à droite en 12 images, avec 5 images entre réponses. En S1–S3, ils se terminent à 95 % avec un fondu de sortie sur 6 images ; en S4, les informations restent visibles jusqu’à la dernière image. La validation impose que toutes les réponses puissent apparaître même pour une scène de 60 images. S3 ne déclare aucune réponse. Manrope est utilisée pour le texte commercial et les sous-titres éventuels, fournis et horodatés par le client ; il n’y a pas de transcription automatique.

## T4 — 8 champs, scènes à durée variable

`formulaire/questions.json`, `capture/guide.json`, `plan-montage.json` (schéma `/2`) et `render.worker.mjs`. Les repères ci-dessous sont ceux d’une timeline de référence de 900 images ; ils sont adaptés à la durée de chaque prise. Les sources restent à 1×.

| Champ | Guide | Film : fenêtre de référence |
|---|---|---|
| `nom` obligatoire | — | signature S4 à partir de 755 |
| `service` obligatoire | S1 et S4 | S1 30–130, S2 336–413 |
| `geste` facultatif = public visé | S2 | S2 200–320 |
| `detail` facultatif | S3 | S3 538–596 |
| `lieu` facultatif | — | signature S4 |
| `telephone` facultatif | — | signature S4 après autorisation |
| `prix` facultatif | — | signature S4 après confirmation, devise et type |
| `action` facultative | — | action S4 après confirmation |

Fondus réglés dans chaque bloc `plan.textes`. `plan.effets` décrit les fenêtres des volets, bandes, lumières, zooms, voile, diagonale, diptyque et assombrissement ainsi que les principales intensités. Le code conserve les algorithmes et certaines géométries des effets. Cormorant Garamond et DM Sans sont chargées ; DM Sans sert aussi aux sous-titres manuels distincts. Les paramètres ont des limites validées par le worker et le schéma local ; la protection des fins sonores ne comprend pas les paroles.

## Musique et limites communes

Chaque gabarit contient ses propres quatre pistes, avec leurs crédits ; une seule piste est utilisée par export. Les règles de rotation des modèles beauté ne sont pas le cycle 1→2→3→4 du partenaire ; elles n’ont pas été changées par cette révision. Le contrat Android, la caméra et le micro sur téléphone physique n’ont pas été testés. Les fichiers déjà validés ne changent pas. Les contrôles automatiques ne remplacent pas la relecture des textes, de l’audio, des contrastes et des images.
