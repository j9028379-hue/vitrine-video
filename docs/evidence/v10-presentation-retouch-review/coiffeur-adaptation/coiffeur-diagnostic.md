# Coiffeur — diagnostic direct application et adaptation responsive

Date de vérification : 2026-11-25.

## Diagnostic avant correction

La comparaison a été faite sur le rendu direct de `s-presentation-beaute`, avec la route Coiffeur et l'image de référence existante `coiffeur-fr.webp`, et non uniquement sur la planche comparative.

| Rendu direct avant correction | Limite du viewport | Cadre poster conservé | Bande haute | Bande basse |
|---|---:|---:|---:|---:|
| petit téléphone | 320 × 640 | 318,74 × 571,07 | 34,47 px | 34,46 px |
| grand téléphone | 430 × 932 | 427,88 × 766,60 | 82,70 px | 82,70 px |

Conclusion : les bandes étaient bien présentes dans l'application. Elles ne provenaient donc pas seulement de la planche comparative. Elles étaient la conséquence du mode `contain` appliqué à l'affiche complète : le ratio de référence Coiffeur est `768/1376 = 0,55814`, plus large que les ratios des deux téléphones (`0,5` et `0,4614`). Agrandir l'affiche jusqu'à la hauteur complète aurait nécessairement coupé les bords latéraux ou déformé l'affiche.

## Correction appliquée

- L'affiche de premier plan reste l'asset de référence existant, à son ratio exact, centrée dans la hauteur réellement disponible.
- Aucun personnage, décor, texte imprimé, contrôle audio ou bouton `Suivant` n'est coupé ou étiré.
- Les bandes résiduelles sont remplacées seulement pour Coiffeur par un remplissage visuel non interactif, flouté et peu contrasté, dérivé du même asset existant. Il ne remplace pas l'affiche de premier plan et n'est pas cliquable.
- Coiffeuse et Esthéticienne ne reçoivent pas cette classe ni ce remplissage : leurs présentations et leurs assets restent inchangés.
- Aucun fichier image de référence n'a été modifié.

## Preuves après correction

- `320x640-coiffeur-fill-idle.png`
- `430x932-coiffeur-fill-idle.png`
- `320x640-coiffeur-fill-playing.png`
- `430x932-coiffeur-fill-playing.png`
- `coiffeur-height-fit-small-large.png` — comparaison petit/grand téléphone avec la limite exacte du viewport matérialisée en orange.
- `coiffeur-fill-report.json` — mesures DOM avant lecture et pendant lecture.
