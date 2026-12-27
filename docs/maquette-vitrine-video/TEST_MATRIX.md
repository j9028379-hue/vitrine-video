# TEST_MATRIX — couverture des parcours (maquette)

Portée des statuts : **PASS** = vérifié dans cette mission (lecture/jsdom) ; **SIM** = simulé, aucune exécution réelle ; **MANUAL** = non rejoué (pas de navigateur/appareil ici) ; **N/A** = non implémenté.

| ID | Parcours | Préconditions | Étapes | Écran attendu | Résultat attendu | Test auto. | Observé | Limite |
|---|---|---|---|---|---|---|---|---|
| T01 | Démarrage maquette | serveur statique | ouvrir ηecran=langue | Langue FR/EN | rendu | — | PASS (chargement) | pas de navigateur headless ici |
| T02 | FR/EN complet | — | basculer lang | mêmes écrans | libellés traduits | — | OBSERVÉ (sources) | — |
| T03 | Secteur Commerce | — | secteur → Commerce | Présentation commerce | OK | — | OBSERVÉ | — |
| T04 | Secteur Restauration | — | secteur → Restauration | Présentation resto | OK | — | OBSERVÉ | — |
| T05 | Spécialité Beauté | — | Beauté → Spécialité | B1/B2/B4 | OK | — | OBSERVÉ | pas de b3 |
| T06 | Templates Commerce | ηecran template | choisir t2 | Questions t2 | 6 questions | `test:v17-visibility` (partiel) | PASS jsdom | — |
| T07 | Templates Resto | — | choisir r1 | Questions r1 | 6 questions | idem | PASS jsdom | — |
| T08 | Templates Beauté | — | choisir b2 | Questions b2 | 4 questions | idem | PASS jsdom | — |
| T09 | Champ requis | question vide | Valider | — | blocage natif input | — | OBSERVÉ | requis forcé JS |
| T10 | Reprise après back | retour depuis Formats | — | page précédente, scroll restauré | lisible | `test:v17-resume-and-scenes` | PASS jsdom | — |
| T11 | Take rejeté | natif seul | — | Revue | vidéo rejouée | — | N/A maquette | caméra = natif |
| T12 | Interruption montage | envoyer progress<100 | — | barre visible | — | — | SIM (fixture progress) | serveur absent |
| T13 | Résultat credits | mode=credits&credits=3 | — | « 3 crédits » En cadeau | OK | `test:v17-delivery-adapter` (partiel) | PASS jsdom | entitlement = hôte |
| T14 | Pass Express 24 h | mode=express | — | 24 h affiché | OK | idem | PASS | — |
| T15 | Abonnement expiré | mode=expire | — | « Fin d'abonnement » | OK | — | PASS (déterministe) | vraie expiration = serveur |
| T16 | Hors-ligne | ηecran=hors-ligne | — | écran dédié | OK | — | OBSERVÉ | — |
| T17 | Crédit insuffisant | mode=credits&credits=0 | — | « Prenez un abonnement » | OK | — | OBSERVÉ | — |
| T18 | Pass invalide | URL/state corrompus | — | Error('Mode non pris en charge') | chemin d'erreur | — | OBSERVÉ (code) | — |
| T19 | Serveur indisponible | coupe réseau | seules les données locales restent | écran hors-ligne | OBSERVÉ | pas d'appel HTTP |
| T20 | Restauration de session | rechargement | — | réponses perdues | NOT RESTORED (voulu) | documenté |
| T21 | Reprise de prise (retry) | bouton Refaire | — | revue réinitialisée | SIM | pas de capture |
| T22 | Share/Save entitlement | cliquer sans hôte | — | message « nécessite Android » | SIM | entitlement = hôte |

**Aucune** de ces lignes ne prouve un rendu WebView réel ni un appareil. Les tests jsdom (`npm run test:operational`) portent sur des contrats DOM/événements. La promotion vers « device verified » est un jalon séparé.
