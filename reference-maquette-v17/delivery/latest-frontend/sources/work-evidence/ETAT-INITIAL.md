# État initial — avant modifications

Branche `arena/dd66abee-vitrine-video` ; HEAD distant et clone local `9f281544d394847d0e49bbda706ca2fd1f668d39`. Arbre de travail initial propre. Docs 08, 18, 12, 19, 20, 21 et manifeste phase 2.1 examinés. Maquette Android réellement chargée : `vitrine-video-app/src/main/assets/mockup/v17/etapes/index.html?ecran=langue&lang=fr`, servie par `AssetWebViewClient`, bridge injecté après `onPageFinished`. La précédente copie de travail `MISSION01-VITRINE/lot17-consolide` n'est pas l'entrée de l'application.

Constats à vérifier :
- `persistQuestions()` lit les champs DOM quel que soit l'écran ; appelée sur Parle fort sans formulaire, elle peut sauvegarder des chaînes vides via `saveResponses`.
- `captureRecords` et `hostPending` sont des variables de document, recréées après `location.replace`. Android valide les prises indépendamment, mais aucune méthode publique ne renvoie la liste des identifiants de prises validées après chaque navigation ; `restoreSessionUi` ne s'exécute qu'au démarrage. La preuve et une correction compatible avec la source native doivent être établies avant livraison.
- Le retour flèche utilise des branches JS différentes de `handleAndroidBack`; le natif utilise ce dernier avec gestion préalable des overlays. `navigationBack` appelle directement la fonction Web et n'exécute pas le dispatcher d'overlays ; l'action visible appartient à la WebView, les overlays ont leur propre retour natif.
- `selectionFromTemplate` impose un segment entre famille et T, ce qui ne correspond pas aux identifiants `COMMERCE-T1` et `RESTAURATION-T1`.
- `requestPayment` empêche les doublons, mais `receivePayment` ne déverrouille pas `vitrinePass` en erreur/annulation.
- Le catalogue contient 19 identifiants applicatifs et 11 ZIP. `prices.js` ne contient que Express/Pro, et le dispatcher ne reconnaît pas `boutique` : ne pas inventer d'activation.

Aucun Android SDK/emulateur/adb identifié au démarrage ; ne pas certifier Android. Aucune modification Kotlin/ZIP/médias.
