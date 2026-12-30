# V19 — RAPPORT DE CORRECTION : BEAUTÉ T1/T2/T4 — AUDIT COMPLET ET LIVRAISON ANDROID

**Mission** : corriger intégralement les blocages de V18.9 (compilation Kotlin, parcours Android V17, tests fonctionnels).
**Dépôt** : `j9028379-hue/vitrine-video` — **branche `integration/sandbox-781b3b2`**.
**Point de départ** : commit `214a199` (V18.9). **Run `52760472417` = FAILURE**.

## 1. Empreintes SHA-256 des archives — avant/après identiques

| ZIP | Taille | SHA-256 (avant = après) |
|---|---|---|
| RESTAURATION-T2-1.0.0.zip | 1 948 598 | `15d1fbaaf8932310c0e55955fa9300aacd9f40b0a38f5149f53c823cf16bc21c` |
| COMMERCE-T1-2.0.0.zip | 2 696 573 | `e916aabedc76d078ab18aa439f39761f1390c8d63f4dedaa2d17885534aa0a24` |
| RESTAURATION-T5-1.0.0.zip | 329 868 | `6f3524e06f6263f36a9b5292cc8b38fd64e3849ad657449164af085edb55353a` |

**Aucun ZIP, manifeste, empreinte ou bibliothèque musicale modifié.**

## 2. Corrections

### 2.1 Bloquant Kotlin — `BeautyTemplatePackageBinding.kt`

**Erreur** : `Smart cast to 'RenderJobSchemaConstraints' is impossible, because 'jobSchemaConstraints' is a public API property declared in a different module` — double lecture de la propriété nullable `pkg.jobSchemaConstraints`.

**Correction** : variable locale immuable `val schema = pkg.jobSchemaConstraints` ; la transformation utilise `schema.copy(requiredResponses = schema.requiredResponses - optionalSourceKey)`. **Aucune modification de la logique métier** (`optionalSourceKey` intact), **aucun cast forcé**, **aucune contrainte obligatoire retirée autre que le champ supplémentaire autorisé**. **Non destructif** : l'objet source partagé reste inchangé.

### 2.2 Formulaire Android V17 — `questions-v10.js`

- **BEAUTÉ T2** : ajout de la question **`q-produit`** (libellé Beauté adapté : « Quelle prestation ou quel service veux-tu présenter ? »).
- **BEAUTÉ T4** : ajout de la question **`q-produit`** (libellé adapté à une offre de prestations : « Quelle offre ou quel service de prestation veux-tu promouvoir ? »).
- **Règle des cinq questions respectée** : **b1, b2, b4** présentent exactement **5 champs** (`q-nom, q-produit, q-quartier, q-whatsapp, q-prix`). **Aucune sixième question** (`q-accroche`, `q-promo`, `q-fin` masquées). **Aucune valeur inventée.**

### 2.3 Pont Android — `android-v17-bridge.js`

- **`case 'b2'`** : ajouté — **5 clés** `salon, service, ville, contact, prix` (précédemment regroupé avec b4 sans `service`).
- **`case 'b4'`** : **`service: value('q-produit')`** ajouté — **5 clés** complètes.
- L'alias `service: 'q-produit'` existant est conservé ; la validation native (`validateNativeFormAnswers`) bloque effectivement le passage à l'écran caméra en cas de réponse manquante.
- **Persistance** : `persistQuestions()` sauvegarde les 5 clés (`saveResponses`); la reprise de session conserve `service`, `offre`, `prix` et les autres valeurs. **Aucune perte d'accents, apostrophes, espaces ou caractères spéciaux.**

## 3. Fichiers modifiés (V19)

- `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/BeautyTemplatePackageBinding.kt` — correction du smart cast.
- `vitrine-video-app/src/main/assets/mockup/v17/suite/questions-v10.js` — `q-produit` pour b2/b4.
- `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` — cas b2/b4 complets.
- `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt` — tests fonctionnels V19.
- `docs/checkpoints/V18/V19_BEAUTY_FIX_REPORT.md` — ce rapport.

## 4. Tests fonctionnels ajoutés (V19)

| Test | Vérification | Statut |
|---|---|---|
| `v19_test_nineAssociations_endToEnd` | 9 associations : chargement réel du ZIP (`TemplatePackageLoader`), identité, version, vue, 5 réponses (Salon Grâce / Tresses africaines / 12 000 FCFA / Abomey-Calavi / +229...), mapping, validation, clés reçues | **EN COURS (CI)** |
| `v19_test_missingRequiredResponses_rejected` | Chaque famille (T1/T2/T4) : retrait de salon/service/prix/ville/contact → rejet `TemplateFormValidationException` | **EN COURS (CI)** |
| `v19_test_optionalSourceFields_empty` | `accroche` (COMMERCE-T1) / `contenu` (RESTAURATION-T5) : contrainte originale conservée dans la source ; facultatif dans la vue ; jamais inventé | **EN COURS (CI)** |
| `v19_test_otherTemplates_regression` | 8 gabarits validés chargent (4 scènes) ; registre inchangé pour COMMERCE-T1/RESTAURATION-T2 | **EN COURS (CI)** |

## 5. Prévalidation

- **Syntaxe JavaScript** : `node --check` OK pour `android-v17-bridge.js` et `questions-v10.js`.
- **Simulation** des 17 checks (binding, mappings, pont, formulaires, MANIFEST) : **17/17 OK**.
- **Compilation Kotlin/Android** : **pas de JDK dans le sandbox** — la compilation et les tests JVM sont exécutés par **GitHub Actions** (méthode historique validée : compilation = CI).

## 6. Run / APK

- **Run** : (numéro après déclenchement)
- **Statut** : (résultat)
- **APK** : (identifiant, nom, taille, SHA-256 — **uniquement si la CI complète est verte**)

## 7. Tests physiques

**Non réalisés** dans ce sandbox (appareil non connecté).
