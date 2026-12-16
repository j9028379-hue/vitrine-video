# Vitrine Vidéo — rapport de reconstruction adaptative

## Version candidate

- Branche : `arena/dd66abee-vitrine-video`
- Référence de départ : `96275fc55f6b48b5190e9bc8fb1b90a82268813e`
- Commit de reconstruction : `939cb086aae77e6482cf704ba7c534886b7d1250`
- Commit d’ajustement du manifeste et de la taille : `269b14cfd2367fb6f03fbac9f03ba0338bc20c50`
- Branche poussée : oui; `main` n’a pas été modifiée.

## Interface et médias

Le démarrage reste langue → présentation → secteur, en omettant l’écran d’accueil vidéo d’une seconde. La présentation conserve ses commandes audio et utilise le collage officiel autonome comme illustration, avec titre et boutons HTML réels. Le sélecteur de secteur et de spécialité présente six images autonomes issues de l’archive V10 officielle; les médias sont référencés par empreinte. Les choix, réponses et raccordements natifs existants sont conservés. Les 14 images additionnelles inspectées mais non nécessaires au rendu final ne sont pas embarquées. Le parcours reste bilingue et défilable/adaptatif selon les règles CSS existantes.

## APK candidat installable à côté de l’application

- [Télécharger l’artefact candidat signé dans GitHub Actions](https://github.com/j9028379-hue/vitrine-video/actions/runs/49744340137/artifacts/16975001386)
- [Ouvrir le run de compilation et de vérification](https://github.com/j9028379-hue/vitrine-video/actions/runs/49744340137)
- Nom de l’artefact : `VitrineVideo-candidate-99280494-254321680add9fa90be0ab3f959fcf59f67472db02a15f28aed23f8707f1b314`
- Identifiant Android : `com.vitrinevideo.app.candidate` (suffixe distinct; conçu pour cohabiter avec l’application existante).
- Taille de l’APK : **99 280 494 octets**, soit **719 506 octets sous** la limite stricte de 100 000 000 octets.
- SHA-256 de l’APK : **`254321680add9fa90be0ab3f959fcf59f67472db02a15f28aed23f8707f1b314`**.
- Signature : la vérification Android `apksigner` a réussi. C’est une clé temporaire CI de test — **pas** la clé de signature de production/Play Store. Le fichier `CANDIDATE_MANIFEST.txt` et les sommes figurent dans le même artefact; l’empreinte de certificat est consignée dans ce manifeste. Le bac de travail n’a pas pu récupérer l’archive de l’artefact (l’URL de téléchargement redirige vers un stockage externe bloqué dans cet environnement); l’artefact GitHub ci-dessus est la source de téléchargement.
- L’APK n’a pas été installé sur un téléphone physique dans cette session.

## Empreintes et protections

- `docs/RECONSTRUCTION_PROTECTED_SHA256_BASELINE.txt` : 378 chemins avant changements, au commit de départ.
- `docs/RECONSTRUCTION_PROTECTED_SHA256_AFTER.txt` : SHA-256 de ces 378 chemins après reconstruction. Les trois différences sont limitées aux sources de présentation adaptative `adaptive-v10-ui.css`, `adaptive-v10-ui.js` et `index.html`. Le bridge Android, le code natif, les moteurs et leurs tests ne diffèrent pas de cette baseline.
- Comparaison historique à `90cd272728c8e8ca5fddd04ded70e906aef7dd5d` : les différences déjà présentes au départ étaient les quatre fichiers d’adaptation/interface, dont le bridge; aucune modification du bridge n’a été faite ici.
- Les **11 ZIP protégés** passent `tools/verify_protected_package_hashes.py` localement et dans le job de vérification Actions. Les moteurs, tests JVM, catalogue et ressources musicales, rotation, gabarits/JSON/ZIP et fonctionnalités Android natives n’ont pas été modifiés dans ces commits.
- `docs/RECONSTRUCTION_V10_ASSET_ADDENDUM.md` décrit les six images ajoutées; leurs empreintes source sont pinées dans `docs/PHASE1_V10_ASSET_OPTIMIZATION.tsv` et vérifiées par `tools/v10_apk_media_audit.py`.

## Vérifications effectuées

**Réussies localement :**

- `npm run test:v10-native-flow` — parcours de choix de forfaits, restauration de session, reprise des réponses, retour du guide caméra et absence de faux enregistrement si le pont caméra manque.
- `node tools/test_v10_canvas_fit.js` — 5 profils (portrait compact, standard, encoche, fenêtre courte et rapport WebView surdimensionné).
- `node --check` sur le contrôleur UI adaptatif et le pont Android.
- Vérification de 74 références d’images dans HTML/CSS/JS : aucune ressource manquante.
- Audit statique V10 simulé sur le manifeste et les fichiers source : 259 ressources, empreintes et références exactes.
- `git diff --check` et vérification des 11 ZIP.

**Réussies dans GitHub Actions :**

- Suites JVM des modules moteur et application; compilation des APK d’instrumentation.
- Tests d’intégration UI/pont caméra et matrice de dimensions responsives.
- Vérifications de gabarits, musique, ZIP protégés, médias V10, signature et inventaire APK.
- `assembleDebug`, `assembleRelease`, APK candidat et audit de la limite de taille.
- Artefact autonome candidat transmis; run ciblé de livraison associé également réussi : [run 49744340163](https://github.com/j9028379-hue/vitrine-video/actions/runs/49744340163).

**Échec distinct à ne pas masquer :** le run Vitrine Video complet est marqué en échec parce que l’émulateur GitHub est resté `emulator-5554 offline`; une assertion du test instrumenté moteur a aussi échoué à `VitrineT1PipelineComparisonInstrumentedTest.kt:140`. Les tests JVM et la compilation avaient réussi auparavant dans ce même run. Cet échec empêche de considérer le passage instrumenté Android comme validé; il n’invalide pas la compilation APK ni l’artefact livré.

## Limites restantes

- Aucune capture comparative réelle (candidate vs maquette) à petits/grands formats n’a pu être produite : le sandbox n’a pas de JVM/Android SDK utilisable localement ni de navigateur Chromium fonctionnel; l’émulateur CI était hors ligne. Les contrôles d’adaptation sont des tests de dimensions et de parcours, pas une inspection visuelle pixel à pixel.
- La fluidité, les animations, l’audio réel, les autorisations caméra, les vraies prises, la reprise après fermeture, le montage/aperçu et le partage/enregistrement doivent encore être vérifiés sur téléphone physique. Le candidat est installable, mais ce rapport ne prétend pas que ces essais matériels ont eu lieu ni qu’il n’existe aucun bug.
- Le fichier APK n’a pas été récupéré dans le workspace à cause de la redirection de téléchargement vers un hôte de stockage externe non accessible depuis ce sandbox. Utiliser le lien d’artefact Actions.
- La signature temporaire de test ne permet pas une mise à jour par-dessus l’app existante portant un autre certificat; l’identifiant `.candidate` évite le conflit de package et crée un bac de données distinct.
