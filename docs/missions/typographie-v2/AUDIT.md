# Mission corrective typographie V2 — audit, diagnostic et corrections

Base validée : `989a0ecc03e631140da66d374272b7df28c05b11` (typographie V1,
rotation dynamique V1 `f180e47…` incluse). Branche de travail :
`arena/6b6bb33a-vitrine-video`. Aucun JSON maître modifié ; `main` jamais touché.
Manifeste SHA-256 AVANT : `MANIFESTE-SHA256.md` (66 entrées recalculées
identiquement en APRÈS). Suivi §11 :
`SUIVI-SECTION-11.md`. Planches : dossier `planches/` (rendus synthétiques
avec les polices réelles des packages — ils ne remplacent pas un test sur
téléphone, que le fondateur effectue lui-même).

## 1. Diagnostic typographique (mesuré, métriques réelles des polices)

La politique V1 (plancher 28px, ×1.15 entre 28 et 56px, inchangé ≥56px,
plancher de fitting 24px) garantissait une lisibilité minimale mais pas le
rendu final par rôle : un prix déclaré à 26px restait à 28px une fois la
politique appliquée, un nom de commerce déclaré à 13px montait à 28px —
suffisant pour éviter l'effondrement, insuffisant pour une lecture
immédiate sur téléphone. Par ailleurs, plusieurs fenêtres simultanées se
chevauchaient au repos (boîtes calculées avec les métriques réelles
ascender/descender des polices livrées, interlignes du moteur) :

| Package | Chevauchements simultanés mesurés (état V1) |
|---|---|
| RESTAURATION-T1 G05 (frames 810-900) | produit 2 lignes (52px) × CTA fixe « COMMANDER MAINTENANT » (40px) : **38px** ; prix (28px) × téléphone (39px) : 9px ; téléphone × nom (28px) : 2px |
| RESTAURATION-T1 G01 | héros 2 lignes (71px) × label « PLAT DU JOUR » (40px) : 8-12px |
| RESTAURATION-T1 G04 | nom (62px) × quartier (28px) : 2px |
| RESTAURATION-T2 G01 | nom 2 lignes (61px) × produit 2 lignes (61px) : 15px |
| RESTAURATION-T2 G03 | accroche (59px) × nom (61px) : 4px |
| RESTAURATION-T3 S1 | nom light (39px) × produit 2 lignes (70px) : 11px |
| RESTAURATION-T3 S4 | nom (39px) × produit 2 lignes (64px) : 19px |
| COMMERCE-T1 | enseigne (61px) × lieu : 1px |
| COMMERCE-T2 | script de référence : label « PRIX » 21px sous accroche 50px (scene 1) et « Commander sur WhatsApp » 30px / nom 49px (scene 3) à baselines rapprochées — séparation garantie au rendu par la réparation §4 |
| COMMERCE-T3 | fenêtres strictement séquentielles (0-75, 78-176, 181-410, 635-694, 694-780, 780-900), styles 75px/85px : aucun chevauchement inter-fenêtres possible |
| COMMERCE-T4 | une fenêtre curseur à la fois (annonce/produit/detail/prix/adresse/contact séquentiels) : aucun entassement inter-fenêtres possible |
| RESTAURATION-T5 | fenêtres séquentielles : propre |
| 9 identités Beauty | liées aux packages hôtes RESTAURATION-T2 (T1), COMMERCE-T1 (T2), RESTAURATION-T5 (T4) — géométrie des hôtes ci-dessus applicable |

### Cause démontrée de l'entassement « COMMANDER MAINTENANT »

Ce n'est ni la police, ni un double dessin, ni une désynchronisation : sur
RESTAURATION-T1 G05, la fenêtre produit tient sur **deux lignes** dans une
boîte dont la hauteur réservée (interligne × taille finale 52px, plancher
JSON `taille_min_px=52`) déborde sur la ligne du CTA fixe déclaré juste
en dessous (baseline 781), puis les baselines prix (844), téléphone (883)
et nom (924) sont espacées de 39-63px pour des tailles finales de 28-40px
avec ascenders/descenders réels qui se touchent. La cause est donc
**géométrique** : hauteurs de lignes réelles supérieures aux écarts de
baselines déclarés dans la pile finale simultanée. Le correctif §4 sépare
les zones au rendu, sans toucher aux positions déclarées des fenêtres
conformes ni au texte/police du CTA.

## 2. Politique V2 par rôle (`TypographyLegibilityPolicy`)

Extension de la politique V1, toujours appliquée **sur copie** au moment de
la construction de la superposition (rendu Media3 et aperçu live), jamais
sur le plan maître. `scaleFor` V1 est conservé à l'identique. S'y ajoute un
**plancher de taille de départ par rôle commercial**, déduit
déterministement des données du contrat du package (clé de champ, texte
fixe déclaré par le template, `textKind` T4) — aucun rôle inventé :

| Rôle | Plancher | Dérivation |
|---|---|---|
| `SHOP_NAME` (nom commerce) | 40px | clés `nom/salon/commerce/boutique`, `textKind=adresse` |
| `PRODUCT` (produit/service) | 40px | clés `produit/service`, `textKind=produit` |
| `TITLE` (titre principal) | 40px | `textKind=detail`, `detail_heading/result_heading` |
| `CATCHPHRASE` (accroche) | 36px | clé `accroche` |
| `PRICE` (prix, devise associée) | 44px | clé `prix/promo`, `textKind=prix` ; bloc prix barré/après : facteur unique dérivé du prix après, relevé au plancher 44px si requis (ratio conservé) |
| `OLD_PRICE` (ancien prix) | 32px | clé `habituel` |
| `PROMOTION` | 40px | clé `offre`, `textKind=annonce` |
| `DISTRICT` (quartier/ville) | 32px | clés `quartier/ville/localisation` |
| `PHONE` (téléphone/WhatsApp) | 40px | clés `whatsapp/contact/numero/telephone/phone`, `textKind=contact` |
| `CALL_TO_ACTION` | 36px | texte fixe déclaré contenant « COMMANDER »/« ECRIS-NOUS »/« WHATSAPP » |
| `CONTENT` | 32px | clés `contenu/demonstration/detail/geste/resultat`, texte fixe long |
| `MENTION` | 28px | texte fixe court, `offer_label`, condition de prix |
| `UNKNOWN` | 28px | aucun rôle déductible du contrat |

Règles d'application : la taille de départ = max(taille V1, plancher du
rôle) ; interligne proportionnel ; le plancher du rôle devient le minimum
de fitting de la fenêtre **sur la copie**, sans jamais abaisser un
`taille_min_px` déclaré supérieur (ex. 52px du produit G05 R-T1 conservé).
Pour une fenêtre sans `overrideStyle` propre, un override par fenêtre n'est
matérialisé sur la copie que si le plancher du rôle dépasse le style
partagé déjà relevé. Polices, graisses, couleurs, reliefs, alignements,
positions, fenêtres temporelles, animations et transitions : inchangés.

Exemples mesurés (simulation métriques réelles) : R-T1 G05 prix 26→**44px**,
nom 13→**40px**, téléphone 34→40px, CTA 35→40px ; R-T3 nom 34→40px (×4
scènes), CTA 29→36px, quartier 30→34px ; R-T1 micro-noms 12/13→40px ;
C-T2 nom 35→40px, label PRIX 21→28px, « Commander sur WhatsApp » 30→36px.
Les textes déjà ≥56px et au-dessus de leur plancher sont inchangés.

## 3. Fitting intelligent et diagnostic (`TextFieldResolver`)

Le fitting existant (corrigé en V1, convergent) est conservé : réduction
par paliers de 1px depuis la taille de départ (relevée par rôle), jamais
sous le minimum effectif `max(24px, taille_min_px, plancher de rôle)`,
multi-lignes équilibrées préférées à la réduction. Nouveauté V2 : si la
taille finale au plancher déborde encore (largeur de ligne > `maxWidthPx`
ou hauteur occupée > `maxHeightPx`), un `FittingDiagnostic` précis est
enregistré (`fieldKey`, texte résolu, taille finale, minimum, largeurs
maximale/mesurée, hauteurs max/occupée, frames) au lieu d'un débordement
ou d'une réduction silencieuse minuscule. Couvert par test automatisé.

## 4. Dé-entassement (`TextOverlapRepair`, nouveau)

Au moment de la construction de la superposition, les fenêtres résolues
sont examinées : seules les paires **simultanées** (recouvrement temporel),
**horizontalement superposées** (largeurs mesurées des lignes) et dont les
boîtes de repos (baselines moteur ± ascender/descender factorisés comme le
dessin) se chevauchent sont déplacées verticalement, au **déplacement
minimal** qui les sépare (écart minimal 2px), dans l'ordre déclaré, avec
passes descendante puis ascendante pour rester dans le canvas (1280px).
Les fenêtres hors conflit sont retournées **intactes** (même instance) —
les templates conformes rendent à l'identique. Les fenêtres T4
(`textKind != null`, curseur propre) sont exclues. Correctif découvert par
la simulation et intégré : déplacer un cluster peut le pousser dans un
cluster voisin qui ne se chevauchait pas à l'origine (cas R-T1 G05
CTA→prix) ; l'algorithme fusionne alors les clusters et re-résout depuis
les boîtes d'origine jusqu'à stabilité.

Déplacements simulés (métriques réelles) après V2 — **0 chevauchement
résiduel** sur les 5 packages contrat-candidat audités :

- R-T1 G05 : CTA +40px, prix +36px, téléphone +51px, nom +60px (produit inchangé)
- R-T1 G01 : label +10px ; G04 : quartier +5px
- R-T2 G01 : produit +17px ; G03 : nom +6px
- R-T3 S1 : produit +14px ; S4 : produit +22px
- C-T1 : lieu +3px ; R-T5 : aucun déplacement

« COMMANDER MAINTENANT » n'est ni supprimé ni modifié (texte, police,
taille de rôle) : seule sa zone est séparée de celle du produit. Voir les
planches `comparaison-restauration-t1-g05.png` (avant/après avec polices
réelles), `comparaison-restauration-t3-s4.png`,
`comparaison-restauration-t2-g01.png`.

**Vérification finale systématique (stabilisation)** : après résolution,
toutes les collisions sont recalculées sur les boîtes déplacées (+ bornes
du canvas pour les fenêtres déplacées). Tout résidu est attaché aux
fenêtres responsables sous forme de diagnostic `UNRESOLVED_OVERLAP` /
`CANVAS_OVERFLOW` (`UnresolvedOverlapDiagnostic`) : une composition qui ne
tient pas n'est jamais déclarée réparée en silence, et aucun JSON maître
n'est modifié pour la contourner. Les fenêtres non déplacées ne reçoivent
aucun diagnostic pour leur position déclarée. Les animations d'entrée
(remontée `rise`, révélations masquées) restent des mouvements transitoires
par-dessus la disposition au repos réparée : leurs trajectoires ne sont pas
modifiées.

**Diagnostics de fitting par fenêtre (stabilisation)** : l'ancien état
global mutable (`lastFittingDiagnostic`) est supprimé. Chaque fenêtre
résolue porte son propre diagnostic (`ResolvedTextWindow.fittingDiagnostic`,
null quand le texte tient), sans contenu commercial (longueur du texte
seule) — aucun diagnostic périmé ne peut fuiter d'un rendu au suivant, et
plusieurs fenêtres en défaut conservent chacune leur diagnostic.

## 5. Audit des transitions (paramètres déclarés préservés)

Aucun paramètre déclaré n'a été modifié (`TransitionType`, `startFrame`,
`durationFrames`, `direction`, `slideWhip`, `whipBlurPx`,
`geometryParameters`, `sourceFamily/Variant/Scene/Profile/ParametersJson`) :
le parseur conserve les JSON sources tels quels (test existant
`RestaurationT3ContractFidelityTest` + nouveau test V2 sur les trois
familles ci-dessous).

| Package | Transitions déclarées | Réception moteur (avant V2) |
|---|---|---|
| COMMERCE-T1 | 8 effets A-H (motifs Q/DIA/PUSH/FLASH/FADE/CUT/BOX) | masques `TransitionGeometry` consommés par le shader (`uTransMode` 1/2/3/4-11/12) : visibles |
| COMMERCE-T2 | script de référence (transitions du film.py) | masques géométriques : visibles |
| COMMERCE-T3 | liaisons : quatre_volets @180/18f, case_vers_plein_cadre @420/17f, balayage_diagonal @630/15f | masques QUATRE_VOLETS/CASE_VERS_PLEIN_CADRE/BALAYAGE_DIAGONAL : visibles |
| COMMERCE-T4 | `type=coupe_franche` + coupes entier/detail/double par frame | coupes franches intentionnelles (contrat) |
| RESTAURATION-T1 | `effets=[]` — aucune transition déclarée (32 effets visuels BLURRED_OVERLAY/VEIL/ZOOM) | conforme au contrat JSON, rien à restaurer |
| RESTAURATION-T2 | effets A-F (~0.42s) | masques géométriques : visibles |
| RESTAURATION-T3 | 17 effets `source_family` | modes 2/3/4/5/7/8/10/12/13/14/15/16/17 : branches shader présentes. **Modes 18/19/20 : aucune branche shader** (voir §6) |
| RESTAURATION-T5 | 3× `dish_swipe_camera_whip` (full_frame_travel, blur 5px) | `slideWhip` uTransMode 12 : visible |
| BEAUTY (9 identités) | 11 cuts du plan (split_slide, iris_vert, ui_push, cuts 0f intentionnels) | SPLIT_SLIDE/RADIAL_IRIS/DIAGONAL_PUSH/CUT : visibles/conformes |

### Défaut moteur démontré (RESTAURATION-T3)

`sourceFamilyMode` mappe `R4_TILED_GRID_INTRO→18`,
`R2_MULTI_PANEL_SPLIT→19`, `R4_BACKGROUND_FADE_TO_BLACK→20`, mais la garde
de `setSourceFamilyUniforms` excluait ces trois modes et le shader ne
contenait **aucune branche** pour eux : uniformes par défaut, aucun effet —
les transitions 18 et 19 rendaient une **coupe franche** alors que le
contrat déclare une grille de tuiles (S1, frames 0-17) et un split en 5
panneaux (S3, frames 453-466). Le mode 20 (fondu fond noir S4, frames
885-899) est compensé hors scène par `VitrineTemporalFrameOverlay`
(fondu luminance global filtré sur `sourceFamily == BACKGROUND_FADE`) :
visible, mais sans la matte sujet du contrat (voir §6).

## 6. Corrections transitions (moteur uniquement, paramètres JSON intacts)

- **Mode 18 `R4_TILED_GRID_INTRO`** : branche shader ajoutée dans le style
  des modes 15/16. Le Kotlin alimente : grille (colonnes/rangées/gap
  normalisés depuis les paramètres déclarés), `grid_scale` (1.22→1.08→1.0),
  `tile_opacity` **par tuile** (courbe déclarée évaluée avec le stagger de
  1 frame), `luma_multiplier`, easing `cubic_out`. Chaque tuile échantillonne
  la prise entrante en crop **cover** échelle `grid_scale` ; le fond est la
  frame retenue (hold) ou noir à la frame 0.
- **Mode 19 `R2_MULTI_PANEL_SPLIT`** : branche shader ajoutée. Kotlin :
  opacité **par panneau** (stagger 1 frame sur la courbe déclarée),
  `panel_scale` (0.72→1.0), `merge_progress` (0→1, f8-13), gap 6px/bordure
  3px normalisés, couleur de bordure `#F7E9CF` lue des paramètres.
- **Adaptations documentées (contrat muet ou architecture)** — classées
  « adaptation technique non validée » tant que le fondateur n'a pas vu le
  rendu sur son téléphone :
  1. les `tile_time_offsets_frames` / `panel_time_offsets_frames` déclarés
     sont des décalages **temporels de source** : l'architecture mono-image
     du moteur (prise entrante courante + frame retenue) ne peut pas les
     échantillonner ; les tuiles/panneaux échantillonnent la frame courante
     (crop cover). Les valeurs déclarées restent intactes dans les JSON.
     Différence visible attendue : mosaïque synchrone des offsets au lieu
     de copies décalées dans le temps.
  2. les rectangles des 5 panneaux ne sont **pas déclarés** par le contrat
     (seuls gap/bordure/layout le sont) : adaptation quadrants + panneau
     central, documentée dans le code et le schéma
     `planches/schema-transition-mode19-panneaux.png`. Aucun paramètre
     déclaré n'est modifié pour autant.
- **Preuve déterministe de progression** (`R3TransitionProgressionTest`) :
  les courbes déclarées (opacité par tuile/panneau avec stagger, échelle,
  luminance, merge, fondu fond) sont évaluées par la fonction de
  production `VitrineSceneGlEffect.sourceCurveValue` aux frames de début,
  milieu et fin — bornes exactes du contrat et monotonie vérifiées.
  L'échantillonnage GPU (rendu réel des tuiles/panneaux) ne peut pas
  s'exécuter en tests JVM : il reste une validation physique sur
  l'appareil du fondateur, non revendiquée ici.
- **Mode 20 `R4_BACKGROUND_FADE_TO_BLACK`** : comportement inchangé,
  volontairement. Le contrat exige un fond assombri (luma →0.18, saturation
  →0.72, blur →7px) avec sujet/CTA protégés (`hero_subject_opacity=1.0`) :
  aucune matte sujet fiable n'est déclarée ni disponible dans le shader
  scène ; fader la scène entière doublerait le fondu de l'overlay temporel
  et assombrirait le sujet contre le contrat. L'overlay temporel applique
  déjà le fondu luminance (visible), et le texte/CTA est composé **après**
  la scène donc protégé de fait. La saturation/blur de fond déclarés ne
  sont pas appliqués : écart de fidélité documenté, aucun paramètre modifié.

Schémas des géométries déclarées : `planches/schema-transition-mode18-grille.png`,
`planches/schema-transition-mode19-panneaux.png` (schémas synthétiques des
paramètres déclarés, pas des captures vidéo).

## 7. Tests

- Nouveau `TypographyV2Test` (engine) : planchers par rôle + minimums de
  fitting sur copie, non-mutation du maître, dérivation des rôles,
  override par fenêtre seulement si le plancher l'exige, diagnostic de
  fitting, réparation (séparation, cas limites canvas, fenêtres conformes/
  séquentielles/côte-à-côte intactes, CTA conservé), préservation des
  paramètres déclarés R-T3 (modes 18/19/20 : frames, durées, grille,
  panneaux, bordure).
- Attentes V1 relevées aux planchers de rôle V2 dans
  `TypographyLegibilityTest` (prix 21px→44px, nom 12px→40px) et
  `TypographyRotationIsolationTest` (prix 21px→44px) : comportement V2
  intentionnel, aucun test supprimé.
- Suite complète via le workflow Android existant (`run_emulator: false`
  conservé) : voir le run CI du commit de livraison et le manifeste
  (tests JVM verts exigés avant livraison ; génération d'APK ≠ validation
  physique).

## 8. Intégrité

SHA-256 avant/après sur ZIPs, JSON, vaults, CameraX, rotation,
transitions et moteur concerné : voir `MANIFESTE-SHA256.md`
(AVANT V2 : 77 entrées ; APRÈS ajouté en fin de mission avec justification
de chaque entrée MODIFIÉE). Aucun JSON maître, aucune ressource protégée
modifiée.

## 9. Limites explicites

- Aucune validation physique sur téléphone n'est revendiquée : le
  fondateur teste lui-même les APK sur son appareil.
- Les planches sont des rendus synthétiques (polices réelles, métriques
  réelles) générés hors moteur ; elles démontrent la géométrie et les
  tailles, pas le rendu GL complet ni les animations frame à frame.
- Les offsets temporels de source des modes 18/19 et la matte sujet du
  mode 20 restent non échantillonnés (documenté §6) : les paramètres
  déclarés sont inchangés et les effets sont désormais **visibles**, avec
  les courbes/géométries déclarées.
- Si une taille lisible minimale ne tient pas dans une fenêtre d'un futur
  package, le diagnostic §3 remonte les dimensions exactes au lieu d'un
  débordement silencieux : adaptation de composition à décider alors,
  sans toucher aux JSON maîtres sans autorisation.
- Le rendu GPU réel des modes de transition 18/19 (et le fondu scène du
  mode 20 au-delà de l'overlay temporel) n'a pas été exécuté en JVM :
  seule la progression déterministe des courbes est prouvée ; l'image
  rendue reste à valider sur l'appareil du fondateur (§6, adaptation
  technique non validée).
