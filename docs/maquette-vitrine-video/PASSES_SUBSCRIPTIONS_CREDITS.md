# Passes / abonnements / crédits — état réel de la maquette

## Ce qui est réellement là (OBSERVÉ)

- **Écran abonnement (`s-abonnement`, etapes/?ecran=abonnement)** : écran « Abonnements » complet avant la sélection de pays. Implémente en DOM local : prix Express/PRO affichés, crédits offerts (« 3 crédits en cadeau » au mode credits=3), pages Actif Express (`actif-express`) et Actif Pro (`actif-pro`) — durée 24 h / illimité.
- **Écran hors-ligne (`hors-ligne`)** : état dédié affiché quand l'appareil n'a pas de réseau.
- **Écran expiré (`expire`)** : mode `expire` du resultat (fin d'abonnement) — voir resultat.js.
- **Sélection de pays (`s-pays`, pays/)** : bannières locales, prix par pays (vitrinePrices), choix Express/PRO ; aucun appel réseau.
- **Cartes de pass (`s-abo-choix`, pass/)** : `pass.js` — affichage des prix (hostPrices prioritaires, sinon `vitrinePrices[currency]`), boutons « Choisir Express/PRO » ; validation des prix (express/pro finis, currency 1–12 caractères) ; prix invalides → `Error('Prix invalides')`.
- **Paiement SIMULÉ (`s-payer`)** : bouton « Simuler le paiement / Do not pay » — **aucun paiement réel**, dialogue local, `openSimulation()` ; l'activation réelle exige l'hôte Android (état affiché : « Nécessite l'application Android. Aucun paiement ni aucune activation effectués. »).
- **Renouvellement (`renouvellement/`)** : écran unique de fin de pass payé (Express/PRO, compte à rebours d'essai) — **dernier écran de la chaîne de fin de pass** ; `s-fin-abo` retiré (voir OPEN_QUESTIONS.md).

## Quatre blocs (exigence de transparence)

| Bloc | Contenu | Statut |
|---|---|---|
| **Simulé maintenant** | Paiement Express/PRO (dialogue), activation locale du mode pass, message « nécessite Android », prix affichés/pays | SIMULÉ |
| **Implémenté localement pour de vrai** | Affichage prix par pays via la grille statique publiée (`pays/prices.js`, `window.vitrinePrices`), logique de mode affichage (credits/express/pro/expire) du `resultat` (crédits restants, libellés « 1 crédit par vidéo », « illimité ») | OBSERVÉ |
| **Contrat serveur futur** | Catalogue passes/prix serveur, entitlement serveur, consommation/credits, écriture d'achat, vérification de pass à l'ouverture — **aucune API inventée** ; vitrine-server/ existe mais n'est câblé à aucun écran | INCONNU/FUTUR |
| **Absent** | Paiement réel (PSP/Rail), reçu de transaction, entitlement serveur, gestion des litiges, webhooks, période de grâce, voucher/code | ABSENT |

## Événements

- `vitrine:pass-action {action:'choose', pass:'express'|'pro', country, language}` → bridge ; la maquette solo répond « nécessite Android ».
- `vitrine:pays-action {action:'choose'|'back', country, language}` ; `vitrine:etapes-action` (abonnement/actif-*) ; `vitrine:result-action` ; `vitrine:renouvellement-action`.
- Libellé réel affiché partout : **« 1 crédit par vidéo »** (résultat Express) ; dans la page Résultat, `mode==='credits'` avec `credits===3` → « En cadeau : 3 crédits ».

## Ce qui bloquerait une activation réelle

Aucun hôte publié n'alimente les prix par une API native : le marché lit la grille statique publiée (`pays/prices.js` / `window.vitrinePrices`) ; `pass/pass.js` accepte un remplacement JS à l'exécution (`window.vitrinePass.configure({ prices })`, valeur validée côté JS), mais ni DeliveryMainActivity ni MainActivity ne l'appelle — `setHostPrices` n'existe nulle part. Aucune activation n'a été vérifiée sur appareil ; `missing credits/refusal/expiration` sont affichés par le `resultat` (mode expire/credits=0).

## Dépendances serveur

Aucune dépendance runtime vers un serveur dans la maquette ; `vitrine-server/` est un backend exploratoire non câblé (voir SIMULATION_AND_SERVER_BOUNDARY.md).
