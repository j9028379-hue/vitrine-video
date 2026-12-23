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
  // References returned by the native host only; not a store of video files or validation.
  const CAPTURE_REFS_KEY = 'vitrine-lot17-capture-refs-v1';
  const SELECTED_TEMPLATE_KEY = 'vitrine-lot17-native-template-v1';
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

  // The host protocol is deliberately kept in this one adapter. Page scripts only
  // describe an intent; they never call a camera, renderer, share sheet, or export
  // API directly. This also gives a browser harness a real CustomEvent to observe.
  const HOST_PROTOCOL_VERSION = 1;
  const RESTORABLE_SCREENS = new Set([
    's-lang', 's-intro', 's-sector', 's-specialty',
    's-presentation-commerce', 's-formats-commerce', 's-presentation-resto', 's-formats-resto',
    's-presentation-beaute', 's-formats-beaute', 's-montre', 's-questions',
    's-guide-intro', 's-film-intro', 's-capture', 's-result'
  ]);
  const hostPending = { capture: null, render: null, payment: null, actions: Object.create(null) };
  const hostTerminalResponses = new Map();
  let captureRecords = Object.create(null);
  let pendingCaptureRecord = null;
  let renderState = {
    requestId: null,
    renderStatus: 'pending',
    progress: null,
    videoId: null,
    videoUri: null,
    posterUri: null,
    duration: null,
    aspectRatio: null,
    errorMessage: null
  };
  let nativeProtocolRestored = false;

  const safeRequestId = value => typeof value === 'string' && value.trim().length > 0 && value.length <= 256;
  const safeVideoId = value => typeof value === 'string' && value.trim().length > 0 && value.length <= 256;
  const absoluteMediaUri = value => {
    try {
      return typeof value === 'string' && ['http:', 'https:', 'blob:', 'content:'].includes(new URL(value).protocol);
    } catch (_) {
      return false;
    }
  };
  const nextRequestId = kind => `lot17-${kind}-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 10)}`;
  const protocolObject = value => {
    if (value && typeof value === 'object') return value;
    return parseJson(value, null);
  };

  function emitHostRequest(action, payload) {
    const request = { version: HOST_PROTOCOL_VERSION, action, payload };
    try {
      window.dispatchEvent(new CustomEvent('vitrine:host-request', {
        detail: request,
        bubbles: false,
        cancelable: false
      }));
    } catch (error) {
      console.error('Lot 17 host request event failed', error);
    }
    // Android cannot subscribe to DOM events from the JavaScript interface. The
    // serialized event is therefore handed to the one native dispatcher as the
    // implementation of the event boundary, never as a page-specific call.
    callNative('handleHostRequest', JSON.stringify(request));
    return payload.requestId;
  }

  function scenePayload(scene) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    return {
      requestId: nextRequestId('capture'),
      sector: state.sector,
      format: state.format,
      specialty: state.specialty,
      scene: sceneNumber,
      answers: state.answers && typeof state.answers === 'object' ? state.answers : {},
      language: state.language
    };
  }

  function requestCapture(scene = state.scene + 1) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    if (hostPending.capture) {
      if (hostPending.capture.scene === sceneNumber) return hostPending.capture.requestId;
      showStatus(state.language === 'en' ? 'Finish the current scene first.' : 'Termine la scène en cours avant de continuer.');
      return null;
    }
    state.scene = sceneNumber - 1;
    const payload = scenePayload(sceneNumber);
    hostPending.capture = { requestId: payload.requestId, scene: sceneNumber };
    return emitHostRequest('camera.open', payload);
  }

  function requestCaptureRetry(scene = state.scene + 1) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    // Cancellation of an attempt is not a request to destroy an earlier accepted take.
    if (pendingCaptureRecord && pendingCaptureRecord.scene === sceneNumber) pendingCaptureRecord = null;
    persistCaptureRefs();
    return requestCapture(sceneNumber);
  }

  function invalidateCapture(scene) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    delete captureRecords[String(sceneNumber)];
    if (pendingCaptureRecord && pendingCaptureRecord.scene === sceneNumber) pendingCaptureRecord = null;
    persistCaptureRefs();
    persistUiCheckpoint();
    return true;
  }

  function renderPayload() {
    const scenes = [];
    for (let scene = 1; scene <= 4; scene += 1) {
      const record = captureRecords[String(scene)];
      if (!record || !safeVideoId(record.videoId)) return null;
      scenes.push({ scene, videoId: record.videoId });
    }
    return scenes;
  }

  function requestRender() {
    if (hostPending.render) return hostPending.render.requestId;
    // Android invokes this after accepting scene four. A capture callback alone
    // precedes review and must never be treated as merchant approval.
    if (native()) {
      if (!hasNative('isAllScenesValidated') || callNative('isAllScenesValidated') !== true ||
          !hasNative('hasValidatedScene') || ![0, 1, 2, 3].every(i => callNative('hasValidatedScene', i) === true)) {
        showStatus(state.language === 'en' ? 'Validate all four scenes first.' : 'Valide d’abord les quatre scènes.');
        return null;
      }
      if (pendingCaptureRecord && pendingCaptureRecord.scene === 4) promotePendingCapture();
    }
    const scenes = renderPayload();
    if (!scenes) {
      showStatus(state.language === 'en' ? 'The four recorded scenes are not ready.' : 'Les quatre scènes filmées ne sont pas prêtes.');
      return null;
    }
    const requestId = nextRequestId('render');
    hostPending.render = { requestId };
    renderState = {
      requestId,
      renderStatus: 'pending',
      progress: null,
      videoId: null,
      videoUri: null,
      posterUri: null,
      duration: null,
      aspectRatio: null,
      errorMessage: null
    };
    return emitHostRequest('render.prepare', {
      requestId,
      format: state.format,
      sector: state.sector,
      specialty: state.specialty,
      scenes,
      language: state.language
    });
  }

  function requestRenderRetry() {
    if (hostPending.render) return hostPending.render.requestId;
    if (renderState.renderStatus !== 'error') return requestRender();
    return requestRender();
  }

  function requestOutputAction(action, videoId) {
    if (!['share', 'save'].includes(action) || !safeVideoId(videoId)) return null;
    const actionName = action === 'share' ? 'share.whatsapp' : 'export.save';
    const existing = hostPending.actions[actionName];
    if (existing) return existing.requestId;
    const requestId = nextRequestId(action === 'share' ? 'share' : 'save');
    hostPending.actions[actionName] = { requestId, videoId, action };
    return emitHostRequest(actionName, { requestId, videoId, language: state.language });
  }

  function requestPayment(pass) {
    if (!['express', 'pro'].includes(pass)) return null;
    if (hostPending.payment) return hostPending.payment.requestId;
    const requestId = nextRequestId('payment');
    hostPending.payment = { requestId, pass };
    return emitHostRequest('payment.request', {
      requestId,
      pass,
      country: state.country,
      language: state.language
    });
  }

  function completedResponse(requestId, kind, payload) {
    if (!safeRequestId(requestId)) return false;
    const prior = hostTerminalResponses.get(requestId);
    if (!prior) return false;
    if (prior.kind !== kind) return false;
    return JSON.stringify(prior.payload) === JSON.stringify(payload);
  }

  function rememberTerminal(requestId, kind, payload) {
    hostTerminalResponses.set(requestId, { kind, payload });
    while (hostTerminalResponses.size > 96) {
      const first = hostTerminalResponses.keys().next().value;
      hostTerminalResponses.delete(first);
    }
  }

  function receiveCapture(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !Number.isInteger(Number(input.scene)) ||
        Number(input.scene) < 1 || Number(input.scene) > 4 || !['success', 'error', 'cancelled'].includes(input.status)) return false;
    const scene = Number(input.scene);
    const pending = hostPending.capture;
    if (!pending || pending.requestId !== input.requestId || pending.scene !== scene) {
      return completedResponse(input.requestId, 'capture', input);
    }
    if (input.status === 'success' && (!safeVideoId(input.videoId) || !absoluteMediaUri(input.videoUri) ||
        (input.posterUri != null && !absoluteMediaUri(input.posterUri)))) return false;
    if (input.duration != null && (!Number.isFinite(Number(input.duration)) || Number(input.duration) < 0)) return false;
    hostPending.capture = null;
    if (input.status === 'success') {
      const record = {
        requestId: input.requestId,
        scene,
        videoId: input.videoId,
        videoUri: input.videoUri,
        posterUri: input.posterUri || null
      };
      // The native implementation currently embeds its creation UUID in its
      // opaque ID. Compare it only when both IDs match that native grammar; do
      // not derive or manufacture IDs. Android still checks exact IDs on render.
      const sessionOf = id => /^capture-([0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12})-S[1-4]-[0-9a-f]+$/i.exec(id)?.[1]?.toLowerCase();
      const incomingSession = sessionOf(record.videoId);
      const existing = Object.values(captureRecords).map(item => sessionOf(item.videoId)).filter(Boolean);
      if (incomingSession && existing.some(id => id !== incomingSession)) captureRecords = Object.create(null);
      // Android sends success before the review: preserve the previous accepted
      // reference until the native acceptance transition has actually happened.
      if (native()) pendingCaptureRecord = record;
      else captureRecords[String(scene)] = record; // standalone host-test simulation
      persistCaptureRefs();
      state.scene = scene - 1;
    }
    rememberTerminal(input.requestId, 'capture', input);
    persistUiCheckpoint();
    return true;
  }

  function renderResponseIsDuplicate(input) {
    return renderState.requestId === input.requestId && renderState.renderStatus === 'ready' &&
      input.renderStatus === 'ready' && input.videoId === renderState.videoId && input.videoUri === renderState.videoUri;
  }

  function receiveRender(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !['pending', 'rendering', 'ready', 'error'].includes(input.renderStatus)) return false;
    if (renderResponseIsDuplicate(input)) return true;
    const pending = hostPending.render;
    if (!pending || pending.requestId !== input.requestId) return completedResponse(input.requestId, 'render', input);
    const currentProgress = Number.isFinite(renderState.progress) ? renderState.progress : null;
    if (input.progress != null && (!Number.isFinite(Number(input.progress)) || Number(input.progress) < 0 || Number(input.progress) > 100)) return false;
    if (input.renderStatus === 'rendering' && input.progress != null && Number(input.progress) >= 100) return false;
    if (input.progress != null && currentProgress != null && Number(input.progress) < currentProgress) return false;
    if (renderState.renderStatus === 'ready' || renderState.renderStatus === 'error') return false;
    if (input.renderStatus === 'ready' && (!safeVideoId(input.videoId) || !absoluteMediaUri(input.videoUri) ||
        (input.posterUri != null && !absoluteMediaUri(input.posterUri)))) return false;
    if (input.duration != null && (!Number.isFinite(Number(input.duration)) || Number(input.duration) < 0)) return false;
    renderState = {
      requestId: input.requestId,
      renderStatus: input.renderStatus,
      progress: input.progress == null ? currentProgress : Number(input.progress),
      videoId: input.videoId || null,
      videoUri: input.videoUri || null,
      posterUri: input.posterUri || null,
      duration: input.duration == null ? null : Number(input.duration),
      aspectRatio: input.aspectRatio || null,
      errorMessage: typeof input.errorMessage === 'string' ? input.errorMessage.slice(0, 300) : null
    };
    if (input.renderStatus === 'ready' || input.renderStatus === 'error') {
      hostPending.render = null;
      rememberTerminal(input.requestId, 'render', input);
    }
    if (input.renderStatus === 'ready') {
      // Ne pas effacer les références des prises ou les réponses à la fin
      // du montage. Leur conservation effective dépend aussi de l'hôte natif.
      showFinalResult({
        requestId: input.requestId,
        videoId: input.videoId,
        videoUrl: input.videoUri,
        posterUri: input.posterUri,
        duration: input.duration,
        aspectRatio: input.aspectRatio
      });
    } else if (pageName() === 'suite/index.html' && params.get('ecran') === 'chargement' && window.vitrineLoading) {
      // Le pourcentage est une donnée du moteur corrélée à cette demande,
      // jamais une estimation locale ni celui de la démonstration.
      try { window.vitrineLoading.setProgress(renderState.progress); } catch (_) {}
      if (input.renderStatus === 'error') showStatus(state.language === 'en'
        ? 'Rendering failed. Your creation requires recovery.'
        : 'Le montage a échoué. Ta création doit être récupérée.');
    } else if (pageName() === 'resultat/index.html' && window.vitrineResultat && typeof window.vitrineResultat.setRenderResult === 'function') {
      try { window.vitrineResultat.setRenderResult(renderState); } catch (_) {}
    }
    return true;
  }

  function receiveAction(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !safeVideoId(input.videoId) ||
        !['pending', 'success', 'error'].includes(input.status)) return false;
    const actionName = input.action === 'save' ? 'export.save' : input.action === 'share' ? 'share.whatsapp' : null;
    if (!actionName) return false;
    const pending = hostPending.actions[actionName];
    if (!pending || pending.requestId !== input.requestId || pending.videoId !== input.videoId) {
      return completedResponse(input.requestId, 'action', input);
    }
    if (input.status === 'pending') {
      if (window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
        try { window.vitrineResultat.setActionState({ action: pending.action, videoId: input.videoId, status: 'pending' }); } catch (_) {}
      }
      return true;
    }
    delete hostPending.actions[actionName];
    rememberTerminal(input.requestId, 'action', input);
    if (window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
      try { window.vitrineResultat.setActionState({ action: pending.action, videoId: input.videoId, status: input.status }); } catch (_) {}
    }
    return true;
  }

  function receivePayment(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !['success', 'error', 'cancelled'].includes(input.status)) return false;
    const pending = hostPending.payment;
    if (!pending || pending.requestId !== input.requestId) return completedResponse(input.requestId, 'payment', input);
    if (input.status === 'success') {
      hostPending.payment = null;
      rememberTerminal(input.requestId, 'payment', input);
      return navigate('etapes/index.html', { ecran: pending.pass === 'pro' ? 'actif-pro' : 'actif-express' });
    }
    hostPending.payment = null;
    rememberTerminal(input.requestId, 'payment', input);
    if (window.vitrinePass && typeof window.vitrinePass.setPaymentPending === 'function') {
      window.vitrinePass.setPaymentPending(false);
    }
    // Annulation ou échec : pas d'activation, conserver le résultat et proposer
    // le retour gratuit ou une nouvelle tentative depuis le choix du pays.
    return navigate('suite/index.html', { ecran: 'echec' });
  }

  function nativeCaptureRetry(scene) {
    return requestCaptureRetry(scene);
  }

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
  function validCaptureRef(item) {
    return !!item && Number.isInteger(item.scene) && item.scene >= 1 && item.scene <= 4 &&
      safeRequestId(item.requestId) && safeVideoId(item.videoId) && absoluteMediaUri(item.videoUri) &&
      (item.posterUri == null || absoluteMediaUri(item.posterUri));
  }
  function persistCaptureRefs() {
    writeJson(CAPTURE_REFS_KEY, { version: 1, captures: Object.values(captureRecords), pending: pendingCaptureRecord });
  }
  function loadCaptureRefs() {
    const saved = readJson(CAPTURE_REFS_KEY, null);
    if (!saved || saved.version !== 1 || !Array.isArray(saved.captures) || saved.captures.length > 4) return;
    const refs = Object.create(null);
    for (const record of saved.captures) {
      if (!validCaptureRef(record) || refs[String(record.scene)]) return;
      refs[String(record.scene)] = record;
    }
    if (saved.pending != null && !validCaptureRef(saved.pending)) return;
    captureRecords = refs;
    pendingCaptureRecord = saved.pending || null;
  }
  function promotePendingCapture() {
    if (!pendingCaptureRecord) return;
    captureRecords[String(pendingCaptureRecord.scene)] = pendingCaptureRecord;
    pendingCaptureRecord = null;
    persistCaptureRefs();
  }
  const langOf = value => value === 'en' ? 'en' : 'fr';
  const params = new URLSearchParams(location.search);
  const stored = readJson(STATE_KEY);
  loadCaptureRefs();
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
    // Legacy package IDs do not encode a specialty: it must come from the
    // native checkpoint, never be guessed from the package name.
    if (/^BEAUTE-T1-ADAPTE$/i.test(id)) return { sector: 'beaute', format: 'b1' };
    if (/^BEAUTE-T2$/i.test(id)) return { sector: 'beaute', format: 'b2' };
    const common = /^(COMMERCE|RESTAURATION)-T([1-5])$/i.exec(id);
    if (common) {
      const family = common[1].toUpperCase();
      const suffix = common[2];
      if (family === 'COMMERCE' && ['1', '2', '3', '4'].includes(suffix)) {
        return { sector: 'commerce', format: `t${suffix}` };
      }
      if (family === 'RESTAURATION' && ['1', '2', '3', '5'].includes(suffix)) {
        return { sector: 'restauration', format: suffix === '5' ? 'r4' : `r${suffix}` };
      }
      return {};
    }
    const beauty = /^BEAUTE-(COIFFEUR|COIFFEUSE|ESTHETICIENNE)-T([124])$/i.exec(id);
    if (!beauty) return {};
    return { sector: 'beaute', specialty: beauty[1].toLowerCase(), format: `b${beauty[2]}` };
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
    if (nativeRestoreComplete) {
      try { sessionStorage.setItem(NATIVE_RESTORE_MARKER, '1'); } catch (_) {}
    }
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
    if (next === 's-intro') {
      const intro = document.querySelector('#content > p');
      if (intro) intro.textContent = state.language === 'en'
        ? 'Discover how Vitrine Vidéo can help you.'
        : 'Découvre comment Vitrine Vidéo peut t’aider.';
    }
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
    // Never infer blank responses from an unrelated document: in particular the
    // native capture entry is also reachable from Parle fort, without a form.
    if (screenForLocation() !== 's-questions' || !document.getElementById('q-nom')) return;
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
      box.style.cssText = 'margin:10px auto;padding:10px 14px;max-width:640px;border-radius:12px;background:#FFF4E6;color:#712700;font:600 13px/1.45 Arial,sans-serif;text-align:center;';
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
      badge.style.cssText = 'margin:8px auto 12px;padding:6px 10px;max-width:calc(100% - 24px);border-radius:8px;background:#071558;color:#fff;font:700 10px/1.35 Arial,sans-serif;text-align:center;';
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

  // Aucune offre ne peut commencer une nouvelle création. Le résultat et les
  // références de prises restent intacts jusqu'à l'action explicite au résultat.
  function returnToExistingResult() {
    const result = readJson(RESULT_KEY, {});
    if (safeVideoId(result.videoId) && absoluteMediaUri(result.videoUrl)) {
      return navigate('resultat/index.html');
    }
    showStatus(state.language === 'en'
      ? 'The previous video is unavailable. Please check your creation.'
      : 'La vidéo précédente est indisponible. Vérifie ta création.');
    document.getElementById('vitrine-lot17-native-status')?.scrollIntoView({block: 'nearest'});
  }
  let pendingResultRestart = false;

  // The native dispatcher already handles CameraX/review overlays before
  // calling this same controller. All visible web back actions enter here too.
  function handleBack() {
    const dialog = Array.from(document.querySelectorAll('dialog[open]')).pop();
    if (dialog) {
      if (typeof dialog.close === 'function') dialog.close();
      else dialog.removeAttribute('open');
      if (dialog.id === 'vitrine-template-confirm') dialog.remove();
      return 'HANDLED';
    }
    const current = state.screenId || screenForLocation();
    // Le résultat ne propose pas de retour : consommer la demande côté pont.
    // La gestion de l'hôte Android avant chargement du pont reste à vérifier.
    if (['s-result','s-active-express','s-active-pro'].includes(current) || pageName() === 'resultat/index.html') return 'HANDLED';
    // La présentation des offres est ouverte depuis la vidéo : le retour
    // restaure cette même vidéo, jamais une nouvelle création / secteur.
    if (current === 's-abonnement') { returnToExistingResult(); return 'HANDLED'; }
    if (current === 's-questions') persistQuestions();
    const common = { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined };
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
      's-montre': state.sector === 'beaute'
        ? ['parcours/index.html', { ecran: 'formats-beaute', specialite: state.specialty }]
        : ['formats/index.html', { secteur: state.sector || 'commerce' }],
      's-questions': ['index.html', common],
      's-guide-intro': ['suite/index.html', { ecran: 'questions', format: state.format }],
      's-film-intro': ['scenes/guide.html', { ...common, scene: state.scene + 1 }],
      's-capture': state.scene === 0
        ? ['avant-tournage/guide-intro.html', { ...common, scene: 1 }]
        : ['scenes/guide.html', { ...common, scene: state.scene }],
      's-review': ['scenes/guide.html', { ...common, scene: state.scene + 1 }],
      's-pays': ['etapes/index.html', { ecran: 'abonnement' }],
      's-pass': ['pays/index.html', {}],
      's-no-network': ['resultat/index.html', {}],
      's-expire': ['etapes/index.html', { ecran: 'abonnement' }],
      's-echec': ['pass/index.html', { country: state.country }],
    }[current];
    if (current === 's-loading') {
      showStatus(state.language === 'en' ? 'Please wait for the current operation.' : 'Patiente pendant l’opération en cours.');
      return 'HANDLED';
    }
    if (!back) return 'EXIT_APP';
    navigate(back[0], back[1]);
    return 'HANDLED';
  }

  function chooseTemplate(sector, format, specialty) {
    const templateId = selectedTemplateId(format, sector, specialty);
    if (!templateId) return;
    let known = '';
    try { known = sessionStorage.getItem(SELECTED_TEMPLATE_KEY) || ''; } catch (_) {}
    const hasDraft = Object.values(state.answers || {}).some(value => String(value || '').trim()) ||
      Object.keys(captureRecords).length > 0 || !!pendingCaptureRecord;
    const proceed = () => {
      if (native() && !hasNative('onTemplateSelected')) {
        showStatus(state.language === 'en' ? 'Template selection is unavailable.' : 'La sélection du modèle est indisponible.');
        return;
      }
      if (known !== templateId) {
        // An explicit selection of another model causes native to start a new
        // creation; only after confirmation discard the old web projection.
        if (hasDraft) {
          state.answers = {};
          captureRecords = Object.create(null);
          pendingCaptureRecord = null;
          persistCaptureRefs();
          try {
            Object.keys(sessionStorage).filter(key => key.startsWith('vitrine-preview-answers-')).forEach(key => sessionStorage.removeItem(key));
          } catch (_) {}
        }
        callNative('onTemplateSelected', templateId);
        try { sessionStorage.setItem(SELECTED_TEMPLATE_KEY, templateId); } catch (_) {}
      }
      state.sector = sector; state.format = format; state.specialty = specialty || null;
      navigate('index.html', { format, specialite: sector === 'beaute' ? state.specialty : undefined });
    };
    if (known === templateId || !hasDraft) return proceed();
    if (document.getElementById('vitrine-template-confirm')) return;
    const dialog = document.createElement('dialog');
    dialog.id = 'vitrine-template-confirm';
    dialog.setAttribute('aria-labelledby', 'vitrine-template-confirm-title');
    dialog.style.cssText = 'max-width:min(90vw,420px);padding:24px;border:0;border-radius:18px;color:#071558;background:#fff;font:16px/1.45 Arial,sans-serif;box-shadow:0 8px 32px #0005';
    const title = document.createElement('h2'); title.id = 'vitrine-template-confirm-title';
    title.textContent = state.language === 'en' ? 'Change template?' : 'Changer de modèle ?';
    const text = document.createElement('p');
    text.textContent = state.language === 'en'
      ? 'Changing templates starts a new creation. The current answers and takes will be removed.'
      : 'Changer de modèle démarre une nouvelle création. Les réponses et prises de la création actuelle seront supprimées.';
    const cancel = document.createElement('button'); cancel.type = 'button';
    cancel.textContent = state.language === 'en' ? 'Keep my creation' : 'Garder ma création';
    const confirm = document.createElement('button'); confirm.type = 'button';
    confirm.textContent = state.language === 'en' ? 'Start a new creation' : 'Démarrer une nouvelle création';
    [cancel, confirm].forEach(button => { button.style.cssText = 'min-height:48px;margin:6px;padding:10px 14px;border:0;border-radius:12px;font:700 15px Arial,sans-serif;cursor:pointer'; });
    cancel.style.background = '#F2F6FC'; cancel.style.color = '#071558';
    confirm.style.background = '#FF9200'; confirm.style.color = '#071558';
    const dismiss = () => { if (typeof dialog.close === 'function' && dialog.open) dialog.close(); dialog.remove(); };
    cancel.onclick = dismiss;
    confirm.onclick = () => { dismiss(); proceed(); };
    dialog.addEventListener('close', () => dialog.remove(), { once: true });
    dialog.append(title, text, cancel, confirm); document.body.append(dialog);
    if (typeof dialog.showModal === 'function') dialog.showModal(); else dialog.setAttribute('open', '');
    cancel.focus();
  }

  function dispatchRoute(event) {
    const detail = event.detail || {};
    const action = detail.action;
    if (event.cancelable) event.preventDefault();
    if (action === 'back') return handleBack();

    if (event.type === 'vitrine:etapes-action') {
      state.language = langOf(detail.selected || detail.language || state.language);
      if (detail.screen === 'langue' && action === 'language') {
        persistState();
        callNative('setLanguage', state.language);
        return;
      }
      if (detail.screen === 'langue' && action === 'next') return navigate('etapes/index.html', { ecran: 'accueil' });
      if (detail.screen === 'accueil' && action === 'next') return navigate('parcours/index.html', { ecran: 'secteurs' });
      if (detail.screen === 'abonnement' && action === 'next') return navigate('pays/index.html');
      if (action === 'plans') return navigate('etapes/index.html', { ecran: 'abonnement' });
      if (action === 'restart') return returnToExistingResult();
      // Continuer après activation ne doit pas perdre le résultat de l'export.
      if (action === 'continue' && ['actif-express', 'actif-pro'].includes(detail.screen)) {
        const result = readJson(RESULT_KEY, {});
        if (safeVideoId(result.videoId) && absoluteMediaUri(result.videoUrl)) return navigate('resultat/index.html');
        return showStatus(state.language === 'en' ? 'The previous video is not available. Return to your advertisement.' : 'La vidéo précédente est indisponible. Reviens à ta publicité.');
      }
      if (action === 'retry' && detail.screen === 'hors-ligne') {
        // Méthode déjà exposée par l'hôte : vérification Android du réseau validé.
        // Ni navigator.onLine ni un appel HTTP local ne prouve l'accès Internet.
        const online = callNative('getValidatedNetwork');
        if (online !== true) return showStatus(online === false
          ? (state.language === 'en' ? 'Internet is still unavailable. Try again.' : 'La connexion Internet est toujours indisponible. Réessaie.')
          : (state.language === 'en' ? 'Network verification is unavailable in this preview.' : 'La vérification réseau est indisponible dans cet aperçu.'));
        const result = readJson(RESULT_KEY, {});
        if (!safeVideoId(result.videoId) || !absoluteMediaUri(result.videoUrl)) return showStatus(state.language === 'en' ? 'The previous video is not available.' : 'La vidéo précédente est indisponible.');
        return navigate('resultat/index.html');
      }
      return;
    }

    if (event.type === 'vitrine:parcours-action') {
      state.language = langOf(detail.language || state.language);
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
        return chooseTemplate('beaute', detail.choice || state.format, state.specialty || 'coiffeur');
      }
      return;
    }

    if (event.type === 'vitrine:presentation-action') {
      const screen = detail.screen || params.get('ecran');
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
      if (action === 'select' && detail.format) return chooseTemplate(sector, detail.format, null);
      return;
    }

    if (event.type === 'vitrine:montre-action') {
      state.format = detail.format || state.format;
      state.language = langOf(detail.language || state.language);
      if (action === 'next') return navigate('suite/index.html', { ecran: 'questions', format: state.format });
      return;
    }

    if (event.type === 'vitrine:suite-action') {
      state.format = detail.format || state.format;
      state.language = langOf(detail.language || state.language);
      if (action === 'restart' && detail.screen === 'echec') {
        const result = readJson(RESULT_KEY, {});
        if (safeVideoId(result.videoId) && absoluteMediaUri(result.videoUrl)) return navigate('resultat/index.html');
        return showStatus(state.language === 'en' ? 'The previous video is not available.' : 'La vidéo précédente est indisponible.');
      }
      if (action === 'restart') return returnToExistingResult();
      if (action === 'retry' && detail.screen === 'echec') return navigate('pays/index.html');
      if (action === 'retry') return navigate('etapes/index.html', { ecran: 'abonnement' });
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
        if (action === 'next') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
      } else if (screen === 'parle-fort') {
        if (action === 'start') return requestCapture(state.scene + 1);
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
      if (action === 'decline') return navigate('suite/index.html', { ecran: 'echec' });
      if (action === 'restart') return returnToExistingResult();
      if (action === 'choose' && detail.pass) {
        // The available pass pages are explicitly a local test simulation. The
        // native host confirms the durable test ledger through the same correlated
        // request boundary as the other external operations.
        return requestPayment(detail.pass);
      }
      return;
    }

    if (event.type === 'vitrine:scene-action') {
      state.format = detail.format || state.format;
      state.specialty = detail.specialty || state.specialty;
      state.language = langOf(detail.language || state.language);
      const sceneOneBased = Number(detail.scene) || (state.scene + 1);
      state.scene = Math.max(0, Math.min(3, sceneOneBased - 1));
      if (action === 'start-filming') return navigate('avant-tournage/parle-fort.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: state.scene + 1 });
      return;
    }

    if (event.type === 'vitrine:review-action') {
      state.format = detail.format || state.format;
      state.specialty = detail.specialty || state.specialty;
      state.scene = Math.max(0, Math.min(3, (Number(detail.scene) || 1) - 1));
      if (action === 'retake') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
      if (action === 'next-scene') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 2 });
      if (action === 'editing') return requestRender();
      return;
    }

    if (event.type === 'vitrine:result-action') {
      if (action === 'render-retry') return requestRenderRetry();
      if (action === 'share') return requestOutputAction('share', detail.videoId);
      if (action === 'save') return requestOutputAction('save', detail.videoId);
      if (action === 'restart') {
        if (!hasNative('startNewSessionFromUi')) return showStatus(state.language === 'en'
          ? 'Starting a new creation requires the Android app.'
          : 'Pour recommencer une création, utilise l’application Android.');
        pendingResultRestart = true;
        return callNative('startNewSessionFromUi');
      }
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
    put('q-promo', 'promo');
    put('q-fin', 'fin');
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
    const next = { language: state.language };
    if (result.videoUrl && safeVideoId(result.videoId)) {
      next.renderStatus = 'ready';
      next.requestId = safeRequestId(result.requestId) ? result.requestId : undefined;
      next.videoId = result.videoId;
      next.videoUri = result.videoUrl;
      if (result.posterUri) next.posterUri = result.posterUri;
      if (Number.isFinite(Number(result.duration))) next.duration = Number(result.duration);
      if (result.aspectRatio) next.aspectRatio = result.aspectRatio;
    }
    if (next.requestId === undefined) delete next.requestId;
    if (Number.isInteger(credits) && credits >= 0) next.credits = credits;
    try { window.vitrineResultat.setState(next); } catch (error) { console.error('Lot 17 result state failed', error); }
  }

  function applyRestoredPageState() {
    updateStateFromLocation();
    if (pageName() === 'suite/index.html') {
      window.setTimeout(() => {
        restoredUi.__applying = true;
        applyAnswerMap({ ...(state.answers || {}), ...restoredCanonicalResponses });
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
    if (Number(saved.protocolVersion) !== HOST_PROTOCOL_VERSION) throw Error('Version de restauration native inconnue');
    const candidateUi = parseJson(saved.uiStateJson, {});
    const fromUi = candidateUi && typeof candidateUi === 'object' ? candidateUi : {};
    const fromTemplate = selectionFromTemplate(saved.templateId || fromUi.templateId);
    if (/^BEAUTE-(?:T1-ADAPTE|T2)$/i.test(String(saved.templateId || '')) &&
        !['coiffeur', 'coiffeuse', 'estheticienne'].includes(fromUi.specialty || saved.specialty)) {
      throw Error('Spécialité absente du brouillon Beauté');
    }
    const candidateScreen = String(saved.screenId || fromUi.screenId || 's-lang');
    const candidateScene = Math.max(0, Math.min(3, Number(fromUi.sceneIndex ?? saved.sceneIndex ?? state.scene) || 0));
    const candidateCaptures = Object.create(null);
    const nativeCaptures = Array.isArray(saved.validatedCaptures) ? saved.validatedCaptures : [];
    let previousCaptureScene = 0;
    for (const item of nativeCaptures) {
      const scene = Number(item && item.scene);
      if (scene <= previousCaptureScene || !Number.isInteger(scene) || scene < 1 || scene > 4 ||
          !safeVideoId(item.videoId) || !absoluteMediaUri(item.videoUri)) {
        throw Error('État natif de prise invalide ou hors ordre');
      }
      previousCaptureScene = scene;
      if (item.posterUri != null && !absoluteMediaUri(item.posterUri)) throw Error('URI poster native invalide');
      if (candidateCaptures[String(scene)]) throw Error('Scène native dupliquée');
      candidateCaptures[String(scene)] = {
        requestId: safeRequestId(item.requestId) ? item.requestId : `restored-capture-${scene}`,
        scene,
        videoId: item.videoId,
        videoUri: item.videoUri,
        posterUri: item.posterUri || null
      };
    }
    // Validate the complete snapshot before changing the live controller state.
    const wantsLatestResult = saved.restoreLatestResult === true;
    if (wantsLatestResult && (!saved.videoUrl || !safeVideoId(saved.videoId) || saved.renderStatus !== 'ready')) {
      throw Error('Résultat natif incomplet');
    }
    const candidateResult = wantsLatestResult
      ? { videoUrl: saved.videoUrl, videoId: saved.videoId, credits: saved.credits, posterUri: saved.posterUri }
      : null;
    if (candidateResult && !absoluteMediaUri(candidateResult.videoUrl)) throw Error('URI du résultat natif invalide');
    if (candidateResult && candidateResult.posterUri != null && !absoluteMediaUri(candidateResult.posterUri)) {
      throw Error('URI poster du résultat natif invalide');
    }
    if (!candidateScreen.match(/^s-[a-z0-9-]{1,56}$/) || !RESTORABLE_SCREENS.has(candidateScreen)) {
      throw Error('Écran natif invalide');
    }
    if (saved.responses != null && (typeof saved.responses !== 'object' || Array.isArray(saved.responses) ||
        Object.values(saved.responses).some(value => typeof value !== 'string'))) {
      throw Error('Réponses natives invalides');
    }

    restoredUi = fromUi;
    Object.assign(state, {
      language: langOf(fromUi.language || fromUi.lang || saved.language || state.language),
      sector: fromUi.sector || saved.sector || fromTemplate.sector || state.sector,
      specialty: fromUi.specialty || saved.specialty || fromTemplate.specialty || state.specialty,
      format: fromUi.format || saved.format || fromTemplate.format || state.format,
      country: fromUi.country || saved.country || state.country,
      answers: saved.responses || state.answers,
      scene: candidateScene
    });
    captureRecords = candidateCaptures;
    pendingCaptureRecord = null;
    if (saved.templateId && (saved.templateId === selectedTemplateId() ||
        /^BEAUTE-(?:T1-ADAPTE|T2)$/i.test(String(saved.templateId)))) {
      try { sessionStorage.setItem(SELECTED_TEMPLATE_KEY, selectedTemplateId()); } catch (_) {}
    }
    // A native restore is authoritative over any stale per-format browser cache.
    try { sessionStorage.removeItem(`vitrine-preview-answers-${state.format}`); } catch (_) {}
    persistCaptureRefs();
    nativeProtocolRestored = true;
    if (candidateResult) {
      const result = readJson(RESULT_KEY, {});
      Object.assign(result, candidateResult);
      writeJson(RESULT_KEY, result);
    }
    const savedScreen = candidateScreen;
    const target = routeForScreen(savedScreen, saved);
    const targetUrl = route(target[0], target[1]);
    try { sessionStorage.setItem(NATIVE_RESTORE_MARKER, '1'); } catch (_) {}
    persistState();
    if (location.href !== targetUrl) location.replace(targetUrl);
    else {
      notifyScreen(savedScreen);
      applyRestoredPageState();
    }
    // Native persists the applied checkpoint only after this return value has
    // been validated. Preserve form inputs rather than replacing them with a
    // three-field checkpoint during a successful restore.
    return JSON.stringify({ ...fromUi, screenId: savedScreen, sceneIndex: state.scene,
      templateId: selectedTemplateId(), language: state.language, sector: state.sector,
      specialty: state.specialty, format: state.format, country: state.country,
      answers: state.answers, inputs: fromUi.inputs && typeof fromUi.inputs === 'object' ? fromUi.inputs : {} });
  }

  function showFinalResult(raw) {
    const data = parseJson(raw, {});
    const videoUrl = data.videoUri || data.videoUrl || data.url || '';
    const duration = data.duration == null ? null : Number(data.duration);
    if (!safeVideoId(data.videoId) || !absoluteMediaUri(videoUrl) ||
        (data.posterUri != null && !absoluteMediaUri(data.posterUri)) ||
        (duration != null && (!Number.isFinite(duration) || duration < 0))) {
      showStatus(state.language === 'en' ? 'The verified video is not available.' : 'La vidéo vérifiée n’est pas disponible.');
      return false;
    }
    const storedResult = readJson(RESULT_KEY, {});
    const sameStoredVideo = storedResult.videoId === data.videoId && storedResult.videoUrl === videoUrl;
    const resolvedRequestId = safeRequestId(data.requestId)
      ? data.requestId
      : (sameStoredVideo && safeRequestId(storedResult.requestId) ? storedResult.requestId : undefined);
    const result = {
      requestId: resolvedRequestId,
      videoUrl,
      videoId: data.videoId,
      posterUri: data.posterUri || null,
      duration,
      aspectRatio: data.aspectRatio || null,
      credits: Number.isInteger(Number(data.credits)) ? Number(data.credits) : undefined
    };
    writeJson(RESULT_KEY, result);
    renderState = {
      requestId: resolvedRequestId || renderState.requestId,
      renderStatus: 'ready',
      progress: 100,
      videoId: result.videoId,
      videoUri: result.videoUrl,
      posterUri: result.posterUri,
      duration: result.duration,
      aspectRatio: result.aspectRatio,
      errorMessage: null
    };
    if (hostPending.render && (!data.requestId || hostPending.render.requestId === data.requestId)) hostPending.render = null;
    state.screenId = 's-result';
    navigate('resultat/index.html');
    return true;
  }

  function playerState() {
    if (!window.vitrineResultat || typeof window.vitrineResultat.getState !== 'function') return null;
    try {
      const value = window.vitrineResultat.getState();
      return value && typeof value === 'object' ? {
        usable: !!value.usable,
        renderStatus: value.renderStatus || renderState.renderStatus,
        paused: !!document.querySelector('#video')?.paused,
        position: Number.isFinite(document.querySelector('#video')?.currentTime) ? document.querySelector('#video').currentTime : null,
        duration: Number.isFinite(document.querySelector('#video')?.duration) ? document.querySelector('#video').duration : null
      } : null;
    } catch (_) {
      return null;
    }
  }

  function currentInstruction() {
    const scene = Math.max(1, Math.min(4, state.scene + 1));
    const data = window.vitrineSceneData;
    const entry = data && data.scenes && data.scenes[state.format] && data.scenes[state.format][state.language]
      ? data.scenes[state.format][state.language][scene - 1]
      : null;
    const text = entry && typeof entry.instruction === 'string' && !entry.instruction.includes('{')
      ? entry.instruction
      : null;
    return { text, textKind: text ? 'instruction' : 'scene-title' };
  }

  function parcoursState() {
    const captures = Object.values(captureRecords).sort((a, b) => a.scene - b.scene).map(item => ({ ...item }));
    return {
      version: HOST_PROTOCOL_VERSION,
      screenId: state.screenId || screenForLocation(),
      currentScene: state.scene + 1,
      language: state.language,
      sector: state.sector,
      specialty: state.specialty,
      format: state.format,
      answers: { ...(state.answers || {}) },
      instruction: currentInstruction(),
      captures,
      validatedScenes: captures.filter(item => item.videoId && (!native() ||
        (hasNative('hasValidatedScene') && callNative('hasValidatedScene', item.scene - 1) === true))).map(item => item.scene),
      renderStatus: renderState.renderStatus,
      render: { ...renderState },
      player: playerState()
    };
  }

  function onOutputResult(raw) {
    const result = parseJson(raw, {});
    entitlementFrom(result.entitlement || {});
    const english = state.language === 'en';
    if (result.status === 'no_credit') return navigate('etapes/index.html', { ecran: 'abonnement' });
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

  // Public parent-window contract used by the native host and by browser harnesses.
  // It is intentionally the only place where native operation responses enter the
  // official pages.
  window.vitrineParcours = {
    receiveCapture,
    receiveRender,
    receiveAction,
    receivePayment,
    requestCapture,
    requestCaptureRetry: nativeCaptureRetry,
    requestRender,
    requestRenderRetry,
    invalidateCapture,
    getState: parcoursState
  };

  window.VitrineNativeCallback = {
    restoreResponses,
    restoreSessionUi,
    getUiCheckpointJson: () => JSON.stringify(currentUiCheckpoint()),
    markNativeRestoreComplete: () => {
      nativeRestoreComplete = true;
      try { sessionStorage.setItem(NATIVE_RESTORE_MARKER, '1'); } catch (_) {}
      window.__vitrineNativeRestoreComplete = true;
    },
    applySystemInsets: (top, right, bottom, left, keyboard) => {
      const inset = value => Math.max(0, Math.min(1000, Number(value) || 0));
      window.__vitrineAndroidInsets = { top: inset(top), right: inset(right), bottom: inset(bottom), left: inset(left), keyboard: inset(keyboard) };
      for (const side of ['top', 'right', 'bottom', 'left']) {
        document.documentElement.style.setProperty(`--vitrine-inset-${side}`, `${window.__vitrineAndroidInsets[side]}px`);
      }
      document.documentElement.classList.add('vitrine-host-insets');
    },
    onGuideAudioState: () => {},
    onEntitlementChanged: raw => entitlementFrom(raw),
    onOutputResult,
    showCaptureUnavailable: () => showStatus(state.language === 'en' ? 'Camera unavailable. Your session was kept.' : 'Caméra indisponible. Ta session est conservée.'),
    showFinalResult,
    goToSceneGuide: sceneIndex => {
      const nextIndex = Math.max(0, Math.min(3, Number(sceneIndex) || 0));
      if (pendingCaptureRecord) {
        // Review acceptance moves n to n+1; review Back stays on n. The
        // native progression check is authoritative, not the callback alone.
        if (nextIndex === pendingCaptureRecord.scene && hasNative('hasValidatedScene') &&
            callNative('hasValidatedScene', pendingCaptureRecord.scene - 1) === true) {
          promotePendingCapture();
        } else {
          pendingCaptureRecord = null;
          persistCaptureRefs();
        }
      }
      state.scene = nextIndex;
      navigate('scenes/guide.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: state.scene + 1 });
    },
    setBeautyCaptureComplete: () => navigate('resultat/index.html'),
    resetSessionToBlank: screen => {
      state.answers = {};
      state.scene = 0;
      captureRecords = Object.create(null);
      pendingCaptureRecord = null;
      try {
        sessionStorage.removeItem(CAPTURE_REFS_KEY);
        sessionStorage.removeItem(SELECTED_TEMPLATE_KEY);
        Object.keys(sessionStorage).filter(key => key.startsWith('vitrine-preview-answers-')).forEach(key => sessionStorage.removeItem(key));
      } catch (_) {}
      hostPending.capture = null;
      hostPending.render = null;
      hostPending.payment = null;
      hostPending.actions = Object.create(null);
      renderState = { requestId: null, renderStatus: 'pending', progress: null, videoId: null, videoUri: null, posterUri: null, duration: null, aspectRatio: null, errorMessage: null };
      try { sessionStorage.removeItem(RESULT_KEY); } catch (_) {}
      const restartFromResult = pendingResultRestart;
      pendingResultRestart = false;
      if (restartFromResult) return navigate('parcours/index.html', { ecran: 'secteurs' });
      navigate(screen === 's-result' ? 'resultat/index.html' : 'etapes/index.html', { ecran: screen === 's-result' ? undefined : 'accueil' });
    },
    handleAndroidBack: handleBack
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
  document.addEventListener('vitrine:result-action', dispatchRoute, true);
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

  window.addEventListener('pagehide', () => {
    if (nativeRestoreComplete) {
      try { sessionStorage.setItem(NATIVE_RESTORE_MARKER, '1'); } catch (_) {}
    }
  });

  updateStateFromLocation();
  state.screenId = screenForLocation();
  notifyScreen(state.screenId);
  applyRestoredPageState();
  callNative('onWebReady');
})();
