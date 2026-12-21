# 34 — Checklist de validation fondateur Lot 17

**Date proposée pour la revue :** 2026-11-25
**Branche :** `arena/dd66abee-vitrine-video`
**Point de restauration :** `lot17-preview-baseline-de07663`
**Entrée :** `vitrine-video-app/src/main/assets/mockup/v17/inspection/index.html`

Cette checklist est la frontière de validation. Tant que le fondateur n’a pas validé explicitement la maquette et le plan de raccordement, aucune intégration Android, compilation, exécution appareil ou livraison APK ne doit commencer.

## 1. Ouvrir la revue sans remplacer la maquette

- [ ] Le serveur dédié sert le répertoire V17 réel et redirige sa racine vers le poste d’inspection :

  ```bash
  cd /home/user/vitrine-video
  python3 tools/serve_lot17_preview.py --port 4186 --bind 0.0.0.0 \
    --directory vitrine-video-app/src/main/assets/mockup/v17
  ```

- [ ] L’URL ouverte est exactement `http://127.0.0.1:4186/` ou son URL proxy Arena fournie par l’interface.
- [ ] Le smoke test préparatoire confirme `Lot 17 DOM route smoke: PASS 29/29` :

  ```bash
  node tools/test_lot17_preview_routes.js
  ```

- [ ] L’en-tête affiche `29`, `134`, `431` et `2` dans les cartes de synthèse.
- [ ] Le footer affiche le HEAD `de076630…` et le tag `lot17-preview-baseline-de07663`.
- [ ] La page est une revue avec iframe et contrôleur ; aucune capture statique ne remplace une page V17.
- [ ] Le navigateur n’est pas invité à appeler `localhost` pour un backend séparé : toutes les ressources sont relatives au serveur de maquette.

## 2. Contrôler les 29 écrans

Pour chaque ligne de la liste **Écrans** :

- [ ] La position 1 à 29 est dans l’ordre applicatif.
- [ ] L’identifiant, le secteur, la route directe et le statut sont visibles.
- [ ] `Ouvrir seul ↗` sert le même fichier HTML V17 que l’iframe.
- [ ] L’écran n’est pas vide, et toute erreur de ressource est relevée dans le journal ou la console du navigateur.
- [ ] Le champ `interactions testées` n’est coché qu’après une action effectivement réalisée dans le navigateur.
- [ ] Les ressources manquantes sont distinguées entre `0 route` et `2 globales` ; les deux liens `sommaire.html` ne sont pas masqués.

### Parcours de branches minimum

- [ ] Langue : sélectionner Français puis English et revenir à l’écran de langue.
- [ ] Introduction : utiliser le lecteur, les contrôles de transport et `Suivant`.
- [ ] Secteur Commerce : choisir un secteur, écouter la présentation, ouvrir les quatre formats.
- [ ] Secteur Restauration : écouter la présentation, ouvrir les quatre formats et contrôler `r4`.
- [ ] Secteur Beauté : choisir au moins `coiffeur`, puis vérifier `coiffeuse` et `esthéticienne` comme paramètres directs.
- [ ] Montrer : changer de format et poursuivre vers les questions.
- [ ] Questions : remplir au moins un formulaire de test et observer l’événement de continuation sans déclarer de capture.
- [ ] Guide/scène : ouvrir les scènes 1 à 4 et déclencher le message de frontière au bouton de tournage.
- [ ] Résultat/loading : ouvrir les routes directes et confirmer l’absence de déclaration de MP4 final ou de progression native.
- [ ] Pays/Pass/activation : choisir `BJ` et un Pass de simulation ; vérifier que le message indique explicitement Android/paiement non exécuté.
- [ ] Échec, expiration et hors réseau : contrôler les boutons de sortie et les limites affichées.

**Important :** un bouton qui change de page ou écrit dans le journal est une interaction Web observée. Il ne valide pas CameraX, Media3, un callback natif, un paiement, un export, une sauvegarde, un partage ou une livraison WhatsApp.

## 3. Contrôler les 134 audios

- [ ] Ouvrir l’onglet **Audios** et vérifier le compteur `134/134`.
- [ ] Vérifier que la liste expose nom, chemin, durée statique, fréquence et nombre de canaux.
- [ ] Écouter au moins un fichier français, un fichier anglais, un audio de présentation et un audio de scène dans un navigateur autorisant la lecture.
- [ ] Noter dans le journal de revue si le navigateur affiche une erreur de chargement ou de décodage.
- [ ] Ne pas convertir « lecture demandée » en « déclenchement correct dans le parcours ».
- [ ] Garder la distinction de l’inventaire : 134/134 structures de trames reconnues, 96 `present-but-unassociated`, 38 `unclassified`, 0 association directe classifiée `declared-and-file-present` par le contrôle statique.
- [ ] Ne remplacer aucun MP3 par une voix synthétique ou arbitraire.

## 4. Contrôler les ressources et les 11 ZIP

- [ ] Ouvrir **Ressources** et vérifier les totaux : 145 images/SVG, 49 MP4, 49 WebM, 4 polices et 11 ZIP.
- [ ] Lire les deux références manquantes :
  - `previsualisation/index.html → ../sommaire.html` ;
  - `scenes/index.html → ../sommaire.html`.
- [ ] Contrôler que les références dynamiques restent visibles dans le détail et ne sont pas traitées comme des fichiers littéraux manquants.
- [ ] Vérifier au besoin les hashes complets et listings dans `resource-inventory.json`.
- [ ] Ne supprimer aucune ressource ou archive pour faire passer le compteur à zéro.

## 5. Limites natives à accepter explicitement

- [ ] **Caméra / capture** : `ANDROID_DEVICE_UNPROVEN`; le navigateur ne lance pas CameraX.
- [ ] **Montage / rendu** : `ANDROID_DEVICE_UNPROVEN`; une surface loading ne prouve ni Media3, ni OpenGL, ni un MP4 rendu.
- [ ] **Résultat** : une page Web et des boutons ne prouvent pas l’arrivée d’une vidéo utilisable.
- [ ] **Sauvegarde** : aucune preuve MediaStore/FileProvider.
- [ ] **Partage** : aucun chooser Android/WhatsApp réel.
- [ ] **Paiement/Pass** : simulation locale uniquement, aucun débit ou entitlement commercial.
- [ ] **Crédits** : état de test, pas un solde commercial.
- [ ] **Cloudflare** : aucun service modifié.

## 6. Décision du fondateur

### Maquette Web

- [ ] **Validée sans réserve**
- [ ] **Validée avec corrections documentées**
- [ ] **Refusée / retour demandé**

Commentaires, écran(s) et preuve(s) :

```text
______________________________________________________________________________
______________________________________________________________________________
______________________________________________________________________________
```

### Plan de raccordement proposé

- [ ] Le fondateur accepte que les frontières natives restent explicitement non prouvées dans cette revue.
- [ ] Le fondateur accepte les deux références `sommaire.html` manquantes comme écarts à traiter séparément.
- [ ] Le fondateur accepte l’ordre et les 29 identifiants du catalogue.
- [ ] Le fondateur accepte la matrice audio : présence/lisibilité séparées de l’association et du déclenchement.
- [ ] Le fondateur autorise explicitement la phase Android suivante.
- [ ] Le fondateur n’autorise pas encore l’intégration Android ; conserver la branche en attente.

**Décision :** `À RENSEIGNER — revue fondateur requise`
**Nom / rôle :** `________________________________________`
**Date / heure :** `________________________________________`
**Signature ou confirmation traçable :** `___________________`

## 7. Après validation seulement

Une validation explicite peut ouvrir un nouveau lot de travail documenté. Elle ne vaut pas à elle seule preuve d’exécution Android. Le lot suivant devra créer son propre point de restauration, préciser son périmètre et produire séparément les preuves de compilation, d’APK, d’appareil, de capture, de rendu, de stockage, de partage et de paiement simulé.
