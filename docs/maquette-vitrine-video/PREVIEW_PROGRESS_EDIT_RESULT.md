# Prévisualisation → progression → montage → résultat

## Chaîne de contrats (OBSERVÉ)

```
suite (réponses) → [bridge/URL] → previsualisation/vue (revue scène) → avant-tournage → scenes (S1..S4)
     → [CameraX demain] → resultat (résultat + statuts) → export / reprise / nouvelle création
```

## Prévisualisation / revue (`previsualisation/vue.html`) — OBSERVÉ

- Entrées : paramètres d'URL `requestId`, `creationId`, `videoId`, `progress` (+ audio d'exemple).
- `vue.js` : lecteur vertical 9:16, contrôles Refaire / Scène suivante / Passer au montage, retour plein écran même vidéo sans recharger.
- La « prise » affichée est une **vidéo d'exemple** embarquée ; aucune capture réelle n'est produite en maquette.
- Redimensionnement : `video-frame` responsive côté produit (adaptateur natif).
- Aucune donnée questionnaire n'y est injectée visuellement (état non synchronisé par la maquette).

## Progression montage — OBSERVÉ (lecteur seulement)

- `resultat/resultat.js` : lit `state` ∈ `ready|rendering|done|error` et `progress` (0–100) ; barre `<progress id="render-progress">`, message `render-message` ; refuse une progression décroissante (`Progression du montage décroissante`). L'écran affiche encore le résultat quand `done` ; aucune page « progression » autonome n'existe — la montée est rendue **dans** la page résultat.

## Montage (simulation) — SIMULÉ

- Aucun montage n'a lieu dans la maquette ; la notice `apercu- gratuit/` et `resultat/` expliquent le flux. Le natif produit le MP4 (Media3 + vérification post-rendu). La maquette simule l’attente via l'entrée `state/progress` + cadre de la vidéo.
- Les vidéos montrées sont des fixtures embarquées (`scenes/assets/video/...`), pas de captures utilisateur.

## Résultat (`resultat/resultat.js`) — OBSERVÉ

- Entrées : `requestId`, `creationId`, `videoId`, `progress`, `mode`, `credits`, `lang`. Modes rendus : `credits`, `express`, `pro`, `expire`.
- Libellé Express affiché et lu par les boutons : **« 1 crédit par vidéo »** (EN « 1 credit per video ») — corrigé dans cette passe (auparavant « 1 place par vidéo »).
- Actions : Partager sur WhatsApp / Enregistrer sur le téléphone / Recommencer une nouvelle publicité ; tous deux avec `hint` contextuel ; double confirmation côté UI (dialogue), côté natif = entitlement.
- Événements : `vitrine:result-action` (share/save/restart), `vitrine:result-fullscreen`, bridge `vitrine:host-request`.
- Erreurs : texte d'erreur affiché (`render-message`, état `error`) ; restauration processus effectue la page avec `creationId` inchangé.

## Contrats inter-écrans (extraits réels)

| De → Vers | Contrat | Fichier |
|---|---|---|
| questionnaire → session | `vitrineQuestionsV10` (id, fr/en, pfr/pen), required forcé | `suite/questions-v10.js` + `suite/suite.js` |
| session → caméra | `{requestId, creationId, sceneIndex}` (ouvert via bridge) | `android-v17-bridge.js` |
| caméra → revue | `{requestId, creationId, videoId, progress}` (futur CameraX) | WIRING_MAP/06, `previsualisation/vue.js` |
| revue → montage | `{requestId, creationId}` (bridge `render.prepare`) | `android-v17-bridge.js` |
| montage → résultat | `{videoId, progress, state}` | `resultat/resultat.js` |
| résultat → export | `vitrine:result-action` share/save → hôte natif (entitlement) | `resultat/resultat.js` + bridge |

## Ce qui est réellement consommé vs simulé

- **Consommé réel (maquette)** : navigation page→page (URL), lecture médias locaux, crédits/pass affichés localement, `vv-scroll*` (sessionStorage).
- **Simulé** : chargement vidéo (`ready→done`), progression (`progress` injecté manuellement/par l'hôte), entitlement de partage/enregistrement (texte + état).
- **Futur serveur** : aucun appel HTTP sortant n'est effectué par la maquette (voir SIMULATION_AND_SERVER_BOUNDARY.md).
