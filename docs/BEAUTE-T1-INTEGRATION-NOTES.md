# Beauté T1 — état d'intégration et livraison CI

Les fichiers contractuels de `test-fixtures/beauty-t1-source/T1/` restent la source de vérité. Le parser valide `T1_BEAUTE`, traduit l'identité historique du renderer Web `T2` vers l'unique package/runtime Android `BEAUTE-T1`, conserve les JSON source dans le RenderPlan, et fait converger les sessions Coiffeur, Coiffeuse et Esthéticienne T1 vers le même ZIP. `COMMERCE-T2` reste distinct. Beauté T2/T4 et les autres templates n'ont pas été modifiés dans cette correction.

## Chemin formulaire → job → moteur

- Le formulaire Beauté T1 demande cinq réponses métier : `salon`, `service`, `ville`, `contact`, `prix`. Seuls `salon` et `service` sont obligatoires. Les trois champs facultatifs demeurent vides si le commerçant ne les renseigne pas.
- Le DOM partagé est converti en ces clés contractuelles avant persistance. `demonstration` n'est pas une question Beauté; si une ancienne session contient cette clé, elle est supprimée et acceptée uniquement comme alias de repli vers `service`, sans écraser une réponse `service` explicite.
- Le test d'intégration traverse le mapping UI, le ZIP partagé, `TemplateJobAssembler`, `merchant_payload` et `RenderRequest`. Il vérifie les quatre captures S1–S4 et douze plans P01–P12.
- Une nouvelle création ne pré-sélectionne plus b1. Le choix du gabarit reste explicite. L'image d'accueil française utilise la référence entière en `contain`; le CTA déjà inclus dans la référence n'est pas repeint, son bouton hôte sert seulement de zone tactile invisible. Les variables Android haut/bas/clavier continuent d'être propagées vers la WebView.
- Les vitesses, raccords, géométries et calques restent pilotés par le RenderPlan et le moteur universel; aucun traitement spécial de rendu par spécialité n'a été ajouté.

## Profil musical T1 — blocage de source, aucune substitution faite

La recette et le catalogue dans `ingenierie/afrobeat.json`, `ingenierie/recette-sonore.json` et `audio/catalogue-reference.json` identifient les pistes et leurs SHA-256 sources MP3 :

- `fma-279236`: `b0996cc536147f63826b3f553b40d0d3b31a4153493314328aba91f6a3192b73`
- `fma-279237`: `266685af0cb09f076f1b5815b640e61db3426796df113e90122e5097021589f1`
- `fma-279239`: `e4b9a4b972f48a1060624bee6bf7e63e09fb718c7dcc76001b81dd28e3a4eff4`
- `fma-265362`: `2fd9095484f813ae5fd78426b61f70f3fdc8633e58935d01d95be3d99dc1e3a7`

Ces fichiers audio originaux ne sont pas présents dans le dépôt, les fixtures T1 ou le ZIP. Le ZIP ne contient que quatre MP4 de référence, dont les hashes `38faa76f…`, `a67453bb…`, `8c746e07…`, `31346ad2…` valident les médias référentiels, pas les pistes MP3. Aucun MP4 n'a été transformé en musique ni aucun MP3 de hash différent substitué. Le plan JSON source conserve donc son état `no_stream`; le parser Android active séparément la conservation des pistes audio réelles des captures CameraX lorsqu'elles en contiennent, sans créer de musique de fond. Les contrôles d'audibilité/stéréo 48 kHz/clipping du mix final restent bloqués avec le raccordement musical. Les attributions prévues sont CC BY 4.0; le statut Content ID demeure non vérifié. Il faut fournir les quatre MP3 authentiques concordant avec les hashes ci-dessus pour achever cette partie sans falsifier la recette.

## Validation GitHub Actions

Sur le commit `0c904c24315db2c27d48c0980cb142adec393923`, workflow `Vitrine Video CI`, run `47319696645` : 172 tests JVM réussis, compilation Debug et Release réussie, contrôles d'intégrité/signature et audit APK réussis, contrôles Commerce T2 et Restauration T2/T3/T5 réussis. Les jobs indépendants de rendu synthétique et de transfert APK ont réussi. Le job émulateur a échoué; il reste non bloquant et ne remplace pas l'essai physique du fondateur.

L'artefact `release-apk-transfer` a été publié par ce run. La Release CI utilise la signature de vérification, pas une signature de production Play Store. L'APK livré par ce run ne contient pas le raccordement musical T1 demandé et ne doit donc pas être présenté comme la livraison finale complète de la mission.
