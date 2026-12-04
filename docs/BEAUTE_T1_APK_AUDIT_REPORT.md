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
- Comparaison exacte des fichiers scellés présents dans `assets/music` : aucun doublon d’octets parmi les 20 fichiers vault. Les MP3 sources Beauty ne sont pas présents en clair dans le checkout; le job CI télécharge les sources FMA en mémoire temporaire, vérifie leurs SHA-256, puis scelle les octets originaux. Les quatre fenêtres déclarées sont de 30 s; aucune dérivation audio n’a été faite. Pour établir la durée des originaux, `tools/prepare_beauty_t1_music.py` a été étendu à mesurer chaque durée avec `ffprobe`, vérifier que départ + 30 s ne dépasse pas la source et publier taille/hash/départ/fenêtre/queue inutilisée comme notice CI. Les valeurs de cette mesure CI sont encore en attente.

## Vérifications et limites de preuve

- Réussi localement : génération déterministe du package, contrôles intégrés de source/hash dans le générateur, compilation syntaxique Python (`py_compile`), inspection du ZIP régénéré (24 entrées, aucun MP4 de référence, quatre entrées metadata-only).
- **Pas encore démontré à ce stade :** résultats des tests Gradle/JDK 17 sur GitHub Actions, compilation release, signature, taille/hash de l’APK optimisée, résultat du vérificateur sur l’APK réelle, et artifact/lien `release-apk-transfer`. Le gain APK ne sera annoncé qu’après réception et inspection de cet artefact CI.
- L’APK de référence fondatrice (134 134 221 octets) n’est pas dans le workspace; comparaison APK avant/après non calculable à partir des seuls ZIP locaux.
- Pas de build Gradle local et pas de validation physique sur appareil dans Arena.

## Livraison CI

Une première exécution sur le commit `d9cec294db78118c83a2ab4e44a3e7699a8a7610` (branche `arena/dd66abee-vitrine-video`, run [47342839634](https://github.com/j9028379-hue/vitrine-video/actions/runs/47342839634)) a validé le job de préparation musicale, l’ensemble T2/T5, les 174 tests JVM (0 échec), `assembleDebug`/`assembleRelease`, l’audit de l’APK Beauté/T1/T3, et la génération de l’artefact transférable.

- APK Release CI : **95 640 013 octets**, SHA-256 `7ccc59a8edaecf9689aac5687b46904e677c5f3dfefa2a4007e6ed507c0e47ae`.
- Comparée à la taille de référence fournie (134 134 221 octets), la différence est de −38 494 208 octets (−28,70 %). C’est une comparaison avec le chiffre de référence fourni, pas avec un APK de référence reconstruit dans le même run.
- `apksigner verify --verbose` a réussi. La release correspond à `VitrineVideo-release-ci-signed.apk`, signée par une clé temporaire CI de vérification uniquement; ce n’est **pas** une signature de production / Play Store.
- `tools/verify_beauty_t1_apk.py` a réussi dans le job d’audit, sur l’APK release réelle de ce run. Le run a par ailleurs confirmé les trois templates/spécialités et le contrat runtime par ses vérifications configurées.
- Artefact direct **`release-apk-transfer`** : [télécharger depuis le run 47342839634](https://github.com/j9028379-hue/vitrine-video/actions/runs/47342839634/artifacts/15845028430). Le téléchargement de l’archive Azure depuis ce sandbox a retourné EOF à deux reprises; l’artefact GitHub existe, son job d’assemblage/chargement a réussi, mais les octets n’ont pas pu être téléchargés localement pour refaire le SHA indépendamment.
- Le run global est **rouge uniquement sur le job Android emulator/instrumentation**, qui a expiré/échoué après 17 min 12 s. Les jobs JVM, build, signature, audits d’APK et transfert sont verts; l’émulateur n’a pas bloqué la livraison CI. Les rendus synthétiques T3/T4 et les audits T1/T2/T5 ont aussi réussi.
- Une exécution CI de suivi est en attente après ajout de la mesure `ffprobe` des durées FMA et de la validation de leurs fenêtres utilisées; les résultats source par source et le run d’audit correspondant seront inscrits dès disponibilité.
- Validation physique du fondateur : en attente; les trois intégrations suivantes ne sont pas commencées.
