# Diagnostic comparatif — Commerce T1, Restauration T1 et Beauté T1

État du diagnostic : **comparaison terminée; correction CTA vérifiée par la suite JVM; nouvelle APK Release construite, auditée et publiée dans GitHub Actions.** Le dépôt source Beauté T1 sous `test-fixtures/beauty-t1-source/T1/` et les ZIP de production n'ont pas été modifiés pendant cette analyse.

## Comparaison des contrats et des packages livrés

Les SHA-256 ci-dessous portent sur les ZIP présents dans le dépôt avant cette correction; les valeurs sont des mesures locales reproductibles, pas des signatures éditeur.

| Domaine / package | ZIP runtime / version | Taille ZIP | Taille décompressée / entrées | Contrat formulaire | Contrat vidéo constaté |
|---|---:|---:|---:|---|---|
| Commerce général T1 | `COMMERCE-T1` / 2.0.0 | 2 696 573 octets; SHA-256 `e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24` | 3 411 048 octets / 24 entrées | `nom`, `produit`, `prix`, `accroche`, `quartier`, `whatsapp`; le `schema-v2.json` marque les six obligatoires | 720×1280, 30 fps, 900 images; 4 scènes et 8 effets dans le contrat; profil audio et quatre pistes dans le ZIP |
| Restauration T1 | `RESTAURATION-T1` / 1.0.0 | 490 351 octets; SHA-256 `ce24c214d3a2e3f95030c80b003ed8b14bed9634d1b6532f161b15f71259ca76` | 1 340 039 octets / 22 entrées | `nom`, `produit`, `prix`, `whatsapp`, `quartier` obligatoires; `accroche` facultative | 720×1280, 30 fps, 30 s; 4 scènes; contrat et guide sous l'arborescence Restauration; aucune ressource rush vidéo n'est dans le ZIP runtime |
| Beauté T1 | `BEAUTE-T1` / 1.0.1 | 216 988 octets; SHA-256 `38333a00c3f6591c25fc8a6ffbadf4f41130c69c1bce3fce50b4f6664fab53ca` | 477 797 octets / 24 entrées | exactement cinq clés `salon`, `service`, `ville`, `contact`, `prix`; seuls `salon` et `service` obligatoires | 720×1280, 30 fps, 900 images / 30 s; quatre prises caméra S1–S4; P01–P12 et 11 raccords dans le plan source |

La source officielle Beauté T1 exprime un plan historique avec `template_id: T2`; l'adaptateur Android le vérifie sous cette identité source, exige le contrat de capture T1, puis produit le plan universel sous l'identité runtime canonique `BEAUTE-T1`. Il conserve le JSON source et refuse les capacités non prises en charge au lieu de substituer silencieusement un effet. Les quatre rushs MP4 de référence de la fixture (S1–S4) ne sont pas de la musique et ne sont pas inclus dans le ZIP Beauté runtime. Les assets de production des trois ZIP n'ont pas été touchés.

## Chemin technique comparé

- **Commerce T1** : le bridge/UI mappe les six réponses commerce au ZIP 2.0.0 et le contrat fournit les scènes, plans, effets, typographie et profil audio. Le package contient ses pistes déclarées; la validation passe par le chargeur de package et l'assembleur de job commun.
- **Restauration T1** : identité et package indépendants de Commerce, avec les cinq champs obligatoires propres à son contrat. Les tests vérifient le routage `r1 → RESTAURATION-T1`, les réponses exactes, la validation du package et l'assembleur universel.
- **Beauté T1** : les spécialités Coiffeur, Coiffeuse et Esthéticienne T1 routent toutes vers l'unique ZIP `BEAUTE-T1-1.0.1`; la sélection du format reste explicite. Le mapper convertit les champs de formulaire existants vers les cinq clés canoniques sans créer de réponse. `geste`, `detail` et `resultat` demeurent des étapes/plans, pas des questions. Le `TemplateJobAssembler`, le `RenderRequest`, le `VitrineRenderEngine` et la pipeline Media3 restent partagés : il n'y a pas de renderer Beauté séparé.

Les tests applicatifs couvrent séparément Commerce T1 (mapping, validation, isolation de session), Restauration T1 (routage et validation), et Beauté T1 (alias de spécialités, formulaire, contrat du package, S1–S4, P01–P12 et assemblage vers le job moteur). Les ZIP, manifests, JSON métiers, médias, catalogues et contrats Commerce/Restauration n'ont pas été modifiés dans ce correctif.

## CTA d'accueil : cause CSS établie et correction

Le parcours Android intercepte déjà le clic sur `#intro-next` en phase capture et demande explicitement la navigation vers `s-sector`. Le défaut observé dans le code était dans la géométrie de l'hôte français : la règle générique Android transforme `.home-start-group` en élément flex relatif; la surcharge française lui donnait `inset: 0` mais ne rétablissait pas `position: absolute`. Le bouton hôte, lui, est positionné absolument avec des dimensions en pourcentage. Son bloc de référence pouvait donc être réduit au petit élément flex au lieu de couvrir l'écran; le bouton transparent ne recouvrait plus correctement le CTA déjà peint dans l'image.

Le correctif français fixe le groupe hôte en absolu plein écran et conserve le bouton invisible au-dessus de l'image non modifiée. Le parcours anglais conserve son bouton HTML et l'hôte Android affiche maintenant le CTA blanc, texte et flèche orange. Le test de flux Beauté ajoute des assertions sur cette géométrie, les couleurs requises et le handler de navigation. Aucun logo, personnage, texte d'image ou cadrage de référence n'a été retouché.

## Rendu vers 76 %, session, cache et audio

Le progrès visible `76 %` est compatible avec la phase d'encodage Media3 : le moteur mappe le pourcentage Transformer avec `30 + (pct × 58 / 100)`. Cela situe l'étape générale, pas une frame ni la cause de l'exception. Aucun `erreur_detail.json`, cause Media3/codec, ou log d'export de l'appareil ayant échoué n'a été fourni dans l'espace de travail; **la cause du `Video frame processing error` reste donc indéterminée et cette correction ne prétend pas l'avoir réparée**.

La pipeline remonte l'`ExportException` au moteur, qui écrit `erreur_detail.json` avec code, classe de cause et chaîne de causes. L'activité affichait auparavant surtout le message utilisateur; elle consigne désormais également `errorCode`, `causeClass` et `causeChain` dans Logcat pour rendre une prochaine tentative diagnostiquable. Le `onRenderFailed()` persiste la session existante et conserve `creation_id`, prises S1–S4 et réponses. La rotation musicale ne commit qu'après rendu réussi, vérification post-rendu et finalisation.

Les packages extraits sont validés par manifest; pour les fichiers audio matérialisés, le moteur compare taille et SHA-256 et régénère un dérivé non conforme depuis le coffre authentifié. Le dépôt indique aussi un point d'attention : la copie initiale du coffre vers le répertoire privé ne remplace pas toute cible non vide, mais la matérialisation audio refait ensuite la validation cryptographique/hash avant usage. Aucun écart concret de cache sur le téléphone du fondateur n'est établi; rien ne justifie d'effacer ou de contourner le preflight.

La préparation du run CI de livraison (`47402110854`, commit `08fed91325709e44b9ebfad6766b4a58c3350531`) a réussi : les quatre origines ont été téléchargées et leurs SHA-256 ont correspondu aux pins. Les fenêtres dérivées sont de 30 s chacune; les hashes ci-dessous portent sur les dérivés avant scellement, et leurs tailles totalisent 3 941 198 octets.

| Piste approuvée | SHA-256 source vérifié | Début source | Dérivé 30 s (octets; SHA-256) |
|---|---|---:|---|
| fma-279236 | `b0996cc536147f63826b3f553b40d0d3b31a4153493314328aba91f6a3192b73` | 0 s | 995 468; `c178123f082aacebb693821e9f78a912d737bb343edabdbc783ff2ed26399434` |
| fma-279237 | `266685af0cb09f076f1b5815b640e61db3426796df113e90122e5097021589f1` | 0 s | 979 916; `fdf09f6d433641228f2d3a96d757296bdedc2dc7bc84f1e05d57c34c0d255a4b` |
| fma-279239 | `e4b9a4b972f48a1060624bee6bf7e63e09fb718c7dcc76001b81dd28e3a4eff4` | 0 s | 1 069 772; `31b7f62ec3ae82a2faebcd37761b7159c8a061028bc10c39f1946d60fb475d1b` |
| fma-265362 | `2fd9095484f813ae5fd78426b61f70f3fdc8633e58935d01d95be3d99dc1e3a7` | 9.837249 s | 896 042; `5f74a021f91a930257e4a0b4d03d8aa7e1a69f2ef57d2925a7614f067e1a684c` |

L'adaptation se trouve dans `tools/beauty_t1_android_audio_v1.json`; les originaux, dérivés MP3, `.vault` et MP4 de référence sont des objets distincts. La rotation demeure A-B-C-D-A et n'est commitée qu'après succès vérifié; aucun substitut n'a été utilisé.

## Livraison fraîche et limites de validation

- Commit source de l'APK : `08fed91325709e44b9ebfad6766b4a58c3350531` sur `arena/dd66abee-vitrine-video` (la révision qui a suivi est documentaire seulement).
- Run GitHub Actions : [47402110854](https://github.com/j9028379-hue/vitrine-video/actions/runs/47402110854). Tests JVM Engine + App réussis, **174 tests / 0 échec / 0 erreur / 0 ignoré**. Préparation audio FMA, audit d'intégrité/signature APK, audit APK des packages, build Debug/Release, paquet de transfert et rendus synthétiques réussis.
- APK Release : `VitrineVideo-release.apk` dans l'artifact de transfert; **76 433 869 octets (76,43 MB décimaux)**; SHA-256 `f4592efd056b3f0884604b2c5da0290e76fd8bab205ced8f7b640dfcf2b8f528`. Le certificat est la signature éphémère de vérification CI `CN=Vitrine CI verification only`, pas une signature de production Google Play; le workflow confirme `apksigner verify`.
- Versions : `applicationId=com.vitrinevideo.app`, `versionCode=1`, `versionName=1.0.0`; package métier `BEAUTE-T1` version `1.0.1`.
- **Téléchargement direct** : [artifact `release-apk-transfer` · ID 15877659778](https://github.com/j9028379-hue/vitrine-video/actions/runs/47402110854/artifacts/15877659778). Archive artifact : 75 209 715 octets, non expirée lors de la vérification, rétention jusqu'au 3 janvier 2027. Le job transfère l'APK standalone, le manifeste de livraison, les sommes SHA-256 et les audits de package. L'outil de téléchargement du sandbox a échoué sur le blob de stockage; l'artifact GitHub est publié, son statut `expired=false`, et le job de transfert a terminé avec succès.
- Le run global est `failure` parce que le job émulateur a échoué au démarrage : `Timeout waiting for emulator to boot`, liste adb vide et logcat en attente de device. Aucun test instrumental ne s'est exécuté; ce résultat ne contredit pas le build ni la signature, mais ne fournit pas de QA Android réelle.

La nouvelle compilation et les contrôles CI ne constituent pas un essai physique. Le fondateur devra tester lui-même le parcours Français et English ainsi que le montage T1 sur son téléphone. La cause du message de frame-processing reste inconnue faute de diagnostic du téléphone; les logs enrichis aideront à relever l'exception précise lors d'une éventuelle nouvelle tentative. Après remise de l'APK et du rapport, la mission attend le feu vert du fondateur; Beauté T2/T4 et toute autre intégration restent hors périmètre.
