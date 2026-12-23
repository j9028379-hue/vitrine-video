> DOCUMENT HISTORIQUE : pour la présente livraison, consulter LISEZ-MOI-RESULTATS.md à la racine du ZIP.

> NOTICE HISTORIQUE : pour la mise à jour actuelle, voir LISEZ-MOI-MISE-A-JOUR.md et BOUTONS-MISE-A-JOUR.md à la racine de la livraison.

> DOCUMENT HISTORIQUE : les règles de la livraison « Pass et scènes » et sa notice principale priment, notamment la palette sans vert et le mode démonstration.

# Reprise visuelle et audio — copie de travail

## Périmètre
- Accueil sans illustration : « Écoute d’abord la présentation », puis « Découvre comment Vitrine Vidéo peut t’aider. » Le remplacement du texte opéré par le bridge web est corrigé aussi ; les signatures et échanges natifs ne sont pas modifiés.
- Présentations sans personnes, en HTML/CSS clair. Les accroches françaises reviennent aux formulations des visuels précédents : commerce « Fais connaître tes produits et augmente tes ventes ! » ; restauration « Fais connaître tes plats et attire plus de clients ! » ; beauté « Fais connaître tes services et attire plus de clients ! ».
- Écoute bien et écrans d'activation Express et Pro simplifiés ; commandes conservées. L’activation reste un écran de simulation, sans paiement ni activation native dans l'aperçu.

## Vérification audio à partir des originaux Drive
Les deux fichiers distincts nommés `Maquette-Vitrine-Video-T23-v10.zip` ont été téléchargés avec le connecteur Drive puis vérifiés par MD5 et contrôle CRC ZIP :
- 13 décembre : `1orKt3cLJnCVnCZD0a0J8XC61lYX0e05X`, MD5 `d040d077ee09542a073fe61f62914a2e` ;
- 14 décembre : `1382FKaclr1Cci-tWyDbNlC6gwtteP45z`, MD5 `25600b232cd1fe485f479fe89ce2455b`.

Leurs `index.html` affectent tous deux, à la lecture de l’écran de présentation de chaque spécialité Beauté, `vo-presentation-beaute.mp3`, une **piste commune**. Dans Écoute bien, ces mêmes deux références attribuent `vo-presentation-coiffeur.mp3` au modèle B1, `vo-presentation-coiffeuse.mp3` au modèle B2 et `vo-presentation-esth.mp3` au modèle B4. Le fait que les noms ressemblent à des métiers ne change pas leur association aux modèles par le code des originaux.

Les huit fichiers audio FR/EN copiés depuis le ZIP du 14 décembre sont identiques octet pour octet entre les deux ZIP. L'écran de présentation des trois spécialités utilise désormais la piste commune ; Écoute bien utilise B1/B2/B4 selon le format choisi. Les originaux ne démontrent pas trois pistes différentes de présentation de secteur : cette demande reste donc non satisfaite pour des voix individualisées. Aucun fichier audio n'a été synthétisé ou réencodé. Le contenu parlé n'a pas été transcrit ni jugé à l'oreille.

## Contrôles
66 cas navigateur (3 tailles × FR/EN × 11 écrans), routes audio HTTP 200, lecture déclenchée des 6 cas Beauté et 6 cas modèles FR/EN ; retour de fin simulée. Pas d'appareil Android, de CameraX, montage natif, export, partage, paiement ou activation réelle. Les contrôles ne valident ni exhaustivement le parcours, ni la fidélité sonore subjective.

La documentation `LIVRABLES-PROVISOIRES` est conservée telle quelle : les anciennes affirmations ou réserves sur les associations audio doivent être lues à la lumière de cette note. Les variantes de résultat abonné et les fonctions natives restent incomplètes ou non démontrées.
