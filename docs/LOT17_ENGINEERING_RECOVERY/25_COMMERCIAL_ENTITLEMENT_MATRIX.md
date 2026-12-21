# 25 — Matrice commerciale: crédits, Pass, paiement et simulations

> Source: `LocalTestEntitlementStore.kt`, `MainActivity.kt`, `android-v17-bridge.js`, `pays/prices.js`, au checkout `7f8710aaacc785c276b3d6709f16c94b1acdb647`. Cette matrice décrit une **simulation locale de candidat/test**; elle ne qualifie ni paiement réel, ni entitlement serveur, ni livraison WhatsApp.
**Niveaux de preuve obligatoires pour ce livrable:**

- `CURRENT_SOURCE_PROOF` — le code, l’asset, le registre ou le hash nommé est présent dans le checkout courant.
- `CONTRACT_ONLY` — la valeur est déclarée par un contrat, manifeste, bridge ou test; aucune exécution n’est déduite.
- `ANDROID_DEVICE_UNPROVEN` — le parcours WebView, CameraX, rendu, stockage ou callback Android n’a pas été exécuté sur appareil/émulateur dans cette passe.
- `PRODUCTION_UNPROVEN` — aucun paiement réel, entitlement serveur, déploiement ou livraison externe n’est prouvé.

## États et droits déclarés

| État / produit | Valeur source | Ce qui peut être réservé | Ce qui débite / libère | Écran/route | Qualification | Niveaux de preuve |
|---|---|---|---|---|---|---|
| Crédits cadeaux | 3 au premier état; `resetGiftCredits()` remet 3 dans le build candidat. | Un output vidéo distinct via `export.save` ou `share.whatsapp`; Save et Share du même `videoId` partagent une réservation. | Le succès du premier output unique consomme 1; échec, annulation, offline ou chooser inconnu libèrent sans débit. Une vidéo déjà déverrouillée est ensuite gratuite. | résultat → actions natives | **Local/test-only**, persistance fichier privé. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| Pass Express | 6 opérations de sortie pendant 24 heures simulées; activation `pass=express`. | Nouveaux `videoId` tant que le Pass est actif; réservation source `express`. | Succès d’un output unique consomme une opération Express; les reprises sur le même `videoId` sont gratuites. Expiration déterminée par horloge accélérée ×60. | `s-abo-choix`/`s-pass` → `s-active-express` | **Simulation**, pas de souscription. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| Pass Pro | Opérations illimitées pendant 30 jours simulés; activation `pass=pro`. | Outputs distincts pendant l’expiration; source `pro`. | Aucun débit cadeau pour un output réservé sous Pro; expiration locale. | `s-abo-choix`/`s-pass` → `s-active-pro` | **Simulation**, pas de souscription. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| Sans crédit / Pass expiré | `beginOutput()` renvoie `no_credit`; snapshot expose `expiredPass`. | Aucun Save/Share nouveau. | Aucun crédit consommé. Le bridge oriente vers `pays/index.html`; la variante `s-expire` existe dans V17 mais ne remplace pas toutes les surfaces V10. | `s-no-network`, `s-expire`, `s-abonnement` selon le chemin | **Comportement local déclaré.** | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |

## Actions et corrélation

| Action host | Préconditions vérifiées | Effet local | Réponse UI | Ce que cela ne prouve pas | Niveaux de preuve |
|---|---|---|---|---|---|
| `render.prepare` | 4 scènes ordonnées, IDs correspondant à la session native, render vérifié avant `ready`. | Produit un MP4 privé dans `files/vitrine_exports/<creation_id>/`; n’indexe pas automatiquement MediaStore. | `pending/rendering/ready/error`; progression monotone 0–99 puis ready/error. | Aucun rendu Media3/OpenGL sur appareil dans cet audit. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| `export.save` | `videoId` égal au dernier MP4 privé; réservation locale; état réseau validé. | Copie MediaStore ou destination Document; taille/read-back vérifiés avant succès. | pending/success/error; crédit finalisé seulement après vérification. | Pas de test de stockage Android effectué ici. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| `share.whatsapp` | Même `videoId`; réservation locale; état réseau validé; URI FileProvider. | Ouvre un chooser Android générique `ACTION_SEND` avec `video/mp4`; callback reçoit le composant choisi. | ouverture / selected / unknown / failed; `selected` n’est qu’un hand-off. | Ne prouve ni qu’un paquet WhatsApp a été choisi, ni la livraison ou la lecture par le destinataire. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| `payment.request` | `pass` strictement `express` ou `pro`, `requestId` corrélé. | `LocalTestEntitlementStore.activatePass()` écrit le Pass/expiration simulé. | success/error/cancelled; succès navigue vers active-express/pro. | Pas de carte, Mobile Money, serveur, reçu, remboursement ou synchronisation. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |

## Grille de prix affichée par le mockup

> Les nombres ci-dessous sont ceux de `window.vitrinePrices`; ils sont choisis localement par devise après sélection du pays. Le commentaire du fichier dit explicitement que la source réelle doit venir de l’hôte.

| Code | Pays affiché FR | Devise | Express | Pro | Niveaux de preuve |
|---|---|---|---:|---:|---|
| NG | Nigeria | NGN | 1150 | 6800 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| GH | Ghana | GHS | 10 | 60 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| BJ | Bénin | XOF | 500 | 3000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| BF | Burkina Faso | XOF | 500 | 3000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| CI | Côte d’Ivoire | XOF | 500 | 3000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| NE | Niger | XOF | 500 | 3000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| SN | Sénégal | XOF | 500 | 3000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| TG | Togo | XOF | 500 | 3000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| ML | Mali | XOF | 500 | 3000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| CM | Cameroun | XAF | 500 | 3000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| KE | Kenya | KES | 110 | 650 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| RW | Rwanda | RWF | 1250 | 7350 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| UG | Ouganda | UGX | 3500 | 21000 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| TZ | Tanzanie | TZS | 2200 | 13300 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| ZA | Afrique du Sud | ZAR | 15 | 90 | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |

## Claims admissibles / non admissibles

| Claim | Admissible au checkout courant ? | Pourquoi | Niveaux de preuve |
|---|---|---|---|
| « La page affiche trois crédits test gratuits » | **Oui, statique/code.** | Valeur initiale et badge test sont dans le code. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY` |
| « Un unique output vidéo partage Save/Share et ne débite qu’une fois » | **Oui, contrat source + tests existants inspectés.** | `videoReservations`, `unlockedVideos`, `finishOperation`; pas de nouveau run Android ici. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| « Un Pass Express/Pro a été acheté » | **Non.** | Activation locale candidate uniquement. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| « La vidéo a été livrée sur WhatsApp » | **Non.** | Le chooser signale au mieux un composant choisi; le code le dit lui-même. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |
| « Les prix sont une tarification commerciale au Bénin ou ailleurs » | **Non.** | Ce sont des valeurs statiques de test, sans backend ni conversion dynamique. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`PRODUCTION_UNPROVEN` |

## Conditions pour lever le blocage commercial

1. Définir un fournisseur de paiement réel, une API d’entitlement signée, les reçus, l’idempotence, les remboursements, l’expiration serveur et le mode hors ligne.
2. Remplacer la source de prix de démonstration par une configuration versionnée et approuvée; couvrir les devises, taxes, arrondis et pays autorisés.
3. Tester sur appareil Save MediaStore, DocumentProvider, annulation chooser, sélection WhatsApp et reprise après processus tué; séparer « hand-off » et « delivery receipt ».
4. Conserver le ledger local uniquement comme fixture de test; ne pas le présenter comme la facturation de production.
