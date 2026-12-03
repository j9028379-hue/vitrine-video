# Beauté T1 — intégration, validation CI en attente

Les fichiers contractuels de `test-fixtures/beauty-t1-source/T1/` sont empaquetés byte-for-byte depuis la source. Le parser valide `T1_BEAUTE`, traduit explicitement l'identité historique du renderer Web `T2` vers l'unique package/runtime Android `BEAUTE-T1`, conserve les JSON source dans le RenderPlan, et fait converger les sessions Coiffeur, Coiffeuse et Esthéticienne T1 vers le même ZIP. `COMMERCE-T2` reste distinct. T2/T4 Beauté restent hors exécution/package.

## Ce qui est raccordé dans le code (validation CI non encore effectuée)

- Contrat des cinq réponses commerciales dans l'ordre source : `salon`, `service`, `ville`, `contact`, `prix`. Les destinations de rendu sont validées exactement depuis le contrat; geste, détail, résultat et appels à l'action sont dérivés ou fixes, et ne sont pas de nouvelles questions. Les champs vides facultatifs restent omis sans inventer de valeur.
- Les douze plans P01–P12, scènes source S1–S4, fenêtres source/sortie, vitesses, zooms et ancrages sont interprétés. La vitesse source est appliquée avec un effet Media3; l'audio des prises est désactivé conformément au plan `no_stream`.
- Raccords : `split_slide` à deux panneaux, iris radial et poussée diagonale disposent de géométries Media3/GL dédiées; les raccords source `cut_geste`, `match_outil`, `match_profil` et `rail_vert` de durée nulle restent des coupes franches. Les déclarations JSON sont conservées et vérifiées.
- Les calques de texte utilisent les trois polices TTF licenciées, des positions, fenêtres, groupes d'animation et décorations dérivés du plan/design. Le reveal horizontal prend en compte le début, la durée et les décalages du lockup P12.
- Le package déterministe `BEAUTE-T1-1.0.1.zip` inclut contrat, plan, guide 12 états, formulaire 5 réponses, polices/licences et catalogue/médias de référence. Générateur : `tools/build_beauty_t1_package.py`; audit de présence dans l'APK Release : `tools/verify_beauty_t1_apk.py`.
- Quatre médias de référence concordent avec `recette-sonore.json` : `fma-279236` — `38faa76f266db570872e01b167d7474dd9d1e74a1c72a04c917fe73985f5122b`; `fma-279237` — `a67453bb18599905c4414bc11db239dce3902bb78d3a254d01a49f85cc0e4518`; `fma-279239` — `8c746e07355941bd99094af90b2f617c7c43852bfa8a5de705ea5d19ed843586`; `fma-265362` — `31346ad2b8710f74866e009217f46bb866f53b33ad92655db5307963ebe20044`. La source déclare CC BY 4.0 et Content ID « non-vérifié »; le rendu final reste silencieux et n'active pas ces références.

## Validation restante

Les tests JUnit de contrat/package, la compilation Debug et Release, l'audit de l'APK réel et la livraison `release-apk-transfer` doivent encore passer sur GitHub Actions. Aucun résultat CI ni APK final n'est revendiqué avant ces contrôles. Un échec du job émulateur ne doit pas bloquer les jobs indépendants de tests, build et livraison; le fondateur fera ensuite l'installation et le test physique. La signature CI, si utilisée, n'est pas une signature de production Play Store.
