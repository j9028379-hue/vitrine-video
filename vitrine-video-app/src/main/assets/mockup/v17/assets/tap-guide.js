/* Guidage tactile de la maquette — aucune lecture audio n'est créée ici. */
(() => {
  'use strict';
  if (window.__vitrineTapGuideController) return;

  const audioSelector = '#listen, #presentation-listen, #guide-audio-toggle, #recap-button, [data-audio], .audio-card .listen, .vv-listen';
  const choiceSelector = '.vv-choose, .choose, .language, [data-choice], [data-action="share"], [data-action="save"]';
  const countrySelector = '.country, [data-country]';
  const startSelector = '#film-intro-start, #flow-start, [data-action="start-filming"]';
  const nextSelector = '#presentation-next, #flow-next, #next, .next, .vv-next, #guide-intro-next, #questions-submit, [data-action="next"], [data-action="continue"], [data-action="retry"], [data-action="plans"], form button[type="submit"]';
  const targetSelector = `${choiceSelector}, ${countrySelector}, ${startSelector}, ${nextSelector}`;
  const guideTemplate = document.createElement('div');
  guideTemplate.className = 'vv-tap-guide';
  guideTemplate.setAttribute('aria-hidden', 'true');
  guideTemplate.innerHTML = '<svg class="vv-tap-hand" viewBox="0 0 32 38" aria-hidden="true"><path d="M10 3a3 3 0 0 1 6 0v13a2.5 2.5 0 0 1 5 1 2.5 2.5 0 0 1 5 1.5 2.5 2.5 0 0 1 5 1.5V27c0 6-4 10-10 10h-3c-4 0-6-2-8-5l-7-10c-2-3 1.5-6 4-3.5l3 3.5Z" fill="#fff" stroke="#06174f" stroke-width="1.8" stroke-linejoin="round"/></svg><span class="vv-tap-wave"></span>';
  const guides = new Map();

  let activeButton = null;
  let dismissed = false;
  let dismissedButton = null;
  let audioInteraction = false;
  let pointerTap = false;
  let pageActive = true;
  let syncQueued = false;
  let scrolling = false;
  let scrollTimer = null;

  function visible(element) {
    if (!element || element.disabled || element.hidden || element.closest('[hidden]')) return false;
    const style = getComputedStyle(element);
    if (style.display === 'none' || style.visibility === 'hidden') return false;
    const rect = element.getBoundingClientRect();
    return rect.width > 0 && rect.height > 0;
  }

  function handWidth() {
    return Math.max(34, Math.min(48, window.innerWidth * 0.10));
  }

  function resultGuideZone(button) {
    if (!button.closest('#result-screen') ||
        !button.matches('[data-action="share"], [data-action="save"]')) return null;
    const zone = button.querySelector('.action-guide-zone');
    if (!zone) return null;
    const buttonRect = button.getBoundingClientRect();
    const rect = zone.getBoundingClientRect();
    // Some non-visual DOM harnesses do not lay out the empty zone. Fall back
    // to the button rather than losing its guide.
    if (rect.width <= 0 || rect.height <= 0 ||
        rect.left < buttonRect.left - 1 || rect.right > buttonRect.right + 1 ||
        rect.top < buttonRect.top - 1 || rect.bottom > buttonRect.bottom + 1) return null;
    return rect;
  }

  function guideAnchor(button) {
    return resultGuideZone(button) || button.getBoundingClientRect();
  }

  function guideFinger(button, rect) {
    if (resultGuideZone(button)) {
      // Keep the complete hand inside the reserved right-hand zone, including
      // the press animation's small translation.
      return { x: rect.left + rect.width / 2, y: rect.top + Math.min(14, rect.height * 0.22) };
    }
    return { x: rect.left + rect.width / 2, y: rect.top + rect.height / 2 };
  }

  function inViewport(element) {
    if (!visible(element)) return false;
    const rect = element.getBoundingClientRect();
    const width = window.innerWidth;
    const height = window.innerHeight;
    if (!width || !height) return false;
    const tolerance = 1;
    const hand = handWidth();
    const handHeight = hand * 38 / 32;
    const anchor = guideAnchor(element);
    const finger = guideFinger(element, anchor);
    const left = finger.x - hand * 13 / 32;
    const top = finger.y - hand * 3 / 32;
    const margin = resultGuideZone(element) ? 8 : 4;
    return rect.left >= -tolerance && rect.top >= -tolerance &&
      rect.right <= width + tolerance && rect.bottom <= height + tolerance &&
      left >= margin && top >= margin && left + hand <= width - margin && top + handHeight <= height - margin;
  }

  // Les commandes audio gardent leur main dès qu'elles touchent l'écran
  // (deux Pass sur la page) : la main est recalée à l'écran plutôt que de
  // disparaître aux bords, même en cours de défilement.
  function intersectsView(element) {
    if (!visible(element)) return false;
    if (!element.matches(audioSelector)) return false;
    const rect = element.getBoundingClientRect();
    const width = window.innerWidth;
    const height = window.innerHeight;
    if (!width || !height) return false;
    return rect.width > 0 && rect.height > 0 &&
      rect.bottom > 16 && rect.top < height - 16 &&
      rect.right > 8 && rect.left < width - 8;
  }

  function guideFits(element) {
    return inViewport(element) || intersectsView(element);
  }

  function mediaFor(button) {
    const sibling = button.nextElementSibling;
    if (sibling && sibling.tagName === 'AUDIO') return sibling;
    const container = button.closest('.audio-slot, .audio-card, .vv-audio-slot, .guide-audio-panel, .recap') || button.parentElement;
    return container ? container.querySelector('audio') : null;
  }

  function allAudioButtons() {
    return Array.from(document.querySelectorAll(audioSelector));
  }

  function audioButtons() {
    return allAudioButtons().filter(visible);
  }

  function audioElements() {
    return Array.from(document.querySelectorAll('audio'));
  }

  function playingAudio() {
    return audioElements().find(audio => !audio.paused && !audio.ended) || null;
  }

  function buttonForMedia(media, includeHidden = false) {
    const buttons = includeHidden ? allAudioButtons() : audioButtons().filter(inViewport);
    return buttons.find(button => mediaFor(button) === media) || null;
  }

  function restoreAudioButton(media) {
    // Certains écrans masquent #listen pendant la lecture native. À la pause
    // ou à la fin, on revient à ce même bouton, sans changer la piste audio.
    const button = buttonForMedia(media, true);
    if (!button || !button.hidden || button.disabled) return;
    if (button.parentElement && button.parentElement.closest('[hidden]')) return;
    button.hidden = false;
    media.hidden = true;
  }

  function firstVisible(selector) {
    return Array.from(document.querySelectorAll(selector)).find(element =>
      element !== dismissedButton && inViewport(element)
    ) || null;
  }

  function removeGuide(button) {
    const entry = guides.get(button);
    if (!entry) return;
    button.classList.remove('vv-tap-target');
    if (entry.element.isConnected) entry.element.remove();
    guides.delete(button);
    if (activeButton === button) activeButton = null;
  }

  function clear() {
    for (const button of Array.from(guides.keys())) removeGuide(button);
    activeButton = null;
  }

  function placeButton(button) {
    const entry = guides.get(button);
    if (!entry) return;
    if (!pageActive || dismissed || audioInteraction || !guideFits(button) || button === dismissedButton) {
      removeGuide(button);
      return;
    }
    const width = handWidth();
    const height = width * 38 / 32;
    const fingerX = width * 13 / 32;
    const fingerY = width * 3 / 32;
    const anchor = guideAnchor(button);
    const finger = guideFinger(button, anchor);
    const desiredX = finger.x - fingerX;
    const desiredY = finger.y - fingerY;
    const margin = resultGuideZone(button) ? 8 : 4;
    const left = Math.max(margin, Math.min(window.innerWidth - width - margin, desiredX));
    const top = Math.max(margin, Math.min(window.innerHeight - height - margin, desiredY));
    entry.element.style.width = width + 'px';
    entry.element.style.height = height + 'px';
    entry.element.style.left = Math.round(left) + 'px';
    entry.element.style.top = Math.round(top) + 'px';
  }

  function place() {
    if (!pageActive || dismissed || audioInteraction) return;
    for (const button of Array.from(guides.keys())) placeButton(button);
  }

  // Reconcilie les indicateurs sans recréer ceux qui sont déjà en place. Cela
  // évite aussi une boucle avec le MutationObserver de la maquette.
  function reconcile(desired) {
    if (!pageActive || dismissed || audioInteraction) {
      clear();
      return;
    }
    const wanted = new Map();
    for (const item of desired) {
      const button = item.button;
      if (!button || button === dismissedButton || !guideFits(button)) continue;
      wanted.set(button, item.media || null);
    }
    for (const button of Array.from(guides.keys())) {
      if (!wanted.has(button)) removeGuide(button);
    }
    for (const [button, media] of wanted) {
      let entry = guides.get(button);
      if (!entry) {
        const element = guideTemplate.cloneNode(true);
        button.classList.add('vv-tap-target');
        document.body.appendChild(element);
        entry = { element, media };
        guides.set(button, entry);
      } else {
        entry.media = media;
      }
      placeButton(button);
    }
    const buttons = Array.from(wanted.keys());
    activeButton = buttons.length ? buttons[buttons.length - 1] : null;
  }

  function sync() {
    if (dismissedButton && !inViewport(dismissedButton)) dismissedButton = null;
    if (dismissed || !pageActive || audioInteraction) {
      clear();
      return;
    }
    if (playingAudio()) {
      clear();
      return;
    }

    const buttons = audioButtons().filter(guideFits);
    if (buttons.length) {
      // Chaque commande audio visible reçoit sa main, y compris les deux Pass.
      const desired = buttons.map(button => ({ button, media: mediaFor(button) }));
      // Chaque commande audio visible reçoit sa main dès le début, y compris les deux Pass.
      reconcile(desired);
      return;
    }

    const choiceCandidates = Array.from(document.querySelectorAll(choiceSelector)).filter(button => !button.matches(countrySelector) && visible(button));
    if (choiceCandidates.length) {
      // Tous les choix visibles sont guidés en même temps. Un choix masqué ou
      // hors écran perd sa main, sans faire migrer celle des autres boutons.
      reconcile(choiceCandidates.filter(inViewport).map(button => ({ button, media: null })));
      return;
    }

    // Un lecteur présent mais sans bouton visible ne doit pas faire apparaître
    // une main sur Suivant pendant la restauration du lecteur.
    const hasAudio = audioElements().some(audio => audio.getAttribute('src') || audio.currentSrc);
    if (hasAudio) {
      clear();
      return;
    }

    const target = firstVisible(startSelector) || firstVisible(nextSelector);
    if (target) reconcile([{ button: target, media: null }]);
    else clear();
  }

  function scheduleSync() {
    if (syncQueued) return;
    syncQueued = true;
    requestAnimationFrame(() => {
      syncQueued = false;
      sync();
    });
  }

  function onInteraction(event) {
    const element = event.target;
    if (!element || !element.closest) return;
    if (event.type === 'click' && pointerTap) {
      pointerTap = false;
      return;
    }
    if (event.type === 'pointerdown' || event.type === 'touchstart') pointerTap = true;
    if (element.closest('.vv-tap-guide')) return;
    const audioButton = element.closest(audioSelector);
    const audioControl = element.closest('audio, .listen-playbar, .vv-playbar, .guide-audio-transport');
    if (audioButton || audioControl) {
      // Après une interaction audio, pause/ended peuvent faire réapparaître
      // la main sur le bouton d'écoute, jamais sur Suivant.
      dismissed = false;
      dismissedButton = null;
      audioInteraction = true;
      clear();
    } else {
      dismissed = true;
      audioInteraction = false;
      dismissedButton = element.closest(targetSelector) || activeButton;
      clear();
    }
  }

  function onMediaEvent(event) {
    const media = event.target;
    if (!media || media.tagName !== 'AUDIO' || dismissed || scrolling || !pageActive) return;
    audioInteraction = false;
    if (event.type === 'play') {
      clear();
      return;
    }
    if (event.type !== 'pause' && event.type !== 'ended' && event.type !== 'error') return;
    restoreAudioButton(media);
    const button = buttonForMedia(media);
    if (!button) return;
    requestAnimationFrame(() => {
      if (!dismissed && !audioInteraction && !scrolling && pageActive && inViewport(button) && (media.paused || media.ended || event.type === 'error')) {
        scheduleSync();
      }
    });
  }

  function onScroll() {
    if (!pageActive) return;
    dismissed = false;
    if (dismissedButton && !inViewport(dismissedButton)) dismissedButton = null;
    scrolling = true;
    // Recalculer à chaque défilement : les boutons qui entrent à l'écran
    // reçoivent leur main et ceux qui sortent la perdent immédiatement.
    scheduleSync();
    if (scrollTimer) clearTimeout(scrollTimer);
    scrollTimer = setTimeout(() => {
      scrollTimer = null;
      scrolling = false;
      scheduleSync();
    }, 120);
  }

  document.addEventListener('pointerdown', onInteraction, true);
  document.addEventListener('touchstart', onInteraction, { capture: true, passive: true });
  document.addEventListener('click', onInteraction, true);
  document.addEventListener('keydown', event => {
    pointerTap = false;
    if (event.key === 'Enter' || event.key === ' ') onInteraction(event);
  }, true);
  ['play', 'pause', 'ended', 'error'].forEach(type => document.addEventListener(type, onMediaEvent, true));
  window.addEventListener('pagehide', () => {
    pageActive = false;
    dismissed = true;
    dismissedButton = null;
    audioInteraction = false;
    pointerTap = false;
    scrolling = false;
    if (scrollTimer) clearTimeout(scrollTimer);
    scrollTimer = null;
    clear();
  });
  window.addEventListener('pageshow', () => {
    pageActive = true;
    dismissed = false;
    dismissedButton = null;
    audioInteraction = false;
    pointerTap = false;
    scrolling = false;
    scheduleSync();
  });
  window.addEventListener('resize', scheduleSync, { passive: true });
  window.addEventListener('scroll', onScroll, { passive: true, capture: true });

  if (document.body && window.MutationObserver) {
    const observer = new MutationObserver(scheduleSync);
    observer.observe(document.body, {
      childList: true,
      subtree: true,
      attributes: true,
      attributeFilter: ['hidden', 'disabled', 'src']
    });
  }

  function initialise() {
    sync();
    setTimeout(scheduleSync, 250);
  }
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', initialise, { once: true });
  else initialise();
  window.addEventListener('load', scheduleSync, { once: true });

  window.__vitrineTapGuideController = {
    refresh: scheduleSync,
    stop: () => { dismissed = true; dismissedButton = activeButton; clear(); }
  };
})();
