# Lot 17 — correction du parcours « Commencer à filmer »

## Parcours désormais implémenté

Questions complétées → introduction à l’écoute des consignes → écran d’exemple de la scène (avec bouton d’écoute existant) → **COMMENCER À FILMER** → écran « Parle fort » → **Commencer à filmer** → demande `camera.open` de la scène courante au dispatcher natif. La maquette ne crée aucune prise ni caméra fictive. Ce passage par « Parle fort » est appliqué à chacune des quatre scènes ; la scène sélectionnée, la langue, le gabarit et les réponses sont conservés. Le second bouton est protégé contre une seconde demande tant qu’une capture est en attente.

Retour de « Parle fort » vers l’exemple de la même scène ; retour de l’introduction des consignes vers les questions ; autres retours des scènes inchangés. Une réponse caméra et son acceptation restent sous l’autorité du code Android existant. Si Android refuse ou annule, le navigateur n’invente pas de succès.

## Fichiers applicatifs modifiés

- `vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js` : ordre des transitions, retour commun et envoi existant de `camera.open` depuis Parle fort.
- `vitrine-video-app/src/main/assets/mockup/v17/scenes/guide.js` : libellé de l’exemple FR/EN, sans changement d’association vidéo/audio.
- `vitrine-video-app/src/main/assets/mockup/v17/avant-tournage/parle-fort.html` : libellé français du bouton.
- `vitrine-video-app/src/main/assets/mockup/v17/avant-tournage/avant-tournage.js` : libellé anglais et son libellé d’accessibilité.

Aucun fichier audio, image, vidéo, CSS ni Kotlin/Java modifié. Les audios et associations restent ceux précédemment validés. Le commit initial `786b330` et ses tests et documents restent dans l’historique.

## Vérifications exécutées

Journal : `work-evidence/TESTS-PARCOURS-COMMENCER-FILMER.log`. `tools/test_v17_filming_order.cjs` couvre les quatre scènes en français et anglais : pas de caméra sur le premier bouton, retour de Parle fort vers la même scène, source audio inchangée, un seul `camera.open` pour deux clics, identifiant de demande, numéro de scène, réponses et langue. Autres tests relancés : continuité des quatre identifiants, 42 contrôles de retours/alignement, 11 formulaires, quatre lectures audio, masquage d’erreurs dans les cas couverts, intégration jsdom et contrat source. Le test de l’aperçu vérifie qu’il ne prétend pas ouvrir la caméra.

Les tests de retour/formulaire/aperçu existants sont adaptés au nouvel ordre sans supprimer leur couverture ; les journaux précédents restent conservés. Toutes les interactions natives des nouveaux tests sont simulées. Aucun appareil, WebView Android, caméra CameraX, moteur de montage, export ni partage réels n’ont été testés. L’absence de chemin interne est vérifiée sur les cas testés, pas démontrée pour toutes les surfaces natives.

## Limite non résolue : Retour Android avant JavaScript

Le comportement `EXIT_APP` avant l’installation du callback est reproduit par `tools/test_v17_back_boot_window.cjs`. Une page web ne peut pas intercepter un événement antérieur à son premier script. La fermeture complète de cette fenêtre exige une coordination de la gestion du retour dans l’hôte natif ; aucune classe ni aucun overlay Kotlin n’a été modifié ici. Le patch ne doit donc pas être présenté comme satisfaisant cette exigence. Le compteur des overlays et l’origine éventuelle de `,N` ne sont pas modifiés.
