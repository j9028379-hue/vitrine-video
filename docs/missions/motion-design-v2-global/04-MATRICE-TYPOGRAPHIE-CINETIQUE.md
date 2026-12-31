# 04 — Matrice de typographie cinétique

**Principe fondateur non négociable :** un texte ne quitte jamais sa fenêtre narrative. La typographie cinétique proposée ici **habite les fenêtres existantes** (champs `images`, `entree`, `motion_group_*` des contrats) ; elle ne crée ni nouveau calque, ni nouveau placement, ni nouveau rôle. Le moteur Typographie V2 (base `8aca7fd`, validée et inchangée par cette mission) reste l'autorité de lisibilité : planchers px par rôle (SHOP_NAME/PRODUCT/TITLE 40, PRICE 44, PHONE 40, PROMOTION 40, CATCHPHRASE/CTA 36, OLD_PRICE/DISTRICT/CONTENT 32, MENTION/UNKNOWN 28 — échelle du canevas de référence), copie seule jamais mutée, réparation anti-chevauchement avec vérifications `UNRESOLVED_OVERLAP`/`CANVAS_OVERFLOW`.

Recherche externe consultée le 30/12/2026 (détail des sources en fin de document) : tenue minimale d'une phrase ≈ 1,2 s, changement toutes les ≈ 0,8 s, ~6 mots lisibles au plus, CTA plus grand texte tenu ≥ 1,5 s en fin, deux familles au plus par composition, révélations masquées par lignes, « scale punches » sur le mot-clé, vérification téléphone son coupé et image par image. Transposées à 30 fps : 1,2 s = 36 frames de tenue ; les fenêtres T3 (138 à 240 frames) sont très supérieures à ces minima — l'espace créatif existe **sans déplacer aucun texte**.

## 1. Une animation par rôle (dans les fenêtres protégées)

| Rôle (moteur) | Animation proposée | Règle de sécurité | Fenêtre type relevée |
|---|---|---|---|
| SHOP_NAME | Masque de ligne (révélation sous un bord invisible) + montée douce | Le nom complet doit être lisible dès la fin de l'entrée ; jamais de tronçon intermédiaire présenté comme le nom | T3 G01 [18,156] entrée 30 ; T2-R signature 95 px |
| PRODUCT / TITLE | Masque gauche→droite + settle (léger dépassement puis repos) | Produit annoncé entier avant maintien ; pas de révélation caractère par caractère sur un nom propre long | T3 G01 produit 78 px ; R-T1 `left_to_right_mask_plus_soft_rise` 20 f |
| PRICE | **Révélation globale** (fondu/échelle courte) du montant **complet** | **Aucune valeur intermédiaire trompeuse** : interdire masque partiel et stagger de chiffres qui exposeraient un préfixe différent du prix réel (ex. « 2 500 » lu « 2 ») ; `FCFA` est **indivisible** et soudé au montant ; séparateurs de milliers et décimales exacts (typiographie française des espaces) | T3 G02 `split_reveal_with_price_settle` entrée 24 — le « settle » ne doit porter que sur l'opacité/échelle du bloc entier |
| PHONE / WhatsApp | Apparition globale, jamais de composition chiffre par chiffre | Un numéro révélé par morceaux peut former un autre numéro valide : interdit ; bloc entier, groupes conservés | T3 G04 whatsapp 36 px ; C-T1 `numero` entrée 12 « lever » |
| OLD_PRICE | Barré qui se dessine **après** le prix complet visible | Le barré ne doit jamais masquer le montant pendant sa lecture | Rôles moteur Typographie V2 |
| PROMOTION | « Pop » contrôlé unique (échelle brève + repos) | Un seul pop par fenêtre ; pas de clignotement (accessibilité : ≤ 3 flashs/s, seuils W3C 2.3.1) | Aucun clignotement/strobe dans les contrats relevés |
| CATCHPHRASE (accroche) | Révélation par mots en cascade douce (word stagger), dans sa fenêtre | Maintien ≥ 36 frames après la dernière entrée de mot ; une idée par écran | T3 G03 `center_bloom_and_signature` entrée 30 |
| CTA | Construction séquentielle verrouillée (dernier élément du groupe) | CTA = plus grand texte tenu en fin (≥ 45 frames) ; opacité 1,0 garantie à la frame 899 (T3) | T3 G04 cta 29 px déclaré — **sous le plancher moteur 36** : la politique V2 s'applique, le contrat ne l'écrase pas |
| DISTRICT (quartier) | Fondu court groupé avec le nom | Ne jamais passer devant le nom/produit dans la cascade | T3 G04 quartier 30 px (plancher moteur 32) |
| CONTENT (offre/contenu T5) | Fondu séquentiel par bloc, ordre de lecture | R-T5 : entrées 3 frames — ne pas allonger sans décision de profil | T5-R contenu 58 px, offre 62 px |
| MENTION / UNKNOWN | Apparition neutre, aucune cascade | Pire cas = rôle minimal ; jamais d'animation « signature » sur un rôle inconnu | Planchers V2 |

**Règles transverses de construction des valeurs :**
1. **Prix et numéros : valeur intangible.** Toute animation opère sur le bloc complet (opacité, échelle, translation du bloc). Le masque de ligne est réservé aux noms/produits/accroches.
2. **`FCFA` indivisible** : suffixe soudé au montant dans le champ résolu (`TextFieldResolver`) ; aucune coupure possible entre chiffres et devise, aucun séparateur insécable perdu.
3. **Séparateurs exacts** : espaces de milliers et virgule décimale proviennent du champ commerçant résolu, jamais reformattés par le moteur d'animation ; une valeur intermédiaire d'animation sur un prix est un bug bloquant (contrôle V du doc 08).
4. **Cascade bornée** : word-stagger ≤ ~6 mots visibles, écart entre mots court, et **hold final ≥ 36 frames** avant sortie de fenêtre (les fenêtres relevées le permettent partout).
5. **Aucun texte ne sort de sa fenêtre** : l'animation se termine à l'intérieur de `images [début, fin)` ; la réparation anti-chevauchement V2 reste postérieure et prioritaire (elle peut déplacer dans l'espace, jamais dans le temps).

## 2. Vérification des 4 groupes T3 dans le JSON (relevé exact)

Source : `contrat-candidat.json` T3, calques + `motion_group_id` / `motion_group_start_f` + `text_motion_source`.

| Groupe | Fenêtre `images` | `motion_group_start_f` | `entree` (f) | Mouvement déclaré | Champs et tailles déclarées |
|---|---|---|---|---|---|
| G01 IDENTITY | [18, 156] | 18 | 30 | `left_to_right_mask_plus_soft_rise` | nom 34 px, produit 78 px |
| G02 OFFER | [210, 378] | 210 | 24 | `split_reveal_with_price_settle` | produit 64 px, prix 58 px |
| G03 HOOK | [450, 606] | 450 | 30 | `center_bloom_and_signature` | accroche 62 px, nom 34 px |
| G04 FINAL | [660, 900] | 660 | 48 | `sequential_identity_contact_lockup` | nom 34, produit 64, prix 58, whatsapp 36, quartier 30, cta 29 px |

**Vérification en 4 couches (honnête) :**
1. **JSON : confirmé** — les 4 groupes, leurs fenêtres et leurs mouvements sont présents dans le contrat livré (relevé ci-dessus) ; `text_motion_source` contient `binding_rule`, `allowed_merchant_fields`, `fonts`, `legibility`, `graphics`, `transition_contract` et la règle de visibilité des transitions sur le texte.
2. **Modèle/parseur :** les champs existent dans le contrat que `ContratCandidatParser` lit ; la fidélité champ-à-champ du `motion_group` dans le modèle est un **contrôle d'implémentation** (doc 08), pas une preuve de cette mission.
3. **Évaluateur :** `TextMotionEvaluator` existe dans le moteur et la progression des courbes est testée sur JVM pour les transitions R3 ; l'évaluation temporelle exacte des 4 groupes sur pixels n'a pas été exécutée ici.
4. **Pixels : non vérifié dans cette mission** (aucun appareil) — niveau 6 « fondateur/téléphone » requis avant toute validation. Les tailles déclarées 29–34 px de plusieurs rôles G01/G04 sont **sous les planchers V2** : en rendu réel, la politique de lisibilité relève la copie — c'est le comportement validé de la base `8aca7fd`, et il doit être assumé visiblement plutôt que « corrigé » dans les JSON.

## 3. Correspondance avec les autres packages (fenêtres relevées, doc 02)

- **RESTAURATION-T1** : même mouvement déclaré partout (`left_to_right_mask_plus_soft_rise`, entrées 20–21 f) — la bibliothèque commune peut l'implémenter **une fois** et le profiler par package ; attention au micro {nom} 12 px entrée 0 (plancher UNKNOWN 28 : la politique V2 le relève).
- **RESTAURATION-T2** : vocabulaire « plume/lever/vague » avec les mêmes fenêtres que T3 (G01 [18,156] entrée 30, G02 [210,378] entrée 24, G03 [450,606] entrée 30 « vague », G04 [660,900] entrée 48) — T2 et T3 partagent la **même architecture narrative texte**, ce qui rend la bibliothèque commune très naturelle… et l'écart G1 (transitions) d'autant plus visible.
- **COMMERCE-T1** : entrées nommées courtes (12–23 f) et fenêtres plus brèves ([45,171], [194,295], [321,407]…) : les cascades de mots y sont à proscrire (fenêtres trop courtes pour un hold de 36 f après cascade) — masques de ligne uniquement.
- **RESTAURATION-T5** : entrées « fondu » de 3 f partout — la sobriété est l'identité ; la bibliothèque ne doit pas « enrichir » T5 malgré elle (profils par package, doc 06).
- **BEAUTE** : fenêtres par étapes du plan (`hook/offer/cut/lockup`) plutôt que par calques datés — l'animation par rôle s'y branche sur les étapes, avec les mêmes règles prix/téléphone.

## 4. Recherche externe (consultée le 30/12/2026)

| Référence | URL exacte | Constat retenu | Application | Limite |
|---|---|---|---|---|
| Kinetic Typography: 10 Examples From Ads, Film & Music | https://animationexplainers.com/kinetic-typography/ | Commencer par le texte/l'audio, 1–2 polices, maintenir chaque phrase lisible (≥1–2 s), vérifier au téléphone son coupé | Hold ≥36 f ; contrôle téléphone obligatoire (doc 08) | Conseils généraux, pas d'Android |
| Kinetic Typography Video: Rules, Timing and an Example | https://vox.style/blog/kinetic-typography-video | ≤6 mots à l'écran, phrase ≥1,2 s, changement ~0,8 s, CTA plus grand tenu ≥1,5 s, révélations masquées, scale punches | Grille de lecture du §1 ; CTA T3 tenu jusqu'à 899 | Cadre « modern explainer » : les fenêtres VITRINE VIDÉO sont plus longues, donc compatibles |
| Kinetic Typography Without After Effects | https://oakgen.ai/blog/kinetic-typography-without-after-effects | Budget ~2 mots/s, fragments, chiffres en numerals, W3C 2.3.1 (≤3 flashs/s) | Interdiction de strobe ; mots-clés en cascade, pas de transcription | — |
| Media3 `GlEffect`/`CanvasOverlay` (Android Developers) | https://developer.android.com/reference/androidx/media3/effect/GlEffect ; https://developer.android.com/reference/androidx/media3/effect/CanvasOverlay | Overlays temps-marqué pour dessiner texte/masques par frame | Véhicule technique des masques et cascades (doc 06) | Vérifier les symboles dans Media3 1.5.1 épinglé |

**Conclusion du document :** la matière créative existe déjà dans les contrats (groupes, mouvements nommés, fenêtres généreuses). Le travail d'implémentation n'est pas d'inventer des animations, mais de **rendre fidèlement celles qui sont déclarées**, rôle par rôle, sans jamais laisser une animation découper un prix ou un numéro.
