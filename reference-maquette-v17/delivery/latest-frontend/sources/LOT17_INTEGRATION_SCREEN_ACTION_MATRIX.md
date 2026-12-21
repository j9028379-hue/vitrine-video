# Lot 17 — matrice écran / données / actions

> **Actualisation du parcours :** les descriptions antérieures ci-dessous sont conservées à titre historique. L’ordre courant est questions → introduction aux consignes → exemple de la scène et écoute → « Commencer à filmer » → Parle fort → « Commencer à filmer » → demande caméra native. Voir `LOT17_CORRECTION_COMMENCER_FILMER.md`. Le Retour système avant le premier script reste non résolu.


Base de travail : `arena/dd66abee-vitrine-video` à `9f281544d394847d0e49bbda706ca2fd1f668d39`. Entrée réelle `AssetWebViewClient.ENTRY_URL` : `mockup/v17/etapes/index.html?ecran=langue&lang=fr`. Statuts = source et tests front-end, sauf mention contraire ; aucun appareil Android.

| État | Données et action | Pont / rappel / erreurs | Retour et reprise |
|---|---|---|---|
| Langue / accueil | FR/EN ; présentation et écoute officielle | `setLanguage`, `onScreenChanged`; audio d'accueil inchangé | Accueil → langue ; sauvegarde native sous son garde de restauration |
| Secteurs / spécialités | Commerce, Restauration, Beauté ; spécialité seulement si concernée | Navigation web ; pas de secteur Couture ajouté | Retour central ; identité du brouillon conservée |
| Présentation / formats | Choix du gabarit réel | `onTemplateSelected` seulement si nécessaire ; confirmation avant changement destructif si brouillon projeté | Même modèle Beauté connu : ne redéclenche pas le reset natif ; cas réels à confirmer |
| Exemple | Présentation du format | Audio/illustrations existants ; mode exemple distingué | Retour central vers bons formats, spécialité Beauté conservée |
| Questions | 11 formulaires et champs réels | `saveResponses` par format ; conservation des valeurs `promo` et `fin`, alias natifs ; pas de crédit | Retour sauvegarde les champs ; native restore prévaut sur cache web périmé |
| Parle fort / introduction | Conseils avant tournage | Questions → Parle fort → consignes → scène 1 | Retour central inverse ; aucune sauvegarde de formulaire vide sur Parle fort |
| Guide S1–S4 | Vidéo d'exemple muette, consigne audio, Continuer | `camera.open` avec scène, langue, format, spécialité, réponses et `requestId` | S1 → introduction ; S2–S4 → scène précédente ; quatre flèches alignées en navigateur |
| Caméra et revue | CameraX natif, lecture, reprendre, accepter | `receiveCapture` précède validation ; reprise `invalidateCapture`/`requestCaptureRetry` | Overlay natif prioritaire ; pas de caméra HTML concurrente |
| Montage | 4 `{scene,videoId}` natifs ordonnés | `render.prepare`, `receiveRender`; contrôle de validation et IDs exacts natifs ; erreur conservant brouillon | `render-retry` relié ; fin et progression corrélées ; pas de résultat inventé |
| Résultat | URI/ID vérifiés et aperçu réel | `export.save`, `share.whatsapp`, `receiveAction` ; erreur web générique sans URI brute | Retour central ; chooser sélectionné ≠ livraison ; pas de faux succès |
| Pays / Pass | pays, Express/Pro | `payment.request`, `receivePayment`, ledger test local ; boutons libérés si erreur/annulation | Retour central, anti-double activation ; aucun paiement réel prouvé |
| Reprise | réponses, sélection, prises validées, écran | `restoreResponses`, `restoreSessionUi`, puis validation native ; snapshot invalide rejeté | Les prises restaurées peuvent présenter un trou après reprise ; aucun fichier web propriétaire |

17 choix marchands + 2 IDs package historiques sont distincts des 11 ZIP physiques. `r4` → `RESTAURATION-T5`. Les deux IDs historiques Beauté ne contiennent pas la spécialité : une reprise sans spécialité est rejetée et le brouillon conservé plutôt que devinée.

Preuves détaillées : `LOT17_CAPTURE_ID_CONTINUITY.md`, `LOT17_CAMERA_UI_BOUNDARY.md`, `LOT17_PRESENTATION_AND_AUDIO_MAP.md`, `LOT17_BACK_NAVIGATION_ACCEPTANCE.md`, `LOT17_ACCEPTANCE_MATRIX.md` et `work-evidence/`.
