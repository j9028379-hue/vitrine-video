# Points de branchement — copie de réception du moteur

## Périmètre

- Racine des 14 pages : `drafts/livraison-moteur-reception/app/`.
- Les écrans, styles, audios et médias de démonstration sont conservés. Les 399 médias/SVG/woff2 sont identiques octet pour octet à `vitrine-video-app/src/main/assets/mockup/v17/`.
- Beauté reste visible avec « Bientôt » / « Soon » et ne peut pas lancer de parcours.
- Le module Android `android/webview/` ajoute le pont natif sans modifier les sources V17. Le projet `android/apk-preuve/` est la copie du projet de preuve fourni par le ZIP.
- **Aucun APK complet local, compilation native après les dernières modifications, ni test téléphone n’a été produit dans cette passe.** Les validations locales sont JSDOM, vérifications lexicales et SHA-256 ; elles ne constituent pas une validation native. Voir `android/README.md` pour le build complet et la checklist appareil.

## Transport WebView

L’adaptateur est `app/livraison-moteur-adapter.js`. Il émet sur `window` :

```text
vitrine:livraison-moteur
```

et reçoit sur :

```text
vitrine:livraison-moteur:entree
```

`app/livraison-moteur-native.js` transmet ces événements à l’objet Android `__vitrineNative` seulement lorsqu’il est présent. Dans un navigateur ordinaire, ce transport est inerte. Android répond avec `__vitrineNativeReceive(JSON)`.

Les intentions communes contiennent :

```text
operation, requestId, creationId, sector, format, templateId,
specialty, scene, language, fields, engineFields,
packAsset, packVersion, packSha256
```

`fields` conserve les identifiants WebView `q-*`. `engineFields` est construit depuis le contrat du pack et utilise ses clés moteur exactes. Les anciens alias sans préfixe ne sont pas transmis comme clés moteur.

### Opérations sortantes

| `operation` | Déclencheur / traitement natif |
|---|---|
| `choix` | Sélection `t1`–`t4` ou `r1`–`r4` ; initialise la session native |
| `reponses` | Validation du formulaire ; mapping et validation du schéma du pack |
| `reprise` | Demande la session native courante au démarrage Android, sans allouer une nouvelle création |
| `filmer`, `refaire` | Ouvre `CaptureActivity` avec la durée du pack ; Refaire délègue l’invalidation à `SessionLifecycleManager.retakeScene` pour la scène courante |
| `relire` | Demande les métadonnées de la prise native pour alimenter la relecture V17 |
| `valider-scène` | Demande à `SessionLifecycleManager.acceptScene` de valider la prise existante, après vérification de son identité et de son SHA-256 |
| `lancer-montage` | Exige quatre prises validées par le manager ; appelle `buildVerifiedRenderInputs` puis `renderPackage` sur le thread de travail |
| `lecture` | Les pages V17 lisent leurs médias locaux ; l’ancien `PlaybackActivity` n’est pas une route active |
| `partager` | Partage via `FileProvider`, sans débit si le handoff est annulé ; un export déjà débloqué reste gratuit mais est bien effectué |
| `enregistrer` | Copie MediaStore ; débite seulement après copie réussie ; les exports répétés restent gratuits |
| `reset` | Invalide les prises natives et supprime leurs fichiers privés |

### Réponses entrantes

| `operation` | Données et effet |
|---|---|
| `session` | `requestId`, `creationId`, `templateId`, `formatId`, `answers` (`q-*`) et `captures` validées ; restaure ou met à jour la session corrélée |
| `progression` | `requestId`, `creationId`, `progress` de 0 à 100 ; met à jour le chargement/résultat |
| `erreur` | `requestId`, `creationId`, `message`, `code`, `kind`, `retryable` ; conserve les prises en cas d’erreur de rendu |
| `video-scene` | `scene`, `sceneId`, `videoId`, `videoUri`, `requestId`, `creationId`, `validated`, `advance` ; seule la validation native fait avancer la scène |
| `video-finale` | `requestId`, `creationId`, `videoId`, `videoUri`, `duration`, `aspectRatio`, `credits`, `nextCreationId` ; ouvre le résultat et conserve le nouvel identifiant de session |
| `sortie` | `requestId`, `creationId`, `action`, `status`, `videoId`, `credits` ; met à jour le statut Partager/Enregistrer |

Les `requestId` et `creationId` sont corrélés pour ignorer les réponses tardives ; une nouvelle action utilisateur invalide une ancienne demande de session. Le callback asynchrone d’enregistrement conserve aussi son identité d’origine et ne peut pas compléter une sortie remplacée ou réinitialisée. Lors d’une reprise après clôture, un ancien checkpoint sans `render.creationId` rattache le MP4 conservé à sa création Web d’origine, pas à la nouvelle session native vide. Les URI de prévisualisation sont des URL HTTPS locales interceptées par le WebView, tandis que le partage utilise un `FileProvider` privé. La navigation distante est interdite dans la WebView qui porte le pont natif. Pour le MP4 final, le natif revérifie le SHA-256 et l’identifiant déterministe avant lecture ou export, et n’accepte que `vitrine_exports/<UUID>/Film.mp4`. Le rendu publie le MP4 via le dépôt figé, puis clôt la session uniquement après cette publication ; le fallback temporaire de publication est refusé.

## Fusion des assets Android

`android/webview/app/build.gradle.kts` appelle `android/tools/prepare_webview_assets.py` : V17 est la base, puis la copie isolée est superposée. Le résultat est généré sous `app/build/generated/delivery-web-assets/` ; ses pages et scripts sont à la racine (`assets/touch.js`, etc.). La tâche `verifyDeliveryInputs` vérifie cette fusion avant `process*Assets`. Aucun source V17 ou pack n’est modifié.

## Contrats des huit packs

Les questions, clés moteur, indicateurs de champ obligatoire et durées sont générés depuis les JSON de chaque pack du ZIP par :

```bash
python3 drafts/livraison-moteur-reception/android/tools/generate_pack_contracts.py \
  --zip google_drive/LIVRAISON-MOTEUR.zip \
  --old-questions drafts/livraison-moteur-reception/app/suite/questions-v10.js \
  --output-json drafts/livraison-moteur-reception/app/pack-contracts.json \
  --output-js drafts/livraison-moteur-reception/app/pack-contracts.js
```

| Choix écran | `templateId` | Particularités du contrat |
|---|---|---|
| `t1` | `COMMERCE-T1` | captures 8/10/9/11 s ; parties conservées 6/8/7/9 s |
| `t2` | `COMMERCE-T2` | `nom`, `produit`, `prix`, `accroche`, `quartier`, `whatsapp` |
| `t3` | `COMMERCE-T3` | `demonstration` ; `prix` facultatif |
| `t4` | `COMMERCE-T4` | `commerce`, `habituel`, `promo`, `fin`, `localisation` ; `fin` facultatif dans l’UI mais clé requise par le schéma |
| `r1` | `RESTAURATION-T1` | `accroche` facultative |
| `r2` | `RESTAURATION-T2` | `accroche` facultative |
| `r3` | `RESTAURATION-T3` | `accroche` facultative |
| `r4` | **`RESTAURATION-T5`** | `offre`, `contenu` ; ne jamais convertir en `RESTAURATION-T4` |

Les identifiants WebView restent ceux des pages (`q-nom`, `q-produit`, etc.) ; la table de correspondance est dans `app/pack-contracts.json`. Les durées 6/8/7/9 s de l’activité de preuve ne sont pas une règle universelle.

## Vérifications locales

- `node drafts/livraison-moteur-reception/tests/contract.test.cjs`
- `node drafts/livraison-moteur-reception/tests/smoke.test.cjs`
- `node drafts/livraison-moteur-reception/tests/pack-contract.test.cjs`
- `node drafts/livraison-moteur-reception/tests/scroll-back.test.cjs`
- `python3 drafts/livraison-moteur-reception/android/tools/verify_exact_reference_sources.py --repo . --require-tracked`
- `python3 drafts/livraison-moteur-reception/android/tools/verify_frozen_inputs.py --repo . --zip google_drive/LIVRAISON-MOTEUR.zip`
- `cd drafts/livraison-moteur-reception && sha256sum -c SOURCE_MANIFEST.sha256`
- `cd drafts/livraison-moteur-reception/android/assets-runtime && sha256sum -c ../RUNTIME_MANIFEST.sha256`

Le manifeste WebView est normalisé à 465 fichiers, dont les quatre nouveaux fichiers de contrat/transport/test. Le manifeste runtime couvre 52 fichiers. Les deux JAR et l’archive source ont leurs empreintes dans `android/`.

## Compilation CI demandée

Le workflow de livraison est prévu pour vérifier le suivi Git et les SHA-256, compiler `assembleDebug assembleRelease` pour `apk-preuve` et `webview`, puis signer les deux APK Release avec une clé temporaire générée et supprimée sur le runner. **Aucun nouveau run GitHub n’a été exécuté sur ce worktree dans cette passe** ; un ancien run `SUCCESS` ne prouve pas les modifications locales. Les artefacts attendus sont `livraison-moteur-preuve-<run_id>` et `livraison-moteur-application-<run_id>`.

## Limites à valider sur appareil

Permissions, appel pendant la capture, quitter/reprendre, relecture WebView des URL locales et partage FileProvider, lecture native, déchiffrement des coffres musicaux, rendu complet, enregistrement/partage et idempotence du crédit restent à tester sur téléphone. Le registre de crédits est local et de démonstration ; il ne représente pas un paiement réel.
