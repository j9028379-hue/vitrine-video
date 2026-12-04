# Rapport d’audit et d’allègement APK — Beauté T1

**Branche de travail :** `arena/dd66abee-vitrine-video`  
**Périmètre :** retrait du package runtime des MP4 FMA explicitement `reference_only_no_stream`; conservation des sources maîtres et de leur provenance. Les autres templates, le moteur de rendu et le mixage n’ont pas été modifiés fonctionnellement.

## Résultat mesuré — package embarqué

| Mesure | Avant (base de branche) | Après régénération locale | Écart |
|---|---:|---:|---:|
| `BEAUTE-T1-1.0.1.zip` | 38 709 431 octets | 216 988 octets | −38 492 443 octets (−99,44 %) |
| Entrées du ZIP, catalogue inclus | 28 | 24 | −4 fichiers média |
| MP4 de référence dans le package | 4 | 0 | −38 565 093 octets sources exclus |

Le ZIP obtenu a le SHA-256 `38333a00c3f6591c25fc8a6ffbadf4f41130c69c1bce3fce50b4f6664fab53ca`. Les quatre sources MP4 complètes restent intactes dans `test-fixtures/beauty-t1-source/T1/media/afrobeat/`; leurs identifiants, auteurs, pages sources, licences CC BY 4.0, statut Content ID non vérifié, tailles, SHA-256 et statut `reference_only_no_stream` restent dans le catalogue de provenance du package. Le générateur relit et vérifie les sources contre les hashes d’ingénierie avant d’écrire le catalogue. Aucune piste musicale scellée ou ressource de guidage n’a été supprimée ou remplacée.

## Justification et changements

- L’examen des chemins runtime a trouvé les quatre MP4 uniquement dans le générateur de package, les assertions de tests et le vérificateur APK. Le contrat les décrit explicitement comme références sans lecture; le code de sélection/lecture musicale Android s’appuie sur la bibliothèque scellée séparée, non sur ces MP4.
- `tools/build_beauty_t1_package.py` n’embarque plus les fichiers MP4 et garde leurs preuves de provenance avec un chemin vers les originaux d’ingénierie.
- Le test de contrat vérifie maintenant le catalogue metadata-only, l’ordre des quatre références et l’absence de médias embarqués.
- `tools/verify_beauty_t1_apk.py` exige les métadonnées et hashes alignés, et échoue si un MP4 `audio/reference/` se retrouve dans le package.
- Plans, champs, scènes, raccords, format de rendu, audio capturé, sélection et rotation des quatre pistes n’ont pas été changés.

## Autres ressources inspectées

- `mockup/assets` : 48 MP3 de guidage (9 722 720 octets) et 91 images (13 592 744 octets), pour 23 315 464 octets au total. Les recherches de références HTML et le lecteur Android confirment que les médias de guidage utilisés sont chargés depuis ce dossier. Comparaison SHA-256 : aucun doublon exact parmi les 48 MP3; un doublon exact parmi les images, `r4-scene1-portrait.webp` et `r4-scene3-portrait.webp` (138 848 octets chacun, SHA-256 `e8e6f2b4cb01a5d07dc433467533317f8d87d78dd592297e5ea067da6f869225`). Ils ont des références de scènes séparées; ils sont conservés, sans mutualisation, en attente d’un contrôle visuel.
- Les 11 PNG de `beauty-ui` ont été ouverts/décodés et comparés à des conversions WebP lossless temporaires; les pixels reconstruits étaient identiques. Aucun remplacement n’a été retenu : les gains mesurés ne justifient pas une conversion additionnelle dans cette livraison. Trois vignettes `template-b1/b2/b4.png` ne ressortent pas dans la recherche de références du dépôt, mais n’ont pas été supprimées sans preuve supplémentaire.
- Les quatre MP3 FMA originaux ont été récupérés en CI, vérifiés par SHA-256 puis mesurés avec `ffprobe`; chacun dépasse largement la fenêtre de rendu de 30 s. Durées confirmées (SHA source intégral conservé dans le manifeste) : fma-279236 **75,760 s**, départ **0 s**, queue inutilisée **45,760 s**; fma-279237 **233,520 s**, départ **0 s**, queue **203,520 s**; fma-279239 **238,000 s**, départ **0 s**, queue **208,000 s**; fma-265362 **77,647075 s**, départ **9,837249 s**, fin utilisée **39,837249 s**, queue **37,809826 s**. Chaque fenêtre est disponible dans l’original et les départs restent ceux de la recette approuvée.
- Les assets `assets/music` locaux précédents ne comptaient aucun doublon d’octets parmi 20 vaults. Le job CI a maintenant été modifié pour ne sceller que des clips MP3 de 30 s dérivés des fenêtres approuvées : original contrôlé et mesuré; réencodage MP3 VBR q=0 au taux/canaux source; mesures LUFS/true peak séparées pour l’original et le clip; hash, taille, durée, départ d’origine, paramètres, fondus, niveaux et crédits conservés; départ d’accès à la ressource dérivée fixé à 0 s sans changer le départ original documenté. Les sources originales restent non modifiées et leur hash/licence/page sont conservés. **Cette nouvelle dérivation et le nouveau moteur de résolution de hash source-vers-clip attendent encore le résultat CI**; aucun gain audio/A PK supplémentaire n’est annoncé avant vérification de l’APK construite.

## Vérifications et limites de preuve

- Réussi localement : génération déterministe du package, contrôles intégrés de source/hash dans le générateur, compilation syntaxique Python (`py_compile`), inspection du ZIP régénéré (24 entrées, aucun MP4 de référence, quatre entrées metadata-only).
- **Pas encore démontré à ce stade :** résultats des tests Gradle/JDK 17 sur GitHub Actions, compilation release, signature, taille/hash de l’APK optimisée, résultat du vérificateur sur l’APK réelle, et artifact/lien `release-apk-transfer`. Le gain APK ne sera annoncé qu’après réception et inspection de cet artefact CI.
- L’APK de référence fondatrice (134 134 221 octets) n’est pas dans le workspace; comparaison APK avant/après non calculable à partir des seuls ZIP locaux.
- Pas de build Gradle local et pas de validation physique sur appareil dans Arena.

## Livraison CI

Une première exécution sur le commit `d9cec294db78118c83a2ab4e44a3e7699a8a7610` (branche `arena/dd66abee-vitrine-video`, run [47342839634](https://github.com/j9028379-hue/vitrine-video/actions/runs/47342839634)) a validé le job de préparation musicale, l’ensemble T2/T5, les 174 tests JVM (0 échec), `assembleDebug`/`assembleRelease`, l’audit de l’APK Beauté/T1/T3, et la génération de l’artefact transférable. Cette APK de 95 640 013 octets contient encore les morceaux sources complets scellés; elle ne reflète donc pas les clips de 30 s ajoutés ensuite.

- APK Release CI : **95 640 013 octets**, SHA-256 `7ccc59a8edaecf9689aac5687b46904e677c5f3dfefa2a4007e6ed507c0e47ae`.
- Comparée à la taille de référence fournie (134 134 221 octets), la différence est de −38 494 208 octets (−28,70 %). C’est une comparaison avec le chiffre de référence fourni, pas avec un APK de référence reconstruit dans le même run.
- `apksigner verify --verbose` a réussi. La release correspond à `VitrineVideo-release-ci-signed.apk`, signée par une clé temporaire CI de vérification uniquement; ce n’est **pas** une signature de production / Play Store.
- `tools/verify_beauty_t1_apk.py` a réussi dans le job d’audit, sur l’APK release réelle de ce run. Le run a par ailleurs confirmé les trois templates/spécialités et le contrat runtime par ses vérifications configurées.
- Artefact direct **`release-apk-transfer`** : [télécharger depuis le run 47342839634](https://github.com/j9028379-hue/vitrine-video/actions/runs/47342839634/artifacts/15845028430). Le téléchargement de l’archive Azure depuis ce sandbox a retourné EOF à deux reprises; l’artefact GitHub existe, son job d’assemblage/chargement a réussi, mais les octets n’ont pas pu être téléchargés localement pour refaire le SHA indépendamment.
- Le run global est **rouge uniquement sur le job Android emulator/instrumentation**, qui a expiré/échoué après 17 min 12 s. Les jobs JVM, build, signature, audits d’APK et transfert sont verts; l’émulateur n’a pas bloqué la livraison CI. Les rendus synthétiques T3/T4 et les audits T1/T2/T5 ont aussi réussi.
- Le run de suivi [47346540312](https://github.com/j9028379-hue/vitrine-video/actions/runs/47346540312) a confirmé les quatre durées source répertoriées ci-dessus et tous les 174 tests JVM; comme le précédent, seul son job émulateur a échoué. La dérivation des fenêtres approuvées en MP3 VBR q=0, le calcul des hash dérivés et la résolution moteur source-vers-ressource ont été ajoutés après cette exécution. **Une nouvelle CI complète est requise avant d’annoncer leur succès, le nouveau poids audio/APK ou de remplacer le lien de livraison ci-dessus.**
- Validation physique du fondateur : en attente; les trois intégrations suivantes ne sont pas commencées.
