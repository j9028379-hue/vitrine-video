(function () {
  "use strict";
  const ui = window.__vitrineOfficial;
  if (!ui) return;
  const { state, translate } = ui;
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
    const source = document.documentElement.lang === "en" ? photo.dataset.photoEn : photo.dataset.photoFr;
    photo.style.backgroundImage = `url("${source}")`;
    photo.style.backgroundSize = photo.dataset.photoSize;
    photo.style.backgroundPosition = photo.dataset.photoPosition;
  }
  const icon = (kind) => {
    const paths = {
      shop: '<path d="M4 10v10h16V10M3 7l2-4h14l2 4M3 7a3 3 0 0 0 6 0 3 3 0 0 0 6 0 3 3 0 0 0 6 0M9 20v-6h6v6"/>',
      beauty: '<circle cx="12" cy="12" r="8.5"/><path d="M8 15l8-8M9 7l8 8M7 9l8 8"/>',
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
    controls.filter((node) => node.matches("img,audio")).forEach((node) => stash.appendChild(node));
    controls.filter((node) => node.matches(".sector-toast")).forEach((node) => main.appendChild(node));
    screen.replaceChildren(page, stash);
    page.append(main, footer);
    return content;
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
  function addAction(node, parent, style = "adaptive-primary", label) {
    if (!node) return null;
    node.className = `${node.className || ""} ${style}`.trim();
    if (label) copy(node, label.fr, label.en);
    else {
      const fr = node.dataset.ariaFr || node.getAttribute("aria-label") || "Continuer";
      const en = node.dataset.ariaEn || fr;
      copy(node, fr, en);
    }
    node.appendChild(icon("arrow"));
    parent.appendChild(node);
    return node;
  }
  function addCard(node, parent, opts = {}) {
    if (!node) return;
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
    track.style.removeProperty("left");
    track.style.removeProperty("right");
    track.style.removeProperty("top");
    track.style.removeProperty("height");
    parent.appendChild(track);
  }
  function formatOption(node, key, code, iconName) {
    addCard(node, node.parentElement, { titleKey: `formats.${key}.title`, descKey: `formats.${key}.desc`, code, icon: iconName });
  }

  // Rebuild the official welcome presentation from its approved illustration
  // crop, live copy, audio button, native transport, and Continue action.
  {
    const p = pageFor("s-intro", "", "", "", "", "intro-back", null, null);
    if (p) {
      p.page.classList.add("adaptive-official-intro");
      p.footer.remove();
      p.heading.textContent = "";
      copy(p.heading, "Écoute d’abord la présentation", "Listen to the presentation first");
      const hero = document.createElement("figure");
      hero.className = "adaptive-official-intro-art";
      const image = document.createElement("img");
      image.src = "assets/images/adaptive-crops/intro-illustration-fr.webp";
      image.dataset.imgFr = "assets/images/adaptive-crops/intro-illustration-fr.webp";
      image.dataset.imgEn = "assets/images/adaptive-crops/intro-illustration-en.webp";
      image.alt = "";
      image.setAttribute("aria-hidden", "true");
      image.loading = "eager";
      hero.appendChild(image);
      p.main.insertBefore(hero, p.heading);
      const sub = text("p", "En 1 minute, découvre comment VITRINE VIDÉO peut t’aider.", "In one minute, discover how VITRINE VIDÉO can help you.", "adaptive-subtitle adaptive-official-intro-subtitle");
      p.main.insertBefore(sub, p.heading.nextSibling);
      const audio = p.controls.find((x) => x.id === "pres-hot-audio");
      if (audio) {
        audio.classList.add("adaptive-secondary", "adaptive-official-audio");
        audio.setAttribute("aria-label", document.documentElement.lang === "en" ? "Listen to the audio" : "Écouter l’audio");
        audio.replaceChildren(icon("play"), text("span", "Écouter l’audio", "Listen to the audio"));
        p.main.appendChild(audio);
      }
      addTrack(p.controls.find((x) => x.id === "pres-track"), p.main);
      const next = p.controls.find((x) => x.id === "intro-next");
      if (next) {
        next.setAttribute("aria-label", document.documentElement.lang === "en" ? "Next" : "Suivant");
        next.replaceChildren(text("span", "Suivant", "Next"), icon("arrow"));
        next.classList.add("adaptive-primary", "adaptive-official-next");
        p.main.appendChild(next);
      }
    }
  }

  // Sector picker, beauty specialty and template choices: native card layout,
  // preserving the existing click listeners and package-selection callbacks.
  {
    const p = pageFor("s-sector", "", "", "Pour obtenir des modèles vidéo adaptés à ton métier.", "To get video templates tailored to your trade.", "sector-back", { fr:"Ton activité principale", en:"Your main activity" });
    if (p) {
      p.heading.dataset.adaptiveKey = "sector.title"; p.heading.innerHTML = translate("sector.title");
      const sub = p.main.querySelector(".adaptive-subtitle");
      sub.dataset.adaptiveKey = "sector.sub"; sub.innerHTML = translate("sector.sub");
      const list = document.createElement("div"); list.className = "adaptive-list";
      const options = [
        ["commerce","sector.commerce.title","sector.commerce.desc","shop"],
        ["beaute","sector.beaute.title","sector.beaute.desc","beauty"],
        ["resto","sector.resto.title","sector.resto.desc","food"],
      ];
      const industryPhotos={commerce:"assets/images/commerce.webp",beaute:"assets/images/coiffure.webp",resto:"assets/images/resto.webp"};
      options.forEach(([key,titleKey,descKey,iconName]) => addCard(p.controls.find(x=>x.dataset.sec===key),list,{titleKey,descKey,image:{fr:industryPhotos[key],en:industryPhotos[key],size:"cover",altFr:translate(titleKey),altEn:translate(titleKey)}}));
      p.main.appendChild(list);
    }
    const sp = pageFor("s-specialty", "", "", "Choisissez votre activité pour voir les exemples adaptés.", "Choose your activity to see adapted examples.", "specialty-back", { fr:"Beauté & Coiffure", en:"Hair & Beauty" });
    if (sp) {
      sp.heading.dataset.adaptiveKey="specialty.title"; sp.heading.innerHTML=translate("specialty.title");
      const sub=sp.main.querySelector(".adaptive-subtitle"); sub.dataset.adaptiveKey="specialty.sub"; sub.innerHTML=translate("specialty.sub");
      const list=document.createElement("div"); list.className="adaptive-list";
      [["coiffeur","specialty.coiffeur.name","specialty.coiffeur.sub","assets/images/specialty-coiffeur.webp"],["coiffeuse","specialty.coiffeuse.name","specialty.coiffeuse.sub","assets/images/specialty-coiffeuse.webp"],["estheticienne","specialty.estheticienne.name","specialty.estheticienne.sub","assets/images/specialty-estheticienne.webp"]].forEach(([value,titleKey,descKey,photo])=>addCard(sp.controls.find(x=>x.dataset.specialty===value),list,{titleKey,descKey,image:{fr:photo,en:photo,size:"cover",altFr:translate(titleKey),altEn:translate(titleKey)}}));
      sp.main.appendChild(list);
    }
    const config = [
      ["s-formats-commerce","com-formats-back","t","formats.t1","formats.t1","formats.t2","formats.t3","formats.t4"],
      ["s-formats-resto","resto-formats-back","r","formats.r1","formats.r1","formats.r2","formats.r3","formats.r4"],
      ["s-formats-beaute","beaute-fmt-back","b","formats.b1","formats.b1","formats.b2",null,"formats.b4"],
    ];
    config.forEach(([id,back,prefix,...keys])=>{
      const title=id.endsWith("beaute")?"Choisis ton gabarit beauté":"Des vidéos simples pour te donner plus de clients !";
      const titleEn=id.endsWith("beaute")?"Choose your beauty template":"Simple videos to get more customers!";
      const p=pageFor(id,title,titleEn,"Choisis le format vidéo adapté à ton activité.","Choose the video format that fits your business.",back,{fr:"Gabarits vidéo",en:"Video templates"});
      if(!p)return;
      const list=document.createElement("div"); list.className="adaptive-list";
      const keyByCode={t1:"t1",t2:"t2",t3:"t3",t4:"t4",r1:"r1",r2:"r2",r3:"r3",r4:"r4",b1:"b1",b2:"b2",b4:"b4"};
      const cropByCode={
        t1:"assets/images/adaptive-crops/commerce-1.webp",t2:"assets/images/adaptive-crops/commerce-2.webp",t3:"assets/images/adaptive-crops/commerce-3.webp",t4:"assets/images/adaptive-crops/commerce-4.webp",
        r1:"assets/images/adaptive-crops/resto-1.webp",r2:"assets/images/adaptive-crops/resto-2.webp",r3:"assets/images/adaptive-crops/resto-3.webp",r4:"assets/images/adaptive-crops/resto-4.webp",
        b1:"assets/images/adaptive-crops/beauty-1.webp",b2:"assets/images/adaptive-crops/beauty-2.webp",b4:"assets/images/adaptive-crops/beauty-3.webp",
      };
      p.controls.filter(x=>x.dataset.format).forEach(btn=>{
        const code=btn.dataset.format; const subKey=keyByCode[code];
        const title = translate(`formats.${subKey}.title`);
        addCard(btn,list,{titleKey:`formats.${subKey}.title`,descKey:`formats.${subKey}.desc`,code:code.toUpperCase(),image:{fr:cropByCode[code],en:cropByCode[code],size:"cover",altFr:title,altEn:title}});
      });
      p.main.appendChild(list);
    });
  }

  // Industry pages retain the full reference mockup artwork beneath the
  // interactive reconstructed choices, alongside the original audio actions.
  [
    {id:"s-presentation-commerce",back:"com-back",audio:"com-pres-hot",track:"com-track",next:"com-next",fr:"Commerce général",en:"General retail",subFr:"Découvre les idées vidéo adaptées à ta boutique.",subEn:"Explore video ideas tailored to your shop."},
    {id:"s-presentation-resto",back:"resto-back",audio:"resto-pres-hot",track:"resto-track",next:"resto-next",fr:"Restauration",en:"Food & restaurants",subFr:"Mets tes plats et ton savoir-faire en valeur.",subEn:"Showcase your dishes and your craft."},
    {id:"s-presentation-beaute",back:"beaute-pres-back",audio:"beaute-pres-hot",track:"beaute-pres-track",next:"beaute-pres-next",fr:"Coiffure & Beauté",en:"Hair & Beauty",subFr:"Découvre des idées adaptées à ton activité.",subEn:"Explore ideas tailored to your activity."},
  ].forEach(cfg=>{
    const p=pageFor(cfg.id,cfg.fr,cfg.en,cfg.subFr,cfg.subEn,cfg.back,null,null); if(!p)return;
    const image=p.stash.querySelector("img.presentation-img");
    if(image) showHeroImage(p,image,cfg.id==="s-presentation-beaute"?"center 17%":"center 45%");
    const audio=p.controls.find(x=>x.id===cfg.audio);
    if(audio){audio.classList.add("adaptive-primary"); const label=text("span",audio.dataset.ariaFr,audio.dataset.ariaEn); audio.replaceChildren(icon("play"),label); p.footer.appendChild(audio);}
    addTrack(p.controls.find(x=>x.id===cfg.track),p.footer);
    const next=p.controls.find(x=>x.id===cfg.next); if(next)addAction(next,p.footer,"adaptive-secondary",{fr:"Continuer",en:"Continue"});
  });

  // The watch/example step has the selected template name, guide VO controls,
  // and a visible Continue button instead of a poster with touch zones.
  {
    const p=pageFor("s-montre","Prévisualise ton gabarit","Preview your video format","Écoute le conseil avant de répondre aux questions.","Listen to the guide before answering the questions.","montre-back",{fr:"Étape de préparation",en:"Get ready"},"play");
    if(p){
      const label=text("div","Ton format vidéo","Your video format","adaptive-message");
      p.main.insertBefore(label,p.main.querySelector(".adaptive-hero"));
      const listen=p.controls.find(x=>x.id==="montre-hot"); if(listen){listen.classList.add("adaptive-primary");listen.replaceChildren(icon("play"),text("span","Écouter le conseil","Listen to the guide"));p.footer.appendChild(listen);}
      addTrack(p.controls.find(x=>x.id==="montre-track"),p.footer);
      const next=p.controls.find(x=>x.id==="montre-next"); if(next)addAction(next,p.footer,"adaptive-secondary",{fr:"Continuer vers les questions",en:"Continue to the questions"});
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
    {id:"s-result-express",titleFr:"Ta vidéo est prête",titleEn:"Your video is ready",subFr:"L’aperçu privé réel s’ouvre après la réussite confirmée du montage.",subEn:"The real private preview opens after the render is confirmed successful.",actions:[["resx-play","Lire l’aperçu privé","Play private preview","play"],["fin-abo","Détails du Pass","Pass details","clock"],["resx-whatsapp","Partager volontairement","Share when you choose","arrow"],["resx-restart","Créer une autre vidéo","Create another video","camera"]]},
    {id:"s-result-pro",titleFr:"Ta vidéo est prête",titleEn:"Your video is ready",subFr:"L’aperçu privé réel s’ouvre après la réussite confirmée du montage.",subEn:"The real private preview opens after the render is confirmed successful.",actions:[["resx-play-pro","Lire l’aperçu privé","Play private preview","play"],["fin-abo-pro","Détails du Pass","Pass details","clock"],["resx-whatsapp-pro","Partager volontairement","Share when you choose","arrow"],["resx-restart-pro","Créer une autre vidéo","Create another video","camera"]]},
    {id:"s-fin-abo",titleFr:"Fin du Pass simulé",titleEn:"Simulated Pass ended",subFr:"Les vidéos restent privées sur cet appareil. L’enregistrement ou le partage reste une action volontaire.",subEn:"Videos stay private on this device. Saving or sharing remains an intentional action.",actions:[["finabo-whatsapp","Partager volontairement","Share when you choose","arrow"],["finabo-abo","Voir les Pass simulés","View simulated passes","clock"],["finabo-save","Enregistrer volontairement","Save when you choose","arrow"],["finabo-restart","Recommencer","Start over","camera"]]},
    {id:"s-no-network",titleFr:"Connexion Internet requise",titleEn:"Internet connection required",subFr:"La vérification réseau est faite avant toute sortie. Tes prises et ta session restent conservées.",subEn:"Network is checked before any output. Your takes and session are kept.",actions:[["nn-retry","Vérifier à nouveau","Check again","signal"]],note:true},
    {id:"s-loading",titleFr:"Préparation du montage",titleEn:"Preparing the edit",subFr:"La progression réelle est affichée par l’écran natif du moteur. Aucun pourcentage n’est simulé ici.",subEn:"Real progress is shown by the native render screen. No percentage is simulated here.",actions:[],note:true},
    {id:"s-result",titleFr:"Aperçu privé",titleEn:"Private preview",subFr:"La lecture réelle est disponible après validation du montage. L’enregistrement et le partage sont toujours volontaires.",subEn:"Real playback is available after the render is confirmed. Saving and sharing are always voluntary.",actions:[["result-play","Lire l’aperçu","Play preview","play"],["result-whatsapp","Partager volontairement","Share when you choose","arrow"],["result-save","Enregistrer volontairement","Save when you choose","arrow"],["result-restart","Créer une autre vidéo","Create another video","camera"]]},
  ];
  genericScreens.forEach(cfg=>{
    const p=pageFor(cfg.id,cfg.titleFr,cfg.titleEn,cfg.subFr,cfg.subEn,cfg.back,{fr:"Essais locaux · aucun paiement",en:"Local tests · no payment"},cfg.id==="s-no-network"?"signal":cfg.id.includes("result")?"play":"lock"); if(!p)return;
    if(cfg.id!=="s-loading") showHeroImage(p,p.stash.querySelector("img.result-img, img.load-img"),cfg.id.includes("result")?"center 50%":"center 38%");
    if(cfg.note){const note=text("p","SIMULATION DE TEST · aucun paiement réel · aucun droit commercial","TEST SIMULATION · no real payment · no commercial rights","adaptive-test-note");p.main.appendChild(note);}
    if(cfg.audio){
      const audioButton=p.controls.find(x=>x.id===cfg.audio);
      if(audioButton){
        audioButton.classList.add("adaptive-secondary");
        audioButton.replaceChildren(icon("play"),text("span","Écouter l’audio","Listen to the audio"));
        p.footer.appendChild(audioButton);
      }
    }
    const actions=document.createElement("div"); actions.className="adaptive-list adaptive-result-actions";
    cfg.actions.forEach(([id,fr,en,iconName])=>{
      const button=p.controls.find(x=>x.id===id); if(button)addCard(button,actions,{titleFr:fr,titleEn:en,icon:iconName});
    });
    p.main.appendChild(actions);
    if(cfg.id==="s-result"){
      const credit=p.controls.find(x=>x.id==="credit-digit");
      if(credit){credit.className="adaptive-credit";credit.setAttribute("aria-label","Crédits de test");p.main.insertBefore(credit,actions);}
    }
    p.controls.filter(x=>x.classList.contains("presentation-track")).forEach(track=>addTrack(track,p.main));
    p.controls.filter(x=>x.classList.contains("sector-toast")).forEach(node=>p.footer.appendChild(node));
  });

  // Country picker and test Pass choice use real responsive buttons, scroll and
  // live price values from the existing local pricing function.
  {
    const p=pageFor("s-pays","Choisis ton pays","Choose your country","Les prix affichés sont indicatifs et simulés pour les essais.","Displayed prices are indicative and simulated for testing.","pays-back",{fr:"Simulation de test",en:"Test simulation"},"globe");
    if(p){showHeroImage(p,p.stash.querySelector("img.load-img"),"center 48%");const list=document.createElement("div");list.className="adaptive-list adaptive-country-list";p.controls.filter(x=>x.classList.contains("pays-hot")).forEach(btn=>addCard(btn,list,{titleFr:btn.dataset.ariaFr,titleEn:btn.dataset.ariaEn,icon:"globe"}));p.main.appendChild(list);}
    const q=pageFor("s-abo-choix","Choisis un Pass de test","Choose a test Pass","Aucun paiement réel ni droit commercial n’est activé.","No real payment or commercial entitlement is activated.","ac-back",{fr:"Simulation locale",en:"Local simulation"},"star");
    if(q){
      showHeroImage(q,q.stash.querySelector("img.load-img"),"center 42%");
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

  // Payment choice explicitly remains a test-only local simulation.
  {
    const p=pageFor("s-film-intro","Dans cette scène, parle fort !","Speak clearly in this scene!","Quand tu es prêt·e, lance la vraie caméra. Tes prises seront conservées si tu reviens en arrière.","When ready, start the real camera. Your takes are kept if you go back.","film-intro-back",{fr:"Préparation de la scène",en:"Scene setup"},"camera");
    if(p){const start=p.controls.find(x=>x.id==="film-intro-start");if(start)addAction(start,p.footer,"adaptive-primary",{fr:"Commencer à filmer",en:"Start filming"});}
  }

  function refreshCopy() {
    adaptiveQueryAll('[data-adaptive-key]').forEach(el=>{el.innerHTML=translate(el.dataset.adaptiveKey);});
    adaptiveQueryAll('[data-adaptive-fr]').forEach(el=>{el.textContent=document.documentElement.lang==="en"?el.dataset.adaptiveEn:el.dataset.adaptiveFr;});
    const introImage=adaptiveQuery("#s-intro .adaptive-official-intro-art img");
    if(introImage)restoreLocalizedImage(introImage);
    const introAudio=adaptiveQuery("#s-intro #pres-hot-audio");
    if(introAudio)introAudio.setAttribute("aria-label",document.documentElement.lang==="en"?"Listen to the audio":"Écouter l’audio");
    const introNext=adaptiveQuery("#s-intro #intro-next");
    if(introNext)introNext.setAttribute("aria-label",document.documentElement.lang==="en"?"Next":"Suivant");
    // The selected specialty and format are reflected in the presentation header.
    const presentation=adaptiveQuery("#s-presentation-beaute .adaptive-title");
    if(presentation){
      const en=document.documentElement.lang==="en";
      const names={coiffeur:en?"Barber":"Coiffeur",coiffeuse:en?"Hair stylist":"Coiffeuse",estheticienne:en?"Beautician":"Esthéticienne"};
      presentation.textContent=`${en?"Hair & Beauty":"Beauté & Coiffure"} · ${names[state.specialty]||names.coiffeur}`;
    }
    const montre=adaptiveQuery("#s-montre .adaptive-message");
    if(montre){
      const key=`formats.${state.format}.title`;
      const label=translate(key).replace(/<[^>]*>/g,"");
      montre.textContent=(document.documentElement.lang==="en"?"Selected format: ":"Ton gabarit : ")+label;
    }
  }
  refreshCopy();
  new MutationObserver((records)=>{
    if(records.some(r=>r.attributeName==="lang"))refreshCopy();
    if(records.some(r=>r.attributeName==="class"))refreshCopy();
  }).observe(document.documentElement,{attributes:true,attributeFilter:["lang"]});
  adaptiveQueryAll(".screen").forEach(screen=>new MutationObserver(refreshCopy).observe(screen,{attributes:true,attributeFilter:["class"]}));
})();
