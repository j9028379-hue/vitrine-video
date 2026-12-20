/*
 * Lot V17 phase-1 adapter for the real Android WebView route.
 *
 * The reviewed V17 sources are kept verbatim under ../v17/source and their CSS
 * is loaded only while one of the phase-1 screens is active. This adapter is
 * deliberately small: it keeps the V10 route IDs/state/bridge contracts and
 * translates the standalone V17 actions into the existing native route calls.
 * It does not replace camera, sessions, packages, Media3, rendering or the
 * protected screens after the Commerce model preview.
 */
(function () {
  "use strict";

  const ui = window.__vitrineOfficial;
  if (!ui) return;

  const state = ui.state;
  const phaseRoutes = Object.freeze({
    "s-lang": "etapes",
    "s-intro": "etapes",
    "s-sector": "parcours",
    "s-presentation-commerce": "presentation",
    "s-formats-commerce": "formats",
    "s-montre": "montre",
  });
  const cssFor = Object.freeze({
    etapes: "../v17/phase1/etapes.css",
    parcours: "../v17/phase1/parcours.css",
    presentation: "../v17/phase1/presentation.css",
    formats: "../v17/phase1/formats.css",
    montre: "../v17/phase1/style.css",
  });
  const asset = (name) => `../v17/assets/${name}`;
  const v10Audio = (name) => `assets/audio/${name}`;
  const q = (selector, root = document) => root.querySelector(selector);
  const qa = (selector, root = document) => Array.from(root.querySelectorAll(selector));
  const pick = (fr, en) => state.lang === "en" ? en : fr;
  const isPhaseRoute = (id) => Object.prototype.hasOwnProperty.call(phaseRoutes, id);
  const formatRouteForState = () => state.sector === "resto"
    ? "s-formats-resto"
    : state.sector === "beaute"
      ? "s-formats-beaute"
      : "s-formats-commerce";

  let styleLink = null;
  let renderedRoute = "";
  let renderedLanguage = "";
  let activeAudio = null;
  let observer = null;

  function stopAudio() {
    if (!activeAudio) return;
    try {
      activeAudio.pause();
      activeAudio.currentTime = 0;
    } catch (_) {
      // A WebView audio element can be torn down during a route transition.
    }
    activeAudio = null;
  }

  function useSourceCss(kind) {
    if (!kind) {
      styleLink?.remove();
      styleLink = null;
      return;
    }
    const href = cssFor[kind];
    if (!href) return;
    if (!styleLink) {
      styleLink = document.createElement("link");
      styleLink.id = "v17-phase1-source-css";
      styleLink.rel = "stylesheet";
      document.head.appendChild(styleLink);
    }
    if (styleLink.getAttribute("href") !== href) styleLink.href = href;
  }

  function shell(screen, classes) {
    const active = screen.classList.contains("is-active");
    screen.className = `screen v17-phase1 ${classes}${active ? " is-active" : ""}`;
    screen.removeAttribute("style");
    screen.replaceChildren();
    return screen;
  }

  function header(screen, backId, hideBack = false) {
    const element = document.createElement("header");
    element.className = "header";
    element.innerHTML = `<img class="brand" src="${asset("logo-vectoriel.svg")}" alt="Vitrine Vidéo">
      <button class="back" type="button" id="${backId}" aria-label="${pick("Retour", "Back")}"${hideBack ? " hidden" : ""}>
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M19 12H5m0 0 7-7m-7 7 7 7"/></svg>
      </button>`;
    screen.appendChild(element);
    return element;
  }

  function dispatch(target, name, detail) {
    if (!target) return true;
    return target.dispatchEvent(new CustomEvent(name, {
      bubbles: true,
      cancelable: true,
      detail,
    }));
  }

  function route(id, back = false) {
    ui.goTo(id, back);
    // go() changes classes synchronously. Rendering again here also covers a
    // route restored by a native callback before MutationObserver drains.
    window.setTimeout(() => renderActive(true), 0);
  }

  function audioCard({ buttonId, audioId, wrapperId, source, label }) {
    const wrapper = document.createElement("div");
    wrapper.className = "audio-card";
    if (wrapperId) wrapper.id = wrapperId;
    wrapper.innerHTML = `<button type="button" class="listen" id="${buttonId}" aria-label="${label}">
      <span class="listen-disc" aria-hidden="true"><svg class="fill" viewBox="0 0 24 24"><path d="M8 5.5v13l10-6.5z"/></svg></span>
      <span class="listen-label">${pick("Écouter l’audio", "Listen to the audio")}</span>
      <svg class="listen-wave" viewBox="0 0 32 24" aria-hidden="true"><path d="M3 10v4M8 7v10M13 3v18M18 6v12M23 9v6M28 11v2"/></svg>
    </button><audio id="${audioId}" controls preload="metadata" hidden></audio>
    <p class="audio-error" role="status" hidden></p>`;
    const button = q("button", wrapper);
    const audio = q("audio", wrapper);
    const error = q(".audio-error", wrapper);
    audio.src = source;
    button.dataset.audioState = "paused";
    button.dataset.audioSrc = audio.src;
    const sync = (next) => {
      button.dataset.audioState = next;
      button.dataset.audioSrc = audio.currentSrc || audio.src || source;
      button.setAttribute("aria-pressed", String(next === "playing"));
      if (next === "playing") button.setAttribute("aria-label", pick("Mettre en pause", "Pause"));
      else button.setAttribute("aria-label", label);
    };
    const showError = (message) => {
      audio.hidden = true;
      button.hidden = false;
      error.textContent = message;
      error.hidden = false;
      sync("paused");
    };
    button.addEventListener("click", () => {
      error.hidden = true;
      if (audio.paused) {
        if (audio.ended) audio.currentTime = 0;
        button.hidden = true;
        audio.hidden = false;
        activeAudio = audio;
        audio.play().then(() => sync("playing")).catch(() => showError(pick("Impossible de lire cet audio.", "Unable to play this audio.")));
      } else {
        audio.pause();
        sync("paused");
      }
    });
    audio.addEventListener("play", () => sync("playing"));
    audio.addEventListener("pause", () => { if (!audio.ended) sync("paused"); });
    audio.addEventListener("ended", () => {
      audio.hidden = true;
      button.hidden = false;
      sync("ended");
      if (activeAudio === audio) activeAudio = null;
    });
    audio.addEventListener("error", () => showError(pick("Impossible de lire cet audio.", "Unable to play this audio.")));
    return wrapper;
  }

  function renderLanguage(screen) {
    shell(screen, "v17-etapes");
    header(screen, "lang-back", true);
    const content = document.createElement("section");
    content.className = "content";
    content.innerHTML = `<div class="language-icon" aria-hidden="true">Aあ</div>
      <h1>${pick("Choisis ta langue", "Choose your language")}</h1>
      <p>${pick("Sélectionne la langue de l’application pour continuer.", "Select the application language to continue.")}</p>
      <div class="languages">
        <button class="language lang-card" type="button" data-lang="fr" aria-pressed="${state.lang === "fr"}"><span class="flag" aria-hidden="true"><svg viewBox="0 0 30 30"><rect width="30" height="30" fill="white"/><rect width="10" height="30" fill="#1a3192"/><rect x="20" width="10" height="30" fill="#e32938"/></svg></span><span>Français</span><span class="tick">${state.lang === "fr" ? "✓" : ""}</span></button>
        <button class="language lang-card" type="button" data-lang="en" aria-pressed="${state.lang === "en"}"><span class="flag" aria-hidden="true"><svg viewBox="0 0 30 30"><rect width="30" height="30" fill="#123274"/><path d="M0 0l30 30M30 0L0 30" stroke="white" stroke-width="7"/><path d="M0 0l30 30M30 0L0 30" stroke="#d42736" stroke-width="3"/><path d="M15 0v30M0 15h30" stroke="white" stroke-width="10"/><path d="M15 0v30M0 15h30" stroke="#d42736" stroke-width="5"/></svg></span><span>English</span><span class="tick">${state.lang === "en" ? "✓" : ""}</span></button>
      </div>
      <div class="actions"><button class="btn btn--primary" id="lang-next" type="button">${pick("Continuer →", "Continue →")}</button></div>`;
    screen.appendChild(content);
    qa(".lang-card", screen).forEach((button) => button.addEventListener("click", () => {
      const nextLanguage = button.dataset.lang === "en" ? "en" : "fr";
      if (!dispatch(screen, "vitrine:etapes-action", { screen: "langue", action: "language", selected: nextLanguage, language: nextLanguage })) return;
      state.lang = nextLanguage;
      document.documentElement.lang = state.lang;
      renderActive(true);
    }));
    q("#lang-next", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:etapes-action", { screen: "langue", action: "next", language: state.lang })) return;
      route("s-intro");
    });
  }

  function renderIntro(screen) {
    shell(screen, "v17-etapes");
    header(screen, "intro-back", false);
    const content = document.createElement("section");
    content.className = "content";
    content.innerHTML = `<div class="intro-art" aria-hidden="true"><div class="intro-portrait"><img src="${asset("portrait.webp")}" alt=""></div><div class="intro-examples"><img src="${asset("sectors/commerce.webp")}" alt=""><img src="${asset("sectors/coiffure.webp")}" alt=""><img src="${asset("sectors/resto.webp")}" alt=""></div><span class="intro-headphones"><svg viewBox="0 0 48 48"><path d="M9 26v-4C9 13.7 15.7 7 24 7s15 6.7 15 15v4M9 25h6v13H9a3 3 0 0 1-3-3v-7a3 3 0 0 1 3-3Zm30 0h-6v13h6a3 3 0 0 0 3-3v-7a3 3 0 0 0-3-3Z"/></svg></span></div>
      <span class="intro-chip"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/></svg>${pick("Environ 1 minute", "About 1 minute")}</span>
      <h1>${pick("Écoute d’abord", "Listen to the")} <span class="grad-text">${pick("la présentation", "presentation")}</span>${state.lang === "en" ? " first" : ""}</h1>
      <p>${pick("Découvre comment Vitrine Vidéo peut t’aider.", "Discover how Vitrine Vidéo can help you.")}</p>`;
    content.appendChild(audioCard({
      buttonId: "pres-toggle",
      audioId: "pres-track",
      wrapperId: "pres-audio-card",
      source: v10Audio(state.lang === "en" ? "en/vo-accueil-presentation.mp3" : "vo-accueil-presentation.mp3"),
      label: pick("Écouter l’audio de la présentation", "Listen to the presentation audio"),
    }));
    const actions = document.createElement("div");
    actions.className = "actions";
    actions.innerHTML = `<button class="btn btn--primary" id="intro-next" type="button" aria-label="${pick("Suivant", "Next")}">${pick("Suivant →", "Next →")}</button>`;
    content.appendChild(actions);
    screen.appendChild(content);
    q("#intro-back", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:etapes-action", { screen: "accueil", action: "back", language: state.lang })) return;
      route("s-lang", true);
    });
    q("#intro-next", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:etapes-action", { screen: "accueil", action: "next", language: state.lang })) return;
      route("s-sector");
    });
  }

  function renderSector(screen) {
    shell(screen, "v17-parcours page");
    const main = document.createElement("main");
    main.className = "page";
    main.innerHTML = `<header class="header"><img class="brand" src="${asset("logo-vectoriel.svg")}" alt="Vitrine Vidéo"><button class="back" type="button" id="sector-back" aria-label="${pick("Retour", "Back")}"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M19 12H5m0 0 7-7m-7 7 7 7"/></svg></button></header><section class="content"><div class="banner">${pick("Ton commerce", "Your business")}</div><h1>${pick("Fais une vidéo et attire", "Make a video and attract")} <span class="highlight">${pick("plus de clients !", "more customers!")}</span></h1><p class="lead">${pick("Choisis ton secteur. On te guide pas à pas pour faire ta vidéo.", "Choose your industry. We’ll guide you step by step to make your video.")}</p><div class="cards" id="sector-cards"></div></section>`;
    screen.appendChild(main);
    const items = [
      ["commerce", pick("Commerce général", "General retail"), pick("Vente de produits : sacs, vêtements, appareils…", "Selling products: bags, clothes, appliances…"), "sectors/commerce.webp"],
      ["beaute", pick("Coiffure & Beauté", "Hair & Beauty"), pick("Coiffure, tresses, soins de beauté…", "Hair, braids, beauty treatments…"), "sectors/coiffure.webp"],
      ["resto", pick("Restauration", "Restaurant"), pick("Restaurant, maquis, plats, menus, boissons…", "Restaurant, dishes, menus, drinks…"), "sectors/resto.webp"],
    ];
    const cards = q("#sector-cards", screen);
    items.forEach(([id, title, description, image]) => {
      const card = document.createElement("article");
      card.className = "card";
      card.dataset.sec = id;
      card.innerHTML = `<img src="${asset(image)}" alt=""><div class="info"><h2>${title}</h2><p>${description}</p><button type="button" class="choose" data-sec="${id}">${pick("Choisir ›", "Choose ›")}</button></div>`;
      const select = () => {
        if (!dispatch(card, "vitrine:parcours-action", { screen: "secteurs", action: "select", choice: id, language: state.lang })) return;
        state.sector = id;
        if (id === "commerce") route("s-presentation-commerce");
        else if (id === "resto") route("s-presentation-resto");
        else route("s-specialty");
      };
      card.addEventListener("click", (event) => {
        if (event.target.closest("button") || event.currentTarget === event.target) select();
      });
      q(".choose", card).addEventListener("click", (event) => { event.stopPropagation(); select(); });
      cards.appendChild(card);
    });
    q("#sector-back", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:parcours-action", { screen: "secteurs", action: "back", language: state.lang })) return;
      route("s-intro", true);
    });
  }

  function renderCommercePresentation(screen) {
    shell(screen, "v17-presentation vv-presentation");
    screen.setAttribute("aria-labelledby", "v17-commerce-title");
    screen.innerHTML = `<h1 class="sr-only" id="v17-commerce-title">${pick("Présentation Commerce général", "General retail presentation")}</h1><header class="vv-header"><img id="com-header" src="${asset("presentation/commerce-header-sans-logo.png")}" alt=""><img class="vv-brand" src="${asset("logo-vectoriel.svg")}" alt="Vitrine Vidéo"><button class="vv-back" id="com-back" type="button" aria-label="${pick("Retour", "Back")}"></button></header><div class="vv-art"><img id="com-art" src="${asset("presentation/commerce.webp")}" alt=""></div><section class="vv-controls" aria-label="${pick("Présentation vocale", "Spoken presentation")}"><div class="vv-audio-slot"></div><button id="com-next" class="vv-next" type="button">${pick("Suivant", "Next")} <span aria-hidden="true">➜</span></button><p id="com-status" class="vv-status" role="status" hidden><span id="com-cur">0:00</span><span id="com-dur">0:00</span></p></section>`;
    const audio = audioCard({
      buttonId: "com-toggle",
      audioId: "com-track",
      wrapperId: "com-audio-slot",
      source: v10Audio(state.lang === "en" ? "en/vo-secteur-commerce.mp3" : "vo-secteur-commerce.mp3"),
      label: pick("Écouter les explications", "Listen to the explanations"),
    });
    audio.className = "vv-audio-slot";
    const presentationButton = q("button", audio);
    presentationButton.className = "vv-listen";
    presentationButton.innerHTML = `<svg viewBox="0 0 48 48" aria-hidden="true"><path fill="currentColor" d="M3 18v12h10l12 9V9l-12 9z"/><path d="M29 16c4 3 4 13 0 16M35 11c8 6 8 20 0 26" fill="none" stroke="currentColor" stroke-width="3.5" stroke-linecap="round"/></svg><span>${pick("Écouter les<br>explications", "Listen to the<br>explanations")}</span>`;
    q(".vv-audio-slot", screen).replaceWith(audio);
    q("#com-back", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:presentation-action", { action: "back", screen: "commerce", language: state.lang })) return;
      route("s-sector", true);
    });
    q("#com-next", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:presentation-action", { action: "next", screen: "commerce", language: state.lang })) return;
      route("s-formats-commerce");
    });
  }

  function renderCommerceFormats(screen) {
    shell(screen, "v17-formats vv-formats");
    const fr = state.lang !== "en";
    screen.innerHTML = `<header class="vv-header"><img id="commerce-formats-header" src="${asset(`formats/commerce-header-${fr ? "fr" : "en"}-sans-fleche-sans-logo.png`)}" alt=""><img class="vv-brand" src="${asset("logo-vectoriel.svg")}" alt="Vitrine Vidéo"><button id="com-formats-back" class="vv-back" type="button" aria-label="${fr ? "Retour" : "Back"}"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M19 12H5m0 0 7-7m-7 7 7 7"/></svg></button></header><div class="vv-content"><div id="commerce-sector" class="vv-sector">${fr ? "Commerce général" : "General retail"}</div><h1>${fr ? "Crée des vidéos pour" : "Create videos to"} <span>${fr ? "vendre plus !" : "sell more!"}</span></h1><p class="vv-subtitle">${fr ? "Choisis un modèle pour ton commerce." : "Choose a format for your business."}</p><div id="commerce-format-cards" class="vv-cards"></div></div>`;
    const labels = fr
      ? ["Présente tes produits", "Montre tes nouveaux articles", "Montre comment utiliser ton produit", "Mets en avant tes promotions"]
      : ["Present your products", "Show your new arrivals", "Show how to use your product", "Feature your promotions"];
    const cards = q("#commerce-format-cards", screen);
    labels.forEach((label, index) => {
      const format = `t${index + 1}`;
      const card = document.createElement("article");
      card.className = "vv-card";
      card.innerHTML = `<img src="${asset(`formats/commerce-${index + 1}.webp`)}" alt=""><div class="vv-card-info"><h2 class="vv-card-title">${label}</h2><button class="vv-choose" type="button" data-format="${format}" aria-label="${fr ? "Choisir " : "Choose "}${label}">${fr ? "Choisir  ›" : "Choose  ›"}</button></div>`;
      const choose = q("[data-format]", card);
      choose.addEventListener("click", () => {
        if (!dispatch(card, "vitrine:formats-action", { action: "select", sector: "commerce", format, language: state.lang })) return;
        state.sector = "commerce";
        state.format = format;
        ui.flow.template = format;
        ui.flow.scene = 0;
        ui.flow.stage = "guide";
        if (typeof ui.applyQuestionTemplate === "function") ui.applyQuestionTemplate();
        if (window.VitrineNativeCallback && typeof window.VitrineNativeCallback.onTemplateSelectionCommitted === "function") window.VitrineNativeCallback.onTemplateSelectionCommitted();
        route("s-montre");
      });
      cards.appendChild(card);
    });
    q("#com-formats-back", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:formats-action", { action: "back", sector: "commerce", language: state.lang })) return;
      route("s-presentation-commerce", true);
    });
  }

  function beautyVoicePath() {
    if (!["b1", "b2", "b4"].includes(state.format)) return null;
    const name = state.specialty === "coiffeuse" ? "coiffeuse" : state.specialty === "estheticienne" ? "esth" : "coiffeur";
    return v10Audio(`${state.lang === "en" ? "en/" : ""}vo-presentation-${name}.mp3`);
  }

  function montreVoicePath() {
    return beautyVoicePath() || v10Audio(`${state.lang === "en" ? "en/" : ""}vo-montre-${state.format || "t1"}.mp3`);
  }

  function renderMontre(screen) {
    shell(screen, "v17-montre");
    const english = state.lang === "en";
    const image = english ? "illustration-en.webp" : "illustration.webp";
    screen.innerHTML = `<div class="header"><div class="header__corner header__corner--left" aria-hidden="true"></div><div class="header__corner header__corner--right" aria-hidden="true"></div><button class="back" type="button" id="montre-back" aria-label="${english ? "Back" : "Retour"}"><svg viewBox="0 0 32 32" aria-hidden="true"><path d="M20 6 10 16l10 10M11 16h15"/></svg></button><img class="brand" src="${asset("logo-vectoriel.svg")}" alt="Vitrine Vidéo"></div><section class="hero" aria-label="${english ? "Listen carefully" : "Écoute bien"}"><img id="hero-image" src="${asset(image)}" alt="" width="1344" height="1620"></section><section class="actions" aria-label="${english ? "Listen and continue" : "Écouter et continuer"}"><div class="arrows" aria-hidden="true"><svg viewBox="0 0 180 44"><path d="M23 3h18v21h10L32 41 13 24h10z"/><path d="M81 1h18v23h10L90 43 71 24h10z"/><path d="M139 3h18v21h10l-19 17-19-17h10z"/></svg></div><div id="montre-audio-slot" class="audio-slot"></div><button id="montre-next" class="next" type="button">${english ? "Next" : "Suivant"} <span aria-hidden="true">➜</span></button><p id="montre-notice" class="notice" role="status" hidden></p></section>`;
    const audio = audioCard({
      buttonId: "montre-toggle",
      audioId: "montre-track",
      wrapperId: "montre-audio",
      source: montreVoicePath(),
      label: english ? "Listen" : "Écouter",
    });
    audio.className = "audio-slot";
    q("#montre-audio-slot", screen).replaceWith(audio);
    q("#montre-back", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:montre-action", { action: "back", format: state.format, language: state.lang })) return;
      route(formatRouteForState(), true);
    });
    q("#montre-next", screen).addEventListener("click", () => {
      if (!dispatch(screen, "vitrine:montre-action", { action: "next", format: state.format, language: state.lang })) return;
      route("s-questions");
    });
  }

  function renderRoute(id, force = false) {
    const kind = phaseRoutes[id];
    if (!kind) {
      if (renderedRoute) stopAudio();
      renderedRoute = "";
      renderedLanguage = "";
      useSourceCss(null);
      return;
    }
    const languageChanged = renderedLanguage !== state.lang;
    if (!force && renderedRoute === id && !languageChanged) return;
    const screen = document.getElementById(id);
    if (!screen) return;
    stopAudio();
    useSourceCss(kind);
    if (id === "s-lang") renderLanguage(screen);
    else if (id === "s-intro") renderIntro(screen);
    else if (id === "s-sector") renderSector(screen);
    else if (id === "s-presentation-commerce") renderCommercePresentation(screen);
    else if (id === "s-formats-commerce") renderCommerceFormats(screen);
    else if (id === "s-montre") renderMontre(screen);
    renderedRoute = id;
    renderedLanguage = state.lang;
  }

  function renderActive(force = false) {
    const active = q(".screen.is-active");
    renderRoute(active?.id || "", force);
  }

  // Native restoration calls the original V10 language function. Keep that
  // contract, then repaint only the active V17 route if it is in phase 1.
  const originalApplyLanguage = ui.applyLanguage;
  ui.applyLanguage = function () {
    if (typeof originalApplyLanguage === "function") originalApplyLanguage();
    document.documentElement.lang = state.lang;
    renderActive(true);
  };

  if (typeof MutationObserver !== "undefined") {
    observer = new MutationObserver(() => {
      const active = q(".screen.is-active")?.id || "";
      if (active !== renderedRoute || renderedLanguage !== state.lang) renderRoute(active);
      else if (!isPhaseRoute(active)) useSourceCss(null);
    });
    qa(".screen").forEach((screen) => observer.observe(screen, { attributes: true, attributeFilter: ["class"] }));
  }

  window.__vitrineV17Phase1 = Object.freeze({
    routes: Object.freeze(Object.keys(phaseRoutes)),
    render: () => renderActive(true),
    sourceCss: cssFor,
    sourceRoot: "mockup/v17/source",
  });

  document.documentElement.lang = state.lang;
  renderActive(true);
})();
