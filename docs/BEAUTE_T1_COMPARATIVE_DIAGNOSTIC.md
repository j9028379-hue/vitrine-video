# Diagnostic comparatif — Commerce T1, Restauration T1 et Beauté T1

État du diagnostic : **source et code examinés; correction CTA et journalisation intégrées; APK fraîche et validation CI à renseigner après le run de livraison.** Le dépôt source Beauté T1 sous `test-fixtures/beauty-t1-source/T1/` et les ZIP de production n'ont pas été modifiés pendant cette analyse.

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

La préparation CI T1 doit vérifier les quatre MP3 sources approuvés par leurs hash épinglés, dériver uniquement les fenêtres déclarées de 30 s et sceller les dérivés dans le coffre runtime versionné. Les hashes source autorisés et fenêtres sont dans `tools/beauty_t1_android_audio_v1.json`; les originaux, dérivés, `.vault` et MP4 de référence sont des objets distincts. La rotation demeure A-B-C-D-A après succès vérifié; aucun substitut n'est autorisé.

## Livraison et limites de validation

À compléter avec le nouveau run CI lancé depuis le commit correctif : numéro du run, statut des suites JVM, statut build/audit/signature, taille et SHA-256 de l'APK, versions app/package, lien d'artifact `release-apk-transfer`, et distinction explicite entre signature de vérification CI et signature Google Play. Le précédent run sur `68725a7` ne constitue pas cette livraison : ses 174 tests JVM et son build Release avaient réussi, mais son APK est antérieure au correctif. L'émulateur n'a pas démarré sur ce run (`Timeout waiting for emulator to boot`, aucun appareil adb), donc aucun test instrumenté n'a réellement eu lieu.

La nouvelle compilation et les contrôles CI ne constituent pas un essai physique. Le fondateur devra tester lui-même le parcours Français et English ainsi que le montage T1 sur son téléphone. La mission attendra ensuite son feu vert; Beauté T2/T4 et toute autre intégration restent hors périmètre.
