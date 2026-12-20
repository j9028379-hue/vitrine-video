/*
 * Android adapter for the official v10 mockup. The mockup remains the UI source;
 * CameraX, session validation, rendering, private files, connectivity and output
 * actions stay native. No payment or server behavior is provided here.
 */
(function () {
  "use strict";

  const ui = window.__vitrineOfficial;
  const bridge = window.VitrineAndroid;
  if (!ui || !bridge) return;
  const { state, flow, goTo, renderFlow, scene } = ui;
  const bridgeQuery = (selector, root = document) => root.querySelector(selector);
  const bridgeQueryAll = (selector, root = document) => Array.from(root.querySelectorAll(selector));
  const has = (name) => typeof bridge[name] === "function";
  let lastSavedJson = "";
  let screenObserver = null;
  let captureObserver = null;
  let lastNotifiedLanguage = null;
  // No WebView-originated checkpoint write is valid until native has read and
  // applied the prior checkpoint. Startup MutationObserver/input callbacks can
  // otherwise race the native restore callback and replace the saved route.
  let nativeRestoreComplete = false;

  const packageIdForSelection = () => {
    const format = state.format;
    const sector = state.sector;
    if (sector === "commerce") return `COMMERCE-${format.toUpperCase()}`;
    if (sector === "resto") return ({ r1: "RESTAURATION-T1", r2: "RESTAURATION-T2", r3: "RESTAURATION-T3", r4: "RESTAURATION-T5" })[format] || "";
    if (sector === "beaute") {
      const specialty = String(state.specialty || "coiffeur").toUpperCase();
      const tier = ({ b1: "T1", b2: "T2", b4: "T4" })[format];
      return tier ? `BEAUTE-${specialty}-${tier}` : "";
    }
    return "";
  };

  function collectResponses() {
    const val = (id) => bridgeQuery("#" + id)?.value?.trim?.() || "";
    switch (state.format) {
      case "b1": return { salon: val("q-nom"), service: val("q-produit"), ville: val("q-quartier"), contact: val("q-whatsapp"), prix: val("q-prix") };
      case "b2":
      case "b4": return { salon: val("q-nom"), ville: val("q-quartier"), contact: val("q-whatsapp"), prix: val("q-prix") };
      case "t4": return { commerce: val("q-nom"), produit: val("q-produit"), habituel: val("q-prix"), promo: val("q-promo"), fin: val("q-fin"), localisation: val("q-quartier"), whatsapp: val("q-whatsapp") };
      case "r1": return { nom: val("q-nom"), produit: val("q-produit"), prix: val("q-prix"), whatsapp: val("q-whatsapp"), quartier: val("q-quartier"), accroche: val("q-accroche") };
      case "r4": return { nom: val("q-nom"), offre: val("q-produit"), contenu: val("q-accroche"), prix: val("q-prix"), whatsapp: val("q-whatsapp"), quartier: val("q-quartier") };
      case "r2":
      case "r3": return { nom: val("q-nom"), produit: val("q-produit"), prix: val("q-prix"), accroche: val("q-accroche"), quartier: val("q-quartier"), whatsapp: val("q-whatsapp") };
      default: return { nom: val("q-nom"), produit: val("q-produit"), prix: val("q-prix"), demonstration: val("q-accroche"), quartier: val("q-quartier"), whatsapp: val("q-whatsapp") };
    }
  }

  function cacheQuestionAnswers() {
    state.answers = {};
    bridgeQueryAll("#s-questions input").forEach((input) => {
      const field = input.closest(".field");
      if (field && !field.hidden) state.answers[input.id] = input.value.trim();
    });
  }

  let restoringUiState = false;
  function currentUiCheckpoint() {
    const inputs = {};
    bridgeQueryAll("#s-questions input").forEach((input) => { inputs[input.id] = input.value; });
    return {
      screenId: activeScreenId(),
      lang: state.lang,
      sector: state.sector,
      specialty: state.specialty,
      format: state.format,
      templateId: packageIdForSelection(),
      country: state.country,
      pass: state.pass,
      abonne: state.abonne,
      dejaAbonne: !!state.dejaAbonne,
      sceneIndex: flow.scene,
      inputs,
    };
  }

  function persistUiCheckpoint() {
    if (!nativeRestoreComplete || restoringUiState || !has("saveUiCheckpoint")) return;
    bridge.saveUiCheckpoint(JSON.stringify(currentUiCheckpoint()));
  }

  function persistResponses() {
    if (!nativeRestoreComplete) return;
    if (has("saveResponses")) {
      cacheQuestionAnswers();
      const json = JSON.stringify(collectResponses());
      if (json !== lastSavedJson) {
        lastSavedJson = json;
        bridge.saveResponses(json);
      }
    }
    persistUiCheckpoint();
  }

  function setVisibleTestBadge(message) {
    let badge = bridgeQuery("#vitrine-test-mode-badge");
    if (!badge) {
      badge = document.createElement("div");
      badge.id = "vitrine-test-mode-badge";
      badge.setAttribute("role", "status");
      badge.style.cssText = "position:static;z-index:4;display:block;width:fit-content;max-width:100%;margin:0 auto 12px;padding:5px 9px;border-radius:8px;background:#4a1700;color:#fff;font:700 10px/1.25 Arial,sans-serif;box-shadow:0 1px 5px #0004;pointer-events:none";
      document.body.appendChild(badge);
    }
    badge.textContent = message || (state.lang === "en"
      ? "TEST SIMULATION · NO PAYMENT · NO COMMERCIAL RIGHTS"
      : "SIMULATION DE TEST · AUCUN PAIEMENT · AUCUN DROIT COMMERCIAL");
    placeTestBadge();
  }

  // Keep the mandatory test-only indicator in document flow on the screens
  // where Passes/credits are discussed; never cover the user's back button,
  // language choices, camera guide, or primary actions with a fixed overlay.
  const testEntitlementScreens = new Set(["s-abonnement", "s-pays", "s-abo-choix", "s-payer", "s-active-express", "s-active-pro", "s-echec", "s-fin-abo", "s-result", "s-result-express", "s-result-pro"]);
  function placeTestBadge() {
    const badge = bridgeQuery("#vitrine-test-mode-badge");
    if (!badge) return;
    const screen = bridgeQuery("#" + activeScreenId());
    const details = bridgeQuery("#vitrine-test-entitlement-details");
    if (!screen || !testEntitlementScreens.has(screen.id)) {
      badge.hidden = true;
      if (details) details.hidden = true;
      return;
    }
    badge.hidden = false;
    const target = bridgeQuery(".adaptive-scroll, .scroll, .guide-readable-main", screen) || screen;
    if (badge.parentElement !== target) target.prepend(badge);
    if (details) {
      details.hidden = false;
      details.style.cssText = "position:static;z-index:4;display:block;width:fit-content;max-width:100%;margin:0 auto 12px;padding:5px 9px;border-radius:8px;background:#fff;color:#4a1700;font:700 10px/1.25 Arial,sans-serif;box-shadow:0 1px 5px #0004;pointer-events:none";
      if (details.parentElement !== target || badge.nextElementSibling !== details) badge.after(details);
    }
  }

  function updateEntitlementUi(raw) {
    let data = raw;
    if (typeof raw === "string") {
      try { data = JSON.parse(raw); } catch (_) { return; }
    }
    if (!data || typeof data !== "object") return;
    const remaining = Number(data.creditsRemaining);
    if (Number.isFinite(remaining)) {
      if (window.__vitrineCredits && typeof window.__vitrineCredits.set === "function") window.__vitrineCredits.set(remaining);
      else {
        const digit = bridgeQuery("#credit-digit-t");
        if (digit) digit.textContent = String(remaining);
      }
    }
    if (data.pass === "express" || data.pass === "pro") {
      state.pass = data.pass; state.abonne = data.pass; state.dejaAbonne = true;
    } else if (data.expiredPass === "express" || data.expiredPass === "pro") {
      const wasActive = state.abonne === "express" || state.abonne === "pro";
      state.pass = data.expiredPass; state.abonne = null; state.dejaAbonne = true;
      if (wasActive && ["s-active-express", "s-active-pro", "s-result-express", "s-result-pro"].includes(activeScreenId())) goTo("s-fin-abo", false);
    }
    const active = data.pass === "express" || data.pass === "pro";
    const label = state.lang === "en"
      ? `TEST ONLY · ${active ? (data.pass === "express" ? "EXPRESS PASS" : "PRO PASS") : `${data.creditsRemaining ?? 3} gift credits`} · accelerated clock`
      : `TEST UNIQUEMENT · ${active ? (data.pass === "express" ? "PASS EXPRESS" : "PASS PRO") : `${data.creditsRemaining ?? 3} crédits cadeaux`} · horloge accélérée`;
    const candidateReset = has("isCandidateTestBuild") && bridge.isCandidateTestBuild();
    const resetHint = candidateReset
      ? (state.lang === "en" ? " · Hold 1.2 seconds to reset test credits" : " · Maintenir 1,2 s pour réinitialiser les crédits test")
      : "";
    setVisibleTestBadge(label + " · NO REAL PAYMENT / AUCUN PAIEMENT RÉEL" + resetHint);
    placeTestBadge();
    const badge = bridgeQuery("#vitrine-test-mode-badge");
    if (candidateReset && badge && badge.dataset.resetBound !== "1") {
      badge.dataset.resetBound = "1";
      badge.style.pointerEvents = "auto";
      badge.style.touchAction = "manipulation";
      badge.tabIndex = 0;
      badge.setAttribute("role", "button");
      let holdTimer = 0;
      const reset = () => {
        window.clearTimeout(holdTimer);
        holdTimer = 0;
        if (has("resetTestGiftCredits")) updateEntitlementUi(bridge.resetTestGiftCredits());
      };
      badge.addEventListener("pointerdown", () => {
        window.clearTimeout(holdTimer);
        holdTimer = window.setTimeout(reset, 1200);
      });
      ["pointerup", "pointercancel", "pointerleave"].forEach((eventName) =>
        badge.addEventListener(eventName, () => { window.clearTimeout(holdTimer); holdTimer = 0; }));
      badge.addEventListener("keydown", (event) => {
        if ((event.key === "Enter" || event.key === " ") && has("resetTestGiftCredits")) {
          event.preventDefault(); updateEntitlementUi(bridge.resetTestGiftCredits());
        }
      });
    }
    let details = bridgeQuery("#vitrine-test-entitlement-details");
    if (!details) {
      details = document.createElement("div");
      details.id = "vitrine-test-entitlement-details";
      details.style.cssText = "position:fixed;z-index:99998;left:8px;top:40px;max-width:calc(100% - 16px);padding:3px 7px;border-radius:6px;background:#fff;color:#4a1700;font:700 10px/1.2 Arial,sans-serif;box-shadow:0 1px 4px #0005;pointer-events:none";
      document.body.appendChild(details);
    }
    details.textContent = state.lang === "en"
      ? (data.pass === "express" ? `TEST PASS · ${data.expressOperationsRemaining ?? 6}/6 operations · 24 simulated hours · 1 real minute = 1 simulated hour`
        : data.pass === "pro" ? "TEST PASS · unlimited operations · 30 simulated days · 1 real minute = 1 simulated hour" : "TEST GIFT CREDITS · offline creation/render/preview stay free")
      : (data.pass === "express" ? `PASS TEST · ${data.expressOperationsRemaining ?? 6}/6 opérations · 24 h simulées · 1 min réelle = 1 h simulée`
        : data.pass === "pro" ? "PASS TEST · opérations illimitées · 30 jours simulés · 1 min réelle = 1 h simulée" : "CRÉDITS TEST · création/montage/aperçu hors ligne restent gratuits");
  }

  function activeScreenId() {
    return bridgeQuery(".screen.is-active")?.id || "s-splash";
  }
  let lastNotifiedScreen = activeScreenId();

  function notifyNativeScreen() {
    const currentScreen = activeScreenId();
    const screenChanged = currentScreen !== lastNotifiedScreen;
    if (screenChanged) {
      if (typeof window.__vitrineStopSpokenAudio === "function") window.__vitrineStopSpokenAudio();
      lastNotifiedScreen = currentScreen;
    }
    placeTestBadge();
    if (screenChanged && has("onScreenChanged")) bridge.onScreenChanged(currentScreen);
    const language = state.lang === "en" ? "en" : "fr";
    if (language !== lastNotifiedLanguage && has("setLanguage")) {
      lastNotifiedLanguage = language;
      bridge.setLanguage(language);
    }
    addPassResultSaveButtons();
    if (activeScreenId() === "s-capture") {
      window.setTimeout(syncCaptureScene, 0);
    }
    if (has("getTestEntitlementJson")) updateEntitlementUi(bridge.getTestEntitlementJson());
    persistUiCheckpoint();
  }

  function mapPackageToUi(templateId) {
    const id = String(templateId || "").toUpperCase();
    if (id.startsWith("COMMERCE-T")) return { sector: "commerce", format: "t" + id.slice(-1) };
    if (id.startsWith("RESTAURATION-T")) {
      const suffix = id.slice("RESTAURATION-T".length);
      return { sector: "resto", format: ({ "1": "r1", "2": "r2", "3": "r3", "5": "r4" })[suffix] || "r1" };
    }
    const m = /^BEAUTE-(COIFFEUR|COIFFEUSE|ESTHETICIENNE)-T([124])$/.exec(id);
    if (m) return { sector: "beaute", specialty: m[1].toLowerCase(), format: `b${m[2]}` };
    if (id === "BEAUTE-T1-ADAPTE") return { sector: "beaute", specialty: "coiffeur", format: "b1" };
    return null;
  }

  function setUiTemplate(templateId) {
    const mapped = mapPackageToUi(templateId);
    if (!mapped) return false;
    state.sector = mapped.sector;
    if (mapped.specialty) state.specialty = mapped.specialty;
    state.format = mapped.format;
    flow.template = mapped.format;
    flow.scene = 0;
    if (ui.applyQuestionTemplate) ui.applyQuestionTemplate();
    return true;
  }

  function restoreResponses(raw) {
    let resp = raw;
    if (typeof raw === "string") {
      try { resp = JSON.parse(raw); } catch (_) { return; }
    }
    if (!resp || typeof resp !== "object") return;
    const mapping = {
      "q-nom": resp.salon || resp.nom || resp.commerce || "",
      "q-produit": resp.service || resp.produit || resp.offre || resp.demonstration || "",
      "q-prix": resp.prix || resp.habituel || "",
      "q-accroche": resp.accroche || resp.contenu || resp.demonstration || "",
      "q-promo": resp.promo || "",
      "q-fin": resp.fin || "",
      "q-quartier": resp.ville || resp.quartier || resp.localisation || "",
      "q-whatsapp": resp.contact || resp.whatsapp || ""
    };
    Object.entries(mapping).forEach(([id, value]) => { const input = bridgeQuery("#" + id); if (input) input.value = String(value || ""); });
    cacheQuestionAnswers();
    lastSavedJson = JSON.stringify(collectResponses());
  }

  function restoreSessionUi(raw) {
    const saved = typeof raw === "string" ? JSON.parse(raw) : raw;
    if (!saved || typeof saved !== "object" || Array.isArray(saved)) throw new Error("Native UI restore payload is not an object");
    let uiState = null;
    if (typeof saved.uiStateJson === "string" && saved.uiStateJson.length) uiState = JSON.parse(saved.uiStateJson);
    else uiState = saved.uiStateJson || null;
    if (uiState !== null && (typeof uiState !== "object" || Array.isArray(uiState))) throw new Error("Saved V10 UI state is not an object");
    restoringUiState = true;
    try {
      const selectedTemplate = uiState?.templateId || saved.templateId;
      if (selectedTemplate && !setUiTemplate(selectedTemplate) &&
          !(saved.restoreLatestResult && selectedTemplate === "LEGACY-UNKNOWN")) {
        throw new Error(`Unsupported saved template: ${selectedTemplate}`);
      }
      if (uiState) {
        if (uiState.lang === "en" || uiState.lang === "fr") state.lang = uiState.lang;
        if (["commerce", "resto", "beaute"].includes(uiState.sector)) state.sector = uiState.sector;
        if (["coiffeur", "coiffeuse", "estheticienne"].includes(uiState.specialty)) state.specialty = uiState.specialty;
        if (/^(?:b[124]|t[1-4]|r[1-4])$/.test(String(uiState.format || ""))) state.format = uiState.format;
        state.country = uiState.country || null;
        state.pass = uiState.pass || null;
        state.abonne = uiState.abonne || null;
        state.dejaAbonne = !!uiState.dejaAbonne;
        flow.scene = Math.max(0, Math.min(3, Number(uiState.sceneIndex) || Number(saved.sceneIndex) || 0));
        flow.template = state.format;
        if (typeof ui.applyLanguage === "function") ui.applyLanguage();
        if (typeof ui.applyQuestionTemplate === "function") ui.applyQuestionTemplate();
        if (uiState.inputs && typeof uiState.inputs === "object") {
          Object.entries(uiState.inputs).forEach(([id, value]) => {
            const input = bridgeQuery("#" + CSS.escape(id));
            if (input && input.closest("#s-questions")) input.value = String(value ?? "");
          });
          cacheQuestionAnswers();
        }
      }
      restoreResponses(saved.responses || {});
      if (uiState?.inputs && typeof uiState.inputs === "object") {
        Object.entries(uiState.inputs).forEach(([id, value]) => {
          const input = bridgeQuery("#" + CSS.escape(id));
          if (input && input.closest("#s-questions")) input.value = String(value ?? "");
        });
        cacheQuestionAnswers();
      }
      const id = String(saved.restoreLatestResult
        ? (saved.screenId || uiState?.screenId || "s-result")
        : (saved.screenId || uiState?.screenId || "s-intro"));
      if (!/^s-[a-z0-9-]{1,56}$/.test(id)) throw new Error(`Invalid saved V10 screen id: ${id}`);
      const known = bridgeQuery("#" + CSS.escape(id));
      if (id === "s-payer") {
        // Old checkpoints and the mockup's fake checkout must never expose a payment screen.
        goTo("s-abo-choix", false);
      } else if (id === "s-capture") {
        flow.scene = Math.max(0, Math.min(3, Number(saved.sceneIndex) || flow.scene || 0));
        flow.stage = "guide";
        goTo("s-capture", false);
        renderFlow();
        syncCaptureScene();
        if (saved.allScenesValidated) addLaunchMontageButton();
      } else if (known) {
        goTo(id, false);
      } else if (saved.restoreLatestResult) {
        window.VitrineNativeCallback.showFinalResult();
      } else {
        throw new Error(`Saved V10 screen is missing from the document: ${id}`);
      }
      notifyNativeScreen();
      return JSON.stringify(currentUiCheckpoint());
    } finally {
      restoringUiState = false;
    }
  }

  function syncCaptureScene() {
    if (activeScreenId() !== "s-capture") return;
    if (has("recordUiScene")) bridge.recordUiScene(flow.scene);
    const root = bridgeQuery("#capture-root");
    if (!root) return;
    if (captureObserver) captureObserver.disconnect();
    captureObserver = new MutationObserver(() => {
      if (has("recordUiScene")) bridge.recordUiScene(flow.scene);
      updateCaptureActions();
    });
    captureObserver.observe(root, { childList: true, subtree: true, attributes: true, attributeFilter: ["class"] });
    updateCaptureActions();
  }

  function addLaunchMontageButton() {
    if (!has("isAllScenesValidated") || !bridge.isAllScenesValidated()) return;
    const footer = bridgeQuery("#capture-root .guide-readable-footer");
    if (!footer || bridgeQuery("#vitrine-launch-real-montage")) return;
    const button = document.createElement("button");
    button.id = "vitrine-launch-real-montage";
    button.type = "button";
    button.textContent = state.lang === "en" ? "START THE REAL VIDEO EDIT →" : "LANCER LE VRAI MONTAGE VIDÉO →";
    button.style.cssText = "display:block;width:100%;margin-top:10px;padding:14px;border:0;border-radius:14px;background:#14265D;color:white;font-weight:800";
    button.addEventListener("click", (event) => { event.preventDefault(); event.stopPropagation(); if (has("launchMontage")) bridge.launchMontage(); });
    footer.appendChild(button);
  }

  function addPassResultSaveButtons() {
    [["s-result-express", "vitrine-save-express"], ["s-result-pro", "vitrine-save-pro"]].forEach(([screenId, id]) => {
      const screen = bridgeQuery("#" + screenId);
      if (!screen) return;
      let button = bridgeQuery("#" + id);
      if (!button) {
        button = document.createElement("button");
        button.id = id;
        button.type = "button";
        button.className = "res-hot";
        button.style.cssText = "left:3%;top:78.5%;width:94%;height:5.5%;border-radius:12px;background:#fff;color:#0a1550;font:800 13px Arial,sans-serif;border:1px solid #0a1550";
        screen.appendChild(button);
      }
      button.textContent = state.lang === "en" ? "Save to my phone" : "Enregistrer dans mon téléphone";
      button.setAttribute("aria-label", button.textContent);
    });
  }

  function updateCaptureActions() {
    const footer = bridgeQuery("#capture-root .guide-readable-footer");
    if (!footer || !has("hasValidatedScene")) return;
    const saved = bridge.hasValidatedScene(flow.scene);
    let review = bridgeQuery("#vitrine-review-approved-scene");
    if (saved && !review) {
      review = document.createElement("button");
      review.id = "vitrine-review-approved-scene";
      review.type = "button";
      review.textContent = state.lang === "en" ? "REVIEW / REPLACE THIS APPROVED SCENE" : "REVOIR / REMPLACER CETTE SCÈNE VALIDÉE";
      review.style.cssText = "display:block;width:100%;margin-top:8px;padding:12px;border:1px solid #14265D;border-radius:12px;background:white;color:#14265D;font-weight:700";
      review.addEventListener("click", (event) => { event.preventDefault(); event.stopPropagation(); if (has("openSceneReview")) bridge.openSceneReview(flow.scene); });
      footer.prepend(review);
    } else if (!saved && review) review.remove();
    if (bridge.isAllScenesValidated()) addLaunchMontageButton();
  }

  function showNetworkScreen(returnTo) {
    // Let native entitlement checks run first so an exhausted-credit message is
    // never hidden by the FINAL_PLAYER overlay or replaced by an offline screen.
    // MainActivity reports offline after reserving (and releasing) without debit.
    state.outputReturnScreen = returnTo || activeScreenId();
    return true;
  }

  function retryNetwork() {
    const online = has("getValidatedNetwork") && bridge.getValidatedNetwork();
    if (online) goTo(state.outputReturnScreen || "s-result", false);
  }

  function showOutputStatus(message) {
    let box = bridgeQuery("#vitrine-output-status");
    if (!box) {
      box = document.createElement("div");
      box.id = "vitrine-output-status";
      box.setAttribute("role", "status");
      box.style.cssText = "position:fixed;z-index:99997;left:8px;right:8px;bottom:12px;padding:10px 12px;border-radius:10px;background:#14265D;color:#fff;font:700 13px/1.35 Arial,sans-serif;box-shadow:0 2px 9px #0007;text-align:center";
      document.body.appendChild(box);
    }
    box.textContent = message;
    box.hidden = false;
    clearTimeout(box._hideTimer);
    box._hideTimer = setTimeout(() => { box.hidden = true; }, 5500);
  }

  function onOutputResult(raw) {
    let result = raw;
    if (typeof raw === "string") {
      try { result = JSON.parse(raw); } catch (_) { result = { status: raw }; }
    }
    if (!result) return;
    if (result.entitlement) updateEntitlementUi(result.entitlement);
    if (result.status === "offline") {
      state.outputReturnScreen = result.returnScreen || state.outputReturnScreen || "s-result";
      goTo("s-no-network", false);
    } else if (result.status === "no_credit") {
      goTo("s-abonnement", false);
    } else if (result.status === "share_opening") {
      showOutputStatus(state.lang === "en" ? "Share sheet opened. Delivery is not confirmed." : "Fenêtre de partage ouverte. La livraison n’est pas confirmée.");
    } else if (result.status === "saved") {
      showOutputStatus(state.lang === "en" ? "Saved to Gallery. Your private app copy is kept." : "Enregistrée dans la galerie. La copie privée de l’application est conservée.");
    } else if (result.status === "share_selected") {
      const app = result.appLabel || (state.lang === "en" ? "the selected app" : "l’application choisie");
      showOutputStatus(state.lang === "en"
        ? `Selected app: ${app}. Delivery is not confirmed.`
        : `Application sélectionnée : ${app}. La livraison n’est pas confirmée.`);
    } else if (result.status === "share_unknown") {
      showOutputStatus(state.lang === "en" ? "Share outcome unknown (canceled or not reported); no delivery is claimed and no credit was used." : "Résultat du partage inconnu (annulation ou retour non signalé) ; aucune livraison n’est affirmée et aucun crédit n’a été débité.");
    } else if (result.status === "failed") {
      showOutputStatus(state.lang === "en" ? "The operation failed. No credit was used." : "L’opération a échoué. Aucun crédit n’a été utilisé.");
    }
  }

  window.VitrineNativeCallback = {
    restoreResponses,
    restoreSessionUi,
    getUiCheckpointJson: function () { return JSON.stringify(currentUiCheckpoint()); },
    markNativeRestoreComplete: function () {
      nativeRestoreComplete = true;
      window.__vitrineNativeRestoreComplete = true;
    },
    applySystemInsets: function (top, right, bottom, left, keyboard) {
      const safe = [top, right, bottom, left, keyboard].map((value) => {
        const number = Number(value);
        return Number.isFinite(number) ? Math.max(0, number) : 0;
      });
      window.__vitrineAndroidInsets = { top: safe[0], right: safe[1], bottom: safe[2], left: safe[3], keyboard: safe[4] };
      if (typeof window.__vitrineFitDevice === "function") window.__vitrineFitDevice();
    },
    onGuideAudioState: function () {},
    onTemplateSelectionCommitted: function () {
      const id = packageIdForSelection();
      if (id && has("onTemplateSelected")) bridge.onTemplateSelected(id);
    },
    onOutputResult,
    onEntitlementChanged: updateEntitlementUi,
    showCaptureUnavailable: function () {
      if (typeof window.__vitrineOfficial.showCaptureUnavailable === "function") {
        window.__vitrineOfficial.showCaptureUnavailable();
      }
    },
    showFinalResult: function () {
      const target = state.abonne === "express" ? "s-result-express" : state.abonne === "pro" ? "s-result-pro" : state.dejaAbonne ? "s-fin-abo" : "s-result";
      goTo(target, false); notifyNativeScreen();
    },
    goToSceneGuide: function (sceneIndex) {
      flow.scene = Math.max(0, Math.min(3, Number(sceneIndex) || 0));
      flow.stage = "guide";
      goTo("s-capture", false);
      renderFlow();
      syncCaptureScene();
    },
    setBeautyCaptureComplete: function () {
      goTo("s-result", false);
      updateEntitlementUi(has("getTestEntitlementJson") ? bridge.getTestEntitlementJson() : null);
    },
    resetSessionToBlank: function (screenId) {
      state.answers = {};
      state.country = null;
      state.pass = null;
      state.abonne = null;
      state.dejaAbonne = false;
      ["q-nom", "q-produit", "q-prix", "q-accroche", "q-promo", "q-fin", "q-quartier", "q-whatsapp"].forEach((id) => { const el = bridgeQuery("#" + id); if (el) el.value = ""; });
      flow.scene = 0; flow.stage = "guide";
      goTo(screenId || "s-intro", false);
    },
    handleAndroidBack: function () {
      const current = activeScreenId();
      if (current === "s-capture") {
        if (flow.scene > 0) {
          const previous = flow.scene - 1;
          if (has("hasValidatedScene") && bridge.hasValidatedScene(previous) && has("openSceneReview")) {
            bridge.openSceneReview(previous);
          } else {
            flow.scene = previous; flow.stage = "guide"; goTo("s-capture", true); renderFlow();
          }
        } else goTo("s-guide-intro", true);
        return "HANDLED";
      }
      if (current === "s-film-intro") {
        flow.stage = "guide"; goTo("s-capture", true); renderFlow(); return "HANDLED";
      }
      const formatScreen = state.sector === "beaute" ? "s-formats-beaute" : state.sector === "resto" ? "s-formats-resto" : "s-formats-commerce";
      const presentationScreen = state.sector === "beaute" ? "s-presentation-beaute" : state.sector === "resto" ? "s-presentation-resto" : "s-presentation-commerce";
      const backs = {
        "s-guide-intro": "s-questions", "s-questions": formatScreen,
        "s-formats-commerce": "s-presentation-commerce", "s-presentation-commerce": "s-sector",
        "s-montre": formatScreen,
        "s-formats-resto": "s-presentation-resto", "s-presentation-resto": "s-sector",
        "s-formats-beaute": "s-presentation-beaute", "s-presentation-beaute": "s-specialty",
        "s-specialty": "s-sector", "s-sector": "s-intro", "s-intro": "s-lang",
        "s-abonnement": "s-result", "s-pays": "s-abonnement", "s-abo-choix": "s-pays",
        "s-active-express": "s-abo-choix", "s-active-pro": "s-abo-choix",
        "s-result-express": "s-result", "s-result-pro": "s-result", "s-no-network": state.outputReturnScreen || "s-result"
      };
      if (current === "s-questions") { goTo(formatScreen, true); return "HANDLED"; }
      if (current === "s-formats-commerce" || current === "s-formats-resto" || current === "s-formats-beaute") { goTo(presentationScreen, true); return "HANDLED"; }
      const target = backs[current];
      if (!target) return "EXIT_APP";
      goTo(target, true);
      return "HANDLED";
    }
  };

  // Screen changes are saved as the actual v10 screen ID, and the selected language
  // follows into CameraX and native review UI.
  if (typeof MutationObserver !== "undefined") {
    screenObserver = new MutationObserver(notifyNativeScreen);
    bridgeQueryAll(".screen").forEach((screen) => screenObserver.observe(screen, { attributes: true, attributeFilter: ["class"] }));
  }
  document.addEventListener("input", (event) => {
    if (event.target instanceof HTMLInputElement && event.target.closest("#s-questions")) persistResponses();
  });

  document.addEventListener("click", (event) => {
    const target = event.target.closest("button, [role=button], .format-card, .card");
    if (!target) return;

    const langCard = target.closest(".lang-card");
    if (langCard) setTimeout(() => {
      // The V17 language handler updates state first; notifyNativeScreen deduplicates
      // the native call and keeps a language tap to exactly one setLanguage().
      notifyNativeScreen();
    }, 0);

    if (target.id === "questions-next") setTimeout(persistResponses, 0);
    if (target.id === "nn-retry") {
      event.preventDefault(); event.stopImmediatePropagation(); retryNetwork(); return;
    }

    if (["result-play", "resx-play", "resx-play-pro"].includes(target.id)) {
      event.preventDefault(); event.stopImmediatePropagation();
      if (has("openFinalPreview")) bridge.openFinalPreview(); return;
    }
    if (["result-whatsapp", "resx-whatsapp", "resx-whatsapp-pro", "finabo-whatsapp"].includes(target.id)) {
      event.preventDefault(); event.stopImmediatePropagation();
      if (!showNetworkScreen(activeScreenId())) return;
      if (has("requestVideoShare")) bridge.requestVideoShare(); return;
    }
    if (["result-save", "finabo-save", "vitrine-save-express", "vitrine-save-pro"].includes(target.id)) {
      event.preventDefault(); event.stopImmediatePropagation();
      if (!showNetworkScreen(activeScreenId())) return;
      if (has("requestVideoSave")) bridge.requestVideoSave(); return;
    }
    if (["result-restart", "resx-restart", "resx-restart-pro", "finabo-restart"].includes(target.id)) {
      event.preventDefault(); event.stopImmediatePropagation();
      if (has("startNewSessionFromUi")) bridge.startNewSessionFromUi(); return;
    }
    if (["ac-choose-express", "ac-choose-pro"].includes(target.id)) {
      event.preventDefault(); event.stopImmediatePropagation();
      const plan = target.id.endsWith("express") ? "express" : "pro";
      state.pass = plan; state.abonne = plan; state.dejaAbonne = true;
      if (has("activateTestPass")) bridge.activateTestPass(plan);
      goTo(plan === "express" ? "s-active-express" : "s-active-pro", false);
      updateEntitlementUi(has("getTestEntitlementJson") ? bridge.getTestEntitlementJson() : null);
      return;
    }
    if (target.id === "pay-now" || target.id === "pay-later") {
      event.preventDefault(); event.stopImmediatePropagation();
      // The supplied payment screen is never allowed to act as real checkout.
      goTo("s-abo-choix", false);
      return;
    }
  }, true);

  document.addEventListener("input", (event) => {
    if (event.target.closest("#s-questions")) window.setTimeout(persistResponses, 180);
  }, true);
  document.addEventListener("change", (event) => {
    if (event.target.closest("#s-questions")) persistResponses();
  }, true);

  // Suppress the mockup's fake 5-second render. Only the validated native render
  // pipeline is permitted to create the result screen/video.
  const realLaunch = has("launchMontage") ? () => bridge.launchMontage() : null;
  const captureRoot = bridgeQuery("#capture-root");
  if (captureRoot) captureRoot.addEventListener("click", (event) => {
    const btn = event.target.closest("#flow-next");
    if (!btn) return;
    if (btn.id === "flow-next" && flow.scene >= 3) {
      event.preventDefault(); event.stopImmediatePropagation();
      if (has("launchMontage") && bridge.isAllScenesValidated()) realLaunch();
    }
  }, true);

  setVisibleTestBadge();
  notifyNativeScreen();
  window.setInterval(() => {
    if ((state.abonne === "express" || state.abonne === "pro") && has("getTestEntitlementJson")) {
      updateEntitlementUi(bridge.getTestEntitlementJson());
    }
  }, 10_000);
  if (has("onWebReady")) bridge.onWebReady();
})();
