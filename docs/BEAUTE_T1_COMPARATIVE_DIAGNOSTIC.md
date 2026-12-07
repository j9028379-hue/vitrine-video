# Diagnostic Beauté T1 — paquet intégrateur normalisé et état du rendu

> Note de livraison actuelle : le ZIP normalisé SHA-256 `290a7132bc26ac1d3dd0543bf1aa752927cbc2e1f464da25d82808ee90ace7a5` est conservé dans `test-fixtures/beauty-t1-source/BEAUTE-T1-1.0.1.zip` pour les tests et le contrôle de provenance. Il est volontairement absent des assets Release; les routes Beauté T1 utilisent `BEAUTE-T1-ADAPTE-1.0.0.zip`.

## Source adoptée

Le paquet fourni `BEAUTE-T1-1.0.1-INTEGRATEUR-AVEC-MUSIQUES.zip` a été trouvé dans Drive, puis intégré sous le chemin runtime unique `vitrine-video-app/src/main/assets/packages/BEAUTE-T1-1.0.1.zip`. Les octets correspondent exactement au ZIP fourni (SHA-256 `99c45221b411cde088c68aaa4c2e7fdee50febc1ae6e4db975aa2b2ed408f878`, taille 4 174 055 octets).

Le manifeste embarque 32 entrées avec SHA-256 et tailles vérifiés. Les sept fichiers officiels d’ingénierie du dépôt sont présents byte-for-byte dans le paquet et leurs empreintes sources restent inchangées. La partition racine est `montage/partition.json`; le catalogue la référence directement. Il s’agit maintenant du contrat chargé par le chemin générique de l’interpréteur universel; l’ancien builder/converter, la partition dérivée dans `docs/derived`, et les parsers Beauté spécifiques ont été retirés.

Le nouveau contrat contient les quatre slots S1–S4, les 12 plans P01–P12, les onze raccords, la typographie, les calques, les motions, les décorations et les polices depuis `assets/fonts/`. Les réponses restent les cinq champs `salon`, `service`, `ville`, `contact`, `prix` (salon et service obligatoires); aucune modification d’écran ou de maquette n’est nécessaire.

## Ressources musicales

Les quatre pistes sont scellées dans le ZIP, pas téléchargées ou régénérées pendant le build. Les quatre HMAC ont été validés; chaque coffre a été déchiffré en mémoire et sa taille/SHA-256 dérivée vérifiée :

- `fma-279236`: SHA-256 dérivée `c178123f082aacebb693821e9f78a912d737bb343edabdbc783ff2ed26399434`, 995 468 octets.
- `fma-279237`: `fdf09f6d433641228f2d3a96d757296bdedc2dc7bc84f1e05d57c34c0d255a4b`, 979 916 octets.
- `fma-279239`: `31b7f62ec3ae82a2faebcd37761b7159c8a061028bc10c39f1946d60fb475d1b`, 1 069 772 octets.
- `fma-265362`: `5f74a021f91a930257e4a0b4d03d8aa7e1a69f2ef57d2925a7614f067e1a684c`, 896 042 octets.

Le chargeur universel priorise maintenant `music/BEAUTE-T1/1.0.1` depuis le paquet lorsqu’il existe, le matérialise dans le cache privé et vérifie la ressource contre le catalogue. Cela évite un second chemin indépendant ou une étape CI qui retélécharge et ressoude la musique. La rotation déclarée reste `cycle_4_apres_succes`, A→B→C→D→A.

## Incident Media3 antérieur

Run `47516626954`, commit `3ece4cf0f27f89525ff852c94a705d90ad658076`: tests JVM 177/177 et build Release réussis, mais le test Android instrumenté Beauté a encore remonté `EXPORT_7002`, `Muxer error`, avec `IllegalStateException: Abort: no output sample written in the last 21000 milliseconds`. Restauration T1 avait réussi dans la comparaison. Le run `47512180536` avait lui aussi atteint environ 83 % avant l’arrêt.

Les comparaisons précédentes ne contenaient pas une trace complète des opérations Media3 par plan; l’erreur seule ne prouve pas un défaut précis dans un effet, un raccord ou un codec. Aucun correctif moteur n’a donc été affirmé sur cette base. Le nouveau format appelle désormais le parseur générique; il doit être testé par le vrai `TemplatePackageLoader`, ses captures S1–S4 et le même pipeline Media3 avant de conclure si le changement d’intégration influe sur l’export.

## Preuves après intégration

Le vérificateur `tools/verify_beauty_t1_package.py` valide l’archive, ses sources, ses champs, les états du guide, les opérations attendues et les coffres musicaux. `BeautyT1ContractTest` charge maintenant le paquet avec le `TemplatePackageLoader`, sans bibliothèque externe, vérifie le RenderPlan et déchiffre les ressources via le chemin de production. Le vérificateur d’APK auditera le ZIP inclus et vérifiera qu’aucune deuxième bibliothèque Beauté n’est embarquée à l’extérieur.

**État avant la prochaine exécution GitHub Actions:** les modifications d’intégration doivent être compilées et exécutées dans CI; l’APK précédente du commit `3ece4cf` ne correspond pas à cette intégration et ne doit pas être présentée comme l’APK livrée depuis ce nouveau paquet. Le test physique n’est pas un prérequis; les limites Android automatisées seront rapportées séparément.
