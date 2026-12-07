# Comparaison technique des deux APK Release

## Conclusion

Pour le contenu actuellement attendu avec **BEAUTE-T2**, le candidat pertinent est l’APK CI de **79 596 092 octets**, SHA-256 `df95e8488aa55864e36e5ab680606a8be5880fdba5776dd3e4884a2c04b62f30`, produit au commit `aebdf5bf62f4e1d6dfbb719be75ea22cd4d479be` (run CI `47582492234`). L’audit CI de cet APK vérifie BEAUTE-T2 et ses quatre musiques scellées.

**Ce candidat n’est pas une livraison de production signée par une clé pérenne** : le workflow le signe avec une clé CI temporaire. De plus, le run CI global est rouge à cause du rendu Android BEAUTE-T1 (`EXPORT_7002`, Muxer). L’APK publié de 125 564 647 octets est plus ancien et ne contient pas les ressources BEAUTE-T2 dans l’inventaire de ressources du commit source revendiqué. Il ne répond donc pas à l’attente BEAUTE-T2, malgré son titre de release.

## Identité, source et empreintes

| Élément | APK publié `VitrineVideo-release-ci-signed.apk` | APK du transfert CI `VitrineVideo-release-ci-signed.apk` |
|---|---|---|
| Taille APK | 125 564 647 octets (125,56 MB / 119,75 MiB) | 79 596 092 octets (79,60 MB / 75,91 MiB) |
| SHA-256 | `40e9d70fe80ea74be1bbb99c30cb15479ff5e4f0382ee5bb4d78f99b7fcf9381` (métadonnées de release) | `df95e8488aa55864e36e5ab680606a8be5880fdba5776dd3e4884a2c04b62f30` (annotation SHA-256 de la CI) |
| Source revendiquée | Release `t2-single-apk`; description de release : validation au commit `32748872a66ccb4a474a1f3e215754ecf554921c` | Run `47582492234`, branche `arena/dd66abee-vitrine-video`, commit `aebdf5bf62f4e1d6dfbb719be75ea22cd4d479be` |
| Identité/version de build | `com.vitrinevideo.app`, versionCode `1`, versionName `1.0.0`, minSdk `23`, targetSdk `35`, compileSdk `35` | Identiques |

Les fichiers Gradle de l’application et du moteur sont identiques octet pour octet entre les deux commits examinés. Cela n’indique pas de changement de dépendances Gradle susceptible d’expliquer l’écart.

**Réserve de provenance du premier APK :** le tag de release `t2-single-apk` pointe sur `145e85f1bc25e52d2601c4f0f5bd23f12618ca8f`, tandis que le texte de release revendique le commit `3274887…`. Le run de build `45599908526` sur `3274887…` a produit un APK dont le SHA-256 annoté est `09db66c55691c53c53f78d749055f48931624cf8209fc0b071d7282c448e6115`, différent du SHA-256 de l’asset publié. Le fichier publié n’est donc pas démontré comme étant byte-identique à cet artefact de build; il peut notamment s’agir d’un autre passage de signature, mais les éléments disponibles ne permettent pas de le certifier.

## Signature

- Les deux workflows utilisent une signature **CI temporaire**, pas une signature de distribution Play Store : le keystore de vérification est généré pendant le job, avec le sujet `CN=Vitrine CI verification only`, une validité d’un jour, puis supprimé. Le job exécute `apksigner verify --verbose`.
- Pour l’APK CI actuel, l’étape « APK integrity, signature and SHA-256 » a réussi au run `47582492234`; la vérification de signature est donc attestée par ce run.
- Pour l’asset de release publié, le workflow historique utilisait le même mécanisme de signature temporaire, mais son SHA diffère de l’APK annoté dans le run de build cité ci-dessus.
- **Les empreintes de certificat (cert SHA-256) des deux fichiers ne sont pas consignées dans les annotations disponibles.** Les binaires n’ont pas pu être extraits dans cet environnement, car les téléchargements GitHub redirigent vers un stockage externe inaccessible ici. Je ne présente donc pas de comparaison de certificats comme si elle avait été mesurée. Les deux noms suggèrent une signature CI, mais ils ne prouvent pas que les certificats sont identiques; ne pas supposer que l’un peut mettre à jour l’autre.

## Ressources et BEAUTE-T2

### APK CI actuel — audit positif

Le job « Audit release APK for packaged templates and excluded demo assets » a réussi au run `47582492234`. L’auditeur BEAUTE-T2 (`tools/verify_beauty_t2_apk.py`) contrôle notamment :

- la présence de `assets/packages/BEAUTE-T2-2.0.4-rc.1.zip`;
- l’identité/version du paquet, l’inventaire du manifeste et les SHA-256 de ses fichiers;
- le plan source officiel épinglé, avec **18 segments, 23 couches et 7 impacts**;
- la route applicative `BEAUTE-COIFFEUR-T2` dans le DEX;
- la bibliothèque musicale T2 et les quatre pistes approuvées, avec vérification HMAC, déchiffrement et SHA-256 du média :
  - `fma-279239` — `01.m4a.vault` — SHA-256 clair `e6c9f21e2d9dd3b66156197eb491f6a3767e7597f0f49abc38e3662827865c0e`;
  - `fma-277070` — `02.m4a.vault` — SHA-256 clair `6a05fe7670a0f8c32c3aa07e6ea00a13198a1bdeffbfbdbbfc8925a3d6b09fe9`;
  - `fma-228953` — `03.m4a.vault` — SHA-256 clair `592680399f40d785ea70649838612ea4343b6cd24c1dc14ed2051d943a9a7f25`;
  - `fma-224058` — `04.m4a.vault` — SHA-256 clair `92b80ae9456c2d7793abbdf383e584166c9ebaf207c8830fc45c752e617bcdac`.

Le run a également produit une preuve Android T2 de rendu/décodage; le job Android global reste néanmoins en échec sur BEAUTE-T1, pas sur BEAUTE-T2.

### APK de la release publiée

L’inventaire des ressources versionnées sous `vitrine-video-app/src/main/assets` au commit source revendiqué `3274887…` ne contient ni le paquet `BEAUTE-T2-2.0.4-rc.1.zip`, ni `music/BEAUTE-T2/2.0.4-rc.1/`. L’audit T2 de la CI actuelle n’existait pas encore à ce commit. En conséquence, la release publiée ne peut pas être considérée comme contenant le paquet T2 et son pool de quatre musiques.

## Écart de taille : éléments mesurés

Écart entre les fichiers APK : **45 968 555 octets** (45,97 MB / 43,84 MiB); l’APK publié est 57,75 % plus gros que l’APK CI.

Inventaire des ressources sources de l’application (taille brute des fichiers suivis par Git, pas taille des APK) :

| Catégorie | Commit release `3274887…` | Commit CI `aebdf5…` | Variation |
|---|---:|---:|---:|
| Paquets (`assets/packages`) | 85 181 615 | 15 522 872 | −69 658 743 |
| Musiques (`assets/music`) | 20 331 965 | 34 429 843 | +14 097 878 |
| Maquette et médias (`assets/mockup`) | 14 314 785 | 23 824 000 | +9 509 215 |
| **Total des assets** | **119 828 365** | **73 776 715** | **−46 051 650** |

Les principaux retraits de volume dans les **paquets source** sont :

- `COMMERCE-T2-1.0.0.zip` : 61 431 010 → 64 342 octets (**−61 366 668**);
- `COMMERCE-T3-1.0.0.zip` : 15 221 430 → 2 768 692 (**−12 452 738**);
- `COMMERCE-T4-1.0.0.zip` : 5 831 911 → 2 468 176 (**−3 363 735**).

Ces diminutions sont en partie compensées par des ressources présentes dans le build plus récent, dont BEAUTE-T1, RESTAURATION-T2, les quatre vaults musicaux BEAUTE-T2 (3 018 427 octets chiffrés), d’autres bibliothèques musicales et les ressources d’illustration/guide Beauty. La baisse nette des assets sources (46 051 650 octets) est proche de la baisse réelle des APK (45 968 555 octets), avec un écart résiduel de 83 095 octets. C’est une explication forte de l’écart, mais pas une décomposition exacte des entrées compressées/signées de chaque APK.

Aucune ressource n’a été supprimée ou modifiée pour cet audit, aucune compilation n’a été lancée et aucun gabarit validé n’a été changé. L’écart vient des différences déjà présentes entre les inventaires de ressources des deux commits. Sans extraction des deux binaires, je ne peux pas attribuer les 83 095 octets résiduels à des entrées APK précises ni fournir la liste exacte des bibliothèques natives dans chaque fichier.

## Quel fichier utiliser et liens

- **Pour la couverture BEAUTE-T2 actuelle (candidat de contenu) :** APK de 79 596 092 octets, SHA-256 `df95e8488aa55864e36e5ab680606a8be5880fdba5776dd3e4884a2c04b62f30`, dans l’artefact `release-apk-transfer` du run `47582492234`. L’artefact est une archive ZIP qui contient l’APK ainsi que ses fichiers de provenance/audit.
  - [Télécharger l’artefact ZIP](https://api.github.com/repos/j9028379-hue/vitrine-video/actions/artifacts/15959182120/zip)
  - [Ouvrir l’artefact dans GitHub Actions](https://github.com/j9028379-hue/vitrine-video/actions/runs/47582492234/artifacts/15959182120)
  - [Ouvrir l’artefact d’audit APK](https://github.com/j9028379-hue/vitrine-video/actions/runs/47582492234/artifacts/15959126567)
- **Ancienne release publiée, non adaptée à BEAUTE-T2 :** [télécharger l’APK de 125 564 647 octets](https://github.com/j9028379-hue/vitrine-video/releases/download/t2-single-apk/VitrineVideo-release-ci-signed.apk), SHA-256 `40e9d70fe80ea74be1bbb99c30cb15479ff5e4f0382ee5bb4d78f99b7fcf9381`.

**Décision :** si « complète » signifie que BEAUTE-T2 et ses quatre musiques sont intégrés, seul l’APK CI de 79,6 MB correspond aux éléments validés. Ce n’est cependant pas une Release production prête à diffuser : signature temporaire CI, certificat non pérenne et échec global du test Android sur BEAUTE-T1. L’artefact prouve le build et l’audit, mais ne doit pas être présenté comme un APK signé production.
