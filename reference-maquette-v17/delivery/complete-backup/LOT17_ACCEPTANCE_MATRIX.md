# Lot 17 — matrice de réception

**Statut : front-end amélioré et testé en simulation, pas de réception Android ni d'affirmation de livraison définitive.** Les moteurs et classes natives n'ont pas été modifiés.

| Exigence | Résultat et niveau de preuve |
|---|---|
| Base et parcours réel | HEAD de départ `9f281544d394847d0e49bbda706ca2fd1f668d39`, entrée WebView confirmés statiquement. |
| IDs de quatre prises / rendu | Correction et tests de transitions en jsdom : succès. Validation native et IDs réels sur appareil non exécutés. Voir `LOT17_CAPTURE_ID_CONTINUITY.md`. |
| Caméra / reprise / revue | Frontière native confirmée par lecture du code ; aucun enregistrement, visionnage ou reprise CameraX réel. |
| Retours | 42 contrôles Chromium, y compris flèche vs appel de retour, dialogues, quatre scènes et insets simulés. Geste et bouton Android non testés ; petite fenêtre avant script non démontrée. |
| 11 formulaires | 11 parcours Chromium avec réponses de test, allers/retours et conservation ; 31 contrôles jsdom couvrent aussi les IDs/aliases. Pas de processus Android interrompu. |
| Accueil et voix | Associations officielles inchangées ; 4 fichiers effectivement lus en Chromium headless, fin/réécoute sur Blob des mêmes octets. Pas de nouvelle écoute humaine ni test audio Android. |
| Mode exemple / revue | Badge d'exemple dans la scène web ; exclusivité média revue testée avec états simulés. Aucun faux média ou chemin interne affiché par le résultat web testé. |
| « ,N » et libellés hérités | Aucun des deux libellés exacts trouvés dans les sources V17 ; texte `,N` non vu dans les scènes Chromium. L'origine d'un éventuel affichage sur appareil n'est pas établie ; non déclaré corrigé. |
| Retrait du compteur | Retiré sur le guide web. **Non conforme à l'échelle de l'application** : `MainActivity` affiche encore `Scène n / 4` dans les overlays caméra et revue ; Kotlin interdit de modification. |
| Insets / responsive | 4 tailles Chromium, insets 24/32 simulés, flèches alignées et absence de débordement horizontal des quatre guides ; pas de preuve sur découpes, clavier ou navigation système réels. |
| Résultat / export / partage | Retry web et masquage des erreurs techniques testés en jsdom. Pas de lecture d'URI privée, export MediaStore, partage ou livraison testés sur appareil. Une exception caméra native peut être affichée brute. |
| Crédits / offres | Source native : 3 crédits de test et déverrouillage par vidéo ; comportement non exécuté sur Android. Express 500 / Pro 3 000 FCFA dans la grille existante ; pas d'activation native Boutique, aucune inventée. |
| Paiement | Anti-double clic, annulation et erreur simulés ; `LocalTestEntitlementStore` n'est pas un paiement réel. |
| Non-régression existante | `npm run test:v17-phase1` : 15 empreintes, 16 dépendances et exécution source ; pas une preuve Android. |
| APK / caméra / Media3 / gestes | Non réalisés, conformément au périmètre front-end demandé. |

Tests complets et captures : `work-evidence/`. Les états simulés n'indiquent pas un succès natif. La sauvegarde Drive antérieure est liée dans le journal des modifications.
