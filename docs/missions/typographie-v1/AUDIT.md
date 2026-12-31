# Audit typographique (avant correction) — Corrective typographie V1

Base : `f180e47f6707205270c141e7ba5a85bd173c34c2` — branche `arena/6b6bb33a-vitrine-video`.
Méthode : lecture des parseurs et des JSON maîtres des 9 packages + simulation fidèle de
`TextFieldResolver.layoutWindow()` (mesures PIL sur les polices réelles des packages,
contenus réalistes par champ). Aucune modification de JSON maître, de ZIP ou de transition.

## Cause racine n°1 — effondrement silencieux à 14px (CONFIRMÉ PAR LE CODE + simulation)

Dans `layoutWindow()`, la boucle de hauteur utilisait un **interligne figé avant la boucle**.
Si `lignes × interligne > maxHeightPx`, la condition ne dépendait plus de la taille `sz` :
la boucle ne pouvait jamais converger et réduisait la taille jusqu'au plancher dur codé
`14f` (en ignorant même `taille_min_px` déclaré dans le JSON).

Déclencheurs mesurés (dès que le texte passe sur 2 lignes) :

| Package | Fenêtre | Déclarée | Rendue avant | Raison |
|---|---|---|---|---|
| COMMERCE-T1 | enseigne (nom) | 100px | **14px** | interligne 108 ×2 = 216 > plafond parseur 132px |
| COMMERCE-T1 | signature (nom) | 95px | **14px** | idem |
| COMMERCE-T1 | produit | 68px | **14px** | idem |
| RESTAURATION-T1 | G05_PRODUCT | 84px | **14px** | `maxHeightPx=84` dans le JSON pour 2 lignes |
| RESTAURATION-T2 | nom signature | 95px | **14px** | plafond parseur 132px |
| RESTAURATION-T2 | produit display | 72px | **14px** | idem |
| RESTAURATION-T2 | accroche | 72px | **14px** | idem |
| RESTAURATION-T3 | S1 produit | 78px | **14px** | idem |
| RESTAURATION-T5 | contenu (texte principal) | 58px | **14px** | interligne ×1.2 ×2 = 139 > 132 |

14px sur un canvas 720px ≈ 7dp sur téléphone : illisible. Ce défaut du moteur — pas les
tailles des JSON — est la première cause du problème signalé par le fondateur.

## Cause racine n°2 — petites tailles déclarées rendues telles quelles

Fenêtres dont la taille déclarée (donc rendue, faute de mieux) est sous le seuil de
lisibilité téléphone (~28px sur canvas 720) :

- COMMERCE-T2 (via `render/film.py`) : label « PRIX » **21px**, « Commander sur WhatsApp » 30px,
  quartier 31px, nom 35px.
- BEAUTÉ-T1 : ville **23px** (×3 fenêtres), label « LA PRESTATION » 23px, prix secondaire 23px,
  détail/geste 31px.
- RESTAURATION-T1 : micro-nom **12px**, nom G05 **13px**, quartier 24px, prix G05 **26px**
  (alors que le même package déclare un prix à 86px en G02 — incohérence JSON signalée,
  non corrigée par nous), CTA 35px.
- RESTAURATION-T3 : CTA 29px, quartier 30px, nom light 34px, whatsapp 36px.
- COMMERCE-T4 : condition 37px (le bloc prix 55/89px est correct et inchangé).

## Fenêtres déjà correctes (préservées à l'identique)

Titres, produits héros et prix principaux ≥ 56px (C-T1 prix 78px, R-T1 prix G02 86px,
R-T2 prix/whatsapp 72px, R-T5 prix 88px, C-T3 style 75px/fin 85px, C-T4 bloc prix 89px,
Beauty salon 70px/prix 66px) : rendus à leur taille déclarée ou réduits proprement par la
largeur de fenêtre (ex. démonstration C-T3 : 75px déclarés → 41px rendus pour tenir en
3 lignes dans 664px — comportement correct, inchangé).

## Anomalies JSON constatées (NON modifiées — JSON maîtres intouchables)

- R-T1 G05 : `taille_min_px=52` supérieur aux tailles déclarées 26/34/13/35px des mêmes
  calques (plancher JSON incohérent ; le moteur ne réduit jamais sous la taille de départ).
- R-T1 G05_PRODUCT : `maxHeightPx=84` incompatible avec 2 lignes à interligne ~82px.
- R-T1 G04_NOM : `taille_min_px=62` = taille déclarée, `lignes_max=1` : un nom long déborde
  de `largeur_max=576` (comportement du JSON, inchangé).

## Correction appliquée (voir MANIFESTE-SHA256.md et le commit)

1. **Moteur** (`TextFieldResolver`) : interligne effectif proportionnel à la taille
   courante pendant le fitting hauteur (fonction partagée `lineSpacingPxAt`, aussi utilisée
   par le dessin) — la boucle converge au lieu de s'effondrer ; plancher de lisibilité
   absolu 24px respectant `taille_min_px`. À taille déclarée, l'interligne effectif égale
   l'interligne déclaré : aucune composition existante ne change quand aucune réduction
   n'a lieu.
2. **Politique typographique** (`TypographyLegibilityPolicy`, nouveau) : sur **copie** du
   spec au moment de la construction de la superposition (rendu et preview — jamais sur le
   plan maître) : < 28px → relevé à 28px ; [28,56) → ×1.15 avec interligne proportionnel ;
   ≥ 56px → inchangé. Bloc prix apparié : facteur unique dérivé du prix après (hiérarchie
   exacte préservée). Devise séparée : même facteur que sa fenêtre. Aucune autre propriété
   touchée (positions, ancrages, polices, couleurs, relief, `emRefPx`, fenêtres temporelles,
   transitions : intacts).
3. Aucun texte ne rétrécit : le départ est relevé ou égal, les boucles de fitting sont
   identiques ou convergentes.

## Résultats simulés (polices réelles, contenus réalistes) — extrait

| Package | Fenêtre | Déclarée | Avant | Après |
|---|---|---|---|---|
| COMMERCE-T1 | enseigne | 100px | 14px | 61px |
| COMMERCE-T1 | produit | 68px | 14px | 61px |
| RESTAURATION-T1 | produit G05 | 84px | 14px | 52px (= plancher JSON) |
| RESTAURATION-T1 | micro nom | 12px | 12px | 28px |
| RESTAURATION-T2 | nom signature | 95px | 14px | 61px |
| RESTAURATION-T3 | produit S1 | 78px | 14px | 70px |
| RESTAURATION-T5 | contenu principal | 58px | 14px | 28px (borne : largeur fenêtre, texte ≤140 car.) |
| COMMERCE-T2 | label PRIX | 21px | 21px | 28px |
| COMMERCE-T2 | nom | 35px | 35px | 40px |
| BEAUTÉ-T1 | ville | 23px | 23px | 28px |
| COMMERCE-T3 | démonstration | 75px | 41px | 41px (inchangé, borne largeur) |
| tous | titres/prix ≥56px | — | = déclarée | = déclarée (inchangé) |

Limites de la simulation : mesures PIL (avances TTF) ≠ moteur Android au pixel près ;
polices variables (Playfair/Montserrat) mesurées en instance par défaut (le poids déclaré
800/900 élargit légèrement). Ces écarts n'affectent pas la logique de fitting vérifiée par
les tests unitaires. **Aucune validation sur téléphone n'est revendiquée** : la validation
physique reste au fondateur.
