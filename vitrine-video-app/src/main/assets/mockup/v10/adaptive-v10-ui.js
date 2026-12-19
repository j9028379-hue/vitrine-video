(function () {
  "use strict";
  const ui = window.__vitrineOfficial;
  if (!ui) return;
  const { state, translate } = ui;
  const registry = window.__vitrineV10Registry;
  if (registry) {
    const routeOrderMatches = JSON.stringify(registry.order) === JSON.stringify(ui.order || []);
    const documentStatus = registry.validateDocument(document);
    window.__vitrineV10RegistryStatus = Object.freeze({ routeOrderMatches, documentStatus });
  }
  const adaptiveQuery = (selector, root = document) => root.querySelector(selector);
  const adaptiveQueryAll = (selector, root = document) => Array.from(root.querySelectorAll(selector));
  const copy = (el, fr, en) => {
    el.dataset.adaptiveFr = fr;
    el.dataset.adaptiveEn = en;
    el.textContent = document.documentElement.lang === "en" ? en : fr;
    return el;
  };
  const text = (tag, fr, en, className) => {
    const el = document.createElement(tag);
    if (className) el.className = className;
    return copy(el, fr, en);
  };
  const i18n = (tag, key, className) => {
    const el = document.createElement(tag);
    if (className) el.className = className;
    el.dataset.adaptiveKey = key;
    el.innerHTML = translate(key);
    return el;
  };
  function restoreLocalizedImage(image) {
    if (!image) return;
    const english = document.documentElement.lang === "en" || state.lang === "en";
    const source = english
      ? (image.dataset.imgEn || image.dataset.srcArmed || image.getAttribute("src"))
      : (image.dataset.imgFr || image.dataset.srcArmed || image.getAttribute("src"));
    if (source) image.src = source;
    const alt = english ? image.dataset.altEn : image.dataset.altFr;
    if (alt) image.alt = alt;
    image.loading = "eager";
    image.decoding = "async";
  }
  function setPosterEdgeSurface(surface, image) {
    if (!surface || !image) return null;
    surface.classList.add("adaptive-poster-edge-surface");
    let extension = Array.from(surface.children).find((child) => child.classList.contains("adaptive-poster-edge-extension"));
    if (!extension) {
      extension = document.createElement("div");
      extension.className = "adaptive-poster-edge-extension";
      extension.setAttribute("aria-hidden", "true");
      surface.insertBefore(extension, surface.firstChild);
    }
    const source = image.getAttribute("src") || image.currentSrc;
    if (source) {
      const safeSource = source.replace(/[\\"\\n\\r)]/g, "\\$&");
      extension.style.setProperty("--adaptive-poster-edge-image", `url("${safeSource}")`);
      extension.dataset.posterSource = source;
    }
    return extension;
  }

  function applyRestoSourceRect(element, sourceRect, frameBox, naturalWidth, naturalHeight, scale, offsetX, offsetY) {
    if (!element) return;
    const [x, y, width, height] = sourceRect;
    element.style.setProperty("left", `${(offsetX + x * naturalWidth * scale) / frameBox.width * 100}%`, "important");
    element.style.setProperty("top", `${(offsetY + y * naturalHeight * scale) / frameBox.height * 100}%`, "important");
    element.style.setProperty("width", `${width * naturalWidth * scale / frameBox.width * 100}%`, "important");
    element.style.setProperty("height", `${height * naturalHeight * scale / frameBox.height * 100}%`, "important");
    element.style.setProperty("right", "auto", "important");
    element.style.setProperty("bottom", "auto", "important");
  }
  function refreshRestoCoverLayout() {
    const screens = [
      {
        id: "#s-intro",
        frame: ".adaptive-intro-poster-frame",
        image: ".adaptive-intro-poster-image",
        controls: [
          [".adaptive-intro-poster-back", [0.024, 0.014, 0.115, 0.054], [0.024, 0.014, 0.115, 0.054]],
          [".adaptive-intro-poster-audio", [0.026, 0.720, 0.945, 0.092], [0.026, 0.720, 0.945, 0.092]],
          [".adaptive-intro-poster-track", [0.026, 0.720, 0.945, 0.092], [0.026, 0.720, 0.945, 0.092]],
          [".adaptive-intro-poster-next", [0.135, 0.838, 0.735, 0.065], [0.135, 0.838, 0.735, 0.065]],
        ],
      },
      {
        id: "#s-presentation-commerce",
        frame: ".adaptive-commerce-poster-frame",
        image: ".adaptive-commerce-poster-image",
        controls: [
          [".adaptive-commerce-live-back", [0.025, 0.018, 0.13, 0.09], [0.025, 0.018, 0.13, 0.09]],
          [".adaptive-commerce-live-audio", [0.036, 0.735, 0.928, 0.090], [0.036, 0.735, 0.928, 0.090]],
          [".adaptive-commerce-live-track", [0.036, 0.735, 0.928, 0.090], [0.036, 0.735, 0.928, 0.090]],
          [".adaptive-commerce-live-next", [0.196, 0.852, 0.605, 0.061], [0.196, 0.852, 0.605, 0.061]],
        ],
      },
      {
        id: "#s-film-intro",
        frame: ".adaptive-film-poster-frame",
        image: ".adaptive-film-poster-image",
        controls: [
          [".adaptive-film-poster-back", [0.025, 0.018, 0.13, 0.09], [0.025, 0.018, 0.13, 0.09]],
          [".adaptive-film-poster-start", [0.053, 0.776, 0.894, 0.096], [0.053, 0.776, 0.894, 0.096]],
        ],
      },
      {
        id: "#s-result",
        frame: ".adaptive-result-poster-frame",
        image: ".adaptive-result-poster-image",
        controls: [
          ["#result-play", [0.397, 0.395, 0.205, 0.090], [0.397, 0.395, 0.205, 0.090]],
          /* Only the printed numeral is live; the surrounding “crédits”
             label and gift badge remain untouched from the approved artwork. */
          ["#credit-digit", [0.665, 0.650, 0.060, 0.045], [0.665, 0.650, 0.060, 0.045]],
          ["#result-whatsapp", [0.032, 0.706, 0.936, 0.055], [0.032, 0.706, 0.936, 0.055]],
          ["#result-save", [0.032, 0.770, 0.936, 0.055], [0.032, 0.770, 0.936, 0.055]],
          ["#result-restart", [0.025, 0.835, 0.950, 0.075], [0.025, 0.835, 0.950, 0.075]],
        ],
      },
      {
        id: "#s-presentation-resto",
        frame: ".adaptive-resto-poster-frame",
        image: ".adaptive-resto-poster-image",
        controls: [
          [".adaptive-resto-live-back", [0.015, 0, 0.24, 0.08], [0.015, 0.022, 0.24, 0.08]],
          [".adaptive-resto-live-audio", [0.025, 0.73, 0.95, 0.095], [0.025, 0.70, 0.95, 0.095]],
          [".adaptive-resto-live-track", [0.025, 0.73, 0.95, 0.095], [0.025, 0.70, 0.95, 0.095]],
          [".adaptive-resto-live-next", [0.17, 0.845, 0.66, 0.073], [0.17, 0.80, 0.66, 0.066]],
          [".adaptive-resto-poster-cleanup", [0, 0.78, 1, 0.15], [0, 0.78, 1, 0.15]],
        ],
      },
      {
        id: "#s-formats-resto",
        frame: ".adaptive-resto-formats-frame",
        image: ".adaptive-resto-formats-image",
        controls: [
          [".adaptive-resto-formats-back", [0.035, 0.018, 0.16, 0.070], [0.035, 0.018, 0.16, 0.070]],
          /* The approved composition remains the visual reference, but each
             printed pill is covered by a visible live button. The rectangles
             follow the artwork in contain mode, so the fourth action cannot be
             clipped by a short phone viewport. */
          [".adaptive-resto-format-hit-r1", [0.5475, 0.4131, 0.3237, 0.0359], [0.5475, 0.4131, 0.3237, 0.0359]],
          [".adaptive-resto-format-hit-r2", [0.556, 0.5642, 0.3225, 0.0359], [0.556, 0.5642, 0.3225, 0.0359]],
          [".adaptive-resto-format-hit-r3", [0.557, 0.7185, 0.3237, 0.0359], [0.557, 0.7185, 0.3237, 0.0359]],
          [".adaptive-resto-format-hit-r4", [0.555, 0.879, 0.3213, 0.0359], [0.555, 0.879, 0.3213, 0.0359]],
        ],
      },
    ];
    screens.forEach(({ id, frame: frameSelector, image: imageSelector, controls }) => {
      const frame = adaptiveQuery(`${id} ${frameSelector}`);
      const image = adaptiveQuery(`${id} ${imageSelector}`);
      if (!frame || !image || !image.naturalWidth) return;
      const frameBox = frame.getBoundingClientRect();
      if (!frameBox.width || !frameBox.height) return;
      setPosterEdgeSurface(frame.parentElement, image);
      const naturalWidth = image.naturalWidth || 831;
      const naturalHeight = image.naturalHeight || 1893;
      const objectFit = getComputedStyle(image).objectFit;
      const scale = objectFit === "contain"
        ? Math.min(frameBox.width / naturalWidth, frameBox.height / naturalHeight)
        : Math.max(frameBox.width / naturalWidth, frameBox.height / naturalHeight);
      const renderedWidth = naturalWidth * scale;
      const renderedHeight = naturalHeight * scale;
      const position = getComputedStyle(image).objectPosition.trim().split(/\s+/);
      const positionPart = (value, available) => {
        if (value?.endsWith("%")) return available * Number.parseFloat(value) / 100;
        const pixels = Number.parseFloat(value);
        return Number.isFinite(pixels) ? pixels : 0;
      };
      const offsetX = (frameBox.width - renderedWidth) * 0.5;
      const offsetY = positionPart(position[1] || "0%", frameBox.height - renderedHeight);
      const compact = frameBox.width <= 340;
      controls.forEach(([selector, sourceRect, compactSourceRect]) => applyRestoSourceRect(adaptiveQuery(`${id} ${selector}`), compact && compactSourceRect ? compactSourceRect : sourceRect, frameBox, naturalWidth, naturalHeight, scale, offsetX, offsetY));
    });
  }
  function setOptionPhoto(photo, image) {
    if (!photo || !image) return;
    photo.classList.add("adaptive-option-photo");
    photo.setAttribute("role", "img");
    const english = document.documentElement.lang === "en" || state.lang === "en";
    photo.setAttribute("aria-label", english ? (image.altEn || image.altFr || "") : (image.altFr || image.altEn || ""));
    photo.dataset.photoFr = image.fr || "";
    photo.dataset.photoEn = image.en || image.fr || "";
    photo.dataset.photoSize = image.size || "230px auto";
    photo.dataset.photoPosition = image.position || "0 0";
    photo.dataset.photoKind = image.kind || "";
    photo.dataset.photoAltFr = image.altFr || "";
    photo.dataset.photoAltEn = image.altEn || image.altFr || "";
    if(image.specialtySources) Object.entries(image.specialtySources).forEach(([specialty,source])=>photo.dataset[`photo${specialty[0].toUpperCase()}${specialty.slice(1)}`]=source);
    const source = document.documentElement.lang === "en" ? photo.dataset.photoEn : photo.dataset.photoFr;
    photo.style.backgroundImage = `url("${source}")`;
    photo.style.backgroundSize = photo.dataset.photoSize;
    photo.style.backgroundPosition = photo.dataset.photoPosition;
  }
  const icon = (kind) => {
    const paths = {
      shop: '<path d="M4 10v10h16V10M3 7l2-4h14l2 4M3 7a3 3 0 0 0 6 0 3 3 0 0 0 6 0 3 3 0 0 0 6 0M9 20v-6h6v6"/>',
      beauty: '<circle cx="12" cy="12" r="8.5"/><path d="M5 9c2.4-.7 3.4-2.1 4-4 1 1.6 2.3 2.3 4 2.3 1.6 0 3-.6 4-1.8.4 1.7 1.2 2.8 2.5 3.4M9 12h.01M15 12h.01M9.2 15.5c1.7 1.3 3.9 1.3 5.6 0"/>',
      scissors: '<circle cx="6.5" cy="6.5" r="2.8"/><circle cx="6.5" cy="17.5" r="2.8"/><path d="m8.5 8.5 12 12m-12-5 12-12"/>',
      growth: '<path d="M3 21h18M5 18v-5h3v5m3 0V9h3v9m3 0V5h3v13M4 10l5-5 4 3 7-6m-5 0h5v5"/>',
      food: '<path d="M4 3v7m3-7v7M5.5 10v11M16 3v18M16 3c3 2 4 5 4 8h-4"/>',
      person: '<circle cx="12" cy="8" r="3.5"/><path d="M4 21c.5-4.3 3.3-6.5 8-6.5s7.5 2.2 8 6.5"/>',
      camera: '<rect x="3" y="6" width="18" height="15" rx="3"/><path d="M8 6l1.5-3h5L16 6M12 10v7m-3.5-3.5h7"/>',
      play: '<circle cx="12" cy="12" r="9"/><path d="m10 8 6 4-6 4z" fill="currentColor" stroke="none"/>',
      globe: '<circle cx="12" cy="12" r="9"/><path d="M3 12h18M12 3a15 15 0 0 1 0 18M12 3a15 15 0 0 0 0 18"/>',
      clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
      star: '<path d="m12 3 2.8 5.7 6.2.9-4.5 4.4 1.1 6.2L12 17.3l-5.6 2.9 1.1-6.2L3 9.6l6.2-.9z"/>',
      check: '<path d="m5 12 4 4L19 6"/>',
      signal: '<path d="M3 9a14 14 0 0 1 18 0M6 12a9 9 0 0 1 12 0m-9 3a4 4 0 0 1 6 0m-3 4h.01"/>',
      coin: '<circle cx="12" cy="12" r="9"/><path d="M15 8.5c-.6-.7-1.6-1-3-1-1.8 0-3 .8-3 2s1.3 1.8 3 2 3 .8 3 2-1.2 2-3 2c-1.2 0-2.4-.4-3.1-1.2M12 5.5v13"/>',
      lock: '<rect x="4" y="10" width="16" height="11" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3m-4 4v3"/>',
      bolt: '<path d="m13 2-9 12h7l-1 8 10-13h-7z"/>',
      arrow: '<path d="M5 12h14m-6-6 6 6-6 6"/>',
      back: '<path d="M19 12H5m6-6-6 6 6 6"/>',
      headphones: '<path d="M3 13v-1a9 9 0 0 1 18 0v1M5 13h2v7H5a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2Zm12 0h2a2 2 0 0 1 2 2v3a2 2 0 0 1-2 2h-2z"/>',
      audio: '<path d="M4 9h4l6-5v16l-6-5H4z"/><path d="M17 9a5 5 0 0 1 0 6m2.5-9a9 9 0 0 1 0 12"/>',
      whatsapp: '<path d="M20.5 11.5a8.5 8.5 0 0 1-12.7 7.4L4 20l1.1-3.6A8.5 8.5 0 1 1 20.5 11.5Z"/><path d="M9 8.6c.2-.5.5-.5.9-.5h.6c.2 0 .4.1.5.4l.7 1.7c.1.2.1.4-.1.6l-.5.6c.5 1 1.2 1.7 2.2 2.2l.6-.5c.2-.2.4-.2.6-.1l1.7.7c.3.1.4.3.4.5v.6c0 .4 0 .7-.5.9-2.3.9-6.2-2.8-7.1-5.1Z"/>',
    };
    const svg = document.createElementNS("http://www.w3.org/2000/svg", "svg");
    svg.setAttribute("viewBox", "0 0 24 24");
    svg.setAttribute("fill", "none");
    svg.setAttribute("stroke", "currentColor");
    svg.setAttribute("stroke-width", "1.8");
    svg.setAttribute("stroke-linecap", "round");
    svg.setAttribute("stroke-linejoin", "round");
    svg.setAttribute("aria-hidden", "true");
    svg.innerHTML = paths[kind] || paths.play;
    return svg;
  };

  function oldControls(screen) {
    return adaptiveQueryAll(".presentation-hot,.res-hot,#film-intro-back,#film-intro-start,.presentation-track,.sector-toast,.prix-dyn,.load-img,.result-img,.presentation-img,.film-intro-img,#credit-digit,audio", screen);
  }
  function pageFor(id, headingFr, headingEn, subFr, subEn, backId, eyebrow, heroKind) {
    const screen = adaptiveQuery("#" + id);
    if (!screen) return null;
    const controls = oldControls(screen);
    const stash = document.createElement("div");
    stash.className = "adaptive-media-stash";
    stash.setAttribute("aria-hidden", "true");
    const page = document.createElement("div");
    page.className = "adaptive-page";
    const header = document.createElement("header");
    header.className = "adaptive-header";
    const back = controls.find((node) => node.id === backId);
    if (back) {
      back.className = "adaptive-back";
      back.replaceChildren(icon("back"));
      back.setAttribute("title", back.dataset.ariaFr || "Retour");
      header.appendChild(back);
    } else {
      const spacer = document.createElement("span");
      spacer.setAttribute("aria-hidden", "true");
      header.appendChild(spacer);
    }
    const logo = document.createElement("img");
    logo.className = "adaptive-logo";
    logo.src = "assets/images/logo.webp";
    logo.alt = "Vitrine Vidéo";
    header.appendChild(logo);
    const step = document.createElement("span");
    step.className = "adaptive-step";
    copy(step, "Vitrine Vidéo", "Vitrine Vidéo");
    header.appendChild(step);
    page.appendChild(header);

    const main = document.createElement("main");
    main.className = "adaptive-scroll";
    if (eyebrow) main.appendChild(text("div", eyebrow.fr, eyebrow.en, "adaptive-eyebrow"));
    const heading = text("h1", headingFr, headingEn, "adaptive-title");
    main.appendChild(heading);
    if (subFr || subEn) main.appendChild(text("p", subFr || "", subEn || "", "adaptive-subtitle"));
    if (heroKind) {
      const hero = document.createElement("div");
      hero.className = "adaptive-hero";
      hero.setAttribute("aria-hidden", "true");
      hero.appendChild(icon(heroKind));
      hero.querySelector("svg").classList.add("adaptive-hero-icon");
      main.appendChild(hero);
    }
    const footer = document.createElement("footer");
    footer.className = "adaptive-footer";
    const content = { screen, controls, stash, page, header, main, footer, back, heading };

    // Keep all original screenshot sources in the audited package, but remove
    // them from the visible/tappable UI; actual scene examples remain in capture.
    controls.filter((node) => node.matches("img,audio")).forEach((node) => {
      if(node.matches("img"))node.hidden=true;
      stash.appendChild(node);
    });
    controls.filter((node) => node.matches(".sector-toast")).forEach((node) => main.appendChild(node));
    screen.replaceChildren(page, stash);
    page.append(main, footer);
    return content;
  }
  function addOfficialBanner(content, iconName, fr, en, tone = "orange") {
    const banner = document.createElement("div");
    banner.className = `adaptive-category-banner is-${tone}`;
    banner.append(icon(iconName), text("span", fr, en));
    content.main.insertBefore(banner, content.heading);
    return banner;
  }
  function showHeroImage(content, image, position = "center 35%") {
    if (!content || !image) return null;
    restoreLocalizedImage(image);
    image.className = "adaptive-hero-image";
    image.style.objectPosition = position;
    const hero = content.main.querySelector(".adaptive-hero") || document.createElement("div");
    hero.classList.add("adaptive-hero", "adaptive-image-hero");
    hero.replaceChildren(image);
    if (!hero.parentElement) content.main.insertBefore(hero, content.main.querySelector(".adaptive-title")?.nextSibling || null);
    return hero;
  }
  function normalizeAdaptiveControl(node) {
    ["position", "inset", "left", "right", "top", "bottom", "height"].forEach((property) => node.style.setProperty(property, property === "position" ? "static" : "auto", "important"));
    node.style.setProperty("width", "100%", "important");
  }
  function addAction(node, parent, style = "adaptive-primary", label) {
    if (!node) return null;
    node.classList.remove("presentation-hot", "res-hot");
    normalizeAdaptiveControl(node);
    node.className = `${node.className || ""} ${style}`.trim();
    const fr = label?.fr || node.dataset.ariaFr || node.getAttribute("aria-label") || "Continuer";
    const en = label?.en || node.dataset.ariaEn || fr;
    node.removeAttribute("data-adaptive-fr");
    node.removeAttribute("data-adaptive-en");
    node.replaceChildren(text("span", fr, en, "adaptive-action-label"), icon("arrow"));
    parent.appendChild(node);
    return node;
  }
  function addCard(node, parent, opts = {}) {
    if (!node) return;
    node.classList.remove("presentation-hot", "res-hot");
    normalizeAdaptiveControl(node);
    node.className = `${node.className || ""} adaptive-option`.trim();
    const iconWrap = document.createElement("span");
    iconWrap.className = "adaptive-option-icon";
    if (opts.image) setOptionPhoto(iconWrap, opts.image);
    else iconWrap.appendChild(icon(opts.icon || "play"));
    const copyWrap = document.createElement("span");
    copyWrap.className = "adaptive-option-copy";
    const title = document.createElement("span");
    title.className = "adaptive-option-title";
    if (opts.titleKey) {
      title.dataset.adaptiveKey = opts.titleKey;
      title.innerHTML = translate(opts.titleKey);
    } else {
      copy(title, opts.titleFr || node.dataset.ariaFr || "Continuer", opts.titleEn || node.dataset.ariaEn || node.dataset.ariaFr || "Continue");
    }
    copyWrap.appendChild(title);
    if (opts.descKey) {
      const desc = document.createElement("span");
      desc.className = "adaptive-option-desc";
      desc.dataset.adaptiveKey = opts.descKey;
      desc.innerHTML = translate(opts.descKey);
      copyWrap.appendChild(desc);
    } else if (opts.descFr || opts.descEn) {
      copyWrap.appendChild(text("span", opts.descFr || "", opts.descEn || "", "adaptive-option-desc"));
    }
    if (opts.badgeFr || opts.badgeEn) {
      copyWrap.appendChild(text("span", opts.badgeFr || "", opts.badgeEn || "", "adaptive-option-badge"));
    }
    if (opts.ctaFr || opts.ctaEn) {
      copyWrap.appendChild(text("span", opts.ctaFr || "", opts.ctaEn || "", "adaptive-option-cta"));
    }
    node.replaceChildren(iconWrap, copyWrap);
    if (opts.code) {
      const code = document.createElement("span");
      code.className = "adaptive-code";
      code.textContent = opts.code;
      node.appendChild(code);
    }
    const arrow = document.createElement("span");
    arrow.className = "adaptive-option-arrow";
    arrow.setAttribute("aria-hidden", "true");
    arrow.textContent = "›";
    node.appendChild(arrow);
    parent.appendChild(node);
  }
  function addTrack(track, parent) {
    if (!track) return;
    track.classList.add("adaptive-audio");
    normalizeAdaptiveControl(track);
    const slot=document.createElement("div");
    slot.className="adaptive-audio-slot";
    slot.appendChild(track);
    parent.appendChild(slot);
  }
  function formatOption(node, key, code, iconName) {
    addCard(node, node.parentElement, { titleKey: `formats.${key}.title`, descKey: `formats.${key}.desc`, code, icon: iconName });
  }

  // Keep the approved Accueil poster framing. Its typography, presenter,
  // credits and decorative CTA are one official composition; only the real
  // controls are layered on top so navigation and audio remain usable.
  {
    const p = pageFor("s-intro", "", "", "", "", "intro-back", null, null);
    if (p) {
      p.page.classList.add("adaptive-official-intro", "adaptive-intro-poster-mode");
      p.header.hidden = true;
      p.footer.hidden = true;
      p.main.replaceChildren();
      p.main.className = "adaptive-scroll adaptive-intro-poster-viewport";
      const frame = document.createElement("section");
      frame.className = "adaptive-intro-poster-frame";
      frame.setAttribute("aria-label", document.documentElement.lang === "en" ? "Welcome presentation" : "Présentation d’accueil");
      const poster = p.stash.querySelector("img.presentation-img");
      if (poster) {
        poster.hidden = false;
        poster.className = "adaptive-intro-poster-image";
        poster.dataset.imgFr = "assets/images/presentation-accueil.webp?v=1796804362";
        poster.dataset.imgEn = "assets/images/en/presentation-accueil-en.webp?v=1797190000";
        poster.dataset.altFr = "Écoute d’abord la présentation";
        poster.dataset.altEn = "Listen to the presentation first";
        restoreLocalizedImage(poster);
        frame.appendChild(poster);
      }
      const back = p.back;
      if (back) {
        back.className = "adaptive-intro-poster-back";
        back.replaceChildren(icon("back"));
        back.setAttribute("aria-label", document.documentElement.lang === "en" ? "Back" : "Retour");
        back.setAttribute("title", document.documentElement.lang === "en" ? "Back" : "Retour");
        frame.appendChild(back);
      }
      const audio = p.controls.find((node) => node.id === "pres-hot-audio");
      if (audio) {
        audio.className = "adaptive-intro-poster-audio";
        audio.replaceChildren(icon("audio"), text("span", "Écouter l’audio", "Listen to the audio", "adaptive-poster-action-label"), icon("play"));
        audio.setAttribute("aria-label", document.documentElement.lang === "en" ? "Listen to the audio" : "Écouter l’audio");
        frame.appendChild(audio);
      }
      const track = p.controls.find((node) => node.id === "pres-track");
      if (track) {
        track.className = "adaptive-intro-poster-track presentation-track";
        frame.appendChild(track);
      }
      const next = p.controls.find((node) => node.id === "intro-next");
      if (next) {
        next.className = "adaptive-intro-poster-next";
        next.replaceChildren(text("span", "Suivant", "Next", "adaptive-poster-action-label"), icon("arrow"));
        next.setAttribute("aria-label", document.documentElement.lang === "en" ? "Next" : "Suivant");
        frame.appendChild(next);
      }
      p.main.appendChild(frame);
      poster?.addEventListener("load", refreshRestoCoverLayout);
      refreshRestoCoverLayout();
    }
  }

  // Sector picker, beauty specialty and template choices: native card layout,
  // preserving the existing click listeners and package-selection callbacks.
  {
    const p = pageFor("s-sector", "", "", "Pour obtenir des modèles vidéo adaptés à ton métier.", "To get video templates tailored to your trade.", "sector-back", { fr:"Ton activité principale", en:"Your main activity" });
    if (p) {
      p.page.classList.add("adaptive-reference-sector");
      const eyebrow = p.main.querySelector(".adaptive-eyebrow");
      eyebrow?.remove();
      addOfficialBanner(p,"shop","Ton commerce","Your business");
      copy(p.heading,"Fais une vidéo et attire plus de clients !","Make a video and attract more customers!");
      const sub = p.main.querySelector(".adaptive-subtitle");
      copy(sub,"Choisis ton secteur. On te guide pas à pas pour faire ta vidéo.","Choose your industry. We’ll guide you step by step to make your video.");
      sub.classList.add("adaptive-reference-callout");
      const list = document.createElement("div"); list.className = "adaptive-list adaptive-sector-list";
      const options = [
        {id:"commerce",titleFr:"Commerce général",titleEn:"General retail",descFr:"Vente de produits (sacs, vêtements, appareils, etc.)",descEn:"Selling all kinds of products (bags, clothes, appliances, etc.)",photo:"assets/images/commerce.webp"},
        {id:"beaute",titleFr:"Coiffure & Beauté",titleEn:"Hair & Beauty",descFr:"Coiffure, tresses, soins de beauté, etc.",descEn:"Hair, braids, beauty treatments, etc.",photo:"assets/images/coiffure.webp"},
        {id:"resto",titleFr:"Restauration",titleEn:"Restaurant",descFr:"Restaurant, maquis, plats, menus, boissons, etc.",descEn:"Restaurant, local eatery, dishes, menus, drinks, etc.",photo:"assets/images/resto.webp"},
      ];
      options.forEach(o => addCard(p.controls.find(x=>x.dataset.sec===o.id),list,{titleFr:o.titleFr,titleEn:o.titleEn,descFr:o.descFr,descEn:o.descEn,badgeFr:"Plus de clients",badgeEn:"More customers",ctaFr:"Choisir",ctaEn:"Choose",image:{fr:o.photo,en:o.photo,size:"cover",altFr:o.titleFr,altEn:o.titleEn},icon:"arrow"}));
      p.main.appendChild(list);
    }
    const sp = pageFor("s-specialty", "", "", "", "", "specialty-back", null, null);
    if (sp) {
      sp.page.classList.add("adaptive-reference-specialty");
      addOfficialBanner(sp,"beauty","Beauté & Coiffure","Hair & Beauty","blue");
      copy(sp.heading,"Quelle est votre spécialité ?","What’s your specialty?");
      const specialtySub=text("p","Choisissez votre activité pour voir les modèles adaptés.","Choose your activity to see the matching templates.","adaptive-subtitle adaptive-reference-callout");
      sp.main.insertBefore(specialtySub,sp.heading.nextSibling);
      const list=document.createElement("div"); list.className="adaptive-list adaptive-specialty-list";
      const options=[
        {id:"coiffeur",titleFr:"Coiffeur",titleEn:"Barber",descFr:"(Homme)",descEn:"(Men)",photo:"assets/images/adaptive-crops/specialty-coiffeur.webp"},
        {id:"coiffeuse",titleFr:"Coiffeuse",titleEn:"Hairdresser",descFr:"(Femme)",descEn:"(Women)",photo:"assets/images/adaptive-crops/specialty-coiffeuse.webp"},
        {id:"estheticienne",titleFr:"Esthéticienne",titleEn:"Beautician",descFr:"(Beauté & Soins)",descEn:"(Beauty & Care)",photo:"assets/images/adaptive-crops/specialty-esth.webp"},
      ];
      options.forEach(o=>addCard(sp.controls.find(x=>x.dataset.specialty===o.id),list,{titleFr:o.titleFr,titleEn:o.titleEn,descFr:o.descFr,descEn:o.descEn,image:{fr:o.photo,en:o.photo,size:"cover",altFr:o.titleFr,altEn:o.titleEn},icon:"arrow"}));
      sp.main.appendChild(list);
    }
    const config = [
      ["s-formats-commerce","com-formats-back","t","formats.t1","formats.t1","formats.t2","formats.t3","formats.t4"],
      ["s-formats-resto","resto-formats-back","r","formats.r1","formats.r1","formats.r2","formats.r3","formats.r4"],
      ["s-formats-beaute","beaute-fmt-back","b","formats.b1","formats.b1","formats.b2",null,"formats.b4"],
    ];
    config.forEach(([id,back,prefix,...keys])=>{
      const title=id.endsWith("beaute")?"Choisis ton gabarit beauté":id.endsWith("commerce")?"Crée des vidéos pour vendre plus !":"Des vidéos simples pour te donner plus de clients !";
      const titleEn=id.endsWith("beaute")?"Choose your beauty template":id.endsWith("commerce")?"Create videos to sell more!":"Simple videos to get more customers!";
      const business=id.endsWith("commerce")?{fr:"Commerce général",en:"General retail"}:id.endsWith("resto")?{fr:"Restauration",en:"Restaurant"}:{fr:"Coiffure & Beauté",en:"Hair & Beauty"};
      const p=pageFor(id,title,titleEn,"Choisis le format vidéo adapté à ton activité.","Choose the video format that fits your business.",back,{fr:"Gabarits vidéo",en:"Video templates"});
      if(!p)return;
      p.page.classList.add("adaptive-reference-templates");
      if(id === "s-formats-commerce") {
        p.page.classList.add("adaptive-reference-templates-commerce");
        p.heading.classList.add("adaptive-commerce-title");
        p.heading.removeAttribute("data-adaptive-fr");
        p.heading.removeAttribute("data-adaptive-en");
        p.heading.replaceChildren(
          text("span","Crée des vidéos pour ","Create videos ","adaptive-commerce-title-lead"),
          text("span","vendre plus !","to sell more!","adaptive-commerce-title-highlight")
        );
      }
      p.main.querySelector(".adaptive-eyebrow")?.remove();
      if (id === "s-formats-resto") {
        p.page.classList.add("adaptive-resto-formats-poster-mode");
        p.header.hidden = true;
        p.footer.hidden = true;
        p.main.replaceChildren();
        p.main.className = "adaptive-resto-formats-viewport";
        const frame = document.createElement("section");
        frame.className = "adaptive-resto-formats-frame";
        frame.setAttribute("aria-label", document.documentElement.lang === "en" ? "Food and restaurant video formats" : "Formats vidéo restauration");
        const poster = p.stash.querySelector("img.presentation-img");
        if (poster) {
          poster.hidden = false;
          poster.className = "adaptive-resto-formats-image";
          poster.dataset.imgFr = "assets/images/formats-resto.webp?v=1796808398";
          poster.dataset.imgEn = "assets/images/en/formats-resto-en.webp?v=1797210000";
          poster.dataset.altFr = "Formats Restauration";
          poster.dataset.altEn = "Food and restaurant formats";
          restoreLocalizedImage(poster);
          frame.appendChild(poster);
        }
        if (p.back) {
          p.back.className = "adaptive-resto-formats-back adaptive-secondary";
          p.back.replaceChildren(icon("back"));
          p.back.setAttribute("aria-label", document.documentElement.lang === "en" ? "Back" : "Retour");
          p.back.setAttribute("title", document.documentElement.lang === "en" ? "Back" : "Retour");
          frame.appendChild(p.back);
        }
        /* Keep the approved planche as the visual contract, while rebuilding
           its four actions as visible, localized HTML buttons. They are not
           transparent hitboxes: the live button owns the printed orange pill
           and remains measurable at every compact viewport. */
        const formatLabels = {
          r1: { fr: "Plat du jour", en: "Special Menu" },
          r2: { fr: "Avant / Après", en: "Before / After" },
          r3: { fr: "Ton savoir-faire", en: "Your expertise" },
          r4: { fr: "Ta promo", en: "Your deal" },
        };
        p.controls.filter((node) => node.dataset.format).forEach((button) => {
          const code = button.dataset.format;
          const label = formatLabels[code] || { fr: button.dataset.ariaFr, en: button.dataset.ariaEn };
          button.className = `adaptive-resto-format-hit adaptive-resto-format-hit-${code} adaptive-secondary`;
          button.replaceChildren(text("span", "Choisir", "Choose", "adaptive-resto-format-label"), icon("arrow"));
          button.setAttribute("aria-label", document.documentElement.lang === "en" ? label.en : label.fr);
          button.setAttribute("title", document.documentElement.lang === "en" ? label.en : label.fr);
          frame.appendChild(button);
        });
        p.main.appendChild(frame);
        const formatsPosterImage=frame.querySelector(".adaptive-resto-formats-image");
        formatsPosterImage?.addEventListener("load",refreshRestoCoverLayout);
        refreshRestoCoverLayout();
        return;
      }
      addOfficialBanner(p,"shop",business.fr,business.en);
      p.main.querySelector(".adaptive-subtitle").classList.add("adaptive-reference-callout");
      const list=document.createElement("div"); list.className="adaptive-list adaptive-template-list";
      const keyByCode={t1:"t1",t2:"t2",t3:"t3",t4:"t4",r1:"r1",r2:"r2",r3:"r3",r4:"r4",b1:"b1",b2:"b2",b4:"b4"};
      const cropByCode={
        t1:"assets/images/adaptive-crops/commerce-1.webp",t2:"assets/images/adaptive-crops/commerce-2.webp",t3:"assets/images/adaptive-crops/commerce-3.webp",t4:"assets/images/adaptive-crops/commerce-4.webp",
        r1:"assets/images/adaptive-crops/resto-1.webp",r2:"assets/images/adaptive-crops/resto-2.webp",r3:"assets/images/adaptive-crops/resto-3.webp",r4:"assets/images/adaptive-crops/resto-4.webp",
        b1:"assets/images/adaptive-crops/beauty-1.webp",b2:"assets/images/adaptive-crops/beauty-2.webp",b4:"assets/images/adaptive-crops/beauty-3.webp",
      };
      const beautyCrops={
        coiffeur:{b1:"assets/images/adaptive-crops/beauty-1.webp",b2:"assets/images/adaptive-crops/beauty-2.webp",b4:"assets/images/adaptive-crops/beauty-3.webp"},
        coiffeuse:{b1:"assets/images/adaptive-crops/hairdresser-work.webp",b2:"assets/images/adaptive-crops/hairdresser-salon.webp",b4:"assets/images/adaptive-crops/hairdresser-tour.webp"},
        estheticienne:{b1:"assets/images/adaptive-crops/esthetician-work.webp",b2:"assets/images/adaptive-crops/esthetician-salon.webp",b4:"assets/images/adaptive-crops/esthetician-tour.webp"},
      };
      p.controls.filter(x=>x.dataset.format).forEach(btn=>{
        const code=btn.dataset.format; const subKey=keyByCode[code];
        const title = translate(`formats.${subKey}.title`);
        const image={fr:cropByCode[code],en:cropByCode[code],size:"cover",altFr:title,altEn:title};
        if(code.startsWith("b")) image.specialtySources=Object.fromEntries(Object.entries(beautyCrops).map(([specialty,rows])=>[specialty,rows[code]]));
        const choice=document.createElement("div"); choice.className="adaptive-template-choice";
        list.appendChild(choice);
        const commerceCopy={
          t1:{titleFr:"Présente tes produits",titleEn:"Present your products"},
          t2:{titleFr:"Montre tes nouveaux articles",titleEn:"Show your new arrivals"},
          t3:{titleFr:"Montre comment utiliser ton produit",titleEn:"Show how to use your product"},
          t4:{titleFr:"Mets en avant tes promotions",titleEn:"Feature your promotions"},
        }[code];
        const beautyCopy={
          b1:{titleFr:"Ton travail",titleEn:"Your work",descFr:"Montre une coiffure ou un soin que tu proposes.",descEn:"Show a hairstyle or treatment you offer."},
          b2:{titleFr:"Présente ton salon",titleEn:"Show your salon",descFr:"Présente ton salon et les services proposés.",descEn:"Introduce your salon and the services you offer."},
          b4:{titleFr:"Visite guidée du salon",titleEn:"Guided salon tour",descFr:"Fais découvrir ton espace et tes services.",descEn:"Show customers around your space and services."},
        }[code];
        addCard(btn,choice,commerceCopy?{...commerceCopy,ctaFr:"Choisir",ctaEn:"Choose",image}:beautyCopy?{...beautyCopy,ctaFr:"Choisir",ctaEn:"Choose",image}:{titleKey:`formats.${subKey}.title`,descKey:`formats.${subKey}.desc`,code:code.toUpperCase(),ctaFr:"Choisir",ctaEn:"Choose",image});
        if(id==="s-formats-beaute"){
          const preview=document.createElement("button"); preview.type="button"; preview.className="adaptive-format-audio"; preview.dataset.beautyAudioFormat=code;
          preview.append(icon("play"),text("span","Lire","Play"));
          preview.setAttribute("aria-label",document.documentElement.lang==="en"?`Play ${beautyCopy.titleEn} explanation`:`Lire les explications : ${beautyCopy.titleFr}`);
          preview.addEventListener("click",event=>{event.preventDefault();event.stopPropagation();window.__vitrinePlayBeautyFormatAudio?.(preview);});
          choice.appendChild(preview);
        }
      });
      p.main.appendChild(list);
    });
  }

  // Presentations keep their choices on the dedicated format screens. The
  // Restauration presentation keeps its approved poster artwork with separate
  // live controls; Beauty still uses its validated responsive composition.
  [
    {id:"s-presentation-commerce",back:"com-back",audio:"com-pres-hot",track:"com-track",next:"com-next",fr:"Commerce général",en:"General retail",referenceFr:"assets/images/presentation-commerce.webp",referenceEn:"assets/images/en/presentation-commerce-en.webp",titleFr:"Crée des vidéos pour attirer plus de clients !",titleEn:"Create videos to attract more customers!",subFr:"Choisis un gabarit et on te guide pas à pas.",subEn:"Pick a template and we’ll guide you step by step.",cards:[{fr:"Ton travail",en:"Your work",descFr:"Présente tes produits et montre comment ils s’utilisent.",descEn:"Show your products and how they’re used.",photo:"assets/images/adaptive-crops/commerce-1.webp"},{fr:"Tes nouveautés",en:"Your new items",descFr:"Mets en valeur les nouveautés de ta boutique.",descEn:"Highlight what’s new in your shop.",photo:"assets/images/adaptive-crops/commerce-2.webp"},{fr:"Ta boutique",en:"Your shop",descFr:"Fais découvrir ton espace et tes produits.",descEn:"Let customers discover your shop and products.",photo:"assets/images/adaptive-crops/presenter-commerce.webp"}]},
    {id:"s-presentation-resto",back:"resto-back",audio:"resto-pres-hot",track:"resto-track",next:"resto-next",fr:"Restauration",en:"Food & restaurants",referenceFr:"assets/images/presentation-resto.webp",referenceEn:"assets/images/en/presentation-resto-en.webp"},
    {id:"s-presentation-beaute",back:"beaute-pres-back",audio:"beaute-pres-hot",track:"beaute-pres-track",next:"beaute-pres-next",fr:"Coiffure & Beauté",en:"Hair & Beauty",titleFr:"Crée des vidéos pour attirer plus de clients !",titleEn:"Create videos to attract more customers!",subFr:"Choisis un gabarit et on te guide pas à pas.",subEn:"Pick a template and we’ll guide you step by step.",cards:[]},
  ].forEach(cfg=>{
    const p=pageFor(cfg.id,cfg.fr,cfg.en,cfg.subFr,cfg.subEn,cfg.back,null,null); if(!p)return;
    p.page.classList.add("adaptive-reference-presentation");
    const oldEyebrow=p.main.querySelector(".adaptive-eyebrow"); oldEyebrow?.remove();
    let beautyPosterFrame=null;
    let restoPosterFrame=null;
    let commercePosterFrame=null;
    if(cfg.id==="s-presentation-resto"){
      p.page.classList.add("adaptive-resto-poster-mode");
      p.header.hidden=true;
      p.footer.hidden=true;
      p.main.replaceChildren();
      p.main.className="adaptive-resto-viewport";
      restoPosterFrame=document.createElement("section");
      restoPosterFrame.className="adaptive-resto-poster-frame";
      restoPosterFrame.setAttribute("aria-label",document.documentElement.lang==="en"?"Food and restaurant presentation":"Présentation restauration");
      const poster=p.stash.querySelector("img.presentation-img");
      if(poster){
        poster.hidden=false;
        poster.className="adaptive-resto-poster-image";
        poster.dataset.imgFr=cfg.referenceFr;
        poster.dataset.imgEn=cfg.referenceEn;
        poster.dataset.altFr="Présentation Restauration";
        poster.dataset.altEn="Food and restaurant presentation";
        restoreLocalizedImage(poster);
        restoPosterFrame.appendChild(poster);
      }
      if(p.back){
        p.back.className="adaptive-resto-live-back adaptive-secondary";
        p.back.replaceChildren(icon("back"));
        p.back.setAttribute("aria-label",document.documentElement.lang==="en"?"Back":"Retour");
        p.back.setAttribute("title",document.documentElement.lang==="en"?"Back":"Retour");
        restoPosterFrame.appendChild(p.back);
      }
      p.main.appendChild(restoPosterFrame);
    }else if(cfg.id==="s-presentation-commerce"){
      p.page.classList.add("adaptive-commerce-presentation", "adaptive-commerce-poster-mode");
      p.header.hidden=true;
      p.footer.hidden=true;
      p.main.replaceChildren();
      p.main.className="adaptive-scroll adaptive-commerce-viewport";
      commercePosterFrame=document.createElement("section");
      commercePosterFrame.className="adaptive-commerce-poster-frame";
      commercePosterFrame.setAttribute("aria-label",document.documentElement.lang==="en"?"General retail presentation":"Présentation commerce général");
      const poster=p.stash.querySelector("img.presentation-img");
      if(poster){
        poster.hidden=false;
        poster.className="adaptive-commerce-poster-image";
        poster.dataset.imgFr=cfg.referenceFr;
        poster.dataset.imgEn=cfg.referenceEn;
        poster.dataset.altFr="Présentation Commerce général";
        poster.dataset.altEn="General retail presentation";
        restoreLocalizedImage(poster);
        commercePosterFrame.appendChild(poster);
      }
      if(p.back){
        p.back.className="adaptive-commerce-live-back";
        p.back.replaceChildren();
        p.back.setAttribute("aria-label",document.documentElement.lang==="en"?"Back":"Retour");
        p.back.setAttribute("title",document.documentElement.lang==="en"?"Back":"Retour");
        commercePosterFrame.appendChild(p.back);
      }
      p.main.appendChild(commercePosterFrame);
    }else if(cfg.id==="s-presentation-beaute"){
      p.page.classList.add("adaptive-beauty-presentation");
      p.main.replaceChildren();
      p.main.className="adaptive-beauty-viewport";
      beautyPosterFrame=document.createElement("section");
      beautyPosterFrame.className="adaptive-beauty-poster-frame";
      beautyPosterFrame.setAttribute("aria-label",document.documentElement.lang==="en"?"Hair and beauty presentation":"Présentation coiffure et beauté");
      const mascot=document.createElement("img");
      mascot.className="adaptive-beauty-mascot";
      mascot.dataset.imgFr="assets/images/presentation-references/coiffeur-fr.webp";
      mascot.dataset.imgEn="assets/images/presentation-references/coiffeur-fr.webp";
      mascot.dataset.altFr="Référence Coiffeur choisie, avec la mascotte et son décor de salon";
      mascot.dataset.altEn="Selected Hairdresser reference with the mascot and salon setting";
      restoreLocalizedImage(mascot);
      beautyPosterFrame.appendChild(mascot);
      const printedPointerMask=document.createElement("div");
      printedPointerMask.className="adaptive-presentation-printed-pointer-mask";
      printedPointerMask.setAttribute("aria-hidden","true");
      beautyPosterFrame.appendChild(printedPointerMask);
      const badge=document.createElement("div"); badge.className="adaptive-presentation-badge";
      beautyPosterFrame.appendChild(badge);
      const message=document.createElement("div"); message.className="adaptive-presentation-message";
      beautyPosterFrame.appendChild(message);
      if(p.back){
        p.back.className="adaptive-back adaptive-beauty-back";
        p.back.setAttribute("aria-label",document.documentElement.lang==="en"?"Back":"Retour");
        beautyPosterFrame.appendChild(p.back);
      }
      p.main.appendChild(beautyPosterFrame);
    }else{
      addOfficialBanner(p,"shop",cfg.fr,cfg.en);
      copy(p.heading,cfg.titleFr,cfg.titleEn);
      copy(p.main.querySelector(".adaptive-subtitle"),cfg.subFr,cfg.subEn);
      const callout=p.main.querySelector(".adaptive-subtitle"); callout.classList.add("adaptive-reference-callout");
      const cards=document.createElement("div"); cards.className="adaptive-showcase-list";
      cfg.cards.forEach(item=>{
        const card=document.createElement("button"); card.type="button"; card.className="adaptive-showcase-card";
        card.dataset.showcaseAriaFr=`${item.fr}. ${item.descFr}`;
        card.dataset.showcaseAriaEn=`${item.en}. ${item.descEn}`;
        card.setAttribute("aria-label",document.documentElement.lang==="en"?card.dataset.showcaseAriaEn:card.dataset.showcaseAriaFr);
        card.addEventListener("click",()=>p.controls.find(x=>x.id===cfg.next)?.click());
        const photo=document.createElement("span"); photo.className="adaptive-showcase-photo";
        const photoSource=item.photoBySpecialty?.[state.specialty||"coiffeur"]||item.photo;
        photo.style.backgroundImage=`url(\"${photoSource}\")`;
        if(cfg.id==="s-presentation-commerce"&&item.photo===cfg.cards[2].photo) photo.classList.add("adaptive-showcase-photo-full");
        if(item.photoBySpecialty) Object.entries(item.photoBySpecialty).forEach(([specialty,source])=>photo.dataset[`photo${specialty[0].toUpperCase()}${specialty.slice(1)}`]=source);
        photo.setAttribute("aria-hidden","true");
        const copyBox=document.createElement("span"); copyBox.className="adaptive-showcase-copy";
        copyBox.append(text("strong",item.fr,item.en),text("span",item.descFr,item.descEn),text("span","Choisir","Choose","adaptive-option-cta"));
        card.append(photo,copyBox); cards.appendChild(card);
      });
      p.main.appendChild(cards);
    }
    const audio=p.controls.find(x=>x.id===cfg.audio);
    const track=p.controls.find(x=>x.id===cfg.track);
    const next=p.controls.find(x=>x.id===cfg.next);
    if(restoPosterFrame){
      if(audio){
        audio.className="adaptive-resto-live-audio adaptive-primary";
        audio.replaceChildren(icon("audio"),text("span","Écouter les explications","Listen to the explanations","adaptive-resto-live-label"));
        audio.setAttribute("aria-label",document.documentElement.lang==="en"?"Listen to the explanations":"Écouter les explications");
        restoPosterFrame.appendChild(audio);
      }
      if(track){
        track.className="adaptive-resto-live-track";
        restoPosterFrame.appendChild(track);
      }
      if(next){
        next.className="adaptive-resto-live-next adaptive-secondary";
        next.replaceChildren(text("span","Suivant","Next","adaptive-resto-live-label"),icon("arrow"));
        next.setAttribute("aria-label",document.documentElement.lang==="en"?"Next":"Suivant");
        restoPosterFrame.appendChild(next);
      }
      const posterCleanup=document.createElement("span");
      posterCleanup.className="adaptive-resto-poster-cleanup";
      posterCleanup.setAttribute("aria-hidden","true");
      restoPosterFrame.appendChild(posterCleanup);
      const restoPosterImage=restoPosterFrame.querySelector(".adaptive-resto-poster-image");
      restoPosterImage?.addEventListener("load",refreshRestoCoverLayout);
      refreshRestoCoverLayout();
    }else if(commercePosterFrame){
      if(audio){
        audio.className="adaptive-commerce-live-audio";
        audio.replaceChildren(icon("audio"),text("span","Écouter les explications","Listen to the explanations","adaptive-poster-action-label"),icon("play"));
        audio.setAttribute("aria-label",document.documentElement.lang==="en"?"Listen to the explanations":"Écouter les explications");
        commercePosterFrame.appendChild(audio);
      }
      if(track){
        track.className="adaptive-commerce-live-track presentation-track";
        commercePosterFrame.appendChild(track);
      }
      if(next){
        next.className="adaptive-commerce-live-next";
        next.replaceChildren(text("span","Suivant","Next","adaptive-poster-action-label"),icon("arrow"));
        next.setAttribute("aria-label",document.documentElement.lang==="en"?"Next":"Suivant");
        commercePosterFrame.appendChild(next);
      }
      const commercePosterImage=commercePosterFrame.querySelector(".adaptive-commerce-poster-image");
      commercePosterImage?.addEventListener("load",refreshRestoCoverLayout);
      refreshRestoCoverLayout();
    }else{
      let beautyAudioSlot=null;
      if(audio){
        audio.classList.remove("presentation-hot", "res-hot");normalizeAdaptiveControl(audio);audio.classList.add("adaptive-primary");
        const label=cfg.id==="s-presentation-beaute"?text("span","Écouter les explications","Listen to the explanations"):text("span","Lire les explications","Play the explanations");
        audio.replaceChildren(icon("audio"),label,icon("play"));
        audio.setAttribute("aria-label",cfg.id==="s-presentation-beaute"?(document.documentElement.lang==="en"?"Listen to the explanations":"Écouter les explications"):(document.documentElement.lang==="en"?"Play the explanations":"Lire les explications"));
        if(cfg.id!=="s-presentation-beaute")p.footer.appendChild(audio);
      }
      if(cfg.id==="s-presentation-beaute"&&beautyPosterFrame){
        beautyAudioSlot=document.createElement("div");beautyAudioSlot.className="adaptive-beauty-audio-slot";
        if(audio)beautyAudioSlot.appendChild(audio);
        if(track){
          track.classList.add("adaptive-audio");normalizeAdaptiveControl(track);
          track.style.setProperty("position","absolute","important");
          track.style.setProperty("inset","0","important");
          track.style.setProperty("width","100%","important");
          track.style.setProperty("height","100%","important");
          beautyAudioSlot.appendChild(track);
        }
        if(audio){
          audio.style.setProperty("position","absolute","important");
          audio.style.setProperty("inset","0","important");
          audio.style.setProperty("width","100%","important");
          audio.style.setProperty("height","100%","important");
          audio.style.setProperty("margin","0","important");
        }
        beautyPosterFrame.appendChild(beautyAudioSlot);
      }else addTrack(track,p.footer);
      if(next){
        addAction(next,cfg.id==="s-presentation-beaute"&&beautyPosterFrame?beautyPosterFrame:p.footer,"adaptive-secondary",{fr:"Suivant",en:"Next"});
        if(cfg.id==="s-presentation-beaute"){
          next.style.setProperty("position","absolute","important");
          next.style.setProperty("left","19%","important");
          next.style.setProperty("right","19%","important");
          next.style.setProperty("top","85.3%","important");
          next.style.setProperty("width","62%","important");
          next.style.setProperty("height","7.4%","important");
          next.style.setProperty("min-height","44px","important");
          next.style.setProperty("margin","0","important");
        }
      }
    }
  });

  // Keep the exact official “Écoute bien” composition as the visual layer.
  // The poster is flattened, so the changing audio state and navigation are
  // rebuilt as opaque live controls over the printed controls; no transparent
  // hotspot is used and the original IDs/listeners remain untouched.
  {
    const p=pageFor("s-montre","Écoute bien !","Listen carefully!","","","montre-back",null,null);
    if(p){
      p.page.classList.add("adaptive-template-preview","adaptive-template-poster-mode");
      p.main.replaceChildren();
      p.main.className="adaptive-scroll adaptive-template-poster-viewport";
      const frame=document.createElement("section");
      frame.className="adaptive-template-poster-frame";
      frame.setAttribute("aria-label",document.documentElement.lang==="en"?"Listen carefully before continuing":"Écoute bien avant de continuer");
      const poster=p.stash.querySelector("img.presentation-img");
      if(poster){
        poster.hidden=false;
        poster.className="adaptive-template-poster-image";
        restoreLocalizedImage(poster);
        frame.appendChild(poster);
      }
      const back=p.back;
      if(back){
        back.className="adaptive-template-poster-back";
        back.replaceChildren(icon("back"));
        back.setAttribute("aria-label",document.documentElement.lang==="en"?"Back":"Retour");
        back.setAttribute("title",document.documentElement.lang==="en"?"Back":"Retour");
        frame.appendChild(back);
      }
      const listen=p.controls.find(x=>x.id==="montre-hot");
      if(listen){
        listen.classList.remove("presentation-hot","res-hot");
        normalizeAdaptiveControl(listen);
        listen.classList.add("adaptive-primary","adaptive-template-poster-audio");
        listen.dataset.audioBinding="selected-format-voice";
        listen.dataset.audioFormat=state.format||"";
        listen.style.setProperty("position","absolute","important");
        listen.style.setProperty("inset","auto","important");
        listen.style.setProperty("top","72.5%","important");
        listen.style.setProperty("left","8%","important");
        listen.style.setProperty("right","8%","important");
        listen.style.setProperty("width","auto","important");
        listen.style.setProperty("height","11.8%","important");
        listen.replaceChildren(icon("audio"),text("span","Écouter","Listen"));
        frame.appendChild(listen);
      }
      const track=p.controls.find(x=>x.id==="montre-track");
      if(track){
        track.classList.add("adaptive-audio","adaptive-template-poster-track");
        normalizeAdaptiveControl(track);
        track.style.setProperty("position","absolute","important");
        track.style.setProperty("inset","auto","important");
        track.style.setProperty("top","72.5%","important");
        track.style.setProperty("left","8%","important");
        track.style.setProperty("right","8%","important");
        track.style.setProperty("width","auto","important");
        track.style.setProperty("height","11.8%","important");
        frame.appendChild(track);
      }
      const next=p.controls.find(x=>x.id==="montre-next");
      if(next){
        addAction(next,frame,"adaptive-secondary",{fr:"Suivant",en:"Next"});
        next.classList.add("adaptive-template-poster-next");
        next.style.setProperty("position","absolute","important");
        next.style.setProperty("inset","auto","important");
        next.style.setProperty("top","84.7%","important");
        next.style.setProperty("left","18%","important");
        next.style.setProperty("right","18%","important");
        next.style.setProperty("width","auto","important");
        next.style.setProperty("height","7%","important");
      }
      p.main.appendChild(frame);
    }
  }

  // Payment and result screens are explicit local simulations, never a payment
  // gateway. Keep every original button ID so native offline/network guards remain.
  const genericScreens=[
    {id:"s-abonnement",back:"abo-back",titleFr:"Choisis comment continuer",titleEn:"Choose how to continue",subFr:"Les Pass sont simulés localement pour les essais. Aucun paiement ni droit commercial n’est activé.",subEn:"Passes are local test simulations. No payment or commercial entitlement is activated.",audio:"abo-audio",track:"abo-track",actions:[["abo-next","Voir les Pass disponibles","View available passes","globe"],["abo-restart","Recommencer gratuitement","Start over for free","arrow"]]},
    {id:"s-payer",titleFr:"Activation de test",titleEn:"Test activation",subFr:"Simulation locale uniquement. Aucun paiement ne sera prélevé et aucun droit commercial n’est accordé.",subEn:"Local simulation only. No payment will be charged and no commercial rights are granted.",actions:[["pay-now","Simuler l’activation","Simulate activation","check"],["pay-later","Continuer sans Pass","Continue without a Pass","arrow"]],note:true},
    {id:"s-active-express",titleFr:"Pass Express de test activé",titleEn:"Test Express Pass activated",subFr:"Simulation locale temporaire — aucun paiement réel.",subEn:"Temporary local simulation — no real payment.",actions:[["active-mes-pubs","Continuer","Continue","arrow"]],note:true},
    {id:"s-active-pro",titleFr:"Pass PRO de test activé",titleEn:"Test PRO Pass activated",subFr:"Simulation locale temporaire — aucun paiement réel.",subEn:"Temporary local simulation — no real payment.",actions:[["active-mes-pubs-pro","Continuer","Continue","arrow"]],note:true},
    {id:"s-echec",titleFr:"Activation non confirmée",titleEn:"Activation not confirmed",subFr:"Tu peux réessayer ou continuer sans Pass. Aucune transaction réelle n’a eu lieu.",subEn:"You can retry or continue without a Pass. No real transaction occurred.",actions:[["echec-retry","Revoir les Pass simulés","Review simulated passes","arrow"],["echec-video","Recommencer ma vidéo gratuitement","Start my video over for free","camera"]],note:true},
    {id:"s-result-express",titleFr:"Ta publicité est prête !",titleEn:"Your ad is ready!",subFr:"Regarde le résultat. Si ça ne te plaît pas, tu peux recommencer gratuitement.",subEn:"Watch the result. If you don't like it, you can start over for free.",actions:[["resx-play","Lire l’aperçu privé","Play private preview","play"],["fin-abo","Détails du Pass","Pass details","clock"],["resx-whatsapp","Partager la vidéo","Share your video","arrow"],["resx-restart","Recommencer une nouvelle publicité","Start a new ad","camera"]]},
    {id:"s-result-pro",titleFr:"Ta publicité est prête !",titleEn:"Your ad is ready!",subFr:"Regarde le résultat. Si ça ne te plaît pas, tu peux recommencer gratuitement.",subEn:"Watch the result. If you don't like it, you can start over for free.",actions:[["resx-play-pro","Lire l’aperçu privé","Play private preview","play"],["fin-abo-pro","Détails du Pass","Pass details","clock"],["resx-whatsapp-pro","Partager la vidéo","Share your video","arrow"],["resx-restart-pro","Recommencer une nouvelle publicité","Start a new ad","camera"]]},
    {id:"s-fin-abo",titleFr:"Fin du Pass simulé",titleEn:"Simulated Pass ended",subFr:"Les vidéos restent privées sur cet appareil. L’enregistrement ou le partage reste une action volontaire.",subEn:"Videos stay private on this device. Saving or sharing remains an intentional action.",actions:[["finabo-whatsapp","Partager volontairement","Share when you choose","arrow"],["finabo-abo","Voir les Pass simulés","View simulated passes","clock"],["finabo-save","Enregistrer volontairement","Save when you choose","arrow"],["finabo-restart","Recommencer","Start over","camera"]]},
    {id:"s-no-network",titleFr:"Connexion Internet requise",titleEn:"Internet connection required",subFr:"La vérification réseau est faite avant toute sortie. Tes prises et ta session restent conservées.",subEn:"Network is checked before any output. Your takes and session are kept.",actions:[["nn-retry","Vérifier à nouveau","Check again","signal"]],note:true},
    {id:"s-loading",titleFr:"Préparation du montage",titleEn:"Preparing the edit",subFr:"La progression réelle est affichée par l’écran natif du moteur. Aucun pourcentage n’est simulé ici.",subEn:"Real progress is shown by the native render screen. No percentage is simulated here.",actions:[],note:true},
    {id:"s-result",titleFr:"Ta publicité est prête !",titleEn:"Your ad is ready!",subFr:"Regarde le résultat. Si ça ne te plaît pas, tu peux recommencer gratuitement.",subEn:"Watch the result. If you don't like it, you can start over for free.",actions:[["result-play","Lire l’aperçu privé","Play private preview","play"],["result-whatsapp","Partager sur WhatsApp","Share on WhatsApp","whatsapp"],["result-save","Enregistrer dans mon téléphone","Save to my phone","arrow"],["result-restart","Recommencer une nouvelle publicité · Gratuitement","Start a new ad · For free","camera"]]},
  ];
  genericScreens.forEach(cfg=>{
    const p=pageFor(cfg.id,cfg.titleFr,cfg.titleEn,cfg.subFr,cfg.subEn,cfg.back,{fr:"Essais locaux · aucun paiement",en:"Local tests · no payment"},cfg.id==="s-no-network"?"signal":cfg.id.includes("result")?"play":"lock"); if(!p)return;
    if(cfg.id==="s-result"){
      // The base result is an approved poster, not a generic result dashboard.
      // Keep that exact composition and put the existing native/Web actions on
      // the printed controls. Only the credit digit is live because its value
      // changes during a test session.
      p.page.classList.add("adaptive-result-poster-mode");
      p.header.hidden=true;
      p.footer.hidden=true;
      p.main.replaceChildren();
      p.main.className="adaptive-scroll adaptive-result-poster-viewport";
      const frame=document.createElement("section");
      frame.className="adaptive-result-poster-frame";
      frame.setAttribute("aria-label",document.documentElement.lang==="en"?"Ready video result":"Résultat vidéo prêt");
      const poster=p.stash.querySelector("img.result-img");
      if(poster){
        poster.hidden=false;
        poster.className="adaptive-result-poster-image";
        poster.dataset.imgFr="assets/images/video-result.webp?v=1796991940";
        poster.dataset.imgEn="assets/images/en/video-result-en.webp?v=1797190000";
        poster.dataset.altFr="Ta publicité est prête";
        poster.dataset.altEn="Your ad is ready";
        restoreLocalizedImage(poster);
        frame.appendChild(poster);
      }
      cfg.actions.forEach(([id,fr,en,iconName])=>{
        const button=p.controls.find((node)=>node.id===id);
        if(!button)return;
        button.className="adaptive-result-hotspot";
        button.replaceChildren(icon(iconName || "arrow"),text("span",fr,en,"adaptive-poster-action-label"));
        button.setAttribute("aria-label",document.documentElement.lang==="en"?en:fr);
        button.setAttribute("title",document.documentElement.lang==="en"?en:fr);
        frame.appendChild(button);
      });
      const credit=p.controls.find((node)=>node.id==="credit-digit");
      if(credit){
        credit.className="adaptive-result-credit";
        credit.hidden=true;
        credit.setAttribute("aria-label",document.documentElement.lang==="en"?"Gift credits remaining":"Crédits cadeaux restants");
        frame.appendChild(credit);
      }
      const toast=p.controls.find((node)=>node.id==="result-toast");
      if(toast)frame.appendChild(toast);
      p.main.appendChild(frame);
      poster?.addEventListener("load",refreshRestoCoverLayout);
      refreshRestoCoverLayout();
      return;
    }
    // Keep approved mockup screenshots stashed for reference only; the adaptive
    // result screens render live UI rather than displaying a flattened screen.
    const resultScreen=cfg.id.includes("result");
    const previewPlayId=resultScreen?cfg.actions.find(([id])=>id.includes("play"))?.[0]:null;
    if(resultScreen){
      p.main.querySelector(".adaptive-hero")?.remove();
      const preview=document.createElement("section"); preview.className="adaptive-result-preview";
      preview.setAttribute("aria-label",document.documentElement.lang==="en"?"Private video preview":"Aperçu vidéo privé");
      const frame=document.createElement("div"); frame.className="adaptive-result-preview-frame";
      frame.setAttribute("aria-hidden","true");
      const playControl=cfg.actions.find(([id])=>id.includes("play"));
      const playButton=playControl&&p.controls.find(x=>x.id===playControl[0]);
      if(playButton){
        playButton.className="adaptive-result-preview-play";
        playButton.replaceChildren(icon("play"),text("span",playControl[1],playControl[2]));
        frame.removeAttribute("aria-hidden");
        frame.appendChild(playButton);
      }
      preview.appendChild(frame);
      preview.appendChild(text("p","Aperçu privé de ta vidéo","Your private video preview","adaptive-result-preview-caption"));
      p.main.appendChild(preview);
    }
    if(cfg.id==="s-abonnement"){
      p.main.querySelector(".adaptive-hero")?.remove();
      const reminder=document.createElement("section"); reminder.className="adaptive-pass-reminder";
      reminder.append(icon("star"),text("strong","Tes 3 vidéos gratuites sont terminées !","Your 3 free videos are used up!"),text("span","Continue à créer tes vidéos avec le Pass adapté à ton activité.","Keep creating videos with a Pass that fits your business."));
      p.main.appendChild(reminder);
    }
    if(cfg.id==="s-result-express"||cfg.id==="s-result-pro"){
      const passInfo=cfg.id==="s-result-express"
        ? text("p","Pass Express · 6 opérations · 24 heures simulées","Express Pass · 6 operations · 24 simulated hours","adaptive-result-entitlement")
        : text("p","Pass PRO · opérations illimitées · 30 jours simulés","PRO Pass · unlimited operations · 30 simulated days","adaptive-result-entitlement");
      p.main.appendChild(passInfo);
    }
    if(cfg.note){const note=text("p","SIMULATION DE TEST · aucun paiement réel · aucun droit commercial","TEST SIMULATION · no real payment · no commercial rights","adaptive-test-note");p.main.appendChild(note);}
    if(cfg.audio){

      const audioButton=p.controls.find(x=>x.id===cfg.audio);
      if(audioButton){
        audioButton.classList.remove("presentation-hot", "res-hot");
        normalizeAdaptiveControl(audioButton);
        audioButton.classList.add("adaptive-secondary");
        audioButton.replaceChildren(icon("play"),text("span","Lire l’explication","Play the explanation"));
        p.footer.appendChild(audioButton);
      }
    }
    const actions=document.createElement("div"); actions.className="adaptive-list adaptive-result-actions";
    cfg.actions.forEach(([id,fr,en,iconName])=>{
      if(id===previewPlayId)return;
      const button=p.controls.find(x=>x.id===id); if(button)addCard(button,actions,{titleFr:fr,titleEn:en,icon:iconName});
    });
    if(cfg.id==="s-result-express"||cfg.id==="s-result-pro"){
      const saveId=cfg.id==="s-result-express"?"vitrine-save-express":"vitrine-save-pro";
      const attachNativeSave=()=>{
        const save=adaptiveQuery("#"+saveId);
        if(save&&!actions.contains(save))addCard(save,actions,{titleFr:"Enregistrer la vidéo",titleEn:"Save video",icon:"arrow"});
      };
      attachNativeSave();
      new MutationObserver(attachNativeSave).observe(p.screen,{childList:true,subtree:true});
    }
    p.main.appendChild(actions);
    if(cfg.id==="s-result"){
      const credit=p.controls.find(x=>x.id==="credit-digit");
      if(credit){
        const row=document.createElement("div"); row.className="adaptive-result-credit-row";
        const label=text("span","Crédits cadeaux restants","Gift credits remaining","adaptive-result-credit-label");
        credit.className="adaptive-credit"; credit.setAttribute("aria-label","Crédits cadeaux de test restants");
        row.append(label,credit); p.main.insertBefore(row,actions);
      }
    }
    p.controls.filter(x=>x.classList.contains("presentation-track")).forEach(track=>addTrack(track,p.main));
    p.controls.filter(x=>x.classList.contains("sector-toast")).forEach(node=>p.footer.appendChild(node));
  });

  // Country picker and test Pass choice use real responsive buttons, scroll and
  // live price values from the existing local pricing function.
  {
    const p=pageFor("s-pays","Choisis ton pays","Choose your country","Les prix affichés sont indicatifs et simulés pour les essais.","Displayed prices are indicative and simulated for testing.","pays-back",{fr:"Simulation de test",en:"Test simulation"},"globe");
    if(p){
      p.main.querySelector(".adaptive-hero")?.remove();
      const countryGroups=[
        {fr:"Afrique de l’Ouest · anglophone",en:"West Africa · English-speaking",ids:["NG","GH"]},
        {fr:"Afrique de l’Ouest · francophone",en:"West Africa · French-speaking",ids:["BJ","BF","CI","NE","SN","TG","ML"]},
        {fr:"Afrique centrale",en:"Central Africa",ids:["CM"]},
        {fr:"Afrique de l’Est",en:"East Africa",ids:["KE","RW","UG","TZ"]},
        {fr:"Afrique australe",en:"Southern Africa",ids:["ZA"]},
      ];
      countryGroups.forEach(group=>{
        const section=document.createElement("section");section.className="adaptive-country-region";
        section.appendChild(text("h2",group.fr,group.en,"adaptive-country-region-title"));
        const list=document.createElement("div");list.className="adaptive-list adaptive-country-list";
        group.ids.forEach(code=>{
          const btn=p.controls.find(x=>x.id===`pays-${code}`);
          if(btn)addCard(btn,list,{titleFr:btn.dataset.ariaFr,titleEn:btn.dataset.ariaEn,icon:"globe"});
        });
        section.appendChild(list);p.main.appendChild(section);
      });
    }
    const q=pageFor("s-abo-choix","Choisis un Pass de test","Choose a test Pass","Aucun paiement réel ni droit commercial n’est activé.","No real payment or commercial entitlement is activated.","ac-back",{fr:"Simulation locale",en:"Local simulation"},"star");
    if(q){
      q.main.querySelector(".adaptive-hero")?.remove();
      const summary=document.createElement("section"); summary.className="adaptive-pass-summary";
      summary.append(icon("star"),text("strong","Deux Pass de test, sans paiement","Two test Passes, no payment"),text("span","Express · 6 vidéos · 24 heures","Express · 6 videos · 24 hours"),text("span","PRO · vidéos illimitées · 30 jours","PRO · unlimited videos · 30 days"));
      q.main.appendChild(summary);
      const grid=document.createElement("div");grid.className="adaptive-list is-two-col";
      [["express","ac-audio-express","ac-choose-express","ac-track-express","prix-express","PASS EXPRESS","Express Pass","Durée simulée : 24 heures","Simulated duration: 24 hours","bolt"],["pro","ac-audio-pro","ac-choose-pro","ac-track-pro","prix-pro","PASS PRO","PRO Pass","Opérations illimitées, 30 jours simulés","Unlimited operations, 30 simulated days","star"]].forEach((row,index)=>{
        const [,audioId,chooseId,trackId,priceId,titleFr,titleEn,descFr,descEn,iconName]=row;
        const card=document.createElement("div");card.className="adaptive-option adaptive-pass-option";
        const iconWrap=document.createElement("span");iconWrap.className="adaptive-option-icon";iconWrap.appendChild(icon(iconName));card.appendChild(iconWrap);
        card.appendChild(text("strong",titleFr,titleEn,"adaptive-option-title"));
        card.appendChild(text("span",descFr,descEn,"adaptive-option-desc"));
        const price=q.controls.find(x=>x.id===priceId); if(price){price.removeAttribute("aria-hidden");card.appendChild(price);}
        const audio=q.controls.find(x=>x.id===audioId); if(audio){audio.className="adaptive-secondary";copy(audio,audio.dataset.ariaFr,audio.dataset.ariaEn);card.appendChild(audio);}
        const choose=q.controls.find(x=>x.id===chooseId); if(choose){choose.className="adaptive-primary";copy(choose,index===0?"Simuler le Pass Express":"Simuler le Pass PRO",index===0?"Simulate Express Pass":"Simulate PRO Pass");choose.appendChild(icon("arrow"));card.appendChild(choose);}
        grid.appendChild(card);
        addTrack(q.controls.find(x=>x.id===trackId),q.main);
      });
      q.main.appendChild(grid);
    }
  }

  // Keep the official orange speaker symbol on the pre-filming guide screen.
  // It is a meaningful illustration, not a placeholder for a presenter photo.

  // The pre-camera screen is the approved localized poster. Preserve its
  // composition and replace only its two printed zones with real controls.
  {
    const p=pageFor("s-film-intro","","","","","film-intro-back",null,null);
    if(p){
      p.page.classList.add("adaptive-film-poster-mode");
      p.header.hidden=true;
      p.footer.hidden=true;
      p.main.replaceChildren();
      p.main.className="adaptive-scroll adaptive-film-viewport";
      const frame=document.createElement("section");
      frame.className="adaptive-film-poster-frame";
      frame.setAttribute("aria-label",document.documentElement.lang==="en"?"Speak clearly in this scene":"Dans cette scène, parle fort");
      const poster=p.stash.querySelector("img.film-intro-img");
      if(poster){
        poster.hidden=false;
        poster.className="adaptive-film-poster-image";
        poster.dataset.imgFr="assets/images/scene-film-intro.webp?v=1796898080";
        poster.dataset.imgEn="assets/images/en/scene-film-intro-en.webp?v=1797190000";
        poster.dataset.altFr="Dans cette scène, parle fort !";
        poster.dataset.altEn="In this scene, speak up!";
        restoreLocalizedImage(poster);
        frame.appendChild(poster);
      }
      const back=p.controls.find((node)=>node.id==="film-intro-back");
      if(back){
        back.className="adaptive-film-poster-back";
        back.replaceChildren(icon("back"));
        back.setAttribute("aria-label",document.documentElement.lang==="en"?"Back":"Retour");
        frame.appendChild(back);
      }
      const start=p.controls.find((node)=>node.id==="film-intro-start");
      if(start){
        start.className="adaptive-film-poster-start";
        start.replaceChildren(icon("camera"),text("span","Commencer à filmer","Start filming","adaptive-poster-action-label"));
        start.setAttribute("aria-label",document.documentElement.lang==="en"?"Start filming":"Commencer à filmer");
        frame.appendChild(start);
      }
      p.main.appendChild(frame);
      poster?.addEventListener("load",refreshRestoCoverLayout);
      refreshRestoCoverLayout();
    }
  }

  function refreshBeautyPresentation() {
    const page=adaptiveQuery("#s-presentation-beaute");
    if(!page)return;
    const specialty=state.specialty||"coiffeur";
    const layout=page.querySelector(".adaptive-page");
    layout?.classList.remove("adaptive-beauty-secondary-poster");
    layout?.classList.add("adaptive-beauty-poster-mode");
    const header=page.querySelector(".adaptive-header"),footer=page.querySelector(".adaptive-footer");
    const main=page.querySelector(".adaptive-beauty-viewport");
    if(header)header.hidden=true;
    if(footer)footer.hidden=true;
    if(main){
      main.className="adaptive-beauty-viewport";
      // Coiffeur's approved reference is wider than a portrait phone viewport.
      // Use the same full-height, responsive composition as the other validated
      // beauty presentations. The foreground keeps its natural aspect ratio; only
      // the non-essential outer side margins are outside the safe viewport, while
      // the live controls cover the flattened controls at their responsive positions.
      main.classList.toggle("adaptive-beauty-coiffeur-cover",specialty==="coiffeur");
    }
    const posterLayout={
      coiffeur:{src:"assets/images/presentation-references/coiffeur-fr.webp",ratio:768/1376,back:[3.1,4.2,9.4,5.0],badge:[17.3,43.2,48.0,7.7],message:[47.0,46.5,51.5,28.0],audio:[75.7,7.8,84.5,10.4],next:[87.6,22.8,54.5,5.8]},
      // The flattened speech bubble overlaps the stylist's hands and clothing.
      // Cover it with the larger live card rather than inpainting the person.
      // Align the live Next control to the full flattened blue pill, not only
      // to the printed word. This prevents the old blue edge from showing.
      coiffeuse:{src:"assets/images/presentation-references/coiffeuse-fr.webp",ratio:1408/3040,back:[1.4,2.8,11.6,5.3],badge:[13.6,43.5,53.0,7.4],message:[49.0,46.0,54.0,27.8],audio:[76.5,2.2,96.0,12.2],next:[89.1,23.1,54.5,5.8]},
      estheticienne:{src:"assets/images/presentation-references/estheticienne-fr.webp",ratio:1408/3040,back:[1.4,2.8,11.6,5.3],badge:[13.2,43.8,53.2,7.3],message:[49.2,46.0,54.0,27.6],audio:[76.5,2.2,96.0,12.2],next:[89.1,23.1,54.5,5.8]}
    }[specialty]||null;
    const mascot=page.querySelector(".adaptive-beauty-mascot");
    const stage=page.querySelector(".adaptive-beauty-poster-frame");
    if(stage&&specialty==="coiffeur"){
      let coverMask=stage.querySelector(".adaptive-beauty-cover-mask");
      if(!coverMask){
        coverMask=document.createElement("div");
        coverMask.className="adaptive-beauty-cover-mask";
        ["badge","message","audio","next"].forEach(part=>{
          const piece=document.createElement("span");
          piece.dataset.coverPart=part;
          coverMask.appendChild(piece);
        });
        stage.appendChild(coverMask);
      }
    }else stage?.querySelector(".adaptive-beauty-cover-mask")?.remove();
    if(mascot&&posterLayout){
      mascot.dataset.imgFr=posterLayout.src;
      mascot.dataset.imgEn=posterLayout.src;
      mascot.dataset.altFr=specialty==="coiffeuse"?"Référence Coiffeuse choisie, avec la coiffeuse, sa cliente et le salon":specialty==="estheticienne"?"Référence Esthéticienne choisie, avec l’esthéticienne, sa cliente et le décor de soin":"Référence Coiffeur choisie, avec la mascotte et le décor du salon";
      mascot.dataset.altEn=specialty==="coiffeuse"?"Selected Hairdresser reference with stylist, client and salon":specialty==="estheticienne"?"Selected Esthetician reference with esthetician, client and treatment room":"Selected Hairdresser reference with mascot and salon setting";
      restoreLocalizedImage(mascot);
      setPosterEdgeSurface(main, mascot);
    }
    if(stage&&posterLayout){
      stage.style.setProperty("--poster-aspect",posterLayout.ratio);
      [["back",posterLayout.back],["badge",posterLayout.badge],["message",posterLayout.message],["audio",posterLayout.audio],["next",posterLayout.next]].forEach(([name,[top,left,width,height]])=>{
        stage.style.setProperty(`--${name}-top`,`${top}%`);
        stage.style.setProperty(`--${name}-left`,`${left}%`);
        stage.style.setProperty(`--${name}-width`,`${width}%`);
        stage.style.setProperty(`--${name}-height`,`${height}%`);
      });
    }
    const english=document.documentElement.lang==="en";
    const badge=page.querySelector(".adaptive-presentation-badge");
    const isEsthetic=specialty==="estheticienne";
    if(badge)badge.replaceChildren(icon(isEsthetic?"beauty":"scissors"),text("span",isEsthetic?"Esthétique":"Coiffure",isEsthetic?"Beauty":"Hairdressing"));
    const message=page.querySelector(".adaptive-presentation-message");
    if(message)message.replaceChildren(
      icon("growth"),
      text("span","Fais connaître tes services","Show your services"),
      text("span","et attire plus","and attract more"),
      text("strong","de clients !","customers!")
    );
    if(stage)stage.setAttribute("aria-label",english?"Hair and beauty presentation":"Présentation coiffure et beauté");
    const back=page.querySelector("#beaute-pres-back"),audio=page.querySelector("#beaute-pres-hot"),track=page.querySelector("#beaute-pres-track"),next=page.querySelector("#beaute-pres-next");
    const audioSlot=page.querySelector(".adaptive-beauty-audio-slot");
    if(back&&stage){back.className="adaptive-back adaptive-beauty-back";stage.appendChild(back);}
    if(audio&&audioSlot){normalizeAdaptiveControl(audio);audio.style.setProperty("position","absolute","important");audio.style.removeProperty("inset");audio.style.removeProperty("width");audio.style.removeProperty("height");audio.style.removeProperty("margin");audioSlot.appendChild(audio);}
    if(track&&audioSlot){track.closest(".adaptive-audio-slot")?.remove();normalizeAdaptiveControl(track);track.classList.add("adaptive-audio");track.style.setProperty("position","absolute","important");track.style.setProperty("inset","0","important");track.style.setProperty("width","100%","important");track.style.setProperty("height","100%","important");audioSlot.appendChild(track);}
    if(next&&stage){
      next.classList.toggle("adaptive-beauty-blue-next",specialty!=="coiffeur");
      addAction(next,stage,"adaptive-secondary",{fr:"Suivant",en:"Next"});
      next.style.setProperty("position","absolute","important");
      next.style.removeProperty("left");
      next.style.removeProperty("right");
      next.style.removeProperty("top");
      next.style.removeProperty("width");
      next.style.removeProperty("height");
      next.style.removeProperty("margin");
    }
  }

  function refreshCopy() {
    adaptiveQueryAll('[data-adaptive-key]').forEach(el=>{el.innerHTML=translate(el.dataset.adaptiveKey);});
    adaptiveQueryAll('[data-adaptive-fr]').forEach(el=>{el.textContent=document.documentElement.lang==="en"?el.dataset.adaptiveEn:el.dataset.adaptiveFr;});
    const english=document.documentElement.lang==="en";
    adaptiveQueryAll("#s-formats-beaute [data-beauty-audio-format]").forEach(button=>{
      const playing=button.getAttribute("aria-pressed")==="true",label=button.children[1];
      if(label)label.textContent=playing?"Pause":(english?"Play":"Lire");
      button.setAttribute("aria-label",playing?(english?"Pause explanation":"Mettre en pause"):(english?"Play the explanation":"Lire les explications"));
    });
    adaptiveQueryAll(".adaptive-showcase-card").forEach(el=>el.setAttribute("aria-label",english?el.dataset.showcaseAriaEn:el.dataset.showcaseAriaFr));
    adaptiveQueryAll("#s-presentation-commerce #com-pres-hot, #s-presentation-resto #resto-pres-hot").forEach(button=>button.setAttribute("aria-label",english?"Listen to the explanations":"Écouter les explications"));
    const beautyPresentationAudio=adaptiveQuery("#s-presentation-beaute #beaute-pres-hot");
    if(beautyPresentationAudio)beautyPresentationAudio.setAttribute("aria-label",english?"Listen to the explanations":"Écouter les explications");
    adaptiveQueryAll(".adaptive-option-photo").forEach(el=>el.setAttribute("aria-label",english?el.dataset.photoAltEn:el.dataset.photoAltFr));
    [
      "#s-intro .adaptive-intro-poster-image",
      "#s-presentation-commerce .adaptive-commerce-poster-image",
      "#s-presentation-resto .adaptive-resto-poster-image",
      "#s-formats-resto .adaptive-resto-formats-image",
      "#s-film-intro .adaptive-film-poster-image",
      "#s-result .adaptive-result-poster-image",
      "#s-montre .adaptive-template-poster-image",
    ].forEach((selector) => {
      const image = adaptiveQuery(selector);
      if (image) restoreLocalizedImage(image);
    });
    const introImage=adaptiveQuery("#s-intro .adaptive-official-intro-art img");
    if(introImage)restoreLocalizedImage(introImage);
    refreshBeautyPresentation();
    refreshRestoCoverLayout();
    const montrePoster=adaptiveQuery("#s-montre .adaptive-template-poster-image");
    const templatePresenter=adaptiveQuery("#s-montre .adaptive-template-presenter");
    if(templatePresenter)templatePresenter.alt=english?templatePresenter.dataset.altEn:templatePresenter.dataset.altFr;
    const introAudio=adaptiveQuery("#s-intro #pres-hot-audio");
    if(introAudio)introAudio.setAttribute("aria-label",document.documentElement.lang==="en"?"Play the presentation":"Lire la présentation");
    const introNext=adaptiveQuery("#s-intro #intro-next");
    if(introNext)introNext.setAttribute("aria-label",document.documentElement.lang==="en"?"Next":"Suivant");
    // Keep the selected beauty specialty visible in its category pill and
    // swap each example crop to the corresponding barber/hairdresser/esthetician scene.
    const specialtyFr={coiffeur:"Coiffeur",coiffeuse:"Coiffeuse",estheticienne:"Esthéticienne"};
    const specialtyEn={coiffeur:"Barber",coiffeuse:"Hairdresser",estheticienne:"Beautician"};
    const selected=state.specialty||"coiffeur";
    adaptiveQueryAll("#s-presentation-beaute .adaptive-category-banner span, #s-formats-beaute .adaptive-category-banner span").forEach(beautyBanner=>copy(beautyBanner,specialtyFr[selected],specialtyEn[selected]));
    adaptiveQueryAll("#s-presentation-beaute .adaptive-showcase-photo").forEach(photo=>{
      const source=photo.dataset[`photo${selected[0].toUpperCase()}${selected.slice(1)}`];
      if(source)photo.style.backgroundImage=`url(\"${source}\")`;
    });
    adaptiveQueryAll("#s-formats-beaute .adaptive-option-photo").forEach(photo=>{
      const source=photo.dataset[`photo${selected[0].toUpperCase()}${selected.slice(1)}`];
      if(source){photo.style.backgroundImage=`url(\"${source}\")`;photo.setAttribute("aria-label",english?"Matching beauty example":"Exemple adapté à la spécialité");}
    });
    const montreListen=adaptiveQuery("#s-montre #montre-hot");
    if(montreListen){
      // The visual control stays common; this explicit binding is the only
      // variable part and is resolved by the native audio module at tap time.
      montreListen.dataset.audioBinding="selected-format-voice";
      montreListen.dataset.audioFormat=state.format||"";
      montreListen.setAttribute("aria-label",english?"Play instruction":"Lire la consigne");
    }
    const montre=adaptiveQuery("#s-montre .adaptive-message");
    if(montre){
      const key=`formats.${state.format}.title`;
      const label=translate(key).replace(/<[^>]*>/g,"");
      montre.textContent=(document.documentElement.lang==="en"?"Selected format: ":"Ton gabarit : ")+label;
    }
  }
  let restoResizeFrame=0;
  window.addEventListener("resize",()=>{
    cancelAnimationFrame(restoResizeFrame);
    restoResizeFrame=requestAnimationFrame(refreshRestoCoverLayout);
  });
  refreshCopy();
  new MutationObserver((records)=>{
    if(records.some(r=>r.attributeName==="lang"))refreshCopy();
    if(records.some(r=>r.attributeName==="class"))refreshCopy();
  }).observe(document.documentElement,{attributes:true,attributeFilter:["lang"]});
  adaptiveQueryAll(".screen").forEach(screen=>new MutationObserver(()=>{refreshCopy();refreshRestoCoverLayout();}).observe(screen,{attributes:true,attributeFilter:["class"]}));
})();
