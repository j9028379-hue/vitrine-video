# 31 — Guide de prévisualisation et de revue Lot 17

**Date de l’audit :** 2026-11-25
**Branche :** `arena/dd66abee-vitrine-video`
**HEAD contrôlé :** `de07663069d6a987ed9a4df7dfd45bf8c16c9f3e`
**Point de restauration avant la revue interactive :** tag annoté `lot17-preview-baseline-de07663`

## Décision de périmètre

Ce livrable couvre uniquement la sécurisation Git, la revue Web de la maquette V17 et les audits de présence/lisibilité/association décrits par les livrables 31 à 34. Il **ne modifie pas** l’application Android, le bridge V17 réel, les médias V17, les ZIP ou les services Cloudflare.

La revue ne reconstruit pas VITRINE VIDÉO et n’ajoute pas une seconde maquette. Le panneau d’inspection charge les pages HTML/CSS/JS de `vitrine-video-app/src/main/assets/mockup/v17/` dans une iframe et lit, lorsque le navigateur l’autorise, les médias présents dans ce même checkout.

## État Git et restauration

| Élément | Valeur contrôlée |
|---|---|
| Branche de travail | `arena/dd66abee-vitrine-video` |
| Base de branche | `145e85f1bc25e52d2601c4f0f5bd23f12618ca8f` |
| HEAD avant le bundle | `de07663069d6a987ed9a4df7dfd45bf8c16c9f3e` |
| Remote | `https://github.com/j9028379-hue/vitrine-video.git` |
| Tag de restauration | `lot17-preview-baseline-de07663` |
| Contenu du tag | `Lot 17 preview baseline before interactive inspection` |
| Sources V17 remplacées | aucune |
| Intégration Android/compilation/appareil | non exécutée |

Le tag est le point de retour **avant** les fichiers d’inspection. Les modifications de cette série sont limitées au répertoire d’inspection et aux quatre rapports 31–34. Commandes de contrôle :

```bash
cd /home/user/vitrine-video
git status --short --branch
git show --stat --oneline lot17-preview-baseline-de07663
git diff --check
```

Pour examiner uniquement l’écart de la revue :

```bash
git diff lot17-preview-baseline-de07663 -- \
  vitrine-video-app/src/main/assets/mockup/v17/inspection \
  docs/LOT17_ENGINEERING_RECOVERY/31_LOT17_PREVIEW_AND_REVIEW_GUIDE.md \
  docs/LOT17_ENGINEERING_RECOVERY/32_LOT17_SCREEN_CONTROL_MATRIX.md \
  docs/LOT17_ENGINEERING_RECOVERY/33_LOT17_MEDIA_AND_RESOURCE_AUDIT.md \
  docs/LOT17_ENGINEERING_RECOVERY/34_FOUNDER_REVIEW_CHECKLIST.md
```

La restauration de la branche de travail jusqu’au point de revue nécessite une décision Git explicite ; ne pas supprimer manuellement les sources V17 :

```bash
git diff --name-status lot17-preview-baseline-de07663..HEAD
```

## Entrée et dépendances de la revue

```text
inspection/index.html
  ├─ inspection.css                 présentation du poste de revue
  ├─ inspection.js                  contrôleur, filtres, journal et transitions Web
  ├─ screen-catalog.json            29 routes dans l’ordre applicatif
  ├─ audio-inventory.json           134 MP3, hashes et lecture statique
  ├─ resource-inventory.json        431 fichiers, références et 11 ZIP
  └─ iframe → ../<route du catalogue>
       └─ HTML/CSS/JS/media réels de v17, sans capture statique
```

Le chemin d’entrée versionné est :

```text
vitrine-video-app/src/main/assets/mockup/v17/inspection/index.html
```

Le contrôleur ne copie pas les ressources. Il ajoute seulement les paramètres de revue, écoute les événements `vitrine:*` déjà émis par les sources V17, affiche les transitions et intercepte les frontières natives pour ne pas les déclarer fonctionnelles dans un navigateur.

## Lancement local reproductible

Le serveur dédié sert directement le répertoire V17 réel et redirige sa racine vers le poste d’inspection :

```bash
cd /home/user/vitrine-video
python3 tools/serve_lot17_preview.py --port 4186 --bind 0.0.0.0 \
  --directory vitrine-video-app/src/main/assets/mockup/v17
```

URL locale exacte de la revue :

```text
http://127.0.0.1:4186/
```

La racine ouvre automatiquement `inspection/index.html`; il ne faut pas ouvrir le `v17/index.html` de la maquette, qui est l’écran audio direct montré par le serveur générique.

Dans l’environnement Arena, le port `4186` peut être présenté dans le volet **LIVE PREVIEW** sous une URL proxy fournie par l’interface. Aucune URL publique n’a été inventée ni publiée. Si le port est déjà pris, choisir un port libre et remplacer `4186` dans la commande et l’URL ; la racine reste l’entrée de la revue.

Le serveur de revue dédié lancé pour cet audit est actuellement bindé sur `0.0.0.0:4186` ; sa racine redirige directement vers `inspection/index.html`. Il ne constitue pas un déploiement public et ne modifie aucun service Cloudflare.

## Utilisation du poste

1. **Écrans** : la liste conserve les 29 positions du registre V10. Recherche, filtres par secteur et filtre de sortie sont disponibles. Cliquer une ligne charge son accès direct dans l’iframe ; `Ouvrir seul` ouvre exactement la même page V17 hors du panneau.
2. **Écran actif** : la route, l’identifiant, la disponibilité, le nombre de contrôles déclarés, les sorties et les ressources manquantes sont visibles. Le compteur `interactions testées` ne monte que lorsqu’un événement de la page réelle est observé par le contrôleur.
3. **Journal** : les événements `vitrine:*`, les chargements de page et les erreurs de ressources sont horodatés. Le journal n’est pas une preuve Android.
4. **Audios** : les 134 MP3 sont filtrables et peuvent être demandés au lecteur HTML5. Le résultat du lecteur est affiché comme observation navigateur uniquement ; il ne remplace pas le décodage ou le déclenchement dans un parcours Android.
5. **Ressources** : le poste expose les 431 fichiers V17 hors dossier d’inspection, les deux références statiques manquantes, les 11 ZIP et les motifs dynamiques.
6. **Réinitialiser la revue** : remet les paramètres de test à `fr`, commerce, `t1`, pays `BJ`, scène 1 et efface les compteurs d’interactions observées.

## Légende de preuve

| Marque | Signification | Ce que cela ne prouve pas |
|---|---|---|
| `Source checkout` | fichier présent dans le checkout contrôlé | qu’il a été chargé par Android |
| `Web` / `Page Web disponible` | route HTTP et source V17 accessibles | CameraX, Media3, paiement, export ou partage |
| `Frontière Android` | l’écran Web existe mais son action dépend d’un hôte natif | que l’opération native a réussi |
| `Alias / divergence` | l’identifiant de revue est rapproché d’une route V17 différente | qu’il s’agit d’un écran distinct dans V17 |
| `ANDROID_DEVICE_UNPROVEN` | preuve contractuelle/source, sans exécution appareil | un fonctionnement sur APK |

Pass, crédits, activation et paiement restent explicitement des simulations de test local. Aucun checkout ni débit réel n’est déclenché par ce poste.

## Vérifications exécutées par l’agent

| Vérification | Résultat | Niveau de preuve |
|---|---:|---|
| `node --check inspection.js` | PASS | syntaxe du contrôleur |
| JSON des trois inventaires parsé | PASS | structure statique |
| 29 routes du catalogue servies en HTTP | `29/29` | disponibilité Web/HTTP |
| 431 fichiers V17 servies en HTTP | `431/431` | présence et chemin local |
| MP3 avec hash conforme | `134/134` | présence/intégrité du checkout |
| MP3 avec structure de trames reconnue | `134/134` | lisibilité technique statique, pas écoute |
| images raster vérifiées par Pillow | `129/129` | décodage statique JPEG/PNG/WebP |
| SVG analysés comme XML | `16/16` | lisibilité syntaxique |
| en-tête MP4 `ftyp` | `49/49` | signature statique, pas décodage vidéo |
| en-tête WebM EBML | `49/49` | signature statique, pas décodage vidéo |
| JavaScript V17 hors inspection | `17/17` | syntaxe Node |
| routes exécutées dans le smoke test JSDOM | `29/29` | exécution DOM/JS locale, sans navigateur réel |
| ZIP : hash et nombre de membres | `11/11` et `11/11` | archive physique |
| clics dans un navigateur réel | en attente fondateur | aucune interaction ne doit être surdéclarée |
| lecture audio/vidéo observée dans un navigateur | en attente fondateur | aucun décodage navigateur n’a été déclaré |
| Android, Gradle, APK, CameraX, Media3, appareil | hors périmètre | preuve native absente par décision |

## Rejouer le smoke test des routes

Avec le serveur local lancé sur le port `4186` :

```bash
cd /home/user/vitrine-video
node tools/test_lot17_preview_routes.js
```

Le smoke test JSDOM exécute les 29 documents et scripts réels via HTTP. Il ne remplace pas une validation de clic, d’écoute ou de rendu dans un navigateur graphique.

## Écarts connus à examiner

Les deux références statiques suivantes sont conservées dans l’inventaire au lieu d’être masquées ou réparées sans validation :

```text
v17/previsualisation/index.html → ../sommaire.html → sommaire.html (absent)
v17/scenes/index.html            → ../sommaire.html → sommaire.html (absent)
```

Elles appartiennent à des pages d’index adjacentes et ne correspondent pas à une route directe du catalogue 29. Aucun fichier `sommaire.html` n’a été fabriqué pour rendre l’audit artificiellement vert.

## Limite et étape suivante

Le poste est prêt pour la revue du fondateur. La validation doit porter sur les écrans, les audios réellement entendus, les ressources manquantes et le plan de raccordement. **Aucune phase de réconciliation finale, intégration Android, compilation, test appareil ou livraison APK ne doit commencer avant cette validation explicite.**
