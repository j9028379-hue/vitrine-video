/*
 * Canonical V10 composition registry.
 *
 * This file describes the existing adaptive layer; it is not a second
 * renderer. DOM composition remains in adaptive-v10-ui.js, flow state remains
 * in index.html, and native behavior remains in android-v10-bridge.js and
 * MainActivity.kt. The registry is deliberately limited to provenance,
 * geometry, live controls and proof state so a visual change cannot silently
 * change a route or a native contract.
 */
(function () {
  "use strict";

  const screen = (id, referenceIds, sourceAssets, visibleAssets, liveControls, voices, nativeAction, exits, divergences) => ({
    id,
    referenceIds: Object.freeze([...(referenceIds || [])]),
    sourceAssets: Object.freeze([...(sourceAssets || [])]),
    visibleAssets: Object.freeze([...(visibleAssets || [])]),
    liveControls: Object.freeze([...(liveControls || [])]),
    voices: Object.freeze(voices || {}),
    nativeAction: nativeAction || null,
    exits: Object.freeze([...(exits || [])]),
    divergences: Object.freeze([...(divergences || [])]),
  });

  const rawScreens = [
    screen("s-splash", [], ["assets/images/logo.webp"], ["assets/images/logo.webp"], [], {}, null, ["s-lang"]),
    screen("s-lang", [], ["assets/images/logo.webp"], ["assets/images/logo.webp"], [".lang-card[data-lang=fr]", ".lang-card[data-lang=en]", "#lang-next"], {}, null, ["s-intro"]),
    screen("s-intro", ["REF-01"], ["assets/images/presentation-accueil.webp", "assets/images/en/presentation-accueil-en.webp"], ["assets/images/presentation-accueil.webp", "assets/images/en/presentation-accueil-en.webp"], ["#intro-back", "#pres-hot-audio", "#pres-track", "#pres-toggle", "#pres-back", "#pres-seek", "#pres-fwd", "#intro-next"], { fr: "assets/audio/vo-accueil-presentation.mp3", en: "assets/audio/en/vo-accueil-presentation.mp3" }, null, ["s-lang", "s-sector"]),
    screen("s-sector", [], ["assets/images/secteurs.webp", "assets/images/en/secteurs-en.webp", "assets/images/commerce.webp", "assets/images/coiffure.webp", "assets/images/resto.webp"], ["assets/images/commerce.webp", "assets/images/coiffure.webp", "assets/images/resto.webp"], ["#sector-back", "[data-sec=commerce]", "[data-sec=beaute]", "[data-sec=resto]"], {}, null, ["s-intro", "s-presentation-commerce", "s-specialty", "s-presentation-resto"]),
    screen("s-presentation-commerce", ["REF-02"], ["assets/images/presentation-commerce.webp", "assets/images/en/presentation-commerce-en.webp"], ["assets/images/presentation-commerce.webp", "assets/images/en/presentation-commerce-en.webp"], ["#com-back", "#com-pres-hot", "#com-track", "#com-toggle", "#com-back10", "#com-seek", "#com-fwd10", "#com-next"], { fr: "assets/audio/vo-secteur-commerce.mp3", en: "assets/audio/en/vo-secteur-commerce.mp3" }, null, ["s-sector", "s-formats-commerce"]),
    screen("s-formats-commerce", ["A-COM-FMT"], ["assets/images/formats-commerce.webp", "assets/images/adaptive-crops/commerce-1.webp", "assets/images/adaptive-crops/commerce-2.webp", "assets/images/adaptive-crops/commerce-3.webp", "assets/images/adaptive-crops/commerce-4.webp"], ["assets/images/adaptive-crops/commerce-1.webp", "assets/images/adaptive-crops/commerce-2.webp", "assets/images/adaptive-crops/commerce-3.webp", "assets/images/adaptive-crops/commerce-4.webp"], ["#com-formats-back", "[data-format=t1]", "[data-format=t2]", "[data-format=t3]", "[data-format=t4]"], {}, "onTemplateSelectionCommitted", ["s-presentation-commerce", "s-montre"], ["A-COM-FMT reste la référence de provenance ; le mode B affiche les quatre crops approuvés et garde t1 à t4."]),
    screen("s-presentation-resto", ["REF-03"], ["assets/images/presentation-resto.webp", "assets/images/en/presentation-resto-en.webp"], ["assets/images/presentation-resto.webp", "assets/images/en/presentation-resto-en.webp"], ["#resto-back", "#resto-pres-hot", "#resto-track", "#resto-toggle", "#resto-back10", "#resto-seek", "#resto-fwd10", "#resto-next"], { fr: "assets/audio/vo-secteur-resto.mp3", en: "assets/audio/en/vo-secteur-resto.mp3" }, null, ["s-sector", "s-formats-resto"]),
    screen("s-formats-resto", ["A-RESTO-FMT"], ["assets/images/formats-resto.webp", "assets/images/en/formats-resto-en.webp"], ["assets/images/formats-resto.webp", "assets/images/en/formats-resto-en.webp"], ["#resto-formats-back", "[data-format=r1]", "[data-format=r2]", "[data-format=r3]", "[data-format=r4]"], {}, "onTemplateSelectionCommitted", ["s-presentation-resto", "s-montre"], ["Les quatre actions r1 à r4 restent live ; r4 est conservé et résout nativement vers RESTAURATION-T5."]),
    screen("s-specialty", ["A-SPECIALTY"], ["assets/images/choix-secteur-beaute.webp", "assets/images/en/choix-secteur-beaute-en.webp", "assets/images/adaptive-crops/specialty-coiffeur.webp", "assets/images/adaptive-crops/specialty-coiffeuse.webp", "assets/images/adaptive-crops/specialty-esth.webp"], ["assets/images/adaptive-crops/specialty-coiffeur.webp", "assets/images/adaptive-crops/specialty-coiffeuse.webp", "assets/images/adaptive-crops/specialty-esth.webp"], ["#specialty-back", "[data-specialty=coiffeur]", "[data-specialty=coiffeuse]", "[data-specialty=estheticienne]"], {}, null, ["s-sector", "s-presentation-beaute"]),
    screen("s-presentation-beaute", ["REF-04", "REF-05", "REF-06"], ["assets/images/presentation-coiffeur.webp", "assets/images/presentation-coiffeuse.webp", "assets/images/presentation-esth.webp", "assets/images/en/presentation-coiffeur-en.webp", "assets/images/en/presentation-coiffeuse-en.webp", "assets/images/en/presentation-esth-en.webp", "assets/images/presentation-references/coiffeur-fr.webp", "assets/images/presentation-references/coiffeuse-fr.webp", "assets/images/presentation-references/estheticienne-fr.webp"], ["assets/images/presentation-references/coiffeur-fr.webp", "assets/images/presentation-references/coiffeuse-fr.webp", "assets/images/presentation-references/estheticienne-fr.webp"], ["#beaute-pres-back", "#beaute-pres-hot", "#beaute-pres-track", "#beaute-toggle", "#beaute-back10", "#beaute-seek", "#beaute-fwd10", "#beaute-pres-next"], { specialty: { coiffeur: { fr: "assets/audio/vo-presentation-coiffeur.mp3", en: "assets/audio/en/vo-presentation-coiffeur.mp3" }, coiffeuse: { fr: "assets/audio/vo-presentation-coiffeuse.mp3", en: "assets/audio/en/vo-presentation-coiffeuse.mp3" }, estheticienne: { fr: "assets/audio/vo-presentation-esth.mp3", en: "assets/audio/en/vo-presentation-esth.mp3" } } }, null, ["s-specialty", "s-formats-beaute"], ["Les posters de référence sélectionnés sont FR ; faute d’une référence EN sélectionnée correspondante, l’adaptive réutilise la composition choisie sans inventer d’asset."]),
    screen("s-formats-beaute", ["A-BEAUTY-FMT"], ["assets/images/formats-coiffeur.webp", "assets/images/en/formats-coiffeur-en.webp", "assets/images/formats-coiffeuse.webp", "assets/images/en/formats-coiffeuse-en.webp", "assets/images/formats-esth.webp", "assets/images/en/formats-esth-en.webp", "assets/images/adaptive-crops/beauty-1.webp", "assets/images/adaptive-crops/beauty-2.webp", "assets/images/adaptive-crops/beauty-3.webp", "assets/images/adaptive-crops/hairdresser-work.webp", "assets/images/adaptive-crops/hairdresser-salon.webp", "assets/images/adaptive-crops/hairdresser-tour.webp", "assets/images/adaptive-crops/esthetician-work.webp", "assets/images/adaptive-crops/esthetician-salon.webp", "assets/images/adaptive-crops/esthetician-tour.webp"], ["assets/images/adaptive-crops/beauty-1.webp", "assets/images/adaptive-crops/hairdresser-work.webp", "assets/images/adaptive-crops/esthetician-work.webp"], ["#beaute-fmt-back", "[data-format=b1]", "[data-format=b2]", "[data-format=b4]", "[data-beauty-audio-format]"], { presentation: "selected-specialty-presentation-voice" }, "onTemplateSelectionCommitted", ["s-presentation-beaute", "s-montre"], ["Les trois formats b1, b2 et b4 restent. Les banques guides manquantes coiffeuse/b2 et esthéticienne/b2 gardent les fallbacks déclarés ; aucune voix n’est inventée."]),
    screen("s-montre", ["REF-07"], ["assets/images/montre.webp", "assets/images/en/montre-en.webp", "assets/images/adaptive-crops/montre-header.webp", "assets/images/adaptive-crops/montre-presenter.webp"], ["assets/images/montre.webp", "assets/images/en/montre-en.webp"], ["#montre-back", "#montre-hot", "#montre-track", "#montre-toggle", "#montre-back10", "#montre-seek", "#montre-fwd10", "#montre-next"], { format: "selected-format-voice" }, null, ["s-formats-commerce", "s-formats-resto", "s-formats-beaute", "s-questions"], ["Montre est une seule composition proportionnelle 831×1893 ; les crops header/presenter restent des références techniques et ne sont pas composés en calques."]),
    screen("s-questions", [], ["assets/images/logo.webp"], ["assets/images/logo.webp"], ["#questions-back", "#q-nom", "#q-produit", "#q-prix", "#q-accroche", "#q-promo", "#q-fin", "#q-quartier", "#q-whatsapp", "#questions-next"], {}, "saveResponses", ["s-montre", "s-guide-intro"]),
    screen("s-guide-intro", [], ["assets/images/logo.webp"], ["assets/images/logo.webp"], ["#guide-intro-back", "#guide-intro-next"], {}, null, ["s-questions", "s-capture"]),
    screen("s-film-intro", ["REF-08"], ["assets/images/scene-film-intro.webp", "assets/images/en/scene-film-intro-en.webp"], ["assets/images/scene-film-intro.webp", "assets/images/en/scene-film-intro-en.webp"], ["#film-intro-back", "#film-intro-start"], {}, "openSceneCamera", ["s-capture"], ["Écran pré-caméra conservé et adaptive, mais la route normale validée est guide → s-capture → CameraX ; MainActivity le restaure comme s-capture."]),
    screen("s-capture", [], ["assets/video/scenes", "assets/audio"], ["#capture-root"], ["#flow-back", "#guide-audio-toggle", "#guide-audio-back", "#guide-audio-seek", "#guide-audio-forward", "#flow-start", "#flow-recap-btn", "#flow-play", "#flow-sound", "#flow-pause", "#flow-redo", "#flow-next"], { guide: "format/specialty scene-guide bank", recap: { fr: "assets/audio/vo-recap-scene1.mp3", en: "assets/audio/en/vo-recap-scene1.mp3" } }, "openSceneCamera / openSceneReview / launchMontage", ["s-guide-intro", "s-film-intro", "s-loading", "s-result"], ["SCENE_VIDEO fournit uniquement un indice de guide navigateur ; l’enregistrement et la revue réels restent CameraX/contrats natifs."]),
    screen("s-loading", ["A-LOADING"], ["assets/images/video-loading.webp", "assets/images/en/video-loading-en.webp"], ["native render overlay"], [], {}, "launchMontage", ["s-result", "s-no-network"], ["La progression et la vérification sont natives ; aucun pourcentage JS ou faux rendu n’est utilisé."]),
    screen("s-result", ["REF-09"], ["assets/images/video-result.webp", "assets/images/en/video-result-en.webp"], ["assets/images/video-result.webp", "assets/images/en/video-result-en.webp"], ["#result-play", "#credit-digit", "#result-whatsapp", "#result-save", "#result-restart"], {}, "openFinalPreview / requestVideoShare / requestVideoSave", ["s-abonnement", "s-formats-commerce", "s-formats-resto", "s-formats-beaute"], ["Le crédit reste dynamique ; l’aperçu final réel appartient à l’overlay natif après rendu vérifié."]),
    screen("s-abonnement", ["A-PASS:abonnement"], ["assets/images/abonnement.webp", "assets/images/en/abonnement-en.webp"], ["logo + live test-pass UI"], ["#abo-back", "#abo-audio", "#abo-track", "#abo-toggle", "#abo-back10", "#abo-seek", "#abo-fwd10", "#abo-next", "#abo-restart"], { fr: "assets/audio/vo-abonnement.mp3", en: "assets/audio/en/vo-abonnement.mp3" }, null, ["s-result", "s-pays"], ["Pass et paiement restent des simulations locales de test ; aucune entitlement commerciale n’est revendiquée."]),
    screen("s-pays", ["A-PASS:pays"], ["assets/images/pays.webp", "assets/images/en/pays-en.webp"], ["logo + 15 live country buttons"], ["#pays-back", "#pays-NG", "#pays-GH", "#pays-BJ", "#pays-BF", "#pays-CI", "#pays-NE", "#pays-SN", "#pays-TG", "#pays-ML", "#pays-CM", "#pays-KE", "#pays-RW", "#pays-ZA", "#pays-UG", "#pays-TZ"], {}, null, ["s-abonnement", "s-abo-choix"], ["Les prix sont des valeurs de test locales liées au pays choisi, pas une tarification commerciale."]),
    screen("s-abo-choix", ["A-PASS:abo-choix"], ["assets/images/abo-choix.webp", "assets/images/en/abo-choix-en.webp"], ["live Express/Pro cards"], ["#ac-back", "#ac-audio-express", "#ac-track-express", "#ac-toggle-express", "#ac-back10-express", "#ac-seek-express", "#ac-fwd10-express", "#ac-choose-express", "#ac-audio-pro", "#ac-track-pro", "#ac-toggle-pro", "#ac-back10-pro", "#ac-seek-pro", "#ac-fwd10-pro", "#ac-choose-pro"], { express: { fr: "assets/audio/vo-pass-express.mp3", en: "assets/audio/en/vo-pass-express.mp3" }, pro: { fr: "assets/audio/vo-pass-pro.mp3", en: "assets/audio/en/vo-pass-pro.mp3" } }, "activateTestPass", ["s-pays", "s-payer", "s-active-express", "s-active-pro"], ["Le choix de Pass reste une simulation locale ; il ne démarre jamais un checkout réel."]),
    screen("s-payer", ["A-PASS:payer"], ["assets/images/payer.webp", "assets/images/en/payer-en.webp"], ["live simulation UI"], ["#pay-now", "#pay-later"], {}, null, ["s-abo-choix", "s-active-express", "s-active-pro", "s-echec"], ["pay-now/pay-later restent les actions de la simulation et sont interceptées par le bridge Android."]),
    screen("s-active-express", ["A-PASS:active-express"], ["assets/images/active-express.webp", "assets/images/en/active-express-en.webp"], ["live test activation UI"], ["#active-mes-pubs"], {}, null, ["s-result-express"]),
    screen("s-active-pro", ["A-PASS:active-pro"], ["assets/images/active-pro.webp", "assets/images/en/active-pro-en.webp"], ["live test activation UI"], ["#active-mes-pubs-pro"], {}, null, ["s-result-pro"]),
    screen("s-echec", ["A-PASS:echec"], ["assets/images/echec.webp", "assets/images/en/echec-en.webp"], ["live retry UI"], ["#echec-retry", "#echec-video"], {}, null, ["s-abonnement", "s-result"], ["Échec non destructif : réponses, prises et session sont conservées."]),
    screen("s-result-express", ["A-PASS:result-express"], ["assets/images/result-express.webp", "assets/images/en/result-express-en.webp"], ["private native preview + live actions"], ["#resx-play", "#resx-whatsapp", "#resx-restart", "#vitrine-save-express"], {}, "openFinalPreview / requestVideoShare / requestVideoSave", ["s-fin-abo", "s-formats-commerce", "s-formats-resto", "s-formats-beaute"]),
    screen("s-result-pro", ["A-PASS:result-pro"], ["assets/images/result-pro.webp", "assets/images/en/result-pro-en.webp"], ["private native preview + live actions"], ["#resx-play-pro", "#resx-whatsapp-pro", "#resx-restart-pro", "#vitrine-save-pro"], {}, "openFinalPreview / requestVideoShare / requestVideoSave", ["s-fin-abo", "s-formats-commerce", "s-formats-resto", "s-formats-beaute"]),
    screen("s-fin-abo", ["A-PASS:fin-abo"], ["assets/images/fin-abo.webp", "assets/images/en/fin-abo-en.webp"], ["live private-output actions"], ["#finabo-whatsapp", "#finabo-abo", "#finabo-save", "#finabo-restart"], {}, "requestVideoShare / requestVideoSave", ["s-abonnement", "s-formats-commerce", "s-formats-resto", "s-formats-beaute"]),
    screen("s-no-network", ["A-PASS:no-network"], ["assets/images/no-network.webp", "assets/images/en/no-network-en.webp"], ["live network-error UI"], ["#nn-retry"], {}, "getValidatedNetwork", ["s-result", "s-abonnement"]),
  ];

  // The route order is owned by the existing flow. The fallback is only for
  // static inspection contexts that do not execute index.html first.
  const officialOrder = Array.isArray(window.__vitrineOfficial?.order)
    ? [...window.__vitrineOfficial.order]
    : rawScreens.map((entry) => entry.id);
  const rawById = Object.fromEntries(rawScreens.map((entry) => [entry.id, entry]));
  const duplicateIds = rawScreens.map((entry) => entry.id).filter((id, index, list) => list.indexOf(id) !== index);
  const missingDescriptors = officialOrder.filter((id) => !rawById[id]);
  const extraDescriptors = rawScreens.map((entry) => entry.id).filter((id) => !officialOrder.includes(id));

  const natural = {
    "s-splash": [928, 761],
    "s-lang": [928, 761],
    "s-intro": [831, 1891],
    "s-sector": [831, 1893],
    "s-presentation-commerce": [831, 1893],
    "s-formats-commerce": [841, 1870],
    "s-presentation-resto": [831, 1893],
    "s-formats-resto": [831, 1893],
    "s-specialty": [831, 1891],
    "s-presentation-beaute": [831, 1893],
    "s-formats-beaute": [830, 1894],
    "s-montre": [831, 1893],
    "s-film-intro": [831, 1893],
    "s-loading": [831, 1893],
    "s-result": [831, 1893],
    "s-abonnement": [831, 1893],
    "s-pays": [831, 1893],
    "s-abo-choix": [831, 1893],
    "s-payer": [831, 1893],
    "s-active-express": [831, 1893],
    "s-active-pro": [831, 1893],
    "s-echec": [831, 1893],
    "s-result-express": [831, 1893],
    "s-result-pro": [831, 1893],
    "s-fin-abo": [831, 1893],
    "s-no-network": [831, 1893],
  };
  const modes = {
    "s-splash": "B", "s-lang": "B", "s-intro": "C", "s-sector": "B",
    "s-presentation-commerce": "C", "s-formats-commerce": "B", "s-presentation-resto": "C", "s-formats-resto": "C",
    "s-specialty": "B", "s-presentation-beaute": "C", "s-formats-beaute": "B", "s-montre": "C",
    "s-questions": "B", "s-guide-intro": "B", "s-film-intro": "C", "s-capture": "B", "s-loading": "C",
    "s-result": "C", "s-abonnement": "B", "s-pays": "B", "s-abo-choix": "B", "s-payer": "B",
    "s-active-express": "B", "s-active-pro": "B", "s-echec": "B", "s-result-express": "B",
    "s-result-pro": "B", "s-fin-abo": "B", "s-no-network": "B",
  };
  const protectedZones = {
    "s-intro": ["official poster", "audio slot", "next slot"],
    "s-presentation-commerce": ["official poster", "audio slot", "next slot"],
    "s-presentation-resto": ["official poster", "audio slot", "next slot"],
    "s-presentation-beaute": ["selected specialty poster", "audio slot", "next slot"],
    "s-montre": ["single proportional poster", "audio slot", "next slot"],
    "s-film-intro": ["official pre-camera poster", "native start slot"],
    "s-result": ["native preview slot", "credit digit", "save/share actions"],
  };
  const naturalVariants = {
    "s-presentation-beaute": Object.freeze({
      coiffeur: Object.freeze({ width: 768, height: 1376, ratio: 768 / 1376, asset: "assets/images/presentation-references/coiffeur-fr.webp" }),
      coiffeuse: Object.freeze({ width: 1408, height: 3040, ratio: 1408 / 3040, asset: "assets/images/presentation-references/coiffeuse-fr.webp" }),
      estheticienne: Object.freeze({ width: 1408, height: 3040, ratio: 1408 / 3040, asset: "assets/images/presentation-references/estheticienne-fr.webp" }),
    }),
  };
  const selections = {
    "s-presentation-beaute": ["state.specialty"],
    "s-formats-beaute": ["state.specialty", "state.format"],
    "s-montre": ["state.sector", "state.specialty", "state.format", "state.lang"],
    "s-questions": ["state.sector", "state.format"],
    "s-capture": ["state.specialty", "state.format", "state.lang", "flow.scene"],
    "s-result": ["state.abonne", "state.dejaAbonne", "credits"],
    "s-pays": ["state.country"],
    "s-abo-choix": ["state.country", "state.pass"],
    "s-result-express": ["state.abonne"],
    "s-result-pro": ["state.abonne"],
  };
  const proof = {
    "s-splash": "source-inspection",
    "s-lang": "browser-visual + source-inspection",
    "s-intro": "browser-visual + audio-contract",
    "s-sector": "browser-visual",
    "s-presentation-commerce": "browser-visual + audio-contract",
    "s-formats-commerce": "browser-visual + native-contract",
    "s-presentation-resto": "browser-visual + audio-contract",
    "s-formats-resto": "browser-visual + native-contract",
    "s-specialty": "browser-visual + native-contract",
    "s-presentation-beaute": "browser-visual + voice-inventory",
    "s-formats-beaute": "browser-visual + voice-inventory",
    "s-montre": "browser-visual 320/360/430 + audio-contract",
    "s-questions": "browser-visual + keyboard-contract",
    "s-guide-intro": "browser-visual",
    "s-film-intro": "browser-visual + native-contract",
    "s-capture": "native-contract + browser-no-mock-recording",
    "s-loading": "native-contract; no APK in this phase",
    "s-result": "browser-visual + native-output-contract",
  };

  const screens = Object.freeze(officialOrder.map((id, orderIndex) => {
    const entry = rawById[id] || screen(id, [], [], [], [], {}, null, [], ["missing registry descriptor"]);
    const [naturalWidth, naturalHeight] = natural[id] || [null, null];
    const assetFr = entry.sourceAssets.filter((asset) => !asset.includes("/en/") && !asset.startsWith("assets/video"));
    const assetEn = entry.sourceAssets.filter((asset) => asset.includes("/en/"));
    return Object.freeze({
      ...entry,
      orderIndex,
      mode: modes[id] || "B",
      entryRoute: orderIndex === 0 ? "boot" : officialOrder[orderIndex - 1],
      assetFr: Object.freeze(assetFr),
      assetEn: Object.freeze(assetEn),
      naturalWidth,
      naturalHeight,
      ratio: naturalWidth && naturalHeight ? naturalWidth / naturalHeight : null,
      naturalVariants: naturalVariants[id] || Object.freeze({}),
      protectedZones: Object.freeze(protectedZones[id] || []),
      voiceState: Object.freeze(entry.voices && Object.keys(entry.voices).length ? { state: "declared", fallback: entry.divergences.some((item) => /fallback|manquante/i.test(item)) } : { state: "none", fallback: false }),
      selectionDependencies: Object.freeze(selections[id] || []),
      currentState: "wired",
      proofLevel: proof[id] || "source-inspection + native-contract",
    });
  }));
  const order = Object.freeze(screens.map((entry) => entry.id));
  const byId = Object.freeze(Object.fromEntries(screens.map((entry) => [entry.id, entry])));

  function validateDocument(root) {
    const scope = root || document;
    const missing = order.filter((id) => !scope.getElementById(id));
    const duplicates = order.filter((id) => scope.querySelectorAll(`#${id}`).length !== 1);
    return Object.freeze({ ok: missing.length === 0 && duplicates.length === 0, missing, duplicates });
  }

  function validateRuntime(root) {
    const scope = root || document;
    const documentResult = validateDocument(scope);
    const failures = [];
    order.forEach((id) => {
      const entry = byId[id];
      const node = scope.getElementById(id);
      if (!node) return;
      entry.liveControls.forEach((selector) => {
        if ((selector.startsWith("#") || selector.startsWith("[")) && !node.querySelector(selector)) failures.push(`${id}: missing ${selector}`);
      });
    });
    return Object.freeze({ ...documentResult, ok: documentResult.ok && failures.length === 0, failures });
  }

  window.__vitrineV10Registry = Object.freeze({
    version: "v10-responsive-integration-1",
    order,
    screens,
    byId,
    sourceOrder: Object.freeze([...officialOrder]),
    consistency: Object.freeze({ duplicateIds: Object.freeze(duplicateIds), missingDescriptors: Object.freeze(missingDescriptors), extraDescriptors: Object.freeze(extraDescriptors) }),
    get: (id) => byId[id] || null,
    validateDocument,
    validateRuntime,
  });
})();
