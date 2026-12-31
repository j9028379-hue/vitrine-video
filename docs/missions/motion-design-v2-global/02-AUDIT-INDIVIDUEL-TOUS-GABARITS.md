# 02 — Audit individuel de tous les gabarits

**Méthode :** chaque ZIP livré a été extrait et lu (JSON internes, contrats, configurations, polices, licences) le 30/12/2026. Les valeurs ci-dessous sont **relevées**, jamais inventées ; les absences sont signalées comme telles. SHA-256 complets des polices uniques : voir le tableau récapitulatif en fin de document. RESTAURATION-T3, référence créative, est audité en profondeur dans les documents 03 (transitions) et 04 (typographie) ; son audit synthétique figure ici en dernier pour garder la lecture « les 8 autres d'abord » demandée par la mission.

Convention de lecture des fenêtres : `images [début, fin)` en frames à 30 fps ; `entree` = durée d'entrée en frames déclarée dans le calque ; les tailles sont en px du canevas contractuel 720×1280, **avant** application de la politique de lisibilité (planchers Typographie V2, doc 04).

---

## 1. BEAUTE-T1-1.0.1 (9 identités : coiffeur / coiffeuse / esthéticienne × T1/T2/T4)

- **Structure :** `config/t1-beaute.json` (scènes de capture S1–S4 : 6 s / 8 s / 7 s / 9 s, consignes métier par champ) + `ingenierie/plan.json` (schéma `vv.coiffure.plan/1.0`, `template_id` interne « T2 » — écart de nommage à connaître, sans effet moteur). Rendu : 720×1280, 30 fps, **900 frames**, `requires_scenes [S1..S4]`, `technical_scene_labels_in_video=false`, aucune donnée personnelle envoyée au réseau.
- **Plans :** 12 plans P01… avec zooms continus (ex. P01 S1 in 0–42 src 2, zoom 1,01→1,065, ancre [0,48, 0,43], étape `hook` ; P02 42–150 src 44 zoom 1,065→1,085 `offer` ; P03 S2 150–214 src 6 zoom 1,02→1,075 `cut`). Ancres normalisées autour du visage/geste.
- **Coupes nommées du plan :** `split_slide` (18 f @42), `iris_vert` (12 f @150), `cut_geste` (0 f @214, @282, @330…), badge de `cut` à `lockup`. Vocabulaire métier sain et directement mappable sur les familles communes (doc 06).
- **Palette (bloc `design.palette` du plan) :** deep `#062629`, dark `#0B3F3E`, pine `#08553F`, green `#0B9466`, light `#40D6A1`, mint `#BDF4D8`, white `#F5FAF3` ; zone sûre `[44, 96, 676, 1116]` ; `shadow: cool-green`. Unique palette « verte profonde » du catalogue.
- **Typographies :** assets livrés `DMSerifDisplay-Regular.ttf`, `PinyonScript-Regular.ttf`, `PlusJakartaSans-Variable.ttf` (OFL présentes pour les trois). **Écart relevé :** le bloc `design.fonts` du plan déclare `Manrope.ttf` (titre) et `IBMPlexMono-Medium.ttf` (données), **absents des assets extraits** — le moteur retombe donc sur les familles livrées ; à traiter en implémentation, jamais en silence (doc 09).
- **Champs commerciaux :** entrée commerçant `salon, service, ville, contact, prix` ; liaison package `binding_fields` ajoute `geste, detail, resultat, cta`. Fenêtres pilotées par étapes du plan (`hook/offer/cut/lockup`), pas par calques nommés comme les autres packages.

## 2. COMMERCE-T1-2.0.0

- **Structure :** contrat-candidat, 4 scènes (S1 0–6 s capture 8 s ; S2 6–14 s/10 s ; S3 14–21 s/9 s ; S4 21–30 s/11 s) ; profil audio `afrobeat_amapiano_commerce`. 8 effets aux sorties en secondes : A « lamelles et cercle » [0–1,45], B « éclat coloré » [2,85–3,25], C « papier oblique » [5,8–6,25], D « poussée et voile clair » [10–10,55], E « fente horizontale » [13,75–14,55], F « tranche puis carte » [17,1–18,1], G « bande oblique et recul » [20,85–22,2], H « fermeture en lamelles » [29,3–30] (cette dernière ferme le film).
- **Palette / typographie du contrat :** encre rgb(255,245,224) = `#FFF5E0`, relief rgb(45,28,21) = `#2D1C15` ; référence d'image « signature calligraphique, produit à empattements, lumière ivoire et relief sombre ; familles exactes non identifiées » — honnêteté du package à préserver. Casse du commerçant conservée.
- **Polices livrées :** `GreatVibes-Regular.ttf` (script), `DMSerifDisplay-Regular.ttf` (serif), `DejaVuSans.ttf` (repli) — le contrat contient leurs **SHA-256 complets** (`polices`), pratique exemplaire reprise au doc 09.
- **Calques (fenêtres relevées) :** `signature` ({nom}, script 95 px, centre [360,788], images [45,171], entrée 23 « plume ») ; `produit` (serif 68, [72,171], entrée 16 « lever ») ; `detail` ({accroche}, serif 74, [194,295], entrée 20 « vague ») ; `offre` ({prix}, serif 78, [360,934], [321,407], entrée 15 « lever ») ; `enseigne` ({nom}, script 100, [666,763], entrée 19 « plume ») ; `lieu` ({quartier}, serif 56, [682,763], entrée 13 « lever ») ; `appel` (« Écris-nous sur WhatsApp », script 67, [765,879], entrée 18 « plume ») ; `numero` ({whatsapp}, serif 65, [777,879], entrée 12 « lever »). Les entrées nommées (« plume », « lever », « vague ») sont un vocabulaire créatif à cartographier, pas du code.

## 3. COMMERCE-T2-1.0.0

- **Structure :** `reverse-engineering/effets.json` — 4 scènes source/sortie relevées : S1 sortie [0,180] source [0,180] « Arrivée et article entier » (nom, produit) ; S2 [180,420]/[0,240] « Détails et finition » (accroche, prix) ; S3 [420,630]/[0,210] « Utilisation réelle » (aucune donnée écran) ; S4 [630,900]/[0,270] « Présentation finale et commande » (nom, quartier, whatsapp). 13 effets déclarés ; trajectoires de cadrage à [3, 2, 3, 3] points par scène ; `zoom_max = 1.06`.
- **Palette relevée dans le JSON :** `#FFCF9F`, `#FFF7EC`, `#000000`, `#FFD49E` (tons chauds/crème, fond alertes sombres ponctuel).
- **Polices :** **aucune police embarquée dans le ZIP** (aucun `.ttf` extrait) → le rendu dépend des polices système de l'appareil : risque de dérive visuelle d'un téléphone à l'autre, à traiter comme un écart de portabilité (doc 08, chantier C-T2-polices).
- **Moteur :** interpréteur dédié avec **fail-fast si opération inconnue** (comportement sain : mieux vaut échouer explicitement que rendre autre chose en silence — modèle de fallback retenu au doc 06).
- **Statut :** pas de contrat-candidat ; le JSON d'effets est la seule source — sa richesse (13 effets, trajectoires) dépasse ce que le rendu exploite aujourd'hui.

## 4. COMMERCE-T3-1.0.0

- **Structure :** `montage/partition.json` (clés : `template_id, version, statut, fps, dimensions, images, scenes, raccords, texte, etalonnage, liaisons, audio_profile`). Scènes : S1 [0,180) « Produit prêt », S2 [180,420) « Partie à utiliser », S3 [420,630)…, étalonnage et **liaisons** entre segments, **raccords** de coupe.
- **Palette relevée :** `#FFF8EE` (fond crème de l'étalonnage).
- **Polices :** `docs/assets/Montserrat.ttf` (744 936 o) et `DMSerifText-Regular.ttf` (OFL présentes : `OFL.txt`, `DMSerifText-OFL.txt`). Attention : polices sous `docs/assets/` — leur chemin de chargement réel au rendu doit rester vérifié par le parseur (doc 08).
- **Motion propre :** vague de liaison et raccords — c'est le gabarit des **transitions structurelles** (pas de shader plein écran) ; pilote `MDV2-CT3-*` proposé au doc 08 (mosaïque 4×3, ruban orange `#F06B2D`, zoom produit).

## 5. COMMERCE-T4-1.0.0

- **Structure :** `montage/partition.json` (clés : `template_id, version, fps, images, dimensions, audio, scenes, effets, texte, audio_profile`). Scènes titrées : S1 [0,180] « ANNONCE LA PROMOTION », S2 [180,420] « MONTRE LE PRODUIT », S3 [420,630] « MONTRE LE… »…
- **Effets relevés :** `type: coupe_franche`, zoom entier 1,0 / détail 1,53, double-cadre [[1,72, 0,5, 0,39], [1,05, 0,5, 0,52]], coupes listées image par image (0 détail, 21 entier, 49 détail, 74 entier…) — des **coupes supportées nativement**, donc un Motion Design « propre » sans shader exotique.
- **Palette relevée :** `#FFFFFF`, `#6C87FF` (bleu électrique, unique au catalogue), `#090A11` (fond nuit).
- **Polices :** `docs/assets/Montserrat.ttf` + `OFL.txt` (même remarque de chemin que C-T3).

## 6. RESTAURATION-T1-1.0.0

- **Structure :** contrat-candidat 4 scènes (6/8/7/9 s, captures égales aux sorties) ; **14 plans** dont les sommes sorties = 900 et sources = 900 (union source 270 car chaque scène repart de sa propre prise) ; zooms `easeInOutSine` jusqu'à 1,20 (P01 1,00→1,04 ; P03 1,16→1,20…). Profil audio `restaurants_maquis_T1_afrobeat_amapiano_v1_0_0`.
- **Effets :** `effets = []` mais `visual_effects` = **32** (ZOOM 13, VEIL 11, BLURRED_OVERLAY 8) et `source_effect_events` = **13, non parsés par le moteur**. Le rendu suit `visual_effects` : déclaration et rendu divergent par construction — à documenter, pas à « réparer » silencieusement.
- **Palette / typographie :** `#F2B65E` (ambre), `#FBF7EE`, `#EDE4D5`, `#25D366` (vert WhatsApp) ; encre rgb(251,247,238) = `#FBF7EE`, relief noir, ombre `rgba(0,0,0,0.55)` dy 2 blur 2, contour `rgba(0,0,0,0.5)` largeur 1.
- **Polices :** `DMSerifDisplay-Regular`, `Montserrat-Variable`, `PlusJakartaSans-Variable` + 3 OFL.
- **Calques relevés (12) :** groupes G01 (produit 84 px [4,60] entrée 20 masque gauche→droite + montée douce ; label fixe « PLAT DU JOUR » 35 px ; micro {nom} 12 px [0,60] entrée 0), G02 prix 86 px [184,240], G03 accroche 58 px [304,360], G04 nom 62 px + quartier 24 px [634,750] entrée 21, G05 final [810,900] (produit 84, CTA fixe « COMMANDER MAINTENANT » 35, prix 26, téléphone 34, nom 13). Tous en `left_to_right_mask_plus_soft_rise`, entrée 20–21 f sauf micro à 0.

## 7. RESTAURATION-T2-1.0.0

- **Structure :** contrat-candidat 4 scènes 6/8/7/9 s ; profil audio `afrobeat_restaurants_maquis` ; **6 transitions déclarées** (`transition_moteur`) centrées sur les jointures : T01 `asymmetric_oblique_open` [0–0,42 s], T02 `center_window_expand` [5,79–6,21], T03 `warm_luminance_flash` [9,79–10,21], T04 `three_oblique_shutters` [13,79–14,21], T05 `staggered_horizontal_bands` [17,29–17,71], T06 `diagonal_desaturated_to_color` [20,79–21,21].
- **Écart G1 (bloquant créatif) :** ces transitions déclarées sont **ignorées par le rendu actuel ; 5/6 sont rendues différemment** du contrat. Le package est sain ; c'est la chaîne qui ne le rend pas.
- **Palette / typographie :** encre rgb(255,250,235) = `#FFFAEB`, relief rgb(45,28,21) = `#2D1C15` ; script `PinyonScript-Regular`, serif `PlayfairDisplay[wght]`, utilitaire `DejaVuSans` + `DejaVuSans-Bold` (présents en double : `contracts/assets/fonts/` et `templates/…/assets/fonts/`, octets identiques vérifiés par SHA-256).
- **Calques relevés (11) :** G01 identité [18,156] entrée 30 « plume » (nom signature 95 px, produit display 72) ; G02 offre [210,378] entrée 24 « lever » (produit 72, prix `utility_bold` 72) ; G03 révélation [450,606] entrée 30 « vague » (accroche 72, nom 95) ; G04 final [660,900] entrée 48 « lever » (nom 95, produit 72, prix 72, whatsapp 72, quartier 48). Noter : **aucun calque CTA fixe** en G04 (contrairement à T1/T3) — l'appel à l'action est porté par le numéro.

## 8. RESTAURATION-T5-1.0.0

- **Structure :** contrat-candidat 4 scènes 6/8/7/9 s ; profil `restauration_T5_afrobeat_music_v1_0_0` ; **3 transitions** de 8 frames : `T5_T1_DISH_SWIPE_LEFT` [5,867–6,133 s], `T5_T1_CAMERA_WHIP_RIGHT` [13,867–14,133 s], `T5_T1_DISH_SWIPE_LEFT_FINAL` [20,867–21,133 s] — cohérent contrat/moteur.
- **Palette / typographie :** encre blanc `#FFFFFF`, relief rgb(30,30,30) = `#1E1E1E`, contour `rgba(28,28,28,0.85)` largeur 2, ombre `rgba(0,0,0,0.35)` ; script et serif = `PlayfairDisplay[wght]` (une seule famille pour deux rôles déclarés — l'identité repose sur la mise en page).
- **Calques relevés (10) :** tous en entrée « fondu » **3 frames** — le plus sobre du catalogue : S1 nom [10,56] 60 px, offre [58,108] 62, contenu [110,180] 58 ; S2 contenu [196,420] ; S3 offre [430,480], contenu [482,560], prix [562,630] **88 px** ; S4 nom [642,692], whatsapp [694,900] 68, quartier [752,900] 62. Séquence de lecture très « menu déroulant alimentaire ».

## 9. RESTAURATION-T3-1.0.0 (référence créative — audit synthétique)

- **Structure :** contrat-candidat 4 scènes ; 17 effets ; 12 calques en 4 groupes (doc 04) ; contrat transitions `T3_TRANSITIONS_30S.json` aux 17 événements relevés au doc 03 ; `transition_timeline_approved=false` ; musique LASER — DMSOUNDWORKS — Pixabay #481806 (1ʳᵉ du cycle A→B→C→D→A, `t3_music_481806`, 30 s instrumentales).
- **Palette transition :** ruban `#F3D77B`, flash `#F06B2D`, bloom `#FFF5DB`, accent couleur `#F47A24`, plus `#E9F7FF` et `#E33B2F` relevés dans le contrat. Typographie : encre rgb(255,249,239) = `#FFF9EF`, relief noir, contour `rgba(18,12,8,0.90)` largeur 2, ombre `rgba(0,0,0,0.90)` dy 4.
- **Polices :** `DMSerifDisplay-Regular` (serif/display/fallback), `Montserrat-Variable` (script/light_sans déclarés — un sanss variable en rôle « script » : écart de nommage à connaître), `PlusJakartaSans-Variable` (utility), chacune avec OFL dans le package.

## 10. Récapitulatif polices (relevé 30/12/2026) et poids déclarés vs rendus

Fichiers uniques (les doublons contracts/templates ont des SHA-256 identiques) :

| Fichier | Octets | SHA-256 | Licences présentes dans les ZIPs |
|---|---|---|---|
| DMSerifDisplay-Regular.ttf | 76 580 | `8cc3643535edf039aa5d95440a8542735e9197e4f4b8d9303e980fefbf5ab616` | OFL (BEAUTE, T1-R, T3-R) |
| PinyonScript-Regular.ttf | 151 412 | `4aab130a6ed27f8b8117738c84a5602edf9300cdcc0651a9a65bf96f451ac29a` | OFL (BEAUTE, T2-R) |
| PlusJakartaSans-Variable.ttf | 176 288 | `89b3fb38aa0d275d7a731d0d817a4f1622b316b4d7fbdedcf02ee9099ff68bc8` | OFL (BEAUTE, T1-R, T3-R) |
| Montserrat-Variable.ttf / Montserrat.ttf | 744 936 | `0f7b311b2f3279e4eef9b2f968bcdbab6e28f4daeb1f049f4f278a902bcd82f7` | OFL (T1-R, T3-R, C-T3, C-T4) |
| DejaVuSans.ttf | 759 720 | `57f73e11f51999432bf7ab22ce55b6f945d5eca1bf824404cfa9ec2e3718c84e` | DEJAVU-LICENSE (T2-R), présent C-T1 |
| DejaVuSans-Bold.ttf | 708 920 | `a4c5bc453ca281d90ea079e596da7ae0dfeb5777497c29ec254e76d97ff6f890` | DEJAVU-LICENSE (T2-R) |
| GreatVibes-Regular.ttf | 457 588 | `8d509802186f1b51572531ecf313e8098f9a5bfdfaca93f0c9b34467f9982d15` | (C-T1 : SHA dans le contrat ; vérifier l'OFL associée au chargement) |
| DMSerifText-Regular.ttf | 78 376 | `94b5fa7bac0f406cb3149512037f37ea21b55cecd732c3fd3a076260441399cd` | OFL (C-T3) |
| PlayfairDisplay[wght].ttf | 300 724 | `c40f2293766a503bc70cce9e512ef844a4ccb7cbcde792fe2ea31d191917d8d6` | (T2-R, T5-R : famille variable OFL) |

**Poids déclarés vs réellement rendus.** Le catalogue contient quatre familles **variables** (`Montserrat-Variable`, `PlusJakartaSans-Variable`, `PlayfairDisplay[wght]`) et le moteur dispose d'un mécanisme de clés de poids (`weightKey` + `typefaceFor` dans `VitrineOverlayEffect.kt`, `declaredWeight` filtré 100–900). Risque connu des polices variables sous Android : l'instance par défaut (souvent Regular/400) peut être rendue là où un contrat déclare un rôle « bold/light ». État par package : les rôles déclarés existent (ex. `utility_bold` en T2-R porté par un vrai fichier `DejaVuSans-Bold.ttf` — sain) ; pour les variables, la fidélité du poids rendu doit être **prouvée par capture** (niveau 6) avant toute promesse — c'est un contrôle V du doc 08, pas une affirmation de cette mission.

**Absences relevées (à traiter en implémentation, doc 08) :** C-T2 sans aucune police embarquée ; BEAUTE déclarant Manrope/IBM Plex Mono absents ; C-T3/C-T4 polices sous `docs/assets/` (chemin de chargement à verrouiller).
