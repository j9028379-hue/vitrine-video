# 23 — Matrice des 29 routes V10 et de leurs équivalences V17

> Source de vérité: `vitrine-video-app/src/main/assets/mockup/v10/v10-screen-registry.js` et `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` au checkout `7f8710aaacc785c276b3d6709f16c94b1acdb647`. L’ordre ci-dessous est celui du registre V10, pas l’ordre lexical des fichiers.

## Routes V10 → V17
**Niveaux de preuve obligatoires pour ce livrable:**

- `CURRENT_SOURCE_PROOF` — le code, l’asset, le registre ou le hash nommé est présent dans le checkout courant.
- `CONTRACT_ONLY` — la valeur est déclarée par un contrat, manifeste, bridge ou test; aucune exécution n’est déduite.
- `ANDROID_DEVICE_UNPROVEN` — le parcours WebView, CameraX, rendu, stockage ou callback Android n’a pas été exécuté sur appareil/émulateur dans cette passe.
- `PRODUCTION_UNPROVEN` — aucun paiement réel, entitlement serveur, déploiement ou livraison externe n’est prouvé.

| # | Route/ID V10 | Sortie V10 | Page V17 équivalente | ID V17 observé | Restauration / normalisation | Nature de l’équivalence | Écart à accepter | Niveaux de preuve |
|---:|---|---|---|---|---|---|---|---|
| 1 | `s-splash` | s-lang | — | `—` | boot V17 → `etapes/index.html?ecran=langue&lang=fr` | ABSENT / boot placeholder | Le registre V10 garde un splash; le document V17 n’expose pas de page splash distincte. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 2 | `s-lang` | s-intro | `etapes/index.html?ecran=langue` | `s-lang` | normal + restore | DIRECT | Correspondance page/query et bridge. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 3 | `s-intro` | s-lang<br>s-sector | `etapes/index.html?ecran=accueil` | `s-intro` | normal + restore | DIRECT | Correspondance page/query et bridge. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 4 | `s-sector` | s-intro<br>s-presentation-commerce<br>s-specialty<br>s-presentation-resto | `parcours/index.html?ecran=secteurs` | `s-sector` | normal + restore | DIRECT | Correspondance page/query et bridge. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 5 | `s-presentation-commerce` | s-sector<br>s-formats-commerce | `presentations/index.html?ecran=commerce` | `s-presentation-commerce` | normal + restore | DIRECT | Correspondance page/query et bridge. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 6 | `s-formats-commerce` | s-presentation-commerce<br>s-montre | `formats/index.html?secteur=commerce` | `s-formats-commerce` | normal + restore | DIRECT | Les quatre choix t1–t4 sont conservés. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 7 | `s-presentation-resto` | s-sector<br>s-formats-resto | `presentations/index.html?ecran=restauration` | `s-presentation-resto` | normal + restore | DIRECT | Correspondance page/query et bridge. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 8 | `s-formats-resto` | s-presentation-resto<br>s-montre | `formats/index.html?secteur=restauration` | `s-formats-resto` | normal + restore | DIRECT | r4 résout vers RESTAURATION-T5. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 9 | `s-specialty` | s-sector<br>s-presentation-beaute | `parcours/index.html?ecran=specialites` | `s-specialty` | normal + restore | DIRECT | La spécialité est portée par state.specialty. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 10 | `s-presentation-beaute` | s-specialty<br>s-formats-beaute | `presentations/index.html?ecran=<coiffeur / coiffeuse / estheticienne>` | `s-presentation-beaute` | normal + restore | PARAMÉTRÉ | Une page, trois variantes naturelles; le bridge choisit la spécialité. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 11 | `s-formats-beaute` | s-presentation-beaute<br>s-montre | `parcours/index.html?ecran=formats-beaute&specialite=<id>` | `s-formats-beaute` | normal + restore | PARAMÉTRÉ | Une page pour b1/b2/b4, portée par spécialité. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 12 | `s-montre` | s-formats-commerce<br>s-formats-resto<br>s-formats-beaute<br>s-questions | `index.html?format=<format>&specialite=<id>` | `s-montre` | normal + restore | DIRECT / shell | Le root V17 est la composition de montre; ses médias sont encore un aperçu WebView. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 13 | `s-questions` | s-montre<br>s-guide-intro | `suite/index.html?ecran=questions&format=<format>` | `s-questions` | normal + restore | DIRECT | Les réponses sont remises au host via saveResponses. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 14 | `s-guide-intro` | s-questions<br>s-capture | `avant-tournage/guide-intro.html?format=...&scene=...` | `s-guide-intro` | normal + restore | DIRECT | Guide avant CameraX. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 15 | `s-film-intro` | s-capture | `avant-tournage/parle-fort.html?format=...&scene=...` | `s-film-intro` | normal | DIRECT / natif | Route pré-caméra présente; la capture réelle passe ensuite par CameraX. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 16 | `s-capture` | s-guide-intro<br>s-film-intro<br>s-loading<br>s-result | `scenes/guide.html?format=...&scene=...` + overlay CameraX | `s-capture` | normal + restore | DIRECT / natif | La page donne le guide; Android ouvre la caméra et la revue native. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 17 | `s-loading` | s-result<br>s-no-network | `suite/index.html?ecran=chargement` + `OverlayState.RENDERING` | `s-loading` | normal | OVERLAY | La progression réelle vient du moteur natif; la page ne fabrique pas de pourcentage. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 18 | `s-result` | s-abonnement<br>s-formats-commerce<br>s-formats-resto<br>s-formats-beaute | `resultat/index.html` + overlay final privé | `s-result` | normal + restore | DIRECT / natif | Le résultat exige un MP4 vérifié et une URI app-owned. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 19 | `s-abonnement` | s-result<br>s-pays | `etapes/index.html?ecran=abonnement` | `s-abonnement` | normal + restore | DIRECT / test | L’abonnement est une simulation locale. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 20 | `s-pays` | s-abonnement<br>s-abo-choix | `pays/index.html` | `s-pays` | normal + restore | DIRECT / test | Les pays et prix sont une grille statique de test. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 21 | `s-abo-choix` | s-pays<br>s-payer<br>s-active-express<br>s-active-pro | `pass/index.html?country=<code>` | `s-pass` | normal (alias) | REGROUPÉ | V17 appelle cet écran s-pass; le registre V10 l’appelle s-abo-choix. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 22 | `s-payer` | s-abo-choix<br>s-active-express<br>s-active-pro<br>s-echec | `pass/index.html` → `payment.request` | `s-pass` | normal (alias) | REGROUPÉ / test | Il n’existe pas de page V17 payer distincte; pay-now/pay-later ne sont pas un checkout. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 23 | `s-active-express` | s-result-express | `etapes/index.html?ecran=actif-express` | `s-active-express` | normal + restore | DIRECT / test | Activation locale du Pass Express. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 24 | `s-active-pro` | s-result-pro | `etapes/index.html?ecran=actif-pro` | `s-active-pro` | normal + restore | DIRECT / test | Activation locale du Pass Pro. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 25 | `s-echec` | s-abonnement<br>s-result | `suite/index.html?ecran=echec` | `s-echec` | normal | DIRECT / restore gap | screenForLocation le reconnaît; routeForScreen/RESTORABLE_SCREENS ne le restaurent pas comme écran persistant. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| 26 | `s-result-express` | s-fin-abo<br>s-formats-commerce<br>s-formats-resto<br>s-formats-beaute | `resultat/index.html?mode=express` (support JS) | `s-result` | normal (collapsed) | REGROUPÉ | Le bridge normalise la page vers s-result; pas d’ID persistant result-express. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 27 | `s-result-pro` | s-fin-abo<br>s-formats-commerce<br>s-formats-resto<br>s-formats-beaute | `resultat/index.html?mode=pro` (support JS) | `s-result` | normal (collapsed) | REGROUPÉ | Le bridge normalise la page vers s-result; pas d’ID persistant result-pro. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 28 | `s-fin-abo` | s-abonnement<br>s-formats-commerce<br>s-formats-resto<br>s-formats-beaute | `etapes/index.html?ecran=expire` (plus proche) | `s-expire` | normal (alias) | ADAPTÉ / partiel | V17 a s-expire, mais cette page ne reprend pas les actions de sortie privées de V10. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| 29 | `s-no-network` | s-result<br>s-abonnement | `etapes/index.html?ecran=hors-ligne` | `s-no-network` | normal + restore | DIRECT / test | L’état offline vient de la vérification réseau native. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |

## IDs V17 supplémentaires ou normalisés

| ID V17 | Page / rôle | Relation aux 29 IDs V10 | Point de vigilance | Niveaux de preuve |
|---|---|---|---|---|
| `s-pass` | `pass/index.html` | Alias de `s-abo-choix` et `s-payer`. | Ne pas compter `s-pass` comme un 30e écran V10. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN`<br>`PRODUCTION_UNPROVEN` |
| `s-expire` | `etapes/index.html?ecran=expire` | Plus proche de `s-fin-abo`. | La page V17 ne reproduit pas toutes les actions privées de fin d’abonnement V10. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |
| `s-review` | `previsualisation/vue.html` | Revue native/WebView intermédiaire incluse sémantiquement dans `s-capture` côté V10. | Le restore Android convertit explicitement `s-review` en `s-capture`; il ne restaure pas un lecteur de revue actif. | `CURRENT_SOURCE_PROOF`<br>`CONTRACT_ONLY`<br>`ANDROID_DEVICE_UNPROVEN` |

## Ordre de navigation confirmé

```text
s-lang → s-intro → s-sector
  ├─ commerce → s-presentation-commerce → s-formats-commerce
  ├─ restauration → s-presentation-resto → s-formats-resto
  └─ beauté → s-specialty → s-presentation-beaute → s-formats-beaute
      → s-montre → s-questions → s-guide-intro → s-capture
      → CameraX/revue → s-loading → s-result
Pass/test: s-abonnement → s-pays → s-pass → s-active-express|s-active-pro
erreurs: s-echec | s-no-network | s-expire
```

`s-splash` n’est pas chargé par `MainActivity`: l’URL d’entrée Android est `etapes/index.html?ecran=langue&lang=fr`. Cette différence n’est pas masquée par une fausse page V17. **Niveaux:** `CURRENT_SOURCE_PROOF` · `CONTRACT_ONLY` · `ANDROID_DEVICE_UNPROVEN`.
