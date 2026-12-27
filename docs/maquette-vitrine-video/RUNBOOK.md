# RUNBOOK — reproduire la maquette depuis un clone propre

## Prérequis
- Git, un navigateur de bureau récent, **Node.js 20+** recommandé (tests jsdom ; sandbox utilisé : v22.22.3 — non épinglé dans package.json).
- Aucune dépendance Android / Java / SDK n'est nécessaire pour inspecter/servir la maquette.

## 1. Clone et positionnement
```bash
git clone https://github.com/j9028379-hue/vitrine-video.git
cd vitrine-video
git log --oneline -1            # vérifier le commit publié (voir INDEX.md)
git status --short
```

## 2. Lancer la maquette
```bash
python3 -m http.server 8080 -d vitrine-video-app/src/main/assets/mockup/v17
```
Ouvrir `http://127.0.0.1:8080/etapes/index.html?ecran=langue&lang=fr`.
(Tout serveur statique fonctionne ; aucun hot-reload/bundler n'est configuré.)

## 3. Clic-à-clic (chemins réels)

**Parcours Commerce / Restauration / Beauté**
1. `Langue` → Choisir FR ou EN → entrée.
2. `Secteur` → Commerce / Restauration / Beauté (parcours/index.html).
3. Commerce|Restauration → `Présentation` ; Beauté → `Spécialité` → `Présentation Beauté`.
4. `Formats` → choisir un modèle (Commerce t1…t4 ; Restauration r1…r4 ; Beauté b1/b2/b4).
5. `Questions` (s-questions) : remplir ; champ vide → validation navigateur bloque « Suivant » (tous requis).
6. `Guide intro` (avant-tournage) → « Commencer à tourner » → `Parle fort`.
7. `Scènes` (S1…S4) : vidéo d'exemple ; `Commencer à filmer` ouvre le natif en app réelle — ici **retour console/Bridge solo** (message « nécessite Android » attendu).
8. `Revue` (previsualisation/vue) : Refaire / Scène suivante / Passer au montage.
9. `Résultat` : track progress/message ; boutons Partager/Enregistrer/Recommencer ; modes credits/express/pro/expire via les paramètres d'URL (voir SCREENS_REFERENCE.md).
10. **Passes** : `abonnement` → `pays` → `pass` → « Simuler le paiement » (solo : message nécessite Android).

**Cas d'erreur / reprise**
- Recharger la page → position restaurée (scroll) mais réponses questionnaire **perdues** (jamais persistées côté maquette).
- `Hors-ligne` (etapes/?ecran=hors-ligne) : écran dédié ; revenir via retour système/bouton.
- `Résultat en mode expire` (URL `resultat/index.html?mode=expire`) : affiche fin d'abonnement — réf. résultat JS.

## 4. Tests automatisés (portée réelle)
```bash
npm ci
npm test                      # = test:screens-inventory + test:v17-operational
node tools/verify_publication_assets.js   # vérifie les 463 chemins/tailles/SHA-256 + 8 ZIP historiques + le gel 463
npm run test:v17-phase1       # contrat Lot 17 ; empreintes réalignées sur la publication
npm run test:v17-operational  # baseline + remediation + native-acceptance + visibility + lot3 + resume-and-scenes + restart-and-display + delivery-adapter
```

`test:v10-native-flow` a été **retiré de la suite active** (surface v10 volontairement absente) ; il n'est pas restauré et ne doit pas l'être. Les docs historiques qui le citent conservent leur formulation d'origine.
Ces tests jsdom valident des **contrats de chargement et d'événement**, **pas** un rendu navigateur ni un appareil. Aucun test ne prouve la caméra/le montage réels.

## 5. Vérification avant publication (faite dans cette mission)
- `git status --short` : seules les docs + assets publib significatifs commit sont attendus.
- `git diff --check` : aucun espace en fin de ligne.
- Sources sous `vitrine-video-app/src/main/assets/mockup/v17/` trackées → accessibles sur GitHub.
- Aucun secret : la maquette ne contient aucun jeton ; `.env` absent.
- L'artefact `VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html` (~131 Mo) **n'est PAS dans ce commit** (limite GitHub 100 Mo) ; il reste un artefact local documenté (INDEX.md).

## 6. Limites
- L'app Android réelle n'est pas requise ni reconstruite ici ; le bridge hôte exige l'API WebView Android pour un passage vidéo natif.
- Le simulateur interactif complet n'est pas publié (taille) ; la maquette source suffit pour tout inspecter.
