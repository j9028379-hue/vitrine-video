# Beauté T1 — adaptation indépendante (état du 25 novembre 2026)

Le parcours actif des trois spécialités Beauté T1 utilise maintenant l’identité de package `BEAUTE-T1-ADAPTE/1.0.0`, et non le montage historique `BEAUTE-T1/1.0.1`. Le ZIP founder historique reste inchangé, vérifié par SHA-256 et conservé pour référence/tests; Gradle exclut seulement cet ancien ZIP des assets APK. Aucun gabarit Beauté T4 n’a été commencé.

## Contrats actifs

- Le formulaire garde exactement `salon`, `service`, `ville`, `contact`, `prix`; seuls salon et service sont requis. Le guide de capture fondateur (12 états, quatre scènes) est copié sans modification dans le package dérivé.
- Le plan d’images dérive des 13 opérations déclarées de Commerce T2 (720×1280, 30 i/s, 900 images), avec durées de capture Beauté de 6/7/7/7 s et text overlays liés aux champs Beauté. La cadence des scènes de sortie du contrat source T2 est préservée.
- Les quatre pistes Commerce T2 conservent leur ordre, leurs crédits, leurs identifiants source et leurs points de départ. Les coffres sont rechiffrés avec l’identité et la version Beauté; le profil de rotation est `beauty_t1_commerce_t2_cycle_v1`, `cycle_4_apres_succes`. Le moteur existant ne valide le tour qu’après un rendu vérifié réussi.
- Les extraits de voix de démonstration Commerce T2 ne sont pas copiés. Le rendu Beauté désactive l’audio des captures parce que le remappage de vitesse requis par les durées Beauté ne doit pas altérer la voix du commerçant; la bande-son active reste les quatre pistes musicales. Le réglage technique est adapté du profil T2, mais l’écoute créative Beauté reste à valider par le fondateur. Content ID n’est pas vérifié.
- Le fond des coins d’écran reprend le fond ivoire de la maquette. Aucun état spécial n’est présélectionné; le bouton « Suivant » de spécialité reste inactif avant un vrai choix, la sélection est conservée au retour, et seul le format effectivement sélectionné reçoit son contour visuel.

## Vérification / limites

Le générateur et le vérificateur du package sont `tools/build_beauty_t1_t2_adaptation.py` et `tools/verify_beauty_t1_t2_adaptation.py`. Le workflow Android existant construit le package, exécute les tests et audite son inclusion dans le Release APK. Une signature CI éphémère, si utilisée par ce workflow, reste une signature de vérification et non une signature de production. Aucune validation physique ni validation finale n’est revendiquée : le fondateur seul décide après essai sur appareil.
