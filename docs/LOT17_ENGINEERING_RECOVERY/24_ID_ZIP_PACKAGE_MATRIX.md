# 24 — Matrice des 19 identifiants applicatifs et des 11 ZIP physiques

> Checkout courant `7f8710aaacc785c276b3d6709f16c94b1acdb647` · audit statique au 2026-11-25. Les IDs viennent de `TemplateCatalogue.SUPPORTED_IDS`; les résolutions d’archives viennent de `TemplatePackageRepository.supported`. Le comptage **19 IDs / 11 ZIP** est donc volontairement non bijectif.
**Niveaux de preuve obligatoires pour ce livrable:**

- `CURRENT_SOURCE_PROOF` — le code, l’asset, le registre ou le hash nommé est présent dans le checkout courant.
- `CONTRACT_ONLY` — la valeur est déclarée par un contrat, manifeste, bridge ou test; aucune exécution n’est déduite.
- `ANDROID_DEVICE_UNPROVEN` — le parcours WebView, CameraX, rendu, stockage ou callback Android n’a pas été exécuté sur appareil/émulateur dans cette passe.
- `PRODUCTION_UNPROVEN` — aucun paiement réel, entitlement serveur, déploiement ou livraison externe n’est prouvé.

## Comptage

| Objet | Nombre | Contrôle |
|---|---:|---|
| IDs applicatifs supportés | **19** | `TemplateCatalogue.SUPPORTED_IDS` |
| Archives ZIP sous `src/main/assets/packages` | **11** | fichiers physiques présents et hashés |
| Profils audio package | **11** | un profil/identité déclaré par archive, avec réutilisations explicites |
| Coffres audio hors ZIP | **24** | 6 namespaces × 4 `.mp3.vault` dans `assets/music` |
| Pistes du catalogue global | **30** | `global-catalog.json`; 31 versions audio déclarées dans le contrat catalogue |

## 19 IDs → archive effective

| # | ID applicatif | Secteur | Format UI | ZIP physique résolu | `template_id` interne du ZIP | Version | Relation | Nom métier | Niveaux de preuve |
|---:|---|---|---|---|---|---|---|---|---|
| 1 | COMMERCE-T1 | Commerce | t1 | COMMERCE-T1-2.0.0.zip | COMMERCE-T1 | 2.0.0 | direct | Présentation de mon commerce | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 2 | COMMERCE-T2 | Commerce | t2 | COMMERCE-T2-1.0.0.zip | COMMERCE-T2 | 1.0.0 | direct | Nouvel arrivage | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 3 | COMMERCE-T3 | Commerce | t3 | COMMERCE-T3-1.0.0.zip | COMMERCE-T3 | 1.0.0 | direct | Démonstration | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 4 | COMMERCE-T4 | Commerce | t4 | COMMERCE-T4-1.0.0.zip | COMMERCE-T4 | 1.0.0 | direct | Promotion | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 5 | RESTAURATION-T1 | Restauration | r1 | RESTAURATION-T1-1.0.0.zip | RESTAURATION-T1 | 1.0.0 | direct | Plat du jour | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 6 | RESTAURATION-T2 | Restauration | r2 | RESTAURATION-T2-1.0.0.zip | RESTAURATION-T2 | 1.0.0 | direct | Avant / Après | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 7 | RESTAURATION-T3 | Restauration | r3 | RESTAURATION-T3-1.0.0.zip | RESTAURATION-T3 | 1.0.0 | direct | Coulisses de préparation | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 8 | RESTAURATION-T5 | Restauration | r4 | RESTAURATION-T5-1.0.0.zip | RESTAURATION-T5 | 1.0.0 | direct; alias UI r4 | Formule, combo et offre | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 9 | BEAUTE-T1-ADAPTE | Beauté | b1 générique | BEAUTE-T1-ADAPTE-1.0.0.zip | BEAUTE-T1-ADAPTE | 1.0.0 | ID package + 3 alias spécialité | Ma vidéo beauté | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 10 | BEAUTE-T2 | Beauté | b2 générique | BEAUTE-T2-3.0.0.zip | BEAUTE-T2 | 3.0.0 | ID package + 3 alias spécialité | Ma vidéo beauté | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 11 | BEAUTE-COIFFEUR-T1 | Beauté / coiffeur | b1 | BEAUTE-T1-ADAPTE-1.0.0.zip | BEAUTE-T1-ADAPTE | 1.0.0 | alias | Ma vidéo beauté | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 12 | BEAUTE-COIFFEUR-T2 | Beauté / coiffeur | b2 | BEAUTE-T2-3.0.0.zip | BEAUTE-T2 | 3.0.0 | alias | Ma vidéo beauté | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 13 | BEAUTE-COIFFEUR-T4 | Beauté / coiffeur | b4 | BEAUTE-T4-ADAPTE-1.0.0.zip | BEAUTE-T4-ADAPTE | 1.0.0 | alias | Ma boutique & mon service | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 14 | BEAUTE-COIFFEUSE-T1 | Beauté / coiffeuse | b1 | BEAUTE-T1-ADAPTE-1.0.0.zip | BEAUTE-T1-ADAPTE | 1.0.0 | alias | Ma vidéo beauté | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 15 | BEAUTE-COIFFEUSE-T2 | Beauté / coiffeuse | b2 | BEAUTE-T2-3.0.0.zip | BEAUTE-T2 | 3.0.0 | alias | Ma vidéo beauté | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 16 | BEAUTE-COIFFEUSE-T4 | Beauté / coiffeuse | b4 | BEAUTE-T4-ADAPTE-1.0.0.zip | BEAUTE-T4-ADAPTE | 1.0.0 | alias | Ma boutique & mon service | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 17 | BEAUTE-ESTHETICIENNE-T1 | Beauté / esthéticienne | b1 | BEAUTE-T1-ADAPTE-1.0.0.zip | BEAUTE-T1-ADAPTE | 1.0.0 | alias | Ma vidéo beauté | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 18 | BEAUTE-ESTHETICIENNE-T2 | Beauté / esthéticienne | b2 | BEAUTE-T2-3.0.0.zip | BEAUTE-T2 | 3.0.0 | alias | Ma vidéo beauté | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 19 | BEAUTE-ESTHETICIENNE-T4 | Beauté / esthéticienne | b4 | BEAUTE-T4-ADAPTE-1.0.0.zip | BEAUTE-T4-ADAPTE | 1.0.0 | alias | Ma boutique & mon service | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |

### Lecture des alias

- Les quatre IDs `BEAUTE-*T1` (le package `BEAUTE-T1-ADAPTE` et les trois spécialités) partagent `BEAUTE-T1-ADAPTE-1.0.0.zip`.
- Les quatre IDs `BEAUTE-*T2` partagent `BEAUTE-T2-3.0.0.zip`.
- Les trois IDs `BEAUTE-*T4` partagent `BEAUTE-T4-ADAPTE-1.0.0.zip`; le nom interne `BEAUTE-T4-ADAPTE` n’est pas un 20e ID de `SUPPORTED_IDS`.
- `RESTAURATION-T5` est exposé comme `r4` par le bridge; il n’existe pas de `RESTAURATION-T4` applicatif ou ZIP.

## 11 ZIP physiques: hash et contrat

| # | `template_id` | Archive | Octets | SHA-256 | Membres ZIP / membres déclarés | Contrat effectif → parser | Formulaire / champs requis (optionnels) | Guide effectif / forme | Sortie déclarée | Capture / guide | Profil audio | Médias ZIP / polices | Niveaux de preuve |
|---:|---|---|---:|---|---:|---|---|---|---|---|---|---|---|
| 1 | `COMMERCE-T1` | `COMMERCE-T1-2.0.0.zip` | 2696573 | `e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24` | 24 / 23 | `templates/commerce/commerce-t1/montage/contrat-candidat.json`<br>`ContratCandidatParser` | req: nom, produit, prix, accroche, quartier, whatsapp<br>opt: —<br>schema: nom, produit, prix, accroche, quartier, whatsapp | `templates/commerce/commerce-t1/capture-guide/guide.json`<br>4 scènes; états Guide<br>Enregistrement<br>Vérification | 6 / 8 / 7 / 9 s | 8 / 10 / 9 / 11 s | `afrobeat_amapiano_commerce` | 4 MP3<br>fonts: DejaVuSans.ttf, DMSerifDisplay-Regular.ttf, GreatVibes-Regular.ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 2 | `COMMERCE-T2` | `COMMERCE-T2-1.0.0.zip` | 64342 | `2701b6de07e9446a65cc2b9f928401b12b756147d64ee20f4bdc5411162d4b0e` | 54 / 53 | `reverse-engineering/effets.json`<br>`EvidenceMontageContractParser` | req: nom, produit, prix, accroche, quartier, whatsapp<br>opt: — | `capture-guide/ecrans.json`<br>ecrans (12 états) | 6 / 8 / 7 / 9 s | 6.0 / 8.0 / 7.0 / 9.0 s | `afrobeat_arrivage_commerce` | 0 MP3<br>fonts: — | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 3 | `COMMERCE-T3` | `COMMERCE-T3-1.0.0.zip` | 2768692 | `8c60f4a4dc3dea3582bafd62a802f0ce242c6c8474adbb9ffc819ce42aaf6871` | 79 / 78 | `montage/partition.json`<br>`PartitionV1Parser` | req: nom, produit, demonstration, quartier, whatsapp<br>opt: prix | `capture-guide/ecrans.json`<br>ecrans (12 états) | 6 / 8 / 7 / 9 s | 6.0 / 8.0 / 7.0 / 9.0 s | `afrobeat_demo_commerce` | 4 MP3<br>fonts: DMSerifText-Regular.ttf, Montserrat.ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 4 | `COMMERCE-T4` | `COMMERCE-T4-1.0.0.zip` | 2468176 | `7cb0971386d9797e988e8a227ed7fc7447e1ab584852ea41f7f4893b68c88f98` | 49 / 48 | `montage/partition.json`<br>`PartitionV1Parser` | req: commerce, produit, habituel, promo, localisation, whatsapp<br>opt: fin | `capture-guide/ecrans.json`<br>liste (12 états) | 6 / 8 / 7 / 9 s | 6.0 / 8.0 / 7.0 / 9.0 s | `promo_afrobeats` | 3 MP3<br>fonts: Montserrat.ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 5 | `RESTAURATION-T1` | `RESTAURATION-T1-1.0.0.zip` | 490351 | `ce24c214d3a2e3f95030c80b003ed8b14bed9634d1b6532f161b15f71259ca76` | 22 / 21 | `templates/restauration/restauration-t1/montage/contrat-candidat.json`<br>`ContratCandidatParser` | req: nom, produit, prix, whatsapp, quartier<br>opt: accroche<br>schema: nom, produit, prix, whatsapp, quartier | `templates/restauration/restauration-t1/capture-guide/ecrans.json`<br>ecrans (12 états) | 6 / 8 / 7 / 9 s | 6.0 / 8.0 / 7.0 / 9.0 s | `restaurants_maquis_T1_afrobeat_amapiano_v1_0_0` | 0 MP3<br>fonts: DMSerifDisplay-Regular.ttf, Montserrat-Variable.ttf, PlusJakartaSans-Variable.ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 6 | `RESTAURATION-T2` | `RESTAURATION-T2-1.0.0.zip` | 1948598 | `15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c` | 41 / 40 | `templates/restauration/restauration-t2/montage/contrat-candidat.json`<br>`ContratCandidatParser` | req: nom, produit, prix, whatsapp, quartier<br>opt: accroche<br>schema: nom, produit, prix, whatsapp, quartier | `templates/restauration/restauration-t2/capture-guide/ecrans.json`<br>ecrans (12 états) | 6 / 8 / 7 / 9 s | 6 / 8 / 7 / 9 s | `afrobeat_restaurants_maquis` | 0 MP3<br>fonts: DejaVuSans-Bold.ttf, DejaVuSans.ttf, PinyonScript-Regular.ttf, PlayfairDisplay[wght].ttf, DejaVuSans-Bold.ttf, DejaVuSans.ttf, PinyonScript-Regular.ttf, PlayfairDisplay[wght].ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 7 | `RESTAURATION-T3` | `RESTAURATION-T3-1.0.0.zip` | 472737 | `b4a257a8888324faa0540610bae8ce04fdbb398cde6e6bee5c46b50689b8fd99` | 32 / 31 | `templates/restauration/restauration-t3/montage/contrat-candidat.json`<br>`ContratCandidatParser` | req: nom, produit, prix, whatsapp, quartier<br>opt: accroche<br>schema: nom, produit, prix, whatsapp, quartier | `templates/restauration/restauration-t3/capture-guide/ecrans.json`<br>ecrans (12 états) | 6 / 8 / 7 / 9 s | 6.0 / 8.0 / 7.0 / 9.0 s | `restauration_T3_afrobeat_music_v1_0_0` | 0 MP3<br>fonts: DMSerifDisplay-Regular.ttf, Montserrat-Variable.ttf, PlusJakartaSans-Variable.ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 8 | `RESTAURATION-T5` | `RESTAURATION-T5-1.0.0.zip` | 329868 | `6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a` | 33 / 32 | `templates/restauration/restauration-t5/montage/contrat-candidat.json`<br>`ContratCandidatParser` | req: nom, offre, contenu, prix, whatsapp, quartier<br>opt: —<br>schema: nom, offre, contenu, prix, whatsapp, quartier | `templates/restauration/restauration-t5/capture-guide/ecrans.json`<br>ecrans (12 états) | 6 / 8 / 7 / 9 s | 6.0 / 8.0 / 7.0 / 9.0 s | `restauration_T5_afrobeat_music_v1_0_0` | 0 MP3<br>fonts: PlayfairDisplay[wght].ttf, PlayfairDisplay[wght].ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 9 | `BEAUTE-T1-ADAPTE` | `BEAUTE-T1-ADAPTE-1.0.0.zip` | 210629 | `79bdaed0b2e39629f7d6444343080f59fe5e1a97a46d49b50682bbc31895a427` | 21 / 20 | `montage/partition.json`<br>`EvidenceMontageContractParser` | req: salon, service<br>opt: ville, contact, prix<br>schema: salon, service | `capture-guide/ecrans.json`<br>liste (12 états) | 6 / 8 / 7 / 9 s | 6 / 7 / 7 / 7 s | `beauty_t1_commerce_t2_cycle_v1` | 0 MP3<br>fonts: DMSerifDisplay-Regular.ttf, PinyonScript-Regular.ttf, PlusJakartaSans-Variable.ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 10 | `BEAUTE-T2` | `BEAUTE-T2-3.0.0.zip` | 468874 | `05f38258ea5c483cc1be9e9ec671056ccb42ac2576ef069f1fbc945772ea557c` | 33 / 32 | `templates/beauty/beaute-t2/montage/contrat-candidat.json`<br>`ContratCandidatParser` | req: salon, ville, contact<br>opt: prix<br>schema: salon, ville, contact | `templates/beauty/beaute-t2/capture-guide/ecrans.json`<br>ecrans (12 états) | 6 / 8 / 7 / 9 s | 6.0 / 8.0 / 7.0 / 9.0 s | `beaute_T2_t3_afrobeat_v1_0_0` | 0 MP3<br>fonts: DMSerifDisplay-Regular.ttf, Montserrat-Variable.ttf, PlusJakartaSans-Variable.ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 11 | `BEAUTE-T4-ADAPTE` | `BEAUTE-T4-ADAPTE-1.0.0.zip` | 432895 | `620c0cd0b88907335ff8bfec744861ea7d4e9018f1c752ec91af24465ff1c030` | 15 / 14 | `templates/beauty/beaute-t4/montage/contrat-candidat.json`<br>`ContratCandidatParser` | req: salon, ville, contact<br>opt: prix<br>schema: salon, ville, contact | `templates/beauty/beaute-t4/capture-guide/ecrans.json`<br>ecrans (12 états) | 5 / 12 / 7 / 6 s | 5 / 12 / 7 / 6 s | `beaute_t4_t1_music_cycle_v1` | 0 MP3<br>fonts: DMSerifDisplay-Regular.ttf, Montserrat-Variable.ttf, PlusJakartaSans-Variable.ttf | `CURRENT_SOURCE_PROOF`<br>`CURRENT_HASH_RECOMPUTED`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |

## Notes de compatibilité

- Les contrats ne sont pas un seul schéma JSON: **niveau `CONTRACT_ONLY`;** le choix du parser reste une preuve de source actuelle, pas une preuve d’import ou de rendu Android. `TemplatePackageLoader` résout les chemins depuis le contrat, puis `UniversalJsonInterpreter` choisit le parseur par forme (`ContratCandidatParser`, `PartitionV1Parser`, `EvidenceMontageContractParser`; `EngineeringSpecParser` reste disponible).
- La matrice sépare le formulaire effectivement chargé du schéma JSON éventuellement présent. Les champs `obligatoire`/`required` sont ceux que `TemplateFormParser` et `TemplateJobAssembler` utilisent; aucune réponse métier n’est inventée.
- Pour `COMMERCE-T1`, le guide chargé est `capture-guide/guide.json` (quatre scènes, source 8/10/9/11 s et sortie 6/8/7/9 s); `flux.json` décrit les 12 états mais n’est pas le chemin guide choisi par le loader.
- Les octets/hash sont des preuves statiques recomputées (**`CURRENT_SOURCE_PROOF` + `CURRENT_HASH_RECOMPUTED`**). Aucun ZIP n’a été importé par l’APK sur appareil dans cette passe (**`ANDROID_DEVICE_UNPROVEN`**).

### Alerte de provenance du dossier historique

`02_PACKAGE_INVENTORY.json` contient encore dans son objet `checkout` un HEAD historique (`6da325f...`). Cette ligne n’est pas utilisée pour qualifier le checkout courant: le présent document prend explicitement `7f8710aaacc785c276b3d6709f16c94b1acdb647` comme référence et recalcule les hashes depuis les ZIP actuels (**`CURRENT_HASH_RECOMPUTED`**); l’import APK reste **`ANDROID_DEVICE_UNPROVEN`**.
