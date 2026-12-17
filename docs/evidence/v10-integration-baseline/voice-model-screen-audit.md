# Audit de raccordement voix — maquette V10

**État : rapprochement technique effectué; paroles non transcrites.** Ce relevé évite de présenter un texte visible comme une transcription audio. La présence, le nom, la durée et la sélection d’un MP3 ne révèlent pas ce qui est effectivement prononcé.

## Parcours et écrans

| Moment du parcours | Écran HTML | Texte visible vérifiable | Voix / modèle sélectionné | État du raccordement |
|---|---|---|---|---|
| Choix du modèle | `s-formats-commerce`, `s-formats-resto` ou `s-formats-beaute` | Nom et description du format | Voix explicative de présentation (Commerce/Restauration: voix de secteur; Beauté: voix de spécialité) | Les appels de lecture et la sélection du modèle sont raccordés dans le HTML/JS. Cette voix explique l’offre/les formats, ce n’est pas encore un texte transcrit. |
| Préparation du modèle | `s-montre` — « Écoute bien ! » | Affiche officielle aplatie; commande HTML séparée « Lire la consigne » et bouton « Suivant » | Commerce: `vo-montre-t1..t4.mp3`; Restauration: `vo-montre-r1..r4.mp3`; Beauté: pas de banque `vo-montre-b*` déclarée dans le code | Le modèle choisi pilote la voix Commerce/Restauration. L’affiche n’est pas traitée comme des commandes interactives. Les paroles MP3 ne sont pas établies. |
| Consignes de tournage, une par scène | `s-capture` en état `guide` | Textes de guide, « À filmer », « À éviter », action et exemple sont rendus selon le gabarit | Banque d’audio propre au gabarit et à la scène; détail ci-dessous | Le lien technique gabarit/scène/fichier existe. Le caractère mot-à-mot entre narration et texte visible reste **non vérifié**. |
| Enregistrement / vérification | `s-capture` en états enregistrement et vérification | Consigne et contrôles de capture/relecture | Aucun nouveau MP3 de guide n’est déduit pour ces écrans | Ne pas confondre la narration du guide avec la parole libre de la personne filmée. |

## Correspondance audio de guide par modèle

Chaque ligne représente les quatre fichiers, scènes 1 à 4. Le rendu utilise la banque de langue correspondante (FR ou `assets/audio/en/`). Écran de lecture : `s-capture`, étape `guide`. Les nombres de scènes proviennent des références `scene-audio-source` dans `index.html` et de la sélection `audiosForFlow()`; ce sont des associations déclarées par l’application, pas une écoute du contenu.

| Modèle | Scènes 1–4 (FR; EN = même nom sous `assets/audio/en/`) | Banque / spécialité |
|---|---|---|
| Commerce T1 | `scene1-guide.mp3` · `scene2-guide.mp3` · `scene3-guide.mp3` · `scene4-guide.mp3` | Générique T1 |
| Commerce T2 | `t2-scene1-guide.mp3` · `t2-scene2-guide.mp3` · `t2-scene3-guide.mp3` · `t2-scene4-guide.mp3` | T2 |
| Commerce T3 | `t3-scene1-guide.mp3` · `t3-scene2-guide.mp3` · `t3-scene3-guide.mp3` · `t3-scene4-guide.mp3` | T3 |
| Commerce T4 | `t4-scene1-guide.mp3` · `t4-scene2-guide.mp3` · `t4-scene3-guide.mp3` · `t4-scene4-guide.mp3` | T4 |
| Restauration R1–R4 | Pour chaque `Rn`: `rN-scene1-guide.mp3` · `rN-scene2-guide.mp3` · `rN-scene3-guide.mp3` · `rN-scene4-guide.mp3` | Banque distincte par R1, R2, R3 ou R4 |
| Beauté B1 — Coiffeur / Coiffeuse | `b1-coiffeur-scene1-guide.mp3` … `b1-coiffeur-scene4-guide.mp3` | Une banque partagée par Coiffeur et Coiffeuse |
| Beauté B1 — Esthéticienne | `b1-estheticienne-scene1-guide.mp3` … `b1-estheticienne-scene4-guide.mp3` | Banque Esthéticienne |
| Beauté B2 — Coiffeur / Coiffeuse | `b2-coiffeur-scene1-guide.mp3` … `b2-coiffeur-scene4-guide.mp3` | Banque Coiffeur (partagée Coiffeur/Coiffeuse) |
| Beauté B2 — Esthéticienne | Les mêmes quatre fichiers `b2-coiffeur-sceneN-guide.mp3` | Les références HTML portent `data-bank="estheticienne"`, mais réutilisent les fichiers nommés `coiffeur`; vérifier la pertinence des paroles et des voix avant de conclure que ce partage est voulu. |
| Beauté B4 — toutes spécialités | `b4-commun-scene1-guide-v2.mp3` … `b4-commun-scene4-guide-v2.mp3` | Banque commune, images distinctes selon spécialité |

Les définitions de scènes ont des contenus textuels variables par modèle dans `index.html` (objets `SCENES`, `T2_SCENES`, `T3_SCENES`, `T4_SCENES`, `R1_SCENES`…`R4_SCENES`, `B1_SCENES`, `B2_SCENES`, `B4_SCENES`). Ces valeurs alimentent l’écran de guide. **Il manque une transcription vérifiée des fichiers MP3 pour associer chacune des formulations effectivement prononcées à ces textes**, y compris en anglais.

## Voix des écrans amont / narration explicative

Ces fichiers ne sont pas les quatre consignes de scène. Le code relie les commandes de lecture correspondantes aux écrans indiqués; le texte exact parlé n’est pas disponible sous forme de transcription vérifiée dans les sources inspectées.

| Écran / action | Fichier(s) déclaré(s) | Affectation visible dans le code |
|---|---|---|
| Accueil, présentation de l’application | `vo-accueil-presentation.mp3` (+ variante EN) | Contrôle de narration sur l’accueil |
| Présentation Commerce | `vo-secteur-commerce.mp3` (+ EN) | Présentation Commerce |
| Présentation Restauration | `vo-secteur-resto.mp3` (+ EN) | Présentation Restauration |
| Présentation Coiffure & Beauté | `vo-presentation-coiffeur.mp3`, `vo-presentation-coiffeuse.mp3` ou `vo-presentation-esth.mp3` (+ EN) | Depuis la correction, choix selon la spécialité sélectionnée; le même mapping est utilisé dans l’aperçu des formats Beauté |
| Fichier présent mais non attribué à une commande active dans le parcours inspecté | `vo-presentation-beaute.mp3` (+ EN) | Conservé dans les ressources; ne pas l’affecter à un écran sans retrouver sa destination officielle |
| « Écoute bien ! » — Commerce | `vo-montre-t1.mp3` … `vo-montre-t4.mp3` (+ EN) | Fichier choisi selon T1–T4 |
| « Écoute bien ! » — Restauration | `vo-montre-r1.mp3` … `vo-montre-r4.mp3` (+ EN) | Fichier choisi selon R1–R4 |
| Relecture de scène 1 | `vo-recap-scene1.mp3` (+ EN) | Relecture / écran de reprise de la scène 1; ne pas attribuer à toutes les scènes |
| Explication des Pass | `vo-pass-express.mp3`, `vo-pass-pro.mp3` (+ EN) | Explication des offres correspondantes |

## Comparaison à la référence image fournie

La capture `04_PRESENTATION_COIFFEUR_REFERENCE_CHOISIE.png` présente un coiffeur dans son décor, le bandeau « Coiffure », l’accroche « Fais connaître tes services et attire plus de clients ! », puis les commandes « Écouter les explications » et « Suivant ». L’ancienne page ajoutait trois cartes absentes de la référence; elles ont été retirées de `s-presentation-beaute`, et le choix des formats reste sur son écran dédié. La nouvelle composition utilise un recadrage propre du visuel d’origine (`presentation-mascot-coiffeur-fr.webp`, 350×900) sans texte ni boutons intégrés; accroche et commandes sont du vrai HTML accessible. Aucun bouton n’est doublé dans l’image et l’image n’est pas étirée. La voix de cet écran sélectionne maintenant `vo-presentation-coiffeur.mp3` (la spécialité pilote aussi les variantes Coiffeuse et Esthéticienne). Les comparaisons navigateur avant / pendant sont conservées sous `430x932-coiffeur-reference-before.png`, `430x932-coiffeur-reference-during.png`, `320x640-coiffeur-reference-before.png` et `320x640-coiffeur-reference-during.png`; ce sont des preuves statiques navigateur, pas Android. Position de « Suivant » inchangée en cours de lecture : 430×932 `(x=74.6, y=868, 280.8×52)` et 320×640 `(x=56.3, y=580, 207.4×49.2)`. Le test vérifie aussi que choisir le format Beauté ouvre bien l’écran officiel « Écoute bien ! ». Le navigateur confirme le démarrage de `vo-presentation-coiffeur.mp3` (12,43 s selon ses métadonnées) et l’affichage du transport actif, mais le contenu prononcé n’a pas été écouté ou transcrit : impossible de certifier mot pour mot l’accord entre parole et accroche affichée. La référence ne permet pas non plus d’attribuer une voix à l’affiche aplatie « Écoute bien ! ».

## Vérifications effectuées et limites

- `tools/verify_v10_voice_assets.py`: **133 références contrôlées, aucune référence manquante** (`failures=0`); contrôle d’intégrité et métadonnées, pas de reconnaissance du discours.
- Les MP3 référencés totalisent environ 4 525,1 s selon les métadonnées. La durée ne permet pas d’identifier le texte ni la voix.
- Aucune transcription/audio-to-text vérifiée n’a été produite et aucune écoute complète n’a eu lieu. Les noms de fichiers, scripts de scène, exemples affichés et contrats servent uniquement au rapprochement de structure; ils ne sont pas présentés comme des transcriptions.
- À obtenir pour fermer le contrôle: transcription validée par fichier et langue (ou validation d’écoute humaine), puis tableau de concordance phrase prononcée ↔ texte du guide ↔ écran/état ↔ identifiant de modèle. Vérifier en priorité B2/Esthéticienne et les banques EN. Aucun nouvel écran de test n’est requis.
- Aucun build Android ni test appareil n’a été réalisé dans cette étape; la pause de vidéo avant narration reste à valider sur Android. Le changement ne relance pas automatiquement la vidéo.
