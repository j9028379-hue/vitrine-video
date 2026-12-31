# 07 — Performance et budgets Android

**Règle de la mission : aucun chiffre inventé.** Aucun téléphone n'est disponible dans le sandbox : ce document définit des **classes de coût mesurables** et des **seuils d'acceptation à vérifier sur appareil**. Toute valeur numérique ci-dessous est un budget proposé (à confirmer par mesure physique, niveau 7), jamais un résultat mesuré. « Mesure physique en attente » est l'état honnête de tous les effets à ce jour.

## 1. Classes de coût P0/P1/P2 (définitions mesurables)

Le coût d'un effet se mesure par **fenêtre d'influence** (frames où l'effet est actif), **passes** (rendus plein cadre ou partiels), **échantillons par pixel** et **résolution de travail** — quatre quantités lisibles dans un shader et mesurables par trace GPU.

| Classe | Définition (tous critères ensemble) | Exemples du catalogue | Budget-seuil proposé (à vérifier) |
|---|---|---|---|
| **P0** — coût quasi nul | Fenêtre ≤ 20 frames ; 1 passe ; transformation de sommets/matrices ou alpha d'overlay ; ≤ 1 lecture texture par pixel ; résolution de sortie pleine | Coupes franches, `SOFT_BLEND`, fondus texte, masques texte (Canvas), zoom matriciel du `TimelineEngine`, gel (copie de frame) | Surcoût GPU par frame active ≤ +3 % vs case de référence sans effet ; aucun impact mesurable sur le temps total |
| **P1** — passe simple | Fenêtre ≤ 20 frames ; 1 passe plein cadre ; mathématiques bornées par pixel (pas de boucle de sampling) ; ≤ 2 lectures texture | Tuiles (mode 18), panneaux (mode 19), flash/bloom additif, masques géométriques, whip par matrice + flou directionnel simple passe si ≤ 5 taps | Surcoût GPU par frame active ≤ +10 % ; surcoût temps total d'export ≤ +5 % |
| **P2** — passe lourde | Boucle de sampling (≥ 9 taps), flou radial/gaussien, multi-passes, ou downsample/upsample | Flou radial E13, mode 20 (luma + blur animé) si blur multi-taps, whip avec vrai motion blur multi-taps | Surcoût temps total d'export ≤ +20 % **et** aucun dépassement thermique/anomalie mémoire ; downsample obligatoire au-delà de 9 taps (voir §3) |

Règles d'attribution : un effet est classé par sa **fenêtre la plus coûteuse** ; toute classe P2 exige une mesure physique avant activation dans un profil livré (défaut = repli P0/P1 nommé). Les effets texte (masques/cascades Canvas du doc 04) sont P0 **si** le dessin reste borné au cadre du texte ; un overlay plein cadre par frame équivaut à P1.

## 2. Budgets de film complet (téléphones d'entrée de gamme, Afrique de l'Ouest)

Contexte d'emploi visé : smartphones modestes (GPU type Mali-G52/Adreno 506 et équivalents, RAM 2–4 Go), réseaux lents, chaleur ambiante élevée, batterie contrainte. Les budgets suivants sont les **seuils d'acceptation** proposés pour tout effet livré — ils se vérifient, ils ne se déclarent pas :

1. **Temps d'export total** : un rendu 30 s/720×1280 avec Motion Design ne doit pas dépasser **+20 %** du temps du même film sans les nouveaux effets (contrôle A/B sur le même appareil, même thermique). Au-delà : rejet ou repli de classe.
2. **Mémoire** : aucun bitmap non borné ; textures d'effets = résolutions contractuelles ou réduites (downsample P2) ; pool de textures du `BaseGlShaderProgram` plafonné à la capacité déclarée par le profil ; pas de croissance sur les 900 frames (pas de fuite par frame).
3. **Thermique** : deux exports consécutifs sans chute de cadence anormale ni arrêt ; les fenêtres P2 sont courtes (≤ 17 frames relevées) — le budget thermique se joue sur la **répétition**, pas sur une fenêtre isolée.
4. **Progression honnête** : `Transformer.getProgress` (états `PROGRESS_STATE_*`) reste la source de l'UI ; un export à la fois sur une instance (contrat Media3) ; annulation propre via `cancel()`.
5. **Repli déterministe en conditions dégradées** : si le profil détecte un appareil sous le seuil (profil de capacités au démarrage, sans télémétrie réseau), les effets P2 retombent sur leur repli P1/P0 **nommé dans le profil** — jamais de suppression silencieuse d'effet, jamais d'abaissement de résolution de sortie (le contrat 720×1280/30 fps est protégé).

## 3. Optimisations imposées par la recherche (consultée le 30/12/2026)

| Technique | Source | Application |
|---|---|---|
| Poids de flou pré-calculés (« baked ») plutôt que calculés par pixel ; interpolation matérielle GL pour lisser entre taps | http://sunsetlakesoftware.com/2013/10/21/optimizing-gaussian-blurs-mobile-gpu | Flou radial E13 / mode 20 : aucun `exp()`/gaussienne par pixel |
| Éviter les lectures de texture dépendantes (positions calculées dans le fragment shader) : passer les offsets en varyings depuis le vertex shader tant que le budget de varyings le permet | idem | Whip directionnel et radial blur : offsets en varyings ou tap count réduit |
| Downsample 4× (divise les pixels par ~16) pour les flous larges, blur à petite sigma, upsample linéaire | idem | Obligatoire dès > 9 taps ; compromis de netteté de chute assumé et revu au niveau 6 |
| Sampling radial borné avec décroissance exponentielle pré-calculée | https://salivity.github.io/glsl/article/glsl-god-rays-radial-blur-post-processing | E13 : nombre d'échantillons constant, jamais de boucle à borne variable par pixel |
| Compteurs GPU Mali/PowerVR/Adreno et renderstages via Perfetto/AGI | https://perfetto.dev/docs/data-sources/gpu ; https://developer.android.com/agi/sys-trace/counters | Protocole de preuve niveau 7 : trace `gpu.renderstages` pendant un rendu complet + compteurs vendeur si disponibles |

**Interdits de conception (cohérents avec les contraintes héritées) :** pas de Lottie par défaut (overlays animés vectoriels non bornés), pas de passes GPU sans analyse de classe, pas de bitmaps pleins cadres alloués par frame pour les masques texte (redessin borné au cadre du texte), pas de segmentation sujet (ML) dans le périmètre actuel — coût et fiabilité incompatibles avec la cible.

## 4. Protocole de mesure (à exécuter en Phase 1+, doc 08) — planifié, non exécuté

1. **Instrumentation locale** : réintroduire un journal de durées par phase (interprétation, pré-validation, décodage audio, pipeline, GPU par effet, total) désactivé par défaut et sans données commerciales — exactement le périmètre de l'ancienne Phase 0 perdue dans le reset du sandbox (doc 10) ; **aucune mesure n'est affirmée** tant que ce code n'est pas réécrit, revu et exécuté.
2. **Trace GPU** : Perfetto (`gpu.renderstages`, compteurs du vendeur) + corrélations ATrace/AGI sur téléphone d'entrée de gamme réel, export complet 900 frames, deux runs consécutifs (thermique).
3. **A/B** : même film, effets désactivés/activés, même appareil chargé au même niveau — le delta est le coût réel de l'effet (classe P0/P1/P2 confirmée ou déclassée).
4. **Ledger de frames** : frames exportées comptées dans le MP4 produit vs ledger calculé du doc 05 (écart = bug bloquant).
5. **Verdicts** : un effet ne dépasse pas le niveau 6 (pixels) sans trace GPU, ni le niveau 7 sans A/B thermique ; tout dépassement de budget = repli de classe ou rejet (règle +20 % du doc 08).

## 5. État actuel honnête

- Coûts **non mesurés** pour les modes 18/19/20 et pour tout effet futur : niveau 7 = « en attente » partout.
- Aucun benchmark publié n'est cité comme preuve pour nos appareils : les références externes servent aux **techniques d'optimisation**, pas aux chiffres.
- Le seul chiffre de performance défendable aujourd'hui est structural : fenêtres P2 courtes (9–17 frames sur 900), contrats 720×1280, un export à la fois.
