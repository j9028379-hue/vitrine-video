# Mission B V1.7 — architecture de rotation implémentée

**Calibration : 2026-11-25.** Aucun build, APK/AAB, installation Android ou workflow de compilation n'a été déclenché.

## Découplage

- `targetTemplateId` reste l'identité métier sélectionnée. `TemplateFormSpec`, les réponses et les quatre prises proviennent toujours du package cible.
- `sourceStyleTemplateId` est uniquement la provenance de la recette de montage.
- `montageProfileId` est dérivé du hash du plan réel et les doublons de plan sont dédupliqués.
- `adapterId` est versionné et produit un `CompatibilityReport`; un profil incompatible est exclu, jamais répété pour remplir un quota.
- `creationId`, `requestId`, `rotationReservationId`, `musicTrackId` et les quatre `fourValidatedTakeIds` sont portés séparément par `RenderRequest`, `RenderPlan` et le résultat d'audit.

## Composants

| Composant | Implémentation | Règle de sûreté |
|---|---|---|
| `SemanticAnswerMapper` | `engine/rotation/SemanticAnswerMapper.kt` | rôles optionnels issus uniquement des clés réelles du formulaire cible |
| `MontageProfileRegistry` | `engine/rotation/MontageProfiles.kt` | plans extraits de packages vérifiés, hashés et dédupliqués |
| `TemplateMontageCompatibilityRegistry` | même fichier | slot natif en premier; matrice et causes d'exclusion |
| `UniversalMontageAdapter` | même fichier | ne crée ni scène, ni réponse, ni effet, ni asset; omet seulement un bloc optionnel ou exclut |
| `MusicCatalogueRegistry` | `engine/rotation/MusicCatalogueRegistry.kt` | intersection par SHA entre le profil audio approuvé du package et le catalogue global réel |
| `RenderRotationCoordinator` | `engine/rotation/RenderRotationCoordinator.kt` | curseurs montage/musique indépendants, déterministes, réservés par création |
| stockage durable | `engine/rotation/RotationStateStore.kt` | SQLite target-scoped, reservations persistantes, commit combiné exactly-once |

Le fallback `SharedMusicRotationStore` a également été étendu à des tables `targetTemplateId + creationId`; les rendus de packages passent par le coordinateur combiné.

## Couverture mesurée et blocage honnête

L'inventaire réel contient 11 plans de packages et 11 empreintes distinctes. Au moment de la calibration, le seul profil prouvé compatible par cible est le plan natif. Les adaptateurs conservateurs refusent notamment une timeline/capacité/asset/role non démontrée. Le moteur ne fabrique donc pas les profils 2..12 : il renvoie `MONTAGE_ROTATION_12_COVERAGE_BLOCKED` et écrit `montage-rotation-coverage-block.json` avec le nombre, la matrice, les causes et les options.

Cette limite n'est pas déclarée comme une couverture de 12. Pour débloquer, il faut ajouter ou valider des recettes réelles distinctes et versionnées, puis fournir les assets/capacités déjà supportés nécessaires; aucune combinaison artificielle n'est admissible.

## Réservation et commit

1. Le package cible et ses réponses sont assemblés; un `requestId` est distinct pour chaque tentative.
2. `MontageProfileRegistry` et `MusicCatalogueRegistry` construisent les listes stables.
3. SQLite réserve le slot courant par `targetTemplateId + creationId`; un retry récupère la même réservation, même avec un nouveau `requestId`.
4. L'échec ou l'annulation avant succès supprime uniquement la réservation; le curseur ne bouge pas.
5. `Media3RenderPipeline` puis `PostRenderVerifier` produisent et vérifient le MP4.
6. Les fichiers MP4, audit, contrôle et résultat sont enregistrés avant le commit SQLite combiné des deux curseurs.
7. Une livraison déjà enregistrée par `targetTemplateId + creationId` rend le callback idempotent; un nouveau rendu utilise l'index suivant, avec retour modulo à 1.

La transaction SQLite ne rend pas un `rename` de fichier multi-volume atomique. La limitation est documentée par l'ordre strict « fichiers vérifiés puis commit » et par le journal `vv_rotation_delivery`; une reprise process-death complète devra être validée sur Android avant toute déclaration exactly-once plus large.

## Musique réelle

Le catalogue global mesuré déclare 30 pistes et 31 versions. Le pool cible ne prend une version que si son SHA correspond à une piste `AudioProfileSpec.approvedNumbers` du package, qu'une licence est présente et que la durée jouable couvre le plan. Le nombre de pistes n'est pas hardcodé par le moteur.

## Crédit TEST_ONLY

`LocalTestEntitlementStore.acceptOutput` accepte et débite atomiquement le premier Share/Save d'un `videoId` avant l'ouverture du chooser ou la livraison. L'opération est journalisée comme terminée; les callbacks de succès/échec ne peuvent pas redébiter ni restituer silencieusement le crédit. Un même `videoId` reste déverrouillé pour les actions suivantes. Les droits Express/Pro et le stockage commercial restent locaux `TEST_ONLY`.
