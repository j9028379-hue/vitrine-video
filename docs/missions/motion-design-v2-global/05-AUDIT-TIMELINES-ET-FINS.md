# 05 — Audit des timelines et des fins

**Méthode :** frame ledgers calculés depuis les JSON des packages (scènes, plans, `sortie_s`, `images`, pools de prises) et, pour RESTAURATION-T1, depuis sa spécification d'ingénierie V1.2 livrée dans le ZIP. **La référence T1 documentée ne se généralise pas** : chaque gabarit a son propre ledger ci-dessous. Aucune mesure physique (durée réelle de rendu, dérive A/V lue dans un MP4) n'a été produite pendant cette mission : les colonnes « mesuré » sont explicitement « en attente ».

Rappel de format commun relevé dans les packages : 30 s, 30 fps, **900 frames**, 720×1280 contractuel, 4 scènes (sauf T1-R : 14 plans sur 4 scènes). Les sémantiques diffèrent : T3 déclare `inclusive_start_and_end` pour les frames et `[start, end_exclusive)` pour les secondes — cette dualité est relevée partout où elle existe et ne doit pas être « harmonisée » en silence.

## 1. Frame ledgers par gabarit

| Gabarit | Frames exportées | Sources utilisées | Sources gelées (freeze) | Poignées lues non exportées | Prise non lue | Début CTA / gel / fondu final | Dernière frame |
|---|---|---|---|---|---|---|---|
| RESTAURATION-T1 | 900 | **785** (spec V1.2, ligne 2974 : « 900 exportées = 785 source + 115 figées ») | **115** | **18** lues non exportées (spec ligne 2645) | **97** non lues | CTA 795–899, gel dès 870 (spec) | 899 = gelée du CTA, opacité finale selon spec |
| RESTAURATION-T2 | 900 (scènes 0/180/420/630/900 en sortie) | Non chiffré dans le contrat-candidat (sources = prises de capture par scène) | Non déclaré | Non déclaré | Non déclaré | G04 texte [660,900] ; aucun calque CTA fixe ; fondu final non déclaré dans le contrat relevé | 899 = fin de S4 (champ texte final [660,900]) |
| RESTAURATION-T3 | 900 | Par scène : durées 180/240/210/270 = 900 (format contractuel), intervalles stables documentés (doc 03) | Non déclaré dans le contrat-candidat | Poignées implicites des jointures E04/E10/E13 (transitions inter-scènes) | Non déclaré | CTA dans G04 [660,900] ; E17 assombrissement 885–899 ; gel non déclaré | **899 @ 29,9667 s** : fond peut s'assombrir, jamais noir intégral ; sujet/CTA/WhatsApp opacité 1,0 |
| RESTAURATION-T5 | 900 (scènes 6/8/7/9 s) | Non chiffré (prises par scène) | Non déclaré | Transitions de 8 f aux jointures 176–183 / 416–423 / 626–633 | Non déclaré | WhatsApp [694,900], quartier [752,900] ; pas de fondu final dédié relevé | 899 = fin S4 texte |
| COMMERCE-T1 | 900 (sorties 0–6/6–14/14–21/21–30 s) | Captures plus longues que les sorties (8/10/9/11 s de capture pour 6/8/7/9 s) → **réserve de poignées structurelle** | Non déclaré | Différence capture−sortie (60/60/60/60 frames par scène) — poignées disponibles, non comptées comme « lues » dans le contrat | Non déclaré | `appel`/`numero` [765,879] ; effet H « fermeture en lamelles » [29,3–30 s] ferme le film (879–899) | 899 = dernière frame de « fermeture en lamelles » |
| COMMERCE-T2 | 900 | **Somme sources par scène = 180+240+210+270 = 900** (chaque prise repart de 0) — ledger exact, aucun gel | 0 (aucun) | 0 déclaré ; les zooms utilisent des trajectoires [3,2,3,3] points, pas des poignées temporelles | 0 | S4 [630,900] porte nom/quartier/whatsapp ; pas de fondu final déclaré | 899 = fin S4 |
| COMMERCE-T3 | 900 (partition 0/180/420/630/900) | Segments des `raccords`/`liaisons` de la partition (non totalisés ici) | Non déclaré | Raccords = zones de jonction (équivalent fonctionnel) | Non déclaré | Selon partition (`texte` + `etalonnage`) | 899 = fin de partition |
| COMMERCE-T4 | 900 (0/180/420/630/900) | Coupes image par image relevées (0, 21, 49, 74…) sur zooms entier/détail | Non déclaré | Coupes franches : poignées non requises | Non déclaré | S4 « MONTRE LE… » (titre relevé) — fin portée par la partition | 899 = fin S4 |
| BEAUTE-T1 | 900 | 12 plans ; `src` de départ relevés : P01 src 2, P02 src 44, P03 src 6… (décalages = poignées consommées en amont) | Non déclaré (plans continus, pas de freeze nommé) | Poignées implicites = offsets `src` des plans + coupes `split_slide` 18 f / `iris_vert` 12 f | Le plan consomme des sous-plages de chaque prise (durées de plans < prises) | Étape `lockup` finale (badge) ; fondu final non nommé dans le plan relevé | 899 = fin du dernier plan (étapes hook→offer→cut→lockup) |

Lecture : seul **T1-R** documente un ledger complet (785 + 115 = 900 ; 18 poignées ; 97 non lues) — c'est une qualité de sa spec V1.2, pas une norme du catalogue. Pour les autres, les cases « non déclaré » sont des **trous de documentation à combler en Phase 1** (doc 08), pas des zéros à supposer.

## 2. Fins de film — ce qui est réellement contracté

- **T3 (la référence) :** fin = E17 (885–899) **assombrissement sélectif**, opacités garanties sujet/CTA/WhatsApp = 1,0, champs dynamiques requis présents à la frame 899. Le dernier « temps fort » est le lockup G04 dès 660 (240 frames = 8 s de tenue).
- **T1-R :** fin = gel du CTA dès 870 + CTA plein cadre 795–899 (les deux tiers de S4 sont un panneau final gelé 115 frames au total dans le film) — philosophiquement opposé à T3 (gel total vs assombrissement vivant) : la bibliothèque commune doit supporter **les deux stratégies de fin comme profils**, pas en imposer une.
- **C-T1 :** fin = effet H en lamelles (879–899) après l'appel WhatsApp [765,879] — la fermeture est un effet, pas un fondu.
- **T2-R / T5-R / C-T2 / C-T3 / C-T4 / BEAUTE :** aucune mécanique de fin dédiée relevée dans les JSON audités (pas de `fade_frames` exploitable relevé pour T2-R/T3-R/T5-R dans les contrats-candidats) : la fin est la fin de S4. C'est cohérent avec des montages « qui tiennent jusqu'au bout », mais toute évolution Motion doit décider explicitement la fin au lieu de la subir.

## 3. Synchronisation audio/vidéo

- Durée musicale contractuelle : 30 s instrumentales (T3 : profil dédié, cycle A→B→C→D→A choisi **après** rendu vérifié réussi ; état inchangé si échec — `after_success_only` dans le catalogue T3 relevé). Les autres packages déclarent leurs `audio_profile` (afrobeat/amapiano) sans mécanique de rotation visible dans le JSON audité.
- Le Motion Design **n'anime jamais « sur le beat »** supposé : les fenêtres d'effets sont aux jointures de prises et aux frontières de scènes (secondes exactes dans les contrats), pas calées sur une grille de BPM. Toute synchro fine musique/effet exigerait une mesure (niveau 7) qui n'existe pas encore.
- Dérive A/V de bout en bout (900e frame vs 30,000 s audio) : **non mesurée** — à mesurer sur MP4 réel en Phase 1 (ffprobe sur appareil/CI autorisée), jamais affirmée.

## 4. Conséquences pour l'architecture (docs 06–08)

1. Le `RenderPlan` doit **rendre explicite** pour chaque gabarit : frames totales/exportées/sources/gelées/lues-non-exportées/non-lues, début CTA, début gel ou fondu, dernière frame — un ledger **calculé et journalisable**, pas recopié du JSON.
2. Les fins « gel » (T1) et « assombrissement » (T3) deviennent deux **stratégies de profil** nommées, avec le même invariant : frame 899 complète, aucun noir créé, texte final opacité 1,0.
3. Les poignées sont une ressource : C-T1 en a structurellement (capture > sortie), C-T2 n'en déclare pas, BEAUTE les consomme en offsets `src`. Tout nouvel effet de jointure doit budgéter sa consommation de poignées (doc 07) avant d'exister.
