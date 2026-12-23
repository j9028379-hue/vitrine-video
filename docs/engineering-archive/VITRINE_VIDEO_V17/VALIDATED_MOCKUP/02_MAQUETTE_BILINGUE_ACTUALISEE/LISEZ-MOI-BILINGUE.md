# Vitrine Vidéo — aperçu français / anglais et règle Express

## Accès aux deux langues

Le sommaire comporte les boutons **Français / English**. Ils ouvrent deux catalogues avec des liens vers les mêmes écrans dans la langue choisie : parcours principal, revues de scènes, variantes de résultat, abonnement, pays, choix de Pass, paiement fictif, échec, activation, expiration et hors connexion. La langue est conservée dans le parcours de simulation.

Après extraction du ZIP, lancez `node serveur-apercu.cjs` puis ouvrez http://localhost:4262/sommaire ; le choix de langue est en haut. Node.js est requis.

## Règle Express confirmée

Six **vidéos distinctes** pendant 24 heures. Partager puis enregistrer une même vidéo compte **une seule place**, pas deux. Une deuxième vidéo distincte utilise une deuxième place. La septième vidéo distincte dépasse le quota. La règle est écrite dans le contrat v1.7 et indiquée sur les écrans FR/EN. La politique précise pour une ouverture de partage sans preuve de livraison, les échecs et les résultats inconnus doit encore être définie.

**Important :** cette règle est un contrat de fonctionnement et un texte d’interface, pas un compteur réel implémenté ou testé. La démonstration utilise une vidéo muette fictive ; aucun achat, droit, débit, partage ou enregistrement réel. L’agent Fonctionnalité doit implémenter et tester le décompte côté autorité métier.

## Retour depuis les offres

Résultat → présentation vocale des offres → Retour ramène à la même vidéo, sans repartir vers les secteurs. Pays → Retour → présentation → Retour → même vidéo. Le pont web vérifie la référence disponible ; sinon il reste sur place et affiche une erreur sans effacer les références. Le parcours de démonstration utilise seulement une vidéo fictive. FR/EN, bouton visible et appel web du retour système ont été contrôlés avec des références de test sur trois tailles. Ce test ne valide ni Android ni la conservation durable.

## Recommencer : passage obligatoire par la vidéo

Sur la présentation des offres, les cartes Pass et la fin d’abonnement, « Recommencer gratuitement » revient à la même prévisualisation. C’est seulement depuis le bouton Recommencer du résultat que l’on rejoint les secteurs. En l’absence de référence vidéo, un message est affiché sans effacer les références. Testé FR/EN sur trois tailles dans le navigateur avec vidéo et prises fictives, y compris simulation du rappel natif. L’application Android n’a pas été modifiée ni testée ; son mécanisme existant de nouvelle session doit être sécurisé et intégré par l’agent Fonctionnalité.

## Écran rond de montage et simulation de paiement

Le sommaire donne accès au **cercle de progression orange sur fond blanc, avec texte bleu marine**. Sa progression animée est fictive et mène à une vidéo d’exemple muette. Les liens directs de la présentation, des Pass et de l’échec activent le même parcours fictif. Après paiement fictivement échoué ou annulé, Continuer gratuitement revient à cette vidéo ; après succès fictif, Continuer y revient aussi. Le paiement et l’activation ne sont pas réels. Sans référence réelle, un message d’indisponibilité remplace le faux état « En attente ». Le pont affiche une progression corrélée de l’hôte si le cercle est ouvert et n’efface plus lui-même les références de prises au résultat ; ce contrôle utilise un hôte simulé. Le passage automatique depuis la dernière scène, le moteur de montage et la conservation des fichiers Android restent à intégrer et tester.

## Contrôles et limites

Le catalogue anglais affiche 36 liens portant la langue anglaise. Seize écrans anglais, y compris les cinq variantes de résultat et les trois options de paiement fictif, ont été contrôlés à 390 × 844. Seize parcours de démonstration FR/EN ont été contrôlés sur quatre tailles ; les logos et les quatre revues web ont été vérifiés à nouveau ; les pistes historiques de présentation ont été lues dans le navigateur sans transcription ni validation humaine de leur contenu. Des pistes FR/EN pour les deux Pass et l’abonnement sont préservées. La cohérence exacte des voix avec la nouvelle règle Express reste à écouter et valider.

Aucune modification ni aucun essai Android ; flèche de revue native encore à traiter. Paiement, stockage, montage, droits et exports réels non testés. Les conditions de crédits gratuits demeurent distinctes et à confirmer. Les documents antérieurs sont historiques : `PLAN-OFFICIEL-VITRINE-VIDEO-v1.7.docx` est la version du contrat à utiliser pour la règle Express confirmée.

## Style global v1.6

Direction Poppins, fond blanc, bleu #042459 et orange #F95C0F ; détails et limites dans le contrat v1.7. Sur secteurs et modèles, la carte entière sélectionne le même choix que son bouton. Les images secteurs conservent leur cadrage complet dans une zone représentant environ 42 % de la carte. Les écrans utilisent l’espace disponible avec commandes vers le bas, ou défilent lorsque la hauteur est insuffisante. Les 74 captures FR/EN sont livrées séparément ; ce sont des aperçus web, pas des captures Android. Le contraste blanc/orange est de 3,20:1 : contrôle au soleil sur téléphone réel à faire.

## Montage v1.7

Le nouveau cercle blanc/orange/bleu est validé. Pas de texte de test dans l’écran. La valeur doit venir du moteur ; sans source elle est indéterminée. L’aperçu navigateur peut injecter une valeur fictive, signalée dans son bandeau externe. Le montage, le stockage Android et le moteur réel ne sont pas testés.
