# Présentation et carte audio — Lot 17

Le fondateur a déclaré les voix et associations existantes écoutées et validées. Aucun MP3, aucune voix, aucune association audio n'a été changé ; aucune nouvelle approbation sonore n'est demandée.

| Moment | Source et rôle | Commande / observation |
|---|---|---|
| Accueil FR | `etapes/assets/vo-accueil-presentation.mp3` | Appelé explicitement par `etapes/etapes.js`, bouton d'écoute de présentation ; SHA-256 `6ed663bc807851a95fc12b8de910cf0d6af717c369dde07aecf5b407fcf49bbc` |
| Accueil EN | `etapes/assets/vo-accueil-presentation-en.mp3` | Même association par `setupAudio` ; SHA-256 `634efa568cebb2760467b24863ef38c8134c6c01041fc3d66be7a46e6844d7d1` |
| Présentations secteur | `presentations/presentation.js` et ses ressources existantes | Pas de remplacement par un MP3 choisi au hasard |
| Conseils S1–S4 | `scenes/donnees-scenes.js` → `scenes/guide.js` ; correspondance format/spécialité/langue et numéro de scène | « ÉCOUTER LES CONSIGNES », pause, reprise, ±10 s, fin/réécoute ; la vidéo pédagogique est muette |
| Récapitulatif revue S1 FR/EN | `previsualisation/audio/vo-recap-scene1.mp3`, `previsualisation/audio/en/vo-recap-scene1.mp3` | Revue web : « ÉCOUTE L’AUDIO » ; revue native : bouton natif, vidéo en pause quand l'audio est lancé |
| Autres revues web | `scenes/donnees-scenes.js` | Utilise la consigne associée sans substitution de voix |

Le texte d'accueil présente maintenant brièvement les questions, les quatre scènes guidées et la publicité assemblée. La ressource audio officielle déjà associée à l'accueil est conservée ; nous n'inventons ni transcription ni nouvelle voix. Le registre `docs/LOT17_ENGINEERING_RECOVERY/20_VOICEOVER_AND_PEDAGOGICAL_VIDEO_REGISTRY.md` recense les ressources ; une présence physique seule n'établit pas une association.

**Tests :** `node tools/test_v17_audio_browser.cjs` a lu les MP3 réellement référencés en Chromium headless pour t1 FR/EN, b1 esthétique FR et r4 FR : lecture, pause, reprise, fin et réécoute. Le serveur local ne gérant pas HTTP Range, la fin a été testée sur un Blob contenant exactement les octets du fichier référencé ; aucun média du dépôt n'a été modifié. `node tools/test_v17_review_audio.cjs` vérifie l'exclusivité en jsdom avec états média simulés. Ni écoute humaine supplémentaire, ni lecture sur Android ne sont revendiquées.
