/*
 * Android adapter for the official Lot 17 runtime.
 *
 * The documents and their visual assets are copied from
 * LOT17-CONSOLIDE-PASS-RESTAURE.zip. This file is the only integration layer:
 * it listens to the documented vitrine:* events, keeps the WebView route in
 * the official pages, and delegates camera, rendering, output and durable
 * session work to the existing Android host.
 */
(() => {
  'use strict';

  if (window.__vitrineOfficialLot17BridgeInstalled) return;
  window.__vitrineOfficialLot17BridgeInstalled = true;

  const ROOT = `${location.protocol}//${location.host}/mockup/v17/`;
  const NATIVE_RESTORE_MARKER = 'vitrine-lot17-native-restore';
  const STATE_KEY = 'vitrine-lot17-state';
  const RESULT_KEY = 'vitrine-lot17-result';
  const native = () => window.VitrineAndroid || null;
  const hasNative = name => !!native() && typeof native()[name] === 'function';
  const callNative = (name, ...args) => {
    try {
      if (hasNative(name)) return native()[name](...args);
    } catch (error) {
      console.error(`Lot 17 native callback ${name} failed`, error);
    }
    return undefined;
  };

  const readJson = (key, fallback = {}) => {
    try {
      const value = JSON.parse(sessionStorage.getItem(key) || 'null');
      return value && typeof value === 'object' ? value : fallback;
    } catch (_) {
      return fallback;
    }
  };
  const writeJson = (key, value) => {
    try { sessionStorage.setItem(key, JSON.stringify(value)); } catch (_) {}
  };
  const parseJson = (value, fallback = {}) => {
    if (value && typeof value === 'object') return value;
    if (typeof value !== 'string') return fallback;
    try {
      const parsed = JSON.parse(value);
      return parsed && typeof parsed === 'object' ? parsed : fallback;
    } catch (_) {
      return fallback;
    }
  };
  const langOf = value => value === 'en' ? 'en' : 'fr';
  const params = new URLSearchParams(location.search);
  const stored = readJson(STATE_KEY);
  const state = {
    language: langOf(params.get('lang') || stored.language || 'fr'),
    sector: params.get('secteur') === 'restauration' ? 'restauration' :
      (stored.sector || null),
    specialty: params.get('specialite') || stored.specialty || null,
    format: params.get('format') || stored.format || 't1',
    country: params.get('country') || stored.country || null,
    scene: Math.max(0, (Number(params.get('scene')) || Number(stored.scene) || 1) - 1),
    answers: stored.answers && typeof stored.answers === 'object' ? stored.answers : {},
    screenId: ''
  };
  let restoredCanonicalResponses = {};
  let restoredUi = {};
  let nativeRestoreComplete = sessionStorage.getItem(NATIVE_RESTORE_MARKER) === '1';
  if (nativeRestoreComplete) {
    try { sessionStorage.removeItem(NATIVE_RESTORE_MARKER); } catch (_) {}
    window.__vitrineNativeRestoreComplete = true;
  }

  function selectedTemplateId(format = state.format, sector = state.sector, specialty = state.specialty) {
    if (sector === 'commerce') return ({ t1: 'COMMERCE-T1', t2: 'COMMERCE-T2', t3: 'COMMERCE-T3', t4: 'COMMERCE-T4' })[format] || '';
    if (sector === 'restauration') return ({ r1: 'RESTAURATION-T1', r2: 'RESTAURATION-T2', r3: 'RESTAURATION-T3', r4: 'RESTAURATION-T5' })[format] || '';
    if (sector === 'beaute') {
      const beauty = String(specialty || 'coiffeur').toUpperCase();
      const tier = ({ b1: 'T1', b2: 'T2', b4: 'T4' })[format];
      return tier ? `BEAUTE-${beauty}-${tier}` : '';
    }
    return '';
  }

  function selectionFromTemplate(templateId) {
    const id = String(templateId || '');
    const match = /^(COMMERCE|RESTAURATION|BEAUTE)-(.+)-T([1-5])$/i.exec(id);
    if (!match) return {};
    const family = match[1].toUpperCase();
    const suffix = match[3];
    if (family === 'COMMERCE') return { sector: 'commerce', format: `t${suffix}` };
    if (family === 'RESTAURATION') return { sector: 'restauration', format: suffix === '5' ? 'r4' : `r${suffix}` };
    return {
      sector: 'beaute',
      specialty: match[2].toLowerCase(),
      format: suffix === '4' ? 'b4' : `b${suffix}`
    };
  }

  function pageName() {
    const relative = location.pathname.split('/mockup/v17/')[1] || '';
    const clean = relative.replace(/^\/+/, '');
    return clean === '' || clean.endsWith('/') ? `${clean}index.html` : clean;
  }

  function screenForLocation() {
    const page = pageName();
    const view = params.get('ecran');
    if (page === 'etapes/index.html') {
      return ({ langue: 's-lang', accueil: 's-intro', abonnement: 's-abonnement',
        'actif-express': 's-active-express', 'actif-pro': 's-active-pro',
        'hors-ligne': 's-no-network', expire: 's-expire' })[view] || 's-lang';
    }
    if (page === 'parcours/index.html') {
      return ({ secteurs: 's-sector', specialites: 's-specialty', 'formats-beaute': 's-formats-beaute' })[view] || 's-sector';
    }
    if (page === 'presentations/index.html') {
      return ['coiffeur', 'coiffeuse', 'estheticienne'].includes(view)
        ? 's-presentation-beaute'
        : view === 'restauration' ? 's-presentation-resto' : 's-presentation-commerce';
    }
    if (page === 'formats/index.html') return params.get('secteur') === 'restauration' ? 's-formats-resto' : 's-formats-commerce';
    if (page === 'index.html' || page === '') return 's-montre';
    if (page === 'suite/index.html') return ({ questions: 's-questions', chargement: 's-loading', echec: 's-echec', demarrage: 's-loading' })[view] || 's-questions';
    if (page === 'avant-tournage/guide-intro.html') return 's-guide-intro';
    if (page === 'avant-tournage/parle-fort.html') return 's-film-intro';
    if (page === 'scenes/guide.html') return 's-capture';
    if (page === 'previsualisation/vue.html') return 's-review';
    if (page === 'pays/index.html') return 's-pays';
    if (page === 'pass/index.html') return 's-pass';
    if (page === 'resultat/index.html') return 's-result';
    return 's-lang';
  }

  function currentSceneOneBased() {
    const value = Number(new URLSearchParams(location.search).get('scene'));
    return Number.isInteger(value) && value >= 1 && value <= 4 ? value : state.scene + 1;
  }

  function updateStateFromLocation() {
    const q = new URLSearchParams(location.search);
    const page = pageName();
    if (q.has('lang')) state.language = langOf(q.get('lang'));
    if (q.has('format')) state.format = q.get('format') || state.format;
    if (q.has('specialite')) state.specialty = q.get('specialite') || state.specialty;
    if (q.has('country')) state.country = q.get('country') || state.country;
    if (q.has('scene')) state.scene = Math.max(0, currentSceneOneBased() - 1);
    if (q.get('secteur') === 'commerce' || q.get('secteur') === 'restauration') state.sector = q.get('secteur');
    if (page === 'presentations/index.html') {
      const view = q.get('ecran');
      if (['coiffeur', 'coiffeuse', 'estheticienne'].includes(view)) {
        state.sector = 'beaute'; state.specialty = view;
      } else if (view === 'restauration') state.sector = 'restauration';
      else if (view === 'commerce') state.sector = 'commerce';
    }
    if (page === 'parcours/index.html' && q.get('ecran') === 'formats-beaute') state.sector = 'beaute';
  }

  function persistState() {
    writeJson(STATE_KEY, {
      language: state.language,
      sector: state.sector,
      specialty: state.specialty,
      format: state.format,
      country: state.country,
      scene: state.scene + 1,
      answers: state.answers,
      screenId: state.screenId
    });
  }

  function route(path, extra = {}) {
    const url = new URL(path, ROOT);
    const merged = { lang: state.language, ...extra };
    Object.entries(merged).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') url.searchParams.set(key, String(value));
    });
    return url.href;
  }

  function navigate(path, extra = {}) {
    persistState();
    const target = route(path, extra);
    if (location.href !== target) location.replace(target);
    else {
      updateStateFromLocation();
      notifyScreen(screenForLocation());
      applyRestoredPageState();
    }
  }

  function notifyScreen(next = screenForLocation()) {
    updateStateFromLocation();
    state.screenId = next;
    document.documentElement.dataset.vitrineScreen = next;
    persistState();
    callNative('setLanguage', state.language);
    callNative('onScreenChanged', next);
    reportLoadedResources();
    scheduleTestBadge();
  }

  function collectRawAnswers() {
    const value = id => document.getElementById(id)?.value?.trim?.() || '';
    switch (state.format) {
      case 'b1': return { salon: value('q-nom'), service: value('q-produit'), ville: value('q-quartier'), contact: value('q-whatsapp'), prix: value('q-prix') };
      case 'b2':
      case 'b4': return { salon: value('q-nom'), ville: value('q-quartier'), contact: value('q-whatsapp'), prix: value('q-prix') };
      case 't4': return { commerce: value('q-nom'), produit: value('q-produit'), habituel: value('q-prix'), promo: value('q-promo'), fin: value('q-fin'), localisation: value('q-quartier'), whatsapp: value('q-whatsapp') };
      case 'r1': return { nom: value('q-nom'), produit: value('q-produit'), prix: value('q-prix'), whatsapp: value('q-whatsapp'), quartier: value('q-quartier'), accroche: value('q-accroche') };
      case 'r4': return { nom: value('q-nom'), offre: value('q-produit'), contenu: value('q-accroche'), prix: value('q-prix'), whatsapp: value('q-whatsapp'), quartier: value('q-quartier') };
      case 'r2':
      case 'r3': return { nom: value('q-nom'), produit: value('q-produit'), prix: value('q-prix'), accroche: value('q-accroche'), quartier: value('q-quartier'), whatsapp: value('q-whatsapp') };
      default: return { nom: value('q-nom'), produit: value('q-produit'), prix: value('q-prix'), demonstration: value('q-accroche'), quartier: value('q-quartier'), whatsapp: value('q-whatsapp') };
    }
  }

  function persistQuestions() {
    const raw = collectRawAnswers();
    state.answers = raw;
    const serialized = JSON.stringify(raw);
    if (serialized !== state.__lastAnswers) {
      state.__lastAnswers = serialized;
      callNative('saveResponses', serialized);
    }
    persistUiCheckpoint();
  }

  function currentUiCheckpoint() {
    const inputs = {};
    document.querySelectorAll('#form input, #s-questions input').forEach(input => {
      if (input.id) inputs[input.id] = input.value;
    });
    return {
      screenId: state.screenId || screenForLocation(),
      lang: state.language,
      language: state.language,
      sector: state.sector,
      specialty: state.specialty,
      format: state.format,
      templateId: selectedTemplateId(),
      country: state.country,
      sceneIndex: state.scene,
      inputs,
      answers: state.answers
    };
  }

  function persistUiCheckpoint() {
    if (!nativeRestoreComplete || restoredUi.__applying) return;
    callNative('saveUiCheckpoint', JSON.stringify(currentUiCheckpoint()));
  }

  function showStatus(message) {
    if (!message) return;
    let box = document.getElementById('vitrine-lot17-native-status');
    if (!box) {
      box = document.createElement('p');
      box.id = 'vitrine-lot17-native-status';
      box.setAttribute('role', 'status');
      box.setAttribute('aria-live', 'polite');
      box.style.cssText = 'margin:10px auto;padding:10px 14px;max-width:640px;border-radius:12px;background:#fff5dc;color:#503700;font:600 13px/1.45 Arial,sans-serif;text-align:center;';
      (document.querySelector('main') || document.body).prepend(box);
    }
    box.textContent = message;
    box.hidden = false;
  }

  function entitlementFrom(raw) {
    const data = parseJson(raw, null);
    if (!data) return null;
    const credits = Number(data.creditsRemaining);
    const label = state.language === 'en'
      ? `TEST ONLY · SIMULATION · ${Number.isFinite(credits) ? credits : 3} free export credits · no real payment`
      : `TEST UNIQUEMENT · SIMULATION · ${Number.isFinite(credits) ? credits : 3} crédits d’export gratuits · aucun paiement réel`;
    if (!['s-abonnement', 's-pays', 's-pass', 's-active-express', 's-active-pro', 's-expire', 's-result'].includes(state.screenId)) return data;
    let badge = document.getElementById('vitrine-lot17-test-badge');
    if (!badge) {
      badge = document.createElement('div');
      badge.id = 'vitrine-lot17-test-badge';
      badge.setAttribute('role', 'status');
      badge.style.cssText = 'margin:8px auto 12px;padding:6px 10px;max-width:calc(100% - 24px);border-radius:8px;background:#4a1700;color:#fff;font:700 10px/1.35 Arial,sans-serif;text-align:center;';
      (document.querySelector('main') || document.body).prepend(badge);
    }
    badge.textContent = label;
    badge.hidden = false;
    if (window.vitrineResultat && typeof window.vitrineResultat.setState === 'function') {
      try { window.vitrineResultat.setState({ language: state.language, credits: Number.isFinite(credits) ? credits : null }); } catch (_) {}
    }
    return data;
  }

  function scheduleTestBadge(raw) {
    window.setTimeout(() => {
      const value = raw || callNative('getTestEntitlementJson');
      if (value) entitlementFrom(value);
    }, 0);
  }

  function reportLoadedResources() {
    window.setTimeout(() => {
      const resources = typeof performance?.getEntriesByType === 'function'
        ? Array.from(performance.getEntriesByType('resource')).map(entry => entry.name)
          .filter(name => name.startsWith(ROOT))
        : [];
      callNative('onV17ResourcesLoaded', JSON.stringify({ screen: state.screenId, url: location.href, resources }));
    }, 80);
  }

  function templateForPage() {
    return selectedTemplateId();
  }

  function dispatchRoute(event) {
    const detail = event.detail || {};
    const action = detail.action;
    if (event.cancelable) event.preventDefault();

    if (event.type === 'vitrine:etapes-action') {
      state.language = langOf(detail.selected || detail.language || state.language);
      if (detail.screen === 'langue' && action === 'language') {
        persistState();
        callNative('setLanguage', state.language);
        return;
      }
      if (detail.screen === 'langue' && action === 'next') return navigate('etapes/index.html', { ecran: 'accueil' });
      if (detail.screen === 'accueil' && action === 'next') return navigate('parcours/index.html', { ecran: 'secteurs' });
      if (detail.screen === 'accueil' && action === 'back') return navigate('etapes/index.html', { ecran: 'langue' });
      if (detail.screen === 'abonnement' && action === 'next') return navigate('pays/index.html');
      if (detail.screen === 'abonnement' && action === 'back') return navigate('parcours/index.html', { ecran: 'secteurs' });
      if (action === 'plans') return navigate('etapes/index.html', { ecran: 'abonnement' });
      if (action === 'restart' || action === 'continue') return navigate('parcours/index.html', { ecran: 'secteurs' });
      if (action === 'retry') return navigate('etapes/index.html', { ecran: 'accueil' });
      return;
    }

    if (event.type === 'vitrine:parcours-action') {
      state.language = langOf(detail.language || state.language);
      if (action === 'back') {
        if (detail.screen === 'secteurs') return navigate('etapes/index.html', { ecran: 'accueil' });
        if (detail.screen === 'specialites') return navigate('parcours/index.html', { ecran: 'secteurs' });
        if (detail.screen === 'formats-beaute') return navigate('presentations/index.html', { ecran: state.specialty || 'coiffeur' });
        return;
      }
      if (action !== 'select') return;
      if (detail.screen === 'secteurs') {
        if (detail.choice === 'beaute') {
          state.sector = 'beaute';
          return navigate('parcours/index.html', { ecran: 'specialites' });
        }
        state.sector = detail.choice === 'resto' ? 'restauration' : 'commerce';
        return navigate('presentations/index.html', { ecran: state.sector === 'restauration' ? 'restauration' : 'commerce' });
      }
      if (detail.screen === 'specialites') {
        state.sector = 'beaute'; state.specialty = detail.choice || state.specialty || 'coiffeur';
        return navigate('presentations/index.html', { ecran: state.specialty });
      }
      if (detail.screen === 'formats-beaute') {
        state.sector = 'beaute'; state.format = detail.choice || state.format;
        callNative('onTemplateSelected', selectedTemplateId());
        return navigate('index.html', { format: state.format, specialite: state.specialty });
      }
      return;
    }

    if (event.type === 'vitrine:presentation-action') {
      const screen = detail.screen || params.get('ecran');
      if (action === 'back') {
        if (['commerce', 'restauration'].includes(screen)) return navigate('parcours/index.html', { ecran: 'secteurs' });
        return navigate('parcours/index.html', { ecran: 'specialites' });
      }
      if (action === 'next') {
        if (screen === 'restauration') { state.sector = 'restauration'; return navigate('formats/index.html', { secteur: 'restauration' }); }
        if (screen === 'commerce') { state.sector = 'commerce'; return navigate('formats/index.html', { secteur: 'commerce' }); }
        state.sector = 'beaute'; state.specialty = screen || state.specialty || 'coiffeur';
        return navigate('parcours/index.html', { ecran: 'formats-beaute', specialite: state.specialty });
      }
      return;
    }

    if (event.type === 'vitrine:formats-action') {
      const sector = detail.sector === 'restauration' ? 'restauration' : 'commerce';
      state.sector = sector;
      if (action === 'back') return navigate('presentations/index.html', { ecran: sector });
      if (action === 'select' && detail.format) {
        state.format = detail.format;
        callNative('onTemplateSelected', selectedTemplateId());
        return navigate('index.html', { format: state.format });
      }
      return;
    }

    if (event.type === 'vitrine:montre-action') {
      state.format = detail.format || state.format;
      state.language = langOf(detail.language || state.language);
      if (action === 'back') {
        if (state.sector === 'beaute') return navigate('parcours/index.html', { ecran: 'formats-beaute', specialite: state.specialty });
        return navigate('formats/index.html', { secteur: state.sector === 'restauration' ? 'restauration' : 'commerce' });
      }
      if (action === 'next') return navigate('suite/index.html', { ecran: 'questions', format: state.format });
      return;
    }

    if (event.type === 'vitrine:suite-action') {
      state.format = detail.format || state.format;
      state.language = langOf(detail.language || state.language);
      if (action === 'back') return navigate('index.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined });
      if (action === 'restart') return navigate('parcours/index.html', { ecran: 'secteurs' });
      if (action === 'retry') return navigate('pays/index.html');
      if (action === 'next' && detail.screen === 'questions') {
        state.answers = detail.answers && typeof detail.answers === 'object' ? detail.answers : collectRawAnswers();
        state.__lastAnswers = '';
        persistQuestions();
        state.scene = 0;
        return navigate('avant-tournage/guide-intro.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: 1 });
      }
      return;
    }

    if (event.type === 'vitrine:avant-tournage-action') {
      state.language = langOf(detail.language || state.language);
      const screen = detail.screen;
      if (screen === 'guide-intro') {
        if (action === 'back') return navigate('suite/index.html', { ecran: 'questions', format: state.format });
        if (action === 'next') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
      } else if (screen === 'parle-fort') {
        if (action === 'back') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
        if (action === 'start') {
          persistQuestions();
          return callNative('openSceneCamera', state.scene);
        }
      }
      return;
    }

    if (event.type === 'vitrine:pays-action') {
      if (action === 'select') {
        state.country = detail.country || state.country;
        return navigate('pass/index.html', { country: state.country });
      }
      return;
    }

    if (event.type === 'vitrine:pass-action') {
      if (action === 'back') return navigate('pays/index.html');
      if (action === 'restart') return navigate('parcours/index.html', { ecran: 'secteurs' });
      if (action === 'choose' && detail.pass) {
        // The available pass pages are explicitly a local test simulation. Native
        // activation only changes the durable test ledger; there is no payment.
        callNative('activateTestPass', detail.pass);
        return navigate('etapes/index.html', { ecran: detail.pass === 'pro' ? 'actif-pro' : 'actif-express' });
      }
      return;
    }

    if (event.type === 'vitrine:scene-action') {
      state.format = detail.format || state.format;
      state.specialty = detail.specialty || state.specialty;
      state.language = langOf(detail.language || state.language);
      const sceneOneBased = Number(detail.scene) || (state.scene + 1);
      state.scene = Math.max(0, Math.min(3, sceneOneBased - 1));
      if (action === 'back') {
        if (state.scene === 0) return navigate('avant-tournage/guide-intro.html', { format: state.format, specialite: state.specialty, scene: 1 });
        return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene });
      }
      if (action === 'start-filming') return callNative('openSceneCamera', state.scene);
      return;
    }

    if (event.type === 'vitrine:review-action') {
      state.format = detail.format || state.format;
      state.specialty = detail.specialty || state.specialty;
      state.scene = Math.max(0, Math.min(3, (Number(detail.scene) || 1) - 1));
      if (action === 'back' || action === 'retake') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
      if (action === 'next-scene') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 2 });
      if (action === 'editing') return callNative('launchMontage');
      return;
    }

    if (event.type === 'vitrine:result-action') {
      if (action === 'share') return callNative('requestVideoShare');
      if (action === 'save') return callNative('requestVideoSave');
      if (action === 'restart') return callNative('startNewSessionFromUi');
      if (action === 'back') return callNative('navigationBack');
    }
  }

  function applyAnswerMap(answerMap) {
    const answers = answerMap && typeof answerMap === 'object' ? answerMap : {};
    const put = (id, ...keys) => {
      const input = document.getElementById(id);
      if (!input || input.value) return;
      for (const key of keys) {
        if (Object.prototype.hasOwnProperty.call(answers, key) && answers[key] !== null && answers[key] !== undefined) {
          input.value = String(answers[key]);
          return;
        }
      }
    };
    put('q-nom', 'nom', 'commerce', 'salon');
    put('q-produit', 'produit', 'service', 'offre');
    put('q-prix', 'prix', 'habituel');
    put('q-accroche', 'accroche', 'demonstration', 'contenu', 'promo');
    put('q-quartier', 'quartier', 'localisation', 'ville');
    put('q-whatsapp', 'whatsapp', 'contact');
    if (restoredUi.inputs && typeof restoredUi.inputs === 'object') {
      Object.entries(restoredUi.inputs).forEach(([id, value]) => {
        const input = document.getElementById(id);
        if (input && value !== undefined && value !== null) input.value = String(value);
      });
    }
  }

  function applyResultState() {
    const result = readJson(RESULT_KEY, {});
    if (!window.vitrineResultat || typeof window.vitrineResultat.setState !== 'function') return;
    const credits = Number(result.credits);
    const next = { language: state.language, videoUrl: result.videoUrl || undefined };
    if (Number.isInteger(credits) && credits >= 0) next.credits = credits;
    try { window.vitrineResultat.setState(next); } catch (error) { console.error('Lot 17 result state failed', error); }
  }

  function applyRestoredPageState() {
    updateStateFromLocation();
    if (pageName() === 'suite/index.html') {
      window.setTimeout(() => {
        restoredUi.__applying = true;
        applyAnswerMap(restoredCanonicalResponses);
        restoredUi.__applying = false;
      }, 0);
    }
    if (pageName() === 'resultat/index.html') window.setTimeout(applyResultState, 0);
    scheduleTestBadge();
  }

  function routeForScreen(screenId, saved) {
    const format = state.format || 't1';
    const beautyParams = state.sector === 'beaute' ? { specialite: state.specialty || 'coiffeur' } : {};
    switch (screenId) {
      case 's-lang': return ['etapes/index.html', { ecran: 'langue' }];
      case 's-intro': return ['etapes/index.html', { ecran: 'accueil' }];
      case 's-abonnement': return ['etapes/index.html', { ecran: 'abonnement' }];
      case 's-active-express': return ['etapes/index.html', { ecran: 'actif-express' }];
      case 's-active-pro': return ['etapes/index.html', { ecran: 'actif-pro' }];
      case 's-no-network': return ['etapes/index.html', { ecran: 'hors-ligne' }];
      case 's-expire': return ['etapes/index.html', { ecran: 'expire' }];
      case 's-sector': return ['parcours/index.html', { ecran: 'secteurs' }];
      case 's-specialty': return ['parcours/index.html', { ecran: 'specialites' }];
      case 's-formats-beaute': return ['parcours/index.html', { ecran: 'formats-beaute', specialite: state.specialty || 'coiffeur' }];
      case 's-presentation-commerce': return ['presentations/index.html', { ecran: 'commerce' }];
      case 's-presentation-resto': return ['presentations/index.html', { ecran: 'restauration' }];
      case 's-presentation-beaute': return ['presentations/index.html', { ecran: state.specialty || 'coiffeur' }];
      case 's-formats-commerce': return ['formats/index.html', { secteur: 'commerce' }];
      case 's-formats-resto': return ['formats/index.html', { secteur: 'restauration' }];
      case 's-montre': return ['index.html', { format, ...beautyParams }];
      case 's-questions': return ['suite/index.html', { ecran: 'questions', format }];
      case 's-guide-intro': return ['avant-tournage/guide-intro.html', { format, ...beautyParams, scene: state.scene + 1 }];
      case 's-film-intro': return ['avant-tournage/parle-fort.html', { format, ...beautyParams, scene: state.scene + 1 }];
      case 's-capture': return ['scenes/guide.html', { format, ...beautyParams, scene: state.scene + 1 }];
      case 's-review': return ['previsualisation/vue.html', { format, ...beautyParams, scene: state.scene + 1 }];
      case 's-pays': return ['pays/index.html', {}];
      case 's-pass': return ['pass/index.html', { country: state.country || undefined }];
      case 's-result': return ['resultat/index.html', {}];
      default: return ['etapes/index.html', { ecran: 'langue' }];
    }
  }

  function restoreResponses(raw) {
    restoredCanonicalResponses = parseJson(raw, {});
    state.answers = restoredCanonicalResponses;
    return true;
  }

  function restoreSessionUi(raw) {
    const saved = parseJson(raw, {});
    restoredUi = parseJson(saved.uiStateJson, {});
    const fromUi = restoredUi && typeof restoredUi === 'object' ? restoredUi : {};
    const fromTemplate = selectionFromTemplate(saved.templateId || fromUi.templateId);
    Object.assign(state, {
      language: langOf(fromUi.language || fromUi.lang || saved.language || state.language),
      sector: fromUi.sector || saved.sector || fromTemplate.sector || state.sector,
      specialty: fromUi.specialty || saved.specialty || fromTemplate.specialty || state.specialty,
      format: fromUi.format || saved.format || fromTemplate.format || state.format,
      country: fromUi.country || saved.country || state.country,
      scene: Math.max(0, Number(fromUi.sceneIndex ?? saved.sceneIndex ?? state.scene) || 0)
    });
    const savedScreen = String(saved.screenId || fromUi.screenId || 's-lang');
    if (saved.restoreLatestResult) {
      const result = readJson(RESULT_KEY, {});
      if (saved.videoUrl) result.videoUrl = saved.videoUrl;
      writeJson(RESULT_KEY, result);
    }
    const target = routeForScreen(savedScreen, saved);
    const targetUrl = route(target[0], target[1]);
    try { sessionStorage.setItem(NATIVE_RESTORE_MARKER, '1'); } catch (_) {}
    persistState();
    if (location.href !== targetUrl) location.replace(targetUrl);
    else {
      notifyScreen(savedScreen);
      applyRestoredPageState();
    }
    return JSON.stringify({ screenId: savedScreen, sceneIndex: state.scene, templateId: selectedTemplateId() });
  }

  function showFinalResult(raw) {
    const data = parseJson(raw, {});
    const result = {
      videoUrl: data.videoUrl || data.url || '',
      credits: Number.isInteger(Number(data.credits)) ? Number(data.credits) : undefined
    };
    writeJson(RESULT_KEY, result);
    state.screenId = 's-result';
    navigate('resultat/index.html');
  }

  function onOutputResult(raw) {
    const result = parseJson(raw, {});
    entitlementFrom(result.entitlement || {});
    const english = state.language === 'en';
    if (result.status === 'no_credit') return navigate('pays/index.html');
    if (result.status === 'offline') return navigate('etapes/index.html', { ecran: 'hors-ligne' });
    const messages = {
      saved: english ? 'Saved to your phone. Your private in-app copy is kept.' : 'Vidéo enregistrée sur ton téléphone. La copie privée est conservée.',
      failed: english ? 'The operation failed. No export credit was used.' : 'L’opération a échoué. Aucun crédit d’export n’a été débité.',
      share_opening: english ? 'The share sheet is open. Delivery is not confirmed.' : 'La fenêtre de partage est ouverte. La livraison n’est pas confirmée.',
      share_selected: english ? 'The selected app accepted the video hand-off. Delivery is not confirmed.' : 'L’application choisie a accepté le transfert. La livraison n’est pas confirmée.',
      share_unknown: english ? 'The share result is unknown. No delivery is claimed.' : 'Le résultat du partage est inconnu. Aucune livraison n’est affirmée.'
    };
    if (messages[result.status]) showStatus(messages[result.status]);
  }

  window.__vitrinePauseSpokenAudio = () => {
    document.querySelectorAll('audio').forEach(audio => { try { audio.pause(); } catch (_) {} });
  };

  window.VitrineNativeCallback = {
    restoreResponses,
    restoreSessionUi,
    getUiCheckpointJson: () => JSON.stringify(currentUiCheckpoint()),
    markNativeRestoreComplete: () => {
      nativeRestoreComplete = true;
      window.__vitrineNativeRestoreComplete = true;
    },
    applySystemInsets: (top, right, bottom, left, keyboard) => {
      window.__vitrineAndroidInsets = { top: Number(top) || 0, right: Number(right) || 0, bottom: Number(bottom) || 0, left: Number(left) || 0, keyboard: Number(keyboard) || 0 };
    },
    onGuideAudioState: () => {},
    onEntitlementChanged: raw => entitlementFrom(raw),
    onOutputResult,
    showCaptureUnavailable: () => showStatus(state.language === 'en' ? 'Camera unavailable. Your session was kept.' : 'Caméra indisponible. Ta session est conservée.'),
    showFinalResult,
    goToSceneGuide: sceneIndex => {
      state.scene = Math.max(0, Math.min(3, Number(sceneIndex) || 0));
      navigate('scenes/guide.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: state.scene + 1 });
    },
    setBeautyCaptureComplete: () => navigate('resultat/index.html'),
    resetSessionToBlank: screen => {
      state.answers = {};
      state.scene = 0;
      navigate(screen === 's-result' ? 'resultat/index.html' : 'etapes/index.html', { ecran: screen === 's-result' ? undefined : 'accueil' });
    },
    handleAndroidBack: () => {
      const current = state.screenId || screenForLocation();
      const back = {
        's-intro': ['etapes/index.html', { ecran: 'langue' }],
        's-sector': ['etapes/index.html', { ecran: 'accueil' }],
        's-specialty': ['parcours/index.html', { ecran: 'secteurs' }],
        's-presentation-commerce': ['parcours/index.html', { ecran: 'secteurs' }],
        's-presentation-resto': ['parcours/index.html', { ecran: 'secteurs' }],
        's-presentation-beaute': ['parcours/index.html', { ecran: 'specialites' }],
        's-formats-commerce': ['presentations/index.html', { ecran: 'commerce' }],
        's-formats-resto': ['presentations/index.html', { ecran: 'restauration' }],
        's-formats-beaute': ['presentations/index.html', { ecran: state.specialty || 'coiffeur' }],
        's-montre': ['formats/index.html', { secteur: state.sector || 'commerce' }],
        's-questions': ['index.html', { format: state.format }],
        's-guide-intro': ['suite/index.html', { ecran: 'questions', format: state.format }],
        's-capture': ['avant-tournage/guide-intro.html', { format: state.format, scene: state.scene + 1 }],
        's-result': ['parcours/index.html', { ecran: 'secteurs' }]
      }[current];
      if (!back) return 'EXIT_APP';
      navigate(back[0], back[1]);
      return 'HANDLED';
    }
  };

  document.addEventListener('vitrine:etapes-action', dispatchRoute, true);
  document.addEventListener('vitrine:parcours-action', dispatchRoute, true);
  document.addEventListener('vitrine:presentation-action', dispatchRoute, true);
  document.addEventListener('vitrine:formats-action', dispatchRoute, true);
  document.addEventListener('vitrine:montre-action', dispatchRoute, true);
  document.addEventListener('vitrine:suite-action', dispatchRoute, true);
  document.addEventListener('vitrine:avant-tournage-action', dispatchRoute, true);
  document.addEventListener('vitrine:pays-action', dispatchRoute, true);
  document.addEventListener('vitrine:pass-action', dispatchRoute, true);
  window.addEventListener('vitrine:scene-action', dispatchRoute, true);
  window.addEventListener('vitrine:review-action', dispatchRoute, true);

  document.addEventListener('input', event => {
    if (event.target && event.target.closest && event.target.closest('#form, #s-questions')) {
      window.setTimeout(persistQuestions, 100);
    }
  }, true);
  document.addEventListener('change', event => {
    if (event.target && event.target.closest && event.target.closest('#form, #s-questions')) persistQuestions();
  }, true);

  updateStateFromLocation();
  state.screenId = screenForLocation();
  notifyScreen(state.screenId);
  applyRestoredPageState();
  callNative('onWebReady');
})();
