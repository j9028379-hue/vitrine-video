# Présentations Beauté — revue navigateur

## Captures — trois spécialités × deux tailles × trois états

Les captures sont prises dans un navigateur, pas sur Android. Les fichiers utilisent le motif `{taille}-{spécialité}-{état}.png`.

| Spécialité | 320 × 640 — avant / pendant / après | 430 × 932 — avant / pendant / après |
|---|---|---|
| Coiffeur | [avant](320x640-coiffeur-before.png) · [pendant](320x640-coiffeur-during.png) · [après](320x640-coiffeur-after.png) | [avant](430x932-coiffeur-before.png) · [pendant](430x932-coiffeur-during.png) · [après](430x932-coiffeur-after.png) |
| Coiffeuse | [avant](320x640-coiffeuse-before.png) · [pendant](320x640-coiffeuse-during.png) · [après](320x640-coiffeuse-after.png) | [avant](430x932-coiffeuse-before.png) · [pendant](430x932-coiffeuse-during.png) · [après](430x932-coiffeuse-after.png) |
| Esthéticienne | [avant](320x640-estheticienne-before.png) · [pendant](320x640-estheticienne-during.png) · [après](320x640-estheticienne-after.png) | [avant](430x932-estheticienne-before.png) · [pendant](430x932-estheticienne-during.png) · [après](430x932-estheticienne-after.png) |

[Résultats navigateur détaillés : état, fichiers audio, rectangles, tests de hit, absence de chevauchement et navigation](beauty-all-specialties-playback-check.json). Script reproductible : `node tools/capture_v10_beauty_states.cjs`.

## Contrôle « Suivant » et zones tactiles

Le script vérifie, dans les trois états de chaque spécialité et aux deux tailles, que le rectangle visible de l’écoute/du lecteur ne croise pas celui de « Suivant » (intersection inférieure à 0,5 px), que les centres des commandes reçoivent bien un élément enfant de la commande attendue et que `pointer-events` n’est pas désactivé. Il mesure également la position de « Suivant » avant et après lecture, vérifie son fonctionnement vers l’écran des formats et attend l’événement de fin audio.

Résultat navigateur : **18/18 combinaisons état/spécialité/taille contrôlées; aucun chevauchement, clic central intercepté, déplacement de Suivant ni erreur de page**. Ce contrôle géométrique n’est pas une validation de cible tactile Android.

## Comparaison à la référence choisie dans Drive

![Référence Drive, affiche V10 du paquet et écran navigateur comparés à leur ratio natif](coiffeur-drive-reference-comparison.png)

La référence comparée est [`04_PRESENTATION_COIFFEUR_REFERENCE_CHOISIE.png`](https://drive.google.com/file/d/1Hl95fBnbwXiEpjVQdJoRwNaViT6BF0GS/view). Dimensions lues : **768 × 1376** (ratio 0,558). L’affiche Coiffeur embarquée utilisée en arrière-plan mesure **831 × 1893** (ratio 0,439). Les deux partagent le coiffeur, son geste ouvert, un salon, la catégorie et l’accroche. Le cadrage, la disposition des éléments du salon, l’échelle relative du logo/mascotte et le traitement du bouton Suivant diffèrent : dans la référence Drive, ce bouton est bleu plein; dans l’affiche embarquée, il est blanc à contour. L’écran présenté utilise un vrai bouton HTML blanc à contour avec flèche.

## Affiches aplaties : limite et options

Les visuels Coiffeur fournis sont des affiches aplaties : textes et illustrations de commandes font partie des pixels, sans calque séparé. Dans la version présentée, les libellés et commandes fonctionnels sont des éléments HTML; ils recouvrent les parties correspondantes de l’affiche. Le bouton Écouter est remplacé par le lecteur dans le même emplacement; le bouton « Suivant » est fixe. Un masque non interactif cache aussi la main dessinée qui pointe vers l’ancienne commande.

Cette méthode est ajustée à l’affiche V10 embarquée, **pas à la référence Drive**. Elle dépend des positions et du ratio de l’image; changer de source, de variante linguistique ou de composition peut faire ressortir des éléments imprimés ou imposer de nouveaux masques. C’est une superposition, pas une séparation propre des calques. Pour Coiffeuse et Esthéticienne, l’interface utilise des recadrages de présentateur sans boutons ni texte intégrés, avec les textes et contrôles séparés en HTML.

Solutions pour éviter durablement les superpositions fragiles sur Coiffeur :
1. fournir le décor/présentateur propre sans texte ni commandes (idéalement le fichier source en calques), puis reconstruire les libellés et contrôles en HTML;
2. faire approuver une version nettoyée du décor choisi — en conservant mascotte et salon — puis utiliser cette image comme seul fond;
3. garder provisoirement l’affiche aplatie avec les superpositions actuelles et revalider chaque variante d’image, langue et ratio après tout changement.

La référence Drive et l’affiche du paquet ne sont pas interchangeables sans accord : leurs ratios et compositions diffèrent. Le comparatif les montre côte à côte plutôt que de masquer cette différence.

## Audio : contrôle technique et écoute

Le navigateur a sélectionné les fichiers propres à chaque spécialité et les a lus jusqu’à leur événement `ended` aux deux tailles :

| Spécialité | Fichier chargé | Durée navigateur |
|---|---|---:|
| Coiffeur | `vo-presentation-coiffeur.mp3` | 12,434 s |
| Coiffeuse | `vo-presentation-coiffeuse.mp3` | 11,625 s |
| Esthéticienne | `vo-presentation-esth.mp3` | 13,035 s |

Ce sont des **contrôles techniques**. Je n’ai pas entendu les paroles ni fait transcrire les trois MP3; je ne peux donc pas certifier par écoute que chaque voix et chaque texte parlé correspondent à la spécialité. Les noms de fichier et le routage correct ne prouvent pas le contenu verbal. Pour fermer cette vérification, il faut une écoute humaine des trois pistes (liens : [Coiffeur](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/audio/vo-presentation-coiffeur.mp3), [Coiffeuse](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/audio/vo-presentation-coiffeuse.mp3), [Esthéticienne](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/audio/vo-presentation-esth.mp3)) et noter séparément le résultat de chaque piste.

## À valider encore sur Android

Pas de compilation ni d’essai Android réalisé. Restent à vérifier sur appareil/WebView réel : tailles sûres et densités, toucher des commandes et du seek, navigation système/retour, cycle de vie et reprise, focus audio/interruption système, et absence de chevauchement avec les zones système. Les captures et rectangles ci-dessus sont uniquement des preuves navigateur.
