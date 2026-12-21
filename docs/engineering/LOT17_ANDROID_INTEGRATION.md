# Lot 17 — intégration Android native

## Source et périmètre

- Source native de référence : `google_drive/LOT17-CONSOLIDE-PASS-RESTAURE.zip`
- Taille : `103490431` octets
- SHA-256 : `d518d9775a4c76e8c7aeba270af9c7a930594e13038303cacf75d09758663eb8`
- Archive native vérifiée par `unzip -tq` avant intégration.
- Corrections web finales vérifiées séparément : `LOT17-CORRECTIONS-WEB-FINALES-AVEC-PREUVES.zip`, 84 559 478 octets, SHA-256 `f33e3d882ddb794e3cef54c543289776af9c83abb47ccd9ea80966aed5010261`. Elles apportent uniquement les adaptations web sélectionnées, pas une preuve Android.
- Runtime livré dans `vitrine-video-app/src/main/assets/mockup/v17/` : 430 fichiers web/média, 80 844 961 octets, plus `android-v17-bridge.js` (adaptateur Android), soit 431 fichiers au total. Les compteurs de CI vérifient cette frontière (`mp3=134`, `mp4=49`, `webm=49`).
- Les dossiers d’aperçu historique (`demo`, `sommaire`, `preuves-v17`, `tests`, missions et notices) ne sont pas exposés par l’APK. Les dossiers `phase1` et `source` de l’ancienne copie ont été retirés de V17.
- Le serveur d’assets n’autorise désormais que `/mockup/v17/**`. `/mockup/v10/**`, les chemins historiques, les traversées `..` et les routes externes sont refusés.

## Parcours officiel servi

Le WebView sert les documents Lot 17 officiels avec une correction web chirurgicale validée (helpers tactiles/safe-area, états de résultat et navigation), sans remplacer leur composition visuelle :

`etapes` → `parcours` → `presentations`/`formats` → `index.html` « Écoute bien » → `suite` questions → `avant-tournage` → `scenes` → CameraX → revue native → quatre scènes → Media3/OpenGL → `resultat` officiel.

Les variantes restauration, beauté, français/anglais, pays/Pass, prévisualisation, résultat et états réseau restent dans cette arborescence officielle. `android-v17-bridge.js` écoute les événements documentés `vitrine:*` et expose une seule frontière `vitrine:host-request` version 1. Il corrèle les demandes par `requestId`, valide les URI/identifiants retournés et n’introduit pas une seconde pile visuelle.

### Raccordements natifs

| Événement/état Lot 17 | Raccordement Android |
| --- | --- |
| choix de langue, secteur, spécialité, format | `setLanguage`, `onScreenChanged`, `onTemplateSelected` et catalogue/package existants |
| réponses `suite` | `saveResponses` → `MockupResponseMapper` → `SessionLifecycleManager` |
| guide « Commencer à filmer » | `camera.open` `{version, action, payload.requestId}` → CameraX réel + microphone |
| prise native terminée/annulée | `receiveCapture` corrélé à la scène et au `requestId`, avec identifiant opaque et URI `content:` FileProvider |
| prises, refaire, validation | `CaptureProgressionStateMachine`, hash/fichier/durée/flux et revue Media3 existants |
| quatre scènes acceptées | `render.prepare` avec quatre `{scene,videoId}` validés → `VitrineRenderEngine` Media3/OpenGL |
| progression/succès de rendu | `receiveRender` monotone `pending → rendering → ready/error`; vérification MP4, pointeur privé durable puis page `resultat` officielle |
| `result-action share/save` | `share.whatsapp`/`export.save` corrélés, partage Android ou MediaStore/SAF, puis `receiveAction` après résultat natif réel |
| Pass/pays | `payment.request`/`receivePayment`; ledger local de simulation, sans transaction réelle |

La dernière page visible après un montage réussi est `resultat/index.html` officiel. L’ancien lecteur final natif n’est plus appelé par le parcours Lot 17 ; il reste seulement du code de compatibilité non routé.

## Reprise et source de vérité

La sélection de langue, secteur, spécialité, format, réponses, session, scène et état d’écran sont conservés par le natif. Le bridge conserve seulement le contexte de route WebView et les valeurs nécessaires à la réhydratation de la page officielle. `SessionLifecycleManager` refuse de restaurer un écran inconnu, restaure un guide de scène plutôt qu’une captation active et ne réintroduit aucune page V10.

`restoreSessionUi` transporte désormais un instantané versionné (`protocolVersion=1`) validé avant application : prises natives validées dans l’ordre avec leurs identifiants/URI, ou résultat privé vérifié avec `videoId`, statut `ready` et URI FileProvider. Une demande native en cours n’est jamais relancée automatiquement ; après recréation, l’hôte reconstruit l’état validé et rejette les réponses tardives ou d’un ancien `requestId`. Les demandes terminales sont rejouées de façon idempotente dans la durée de l’activité.

Un résultat rendu est conservé dans le stockage privé de l’application et indexé par `LatestPrivateVideoStore`. Une fermeture, un passage en arrière-plan ou une destruction du processus peut donc rouvrir le dernier brouillon valide ou le dernier résultat vérifié. « Recommencer » retire uniquement le pointeur d’interface du dernier résultat ; les octets privés ne sont pas supprimés par cette action.

## Crédits et exports

`LocalTestEntitlementStore` est explicitement local et `testOnly` :

- trois crédits cadeaux au départ ;
- création, captation, montage, MP4 et prévisualisation ne consomment aucun crédit ;
- `videoId` est stable pour un rendu privé ; le premier `save` ou `share` réserve puis consomme au plus un crédit ;
- sauvegarde et partage utilisent le même ledger atomique et idempotent ; une sortie échouée libère sa réservation ;
- les opérations concurrentes sur le même `videoId` ne débitent qu’une fois ;
- à zéro, la création reste possible et la première sortie d’un nouveau rendu renvoie vers pays/Pass ;
- les Pass Express/PRO et l’horloge accélérée restent une simulation locale clairement marquée, sans transaction et sans appel de paiement.

## Vérifications exécutées dans cette intégration

Exécutées réellement :

- `npm run test:v17-phase1` : PASS — hashes des sources web corrigées sélectionnées, dépendances Commerce, pages officielles, événements Lot 17 et frontière host protocol ;
- `npm run test:v10-native-flow` : PASS — test hôte de la caméra/native flow existant ;
- `python3 -m unittest discover -s vitrine-server/renderer/tests -v` : PASS, 6 tests ;
- `cd vitrine-server/cloudflare-worker && npm test` : PASS, 1 suite/1 test ;
- `node --check` sur le bridge Lot 17 et tous les scripts JavaScript embarqués : PASS ;
- audit `python3 tools/lot17_android_asset_audit.py` : PASS — entrée officielle, références actives, MP4 et voix FR/EN ;
- `unzip -tq google_drive/LOT17-CONSOLIDE-PASS-RESTAURE.zip` : PASS pour l’archive native de référence ;
- compte runtime contrôlé par CI : PASS attendu, 431 fichiers et 80 844 961 octets, dont 430 fichiers web/média et l’adaptateur Android ;
- contrôle HTTP local des pages officielles principales : PASS (200) ; ce contrôle n’est pas un WebView Android.

Non exécutés dans cet environnement :

- build Gradle, tests JVM Android, APK et instrumentation : aucun JDK/JAVA_HOME n’est disponible ;
- appareil physique, émulateur Android, WebView système et clavier virtuel ;
- caméra/microphone CameraX réels, interruptions audio, montage Media3/OpenGL réel et export Android réel ;
- audit Playwright responsive/performance : le navigateur système disponible ne démarre pas (bibliothèque `libnspr4.so` absente) ;
- vérification de lecture `content://` FileProvider dans une WebView Android.

Ces limites sont des limites de validation, pas des succès supposés. Aucun APK, hash d’APK ou résultat de test Android n’est déclaré dans cette étape.
