# Frontière simulation / serveur (maquette vs backend)

## Principe
La maquette **ne fait aucun appel réseau sortant**. Tout est rendu local : médias, prix, questions, navigation. `vitrine-server/` (présent dans le dépôt) est une base Cloudflare Worker + renderer **non câblée** à la maquette ; toute référence serveur y est exploratoire, sans contrat déployé vérifié.

## Ce qui est local vs futur serveur

| Écran / fonction | Local (réel) | Simulé | Contrat serveur futur |
|---|---|---|---|
| Langue / secteur / formats / questions | ✔ rendu, JS, FR/EN | — | persistance création (futur) |
| Caméra / revue | ✔ (instructions + exemples) | capture, validation prise | aucun (local uniquement) |
| Montage / progression | ✔ (barre, messages) | progression (inpulée par hôte/fixture) | render worker (futur : vitrine-server/renderer) |
| Résultat / export | ✔ affichage | partage/sauvegarde entitlement | save/share entitlement serveur (futur) |
| Crédits / passes | ✔ affichage, prix | activation, consommation réelle | catalogue prix + entitlement serveur (futur) |
| Hors-ligne / indisponible serveur | ✔ écran dédié | — | health-check backend (futur) |

## Serveur existant (NON câblé) — faits OBSERVÉS

- `vitrine-server/cloudflare-worker/` : Worker squelette (README + worker) ; `vitrine-server/renderer/` : pipeline d'assemblage MP4 (test `e2e_local_chain.mjs`) ; `rights-worker/`, `stress_and_capacity_sim.py` présents.
- Aucun écran de la maquette n'émet de `fetch/XHR/WebSocket` vers ces hôtes ; aucun jeton, clé ou endpoint n'est inclus dans la maquette (pas de secrets dans le dépôt).
- Un éventuel câblage est du ressort d'une mission dédiée ; **aucun contrat serveur n'est inventé ici** (voir PASSES_SUBSCRIPTIONS_CREDITS.md §« Contrat serveur futur »).

## Ce qui reste à décider avant toute restauration serveur

- Modèle d'auth et d'entitlement : inexistant côté maquette ; WIRING_MAP/04 (BUSINESS_RULES) documente les règles ciblées mais non vérifiées sur appareil.
- Politique de conservation des créations : inconnue côté maquette.
- Télémétrie de progression de rendu : hooks `renderStatus`/`progress` prêts côté résultat, backend absent.

## Limites pratiques de la maquette

- Offline strict : tout écran fonctionne sans réseau.
- `sessionStorage` se perd à la fermeture complète de l'onglet (Android en arrière-plan profond peut l'évincer).
- Les URLs d'exemple codées en dur pointent vers des assets embarquées — pas vers des hôtes.
