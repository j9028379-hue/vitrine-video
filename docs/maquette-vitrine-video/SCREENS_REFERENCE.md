# VITRINE VIDÉO — Référence des écrans (maquette actuelle)
Convention : **37 entrées = 30 écrans du catalogue + 2 états runtime (`s-review`, `s-expire`) + 5 overlays/états inline**. Aucun fichier de la maquette n'est modifié. Statut global : OBSERVÉ. Contrôle déterministe : `node tools/check_screens_inventory.js`.
| screen_id | kind | titre | point d'entrée |
|---|---|---|---|
| s-splash | catalog_screen | Splash / boot (Splash / boot) | `etapes/index.html?ecran=langue&lang=fr` |
| s-lang | catalog_screen | Langue (Language selection) | `etapes/index.html?ecran=langue&lang=fr` |
| s-intro | catalog_screen | Introduction (Introduction) | `etapes/index.html?ecran=accueil&lang=fr` |
| s-sector | catalog_screen | Sélection du secteur (Sector selection) | `parcours/index.html?ecran=secteurs&lang=fr` |
| s-presentation-commerce | catalog_screen | Présentation Commerce (General retail presentation) | `presentations/index.html?ecran=commerce&lang=fr` |
| s-formats-commerce | catalog_screen | Formats Commerce (General retail formats) | `formats/index.html?secteur=commerce&lang=fr` |
| s-presentation-resto | catalog_screen | Présentation Restauration (Food service presentation) | `presentations/index.html?ecran=restauration&lang=fr` |
| s-formats-resto | catalog_screen | Formats Restauration (Food service formats) | `formats/index.html?secteur=restauration&lang=fr` |
| s-specialty | catalog_screen | Spécialité (Beauty specialty) | `parcours/index.html?ecran=specialites&lang=fr` |
| s-presentation-beaute | catalog_screen | Présentation Beauté (Beauty presentation) | `presentations/index.html?ecran=coiffeur&lang=fr` |
| s-formats-beaute | catalog_screen | Formats Beauté (Beauty formats) | `parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr` |
| s-montre | catalog_screen | Montre / aperçu modèle (Show a model / preview) | `index.html?format=t1&specialite=coiffeur&lang=fr` |
| s-questions | catalog_screen | Questions (Questions) | `suite/index.html?ecran=questions&format=t1&lang=fr` |
| s-guide-intro | catalog_screen | Guide introductif (Filming guide introduction) | `avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr` |
| s-film-intro | catalog_screen | Introduction au tournage (Parle fort / speak clearly before filming) | `avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr` |
| s-capture | catalog_screen | Capture / guide de scène (Scene guide / capture) | `scenes/guide.html?format=t1&scene=1&lang=fr` |
| s-loading | catalog_screen | Chargement (Loading / rendering) | `suite/index.html?ecran=chargement&format=t1&lang=fr` |
| s-result | catalog_screen | Résultat (Final result) | `resultat/index.html?lang=fr` |
| s-abonnement | catalog_screen | Abonnement (Three free videos used) | `etapes/index.html?ecran=abonnement&lang=fr` |
| s-pays | catalog_screen | Pays (Country selection) | `pays/index.html?lang=fr` |
| s-abo-choix | catalog_screen | Choix de l’abonnement (Pass selection) | `pass/index.html?country=BJ&lang=fr` |
| s-payer | catalog_screen | Paiement (TEST_ONLY activation) | `pass/index.html?country=BJ&lang=fr` |
| s-active-express | catalog_screen | Activation Express (Express activation) | `etapes/index.html?ecran=actif-express&lang=fr` |
| s-active-pro | catalog_screen | Activation Pro (Pro activation) | `etapes/index.html?ecran=actif-pro&lang=fr` |
| s-echec | catalog_screen | Échec (Activation failure) | `suite/index.html?ecran=echec&format=t1&lang=fr` |
| s-result-express | catalog_screen | Résultat Express (Express result) | `resultat/index.html?mode=express&lang=fr` |
| s-result-pro | catalog_screen | Résultat Pro (Pro result) | `resultat/index.html?mode=pro&lang=fr` |
| s-renouvellement | catalog_screen | Fin du Pass — renouvellement (Pass ended — renewal) | `renouvellement/index.html?mode=expire&lang=fr` |
| s-no-network | catalog_screen | Absence de réseau (Network unavailable) | `etapes/index.html?ecran=hors-ligne&lang=fr` |
| s-free-preview | catalog_screen | Aperçu gratuit (gratuit et illimité) (Free, unlimited preview) | `apercu-gratuit/index.html?lang=fr` |
| s-review | runtime_state | Revue de prise (HTML fallback de la review native) | `previsualisation/vue.html?format=...&scene=...` |
| s-expire | runtime_state | Expiration d'abonnement (vue générique actuelle) | `etapes/index.html?ecran=expire` |
| s-payer-simulation-modal | overlay_inline | Dialogue simulation de paiement (overlay modal) | `pass/pass.js openSimulation()` |
| s-result-fullscreen | overlay_inline | Plein écran résultat (même vidéo, sans rechargement) | `resultat/resultat.js (#open-full / #close-full)` |
| s-restart-confirm | overlay_inline | Dialogue « Recommencer une nouvelle publicité » | `resultat/resultat.js (#restart-dialog)` |
| s-render-progress-bar | overlay_inline | Barre de progression de montage (in-page) | `resultat/resultat.js (#render-progress)` |
| s-guide-etapes-avant-tournage | overlay_inline | Étapes du guide intro A→D (done / en-cours) | `avant-tournage/guide-intro.html` |

## Détails par écran

### s-splash
- **kind** : catalog_screen
- **title** : Splash / boot (Splash / boot)
- **route_or_entry** : etapes/index.html?ecran=langue&lang=fr
- **source_files** : ["etapes/index.html?ecran=langue&lang=fr", "boot alias; no dedicated page", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "boot alias to s-lang; no dedicated splash", "availability": "boot-alias", "direct_access": "etapes/index.html?ecran=langue&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_components** : ["assets/images/logo.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-lang", "test_id": "NAV-1-1"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **bridge_method** : None / OPEN
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-lang
- **kind** : catalog_screen
- **title** : Langue (Language selection)
- **route_or_entry** : etapes/index.html?ecran=langue&lang=fr
- **source_files** : ["etapes/index.html?ecran=langue&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "etapes/index.html?ecran=langue&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-lang::.lang-card[data-lang=fr]\", \"selector\": \".lang-card[data-lang=fr]\", \"component_kind\": \"language_s", "{\"control_id\": \"s-lang::.lang-card[data-lang=en]\", \"selector\": \".lang-card[data-lang=en]\", \"component_kind\": \"language_s", "{\"control_id\": \"s-lang::#lang-next\", \"selector\": \"#lang-next\", \"component_kind\": \"navigation\", \"event\": \"vitrine:etapes-"]
- **visible_components** : ["assets/images/logo.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-intro", "test_id": "NAV-2-1"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action", "vitrine:etapes-action", "vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-intro
- **kind** : catalog_screen
- **title** : Introduction (Introduction)
- **route_or_entry** : etapes/index.html?ecran=accueil&lang=fr
- **source_files** : ["etapes/index.html?ecran=accueil&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "etapes/index.html?ecran=accueil&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-intro::#intro-back\", \"selector\": \"#intro-back\", \"component_kind\": \"navigation/action\", \"event\": \"vitri", "{\"control_id\": \"s-intro::#pres-hot-audio\", \"selector\": \"#pres-hot-audio\", \"component_kind\": \"audio playback transport\", ", "{\"control_id\": \"s-intro::#pres-track\", \"selector\": \"#pres-track\", \"component_kind\": \"audio playback transport\", \"event\":", "{\"control_id\": \"s-intro::#pres-toggle\", \"selector\": \"#pres-toggle\", \"component_kind\": \"audio playback transport\", \"event", "{\"control_id\": \"s-intro::#pres-back\", \"selector\": \"#pres-back\", \"component_kind\": \"audio playback transport\", \"event\": \"", "{\"control_id\": \"s-intro::#pres-seek\", \"selector\": \"#pres-seek\", \"component_kind\": \"audio playback transport\", \"event\": \"", "{\"control_id\": \"s-intro::#pres-fwd\", \"selector\": \"#pres-fwd\", \"component_kind\": \"audio playback transport\", \"event\": \"LO", "{\"control_id\": \"s-intro::#intro-next\", \"selector\": \"#intro-next\", \"component_kind\": \"navigation/action\", \"event\": \"vitri"]
- **visible_components** : ["assets/images/presentation-accueil.webp", "assets/images/en/presentation-accueil-en.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-lang", "test_id": "NAV-3-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-sector", "test_id": "NAV-3-2"}]
- **back_behavior** : ["s-lang"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-sector
- **kind** : catalog_screen
- **title** : Sélection du secteur (Sector selection)
- **route_or_entry** : parcours/index.html?ecran=secteurs&lang=fr
- **source_files** : ["parcours/index.html?ecran=secteurs&lang=fr", "parcours/index.html + parcours/parcours.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "parcours/index.html?ecran=secteurs&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-sector::#sector-back\", \"selector\": \"#sector-back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:p", "{\"control_id\": \"s-sector::[data-sec=commerce]\", \"selector\": \"[data-sec=commerce]\", \"component_kind\": \"sector selection\",", "{\"control_id\": \"s-sector::[data-sec=beaute]\", \"selector\": \"[data-sec=beaute]\", \"component_kind\": \"sector selection\", \"ev", "{\"control_id\": \"s-sector::[data-sec=resto]\", \"selector\": \"[data-sec=resto]\", \"component_kind\": \"sector selection\", \"even"]
- **visible_components** : ["assets/images/commerce.webp", "assets/images/coiffure.webp", "assets/images/resto.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-intro", "test_id": "NAV-4-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-presentation-commerce", "test_id": "NAV-4-2"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-specialty", "test_id": "NAV-4-3"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-presentation-resto", "test_id": "NAV-4-4"}]
- **back_behavior** : ["s-intro"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-presentation-commerce
- **kind** : catalog_screen
- **title** : Présentation Commerce (General retail presentation)
- **route_or_entry** : presentations/index.html?ecran=commerce&lang=fr
- **source_files** : ["presentations/index.html?ecran=commerce&lang=fr", "presentations/index.html + presentations/presentation.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "presentations/index.html?ecran=commerce&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-presentation-commerce::#com-back\", \"selector\": \"#com-back\", \"component_kind\": \"navigation\", \"event\": \"", "{\"control_id\": \"s-presentation-commerce::#com-pres-hot\", \"selector\": \"#com-pres-hot\", \"component_kind\": \"voice-over play", "{\"control_id\": \"s-presentation-commerce::#com-track\", \"selector\": \"#com-track\", \"component_kind\": \"voice-over player\", \"", "{\"control_id\": \"s-presentation-commerce::#com-toggle\", \"selector\": \"#com-toggle\", \"component_kind\": \"voice-over player\",", "{\"control_id\": \"s-presentation-commerce::#com-back10\", \"selector\": \"#com-back10\", \"component_kind\": \"voice-over player\",", "{\"control_id\": \"s-presentation-commerce::#com-seek\", \"selector\": \"#com-seek\", \"component_kind\": \"voice-over player\", \"ev", "{\"control_id\": \"s-presentation-commerce::#com-fwd10\", \"selector\": \"#com-fwd10\", \"component_kind\": \"voice-over player\", \"", "{\"control_id\": \"s-presentation-commerce::#com-next\", \"selector\": \"#com-next\", \"component_kind\": \"navigation\", \"event\": \""]
- **visible_components** : ["assets/images/presentation-commerce.webp", "assets/images/en/presentation-commerce-en.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-sector", "test_id": "NAV-5-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-commerce", "test_id": "NAV-5-2"}]
- **back_behavior** : ["s-sector"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:presentation-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:presentation-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:presentation-action", "vitrine:presentation-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-formats-commerce
- **kind** : catalog_screen
- **title** : Formats Commerce (General retail formats)
- **route_or_entry** : formats/index.html?secteur=commerce&lang=fr
- **source_files** : ["formats/index.html?secteur=commerce&lang=fr", "formats/index.html + formats/formats.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "formats/index.html?secteur=commerce&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-formats-commerce::#com-formats-back\", \"selector\": \"#com-formats-back\", \"component_kind\": \"navigation\",", "{\"control_id\": \"s-formats-commerce::[data-format=t1]\", \"selector\": \"[data-format=t1]\", \"component_kind\": \"template forma", "{\"control_id\": \"s-formats-commerce::[data-format=t2]\", \"selector\": \"[data-format=t2]\", \"component_kind\": \"template forma", "{\"control_id\": \"s-formats-commerce::[data-format=t3]\", \"selector\": \"[data-format=t3]\", \"component_kind\": \"template forma", "{\"control_id\": \"s-formats-commerce::[data-format=t4]\", \"selector\": \"[data-format=t4]\", \"component_kind\": \"template forma"]
- **visible_components** : ["assets/images/adaptive-crops/commerce-1.webp", "assets/images/adaptive-crops/commerce-2.webp", "assets/images/adaptive-crops/commerce-3.webp", "assets/images/adaptive-crops/commerce-4.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-presentation-commerce", "test_id": "NAV-6-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-montre", "test_id": "NAV-6-2"}]
- **back_behavior** : ["s-presentation-commerce"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-presentation-resto
- **kind** : catalog_screen
- **title** : Présentation Restauration (Food service presentation)
- **route_or_entry** : presentations/index.html?ecran=restauration&lang=fr
- **source_files** : ["presentations/index.html?ecran=restauration&lang=fr", "presentations/index.html + presentations/presentation.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "presentations/index.html?ecran=restauration&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-presentation-resto::#resto-back\", \"selector\": \"#resto-back\", \"component_kind\": \"navigation\", \"event\": ", "{\"control_id\": \"s-presentation-resto::#resto-pres-hot\", \"selector\": \"#resto-pres-hot\", \"component_kind\": \"voice-over pla", "{\"control_id\": \"s-presentation-resto::#resto-track\", \"selector\": \"#resto-track\", \"component_kind\": \"voice-over player\", ", "{\"control_id\": \"s-presentation-resto::#resto-toggle\", \"selector\": \"#resto-toggle\", \"component_kind\": \"voice-over player\"", "{\"control_id\": \"s-presentation-resto::#resto-back10\", \"selector\": \"#resto-back10\", \"component_kind\": \"voice-over player\"", "{\"control_id\": \"s-presentation-resto::#resto-seek\", \"selector\": \"#resto-seek\", \"component_kind\": \"voice-over player\", \"e", "{\"control_id\": \"s-presentation-resto::#resto-fwd10\", \"selector\": \"#resto-fwd10\", \"component_kind\": \"voice-over player\", ", "{\"control_id\": \"s-presentation-resto::#resto-next\", \"selector\": \"#resto-next\", \"component_kind\": \"navigation\", \"event\": "]
- **visible_components** : ["assets/images/presentation-resto.webp", "assets/images/en/presentation-resto-en.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-sector", "test_id": "NAV-7-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-resto", "test_id": "NAV-7-2"}]
- **back_behavior** : ["s-sector"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:presentation-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:presentation-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:presentation-action", "vitrine:presentation-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-formats-resto
- **kind** : catalog_screen
- **title** : Formats Restauration (Food service formats)
- **route_or_entry** : formats/index.html?secteur=restauration&lang=fr
- **source_files** : ["formats/index.html?secteur=restauration&lang=fr", "formats/index.html + formats/formats.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "formats/index.html?secteur=restauration&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-formats-resto::#resto-formats-back\", \"selector\": \"#resto-formats-back\", \"component_kind\": \"navigation\"", "{\"control_id\": \"s-formats-resto::[data-format=r1]\", \"selector\": \"[data-format=r1]\", \"component_kind\": \"template format c", "{\"control_id\": \"s-formats-resto::[data-format=r2]\", \"selector\": \"[data-format=r2]\", \"component_kind\": \"template format c", "{\"control_id\": \"s-formats-resto::[data-format=r3]\", \"selector\": \"[data-format=r3]\", \"component_kind\": \"template format c", "{\"control_id\": \"s-formats-resto::[data-format=r4]\", \"selector\": \"[data-format=r4]\", \"component_kind\": \"template format c"]
- **visible_components** : ["assets/images/formats-resto.webp", "assets/images/en/formats-resto-en.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-presentation-resto", "test_id": "NAV-8-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-montre", "test_id": "NAV-8-2"}]
- **back_behavior** : ["s-presentation-resto"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action", "vitrine:formats-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-specialty
- **kind** : catalog_screen
- **title** : Spécialité (Beauty specialty)
- **route_or_entry** : parcours/index.html?ecran=specialites&lang=fr
- **source_files** : ["parcours/index.html?ecran=specialites&lang=fr", "parcours/index.html + parcours/parcours.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "parcours/index.html?ecran=specialites&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-specialty::#specialty-back\", \"selector\": \"#specialty-back\", \"component_kind\": \"navigation\", \"event\": \"", "{\"control_id\": \"s-specialty::[data-specialty=coiffeur]\", \"selector\": \"[data-specialty=coiffeur]\", \"component_kind\": \"spe", "{\"control_id\": \"s-specialty::[data-specialty=coiffeuse]\", \"selector\": \"[data-specialty=coiffeuse]\", \"component_kind\": \"s", "{\"control_id\": \"s-specialty::[data-specialty=estheticienne]\", \"selector\": \"[data-specialty=estheticienne]\", \"component_k"]
- **visible_components** : ["assets/images/adaptive-crops/specialty-coiffeur.webp", "assets/images/adaptive-crops/specialty-coiffeuse.webp", "assets/images/adaptive-crops/specialty-esth.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-sector", "test_id": "NAV-9-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-presentation-beaute", "test_id": "NAV-9-2"}]
- **back_behavior** : ["s-sector"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-presentation-beaute
- **kind** : catalog_screen
- **title** : Présentation Beauté (Beauty presentation)
- **route_or_entry** : presentations/index.html?ecran=coiffeur&lang=fr
- **source_files** : ["presentations/index.html?ecran=coiffeur&lang=fr", "presentations/index.html + presentations/presentation.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "paramétré — spécialité coiffeur par défaut", "availability": "available", "direct_access": "presentations/index.html?ecran=coiffeur&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-presentation-beaute::#beaute-pres-back\", \"selector\": \"#beaute-pres-back\", \"component_kind\": \"voice-ove", "{\"control_id\": \"s-presentation-beaute::#beaute-pres-hot\", \"selector\": \"#beaute-pres-hot\", \"component_kind\": \"voice-over ", "{\"control_id\": \"s-presentation-beaute::#beaute-pres-track\", \"selector\": \"#beaute-pres-track\", \"component_kind\": \"voice-o", "{\"control_id\": \"s-presentation-beaute::#beaute-toggle\", \"selector\": \"#beaute-toggle\", \"component_kind\": \"voice-over play", "{\"control_id\": \"s-presentation-beaute::#beaute-back10\", \"selector\": \"#beaute-back10\", \"component_kind\": \"voice-over play", "{\"control_id\": \"s-presentation-beaute::#beaute-seek\", \"selector\": \"#beaute-seek\", \"component_kind\": \"voice-over player\",", "{\"control_id\": \"s-presentation-beaute::#beaute-fwd10\", \"selector\": \"#beaute-fwd10\", \"component_kind\": \"voice-over player", "{\"control_id\": \"s-presentation-beaute::#beaute-pres-next\", \"selector\": \"#beaute-pres-next\", \"component_kind\": \"voice-ove"]
- **visible_components** : ["assets/images/presentation-references/coiffeur-fr.webp", "assets/images/presentation-references/coiffeuse-fr.webp", "assets/images/presentation-references/estheticienne-fr.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-specialty", "test_id": "NAV-10-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-beaute", "test_id": "NAV-10-2"}]
- **back_behavior** : ["s-specialty"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **bridge_method** : None / OPEN
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-formats-beaute
- **kind** : catalog_screen
- **title** : Formats Beauté (Beauty formats)
- **route_or_entry** : parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr
- **source_files** : ["parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr", "parcours/index.html + parcours/parcours.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "paramétré — spécialité coiffeur par défaut", "availability": "available", "direct_access": "parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-formats-beaute::#beaute-fmt-back\", \"selector\": \"#beaute-fmt-back\", \"component_kind\": \"navigation\", \"ev", "{\"control_id\": \"s-formats-beaute::[data-format=b1]\", \"selector\": \"[data-format=b1]\", \"component_kind\": \"beauty format se", "{\"control_id\": \"s-formats-beaute::[data-format=b2]\", \"selector\": \"[data-format=b2]\", \"component_kind\": \"beauty format se", "{\"control_id\": \"s-formats-beaute::[data-format=b4]\", \"selector\": \"[data-format=b4]\", \"component_kind\": \"beauty format se", "{\"control_id\": \"s-formats-beaute::[data-beauty-audio-format]\", \"selector\": \"[data-beauty-audio-format]\", \"component_kind"]
- **visible_components** : ["assets/images/adaptive-crops/beauty-1.webp", "assets/images/adaptive-crops/hairdresser-work.webp", "assets/images/adaptive-crops/esthetician-work.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-presentation-beaute", "test_id": "NAV-11-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-montre", "test_id": "NAV-11-2"}]
- **back_behavior** : ["s-presentation-beaute"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action", "vitrine:parcours-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-montre
- **kind** : catalog_screen
- **title** : Montre / aperçu modèle (Show a model / preview)
- **route_or_entry** : index.html?format=t1&specialite=coiffeur&lang=fr
- **source_files** : ["index.html?format=t1&specialite=coiffeur&lang=fr", "index.html + preview.js / page-local handlers", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct shell", "availability": "available", "direct_access": "index.html?format=t1&specialite=coiffeur&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-montre::#montre-back\", \"selector\": \"#montre-back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:m", "{\"control_id\": \"s-montre::#montre-hot\", \"selector\": \"#montre-hot\", \"component_kind\": \"navigation\", \"event\": \"vitrine:mon", "{\"control_id\": \"s-montre::#montre-track\", \"selector\": \"#montre-track\", \"component_kind\": \"preview audio player\", \"event\"", "{\"control_id\": \"s-montre::#montre-toggle\", \"selector\": \"#montre-toggle\", \"component_kind\": \"preview audio player\", \"even", "{\"control_id\": \"s-montre::#montre-back10\", \"selector\": \"#montre-back10\", \"component_kind\": \"preview audio player\", \"even", "{\"control_id\": \"s-montre::#montre-seek\", \"selector\": \"#montre-seek\", \"component_kind\": \"preview audio player\", \"event\": ", "{\"control_id\": \"s-montre::#montre-fwd10\", \"selector\": \"#montre-fwd10\", \"component_kind\": \"preview audio player\", \"event\"", "{\"control_id\": \"s-montre::#montre-next\", \"selector\": \"#montre-next\", \"component_kind\": \"navigation\", \"event\": \"vitrine:m"]
- **visible_components** : ["assets/images/montre.webp", "assets/images/en/montre-en.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-commerce", "test_id": "NAV-12-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-resto", "test_id": "NAV-12-2"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-beaute", "test_id": "NAV-12-3"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-questions", "test_id": "NAV-12-4"}]
- **back_behavior** : ["s-formats-commerce", "s-formats-resto", "s-formats-beaute"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:montre-action", "vitrine:montre-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:montre-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:montre-action", "vitrine:montre-action", "vitrine:montre-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]
- **open_questions** : ["#montre-hot: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-questions
- **kind** : catalog_screen
- **title** : Questions (Questions)
- **route_or_entry** : suite/index.html?ecran=questions&format=t1&lang=fr
- **source_files** : ["suite/index.html?ecran=questions&format=t1&lang=fr", "suite/index.html + suite/suite.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "suite/index.html?ecran=questions&format=t1&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-questions::#questions-back\", \"selector\": \"#questions-back\", \"component_kind\": \"navigation\", \"event\": \"", "{\"control_id\": \"s-questions::#q-nom\", \"selector\": \"#q-nom\", \"component_kind\": \"question field\", \"event\": \"DOM input/chan", "{\"control_id\": \"s-questions::#q-produit\", \"selector\": \"#q-produit\", \"component_kind\": \"question field\", \"event\": \"DOM in", "{\"control_id\": \"s-questions::#q-prix\", \"selector\": \"#q-prix\", \"component_kind\": \"question field\", \"event\": \"DOM input/ch", "{\"control_id\": \"s-questions::#q-accroche\", \"selector\": \"#q-accroche\", \"component_kind\": \"question field\", \"event\": \"DOM ", "{\"control_id\": \"s-questions::#q-promo\", \"selector\": \"#q-promo\", \"component_kind\": \"question field\", \"event\": \"DOM input/", "{\"control_id\": \"s-questions::#q-fin\", \"selector\": \"#q-fin\", \"component_kind\": \"question field\", \"event\": \"DOM input/chan", "{\"control_id\": \"s-questions::#q-quartier\", \"selector\": \"#q-quartier\", \"component_kind\": \"question field\", \"event\": \"DOM ", "{\"control_id\": \"s-questions::#q-whatsapp\", \"selector\": \"#q-whatsapp\", \"component_kind\": \"question field\", \"event\": \"DOM ", "{\"control_id\": \"s-questions::#questions-next\", \"selector\": \"#questions-next\", \"component_kind\": \"form submission\", \"even"]
- **visible_components** : ["assets/images/logo.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-montre", "test_id": "NAV-13-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-guide-intro", "test_id": "NAV-13-2"}]
- **back_behavior** : ["s-montre"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : sessionStorage answer map + native SessionLifecycleManager responses; UI checkpoint V10UiCheckpointStore where enabled
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:suite-action", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "DOM input/change", "vitrine:suite-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:suite-action", "vitrine:suite-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-guide-intro
- **kind** : catalog_screen
- **title** : Guide introductif (Filming guide introduction)
- **route_or_entry** : avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr
- **source_files** : ["avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr", "avant-tournage/guide-intro.html + avant-tournage/avant-tournage.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct", "availability": "available", "direct_access": "avant-tournage/guide-intro.html?format=t1&scene=1&lang=fr", "required_state": ["language"], "route_parameters": ["format", "specialite?", "scene"]}
- **visible_controls** : ["{\"control_id\": \"s-guide-intro::#guide-intro-back\", \"selector\": \"#guide-intro-back\", \"component_kind\": \"navigation\", \"eve", "{\"control_id\": \"s-guide-intro::#guide-intro-next\", \"selector\": \"#guide-intro-next\", \"component_kind\": \"navigation\", \"eve"]
- **visible_components** : ["assets/images/logo.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-questions", "test_id": "NAV-14-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-capture", "test_id": "NAV-14-2"}]
- **back_behavior** : ["s-questions"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-film-intro
- **kind** : catalog_screen
- **title** : Introduction au tournage (Parle fort / speak clearly before filming)
- **route_or_entry** : avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr
- **source_files** : ["avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr", "avant-tournage/parle-fort.html + avant-tournage/avant-tournage.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct / natif ensuite", "availability": "available", "direct_access": "avant-tournage/parle-fort.html?format=t1&scene=1&lang=fr", "required_state": ["language"], "route_parameters": ["format", "specialite?", "scene"]}
- **visible_controls** : ["{\"control_id\": \"s-film-intro::#film-intro-back\", \"selector\": \"#film-intro-back\", \"component_kind\": \"navigation\", \"event\"", "{\"control_id\": \"s-film-intro::#film-intro-start\", \"selector\": \"#film-intro-start\", \"component_kind\": \"navigation\", \"even"]
- **visible_components** : ["assets/images/scene-film-intro.webp", "assets/images/en/scene-film-intro-en.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-capture", "test_id": "NAV-15-1"}]
- **back_behavior** : ["s-capture"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:avant-tournage-action", "vitrine:avant-tournage-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-capture
- **kind** : catalog_screen
- **title** : Capture / guide de scène (Scene guide / capture)
- **route_or_entry** : scenes/guide.html?format=t1&scene=1&lang=fr
- **source_files** : ["scenes/guide.html?format=t1&scene=1&lang=fr", "scenes/guide.html + scenes/guide.js; review uses previsualisation/vue.html", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "Web guide only — CameraX unavailable in browser", "availability": "available", "direct_access": "scenes/guide.html?format=t1&scene=1&lang=fr", "required_state": ["language"], "route_parameters": ["format", "specialite?", "scene"]}
- **visible_controls** : ["{\"control_id\": \"s-capture::#flow-back\", \"selector\": \"#flow-back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:scen", "{\"control_id\": \"s-capture::#guide-audio-toggle\", \"selector\": \"#guide-audio-toggle\", \"component_kind\": \"scene guide/recap", "{\"control_id\": \"s-capture::#guide-audio-back\", \"selector\": \"#guide-audio-back\", \"component_kind\": \"scene guide/recap voi", "{\"control_id\": \"s-capture::#guide-audio-seek\", \"selector\": \"#guide-audio-seek\", \"component_kind\": \"scene guide/recap voi", "{\"control_id\": \"s-capture::#guide-audio-forward\", \"selector\": \"#guide-audio-forward\", \"component_kind\": \"scene guide/rec", "{\"control_id\": \"s-capture::#flow-start\", \"selector\": \"#flow-start\", \"component_kind\": \"start filming\", \"event\": \"vitrine", "{\"control_id\": \"s-capture::#flow-recap-btn\", \"selector\": \"#flow-recap-btn\", \"component_kind\": \"scene guide/recap voice\",", "{\"control_id\": \"s-capture::#flow-play\", \"selector\": \"#flow-play\", \"component_kind\": \"native capture review video player\"", "{\"control_id\": \"s-capture::#flow-sound\", \"selector\": \"#flow-sound\", \"component_kind\": \"native capture review video playe", "{\"control_id\": \"s-capture::#flow-pause\", \"selector\": \"#flow-pause\", \"component_kind\": \"native capture review video playe", "{\"control_id\": \"s-capture::#flow-redo\", \"selector\": \"#flow-redo\", \"component_kind\": \"retake\", \"event\": \"vitrine:review-a", "{\"control_id\": \"s-capture::#flow-next\", \"selector\": \"#flow-next\", \"component_kind\": \"accept/next/render\", \"event\": \"vitr"]
- **visible_components** : ["#capture-root"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-guide-intro", "test_id": "NAV-16-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-film-intro", "test_id": "NAV-16-2"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-loading", "test_id": "NAV-16-3"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-result", "test_id": "NAV-16-4"}]
- **back_behavior** : ["s-guide-intro", "s-capture"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:scene-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:scene-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_VIDEO", "LOCAL_HTML_VIDEO", "LOCAL_HTML_VIDEO", "vitrine:review-action", "vitrine:review-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:scene-action", "vitrine:scene-action", "vitrine:review-action", "vitrine:review-action"]
- **bridge_method** : VitrineAndroid.handleHostRequest(camera.open) after Parle fort; CameraXSceneRecorder
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-loading
- **kind** : catalog_screen
- **title** : Chargement (Loading / rendering)
- **route_or_entry** : suite/index.html?ecran=chargement&format=t1&lang=fr
- **source_files** : ["suite/index.html?ecran=chargement&format=t1&lang=fr", "suite/index.html + suite/suite.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "overlay contract — no native progress in browser", "availability": "available", "direct_access": "suite/index.html?ecran=chargement&format=t1&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_components** : ["native render overlay"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-free-preview", "test_id": "NAV-17-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-no-network", "test_id": "NAV-17-2"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **bridge_method** : VitrineAndroid.handleHostRequest(render.prepare)
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-result
- **kind** : catalog_screen
- **title** : Résultat (Final result)
- **route_or_entry** : resultat/index.html?lang=fr
- **source_files** : ["resultat/index.html?lang=fr", "resultat/index.html + resultat/resultat.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "native MP4 required — browser surface only", "availability": "available", "direct_access": "resultat/index.html?lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-result::#video-play\", \"selector\": \"#video-play\", \"component_kind\": \"final HTML video player\", \"event\":", "{\"control_id\": \"s-result::#balance-value\", \"selector\": \"#balance-value\", \"component_kind\": \"credit counter display\", \"ev", "{\"control_id\": \"s-result::#share\", \"selector\": \"#share\", \"component_kind\": \"share\", \"event\": \"vitrine:result-action\", \"a", "{\"control_id\": \"s-result::#save\", \"selector\": \"#save\", \"component_kind\": \"save\", \"event\": \"vitrine:result-action\", \"acti", "{\"control_id\": \"s-result::#restart\", \"selector\": \"#restart\", \"component_kind\": \"new creation\", \"event\": \"vitrine:result-"]
- **visible_components** : ["assets/images/video-result.webp", "assets/images/en/video-result-en.webp"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-abonnement", "test_id": "NAV-18-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-commerce", "test_id": "NAV-18-2"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-resto", "test_id": "NAV-18-3"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-beaute", "test_id": "NAV-18-4"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["LOCAL_HTML_VIDEO", "DISPLAY_ONLY", "vitrine:result-action", "vitrine:result-action", "vitrine:result-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:result-action", "vitrine:result-action", "vitrine:result-action"]
- **bridge_method** : VitrineAndroid.handleHostRequest(share.whatsapp/export.save)
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-abonnement
- **kind** : catalog_screen
- **title** : Abonnement (Three free videos used)
- **route_or_entry** : etapes/index.html?ecran=abonnement&lang=fr
- **source_files** : ["etapes/index.html?ecran=abonnement&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "etapes/index.html?ecran=abonnement&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-abonnement::#abo-back\", \"selector\": \"#abo-back\", \"component_kind\": \"navigation/action\", \"event\": \"vitr", "{\"control_id\": \"s-abonnement::#abo-audio\", \"selector\": \"#abo-audio\", \"component_kind\": \"audio playback transport\", \"even", "{\"control_id\": \"s-abonnement::#abo-track\", \"selector\": \"#abo-track\", \"component_kind\": \"audio playback transport\", \"even", "{\"control_id\": \"s-abonnement::#abo-toggle\", \"selector\": \"#abo-toggle\", \"component_kind\": \"audio playback transport\", \"ev", "{\"control_id\": \"s-abonnement::#abo-back10\", \"selector\": \"#abo-back10\", \"component_kind\": \"audio playback transport\", \"ev", "{\"control_id\": \"s-abonnement::#abo-seek\", \"selector\": \"#abo-seek\", \"component_kind\": \"audio playback transport\", \"event\"", "{\"control_id\": \"s-abonnement::#abo-fwd10\", \"selector\": \"#abo-fwd10\", \"component_kind\": \"audio playback transport\", \"even", "{\"control_id\": \"s-abonnement::#abo-next\", \"selector\": \"#abo-next\", \"component_kind\": \"navigation/action\", \"event\": \"vitr", "{\"control_id\": \"s-abonnement::#abo-restart\", \"selector\": \"#abo-restart\", \"component_kind\": \"navigation/action\", \"event\":"]
- **visible_components** : ["logo + live test-pass UI"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-result", "test_id": "NAV-19-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-pays", "test_id": "NAV-19-2"}]
- **back_behavior** : ["s-sector"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:etapes-action", "vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action", "vitrine:etapes-action", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-pays
- **kind** : catalog_screen
- **title** : Pays (Country selection)
- **route_or_entry** : pays/index.html?lang=fr
- **source_files** : ["pays/index.html?lang=fr", "pays/index.html + pays/pays.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "pays/index.html?lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-pays::#pays-back\", \"selector\": \"#pays-back\", \"component_kind\": \"navigation\", \"event\": \"DIRECT_LOCATION", "{\"control_id\": \"s-pays::#pays-NG\", \"selector\": \"#pays-NG\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-GH\", \"selector\": \"#pays-GH\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-BJ\", \"selector\": \"#pays-BJ\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-BF\", \"selector\": \"#pays-BF\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-CI\", \"selector\": \"#pays-CI\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-NE\", \"selector\": \"#pays-NE\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-SN\", \"selector\": \"#pays-SN\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-TG\", \"selector\": \"#pays-TG\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-ML\", \"selector\": \"#pays-ML\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-CM\", \"selector\": \"#pays-CM\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-KE\", \"selector\": \"#pays-KE\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-RW\", \"selector\": \"#pays-RW\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-ZA\", \"selector\": \"#pays-ZA\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-UG\", \"selector\": \"#pays-UG\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays", "{\"control_id\": \"s-pays::#pays-TZ\", \"selector\": \"#pays-TZ\", \"component_kind\": \"country selection\", \"event\": \"vitrine:pays"]
- **visible_components** : ["logo + 15 live country buttons"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-abonnement", "test_id": "NAV-20-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-abo-choix", "test_id": "NAV-20-2"}]
- **back_behavior** : ["s-abonnement"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["DIRECT_LOCATION_NAVIGATION", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action", "vitrine:pays-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-abo-choix
- **kind** : catalog_screen
- **title** : Choix de l’abonnement (Pass selection)
- **route_or_entry** : pass/index.html?country=BJ&lang=fr
- **source_files** : ["pass/index.html?country=BJ&lang=fr", "pass/index.html + pass/pass.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "alias → s-pass", "availability": "available", "direct_access": "pass/index.html?country=BJ&lang=fr", "required_state": ["language"], "route_parameters": ["country?", "ecran?", "pass?"]}
- **visible_controls** : ["{\"control_id\": \"s-abo-choix::#ac-back\", \"selector\": \"#ac-back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:pass-a", "{\"control_id\": \"s-abo-choix::#ac-audio-express\", \"selector\": \"#ac-audio-express\", \"component_kind\": \"pass audio preview\"", "{\"control_id\": \"s-abo-choix::#ac-track-express\", \"selector\": \"#ac-track-express\", \"component_kind\": \"pass audio preview\"", "{\"control_id\": \"s-abo-choix::#ac-toggle-express\", \"selector\": \"#ac-toggle-express\", \"component_kind\": \"pass audio previe", "{\"control_id\": \"s-abo-choix::#ac-back10-express\", \"selector\": \"#ac-back10-express\", \"component_kind\": \"pass audio previe", "{\"control_id\": \"s-abo-choix::#ac-seek-express\", \"selector\": \"#ac-seek-express\", \"component_kind\": \"pass audio preview\", ", "{\"control_id\": \"s-abo-choix::#ac-fwd10-express\", \"selector\": \"#ac-fwd10-express\", \"component_kind\": \"pass audio preview\"", "{\"control_id\": \"s-abo-choix::#ac-choose-express\", \"selector\": \"#ac-choose-express\", \"component_kind\": \"pass audio previe", "{\"control_id\": \"s-abo-choix::#ac-audio-pro\", \"selector\": \"#ac-audio-pro\", \"component_kind\": \"pass audio preview\", \"event", "{\"control_id\": \"s-abo-choix::#ac-track-pro\", \"selector\": \"#ac-track-pro\", \"component_kind\": \"pass audio preview\", \"event", "{\"control_id\": \"s-abo-choix::#ac-toggle-pro\", \"selector\": \"#ac-toggle-pro\", \"component_kind\": \"pass audio preview\", \"eve", "{\"control_id\": \"s-abo-choix::#ac-back10-pro\", \"selector\": \"#ac-back10-pro\", \"component_kind\": \"pass audio preview\", \"eve", "{\"control_id\": \"s-abo-choix::#ac-seek-pro\", \"selector\": \"#ac-seek-pro\", \"component_kind\": \"pass audio preview\", \"event\":", "{\"control_id\": \"s-abo-choix::#ac-fwd10-pro\", \"selector\": \"#ac-fwd10-pro\", \"component_kind\": \"pass audio preview\", \"event", "{\"control_id\": \"s-abo-choix::#ac-choose-pro\", \"selector\": \"#ac-choose-pro\", \"component_kind\": \"choose pass\", \"event\": \"v"]
- **visible_components** : ["live Express/Pro cards"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-pays", "test_id": "NAV-21-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-payer", "test_id": "NAV-21-2"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-active-express", "test_id": "NAV-21-3"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-active-pro", "test_id": "NAV-21-4"}]
- **back_behavior** : ["s-pays"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:pass-action", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "LOCAL_HTML_AUDIO", "vitrine:pass-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:pass-action", "vitrine:pass-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-payer
- **kind** : catalog_screen
- **title** : Paiement (TEST_ONLY activation)
- **route_or_entry** : pass/index.html?country=BJ&lang=fr
- **source_files** : ["pass/index.html?country=BJ&lang=fr", "pass/index.html?ecran=payer + pass/pass.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "alias → s-pass; no checkout", "availability": "available", "direct_access": "pass/index.html?country=BJ&lang=fr", "required_state": ["language"], "route_parameters": ["country?", "ecran?", "pass?"]}
- **visible_controls** : ["{\"control_id\": \"s-payer::#pay-now\", \"selector\": \"#pay-now\", \"component_kind\": \"TEST_ONLY payment activation\", \"event\": \"", "{\"control_id\": \"s-payer::#pay-later\", \"selector\": \"#pay-later\", \"component_kind\": \"cancel/back\", \"event\": \"vitrine:pass-"]
- **visible_components** : ["live simulation UI"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-abo-choix", "test_id": "NAV-22-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-active-express", "test_id": "NAV-22-2"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-active-pro", "test_id": "NAV-22-3"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-echec", "test_id": "NAV-22-4"}]
- **back_behavior** : ["s-abo-choix"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:pass-action", "vitrine:pass-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:pass-action", "vitrine:pass-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]
- **open_questions** : ["#pay-later: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-active-express
- **kind** : catalog_screen
- **title** : Activation Express (Express activation)
- **route_or_entry** : etapes/index.html?ecran=actif-express&lang=fr
- **source_files** : ["etapes/index.html?ecran=actif-express&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "etapes/index.html?ecran=actif-express&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-active-express::#active-mes-pubs\", \"selector\": \"#active-mes-pubs\", \"component_kind\": \"navigation/actio"]
- **visible_components** : ["live test activation UI"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-result-express", "test_id": "NAV-23-1"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-active-pro
- **kind** : catalog_screen
- **title** : Activation Pro (Pro activation)
- **route_or_entry** : etapes/index.html?ecran=actif-pro&lang=fr
- **source_files** : ["etapes/index.html?ecran=actif-pro&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "etapes/index.html?ecran=actif-pro&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-active-pro::#active-mes-pubs-pro\", \"selector\": \"#active-mes-pubs-pro\", \"component_kind\": \"navigation/a"]
- **visible_components** : ["live test activation UI"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-result-pro", "test_id": "NAV-24-1"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]

### s-echec
- **kind** : catalog_screen
- **title** : Échec (Activation failure)
- **route_or_entry** : suite/index.html?ecran=echec&format=t1&lang=fr
- **source_files** : ["suite/index.html?ecran=echec&format=t1&lang=fr", "suite/index.html + suite/suite.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "direct / restore gap", "availability": "available", "direct_access": "suite/index.html?ecran=echec&format=t1&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-echec::#echec-retry\", \"selector\": \"#echec-retry\", \"component_kind\": \"retry purchase\", \"event\": \"vitrin", "{\"control_id\": \"s-echec::#echec-video\", \"selector\": \"#echec-video\", \"component_kind\": \"catalogued selector absent from a"]
- **visible_components** : ["live retry UI"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-abonnement", "test_id": "NAV-25-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-result", "test_id": "NAV-25-2"}]
- **back_behavior** : ["s-montre"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:suite-action", "OPEN"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:suite-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]
- **open_questions** : ["#echec-video: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-result-express
- **kind** : catalog_screen
- **title** : Résultat Express (Express result)
- **route_or_entry** : resultat/index.html?mode=express&lang=fr
- **source_files** : ["resultat/index.html?mode=express&lang=fr", "resultat/index.html + resultat/resultat.js; old selectors not matched", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "legacy alias to shared active s-result", "availability": "shared-result-alias", "direct_access": "resultat/index.html?mode=express&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-result-express::#video-play\", \"selector\": \"#video-play\", \"component_kind\": \"catalogue-only Express/Pro", "{\"control_id\": \"s-result-express::#share\", \"selector\": \"#share\", \"component_kind\": \"catalogue-only Express/Pro result se", "{\"control_id\": \"s-result-express::#restart\", \"selector\": \"#restart\", \"component_kind\": \"catalogue-only Express/Pro resul", "{\"control_id\": \"s-result-express::#save\", \"selector\": \"#save\", \"component_kind\": \"catalogue-only Express/Pro result sele"]
- **visible_components** : ["private native preview + live actions"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-commerce", "test_id": "NAV-26-2"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-resto", "test_id": "NAV-26-3"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-beaute", "test_id": "NAV-26-4"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["OPEN", "OPEN", "OPEN", "OPEN"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **bridge_method** : None / OPEN
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]
- **open_questions** : ["#video-play: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#share: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#restart: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#save: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-result-pro
- **kind** : catalog_screen
- **title** : Résultat Pro (Pro result)
- **route_or_entry** : resultat/index.html?mode=pro&lang=fr
- **source_files** : ["resultat/index.html?mode=pro&lang=fr", "resultat/index.html + resultat/resultat.js; old selectors not matched", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "legacy alias to shared active s-result", "availability": "shared-result-alias", "direct_access": "resultat/index.html?mode=pro&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-result-pro::#video-play\", \"selector\": \"#video-play\", \"component_kind\": \"catalogue-only Express/Pro res", "{\"control_id\": \"s-result-pro::#share\", \"selector\": \"#share\", \"component_kind\": \"catalogue-only Express/Pro result select", "{\"control_id\": \"s-result-pro::#restart\", \"selector\": \"#restart\", \"component_kind\": \"catalogue-only Express/Pro result se", "{\"control_id\": \"s-result-pro::#save\", \"selector\": \"#save\", \"component_kind\": \"catalogue-only Express/Pro result selector"]
- **visible_components** : ["private native preview + live actions"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-commerce", "test_id": "NAV-27-2"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-resto", "test_id": "NAV-27-3"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-formats-beaute", "test_id": "NAV-27-4"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["OPEN", "OPEN", "OPEN", "OPEN"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters"]
- **bridge_method** : None / OPEN
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]
- **open_questions** : ["#video-play: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#share: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#restart: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified.", "#save: The catalogue selector exists but no unambiguous active source handler/DOM binding was verified."]

### s-renouvellement
- **kind** : catalog_screen
- **title** : Fin du Pass — renouvellement (Pass ended — renewal)
- **route_or_entry** : renouvellement/index.html?mode=expire&lang=fr
- **source_files** : ["renouvellement/index.html?mode=expire&lang=fr", "renouvellement/index.html + renouvellement/app.js", "vitrine-video-app/src/main/assets/mockup/v17/renouvellement/index.html", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js", "vitrine-video-app/src/main/assets/mockup/v17/renouvellement/app.js"]
- **role** : Founder-approved updated HTML/CSS/JS renewal surface; product copy and audio are stored in product assets.
- **variants** : ["fr", "en", "local audio error shows the renewal #audio-error message; page is not vertically scrollable by contract"]
- **entry_conditions** : {"qualification": "founder-approved paid-pass expiry surface; reached only when Android emits PAID_PASS_EXPIRED", "availability": "blocked_pending_native_paid_pass_expired_delivery", "direct_access": "renouvellement/index.html?mode=expire&lang=fr", "required_state": ["language", "creationId", "videoId", "returnContext", "entitlementState"], "route_parameters": ["mode", "lang"]}
- **visible_controls** : ["{\"control_id\": \"s-renouvellement::#back\", \"selector\": \"#back\", \"component_kind\": \"navigation\", \"event\": \"vitrine:renouve", "{\"control_id\": \"s-renouvellement::#listen\", \"selector\": \"#listen\", \"component_kind\": \"renewal voice player\", \"event\": \"H", "{\"control_id\": \"s-renouvellement::#next\", \"selector\": \"#next\", \"component_kind\": \"navigation/action\", \"event\": \"vitrine:", "{\"control_id\": \"s-renouvellement::#restart\", \"selector\": \"#restart\", \"component_kind\": \"navigation/action\", \"event\": \"vi"]
- **visible_components** : ["#back", "#listen", "#next", "#restart"]
- **outgoing_transitions** : [{"trigger": "#back visible Back control", "to": "s-result", "test_id": "NAV-30-1"}, {"trigger": "#next visible Next control", "to": "s-pays", "test_id": "NAV-30-2"}, {"trigger": "#restart visible Recommencer control", "to": "s-result", "test_id": "NAV-30-3"}]
- **back_behavior** : ["s-result"]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["local audio error shows the renewal #audio-error message; page is not vertically scrollable by contract"]
- **events_emitted** : ["vitrine:renouvellement-action", "HTMLAudioElement event/action: play", "vitrine:renouvellement-action", "vitrine:renouvellement-action"]
- **data_consumed** : ["screenId", "language", "state.creationId", "videoId", "state.sector", "state.format", "renderState", "entitlementState", "returnContext"]
- **data_produced** : ["screenId", "route parameters", "state.offerOrigin"]
- **bridge_method** : vitrine:renouvellement-action via android-v17-bridge.js; local audio is WebView-local
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN", "PRODUCTION_UNPROVEN"]
- **open_questions** : ["Android host must emit paid_pass_expired; MainActivity.handleRenewalAction is absent and no device proof exists.", "Renewal audio/mp4 playout and paid Pass activation are not claimed as runtime-proven."]

### s-no-network
- **kind** : catalog_screen
- **title** : Absence de réseau (Network unavailable)
- **route_or_entry** : etapes/index.html?ecran=hors-ligne&lang=fr
- **source_files** : ["etapes/index.html?ecran=hors-ligne&lang=fr", "etapes/index.html + etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; local audio/video only where page file binds it.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "test-only", "availability": "available", "direct_access": "etapes/index.html?ecran=hors-ligne&lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-no-network::#nn-retry\", \"selector\": \"#nn-retry\", \"component_kind\": \"navigation/action\", \"event\": \"vitr"]
- **visible_components** : ["live network-error UI"]
- **outgoing_transitions** : [{"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-result", "test_id": "NAV-29-1"}, {"trigger": "Catalog declares this destination; exact selector/guard must be found in the screen/control matrix.", "to": "s-abonnement", "test_id": "NAV-29-2"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:etapes-action"]
- **data_consumed** : ["screenId", "language", "state.sector", "state.specialty", "state.format", "state.country", "state.answers", "state.creationId", "state.scene", "renderState", "videoId"]
- **data_produced** : ["screenId", "route parameters", "vitrine:etapes-action"]
- **bridge_method** : android-v17-bridge.js::dispatchRoute
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]

### s-free-preview
- **kind** : catalog_screen
- **title** : Aperçu gratuit (gratuit et illimité) (Free, unlimited preview)
- **route_or_entry** : apercu-gratuit/index.html?lang=fr
- **source_files** : ["apercu-gratuit/index.html?lang=fr", "apercu-gratuit/index.html + vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"]
- **role** : Validated official bilingual HTML/CSS/JS surface; the OK action is WebView-local; two inline base64 images.
- **variants** : ["fr", "en", "empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **entry_conditions** : {"qualification": "intercept after verified render — WebView surface", "availability": "available", "direct_access": "apercu-gratuit/index.html?lang=fr", "required_state": ["language"], "route_parameters": []}
- **visible_controls** : ["{\"control_id\": \"s-free-preview::#ok-voir-video\", \"selector\": \"#ok-voir-video\", \"component_kind\": \"navigation / final con"]
- **visible_components** : ["inline base64 images (page and images are self-contained)", "#ok-voir-video"]
- **outgoing_transitions** : [{"trigger": "The free, unlimited preview page emits the OK action; the result stays one tap away, never automatic.", "to": "s-result", "test_id": "NAV-17-3"}]
- **reload_behavior** : rechargement de la page ; état dérivé restauré depuis URL/paramètres (scroll via sessionStorage vv-scroll*)
- **persistence_behavior** : Web state/sessionStorage + native UI/session checkpoints only on wired methods; exact per-field persistence not assumed.
- **error_states** : ["empty/loading/error/offline/ready only where the page/bridge exposes that state; see 12_ERROR_RECOVERY_MATRIX.json"]
- **events_emitted** : ["vitrine:free-preview-action"]
- **data_consumed** : ["screenId", "language", "state.creationId", "videoId", "renderState"]
- **data_produced** : ["screenId", "route parameters"]
- **bridge_method** : None — the OK action stays in the WebView
- **evidence_status** : ["CURRENT_SOURCE_PROOF", "CONTRACT_ONLY", "ANDROID_DEVICE_UNPROVEN"]
- **open_questions** : ["Page copy ships in French in both languages; EN copy pending founder approval."]

### s-review
- **kind** : runtime_state
- **title** : Revue de prise (HTML fallback de la review native)
- **route_or_entry** : previsualisation/vue.html?format=...&scene=...
- **source_files** : ["vitrine-video-app/src/main/assets/mockup/v17/previsualisation/vue.html", "vitrine-video-app/src/main/assets/mockup/v17/previsualisation/vue.js", "vitrine-video-app/src/main/assets/mockup/v17/previsualisation/vue.css", "WIRING_MAP/01_SCREEN_ROUTE_CATALOG.json#additional_runtime_states[0]"]
- **role** : Surface de revue de la prise (HTML). MainActivity implémente aussi une review overlay native TextureView. Non restaurée après rechargement (restorable=false).
- **variants** : ["FR/EN"]
- **entry_conditions** : {"qualification": "capture native terminée ou vidéo d'exemple ouverte dans la maquette", "route_parameters": ["format", "scene", "lang", "requestId", "creationId", "videoId"]}
- **visible_controls** : ["bouton Refaire", "bouton Scène suivante", "bouton Passer au montage", "vidéo (exemple)"]
- **back_behavior** : navigation retour vers l'écran précédent (guide/instructions) — voir navigation back Android
- **reload_behavior** : non restauré (restorable=false) : la page se recharge sans état de prise
- **persistence_behavior** : aucune — l'état de revue ne survit pas au rechargement
- **events_emitted** : ["vitrine:review-action"]
- **data_consumed** : paramètres URL (requestId, creationId, videoId, progress)
- **data_produced** : aucune persistance locale
- **bridge_method** : vitrine:host-request (render.prepare à la fin de la revue)
- **evidence_status** : OBSERVED (maquette) + NOT_LISTED_AS_DISTINCT_SCREEN (catalogue)
- **open_questions** : ["Preuve device non rejouée"]

### s-expire
- **kind** : runtime_state
- **title** : Expiration d'abonnement (vue générique actuelle)
- **route_or_entry** : etapes/index.html?ecran=expire
- **source_files** : ["vitrine-video-app/src/main/assets/mockup/v17/etapes/index.html", "vitrine-video-app/src/main/assets/mockup/v17/etapes/etapes.js", "vitrine-video-app/src/main/assets/mockup/v17/etapes/etapes.css", "WIRING_MAP/01_SCREEN_ROUTE_CATALOG.json#additional_runtime_states[1]"]
- **role** : Vue générique d'expiration actuelle. Restorable via route (etapes?ecran=expire) et pont restore (BRIDGE RESTORABLE_SET / routeForScreen). Ne prouve PAS l'UI approuvée de fin de pass payant.
- **variants** : ["FR/EN"]
- **entry_conditions** : {"qualification": "abonnement expiré détecté côté hôte/bridge", "route_parameters": ["ecran=expire", "lang"]}
- **visible_controls** : ["retour / accueil"]
- **back_behavior** : retour intercepté par l'hôte (predictive back) ; peut renvoyer au flux d'abonnement
- **reload_behavior** : restaurable (restorable=true) : le paramètre ecran=expire suffit à redessiner l'écran
- **persistence_behavior** : aucune liée à la session de création ; dépend de l'état d'abonnement côté hôte
- **events_emitted** : ["vitrine:etapes-action"]
- **data_consumed** : aucun
- **data_produced** : aucun
- **bridge_method** : etapes (route hôte)
- **evidence_status** : RESTORABLE via route + bridge — OBSERVED
- **open_questions** : ["UI payante dédiée non approuvée/livrée"]

### s-payer-simulation-modal
- **kind** : overlay_inline
- **title** : Dialogue simulation de paiement (overlay modal)
- **route_or_entry** : pass/pass.js openSimulation()
- **source_files** : ["vitrine-video-app/src/main/assets/mockup/v17/pass/pass.js", "vitrine-video-app/src/main/assets/mockup/v17/pass/index.html (dialog#simulation)"]
- **role** : overlay modal (showModal) ; bloque choose-express/choose-pro pendant paymentPending
- **variants** : ["FR/EN (simulation-title/description/offer/confirm/cancel)"]
- **entry_conditions** : {"qualification": "clic sur « Simuler le paiement »"}
- **visible_controls** : ["#simulation-confirm", "#simulation-cancel"]
- **outgoing_transitions** : [{"trigger": "confirm", "to": "s-abo-choix (activation native requise, message affiché)"}, {"trigger": "cancel", "to": "s-abo-choix (decline)"}]
- **back_behavior** : fermeture via cancel ou Escape (showModal)
- **reload_behavior** : disparition (dialog non persistant)
- **persistence_behavior** : aucune
- **error_states** : ["Prix invalides -> Error('Prix invalides')"]
- **events_emitted** : ["vitrine:pass-action"]
- **data_consumed** : country, prices (grille statique publiée `pays/prices.js` ou remplacement `configure({ prices })`)
- **data_produced** : aucune
- **evidence_status** : OBSERVED

### s-result-fullscreen
- **kind** : overlay_inline
- **title** : Plein écran résultat (même vidéo, sans rechargement)
- **route_or_entry** : resultat/resultat.js (#open-full / #close-full)
- **source_files** : ["vitrine-video-app/src/main/assets/mockup/v17/resultat/resultat.js"]
- **role** : overlay plein écran in-page ; l'hôte Android masque ses barres système
- **variants** : ["FR/EN", "vitrine:result-fullscreen {active:bool}"]
- **entry_conditions** : {"qualification": "clic « Voir en grand »"}
- **visible_controls** : ["#open-full", "#close-full", "video (même élément)"]
- **back_behavior** : fermeture plein écran via #close-full
- **reload_behavior** : disparition
- **persistence_behavior** : aucune
- **events_emitted** : ["vitrine:result-fullscreen"]
- **data_consumed** : même vidéo
- **data_produced** : aucune
- **evidence_status** : OBSERVED

### s-restart-confirm
- **kind** : overlay_inline
- **title** : Dialogue « Recommencer une nouvelle publicité »
- **route_or_entry** : resultat/resultat.js (#restart-dialog)
- **source_files** : ["vitrine-video-app/src/main/assets/mockup/v17/resultat/resultat.js"]
- **role** : overlay modal de confirmation (Rester / Recommencer)
- **variants** : ["restart-stay / restart-confirm FR/EN"]
- **entry_conditions** : {"qualification": "clic sur « Recommencer une nouvelle publicité »"}
- **visible_controls** : ["#restart-stay", "#restart-confirm"]
- **outgoing_transitions** : [{"trigger": "confirm", "to": "s-restart (etapes?ecran=langue) — écran de langue"}, {"trigger": "stay", "to": "reste sur resultat"}]
- **back_behavior** : fermeture via stay/Escape
- **reload_behavior** : disparition
- **persistence_behavior** : aucune
- **events_emitted** : ["vitrine:result-action {action:'restart'}"]
- **data_consumed** : aucun
- **data_produced** : aucune
- **evidence_status** : OBSERVED

### s-render-progress-bar
- **kind** : overlay_inline
- **title** : Barre de progression de montage (in-page)
- **route_or_entry** : resultat/resultat.js (#render-progress)
- **source_files** : ["vitrine-video-app/src/main/assets/mockup/v17/resultat/resultat.js"]
- **role** : élémént de progression inline rendu dans la page résultat (state=rendering) ; hidden quand done ; aria-label « Progression du montage »
- **variants** : ["hidden quand state!=rendering"]
- **entry_conditions** : {"qualification": "état rendering reçu (hôte natif ou fixture)"}
- **visible_controls** : ["<progress id=render-progress>"]
- **back_behavior** : n/a
- **reload_behavior** : redessinée depuis l'état fourni par l'hôte ; non restaurée depuis sessionStorage
- **persistence_behavior** : aucune — entrée : host-pushed state
- **error_states** : ["Progression décroissante -> Error"]
- **data_consumed** : state{progress,requestId}
- **data_produced** : aucune
- **evidence_status** : OBSERVED

### s-guide-etapes-avant-tournage
- **kind** : overlay_inline
- **title** : Étapes du guide intro A→D (done / en-cours)
- **route_or_entry** : avant-tournage/guide-intro.html
- **source_files** : ["vitrine-video-app/src/main/assets/mockup/v17/avant-tournage/guide-intro.html", "vitrine-video-app/src/main/assets/mockup/v17/avant-tournage/guide-intro.js"]
- **role** : stepper visuel avant prise ; pas un écran séparé (intégré à la page guide)
- **variants** : ["done", "en-cours", "FR/EN"]
- **entry_conditions** : {"qualification": "arrivée sur guide-intro"}
- **visible_controls** : ["étapes A–D"]
- **back_behavior** : retour au flux précédent
- **reload_behavior** : redessinées (état éphémère)
- **persistence_behavior** : aucune
- **events_emitted** : ["vitrine:avant-tournage-action"]
- **data_consumed** : aucun
- **data_produced** : aucune
- **evidence_status** : OBSERVED
