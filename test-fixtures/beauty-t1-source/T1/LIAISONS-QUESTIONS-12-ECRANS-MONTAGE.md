# Liaisons des gabarits beauté : fiche → 12 écrans → montage

## Principe repris du partenaire

Référence : dépôt `j9028379-hue/vitrine-video-t1-pilot`, commit `9d761f4f1f1f3ce1b0a3e9b66c76a5adab92a68b`, notamment `config/T1_special_menu_template_v1_0_0.json#/implementation_handoff`. La logique est : réponses de la fiche → quatre scènes S1–S4, avec trois états stables chacune (A consigne, B prise ou lecture de l'import, C relecture et validation) → quatre slots acceptés → plan de montage et champs d'habillage → moteur → film. Les douze écrans ne sont ni douze vidéos ni forcément douze plans montés.

Un champ de la fiche peut servir au contexte d'un guide, au texte de la vidéo, ou aux deux. Il n'est pas nécessaire d'afficher toutes les réponses dans chacun des douze écrans. Les réponses commerciales renseignées sont destinées au film ; les consentements et choix techniques commandent le traitement sans être incrustés comme des annonces.

## Où sont les liaisons, et ce que lit le programme

| Gabarit | Fiche et guidage | Prises et montage réellement utilisés |
|---|---|---|
| T1 | `config/t1-beaute.json` : cinq champs, quatre scènes, 12 entrées et transitions `capture.screens`. `assets/fiche-t2.js` injecte les réponses pertinentes dans les consignes. | `assets/simulation-t2.js` suit notamment la destination de l'écran de relecture. `assets/t2-render.worker.mjs` valide le contrat et charge `ingenierie/plan.json`, qui associe les plans aux prises et au rendu. |
| T2 | `formulaire/questions.json` définit les questions ; `capture/guide.json` relie contextes, quatre slots et 12 transitions. L'outil renseigné enrichit la consigne du geste. | `assets/capture.mjs` suit la transition de relecture du guide et transmet les prises acceptées ; `config/template.json`, `ingenierie/plan.json` et `assets/render.worker.mjs` pilotent le rendu. Exception prévue : S3 peut réutiliser S2 après contrôle du détail. |
| T3 | `formulaire/questions.json` et `config.json#/contrat/prises` définissent fiche et consignes. **Nouveau : `capture/guide.json` décrit les 12 états, les slots, les retours et les champs utilisés en contexte.** `capture.js` charge et valide ce guide et suit la destination après relecture. | L'atelier transmet les quatre fichiers et la fiche ; `plan-durees-candidat.mjs` calcule les longueurs, `plan-t3-candidat.json` associe les champs aux scènes, et `render.worker.mjs` les utilise. |
| T4 | `formulaire/questions.json` et `capture/guide.json` décrivent les questions, contextes et 12 états. Le parcours suit maintenant la destination de l'écran C dans ce guide. | **Nouveau : `plan-montage.json` est chargé par `app.js`, transmis au worker et vérifié par lui.** Il associe les quatre prises aux segments de référence et les champs aux fenêtres de texte ; le moteur les adapte à la durée des prises réelles. `handoff-t4.json` décrit les liaisons mais reste documentaire : il n'est pas consommé au runtime. |

Les durées, champs, textes, effets et politique sonore restent propres aux gabarits beauté ; on reprend la logique de liaison du partenaire, pas ses données de restauration. Les applications ici sont des moteurs Web ; ce test ne prouve pas le fonctionnement d'une application Android physique.

## Vérifications réalisées

- Tests de structure existants T1 et T2, y compris transmission de l'outil au moteur T2 : réussis.
- Tests des contrats T3 et T4 actualisés : réussis. Un guide T3 à transition falsifiée est refusé ; un plan T4 désignant la mauvaise prise est refusé par le moteur.
- Sur Chromium automatisé : saisie de données fictives, contrôle des contextes affichés, traversée des états A/B/C de chaque scène, import et validation de quatre fichiers, puis export MP4 avec musique. Durées conteneur : T1 30,000 s ; T2 30,000 s ; T3 29,952 s ; T4 23,018667 s. Les quatre fichiers ont été décodés sans erreur.
- T4 : images extraites de l'export montrent notamment la prestation, le public, le détail et la signature avec nom, lieu, prix et numéro. Les démonstrations précédentes T1–T4 conservent aussi les valeurs fictives documentées dans `AUDIT-LIAISONS-BEAUTE.md`.
- L'accès caméra/micro et le comportement sur téléphone physique, toutes les combinaisons de réponses et toutes les musiques n'ont pas été testés ici. Les facultatifs vides ne sont pas inventés ; le contact est soumis aux confirmations prévues. Ville et quartier peuvent être saisis ensemble, mais il n'existe pas de champ quartier indépendant.

## Musiques et anciennes versions

Chaque ZIP comprend quatre fonds locaux. Dans T1, les quatre pistes AAC sont contenues dans `media/afrobeat/*.mp4` ; T2 utilise des `.m4a` ; T3 et T4 des `.flac`. Respecter les crédits et vérifier les droits des images et du son avant diffusion. Les ZIP et démonstrations précédents restent conservés et ne sont pas remplacés silencieusement.
