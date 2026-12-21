# 32 — Matrice de contrôle des 29 écrans Lot 17

**Date de l’audit :** 2026-11-25
**Catalogue :** `vitrine-video-app/src/main/assets/mockup/v17/inspection/screen-catalog.json`
**Ordre :** registre V10 conservé, positions 1 à 29
**État initial de la revue :** les interactions sont déclarées par les sources V17 ; le compteur navigateur démarre à `0/N` et ne devient observé qu’après un clic dans le poste de revue.

Cette matrice ne transforme pas un bouton Web en preuve CameraX, Media3, paiement, export, sauvegarde ou partage. « Direct » signifie que le fichier HTML de la maquette est servi et ouvrable à l’adresse indiquée. « Manquantes » distingue les ressources propres à la route des deux références globales conservées dans l’inventaire.

| Pos. | Identifiant | Secteur | Accès direct V17 | Disponibilité / frontière | Interactions déclarées et état de test | Ressources manquantes | Qualification |
|---:|---|---|---|---|---|---|---|
| 1 | `s-splash` | — | `etapes/index.html?ecran=langue&lang=fr` | `boot-alias` · Web source | **N/A (aucun contrôle)** ; — | 0 route · 2 globales | boot alias — V17 has no distinct splash |
| 2 | `s-lang` | — | `etapes/index.html?ecran=langue&lang=fr` | `available` · Web source | **0/3 à observer** ; .lang-card[data-lang=fr]; .lang-card[data-lang=en]; #lang-next | 0 route · 2 globales | direct |
| 3 | `s-intro` | — | `etapes/index.html?ecran=accueil&lang=fr` | `available` · Web source | **0/8 à observer** ; #intro-back; #pres-hot-audio; #pres-track; #pres-toggle; #pres-back; #pres-seek; #pres-fwd; #intro-next | 0 route · 2 globales | direct |
| 4 | `s-sector` | Tous | `parcours/index.html?ecran=secteurs&lang=fr` | `available` · Web source | **0/4 à observer** ; #sector-back; [data-sec=commerce]; [data-sec=beaute]; [data-sec=resto] | 0 route · 2 globales | direct |
| 5 | `s-presentation-commerce` | Commerce | `presentations/index.html?ecran=commerce&lang=fr` | `available` · Web source | **0/8 à observer** ; #com-back; #com-pres-hot; #com-track; #com-toggle; #com-back10; #com-seek; #com-fwd10; #com-next | 0 route · 2 globales | direct |
| 6 | `s-formats-commerce` | Commerce | `formats/index.html?secteur=commerce&lang=fr` | `available` · Web source | **0/5 à observer** ; #com-formats-back; [data-format=t1]; [data-format=t2]; [data-format=t3]; [data-format=t4] | 0 route · 2 globales | direct |
| 7 | `s-presentation-resto` | Restauration | `presentations/index.html?ecran=restauration&lang=fr` | `available` · Web source | **0/8 à observer** ; #resto-back; #resto-pres-hot; #resto-track; #resto-toggle; #resto-back10; #resto-seek; #resto-fwd10; #resto-next | 0 route · 2 globales | direct |
| 8 | `s-formats-resto` | Restauration | `formats/index.html?secteur=restauration&lang=fr` | `available` · Web source | **0/5 à observer** ; #resto-formats-back; [data-format=r1]; [data-format=r2]; [data-format=r3]; [data-format=r4] | 0 route · 2 globales | direct |
| 9 | `s-specialty` | Beauté | `parcours/index.html?ecran=specialites&lang=fr` | `available` · Web source | **0/4 à observer** ; #specialty-back; [data-specialty=coiffeur]; [data-specialty=coiffeuse]; [data-specialty=estheticienne] | 0 route · 2 globales | direct |
| 10 | `s-presentation-beaute` | Beauté | `presentations/index.html?ecran=coiffeur&lang=fr` | `available` · Web source | **0/8 à observer** ; #beaute-pres-back; #beaute-pres-hot; #beaute-pres-track; #beaute-toggle; #beaute-back10; #beaute-seek; #beaute-fwd10; #beaute-pres-next | 0 route · 2 globales | paramétré — spécialité coiffeur par défaut |
| 11 | `s-formats-beaute` | Beauté | `parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr` | `available` · Web source | **0/5 à observer** ; #beaute-fmt-back; [data-format=b1]; [data-format=b2]; [data-format=b4]; [data-beauty-audio-format] | 0 route · 2 globales | paramétré — spécialité coiffeur par défaut |
| 12 | `s-montre` | Tous | `index.html?format=t1&specialite=coiffeur&lang=fr` | `available` · Web source | **0/8 à observer** ; #montre-back; #montre-hot; #montre-track; #montre-toggle; #montre-back10; #montre-seek; #montre-fwd10; #montre-next | 0 route · 2 globales | direct shell |
| 13 | `s-questions` | Tous | `suite/index.html?ecran=questions&format=t1&lang=fr` | `available` · Web source | **0/10 à observer** ; #questions-back; #q-nom; #q-produit; #q-prix; #q-accroche; #q-promo; #q-fin; #q-quartier; #q-whatsapp; #questions-next | 0 route · 2 globales | direct |
| 14 | `s-guide-intro` | Tous | `avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr` | `available` · Web source | **0/2 à observer** ; #guide-intro-back; #guide-intro-next | 0 route · 2 globales | direct |
| 15 | `s-film-intro` | Tous | `avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr` | `available` · Android à valider | **0/2 à observer** ; #film-intro-back; #film-intro-start | 0 route · 2 globales | direct / natif ensuite |
| 16 | `s-capture` | Tous | `scenes/guide.html?format=t1&scene=1&lang=fr` | `available` · Android à valider | **0/12 à observer** ; #flow-back; #guide-audio-toggle; #guide-audio-back; #guide-audio-seek; #guide-audio-forward; #flow-start; #flow-recap-btn; #flow-play; #flow-sound; #flow-pause; #flow-redo; #flow-next | 0 route · 2 globales | Web guide only — CameraX unavailable in browser |
| 17 | `s-loading` | Tous | `suite/index.html?ecran=chargement&format=t1&lang=fr` | `available` · Android à valider | **N/A (aucun contrôle)** ; — | 0 route · 2 globales | overlay contract — no native progress in browser |
| 18 | `s-result` | Tous | `resultat/index.html?lang=fr` | `available` · Android à valider | **0/5 à observer** ; #result-play; #credit-digit; #result-whatsapp; #result-save; #result-restart | 0 route · 2 globales | native MP4 required — browser surface only |
| 19 | `s-abonnement` | Tous | `etapes/index.html?ecran=abonnement&lang=fr` | `available` · Web source | **0/9 à observer** ; #abo-back; #abo-audio; #abo-track; #abo-toggle; #abo-back10; #abo-seek; #abo-fwd10; #abo-next; #abo-restart | 0 route · 2 globales | test-only |
| 20 | `s-pays` | Tous | `pays/index.html?lang=fr` | `available` · Web source | **0/16 à observer** ; #pays-back; #pays-NG; #pays-GH; #pays-BJ; #pays-BF; #pays-CI; #pays-NE; #pays-SN; #pays-TG; #pays-ML; #pays-CM; #pays-KE; #pays-RW; #pays-ZA; #pays-UG; #pays-TZ | 0 route · 2 globales | test-only |
| 21 | `s-abo-choix` | Tous | `pass/index.html?country=BJ&lang=fr` | `available` · Android à valider; alias s-pass | **0/15 à observer** ; #ac-back; #ac-audio-express; #ac-track-express; #ac-toggle-express; #ac-back10-express; #ac-seek-express; #ac-fwd10-express; #ac-choose-express; #ac-audio-pro; #ac-track-pro; #ac-toggle-pro; #ac-back10-pro; #ac-seek-pro; #ac-fwd10-pro; #ac-choose-pro | 0 route · 2 globales | alias → s-pass |
| 22 | `s-payer` | Tous | `pass/index.html?country=BJ&lang=fr` | `available` · Android à valider; alias s-pass | **0/2 à observer** ; #pay-now; #pay-later | 0 route · 2 globales | alias → s-pass; no checkout |
| 23 | `s-active-express` | Tous | `etapes/index.html?ecran=actif-express&lang=fr` | `available` · Android à valider | **0/1 à observer** ; #active-mes-pubs | 0 route · 2 globales | test-only |
| 24 | `s-active-pro` | Tous | `etapes/index.html?ecran=actif-pro&lang=fr` | `available` · Android à valider | **0/1 à observer** ; #active-mes-pubs-pro | 0 route · 2 globales | test-only |
| 25 | `s-echec` | Tous | `suite/index.html?ecran=echec&format=t1&lang=fr` | `available` · Web source | **0/2 à observer** ; #echec-retry; #echec-video | 0 route · 2 globales | direct / restore gap |
| 26 | `s-result-express` | Tous | `resultat/index.html?mode=express&lang=fr` | `available` · Android à valider; alias s-result | **0/4 à observer** ; #resx-play; #resx-whatsapp; #resx-restart; #vitrine-save-express | 0 route · 2 globales | alias → s-result |
| 27 | `s-result-pro` | Tous | `resultat/index.html?mode=pro&lang=fr` | `available` · Android à valider; alias s-result | **0/4 à observer** ; #resx-play-pro; #resx-whatsapp-pro; #resx-restart-pro; #vitrine-save-pro | 0 route · 2 globales | alias → s-result |
| 28 | `s-fin-abo` | Tous | `etapes/index.html?ecran=expire&lang=fr` | `available` · Android à valider; alias s-expire | **0/4 à observer** ; #finabo-whatsapp; #finabo-abo; #finabo-save; #finabo-restart | 0 route · 2 globales | adapted → s-expire |
| 29 | `s-no-network` | Tous | `etapes/index.html?ecran=hors-ligne&lang=fr` | `available` · Android à valider | **0/1 à observer** ; #nn-retry | 0 route · 2 globales | test-only |

## Lecture des interactions

- Les sélecteurs de la colonne précédente proviennent du registre et ne sont pas réécrits dans le poste de revue.
- Les actions sont observées via les événements déjà présents dans les fichiers V17 : `vitrine:etapes-action`, `vitrine:parcours-action`, `vitrine:presentation-action`, `vitrine:formats-action`, `vitrine:montre-action`, `vitrine:suite-action`, `vitrine:avant-tournage-action`, `vitrine:pays-action`, `vitrine:pass-action`, `vitrine:scene-action`, `vitrine:review-action` et `vitrine:result-action`.
- Le bouton de sélection de Pass, les actions de caméra, le rendu, la sauvegarde et le partage affichent une frontière explicite ; le contrôleur bloque la navigation implicite de l’iframe pour conserver une revue déterministe.
- Les compteurs de cette matrice sont le point de départ statique. Le journal et les compteurs du navigateur sont la preuve d’une interaction Web réellement observée pendant la session du fondateur, pas une preuve native.

## Résultats de disponibilité associés

- Les 29 accès directs ont répondu `HTTP 200` avec le serveur local de revue.
- Les 431 chemins physiques listés dans `resource-inventory.json` ont répondu `HTTP 200` dans le même serveur.
- Les deux ressources manquantes sont globales aux pages `previsualisation/index.html` et `scenes/index.html`, pas des fichiers substitués dans une route du catalogue.
- La liste complète des hashes, assets visibles, sorties et niveaux de preuve reste dans `screen-catalog.json`; ce document est une vue lisible pour la revue fondateur.

## Parcours minimum à cocher dans l’interface

1. Ouvrir successivement les positions 1 à 11 et vérifier la branche commerce, restauration et beauté.
2. Vérifier les positions 12 à 14 avec un format `t1`, puis répéter avec un format restauration ou beauté.
3. Ouvrir séparément les positions 15 à 18 : la revue doit afficher la frontière native sans déclarer caméra, montage ou MP4 final fonctionnels.
4. Ouvrir les positions 19 à 24 et contrôler que Pass/activation restent marqués test-only ou Android.
5. Ouvrir les positions 25 à 29, contrôler les alias et les limites de restauration, résultat, expiration et réseau.
