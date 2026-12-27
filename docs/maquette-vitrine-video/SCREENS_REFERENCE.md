# VITRINE VIDÉO — Référence des écrans (maquette actuelle)
Catalogue construit depuis WIRING_MAP/01_SCREEN_ROUTE_CATALOG.json (30 écran·PRINT) + états détectés par balayage source (5 overlays/états). Statut global : OBSERVÉ ; champs individuels = voir JSON.
| screen_id | titre | point d'entrée |
|---|---|---|
| s-splash | Splash / boot (Splash / boot) | `etapes/index.html?ecran=langue&lang=fr` |
| s-lang | Langue (Language selection) | `etapes/index.html?ecran=langue&lang=fr` |
| s-intro | Introduction (Introduction) | `etapes/index.html?ecran=accueil&lang=fr` |
| s-sector | Sélection du secteur (Sector selection) | `parcours/index.html?ecran=secteurs&lang=fr` |
| s-presentation-commerce | Présentation Commerce (General retail presentation) | `presentations/index.html?ecran=commerce&lang=fr` |
| s-formats-commerce | Formats Commerce (General retail formats) | `formats/index.html?secteur=commerce&lang=fr` |
| s-presentation-resto | Présentation Restauration (Food service presentation) | `presentations/index.html?ecran=restauration&lang=fr` |
| s-formats-resto | Formats Restauration (Food service formats) | `formats/index.html?secteur=restauration&lang=fr` |
| s-specialty | Spécialité (Beauty specialty) | `parcours/index.html?ecran=specialites&lang=fr` |
| s-presentation-beaute | Présentation Beauté (Beauty presentation) | `presentations/index.html?ecran=coiffeur&lang=fr` |
| s-formats-beaute | Formats Beauté (Beauty formats) | `parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr` |
| s-montre | Montre / aperçu modèle (Show a model / preview) | `index.html?format=t1&specialite=coiffeur&lang=fr` |
| s-questions | Questions (Questions) | `suite/index.html?ecran=questions&format=t1&lang=fr` |
| s-guide-intro | Guide introductif (Filming guide introduction) | `avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr` |
| s-film-intro | Introduction au tournage (Parle fort / speak clearly before filming) | `avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr` |
| s-capture | Capture / guide de scène (Scene guide / capture) | `scenes/guide.html?format=t1&scene=1&lang=fr` |
| s-loading | Chargement (Loading / rendering) | `suite/index.html?ecran=chargement&format=t1&lang=fr` |
| s-result | Résultat (Final result) | `resultat/index.html?lang=fr` |
| s-abonnement | Abonnement (Three free videos used) | `etapes/index.html?ecran=abonnement&lang=fr` |
| s-pays | Pays (Country selection) | `pays/index.html?lang=fr` |
| s-abo-choix | Choix de l’abonnement (Pass selection) | `pass/index.html?country=BJ&lang=fr` |
| s-payer | Paiement (TEST_ONLY activation) | `pass/index.html?country=BJ&lang=fr` |
| s-active-express | Activation Express (Express activation) | `etapes/index.html?ecran=actif-express&lang=fr` |
| s-active-pro | Activation Pro (Pro activation) | `etapes/index.html?ecran=actif-pro&lang=fr` |
| s-echec | Échec (Activation failure) | `suite/index.html?ecran=echec&format=t1&lang=fr` |
| s-result-express | Résultat Express (Express result) | `resultat/index.html?mode=express&lang=fr` |
| s-result-pro | Résultat Pro (Pro result) | `resultat/index.html?mode=pro&lang=fr` |
| s-renouvellement | Fin du Pass — renouvellement (Pass ended — renewal) | `renouvellement/index.html?mode=expire&lang=fr` |
| s-no-network | Absence de réseau (Network unavailable) | `etapes/index.html?ecran=hors-ligne&lang=fr` |
| s-free-preview | Aperçu gratuit (gratuit et illimité) (Free, unlimited preview) | `apercu-gratuit/index.html?lang=fr` |
| None | None | `` |
| None | None | `` |
| s-payer-simulation-modal | Dialogue simulation de paiement (overlay modal) | `pass/ pass.js openSimulation()` |
| s-result-fullscreen | Plein écran résultat (même vidéo, sans rechargement) | `resultat/resultat.js (#open-full)` |
| s-restart-confirm | Dialogue « Recommencer une nouvelle publicité » | `resultat/resultat.js (#restart-dialog/confirm)` |
| s-render-progress-bar | Barre de progression de montage (in-page) | `resultat/resultat.js (#render-progress)` |
| s-guide-etats-avant-tournage | Étapes guide intro A→D (ready/en-cours/done) | `avant-tournage/guide-intro.html` |

## Détails par écran

### s-splash
- **title** : Splash / boot (Splash / boot)
- **route_or_entry** : etapes/index.html?ecran=langue&lang=fr
- **source_files** : ["etapes/index.html?ecran=langue&lang=fr", "boot alias; no dedicated page", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "boot alias to s-lang; no dedicated splash", "availability": "boot-alias", "direct_access": "etapes/index.html?ecran=langue&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_components** : ["assets/images/logo.webp"]
- **outgoing_transitions** : [{"trigger": "NAV-1-1", "to": "s-lang", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters"]
- **bridge_method** : None / OPEN
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-lang
- **title** : Langue (Language selection)
- **route_or_entry** : etapes/index.html?ecran=langue&lang=fr
- **source_files** : ["etapes/index.html?ecran=langue&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "etapes/index.html?ecran=langue&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-lang::.lang-card[data-lang=fr]\", \"selector\": \".lang-card[data-lang=fr]\", \"component_kind\": \"language_s", "{\"control_id\": \"s-lang::.lang-card[data-lang=en]\", \"selector\": \".lang-card[data-lang=en]\", \"component_kind\": \"language_s", "{\"control_id\": \"s-lang::#lang-next\", \"selector\": \"#lang-next\", \"component_kind\": \"navigation\", \"event\": \"vitrine:etapes-"]
- **visible_components** : ["assets/images/logo.webp"]
- **outgoing_transitions** : [{"trigger": "s-intro", "to": "NAV-2-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action", "vitrine:etapes-action", "vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action", "vitrine:etapes-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-intro
- **title** : Introduction (Introduction)
- **route_or_entry** : etapes/index.html?ecran=accueil&lang=fr
- **source_files** : ["etapes/index.html?ecran=accueil&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "etapes/index.html?ecran=accueil&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-intro::#intro-back\", \"selector\": \"#intro-back\", \"component_kind\": \"navigation/action\", \"event\": \"vitri", "{\"control_id\": \"s-intro::#pres-hot-audio\", \"selector\": \"#pres-hot-audio\", \"component_kind\": \"audio playback transport\", ", "{\"control_id\": \"s-intro::#pres-track\", \"selector\": \"#pres-track\", \"component_kind\": \"audio playback transport\", \"event\":", "{\"control_id\": \"s-intro::#pres-toggle\", \"selector\": \"#pres-toggle\", \"component_kind\": \"audio playback transport\", \"event", "{\"control_id\": \"s-intro::#pres-back\", \"selector\": \"#pres-back\", \"component_kind\": \"audio playback transport\", \"event\": \"", "{\"control_id\": \"s-intro::#pres-seek\", \"selector\": \"#pres-seek\", \"component_kind\": \"audio playback transport\", \"event\": \"", "{\"control_id\": \"s-intro::#pres-fwd\", \"selector\": \"#pres-fwd\", \"component_kind\": \"audio playback transport\", \"event\": \"LO", "{\"control_id\": \"s-intro::#intro-next\", \"selector\": \"#intro-next\", \"component_kind\": \"navigation/action\", \"event\": \"vitri"]
- **visible_components** : ["assets/images/presentation-accueil.webp", "assets/images/en/presentation-accueil-en.webp"]
- **outgoing_transitions** : [{"trigger": "NAV-3-1", "to": "s-lang", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-sector", "to": "NAV-3-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-lang"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-sector
- **title** : Sélection du secteur (Sector selection)
- **route_or_entry** : parcours/index.html?ecran=secteurs&lang=fr
- **source_files** : ["parcours/index.html?ecran=secteurs&lang=fr", "parcours/index.html + parcours/parcours.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "parcours/index.html?ecran=secteurs&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-sector::#sector-back\", \"selector\": \"#sector-back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:p", "{\"control_id\": \"s-sector::[data-sec=commerce]\", \"selector\": \"[data-sec=commerce]\", \"component_kind\": \"sector selection\",", "{\"control_id\": \"s-sector::[data-sec=beaute]\", \"selector\": \"[data-sec=beaute]\", \"component_kind\": \"sector selection\", \"ev", "{\"control_id\": \"s-sector::[data-sec=resto]\", \"selector\": \"[data-sec=resto]\", \"component_kind\": \"sector selection\", \"even"]
- **visible_components** : ["assets/images/commerce.webp", "assets/images/coiffure.webp", "assets/images/resto.webp"]
- **outgoing_transitions** : [{"trigger": "NAV-4-1", "to": "s-intro", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-presentation-commerce", "to": "NAV-4-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-4-3", "to": "s-specialty", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-presentation-resto", "to": "NAV-4-4", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-intro"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-presentation-commerce
- **title** : Présentation Commerce (General retail presentation)
- **route_or_entry** : presentations/index.html?ecran=commerce&lang=fr
- **source_files** : ["presentations/index.html?ecran=commerce&lang=fr", "presentations/index.html + presentations/presentation.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "presentations/index.html?ecran=commerce&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-presentation-commerce::#com-back\", \"selector\": \"#com-back\", \"component_kind\": \"navigation\", \"event\": \"", "{\"control_id\": \"s-presentation-commerce::#com-pres-hot\", \"selector\": \"#com-pres-hot\", \"component_kind\": \"voice-over play", "{\"control_id\": \"s-presentation-commerce::#com-track\", \"selector\": \"#com-track\", \"component_kind\": \"voice-over player\", \"", "{\"control_id\": \"s-presentation-commerce::#com-toggle\", \"selector\": \"#com-toggle\", \"component_kind\": \"voice-over player\",", "{\"control_id\": \"s-presentation-commerce::#com-back10\", \"selector\": \"#com-back10\", \"component_kind\": \"voice-over player\",", "{\"control_id\": \"s-presentation-commerce::#com-seek\", \"selector\": \"#com-seek\", \"component_kind\": \"voice-over player\", \"ev", "{\"control_id\": \"s-presentation-commerce::#com-fwd10\", \"selector\": \"#com-fwd10\", \"component_kind\": \"voice-over player\", \"", "{\"control_id\": \"s-presentation-commerce::#com-next\", \"selector\": \"#com-next\", \"component_kind\": \"navigation\", \"event\": \""]
- **visible_components** : ["assets/images/presentation-commerce.webp", "assets/images/en/presentation-commerce-en.webp"]
- **outgoing_transitions** : [{"trigger": "NAV-5-1", "to": "s-sector", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-formats-commerce", "to": "NAV-5-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-sector"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:presentation-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:presentation-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:presentation-action", "vitrine:presentation-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:presentation-action", "vitrine:presentation-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-formats-commerce
- **title** : Formats Commerce (General retail formats)
- **route_or_entry** : formats/index.html?secteur=commerce&lang=fr
- **source_files** : ["formats/index.html?secteur=commerce&lang=fr", "formats/index.html + formats/formats.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "formats/index.html?secteur=commerce&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-formats-commerce::#com-formats-back\", \"selector\": \"#com-formats-back\", \"component_kind\": \"navigation\",", "{\"control_id\": \"s-formats-commerce::[data-format=t1]\", \"selector\": \"[data-format=t1]\", \"component_kind\": \"template forma", "{\"control_id\": \"s-formats-commerce::[data-format=t2]\", \"selector\": \"[data-format=t2]\", \"component_kind\": \"template forma", "{\"control_id\": \"s-formats-commerce::[data-format=t3]\", \"selector\": \"[data-format=t3]\", \"component_kind\": \"template forma", "{\"control_id\": \"s-formats-commerce::[data-format=t4]\", \"selector\": \"[data-format=t4]\", \"component_kind\": \"template forma"]
- **visible_components** : ["assets/images/adaptive-crops/commerce-1.webp", "assets/images/adaptive-crops/commerce-2.webp", "assets/images/adaptive-crops/commerce-3.webp", "assets/images/adaptive-crops/commerce-4.webp"]
- **outgoing_transitions** : [{"trigger": "s-presentation-commerce", "to": "NAV-6-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-montre", "to": "NAV-6-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-presentation-commerce"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-presentation-resto
- **title** : Présentation Restauration (Food service presentation)
- **route_or_entry** : presentations/index.html?ecran=restauration&lang=fr
- **source_files** : ["presentations/index.html?ecran=restauration&lang=fr", "presentations/index.html + presentations/presentation.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "presentations/index.html?ecran=restauration&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-presentation-resto::#resto-back\", \"selector\": \"#resto-back\", \"component_kind\": \"navigation\", \"event\": ", "{\"control_id\": \"s-presentation-resto::#resto-pres-hot\", \"selector\": \"#resto-pres-hot\", \"component_kind\": \"voice-over pla", "{\"control_id\": \"s-presentation-resto::#resto-track\", \"selector\": \"#resto-track\", \"component_kind\": \"voice-over player\", ", "{\"control_id\": \"s-presentation-resto::#resto-toggle\", \"selector\": \"#resto-toggle\", \"component_kind\": \"voice-over player\"", "{\"control_id\": \"s-presentation-resto::#resto-back10\", \"selector\": \"#resto-back10\", \"component_kind\": \"voice-over player\"", "{\"control_id\": \"s-presentation-resto::#resto-seek\", \"selector\": \"#resto-seek\", \"component_kind\": \"voice-over player\", \"e", "{\"control_id\": \"s-presentation-resto::#resto-fwd10\", \"selector\": \"#resto-fwd10\", \"component_kind\": \"voice-over player\", ", "{\"control_id\": \"s-presentation-resto::#resto-next\", \"selector\": \"#resto-next\", \"component_kind\": \"navigation\", \"event\": "]
- **visible_components** : ["assets/images/presentation-resto.webp", "assets/images/en/presentation-resto-en.webp"]
- **outgoing_transitions** : [{"trigger": "s-sector", "to": "NAV-7-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-7-2", "to": "s-formats-resto", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-sector"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:presentation-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:presentation-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:presentation-action", "vitrine:presentation-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:presentation-action", "vitrine:presentation-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-formats-resto
- **title** : Formats Restauration (Food service formats)
- **route_or_entry** : formats/index.html?secteur=restauration&lang=fr
- **source_files** : ["formats/index.html?secteur=restauration&lang=fr", "formats/index.html + formats/formats.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "formats/index.html?secteur=restauration&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-formats-resto::#resto-formats-back\", \"selector\": \"#resto-formats-back\", \"component_kind\": \"navigation\"", "{\"control_id\": \"s-formats-resto::[data-format=r1]\", \"selector\": \"[data-format=r1]\", \"component_kind\": \"template format c", "{\"control_id\": \"s-formats-resto::[data-format=r2]\", \"selector\": \"[data-format=r2]\", \"component_kind\": \"template format c", "{\"control_id\": \"s-formats-resto::[data-format=r3]\", \"selector\": \"[data-format=r3]\", \"component_kind\": \"template format c", "{\"control_id\": \"s-formats-resto::[data-format=r4]\", \"selector\": \"[data-format=r4]\", \"component_kind\": \"template format c"]
- **visible_components** : ["assets/images/formats-resto.webp", "assets/images/en/formats-resto-en.webp"]
- **outgoing_transitions** : [{"trigger": "s-presentation-resto", "to": "NAV-8-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-8-2", "to": "s-montre", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-presentation-resto"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-specialty
- **title** : Spécialité (Beauty specialty)
- **route_or_entry** : parcours/index.html?ecran=specialites&lang=fr
- **source_files** : ["parcours/index.html?ecran=specialites&lang=fr", "parcours/index.html + parcours/parcours.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "parcours/index.html?ecran=specialites&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-specialty::#specialty-back\", \"selector\": \"#specialty-back\", \"component_kind\": \"navigation\", \"event\": \"", "{\"control_id\": \"s-specialty::[data-specialty=coiffeur]\", \"selector\": \"[data-specialty=coiffeur]\", \"component_kind\": \"spe", "{\"control_id\": \"s-specialty::[data-specialty=coiffeuse]\", \"selector\": \"[data-specialty=coiffeuse]\", \"component_kind\": \"s", "{\"control_id\": \"s-specialty::[data-specialty=estheticienne]\", \"selector\": \"[data-specialty=estheticienne]\", \"component_k"]
- **visible_components** : ["assets/images/adaptive-crops/specialty-coiffeur.webp", "assets/images/adaptive-crops/specialty-coiffeuse.webp", "assets/images/adaptive-crops/specialty-esth.webp"]
- **outgoing_transitions** : [{"trigger": "s-sector", "to": "NAV-9-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-presentation-beaute", "to": "NAV-9-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-sector"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-presentation-beaute
- **title** : Présentation Beauté (Beauty presentation)
- **route_or_entry** : presentations/index.html?ecran=coiffeur&lang=fr
- **source_files** : ["presentations/index.html?ecran=coiffeur&lang=fr", "presentations/index.html + presentations/presentation.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "paramétré — spécialité coiffeur par défaut", "availability": "available", "direct_access": "presentations/index.html?ecran=coiffeur&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-presentation-beaute::#beaute-pres-back\", \"selector\": \"#beaute-pres-back\", \"component_kind\": \"voice-ove", "{\"control_id\": \"s-presentation-beaute::#beaute-pres-hot\", \"selector\": \"#beaute-pres-hot\", \"component_kind\": \"voice-over ", "{\"control_id\": \"s-presentation-beaute::#beaute-pres-track\", \"selector\": \"#beaute-pres-track\", \"component_kind\": \"voice-o", "{\"control_id\": \"s-presentation-beaute::#beaute-toggle\", \"selector\": \"#beaute-toggle\", \"component_kind\": \"voice-over play", "{\"control_id\": \"s-presentation-beaute::#beaute-back10\", \"selector\": \"#beaute-back10\", \"component_kind\": \"voice-over play", "{\"control_id\": \"s-presentation-beaute::#beaute-seek\", \"selector\": \"#beaute-seek\", \"component_kind\": \"voice-over player\",", "{\"control_id\": \"s-presentation-beaute::#beaute-fwd10\", \"selector\": \"#beaute-fwd10\", \"component_kind\": \"voice-over player", "{\"control_id\": \"s-presentation-beaute::#beaute-pres-next\", \"selector\": \"#beaute-pres-next\", \"component_kind\": \"voice-ove"]
- **visible_components** : ["assets/images/presentation-references/coiffeur-fr.webp", "assets/images/presentation-references/coiffeuse-fr.webp", "assets/images/presentation-references/estheticienne-fr.webp"]
- **outgoing_transitions** : [{"trigger": "NAV-10-1", "to": "s-specialty", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-formats-beaute", "to": "NAV-10-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-specialty"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters"]
- **bridge_method** : None / OPEN
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-formats-beaute
- **title** : Formats Beauté (Beauty formats)
- **route_or_entry** : parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr
- **source_files** : ["parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr", "parcours/index.html + parcours/parcours.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "paramétré — spécialité coiffeur par défaut", "availability": "available", "direct_access": "parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-formats-beaute::#beaute-fmt-back\", \"selector\": \"#beaute-fmt-back\", \"component_kind\": \"navigation\", \"ev", "{\"control_id\": \"s-formats-beaute::[data-format=b1]\", \"selector\": \"[data-format=b1]\", \"component_kind\": \"beauty format se", "{\"control_id\": \"s-formats-beaute::[data-format=b2]\", \"selector\": \"[data-format=b2]\", \"component_kind\": \"beauty format se", "{\"control_id\": \"s-formats-beaute::[data-format=b4]\", \"selector\": \"[data-format=b4]\", \"component_kind\": \"beauty format se", "{\"control_id\": \"s-formats-beaute::[data-beauty-audio-format]\", \"selector\": \"[data-beauty-audio-format]\", \"component_kind"]
- **visible_components** : ["assets/images/adaptive-crops/beauty-1.webp", "assets/images/adaptive-crops/hairdresser-work.webp", "assets/images/adaptive-crops/esthetician-work.webp"]
- **outgoing_transitions** : [{"trigger": "s-presentation-beaute", "to": "NAV-11-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-montre", "to": "NAV-11-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-presentation-beaute"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-montre
- **title** : Montre / aperçu modèle (Show a model / preview)
- **route_or_entry** : index.html?format=t1&specialite=coiffeur&lang=fr
- **source_files** : ["index.html?format=t1&specialite=coiffeur&lang=fr", "index.html + preview.js / page-local handlers", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct shell", "availability": "available", "direct_access": "index.html?format=t1&specialite=coiffeur&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-montre::#montre-back\", \"selector\": \"#montre-back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:m", "{\"control_id\": \"s-montre::#montre-hot\", \"selector\": \"#montre-hot\", \"component_kind\": \"navigation\", \"event\": \"vitrine:mon", "{\"control_id\": \"s-montre::#montre-track\", \"selector\": \"#montre-track\", \"component_kind\": \"preview audio player\", \"event\"", "{\"control_id\": \"s-montre::#montre-toggle\", \"selector\": \"#montre-toggle\", \"component_kind\": \"preview audio player\", \"even", "{\"control_id\": \"s-montre::#montre-back10\", \"selector\": \"#montre-back10\", \"component_kind\": \"preview audio player\", \"even", "{\"control_id\": \"s-montre::#montre-seek\", \"selector\": \"#montre-seek\", \"component_kind\": \"preview audio player\", \"event\": ", "{\"control_id\": \"s-montre::#montre-fwd10\", \"selector\": \"#montre-fwd10\", \"component_kind\": \"preview audio player\", \"event\"", "{\"control_id\": \"s-montre::#montre-next\", \"selector\": \"#montre-next\", \"component_kind\": \"navigation\", \"event\": \"vitrine:m"]
- **visible_components** : ["assets/images/montre.webp", "assets/images/en/montre-en.webp"]
- **outgoing_transitions** : [{"trigger": "s-formats-commerce", "to": "NAV-12-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-formats-resto", "to": "NAV-12-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-12-3", "to": "s-formats-beaute", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-questions", "to": "NAV-12-4", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-formats-commerce", "s-formats-resto", "s-formats-beaute"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:montre-action", "vitrine:montre-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:montre-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:montre-action", "vitrine:montre-action", "vitrine:montre-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:montre-action", "vitrine:montre-action", "vitrine:montre-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]
- **open_questions** : ["#montre-hot: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-questions
- **title** : Questions (Questions)
- **route_or_entry** : suite/index.html?ecran=questions&format=t1&lang=fr
- **source_files** : ["suite/index.html?ecran=questions&format=t1&lang=fr", "suite/index.html + suite/suite.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "suite/index.html?ecran=questions&format=t1&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-questions::#questions-back\", \"selector\": \"#questions-back\", \"component_kind\": \"navigation\", \"event\": \"", "{\"control_id\": \"s-questions::#q-nom\", \"selector\": \"#q-nom\", \"component_kind\": \"question field\", \"event\": \"DOM input/chan", "{\"control_id\": \"s-questions::#q-produit\", \"selector\": \"#q-produit\", \"component_kind\": \"question field\", \"event\": \"DOM in", "{\"control_id\": \"s-questions::#q-prix\", \"selector\": \"#q-prix\", \"component_kind\": \"question field\", \"event\": \"DOM input/ch", "{\"control_id\": \"s-questions::#q-accroche\", \"selector\": \"#q-accroche\", \"component_kind\": \"question field\", \"event\": \"DOM ", "{\"control_id\": \"s-questions::#q-promo\", \"selector\": \"#q-promo\", \"component_kind\": \"question field\", \"event\": \"DOM input/", "{\"control_id\": \"s-questions::#q-fin\", \"selector\": \"#q-fin\", \"component_kind\": \"question field\", \"event\": \"DOM input/chan", "{\"control_id\": \"s-questions::#q-quartier\", \"selector\": \"#q-quartier\", \"component_kind\": \"question field\", \"event\": \"DOM ", "{\"control_id\": \"s-questions::#q-whatsapp\", \"selector\": \"#q-whatsapp\", \"component_kind\": \"question field\", \"event\": \"DOM ", "{\"control_id\": \"s-questions::#questions-next\", \"selector\": \"#questions-next\", \"component_kind\": \"form submission\", \"even"]
- **visible_components** : ["assets/images/logo.webp"]
- **outgoing_transitions** : [{"trigger": "s-montre", "to": "NAV-13-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-13-2", "to": "s-guide-intro", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-montre"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : sessionStorage answer map + native SessionLifecycleManager responses; UI checkpoint V10UiCheckpointStore where enabled
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:suite-action", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "vitrine:suite-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:suite-action", "vitrine:suite-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:suite-action", "vitrine:suite-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-guide-intro
- **title** : Guide introductif (Filming guide introduction)
- **route_or_entry** : avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr
- **source_files** : ["avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr", "avant-tournage/guide-intro.html + avant-tournage/avant-tournage.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr", "required_state": ["language"], "route_parameters": ["format", "specialite?", "scene"]}
- **visible_controls** : ["{\"control_id\": \"s-guide-intro::#guide-intro-back\", \"selector\": \"#guide-intro-back\", \"component_kind\": \"navigation\", \"eve", "{\"control_id\": \"s-guide-intro::#guide-intro-next\", \"selector\": \"#guide-intro-next\", \"component_kind\": \"navigation\", \"eve"]
- **visible_components** : ["assets/images/logo.webp"]
- **outgoing_transitions** : [{"trigger": "s-questions", "to": "NAV-14-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-14-2", "to": "s-capture", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-questions"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-film-intro
- **title** : Introduction au tournage (Parle fort / speak clearly before filming)
- **route_or_entry** : avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr
- **source_files** : ["avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr", "avant-tournage/parle-fort.html + avant-tournage/avant-tournage.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct / natif ensuite", "availability": "available", "direct_access": "avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr", "required_state": ["language"], "route_parameters": ["format", "specialite?", "scene"]}
- **visible_controls** : ["{\"control_id\": \"s-film-intro::#film-intro-back\", \"selector\": \"#film-intro-back\", \"component_kind\": \"navigation\", \"event\"", "{\"control_id\": \"s-film-intro::#film-intro-start\", \"selector\": \"#film-intro-start\", \"component_kind\": \"navigation\", \"even"]
- **visible_components** : ["assets/images/scene-film-intro.webp", "assets/images/en/scene-film-intro-en.webp"]
- **outgoing_transitions** : [{"trigger": "NAV-15-1", "to": "s-capture", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-capture"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-capture
- **title** : Capture / guide de scène (Scene guide / capture)
- **route_or_entry** : scenes/guide.html?format=t1&scene=1&lang=fr
- **source_files** : ["scenes/guide.html?format=t1&scene=1&lang=fr", "scenes/guide.html + scenes/guide.js; review uses previsualisation/vue.html", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "Web guide only — CameraX unavailable in browser", "availability": "available", "direct_access": "scenes/guide.html?format=t1&scene=1&lang=fr", "required_state": ["language"], "route_parameters": ["format", "specialite?", "scene"]}
- **visible_controls** : ["{\"control_id\": \"s-capture::#flow-back\", \"selector\": \"#flow-back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:scen", "{\"control_id\": \"s-capture::#guide-audio-toggle\", \"selector\": \"#guide-audio-toggle\", \"component_kind\": \"scene guide/recap", "{\"control_id\": \"s-capture::#guide-audio-back\", \"selector\": \"#guide-audio-back\", \"component_kind\": \"scene guide/recap voi", "{\"control_id\": \"s-capture::#guide-audio-seek\", \"selector\": \"#guide-audio-seek\", \"component_kind\": \"scene guide/recap voi", "{\"control_id\": \"s-capture::#guide-audio-forward\", \"selector\": \"#guide-audio-forward\", \"component_kind\": \"scene guide/rec", "{\"control_id\": \"s-capture::#flow-start\", \"selector\": \"#flow-start\", \"component_kind\": \"start filming\", \"event\": \"vitrine", "{\"control_id\": \"s-capture::#flow-recap-btn\", \"selector\": \"#flow-recap-btn\", \"component_kind\": \"scene guide/recap voice\",", "{\"control_id\": \"s-capture::#flow-play\", \"selector\": \"#flow-play\", \"component_kind\": \"native capture review video player\"", "{\"control_id\": \"s-capture::#flow-sound\", \"selector\": \"#flow-sound\", \"component_kind\": \"native capture review video playe", "{\"control_id\": \"s-capture::#flow-pause\", \"selector\": \"#flow-pause\", \"component_kind\": \"native capture review video playe", "{\"control_id\": \"s-capture::#flow-redo\", \"selector\": \"#flow-redo\", \"component_kind\": \"retake\", \"event\": \"vitrine:review-a", "{\"control_id\": \"s-capture::#flow-next\", \"selector\": \"#flow-next\", \"component_kind\": \"accept/next/render\", \"event\": \"vitr"]
- **visible_components** : ["#capture-root"]
- **outgoing_transitions** : [{"trigger": "s-guide-intro", "to": "NAV-16-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-16-2", "to": "s-film-intro", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-loading", "to": "NAV-16-3", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-16-4", "to": "s-result", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-guide-intro", "s-capture"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:scene-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:scene-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_VIDEO", "LOCAL_HTML_VIDEO", "LOCAL_HTML_VIDEO", "vitrine:review-action", "vitrine:review-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:scene-action", "vitrine:scene-action", "vitrine:review-action", "vitrine:review-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:scene-action", "vitrine:scene-action", "vitrine:review-action", "vitrine:review-action"]
- **bridge_method** : VitrineAndroid.handleHostRequest(camera.open) after Parle fort; CameraXSceneRecorder
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-loading
- **title** : Chargement (Loading / rendering)
- **route_or_entry** : suite/index.html?ecran=chargement&format=t1&lang=fr
- **source_files** : ["suite/index.html?ecran=chargement&format=t1&lang=fr", "suite/index.html + suite/suite.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "overlay contract — no native progress in browser", "availability": "available", "direct_access": "suite/index.html?ecran=chargement&format=t1&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_components** : ["native render overlay"]
- **outgoing_transitions** : [{"trigger": "NAV-17-1", "to": "s-free-preview", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-17-2", "to": "s-no-network", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters"]
- **bridge_method** : VitrineAndroid.handleHostRequest(render.prepare)
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-result
- **title** : Résultat (Final result)
- **route_or_entry** : resultat/index.html?lang=fr
- **source_files** : ["resultat/index.html?lang=fr", "resultat/index.html + resultat/resultat.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "native MP4 required — browser surface only", "availability": "available", "direct_access": "resultat/index.html?lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-result::#video-play\", \"selector\": \"#video-play\", \"component_kind\": \"final HTML video player\", \"event\":", "{\"control_id\": \"s-result::#balance-value\", \"selector\": \"#balance-value\", \"component_kind\": \"credit counter display\", \"ev", "{\"control_id\": \"s-result::#share\", \"selector\": \"#share\", \"component_kind\": \"share\", \"event\": \"vitrine:result-action\", \"a", "{\"control_id\": \"s-result::#save\", \"selector\": \"#save\", \"component_kind\": \"save\", \"event\": \"vitrine:result-action\", \"acti", "{\"control_id\": \"s-result::#restart\", \"selector\": \"#restart\", \"component_kind\": \"new creation\", \"event\": \"vitrine:result-"]
- **visible_components** : ["assets/images/video-result.webp", "assets/images/en/video-result-en.webp"]
- **outgoing_transitions** : [{"trigger": "NAV-18-1", "to": "s-abonnement", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-formats-commerce", "to": "NAV-18-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-18-3", "to": "s-formats-resto", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-formats-beaute", "to": "NAV-18-4", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["LOCAL_HTML_VIDEO", "DISPLAY_ONLY", "vitrine:result-action", "vitrine:result-action", "vitrine:result-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:result-action", "vitrine:result-action", "vitrine:result-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:result-action", "vitrine:result-action", "vitrine:result-action"]
- **bridge_method** : VitrineAndroid.handleHostRequest(share.whatsapp/export.save)
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-abonnement
- **title** : Abonnement (Three free videos used)
- **route_or_entry** : etapes/index.html?ecran=abonnement&lang=fr
- **source_files** : ["etapes/index.html?ecran=abonnement&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "etapes/index.html?ecran=abonnement&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-abonnement::#abo-back\", \"selector\": \"#abo-back\", \"component_kind\": \"navigation/action\", \"event\": \"vitr", "{\"control_id\": \"s-abonnement::#abo-audio\", \"selector\": \"#abo-audio\", \"component_kind\": \"audio playback transport\", \"even", "{\"control_id\": \"s-abonnement::#abo-track\", \"selector\": \"#abo-track\", \"component_kind\": \"audio playback transport\", \"even", "{\"control_id\": \"s-abonnement::#abo-toggle\", \"selector\": \"#abo-toggle\", \"component_kind\": \"audio playback transport\", \"ev", "{\"control_id\": \"s-abonnement::#abo-back10\", \"selector\": \"#abo-back10\", \"component_kind\": \"audio playback transport\", \"ev", "{\"control_id\": \"s-abonnement::#abo-seek\", \"selector\": \"#abo-seek\", \"component_kind\": \"audio playback transport\", \"event\"", "{\"control_id\": \"s-abonnement::#abo-fwd10\", \"selector\": \"#abo-fwd10\", \"component_kind\": \"audio playback transport\", \"even", "{\"control_id\": \"s-abonnement::#abo-next\", \"selector\": \"#abo-next\", \"component_kind\": \"navigation/action\", \"event\": \"vitr", "{\"control_id\": \"s-abonnement::#abo-restart\", \"selector\": \"#abo-restart\", \"component_kind\": \"navigation/action\", \"event\":"]
- **visible_components** : ["logo + live test-pass UI"]
- **outgoing_transitions** : [{"trigger": "NAV-19-1", "to": "s-result", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-19-2", "to": "s-pays", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-sector"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:etapes-action", "vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action", "vitrine:etapes-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-pays
- **title** : Pays (Country selection)
- **route_or_entry** : pays/index.html?lang=fr
- **source_files** : ["pays/index.html?lang=fr", "pays/index.html + pays/pays.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "pays/index.html?lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-pays::#pays-back\", \"selector\": \"#pays-back\", \"component_kind\": \"navigation\", \"event\": \"DIRECT_LOCATION", "{\"control_id\": \"s-pays::#pays-NG\", \"selector\": \"#pays-NG\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-GH\", \"selector\": \"#pays-GH\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-BJ\", \"selector\": \"#pays-BJ\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-BF\", \"selector\": \"#pays-BF\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-CI\", \"selector\": \"#pays-CI\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-NE\", \"selector\": \"#pays-NE\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-SN\", \"selector\": \"#pays-SN\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-TG\", \"selector\": \"#pays-TG\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-ML\", \"selector\": \"#pays-ML\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-CM\", \"selector\": \"#pays-CM\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-KE\", \"selector\": \"#pays-KE\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-RW\", \"selector\": \"#pays-RW\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-ZA\", \"selector\": \"#pays-ZA\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-UG\", \"selector\": \"#pays-UG\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-TZ\", \"selector\": \"#pays-TZ\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays"]
- **visible_components** : ["logo + 15 live country buttons"]
- **outgoing_transitions** : [{"trigger": "NAV-20-1", "to": "s-abonnement", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-abo-choix", "to": "NAV-20-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-abonnement"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["DIRECT_LOCATION_NAVIGATION", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-abo-choix
- **title** : Choix de l’abonnement (Pass selection)
- **route_or_entry** : pass/index.html?country=BJ&lang=fr
- **source_files** : ["pass/index.html?country=BJ&lang=fr", "pass/index.html + pass/pass.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "alias → s-pass", "availability": "available", "direct_access": "pass/index.html?country=BJ&lang=fr", "required_state": ["language"], "route_parameters": ["country?", "ecran?", "pass?"]}
- **visible_controls** : ["{\"control_id\": \"s-abo-choix::#ac-back\", \"selector\": \"#ac-back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:pass-a", "{\"control_id\": \"s-abo-choix::#ac-audio-express\", \"selector\": \"#ac-audio-express\", \"component_kind\": \"pass audio preview\"", "{\"control_id\": \"s-abo-choix::#ac-track-express\", \"selector\": \"#ac-track-express\", \"component_kind\": \"pass audio preview\"", "{\"control_id\": \"s-abo-choix::#ac-toggle-express\", \"selector\": \"#ac-toggle-express\", \"component_kind\": \"pass audio previe", "{\"control_id\": \"s-abo-choix::#ac-back10-express\", \"selector\": \"#ac-back10-express\", \"component_kind\": \"pass audio previe", "{\"control_id\": \"s-abo-choix::#ac-seek-express\", \"selector\": \"#ac-seek-express\", \"component_kind\": \"pass audio preview\", ", "{\"control_id\": \"s-abo-choix::#ac-fwd10-express\", \"selector\": \"#ac-fwd10-express\", \"component_kind\": \"pass audio preview\"", "{\"control_id\": \"s-abo-choix::#ac-choose-express\", \"selector\": \"#ac-choose-express\", \"component_kind\": \"pass audio previe", "{\"control_id\": \"s-abo-choix::#ac-audio-pro\", \"selector\": \"#ac-audio-pro\", \"component_kind\": \"pass audio preview\", \"event", "{\"control_id\": \"s-abo-choix::#ac-track-pro\", \"selector\": \"#ac-track-pro\", \"component_kind\": \"pass audio preview\", \"event", "{\"control_id\": \"s-abo-choix::#ac-toggle-pro\", \"selector\": \"#ac-toggle-pro\", \"component_kind\": \"pass audio preview\", \"eve", "{\"control_id\": \"s-abo-choix::#ac-back10-pro\", \"selector\": \"#ac-back10-pro\", \"component_kind\": \"pass audio preview\", \"eve", "{\"control_id\": \"s-abo-choix::#ac-seek-pro\", \"selector\": \"#ac-seek-pro\", \"component_kind\": \"pass audio preview\", \"event\":", "{\"control_id\": \"s-abo-choix::#ac-fwd10-pro\", \"selector\": \"#ac-fwd10-pro\", \"component_kind\": \"pass audio preview\", \"event", "{\"control_id\": \"s-abo-choix::#ac-choose-pro\", \"selector\": \"#ac-choose-pro\", \"component_kind\": \"choose pass\", \"event\": \"v"]
- **visible_components** : ["live Express/Pro cards"]
- **outgoing_transitions** : [{"trigger": "NAV-21-1", "to": "s-pays", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-payer", "to": "NAV-21-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-21-3", "to": "s-active-express", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-21-4", "to": "s-active-pro", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-pays"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:pass-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:pass-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:pass-action", "vitrine:pass-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:pass-action", "vitrine:pass-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-payer
- **title** : Paiement (TEST_ONLY activation)
- **route_or_entry** : pass/index.html?country=BJ&lang=fr
- **source_files** : ["pass/index.html?country=BJ&lang=fr", "pass/index.html?ecran=payer + pass/pass.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "alias → s-pass; no checkout", "availability": "available", "direct_access": "pass/index.html?country=BJ&lang=fr", "required_state": ["language"], "route_parameters": ["country?", "ecran?", "pass?"]}
- **visible_controls** : ["{\"control_id\": \"s-payer::#pay-now\", \"selector\": \"#pay-now\", \"component_kind\": \"TEST_ONLY payment activation\", \"event\": \"", "{\"control_id\": \"s-payer::#pay-later\", \"selector\": \"#pay-later\", \"component_kind\": \"cancel/back\", \"event\": \"vitrine:pass-"]
- **visible_components** : ["live simulation UI"]
- **outgoing_transitions** : [{"trigger": "NAV-22-1", "to": "s-abo-choix", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-22-2", "to": "s-active-express", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-active-pro", "to": "NAV-22-3", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-22-4", "to": "s-echec", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-abo-choix"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:pass-action", "vitrine:pass-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:pass-action", "vitrine:pass-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:pass-action", "vitrine:pass-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]
- **open_questions** : ["#pay-later: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-active-express
- **title** : Activation Express (Express activation)
- **route_or_entry** : etapes/index.html?ecran=actif-express&lang=fr
- **source_files** : ["etapes/index.html?ecran=actif-express&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "etapes/index.html?ecran=actif-express&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-active-express::#active-mes-pubs\", \"selector\": \"#active-mes-pubs\", \"component_kind\": \"navigation/actio"]
- **visible_components** : ["live test activation UI"]
- **outgoing_transitions** : [{"trigger": "s-result-express", "to": "NAV-23-1", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-active-pro
- **title** : Activation Pro (Pro activation)
- **route_or_entry** : etapes/index.html?ecran=actif-pro&lang=fr
- **source_files** : ["etapes/index.html?ecran=actif-pro&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "etapes/index.html?ecran=actif-pro&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-active-pro::#active-mes-pubs-pro\", \"selector\": \"#active-mes-pubs-pro\", \"component_kind\": \"navigation/a"]
- **visible_components** : ["live test activation UI"]
- **outgoing_transitions** : [{"trigger": "NAV-24-1", "to": "s-result-pro", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-echec
- **title** : Échec (Activation failure)
- **route_or_entry** : suite/index.html?ecran=echec&format=t1&lang=fr
- **source_files** : ["suite/index.html?ecran=echec&format=t1&lang=fr", "suite/index.html + suite/suite.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct / restore gap", "availability": "available", "direct_access": "suite/index.html?ecran=echec&format=t1&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-echec::#echec-retry\", \"selector\": \"#echec-retry\", \"component_kind\": \"retry purchase\", \"event\": \"vitrin", "{\"control_id\": \"s-echec::#echec-video\", \"selector\": \"#echec-video\", \"component_kind\": \"catalogued selector absent from a"]
- **visible_components** : ["live retry UI"]
- **outgoing_transitions** : [{"trigger": "NAV-25-1", "to": "s-abonnement", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-25-2", "to": "s-result", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **back_behavior** : ["s-montre"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:suite-action", "OPEN"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:suite-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:suite-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]
- **open_questions** : ["#echec-video: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-result-express
- **title** : Résultat Express (Express result)
- **route_or_entry** : resultat/index.html?mode=express&lang=fr
- **source_files** : ["resultat/index.html?mode=express&lang=fr", "resultat/index.html + resultat/resultat.js; old selectors not matched", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "legacy alias to shared active s-result", "availability": "shared-result-alias", "direct_access": "resultat/index.html?mode=express&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-result-express::#video-play\", \"selector\": \"#video-play\", \"component_kind\": \"catalogue-only Express/Pro", "{\"control_id\": \"s-result-express::#share\", \"selector\": \"#share\", \"component_kind\": \"catalogue-only Express/Pro result se", "{\"control_id\": \"s-result-express::#restart\", \"selector\": \"#restart\", \"component_kind\": \"catalogue-only Express/Pro resul", "{\"control_id\": \"s-result-express::#save\", \"selector\": \"#save\", \"component_kind\": \"catalogue-only Express/Pro result sele"]
- **visible_components** : ["private native preview + live actions"]
- **outgoing_transitions** : [{"trigger": "s-formats-commerce", "to": "NAV-26-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-26-3", "to": "s-formats-resto", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-formats-beaute", "to": "NAV-26-4", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["OPEN", "OPEN", "OPEN", "OPEN"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters"]
- **bridge_method** : None / OPEN
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]
- **open_questions** : ["#video-play: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#share: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#restart: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#save: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-result-pro
- **title** : Résultat Pro (Pro result)
- **route_or_entry** : resultat/index.html?mode=pro&lang=fr
- **source_files** : ["resultat/index.html?mode=pro&lang=fr", "resultat/index.html + resultat/resultat.js; old selectors not matched", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "legacy alias to shared active s-result", "availability": "shared-result-alias", "direct_access": "resultat/index.html?mode=pro&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-result-pro::#video-play\", \"selector\": \"#video-play\", \"component_kind\": \"catalogue-only Express/Pro res", "{\"control_id\": \"s-result-pro::#share\", \"selector\": \"#share\", \"component_kind\": \"catalogue-only Express/Pro result select", "{\"control_id\": \"s-result-pro::#restart\", \"selector\": \"#restart\", \"component_kind\": \"catalogue-only Express/Pro result se", "{\"control_id\": \"s-result-pro::#save\", \"selector\": \"#save\", \"component_kind\": \"catalogue-only Express/Pro result selector"]
- **visible_components** : ["private native preview + live actions"]
- **outgoing_transitions** : [{"trigger": "s-formats-commerce", "to": "NAV-27-2", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "s-formats-resto", "to": "NAV-27-3", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-27-4", "to": "s-formats-beaute", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["OPEN", "OPEN", "OPEN", "OPEN"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters"]
- **bridge_method** : None / OPEN
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]
- **open_questions** : ["#video-play: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#share: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#restart: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#save: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-renouvellement
- **title** : Fin du Pass — renouvellement (Pass ended — renewal)
- **route_or_entry** : renouvellement/index.html?mode=expire&lang=fr
- **source_files** : ["renouvellement/index.html?mode=expire&lang=fr", "renouvellement/index.html + renouvellement/app.js", "vitrine-video-app/src/main/assets/mockup/v17/renouvellement/index.html", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js", "vitrine-video-app/src/main/assets/mockup/v17/renouvellement/app.js"]
- **role** : Founder-approved updated HTML/CSS/JS renewal surface; product copy and audio are stored in product assets.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "local audio error shows the renewal #audio-error message; page is not vertically scrollable by contract"]
- **entry_conditions** : {"qualification": "founder-approved paid-pass expiry surface; reached only when Android emits PAID_PASS_EXPIRED", "availability": "blocked_pending_native_paid_pass_expired_delivery", "direct_access": "renouvellement/index.html?mode=expire&lang=fr", "required_state": ["language", "creationId", "videoId", "returnContext", "entitlementState"], "route_parameters": ["mode", "lang"]}
- **visible_controls** : ["{\"control_id\": \"s-renouvellement::#back\", \"selector\": \"#back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:renouve", "{\"control_id\": \"s-renouvellement::#listen\", \"selector\": \"#listen\", \"component_kind\": \"renewal voice player\", \"event\": \"H", "{\"control_id\": \"s-renouvellement::#next\", \"selector\": \"#next\", \"component_kind\": \"navigation/action\", \"event\": \"vitrine:", "{\"control_id\": \"s-renouvellement::#restart\", \"selector\": \"#restart\", \"component_kind\": \"navigation/action\", \"event\": \"vi"]
- **visible_components** : ["#back", "#listen", "#next", "#restart"]
- **outgoing_transitions** : [{"trigger": "NAV-30-1", "to": "#back visible Back control", "test_id": "s-result"}, {"trigger": "NAV-30-2", "to": "s-pays", "test_id": "#next visible Next control"}, {"trigger": "#restart visible Recommencer control", "to": "NAV-30-3", "test_id": "s-result"}]
- **back_behavior** : ["s-result"]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["local audio error shows the renewal #audio-error message; page is not vertically scrollable by contract"]
- **events_emitted** : ["vitrine:renouvellement-action", "HTMLAudioElement event/action: play", "vitrine:renouvellement-action", "vitrine:renouvellement-action"]
- **data_consumed** : ["screenId", "language", "state.creationId", "videoId", "state.sector", "state.format", "renderState", "entitlementState", "returnContext"]
- **data_produced** : ["screenId", "route parameters", "state.offerOrigin"]
- **state_read** : ["screenId", "language", "state.creationId", "videoId", "state.sector", "state.format", "renderState", "entitlementState", "returnContext"]
- **state_written** : ["screenId", "route parameters", "state.offerOrigin"]
- **bridge_method** : vitrine:renouvellement-action via android-v17-bridge.js; local audio is WebView-local
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]
- **open_questions** : ["Android host must emit paid_pass_expired; MainActivity.handleRenewalAction is absent and no device proof exists.", "Renewal audio/mp4 playout and paid Pass activation are not claimed as runtime-proven."]

### s-no-network
- **title** : Absence de réseau (Network unavailable)
- **route_or_entry** : etapes/index.html?ecran=hors-ligne&lang=fr
- **source_files** : ["etapes/index.html?ecran=hors-ligne&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "etapes/index.html?ecran=hors-ligne&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-no-network::#nn-retry\", \"selector\": \"#nn-retry\", \"component_kind\": \"navigation/action\", \"event\": \"vitr"]
- **visible_components** : ["live network-error UI"]
- **outgoing_transitions** : [{"trigger": "NAV-29-1", "to": "s-result", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}, {"trigger": "NAV-29-2", "to": "s-abonnement", "test_id": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix."}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **state_read** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **state_written** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-free-preview
- **title** : Aperçu gratuit (gratuit et illimité) (Free, unlimited preview)
- **route_or_entry** : apercu-gratuit/index.html?lang=fr
- **source_files** : ["apercu-gratuit/index.html?lang=fr", "apercu-gratuit/index.html + vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; the OK action is WebView-local; two inline base64 images.
- **sector_or_template** : multi-sector / maquette (voir templates dans mad TEMPLATE_RULES.md)
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "intercept after verified render — WebView surface", "availability": "available", "direct_access": "apercu-gratuit/index.html?lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-free-preview::#ok-voir-video\", \"selector\": \"#ok-voir-video\", \"component_kind\": \"navigation / final con"]
- **visible_components** : ["inline base64 images (page and images are self-contained)", "#ok-voir-video"]
- **outgoing_transitions** : [{"trigger": "The free, unlimited preview page emits the OK action; the result stays one tap away, never automatic.", "to": "NAV-17-3", "test_id": "s-result"}]
- **reload_behavior** : rechargement de la page ; l'état dérivé est restauré depuis les URL/paramètres (vv-scroll* restauré pour le défilement via sessionStorage)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:free-preview-action"]
- **data_consumed** : ["screenId", "language", "state.creationId", "videoId", "renderState"]
- **data_produced** : ["screenId", "route parameters"]
- **state_read** : ["screenId", "language", "state.creationId", "videoId", "renderState"]
- **state_written** : ["screenId", "route parameters"]
- **bridge_method** : None — the OK action stays in the WebView
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]
- **open_questions** : ["Page copy ships in French in both languages; EN copy pending founder approval."]

### None
- **role** : état runtime additionnel (hors catalogue principal) — voir 01_SCREEN_ROUTE_CATALOG.json additional_runtime_states
- **entry_conditions** : {"state_id": "s-review", "catalogue_presence": "NOT_LISTED_AS_DISTINCT_SCREEN IN 29-screen catalog", "route": "previsualisation/vue.html?format=...&scene=...", "source": "previsualisation/vue.js", "restorable": false, "role": "Native capture review HTML fallback surface; MainActivity also implements native TextureView review overlay.", "evidence_refs": ["EV003", "EV004", "EV012"]}

### None
- **role** : état runtime additionnel (hors catalogue principal) — voir 01_SCREEN_ROUTE_CATALOG.json additional_runtime_states
- **entry_conditions** : {"state_id": "s-expire", "catalogue_presence": "BRIDGE RESTORABLE_SET AND routeForScreen ONLY; not named in 29-screen catalog", "route": "etapes/index.html?ecran=expire", "source": "etapes/etapes.js", "restorable": true, "role": "Generic current expiration view; it is not proof of approved distinct paid Pass expiration UI.", "evidence_refs": ["EV004", "EV005", "EV028"]}

### s-payer-simulation-modal
- **title** : Dialogue simulation de paiement (overlay modal)
- **route_or_entry** : pass/ pass.js openSimulation()
- **source_files** : ["pass/pass.js", "pass/index.html (#simulation dialog)"]
- **role** : overlay modal (showModal), bloque choose-* pendant pending
- **variants** : ["simulation-title/description/offer/confirm/cancel FR-EN"]
- **entry_conditions** : {"qualification": "clic « Simuler le paiement »"}
- **visible_controls** : ["#simulation-confirm", "#simulation-cancel"]
- **outgoing_transitions** : [{"trigger": "confirm", "to": "s-abo-choix (activation native requise)"}, {"trigger": "cancel", "to": "s-abo-choix (decline)"}]
- **error_states** : ["Prix invalides -> Error"]
- **events_emitted** : ["vitrine:pass-action"]
- **evidence_status** : OBSERVED

### s-result-fullscreen
- **title** : Plein écran résultat (même vidéo, sans rechargement)
- **route_or_entry** : resultat/resultat.js (#open-full)
- **source_files** : ["resultat/resultat.js"]
- **role** : overlay plein écran in-page
- **variants** : ["vitrine:result-fullscreen {active}"]
- **evidence_status** : OBSERVED

### s-restart-confirm
- **title** : Dialogue « Recommencer une nouvelle publicité »
- **route_or_entry** : resultat/resultat.js (#restart-dialog/confirm)
- **source_files** : ["resultat/resultat.js"]
- **role** : overlay modal de confirmation (Rester / Recommencer)
- **variants** : ["restart-stay / restart-confirm"]
- **evidence_status** : OBSERVED

### s-render-progress-bar
- **title** : Barre de progression de montage (in-page)
- **route_or_entry** : resultat/resultat.js (#render-progress)
- **source_files** : ["resultat/resultat.js"]
- **role** : état de chargement inline (state rendering)
- **variants** : ["hidden quand done ; aria-label Progression du montage"]
- **evidence_status** : OBSERVED

### s-guide-etats-avant-tournage
- **title** : Étapes guide intro A→D (ready/en-cours/done)
- **route_or_entry** : avant-tournage/guide-intro.html
- **source_files** : ["avant-tournage/guide-intro.html"]
- **role** : étapes visuelles avant prise
- **variants** : ["done/en-cours par étape"]
- **evidence_status** : OBSERVED

