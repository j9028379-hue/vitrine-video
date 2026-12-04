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
- Comparaison exacte des fichiers scellés présents dans `assets/music` : aucun doublon d’octets parmi les 20 fichiers vault. Les MP3 sources Beauty ne sont pas présents en clair dans le checkout; leurs quatre adaptations restent chacune à 30 s dans le contrat. La durée totale des enregistrements MP3 originaux n’a donc pas été mesurée ici; aucune dérivation audio n’a été faite.

## Vérifications et limites de preuve

- Réussi localement : génération déterministe du package, contrôles intégrés de source/hash dans le générateur, compilation syntaxique Python (`py_compile`), inspection du ZIP régénéré (24 entrées, aucun MP4 de référence, quatre entrées metadata-only).
- **Pas encore démontré à ce stade :** résultats des tests Gradle/JDK 17 sur GitHub Actions, compilation release, signature, taille/hash de l’APK optimisée, résultat du vérificateur sur l’APK réelle, et artifact/lien `release-apk-transfer`. Le gain APK ne sera annoncé qu’après réception et inspection de cet artefact CI.
- L’APK de référence fondatrice (134 134 221 octets) n’est pas dans le workspace; comparaison APK avant/après non calculable à partir des seuls ZIP locaux.
- Pas de build Gradle local et pas de validation physique sur appareil dans Arena.

## Livraison CI (à compléter après le run)

- Commit / branche : en attente de commit et de push.
- GitHub Actions : en attente.
- Résultat JVM / assemble Release / vérificateur APK : en attente.
- APK livrée, taille, SHA-256 et statut de signature : en attente.
- Lien d’artefact `release-apk-transfer` : en attente.
- Validation physique du fondateur : en attente; les trois intégrations suivantes ne sont pas commencées.
