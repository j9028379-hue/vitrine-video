/*
 * Android binding for the six Lot 17 screens.
 *
 * This file is deliberately separate from the Lot 17 source files. The source
 * pages are loaded as top-level WebView documents, unchanged; this bridge only
 * observes their CustomEvents and connects them to the existing Android route
 * and native package callbacks.
 */
(() => {
  'use strict';

  if (window.__vitrineV17BridgeInstalled) return;
  window.__vitrineV17BridgeInstalled = true;

  const ORIGIN = `${location.protocol}//${location.host}`;
  const ROOT = `${ORIGIN}/mockup/v17/`;
  const params = new URLSearchParams(location.search);
  const stored = (() => {
    try { return JSON.parse(sessionStorage.getItem('vitrine-v17-state') || '{}'); }
    catch (_) { return {}; }
  })();
  const langOf = value => value === 'en' ? 'en' : 'fr';
  let language = langOf(params.get('lang') || stored.language || 'fr');
  let format = params.get('format') || stored.format || 't1';
  let screenId = '';
  const restoreMarker = 'vitrine-v17-native-restored';
  if (sessionStorage.getItem(restoreMarker) === '1') {
    sessionStorage.removeItem(restoreMarker);
    window.__vitrineNativeRestoreComplete = true;
  }

  const screenForLocation = () => {
    const path = location.pathname;
    const view = params.get('ecran');
    if (path.endsWith('/etapes/index.html')) {
      return view === 'accueil' ? 's-intro' : 's-lang';
    }
    if (path.endsWith('/parcours/index.html')) return 's-sector';
    if (path.endsWith('/presentations/index.html')) {
      return params.get('ecran') === 'restauration' ? 's-presentation-resto' : 's-presentation-commerce';
    }
    if (path.endsWith('/formats/index.html')) {
      return params.get('secteur') === 'restauration' ? 's-formats-resto' : 's-formats-commerce';
    }
    if (path.endsWith('/index.html')) return 's-montre';
    return 's-lang';
  };

  const native = () => window.VitrineAndroid || null;
  const safeNative = (method, ...args) => {
    try {
      const api = native();
      if (api && typeof api[method] === 'function') return api[method](...args);
    } catch (error) {
      console.error(`Vitrine V17 native callback ${method} failed`, error);
    }
    return undefined;
  };

  function persistState() {
    const next = { language, format, screenId };
    try { sessionStorage.setItem('vitrine-v17-state', JSON.stringify(next)); } catch (_) {}
  }

  function notifyScreen(next = screenForLocation()) {
    screenId = next;
    document.documentElement.dataset.vitrineScreen = screenId;
    persistState();
    safeNative('setLanguage', language);
    safeNative('onScreenChanged', screenId);
    reportLoadedResources();
  }

  function query(path, queryParams = {}) {
    const url = new URL(path, ROOT);
    Object.entries(queryParams).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') url.searchParams.set(key, String(value));
    });
    return url.href;
  }

  function navigate(path, queryParams = {}) {
    persistState();
    location.href = query(path, queryParams);
  }

  function commerceTemplateId(selectedFormat) {
    const ids = { t1: 'COMMERCE-T1', t2: 'COMMERCE-T2', t3: 'COMMERCE-T3', t4: 'COMMERCE-T4' };
    return ids[selectedFormat] || null;
  }

  function restaurationTemplateId(selectedFormat) {
    const ids = { r1: 'RESTAURATION-T1', r2: 'RESTAURATION-T2', r3: 'RESTAURATION-T3', r4: 'RESTAURATION-T5' };
    return ids[selectedFormat] || null;
  }

  function dispatchRoute(event) {
    const detail = event.detail || {};
    const action = detail.action;
    event.preventDefault();

    if (event.type === 'vitrine:etapes-action') {
      const selected = detail.selected || detail.language;
      if (action === 'language' && selected) {
        language = langOf(selected);
        persistState();
        safeNative('setLanguage', language);
        return;
      }
      if (detail.screen === 'langue' && action === 'next') {
        navigate('etapes/index.html', { ecran: 'accueil', lang: language });
        return;
      }
      if (detail.screen === 'accueil' && action === 'next') {
        navigate('parcours/index.html', { ecran: 'secteurs', lang: language });
        return;
      }
      if (action === 'back' && detail.screen === 'accueil') {
        navigate('etapes/index.html', { ecran: 'langue', lang: language });
        return;
      }
      return;
    }

    if (event.type === 'vitrine:parcours-action') {
      if (action === 'back') {
        navigate('etapes/index.html', { ecran: 'accueil', lang: language });
        return;
      }
      if (action !== 'select') return;
      language = langOf(detail.language || language);
      if (detail.choice === 'commerce') {
        navigate('presentations/index.html', { ecran: 'commerce', lang: language });
      } else if (detail.choice === 'resto') {
        navigate('presentations/index.html', { ecran: 'restauration', lang: language });
      } else if (detail.choice === 'beaute') {
        // The founder review stops at the six Commerce screens. Preserve the
        // original source page's event without inventing a Beauty presentation.
        safeNative('onV17OutOfScopeSelection', 'beaute');
      }
      return;
    }

    if (event.type === 'vitrine:presentation-action') {
      if (action === 'back') {
        navigate('parcours/index.html', { ecran: 'secteurs', lang: language });
      } else if (action === 'next') {
        const sector = detail.screen === 'restauration' ? 'restauration' : 'commerce';
        navigate('formats/index.html', { secteur: sector, lang: language });
      }
      return;
    }

    if (event.type === 'vitrine:formats-action') {
      if (action === 'back') {
        const sector = detail.sector === 'restauration' ? 'restauration' : 'commerce';
        navigate('presentations/index.html', {
          ecran: sector === 'restauration' ? 'restauration' : 'commerce',
          lang: language
        });
        return;
      }
      if (action === 'select' && detail.format) {
        format = detail.format;
        const templateId = detail.sector === 'restauration'
          ? restaurationTemplateId(format)
          : commerceTemplateId(format);
        if (templateId) safeNative('onTemplateSelected', templateId);
        if (detail.sector === 'restauration') {
          navigate('index.html', { format, lang: language });
        } else {
          navigate('index.html', { format, lang: language });
        }
      }
      return;
    }

    if (event.type === 'vitrine:montre-action') {
      language = langOf(detail.language || language);
      format = detail.format || format;
      if (action === 'back') {
        navigate('formats/index.html', { secteur: format.startsWith('r') ? 'restauration' : 'commerce', lang: language });
      } else if (action === 'next') {
        // This is the explicit stopping point for the founder review. Do not
        // open questions, camera, scenes, montage, or compilation from here.
        safeNative('onV17ReviewStop', screenId, format);
      }
    }
  }

  function reportLoadedResources() {
    const report = () => {
      const resources = typeof performance?.getEntriesByType === 'function'
        ? Array.from(performance.getEntriesByType('resource'))
          .map(entry => entry.name)
          .filter(name => name.startsWith(ORIGIN + '/mockup/v17/'))
        : [];
      safeNative('onV17ResourcesLoaded', JSON.stringify({
        screen: screenId,
        url: location.href,
        resources
      }));
    };
    window.setTimeout(report, 80);
  }

  window.__vitrinePauseSpokenAudio = () => {
    document.querySelectorAll('audio').forEach(audio => {
      try { audio.pause(); } catch (_) {}
    });
  };

  window.VitrineNativeCallback = {
    restoreResponses: () => {},
    restoreSessionUi(raw) {
      let saved = raw;
      if (typeof raw === 'string') {
        try { saved = JSON.parse(raw); } catch (_) { saved = {}; }
      }
      const savedScreen = String(saved?.screenId || 's-lang');
      const savedLanguage = langOf(saved?.language || stored.language || language);
      const savedFormat = saved?.templateId?.match(/T([1-4])$/i)?.[1]
        ? `t${saved.templateId.match(/T([1-4])$/i)[1]}`
        : (saved?.format || format);
      language = savedLanguage;
      format = savedFormat;
      const routes = {
        's-lang': ['etapes/index.html', { ecran: 'langue' }],
        's-intro': ['etapes/index.html', { ecran: 'accueil' }],
        's-sector': ['parcours/index.html', { ecran: 'secteurs' }],
        's-presentation-commerce': ['presentations/index.html', { ecran: 'commerce' }],
        's-formats-commerce': ['formats/index.html', { secteur: 'commerce' }],
        's-presentation-resto': ['presentations/index.html', { ecran: 'restauration' }],
        's-formats-resto': ['formats/index.html', { secteur: 'restauration' }],
        's-montre': ['index.html', { format }]
      };
      const target = routes[savedScreen] || routes['s-lang'];
      const targetUrl = query(target[0], { ...target[1], lang: language });
      try { sessionStorage.setItem(restoreMarker, '1'); } catch (_) {}
      if (location.href !== targetUrl) {
        location.replace(targetUrl);
      } else {
        notifyScreen(savedScreen);
        window.__vitrineNativeRestoreComplete = true;
      }
      return JSON.stringify({ screenId: savedScreen, sceneIndex: 0, templateId: commerceTemplateId(format) || '' });
    },
    getUiCheckpointJson() {
      return JSON.stringify({ screenId: screenId || screenForLocation(), sceneIndex: 0, templateId: commerceTemplateId(format) || '' });
    },
    markNativeRestoreComplete() {
      window.__vitrineNativeRestoreComplete = true;
    },
    applySystemInsets() {
      // The original Lot 17 styles use viewport-fit/env(safe-area-inset-*).
      // No host padding is added here, avoiding a second inset.
    },
    onGuideAudioState: () => {},
    onEntitlementChanged: () => {},
    showCaptureUnavailable: () => {},
    handleAndroidBack() {
      const current = screenId || screenForLocation();
      const back = {
        's-lang': null,
        's-intro': ['etapes/index.html', { ecran: 'langue', lang: language }],
        's-sector': ['etapes/index.html', { ecran: 'accueil', lang: language }],
        's-presentation-commerce': ['parcours/index.html', { ecran: 'secteurs', lang: language }],
        's-formats-commerce': ['presentations/index.html', { ecran: 'commerce', lang: language }],
        's-montre': ['formats/index.html', { secteur: format.startsWith('r') ? 'restauration' : 'commerce', lang: language }]
      }[current];
      if (!back) return 'EXIT_APP';
      navigate(back[0], back[1]);
      return 'HANDLED';
    },
    resetSessionToBlank(screen) {
      const routes = {
        's-intro': ['etapes/index.html', { ecran: 'accueil' }],
        's-lang': ['etapes/index.html', { ecran: 'langue' }]
      };
      const target = routes[screen] || routes['s-lang'];
      navigate(target[0], { ...target[1], lang: language });
    }
  };

  document.addEventListener('vitrine:etapes-action', dispatchRoute, true);
  document.addEventListener('vitrine:parcours-action', dispatchRoute, true);
  document.addEventListener('vitrine:presentation-action', dispatchRoute, true);
  document.addEventListener('vitrine:formats-action', dispatchRoute, true);
  document.addEventListener('vitrine:montre-action', dispatchRoute, true);

  screenId = screenForLocation();
  notifyScreen(screenId);
  safeNative('onWebReady');
})();
