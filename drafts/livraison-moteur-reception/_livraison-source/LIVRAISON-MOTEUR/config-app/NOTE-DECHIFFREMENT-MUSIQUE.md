# NOTE-DECHIFFREMENT-MUSIQUE.md — coffres `.mp3.vault` : ce qui est livré et ce qui reste inconnu

## Ce qui est livré (aucune clé à gérer côté hôte)

1. **Les 20 coffres** chiffrés + leurs `library.json` (IV par piste, SHA-256 attendu, taille) — dans
   `assets-runtime/music/<PACK>/<VERSION>/`.
2. **Les classes de déchiffrement, DANS `vitrine-engine.jar`** (rien à copier, rien à écrire) :
   - `com.vitrinevideo.engine.security.ProtectedResourceVault` — gère la **clé via
     AndroidKeyStore** : `ANDROID_KEYSTORE = "AndroidKeyStore"`, génération
     `KeyGenParameterSpec… setBlockModes("GCM").setEncryptionPaddings("NoPadding").setKeySize(256)`
     [OBS lignes 46 et 210].
   - `com.vitrinevideo.engine.security.InternalMusicLibrary` — vérifie
     `cipher == "HMAC_SHA256_CTR_V1"` [OBS :384], vérifie le SHA-256 du coffre avant usage
     (`"SHA-256 du coffre invalide pour #N"` [OBS :396]), déchiffre via `HmacSHA256` + `SecretKeySpec`
     [OBS :481-482].

→ **L'app hôte n'a AUCUNE clé à fournir** : elle appelle simplement `renderZipPackage`/`renderPackage`
et le moteur déchiffre tout seul au moment de l'étape AUDIO_DECODE.

## Le risque honnête — statut [?]

La clé de déchiffrement est **dérivée au runtime** par le moteur (AndroidKeyStore). La **dérivation
exacte** (alias, lien avec le nom de package ou la signature APK d'origine) est dans le bytecode de
`ProtectedResourceVault` et n'a pas été entièrement décompilée ni testée ici.

**Deux scénarios possibles sur appareil :**
- ✅ la clé se régénère/dérive correctement dans la nouvelle app → les coffres s'ouvrent ;
- ❌ la dérivation est liée au package/signature d'origine → exception (Keystore, HMAC) et le rendu
  échoue avec un `RenderError` à l'étape AUDIO_DECODE.

**C'est exactement ce que teste l'APK de preuve** (RESTAURATION-T1 = musique chiffrée).

## Si le test échoue (options, sans modifier le jar)

1. Utiliser en priorité les packs à musique en clair : **COMMERCE-T1, COMMERCE-T3, COMMERCE-T4**
   (MP3 dans le zip du pack, aucune cryptographie).
2. Demander à l'équipe d'origine la procédure de dérivation de clé (ou les MP3 sources — les
   `library.json` contiennent les références Pixabay/FMA d'origine [OBS]).
3. En dernier recours, reconditionner un pack en substituant le coffre par du MP3 clair + mise à jour
   des SHA-256 du `MANIFEST.json` du pack (la structure de catalogue l'attend [DÉD]).

## Ce qu'il ne faut JAMAIS faire

- Ne pas écrire un déchiffreur hors du jar (le sha256 de la ressource est revérifié par le moteur).
- Ne pas modifier les `.vault` ni les `library.json` (règle : « never publish plaintext MP3 »
  [OBS note dans library.json]).
