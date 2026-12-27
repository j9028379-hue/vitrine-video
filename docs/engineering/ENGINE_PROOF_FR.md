# Preuve moteur — les 4 vidéos de la maquette appliquées au vrai moteur, 12 variances

Ordre du fondateur (25/12) : prendre 4 vidéos de la maquette, les mettre dans le dépôt GitHub,
les envoyer directement au moteur sur un parcours donné, obtenir au moins les **12 variances** de
montage pour les voir, et vérifier que la musique fait bien sa rotation. Zéro hallucination :
ce document distingue exactement ce qui a tourné, ce qui est prêt à tourner, et ce qui ne peut
pas tourner sur ce poste.

## 1. Ce poste ne peut pas exécuter le moteur Android — preuve, pas excuse

Mesures faites ce jour sur cette machine : `java` absent, `kotlinc` absent, `gradle` absent,
`ffmpeg` absent, aucun SDK Android (`ANDROID_HOME` vide), et aucun téléchargement possible hors
des hôtes autorisés. Le moteur est du Kotlin Android (Media3) : **aucune vidéo de sortie ne peut
être produite ici**, et je n'en fabrique aucune. Toute « variance » présentée sans passage par
`VitrineRenderEngine` serait une hallucination — je m'y refuse (leçon E-14).

## 2. Ce qui a réellement tourné sur les vraies vidéos (mesuré ce jour)

Parcours choisi : **Beauté — Coiffeur T1** (`BEAUTE-T1-ADAPTE`), parce que ses 4 vidéos guides de
la maquette couvrent les minimums de capture du paquet. Copiées dans le dépôt :
`vitrine-video-app/src/androidTest/assets/engine-proof/beaute-t1/S1..S4.mp4`
(source : maquette validée, `scenes/assets/video/scenes/coiffure_beaute/coiffeur/T1/` ;
les `.mp4` sont ignorés par le `.gitignore` général : ces 4 fichiers sont versionnés en
`git add -f`, comme les voix déjà livrées, pour que le harnais les trouve dans l'assemblage).

| Prise | Taille | Durée mesurée (en-tête mvhd) | Minimum moteur (`duree_capture_min_s`) | SHA-256 du fichier |
|---|---|---|---|---|
| S1 | 179 601 o | 8,00 s | 6 s | `36f6cbec83f7e9cabd4c6d29d6cb21c1bcf0bd61e0fa41a01cc3144e2b4971d4` |
| S2 | 173 992 o | 7,00 s | 7 s | `b4febe8963a9414050ee3ceda034a3c23c56f9c3637f830e1487bde8922ca0e9` |
| S3 | 382 309 o | 8,00 s | 7 s | `34c1b7e5fd6f4de2b6d101df8ef22cc1cdd0a697c0dd1b829f033f1f1050fe7d` |
| S4 | 237 967 o | 8,00 s | 7 s | `8f4d7e074f003c5f430f0b3992b1fe8c6d4fcd06e8f17287c76d098110d26891` |

Pools réels du paquet (extraits ce jour) : musique `beauty_t1_commerce_t2_cycle_v1`, rotation
`cycle_4_apres_succes`, 4 pistes — 1 Afro love 1 (Gis prod), 2 Ifunanya, 3 Afrobeat Sunset Groove,
4 Afrofire. Le moteur exige ≥12 empreintes de montage distinctes (garde inscrite dans
`RenderRotationCoordinator.reserve`) et commet rotation **et** musique seulement après rendu
vérifié (`commitAfterVerifiedRender`) — vérifié par lecture du code, pas par exécution ici.

## 3. Le harnais réel, prêt dans le dépôt (tournera à l'assemblage, au « go »)

`EngineProofInstrumentedTest` (androidTest) fait exactement le parcours d'une vraie prise, sans
caméra : copie des 4 fixtures → sondage MediaExtractor + SHA-256 → `CapturedSceneTake` →
`SessionLifecycleManager.selectTemplate/configureForPackage/updateResponses/installTestLot`
(le même chemin que le lot de test de l'application) → `buildVerifiedRenderInputs` →
**12 appels réels** à `VitrineRenderEngine.renderPackage` (mêmes 4 prises validées, même
`targetTemplateId`, `requestId` frais à chaque fois, même base de rotation) → assertions :
12 SHA-256 de vidéos distincts, 12 `montageProfileId` distincts, musique jamais répétée deux
fois de suite. Chaque variance écrit `Film.mp4`, `rotation.json`, `resultat.audit.json` ;
`tools/run_assembly_device_tests.sh` lance la classe au job device et **récupère les 12
variances dans l'artefact `device-report` (14 jours)** avec un `manifest.json` (sha, profil de
montage + slot, piste de musique + slot). Garde-fou E-19 : fixtures + harnais + récupération
bloqués par la vérification officielle — ils ne peuvent pas disparaître en silence.

Limites dites franchement : les fixtures sont les vidéos guides de la maquette utilisées **comme**
prises (ça prouve le moteur, pas la caméra) ; l'émulateur du job device (2 Go, rendu logiciel)
est lent — 12 rendus complets peuvent prendre une vraie part des 30 min du job, et un échec y
sera visible en annotations, jamais maquillé.

## 4. « Quand je filme, le contenu part vraiment là où ça doit aller ? » — le trajet, fichier par fichier

Oui, et c'est le même trajet que le harnais emprunte à partir de l'étape 3 :

1. `CameraXSceneRecorder` écrit `<sceneId>_take_<millis>.mp4` dans le dossier de captures de la
   session de l'app (`sessions_tmp/<storageId>/captures/`), coupe seul à la durée cible + 250 ms,
   sonde le fichier final avant livraison.
2. La prise arrive en **attente** dans la progression ; à « Suivant » après visualisation, elle
   passe **validée** : durée, SHA-256 et identifiant sont persistés dans le checkpoint
   (`checkpoints/active_session.json`) — c'est ce qui survit à une interruption.
3. Au clic « Passer au montage » (scène 4), `buildVerifiedRenderInputs` relit les 4 fichiers
   validés **depuis le dossier de session**, revérifie réponses et empreintes, et le moteur lit
   ces mêmes fichiers (`SceneCaptureDescriptor.filePath`). Rien ne transite par un serveur.
4. La sortie canonique est écrite en privé : `vitrine_exports/<creationId>/Film.mp4`, vérifiée
   (MP4 rouvert) avant que la rotation ne soit committée ; rien n'apparaît en galerie avant
   l'appui Enregistrer (et Internet validée, règle gelée).

Le harnais §3 démarre à l'étape 3 avec des fichiers réels : il prouvera les étapes 3–4 de bout
en bout au prochain assemblage ; les étapes 1–2 (caméra) restent dans la liste NON PROUVÉ
jusqu'à votre retour téléphone — je ne les présente pas comme prouvées.
