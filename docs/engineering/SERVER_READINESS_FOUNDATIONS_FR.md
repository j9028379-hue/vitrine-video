# Identité locale, événements, synchronisation et droits en ligne

Fondations écrites le 23 décembre 2026. **Aucun serveur en ligne, aucun envoi, aucune compilation Android, aucun essai sur téléphone.**

**Qui contrôle aujourd'hui :** l'application, avec ses crédits fictifs, comme avant. Cloudflare prendra le contrôle de Partager et Enregistrer seulement le jour où le serveur sera installé et branché.

- Code : `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/foundation/`
- Messages prévus avec le serveur : `docs/engineering/server-contract-1.1.0.json`
- Serveur, non déployé : `vitrine-server/rights-worker/`
- Tests du téléphone : `vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/foundation/`

## 1. État exact

| Élément | État | Reste à faire |
|---|---|---|
| `installation_id` et `local_user_id` créés au premier lancement, avec copie de secours | **Implémenté**, appelé par `MainActivity` | Vérifier sur téléphone : fermeture, redémarrage, mise à jour |
| Journal des événements, `event_id`, anti-doublon | **Implémenté**, appelé par `MainActivity` | Vérifier sur téléphone |
| Reprise de l'ancien `install_id` et de l'ancien journal | **Implémenté** | Vérifier avec une ancienne version installée |
| Présence d'Internet | **Implémenté** (même règle qu'avant, déplacée dans son module) | Rien |
| File d'attente, tentatives, accusés de réception | **Préparé** : logique testée, rien ne l'appelle | Écrire `EventTransport`, choisir quand synchroniser |
| Permission serveur pour Partager et Enregistrer | **Préparé** : `OutputGate` testé, non branché | Écrire `OutputAuthorizer`, brancher les deux boutons |
| Actions et écrans envoyés par le serveur | **Préparé** : liste fermée | Brancher, ajouter les textes d'erreur dans l'interface |
| Serveur : installations, crédits, Pass, réservations, événements | **Écrit et testé sur ordinateur**, non déployé | Créer la base D1, déployer, essayer en vrai |
| `user_id` officiel et secret d'installation | **Préparé** : lecture de la réponse, contrôle côté serveur | Créer le secret sur le téléphone et le garder dans Android Keystore |
| Paiement réel d'un Pass | **À faire** | Choisir le prestataire. Le serveur sait activer un Pass payé, mais aucune adresse en ligne ne permet de le demander |
| Écran de diagnostic | **Non ajouté**, comme demandé | À demander avec l'APK de test |

## 2. Modules

| Dossier | Rôle |
|---|---|
| `identity` | Crée et relit les deux identifiants |
| `storage` | Fichier remplacé d'un coup, journal où l'on ajoute seulement |
| `events` | Liste fermée des événements, journal, état d'envoi |
| `sync` | Envoi d'un lot, tentatives, accusés de réception |
| `connectivity` | Dit si Internet fonctionne vraiment |
| `rights` | Décisions du serveur que l'application sait comprendre |
| `output` | Règle future de Partager et Enregistrer |
| `cloud` | Forme des messages avec le serveur, sans connexion |

CameraX, Media3, le montage et la musique ne dépendent d'aucun de ces modules. Si le journal ne peut pas s'écrire, l'erreur va dans les logs et le commerçant continue.

## 3. Identifiants

| Nom | Créé par | Sens |
|---|---|---|
| `installation_id` | Téléphone | Cette installation |
| `local_user_id` | Téléphone | Le profil local |
| `user_id` | **Serveur seul** | L'utilisateur officiel |
| `event_id` | Téléphone | Un fait, identique à chaque renvoi |
| `operation_id` | Téléphone | Un appui sur Partager ou Enregistrer |
| `video_id` | Téléphone | Une vidéo terminée, comptée une seule fois |

- Stockage privé : `files/local_identity/identity.json`, `identity.backup.json`, `event_journal.jsonl`.
- Ils survivent à la fermeture et au redémarrage. **Désinstaller l'application ou effacer ses données les supprime.**
- Ce sont des étiquettes, pas des preuves. Le téléphone créera aussi un secret, vérifié par le serveur à chaque appel.
- Un fichier illisible n'est jamais pris pour un premier lancement. S'il est abîmé, la copie de secours le répare.

## 4. Données gardées

Pour chaque événement : type, date, ordre, les deux identifiants, version de l'application, opération, et quelques détails autorisés (modèle, création, scène, vidéo, raison d'un blocage).

**Jamais** : nom du commerce, produit, prix, téléphone, adresse, scènes, vidéo, chemin de fichier, identifiant matériel. Un détail hors liste est refusé.

| Famille | Événements | Envoyé plus tard |
|---|---|---|
| Parcours | ouverture, modèle choisi, scène validée, quitter, recommencer | Oui |
| Création | montage demandé, réussi, échoué | Oui |
| Partage et enregistrement | demandé, réussi, échoué, bloqué | Oui, marqué `local_test` |
| Validation distante | demande, réponse, résultat | Oui, en mode serveur |
| Crédits et Pass fictifs | `test.*` | **Non, jamais** |

`local_test` veut dire : décidé par les crédits fictifs. Le serveur ne doit jamais débiter un crédit avec ces événements.

## 5. Synchronisation et anti-doublon

1. Le fait est écrit sur le disque avec son `event_id`.
2. Avec Internet, un lot part, et la tentative est notée avant l'envoi.
3. `processed` ou `duplicate` avec un numéro de reçu : l'événement devient `SYNCED`.
4. `received` : reçu mais pas encore traité, il reste en attente.
5. Coupure, réponse illisible ou reçu manquant : il reste en attente. Nouvel essai après 30 s, 1 min, 2 min, jusqu'à 6 h, sans dernier essai.
6. `rejected` : refus définitif, gardé sur le téléphone, plus envoyé.

Le même fait d'une même opération a toujours le même `event_id`. Côté serveur, `event_id` doit être une clé unique, enregistrée dans la même transaction que son effet. **Le téléphone seul ne peut pas garantir l'absence de double traitement.**

Rien n'est effacé pour l'instant, même après synchronisation. La durée de conservation reste à décider.

## 6. Partager et Enregistrer

**Aujourd'hui, inchangé.** Le crédit fictif est vérifié, puis Internet, puis l'opération a lieu. Un échec ne débite rien. L'écran « Connexion Internet indisponible » existe déjà.

**Futur, avec `OutputGate`.**

| Situation | Résultat |
|---|---|
| Pas d'Internet | Message clair. Serveur non appelé, rien lancé, aucun débit, rien en attente |
| Internet, serveur d'accord | Crédit réservé, puis une seule opération, à démarrer dans les 2 minutes |
| Pas de crédit ou Pass fini | Écran existant : abonnement ou Pass terminé |
| Coupure ou réponse inconnue | Message pour réessayer, aucune permission |
| Retour d'Internet | Rien ne démarre seul : le commerçant appuie de nouveau |

- Actions connues : `proceed`, `show_screen`, `retry_later`. Écrans connus : `subscription`, `pass_ended`. Tout le reste est refusé : ni code, ni page, ni lien.
- Après une réponse perdue, le nouvel appui garde le même `operation_id` pour éviter deux réservations de crédit.
- Si l'application est tuée après une réponse perdue, l'`operation_id` change. Le `video_id` évite alors le double débit.
- Un blocage est noté comme un fait dans le journal. Ce n'est pas une opération à rejouer.

### Réservation du crédit par le serveur

| Ce qui arrive | Effet |
|---|---|
| Demande acceptée | Le serveur réserve un droit pendant **30 minutes** et donne un `transaction_id` |
| Réussite confirmée | Le crédit est consommé définitivement |
| Échec confirmé | Le crédit est libéré tout de suite |
| Téléphone éteint, aucun résultat | Le crédit est libéré automatiquement après 30 minutes |
| Le commerçant réessaie la même vidéo avant ce délai | Accepté, sans deuxième crédit |
| Résultat reçu deux fois | Compté une seule fois |
| Réussite reçue en retard, vidéo pas encore payée | Consommée une fois, seulement si le crédit est encore libre |
| Réussite reçue en retard, crédit déjà pris par une autre vidéo | Rien n'est débité, jamais de solde négatif |

- Une même vidéo ne coûte qu'un crédit, qu'elle soit enregistrée, partagée, ou les deux.
- Le serveur ne garde pas de compteur de solde. Il recalcule toujours : accordé, moins consommé, moins réservé.
- Limite : un téléphone modifié peut cacher une réussite et récupérer son crédit après 30 minutes. C'est la contrepartie de la libération automatique. Le serveur garde ces opérations sans résultat, donc un abus répété sera visible.

## 7. Qui décide quoi

| Android | Serveur (Workers et D1) |
|---|---|
| Caméra, montage, musique, prévisualisation | Identité officielle |
| Garder et renvoyer les événements | Traiter chaque événement une seule fois |
| Vérifier Internet, demander la permission | Crédits, Pass, abonnements, paiements |
| Exécuter une action connue et dire le résultat | Autoriser ou refuser |

## 8. Intégration Android, dans l'ordre

1. Ajouter la permission `INTERNET` au manifeste. Elle n'y est pas aujourd'hui.
2. Écrire `EventTransport` et `OutputAuthorizer` en HTTPS avec les messages de `CloudContract`.
3. Créer le secret, le garder dans Android Keystore et enregistrer l'installation.
4. Appeler `EventSyncer.syncOnce()` hors du fil principal : à l'ouverture, au retour d'Internet, puis en arrière-plan avec WorkManager.
5. Dans `requestVideoSaveForHost` et `requestVideoShareForHost`, après le contrôle de la vidéo : remplacer `beginOutput` et le contrôle réseau par `OutputGate.request`, puis `start` juste avant la copie ou le partage, puis `finish` et tout de suite `syncOnce()`. Ne jamais garder les deux règles ensemble : il y aurait deux comptes de crédits.
6. Afficher les messages de `OutputMessage` et les droits reçus.
7. Exclure `local_identity` du transfert vers un nouveau téléphone, sinon deux téléphones pourraient avoir le même `installation_id`.

## 9. À valider plus tard

**Sur téléphone** : identifiants après fermeture, redémarrage et mise à jour ; journal après arrêt brutal ; mémoire pleine ; version réduite par R8.

**Avec Cloudflare** : même événement envoyé deux fois, réponse perdue, deux envois en même temps, un seul débit pour enregistrer puis partager, jeton volé ou expiré, serveur en panne.

## 10. Décisions

**Prises par le fondateur le 23 décembre 2026**
- Crédit réservé par le serveur, libéré automatiquement sans résultat, consommé en cas de réussite.
- Téléphone perdu ou application désinstallée : les crédits et abonnements sont perdus. Ni Gmail, ni mot de passe, ni numéro obligatoire, ni SMS, ni code de récupération.
- Création, tournage, montage et prévisualisation ne dépendent jamais de Cloudflare.

**À prendre avant le déploiement**
- Une réinstallation crée une nouvelle installation, donc elle redonnerait les vidéos gratuites. Les garder, les réduire ou les supprimer ? Réglage `WELCOME_CREDITS`, à 3 comme le prototype.
- Combien de temps garder les événements déjà synchronisés ?
- Quel prestataire de paiement ?

## 11. Le serveur `rights-worker`

| Adresse | Rôle |
|---|---|
| `POST /v2/installations` | Enregistre l'installation, donne le `user_id` |
| `POST /v2/outputs/authorize` | Vérifie les droits, réserve, répond |
| `POST /v2/events/batch` | Reçoit les événements et les résultats |
| `GET /v2/rights` | Donne les droits à afficher |

- Il ne reçoit aucune vidéo, aucune scène, aucune réponse du commerçant.
- Tests : `cd vitrine-server/rights-worker && npm test`. Ils utilisent une vraie base SQLite en mémoire, pas Cloudflare.
- `wrangler.example.toml` est un exemple, sans vraie base. Rien n'est déployable par accident.
- À ajouter au déploiement : limite du nombre d'enregistrements par adresse, sauvegarde de la base, alertes.
- `vitrine-server/cloudflare-worker/` est l'ancien prototype. Il identifie le téléphone par un simple `device_id`, sans preuve : ne pas l'utiliser pour les droits.
