# Identité locale, événements, synchronisation et droits en ligne

Fondations écrites le 23 décembre 2026. **Aucun serveur en ligne, aucun envoi, aucune compilation Android, aucun essai sur téléphone.**

**Qui contrôle aujourd'hui :** l'application, avec ses crédits fictifs, comme avant. Cloudflare prendra le contrôle de Partager et Enregistrer seulement le jour où le serveur sera installé et branché.

- Code : `vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/foundation/`
- Messages prévus avec le serveur : `docs/engineering/server-contract-1.2.0.json`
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
| Code partenaire, prix, moyens de paiement, transactions, activation du Pass | **Écrit et testé sur ordinateur** avec un prestataire de test | Choisir et brancher les prestataires |
| Étapes d'achat lues par l'application | **Préparé** : lecture testée, rien ne l'appelle | Créer les écrans |
| Marque du téléphone contre les réinstallations | **Préparé** : calcul testé, identifiant Android non lu | Le lire à l'enregistrement, et l'annoncer dans la politique de confidentialité |
| Support client de l'écran des secteurs | **Intégré** dans la maquette et l'application, pas essayé sur téléphone | Mettre le serveur en ligne et écrire la lecture de `GET /v2/support` |
| Simulation actuelle des Pass | **Inchangée** | La remplacer au branchement du serveur |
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
- 3 vidéos gratuites, une seule fois par téléphone, même après une réinstallation.
- Code partenaire enregistré définitivement, réduction sur le premier mois seulement.
- La réduction concerne le Pass Pro seulement. Un code saisi pour un Pass Express est enregistré, sans réduction sur cet achat.
- Le pourcentage appartient à chaque code. Aucun pourcentage général.
- Aucun remboursement. Le Pass n'est activé qu'après un paiement confirmé à 100 %.
- Cloudflare coordonne les paiements. Les écrans seront créés à l'intégration réelle.

**À prendre avant le déploiement**
- Combien de temps garder les événements déjà synchronisés ?
- Prestataires et pays prioritaires : choisis au branchement réel des paiements. Le serveur accepte déjà plusieurs prestataires et plusieurs pays.
- Numéro ou lien du support client.

## 11. Le serveur `rights-worker`

| Adresse | Rôle |
|---|---|
| `POST /v2/installations` | Enregistre l'installation, donne le `user_id` |
| `POST /v2/outputs/authorize` | Vérifie les droits, réserve, répond |
| `POST /v2/events/batch` | Reçoit les événements et les résultats |
| `GET /v2/rights` | Donne les droits à afficher |
| `GET /v2/support` | Lien du support client |
| `POST /v2/checkouts/start` | Pays et Pass choisis |
| `POST /v2/checkouts/partner-code` | Code saisi, ou suite sans code |
| `POST /v2/checkouts/continue` | Étape suivante, ou nouvel essai |
| `POST /v2/checkouts/pay` | Moyen de paiement choisi |
| `POST /v2/checkouts/status` | Où en est l'achat |
| `POST /v2/payments/webhook/{prestataire}` | Signal du prestataire |

- Il ne reçoit aucune vidéo, aucune scène, aucune réponse du commerçant.
- Tests : `cd vitrine-server/rights-worker && npm test`. Ils utilisent une vraie base SQLite en mémoire, pas Cloudflare.
- `wrangler.example.toml` est un exemple, sans vraie base. Rien n'est déployable par accident.
- À ajouter au déploiement : limite du nombre d'enregistrements par adresse, sauvegarde de la base, alertes.
- `vitrine-server/cloudflare-worker/` est l'ancien prototype. Il identifie le téléphone par un simple `device_id`, sans preuve : ne pas l'utiliser pour les droits.

## 12. Vidéos gratuites et réinstallation

Désinstaller efface `installation_id` et `local_user_id`. Ils ne suffisent donc pas à reconnaître une réinstallation. Le serveur utilise aussi une **marque du téléphone** : une empreinte de l'identifiant qu'Android donne à cette application, sans permission.

| Situation | 3 vidéos gratuites | Crédits et Pass anciens | Partenaire | Réduction du premier mois |
|---|---|---|---|---|
| Première installation | Données | Aucun | Aucun | Possible |
| Réinstallation, même téléphone | Non redonnées | **Perdus** | Gardé | Pas redonnée si déjà utilisée |
| Autre téléphone, ou remis à zéro | Données | Perdus | Aucun | Possible |
| Marque absente (rare) | Non données | Perdus | Aucun | Possible |

Limites : une remise à zéro du téléphone ou une application modifiée peut contourner la règle. La marque est un identifiant durable : à annoncer dans la politique de confidentialité.

## 13. Parcours d'achat piloté par le serveur

| Étape envoyée | Ce que l'écran devra montrer |
|---|---|
| `partner_code_entry` | Saisir un code, ou continuer sans code |
| `partner_code_accepted` | Code enregistré. Annoncer une réduction seulement si `quote.discount` est supérieur à 0 : jamais pour un Pass Express |
| `partner_code_rejected` | Code non reconnu : corriger, ou continuer sans code |
| `payment_methods` | Prix, réduction, montant à payer, moyens de paiement du pays |
| `payment_pending` | Paiement en attente de confirmation |
| `payment_succeeded` | Paiement confirmé, Pass activé |
| `payment_failed` | Échec ou absence de réponse, réessayer |
| `payment_under_review` | Montant ou référence incohérents : vérification par l'équipe, ne pas repayer |
| `payment_unavailable` | Aucun moyen de paiement disponible pour ce pays |

**Code partenaire**
- Lié pour toujours au `user_id` et au `partner_id`. La base refuse de le modifier ou de l'effacer.
- Une correction exceptionnelle passe par `correctPartner`, qui garde l'ancien code, le nouveau, la raison et l'auteur. Aucune adresse en ligne n'y donne accès.
- Une fois lié, l'écran du code ne revient plus. Sans code enregistré, il revient au prochain achat.
- 10 erreurs par heure au maximum.
- Chaque paiement garde le `partner_id` et le montant payé : la Partie B pourra calculer les commissions.

**Paiement**
- Prix, pays et prestataires sont dans la base : les changer ne demande pas de mise à jour de l'application.
- Un seul paiement en cours par commerçant. Deux appuis ne font pas deux paiements.
- Le message du prestataire ne suffit jamais. Le serveur lui redemande l'état officiel et compare la référence, le montant et la devise.
- La confirmation et le Pass sont écrits ensemble, une seule fois.
- Sans réponse après 15 minutes, le commerçant peut réessayer. Si le premier paiement arrive quand même, son Pass est donné aussi : l'argent n'est jamais perdu.
- Un Pass Pro acheté en avance commence à la fin du précédent.
- Le numéro de téléphone va au prestataire. Le serveur ne le garde pas.

**Brancher un prestataire** : écrire les 4 fonctions décrites dans `src/providers.mjs`, mettre ses clés dans les secrets Cloudflare, puis ajouter ses pays dans `payment_routes`. Aujourd'hui la liste est vide : **aucun paiement n'est possible**.

**Avant l'ouverture** : charger les prix de la grille `pays/prices.js` après validation, et les codes des partenaires.

## 14. Support client

Écran validé par le fondateur le 24 décembre 2026 et intégré : bouton vert « Aide » en bas à droite de l'écran des secteurs. Fichiers `parcours/support.css` et `parcours/support.js` de la maquette, copiés dans l'application.

**Aujourd'hui**, le serveur n'est pas en ligne : aucun lien n'est connu. Avec Internet, « Parler au support » affiche donc « Le support est momentanément indisponible ». Aucun faux numéro n'est écrit dans l'application.

### Réglages dans Cloudflare

Table `support_settings`. La dernière ligne ajoutée est utilisée, les anciennes restent comme historique.

| `kind` | `target` | Au clic sur « Parler au support » |
|---|---|---|
| `whatsapp` | Numéro international, chiffres seulement | Conversation WhatsApp. `first_message` peut préparer le premier message |
| `link` | Adresse `https://` | Messenger, Telegram, page d'aide… |
| `phone` | Numéro international, chiffres seulement | Le clavier d'appel, numéro déjà écrit |
| `email` | Adresse e-mail | Un nouvel e-mail |
| `off` | Vide | Message « support momentanément indisponible » |

La phrase « L'application n°1 des commerçants en Afrique ne vous laisse pas seul. » peut aussi être remplacée : `promise_fr` et `promise_en`, 160 caractères au plus, toujours les deux ensemble. Vide : l'application garde la sienne.

Changer de numéro : `INSERT INTO support_settings (kind, target) VALUES ('whatsapp', '…');`. Aucune nouvelle APK. Une faute de frappe courante (espace, `+`, lettre) est refusée par la base.

### Récupération et copie locale

1. À l'ouverture, à chaque retour d'Internet et au clic sur « Parler au support », l'application demande `GET /v2/support`. Aucun identifiant n'est envoyé.
2. Elle contrôle le type et le lien, puis remplace sa copie locale.
3. Elle ouvre le lien avec Android, hors de la WebView.

| Situation | Résultat |
|---|---|
| Pas d'Internet | Petite fenêtre du support avec « OK ». La copie locale est gardée |
| Internet, Cloudflare répond | Nouveau lien ouvert et enregistré |
| Internet, Cloudflare en panne ou réponse incorrecte | Dernier lien valide |
| Internet, mais aucun lien jamais reçu, ou support fermé | « Le support est momentanément indisponible » |

### Reste à faire, à la mise en ligne du serveur

1. Ajouter la permission `INTERNET`.
2. Dans `MainActivity`, remplacer la source vide de `supportDesk` par la lecture HTTPS de `GET /v2/support`, avec un délai court (moins de 10 secondes).
3. Appeler `supportDesk.refresh()` hors du fil principal à l'ouverture et au retour d'Internet (`registerNetworkCallback`). Le clic sur « Parler au support » demande déjà la dernière version.
4. Si le type choisi n'est pas `whatsapp`, prévoir une icône de discussion neutre et retirer « envoyez un vocal ».
