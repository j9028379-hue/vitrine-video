# Continuité des identifiants de capture — Lot 17

## Frontière d'autorité

Le détenteur des fichiers, de la session et de la validation reste `SessionLifecycleManager`. `camera.open` est envoyé au dispatcher existant. `MainActivity.completeHostCapture` renvoie un `videoId` calculé par le natif et une URI FileProvider ; ce callback arrive **avant** la revue. Une réception réussie n'est donc pas une acceptation.

## Correction web

- `captureRecords` était local à chaque document ; `location.replace` recréait le bridge et perdait les références.
- Le bridge conserve désormais dans `sessionStorage` une **projection de références natives**, séparant prises acceptées et prise provisoire. Il ne crée ni fichiers, ni `videoId` de substitution, ni session native.
- En revue, un retour à la même scène écarte la référence provisoire sans remplacer l'ancienne ; le passage natif à la scène suivante, associé à `hasValidatedScene`, promeut la nouvelle référence. La scène 4 est promue lors de `requestRender`, appelé par le natif après acceptation ; l'interface exige aussi `isAllScenesValidated` et les quatre validations natives.
- Une reprise/invalidation ne supprime que la scène concernée ; l'annulation d'un essai ne supprime pas une ancienne prise acceptée. Les trois autres restent en projection.
- Quand la grammaire actuelle des IDs natifs contient une UUID de création, une nouvelle UUID reconnue évite de mélanger deux créations. L'ID est traité comme référence reçue ; aucun ID n'est fabriqué. En toutes circonstances, `processHostRenderRequest` vérifie les quatre IDs exacts contre `actualCaptureVideoIds()` de la session native avant tout rendu. Une référence périmée est donc refusée, non utilisée comme autorisation.
- `restoreSessionUi` remplace la projection par la liste native après validation de la totalité du snapshot. Une liste triée avec trou, par exemple S1/S3/S4 après reprise de S2, est acceptée ; un ordre invalide, doublon ou URI invalide est rejeté sans écraser la projection précédente. Les captures provisoires ne sont pas restaurées comme validées.
- Après callback `ready` corrélé, le natif a fermé la création ; la projection des prises et les réponses de l'ancienne création sont effacées côté web. Une erreur de rendu ne les efface pas.

## Rendu

`render.prepare` conserve `{requestId, format, sector, specialty, scenes:[{scene,videoId} × 4], language}` dans l'ordre S1–S4. La page ne construit pas les IDs à partir de chemins. La progression et les terminaux restent corrélés. Le contrôle web ne remplace jamais le contrôle d'identité native.

## Preuves et limites

`node tools/test_v17_capture_continuity.cjs` simule les callbacks : quatre prises, acceptation distincte, changements de documents, retour de revue, reprise S2, liste native avec trou, snapshot malformé, changement d'UUID et nettoyage après rendu. `node work-evidence/regressions.cjs` reproduit le scénario inter-documents avec acceptation simulée ; le résultat initial est conservé dans `work-evidence/regressions-initial.log`.

Ce sont des tests JS, **pas** des prises CameraX, un vrai `content://`, une mort de processus, ni un rendu Media3. `sessionStorage` est un cache d'interface : stockage indisponible, interruption à une transition, cycle réel WebView et rejet natif doivent encore être essayés sur appareil. Le contrat natif ne fournit pas de rappel d'acceptation explicite avec ID ; cette solution utilise les transitions et les vérifications existantes, qui restent à confirmer sur WebView Android.
