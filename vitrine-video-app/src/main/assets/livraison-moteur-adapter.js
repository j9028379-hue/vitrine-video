/*
 * Adaptateur de réception — maquette V17, copie isolée.
 *
 * Ce fichier ne contient ni caméra, ni enregistrement, ni montage, ni export.
 * Il traduit les événements des écrans en intentions pour le futur moteur et
 * reçoit les réponses du moteur. Les médias de guide et les audios restent ceux
 * de la maquette ; aucune vidéo de scène ou vidéo finale n'est fabriquée ici.
 */
(() => {
  'use strict';

  if (window.__vitrineLivraisonMoteurAdapterInstalled) return;
  window.__vitrineLivraisonMoteurAdapterInstalled = true;

  const scriptUrl = document.currentScript && document.currentScript.src;
  const ROOT = scriptUrl ? new URL('./', scriptUrl) : (() => {
    const marker = '/mockup/v17/';
    const index = location.pathname.indexOf(marker);
    return index >= 0 ? new URL(location.pathname.slice(0, index + marker.length), location.href) : new URL('./', location.href);
  })();
  const EVENT_OUT = 'vitrine:livraison-moteur';
  const EVENT_IN = 'vitrine:livraison-moteur:entree';
  const STATE_KEY = 'vitrine-livraison-moteur-state-v1';
  const FORMATS = Object.freeze({
    commerce: ['t1', 't2', 't3', 't4'],
    restauration: ['r1', 'r2', 'r3', 'r4']
  });
  const PACK_CONTRACTS = window.vitrinePackContracts && window.vitrinePackContracts.templates
    ? window.vitrinePackContracts.templates : null;
  function packFor(format) {
    return PACK_CONTRACTS && PACK_CONTRACTS[format] ? PACK_CONTRACTS[format] : null;
  }
  function engineFieldsFor(format, fields) {
    const pack = packFor(format);
    const source = qFields(fields);
    if (!pack || !Array.isArray(pack.fields)) return source;
    const result = {};
    pack.fields.forEach(field => {
      const value = Object.prototype.hasOwnProperty.call(source, field.id) ? source[field.id] : '';
      // Optional question keys may be omitted. A schema-required key is sent even
      // when its UI value is empty (notably COMMERCE-T4.fin).
      if (value.trim() || field.requiredKey === true) result[field.engineKey] = value.trim();
    });
    return result;
  }
  // Les identifiants sont ceux du contrat V17. En particulier, r4 ne devient
  // jamais RESTAURATION-T4 : il reste RESTAURATION-T5.
  const TEMPLATE_IDS = Object.freeze({
    commerce: Object.freeze({ t1: 'COMMERCE-T1', t2: 'COMMERCE-T2', t3: 'COMMERCE-T3', t4: 'COMMERCE-T4' }),
    restauration: Object.freeze({ r1: 'RESTAURATION-T1', r2: 'RESTAURATION-T2', r3: 'RESTAURATION-T3', r4: 'RESTAURATION-T5' })
  });
  function templateIdFor(sector, format) {
    const pack = packFor(format);
    if (pack && pack.templateId) return pack.templateId;
    return TEMPLATE_IDS[sector] && TEMPLATE_IDS[sector][format] ? TEMPLATE_IDS[sector][format] : null;
  }
  const emptyRender = () => ({
    requestId: null,
    creationId: null,
    renderStatus: 'pending',
    progress: null,
    videoId: null,
    videoUri: null,
    posterUri: null,
    duration: null,
    aspectRatio: null,
    errorMessage: null
  });

  function readJson(key, fallback) {
    try {
      const value = sessionStorage.getItem(key);
      return value ? JSON.parse(value) : fallback;
    } catch (_) {
      return fallback;
    }
  }

  function qFields(value) {
    const result = {};
    if (!value || typeof value !== 'object' || Array.isArray(value)) return result;
    Object.entries(value).forEach(([key, item]) => {
      if (key.startsWith('q-')) result[key] = item == null ? '' : String(item);
    });
    return result;
  }

  function text(value, max = 256) {
    return typeof value === 'string' && value.trim() && value.length <= max ? value.trim() : null;
  }

  function allowedUri(value) {
    try {
      return typeof value === 'string' && ['http:', 'https:', 'blob:', 'content:'].includes(new URL(value, location.href).protocol);
    } catch (_) {
      return false;
    }
  }

  function cleanCaptures(value) {
    const result = {};
    if (!value || typeof value !== 'object') return result;
    for (let scene = 1; scene <= 4; scene += 1) {
      const item = value[String(scene)] || value[scene];
      if (!item || typeof item !== 'object') continue;
      const videoId = text(item.videoId);
      const videoUri = allowedUri(item.videoUri) ? item.videoUri : null;
      if (!videoId && !videoUri) continue;
      result[String(scene)] = {
        requestId: text(item.requestId) || null,
        creationId: text(item.creationId) || null,
        sceneId: text(item.sceneId) || null,
        videoId,
        videoUri,
        posterUri: allowedUri(item.posterUri) ? item.posterUri : null,
        validated: item.validated === true
      };
    }
    return result;
  }

  function nativeCaptures(value) {
    if (Array.isArray(value)) {
      const keyed = {};
      value.forEach(item => {
        const scene = item && Number(item.scene);
        if (Number.isInteger(scene) && scene >= 1 && scene <= 4) keyed[String(scene)] = item;
      });
      return cleanCaptures(keyed);
    }
    return cleanCaptures(value);
  }

  function cleanRender(value) {
    const base = emptyRender();
    if (!value || typeof value !== 'object') return base;
    return {
      requestId: text(value.requestId) || null,
      creationId: text(value.creationId) || null,
      renderStatus: ['pending', 'rendering', 'ready', 'error'].includes(value.renderStatus) ? value.renderStatus : 'pending',
      progress: Number.isFinite(value.progress) ? Math.max(0, Math.min(100, value.progress)) : null,
      videoId: text(value.videoId) || null,
      videoUri: allowedUri(value.videoUri) ? value.videoUri : null,
      posterUri: allowedUri(value.posterUri) ? value.posterUri : null,
      duration: Number.isFinite(value.duration) && value.duration >= 0 ? value.duration : null,
      aspectRatio: typeof value.aspectRatio === 'string' ? value.aspectRatio.slice(0, 80) : null,
      errorMessage: typeof value.errorMessage === 'string' ? value.errorMessage.slice(0, 300) : null
    };
  }

  const stored = readJson(STATE_KEY, {}) || {};
  const initialParams = new URLSearchParams(location.search);
  const initialFormat = initialParams.get('format') || stored.format || 't1';
  const initialSector = initialParams.get('secteur') === 'restauration'
    ? 'restauration'
    : initialFormat.startsWith('t') ? 'commerce'
      : initialFormat.startsWith('r') ? 'restauration'
        : stored.sector || 'commerce';
  const state = {
    language: initialParams.get('lang') === 'en' || (!initialParams.has('lang') && stored.language === 'en') ? 'en' : 'fr',
    sector: initialSector,
    format: initialFormat,
    specialty: initialParams.get('specialite') || stored.specialty || null,
    scene: Math.max(1, Math.min(4, Number(initialParams.get('scene') || stored.scene) || 1)),
    country: initialParams.get('country') || stored.country || null,
    creationId: text(stored.creationId) || null,
    credits: Number.isInteger(stored.credits) && stored.credits >= 0 ? stored.credits : null,
    offerOrigin: stored.offerOrigin === 'renouvellement' ? 'renouvellement' : 'abonnement',
    answers: qFields(stored.answers),
    captures: cleanCaptures(stored.captures),
    pendingCapture: stored.pendingCapture && typeof stored.pendingCapture === 'object' ? {
      requestId: text(stored.pendingCapture.requestId) || null,
      creationId: text(stored.pendingCapture.creationId) || null,
      scene: Math.max(1, Math.min(4, Number(stored.pendingCapture.scene) || 1)),
      operation: stored.pendingCapture.operation === 'refaire' ? 'refaire' : 'filmer',
      previousVideoId: text(stored.pendingCapture.previousVideoId) || null
    } : null,
    pendingReview: stored.pendingReview && typeof stored.pendingReview === 'object' ? {
      requestId: text(stored.pendingReview.requestId) || null,
      creationId: text(stored.pendingReview.creationId) || null,
      scene: Math.max(1, Math.min(4, Number(stored.pendingReview.scene) || 1)),
      videoId: text(stored.pendingReview.videoId) || null,
      sceneId: text(stored.pendingReview.sceneId) || null,
      advance: stored.pendingReview.advance === 'editing' ? 'editing' : 'next-scene'
    } : null,
    pendingReviewRequest: stored.pendingReviewRequest && typeof stored.pendingReviewRequest === 'object' ? {
      requestId: text(stored.pendingReviewRequest.requestId) || null,
      creationId: text(stored.pendingReviewRequest.creationId) || null,
      scene: Math.max(1, Math.min(4, Number(stored.pendingReviewRequest.scene) || 1)),
      videoId: text(stored.pendingReviewRequest.videoId) || null,
      sceneId: text(stored.pendingReviewRequest.sceneId) || null
    } : null,
    pendingSession: stored.pendingSession && typeof stored.pendingSession === 'object' ? {
      requestId: text(stored.pendingSession.requestId) || null,
      operation: ['reponses', 'reprise'].includes(stored.pendingSession.operation)
        ? stored.pendingSession.operation : 'choix',
      templateId: text(stored.pendingSession.templateId) || null,
      previousTemplateId: text(stored.pendingSession.previousTemplateId) || null,
      creationId: text(stored.pendingSession.creationId) || null,
      allowNewSession: stored.pendingSession.allowNewSession === true
    } : null,
    pendingOutput: stored.pendingOutput && typeof stored.pendingOutput === 'object' ? {
      requestId: text(stored.pendingOutput.requestId) || null,
      creationId: text(stored.pendingOutput.creationId) || null,
      action: stored.pendingOutput.action === 'partager' ? 'partager' : 'enregistrer',
      videoId: text(stored.pendingOutput.videoId) || null
    } : null,
    render: cleanRender(stored.render)
  };
  if (state.render.renderStatus === 'ready' && (!state.render.videoId || !state.render.videoUri)) {
    state.render = emptyRender();
  }
  // Une session native clôturée ne doit jamais réutiliser les prises d'une
  // création précédente après une reprise du stockage Web.
  if (state.creationId) {
    Object.entries(state.captures).forEach(([scene, capture]) => {
      if (capture.creationId && capture.creationId !== state.creationId) delete state.captures[scene];
    });
  }

  function persist() {
    try {
      sessionStorage.setItem(STATE_KEY, JSON.stringify({
        language: state.language,
        sector: state.sector,
        format: state.format,
        specialty: state.specialty,
        scene: state.scene,
        country: state.country,
        creationId: state.creationId,
        credits: state.credits,
        offerOrigin: state.offerOrigin,
        answers: state.answers,
        captures: state.captures,
        pendingCapture: state.pendingCapture,
        pendingReview: state.pendingReview,
        pendingReviewRequest: state.pendingReviewRequest,
        pendingSession: state.pendingSession,
        pendingOutput: state.pendingOutput,
        render: state.render
      }));
    } catch (_) {
      // La maquette reste utilisable si le navigateur interdit le stockage.
    }
  }

  function pageName() {
    const rootPath = ROOT.pathname;
    let path = location.pathname;
    if (path.startsWith(rootPath)) path = path.slice(rootPath.length);
    else {
      const marker = '/mockup/v17/';
      const index = path.indexOf(marker);
      if (index >= 0) path = path.slice(index + marker.length);
    }
    path = path.replace(/^\/+/, '');
    return !path || path.endsWith('/') ? `${path}index.html` : path;
  }

  function params() {
    return new URLSearchParams(location.search);
  }

  function updateFromLocation() {
    const q = params();
    const page = pageName();
    if (q.get('lang') === 'en' || q.get('lang') === 'fr') state.language = q.get('lang');
    if (q.get('format')) state.format = q.get('format');
    if (q.get('specialite')) state.specialty = q.get('specialite');
    if (q.get('country')) state.country = q.get('country');
    if (q.get('scene')) state.scene = Math.max(1, Math.min(4, Number(q.get('scene')) || 1));
    if (q.get('secteur') === 'commerce' || q.get('secteur') === 'restauration') state.sector = q.get('secteur');
    if (page === 'presentations/index.html') {
      const view = q.get('ecran');
      if (['coiffeur', 'coiffeuse', 'estheticienne'].includes(view)) {
        state.sector = 'beaute';
        state.specialty = view;
      } else if (view === 'commerce' || view === 'restauration') state.sector = view;
    }
    if (state.format.startsWith('t')) state.sector = 'commerce';
    if (state.format.startsWith('r')) state.sector = 'restauration';
    if (state.format.startsWith('b')) state.sector = 'beaute';
  }

  function screenForLocation() {
    const page = pageName();
    const view = params().get('ecran');
    if (page === 'etapes/index.html') return ({ langue: 's-lang', accueil: 's-intro', abonnement: 's-abonnement', 'actif-express': 's-active-express', 'actif-pro': 's-active-pro', 'hors-ligne': 's-no-network' })[view] || 's-lang';
    if (page === 'parcours/index.html') return ({ secteurs: 's-sector', specialites: 's-specialty', 'formats-beaute': 's-formats-beaute' })[view] || 's-sector';
    if (page === 'presentations/index.html') return ['coiffeur', 'coiffeuse', 'estheticienne'].includes(view) ? 's-presentation-beaute' : view === 'restauration' ? 's-presentation-resto' : 's-presentation-commerce';
    if (page === 'formats/index.html') return params().get('secteur') === 'restauration' ? 's-formats-resto' : 's-formats-commerce';
    if (page === 'index.html') return 's-montre';
    if (page === 'suite/index.html') return ({ questions: 's-questions', chargement: 's-loading', echec: 's-echec', demarrage: 's-loading' })[view] || 's-questions';
    if (page === 'avant-tournage/guide-intro.html') return 's-guide-intro';
    if (page === 'avant-tournage/parle-fort.html') return 's-film-intro';
    if (page === 'scenes/guide.html') return 's-capture';
    if (page === 'previsualisation/vue.html') return 's-review';
    if (page === 'resultat/index.html') return 's-result';
    if (page === 'pays/index.html') return 's-pays';
    if (page === 'pass/index.html') return params().get('ecran') === 'payer' ? 's-payer' : 's-abo-choix';
    if (page === 'renouvellement/index.html') return 's-renouvellement';
    return 's-lang';
  }

  function makeRequestId(operation) {
    return `livraison-${operation}-${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 9)}`;
  }

  function payload(operation, extra = {}) {
    const value = {
      operation,
      requestId: extra.requestId || makeRequestId(operation),
      creationId: state.creationId || null,
      sector: state.sector,
      format: state.format,
      templateId: templateIdFor(state.sector, state.format),
      specialty: state.sector === 'beaute' ? state.specialty || null : null,
      scene: state.scene,
      language: state.language,
      fields: qFields(state.answers),
      ...extra
    };
    value.fields = qFields(value.fields);
    value.engineFields = engineFieldsFor(state.format, value.fields);
    const pack = packFor(state.format);
    value.packAsset = pack && pack.asset ? pack.asset : null;
    value.packVersion = pack && pack.version ? pack.version : null;
    value.packSha256 = pack && pack.packSha256 ? pack.packSha256 : null;
    return value;
  }

  // Seule sortie du adaptateur : une intention DOM, jamais un appel natif.
  function emit(operation, extra = {}) {
    const detail = payload(operation, extra);
    window.__vitrineLivraisonMoteurLastRequest = detail;
    window.dispatchEvent(new CustomEvent(EVENT_OUT, { detail }));
    return detail;
  }

  function modelParams(extra = {}) {
    return {
      format: state.format,
      ...(state.sector === 'beaute' && state.specialty ? { specialite: state.specialty } : {}),
      ...extra
    };
  }

  let handlingBack = false;
  // A back route can request exactly one document navigation. The next document
  // creates a fresh adapter; until then, a second tap/Android back is ignored.
  let backNavigationPending = false;
  function navigate(path, extra = {}) {
    persist();
    if (handlingBack) backNavigationPending = true;
    if (window.__vitrineScrollSave) window.__vitrineScrollSave();
    const target = new URL(path, ROOT);
    Object.entries({ lang: state.language, ...extra }).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') target.searchParams.set(key, String(value));
    });
    if (handlingBack) {
      try { sessionStorage.setItem('vv-back', '1'); } catch (_) {}
    }
    location.replace(target.href);
  }

  function beautyUnavailable() {
    document.documentElement.dataset.vitrineBeaute = 'bientot';
    const status = document.querySelector('#status');
    if (status) {
      status.hidden = false;
      status.textContent = state.language === 'en' ? 'Hair & Beauty — Soon' : 'Coiffure & Beauté — Bientôt';
    }
    return false;
  }

  function selectTemplate(sector, format) {
    if (sector === 'beaute' || String(format || '').startsWith('b')) return beautyUnavailable();
    if (!FORMATS[sector] || !FORMATS[sector].includes(format)) return false;
    const sameTemplate = state.sector === sector && state.format === format;
    const previousTemplateId = templateIdFor(state.sector, state.format);
    const nextTemplateId = templateIdFor(sector, format);
    const previousCreationId = state.creationId;
    const requestId = makeRequestId('choix');
    if (!sameTemplate) {
      state.answers = {};
      state.captures = {};
      state.render = emptyRender();
      state.pendingCapture = null;
      state.pendingReview = null;
      state.pendingReviewRequest = null;
      state.pendingOutput = null;
      state.creationId = null;
      state.scene = 1;
    }
    state.sector = sector;
    state.format = format;
    state.specialty = null;
    state.pendingSession = {
      requestId,
      operation: 'choix',
      templateId: nextTemplateId,
      previousTemplateId,
      creationId: sameTemplate ? previousCreationId : null,
      allowNewSession: !sameTemplate
    };
    persist();
    emit('choix', { requestId, choice: format, format, sector, specialty: null, fields: {} });
    if (sameTemplate && Object.keys(state.captures).length) return continueScenes();
    return navigate('index.html', { format });
  }

  function continueScenes() {
    const waiting = [1, 2, 3, 4].find(scene => !state.captures[String(scene)] || state.captures[String(scene)].validated === false);
    const scene = waiting || 4;
    state.scene = scene;
    persist();
    const common = modelParams({ scene });
    if (state.captures[String(scene)]) return navigate('previsualisation/vue.html', common);
    if (scene === 1) return navigate('avant-tournage/guide-intro.html', common);
    return navigate('scenes/guide.html', common);
  }

  function requestReview() {
    invalidatePendingSession();
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const capture = state.captures[String(state.scene)];
    const requestId = makeRequestId('relire');
    state.pendingReviewRequest = {
      requestId,
      creationId: state.creationId,
      scene: state.scene,
      videoId: capture && capture.videoId ? capture.videoId : null,
      sceneId: capture && capture.sceneId ? capture.sceneId : null
    };
    persist();
    return emit('relire', {
      requestId,
      creationId: state.creationId,
      scene: state.scene,
      videoId: capture && capture.videoId ? capture.videoId : null,
      sceneId: capture && capture.sceneId ? capture.sceneId : null
    });
  }

  function requestFilming() {
    invalidatePendingSession();
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const scene = state.scene;
    const requestId = makeRequestId('filmer');
    state.pendingCapture = {
      requestId, creationId: state.creationId, scene, operation: 'filmer', previousVideoId: null
    };
    state.pendingReview = null;
    state.pendingReviewRequest = null;
    persist();
    return emit('filmer', { requestId, creationId: state.creationId, scene });
  }

  function requestRetake() {
    invalidatePendingSession();
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const scene = state.scene;
    const previous = state.captures[String(scene)];
    const previousVideoId = previous && previous.videoId ? previous.videoId : null;
    const requestId = makeRequestId('refaire');
    state.pendingCapture = {
      requestId, creationId: state.creationId, scene, operation: 'refaire', previousVideoId
    };
    state.pendingReview = null;
    state.pendingReviewRequest = null;
    // Invalider avant l’événement évite qu’une réponse synchrone soit effacée ensuite.
    delete state.captures[String(scene)];
    persist();
    if (window.vitrineReview && typeof window.vitrineReview.clearCapture === 'function') {
      window.vitrineReview.clearCapture();
    }
    return emit('refaire', { requestId, creationId: state.creationId, scene, previousVideoId });
  }

  function requestValidation(advance) {
    invalidatePendingSession();
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const scene = state.scene;
    const capture = state.captures[String(scene)];
    if (!capture || !capture.videoId || !capture.videoUri) return false;
    if (state.pendingCapture) return false;
    const requestedAdvance = advance === 'editing' ? 'editing' : 'next-scene';
    const nativeAdvance = scene === 4 ? 'editing' : 'next-scene';
    if (requestedAdvance !== nativeAdvance) return false;
    const requestId = makeRequestId('valider');
    state.pendingReview = {
      requestId,
      creationId: state.creationId,
      scene,
      videoId: capture.videoId,
      sceneId: capture.sceneId || null,
      advance: nativeAdvance
    };
    state.pendingReviewRequest = null;
    persist();
    if (window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') {
      window.vitrineReview.setCapturePending(true);
    }
    return emit('valider-scène', {
      requestId,
      scene,
      creationId: state.creationId,
      videoId: capture.videoId,
      sceneId: capture.sceneId || null,
      advance: nativeAdvance
    });
  }

  function requestMontage(retry = false) {
    invalidatePendingSession();
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const scenes = [];
    const missing = [];
    for (let scene = 1; scene <= 4; scene += 1) {
      const capture = state.captures[String(scene)];
      if (!capture || !capture.videoId || !capture.videoUri) missing.push(scene);
      else scenes.push({ scene, videoId: capture.videoId });
    }
    if (missing.length) {
      state.scene = missing[0];
      persist();
      navigate('scenes/guide.html', modelParams({ scene: missing[0] }));
      return null;
    }
    const requestId = makeRequestId('montage');
    state.render = {
      ...emptyRender(),
      requestId,
      creationId: state.creationId,
      renderStatus: 'pending'
    };
    persist();
    // Capture validity is checked by SessionLifecycleManager. Do not send a
    // Web-owned list of validated scenes as an alternative native authority.
    const detail = emit('lancer-montage', { requestId, scenes, retry: retry === true });
    // Un hôte peut répondre de façon synchrone. Ne pas recouvrir une vidéo finale
    // déjà reçue avec l’écran de chargement.
    window.setTimeout(() => {
      if (state.render.requestId === requestId && state.render.renderStatus !== 'ready') {
        navigate('suite/index.html', { ecran: 'chargement', format: state.format });
      }
    }, 0);
    return detail;
  }

  function returnToFinalPreview() {
    if (state.render.renderStatus === 'ready' && state.render.videoUri) return navigate('resultat/index.html', modelParams());
    return navigate('parcours/index.html', { ecran: 'secteurs' });
  }

  function resetCreation(keepAnswers = false) {
    const answers = keepAnswers ? state.answers : {};
    state.answers = answers;
    state.captures = {};
    state.render = emptyRender();
    state.pendingCapture = null;
    state.pendingReview = null;
    state.pendingReviewRequest = null;
    state.pendingSession = null;
    state.pendingOutput = null;
    state.creationId = null;
    state.scene = 1;
    persist();
    emit('reset', { keepAnswers: keepAnswers === true });
  }

  function closeBackLayer() {
    // Overlays belong to the current document. Close only the top one and do
    // not navigate away or erase the session while the user is still there.
    if (window.vitrineSupportPanel && typeof window.vitrineSupportPanel.close === 'function'
      && window.vitrineSupportPanel.close()) return true;
    const dialogs = document.querySelectorAll('dialog[open]');
    const dialog = dialogs[dialogs.length - 1];
    if (dialog) {
      if (typeof dialog.close === 'function') dialog.close();
      else dialog.removeAttribute('open');
      return true;
    }
    if (pageName() === 'resultat/index.html' && window.vitrineResultat
      && typeof window.vitrineResultat.closeFullscreen === 'function'
      && window.vitrineResultat.closeFullscreen()) return true;
    if (pageName() === 'previsualisation/vue.html' && window.vitrineReview
      && typeof window.vitrineReview.closeFullscreen === 'function'
      && window.vitrineReview.closeFullscreen()) return true;
    return false;
  }

  function handleBack() {
    if (backNavigationPending) return 'HANDLED';
    handlingBack = true;
    try { return handleBackRoutes(); }
    finally { handlingBack = false; }
  }

  function handleBackRoutes() {
    if (closeBackLayer()) return true;
    const page = pageName();
    const view = params().get('ecran');
    const current = screenForLocation();
    // These screens have no safe backward destination. In particular, never
    // turn Back on a review, loading or final result into a session reset.
    if (['s-review', 's-loading', 's-result'].includes(current)) return true;
    if (['s-active-express', 's-active-pro', 's-echec', 's-no-network'].includes(current)) return true;
    if (['s-abonnement', 's-renouvellement'].includes(current)) {
      returnToFinalPreview();
      return true;
    }
    if (page === 'etapes/index.html') {
      if (view === 'langue' || view === 'hors-ligne' || view === 'actif-express' || view === 'actif-pro') return true;
      if (view === 'accueil') return navigate('etapes/index.html', { ecran: 'langue' });
      return navigate('etapes/index.html', { ecran: 'accueil' });
    }
    if (page === 'parcours/index.html') {
      if (view === 'secteurs') return navigate('etapes/index.html', { ecran: 'accueil' });
      if (view === 'specialites') return navigate('parcours/index.html', { ecran: 'secteurs' });
      return navigate('presentations/index.html', { ecran: state.specialty || 'coiffeur' });
    }
    if (page === 'presentations/index.html') {
      if (view === 'commerce' || view === 'restauration') return navigate('parcours/index.html', { ecran: 'secteurs' });
      return navigate('parcours/index.html', { ecran: 'specialites' });
    }
    if (page === 'formats/index.html') {
      if (state.sector === 'beaute') return navigate('presentations/index.html', { ecran: state.specialty || 'coiffeur' });
      return navigate('presentations/index.html', { ecran: state.sector === 'restauration' ? 'restauration' : 'commerce' });
    }
    if (page === 'index.html') {
      if (state.sector === 'beaute') return navigate('parcours/index.html', {
        ecran: 'formats-beaute', specialite: state.specialty || 'coiffeur'
      });
      return navigate('formats/index.html', { secteur: state.sector === 'restauration' ? 'restauration' : 'commerce' });
    }
    if (page === 'suite/index.html') {
      if (view === 'questions') {
        // Keep the exact text typed by the merchant when leaving the form.
        document.querySelectorAll('#form input[name^="q-"]').forEach(input => {
          state.answers[input.name] = input.value;
        });
        persist();
        return navigate('index.html', modelParams());
      }
      return navigate('pass/index.html', { country: state.country || undefined });
    }
    if (page === 'avant-tournage/guide-intro.html') return navigate('suite/index.html', { ecran: 'questions', format: state.format });
    if (page === 'avant-tournage/parle-fort.html') return navigate('scenes/guide.html', modelParams({ scene: state.scene }));
    if (page === 'scenes/guide.html') {
      if (state.scene > 1) return navigate('scenes/guide.html', modelParams({ scene: state.scene - 1 }));
      return navigate('avant-tournage/guide-intro.html', modelParams({ scene: 1 }));
    }
    if (page === 'pays/index.html') {
      if (state.offerOrigin === 'renouvellement') return navigate('renouvellement/index.html', {});
      return navigate('etapes/index.html', { ecran: 'abonnement' });
    }
    if (page === 'pass/index.html') {
      if (view === 'payer') return navigate('pass/index.html', { country: state.country || undefined });
      return navigate('pays/index.html', {});
    }
    if (page === 'renouvellement/index.html') return returnToFinalPreview();
    return true;
  }

  // Android and the visible Back buttons share this route table. The initial
  // language screen is the only route allowed to close the host activity.
  function handleAndroidBack() {
    const page = pageName();
    const view = params().get('ecran');
    if (page === 'etapes/index.html' && view === 'langue') return 'EXIT_APP';
    handleBack();
    return 'HANDLED';
  }

  function applyReview() {
    if (pageName() !== 'previsualisation/vue.html') return;
    const capture = state.captures[String(state.scene)];
    if (capture && capture.videoUri && window.vitrineReview && typeof window.vitrineReview.setCapture === 'function') {
      state.pendingReviewRequest = null;
      try {
        window.vitrineReview.setCapture({
          scene: state.scene,
          videoId: capture.videoId,
          videoUri: capture.videoUri,
          posterUri: capture.posterUri
        });
      } catch (_) {
        // Le message de la page de relecture reste visible en cas de média illisible.
      }
    } else {
      requestReview();
    }
    if (state.pendingReview && state.pendingReview.scene === state.scene
      && window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') {
      window.vitrineReview.setCapturePending(true);
    }
  }

  // Le moteur garde ses événements 0..100. Seule la présentation V17 applique
  // le seuil commercial : rien sous 20 %, et 100 % n'est pas un succès tant que
  // le rendu n'a pas encore été vérifié et publié par le natif.
  function visibleProgress(value, finalVerified = false) {
    if (value === null || value === undefined) return null;
    const number = Number(value);
    if (!Number.isFinite(number)) return null;
    if (finalVerified && number === 100) return 100;
    if (number < 20 || number >= 100) return null;
    return Math.floor(number);
  }

  function setLoadingProgress(value, finalVerified = false) {
    if (pageName() !== 'suite/index.html' || params().get('ecran') !== 'chargement'
      || !window.vitrineLoading || typeof window.vitrineLoading.setProgress !== 'function') return;
    const displayed = visibleProgress(value, finalVerified);
    if (displayed === 100 && typeof window.vitrineLoading.setFinalProgress === 'function') {
      window.vitrineLoading.setFinalProgress();
    } else {
      window.vitrineLoading.setProgress(displayed, finalVerified === true);
    }
  }

  function applyLoading() {
    if (pageName() !== 'suite/index.html' || params().get('ecran') !== 'chargement' || !window.vitrineLoading) return;
    if (state.render.renderStatus === 'error' && typeof window.vitrineLoading.setError === 'function') {
      window.vitrineLoading.setError({ message: state.render.errorMessage, retryable: true });
    } else if (state.render.renderStatus === 'ready') {
      setLoadingProgress(100, true);
    } else if (typeof window.vitrineLoading.setProgress === 'function') {
      setLoadingProgress(state.render.renderStatus === 'rendering' ? state.render.progress : null);
    }
  }

  function applyResult() {
    if (pageName() !== 'resultat/index.html' || !window.vitrineResultat) return;
    const render = state.render;
    if (state.credits !== null && typeof window.vitrineResultat.setState === 'function') {
      window.vitrineResultat.setState({ credits: state.credits });
    }
    if (render.renderStatus === 'ready' && render.videoUri) {
      window.vitrineResultat.setRenderResult(render);
    } else if (render.renderStatus === 'error') {
      window.vitrineResultat.setRenderResult({ ...render, renderStatus: 'error' });
    } else if (render.renderStatus === 'rendering') {
      window.vitrineResultat.setRenderResult({ ...render, renderStatus: 'rendering' });
    }
  }

  function fillAnswers() {
    if (pageName() !== 'suite/index.html' || params().get('ecran') !== 'questions') return;
    document.querySelectorAll('#form input[name^="q-"]').forEach(input => {
      if (!input.value && Object.prototype.hasOwnProperty.call(state.answers, input.name)) input.value = state.answers[input.name];
    });
  }

  /**
   * Adapt only the runtime required flags to the selected historical pack.
   * V17 labels, questions, values and the currency selector remain untouched.
   * The audit makes missing/extra fields visible instead of silently inventing them.
   */
  function applyPackFormContract() {
    if (pageName() !== 'suite/index.html' || params().get('ecran') !== 'questions') return null;
    const pack = packFor(state.format);
    if (!pack || !Array.isArray(pack.fields)) return null;
    const byId = Object.fromEntries(pack.fields.map(field => [field.id, field]));
    const inputs = [...document.querySelectorAll('#form input[name^="q-"]')];
    const present = new Set(inputs.map(input => input.name));
    inputs.forEach(input => {
      const field = byId[input.name];
      if (!field) return;
      input.required = field.required === true;
      input.dataset.engineKey = field.engineKey;
      input.dataset.contractRequired = field.required === true ? 'true' : 'false';
    });
    const audit = {
      format: state.format,
      templateId: pack.templateId,
      missingFields: pack.fields.filter(field => !present.has(field.id)).map(field => field.id),
      unexpectedFields: inputs.map(input => input.name).filter(name => !byId[name]),
      currencyValuesPreserved: true,
      note: 'Mapping des clés et required flags uniquement; aucun questionnaire ou devise réécrit.'
    };
    window.__vitrineBaselineContractAudit = audit;
    document.documentElement.dataset.vitrineContractAudit = audit.missingFields.length || audit.unexpectedFields.length ? 'divergence' : 'ok';
    return audit;
  }

  function showContractMismatch(audit, form) {
    const message = state.language === 'en'
      ? 'The form does not match the historical template. No answer was sent.'
      : 'Le formulaire ne correspond pas au gabarit historique. Aucune réponse n’a été envoyée.';
    let alert = document.getElementById('vitrine-contract-mismatch');
    if (!alert) {
      alert = document.createElement('p');
      alert.id = 'vitrine-contract-mismatch';
      alert.setAttribute('role', 'alert');
      form.prepend(alert);
    }
    alert.textContent = message;
    form.setAttribute('aria-invalid', 'true');
    document.documentElement.dataset.vitrineContractAudit = 'divergence';
    return { missingFields: audit.missingFields, unexpectedFields: audit.unexpectedFields };
  }

  /**
   * The validated V17 suite.js currently rejects every blank input, even when
   * the historical pack declares it optional. Install a capture-phase adapter
   * instead of editing that screen script. It emits the very same suite action
   * after applying the pack's required flags; no answer is synthesized.
   */
  function installFormSubmitAdapter() {
    if (window.__vitrineBaselineFormSubmitInstalled) return;
    window.__vitrineBaselineFormSubmitInstalled = true;
    document.addEventListener('submit', event => {
      const form = event.target;
      if (!form || form.id !== 'form' || pageName() !== 'suite/index.html'
        || params().get('ecran') !== 'questions') return;
      const pack = packFor(state.format);
      if (!pack || !Array.isArray(pack.fields)) return;
      event.preventDefault();
      event.stopImmediatePropagation();
      const audit = applyPackFormContract();
      if (audit && (audit.missingFields.length || audit.unexpectedFields.length)) {
        showContractMismatch(audit, form);
        return;
      }
      const previousMismatch = document.getElementById('vitrine-contract-mismatch');
      if (previousMismatch) previousMismatch.remove();
      form.removeAttribute('aria-invalid');
      const inputs = [...form.querySelectorAll('input[name^="q-"]')];
      inputs.forEach(input => input.setCustomValidity(''));
      const missing = inputs.find(input => {
        const field = pack.fields.find(item => item.id === input.name);
        const required = field ? field.required === true : input.required === true;
        return required && !input.value.trim();
      });
      if (missing) {
        const message = state.language === 'en' ? 'Please fill in this field.' : 'Ce champ est à remplir.';
        missing.setCustomValidity(message);
        if (typeof missing.reportValidity === 'function') missing.reportValidity();
        missing.focus({ preventScroll: false });
        missing.addEventListener('input', () => missing.setCustomValidity(''), { once: true });
        return;
      }
      const answers = Object.fromEntries(inputs.map(input => [input.name, input.value.trim()]));
      const root = document.querySelector('#screen') || form;
      root.dispatchEvent(new CustomEvent('vitrine:suite-action', {
        bubbles: true,
        cancelable: true,
        detail: {
          screen: 'questions', action: 'next', format: state.format,
          language: state.language, answers
        }
      }));
    }, true);
  }

  function requestResume() {
    // DeliveryMainActivity démarre toujours sur cette page. Ne pas demander une
    // restauration à chaque navigation interne, qui pourrait écraser une action.
    if (pageName() !== 'etapes/index.html' || params().get('ecran') !== 'langue') return null;
    if (!window.__vitrineNative || typeof window.__vitrineNative.request !== 'function') return null;
    const requestId = makeRequestId('reprise');
    const templateId = templateIdFor(state.sector, state.format);
    state.pendingSession = {
      requestId,
      operation: 'reprise',
      templateId,
      previousTemplateId: templateId,
      creationId: state.creationId,
      allowNewSession: true
    };
    state.pendingCapture = null;
    state.pendingReview = null;
    state.pendingReviewRequest = null;
    persist();
    return emit('reprise', { requestId });
  }

  let initialized = false;
  function init() {
    if (initialized) return;
    initialized = true;
    updateFromLocation();
    document.documentElement.dataset.vitrineScreen = screenForLocation();
    document.documentElement.dataset.vitrineLivraison = 'intent-only';
    fillAnswers();
    applyPackFormContract();
    installFormSubmitAdapter();
    applyReview();
    applyLoading();
    applyResult();
    requestResume();
    persist();
  }

  function matchingRenderRequest(detail) {
    return !!(state.render.requestId && text(detail.requestId)
      && state.render.requestId === text(detail.requestId));
  }

  // Les réponses natives sont toujours corrélées à une demande persistée. Une
  // réponse isolée ne doit jamais devenir une nouvelle authority Web.
  function matchingPendingRequest(requestId) {
    const id = text(requestId);
    if (!id) return null;
    const candidates = [];
    if (state.pendingCapture && state.pendingCapture.requestId === id) {
      candidates.push({ kind: 'capture', value: state.pendingCapture });
    }
    if (state.pendingReviewRequest && state.pendingReviewRequest.requestId === id) {
      candidates.push({ kind: 'review', value: state.pendingReviewRequest });
    }
    if (state.pendingReview && state.pendingReview.requestId === id) {
      candidates.push({ kind: 'validation', value: state.pendingReview });
    }
    return candidates.length === 1 ? candidates[0] : null;
  }

  // false signifie une identité incompatible ; null signifie qu'aucun identifiant
  // n'était connu encore et qu'il pourra être adopté depuis le natif.
  function creationForResponse(detail, expected) {
    const actual = text(detail.creationId);
    if (expected && actual !== expected) return false;
    return actual || expected || null;
  }

  function clearPending(kind) {
    if (kind === 'capture') state.pendingCapture = null;
    else if (kind === 'review') state.pendingReviewRequest = null;
    else if (kind === 'validation') state.pendingReview = null;
  }

  function handleProgress(detail) {
    if (!state.render.requestId || !detail.requestId
      || state.render.requestId !== detail.requestId) return false;
    const expectedCreation = state.render.creationId || state.creationId || null;
    if (creationForResponse(detail, expectedCreation) === false) return false;
    if (!Number.isFinite(detail.progress) || detail.progress < 0 || detail.progress >= 100) return false;
    if (state.render.renderStatus === 'ready' || state.render.renderStatus === 'error') return false;
    if (state.render.progress != null && detail.progress < state.render.progress) return false;
    state.render.renderStatus = 'rendering';
    state.render.progress = detail.progress;
    state.render.errorMessage = null;
    persist();
    const displayedProgress = visibleProgress(detail.progress);
    setLoadingProgress(detail.progress);
    if (pageName() === 'resultat/index.html' && window.vitrineResultat) {
      window.vitrineResultat.setRenderResult({ ...state.render, progress: displayedProgress });
    }
    return true;
  }

  function handleError(detail) {
    const requestId = text(detail.requestId);
    if (!requestId) return false;
    const pending = matchingPendingRequest(requestId);
    const message = typeof detail.message === 'string' && detail.message.trim()
      ? detail.message.trim().slice(0, 300)
      : state.language === 'en' ? 'The operation could not be completed. Your data is kept.' : 'L’opération n’a pas abouti. Vos données sont conservées.';
    let expectedCreation = state.render.creationId || state.creationId || null;
    let expectedKind = 'render';
    if (pending) {
      expectedCreation = pending.value.creationId || state.creationId || null;
      expectedKind = pending.kind === 'validation' ? 'validation' : pending.kind === 'capture' ? 'capture' : 'review';
    } else if (state.pendingSession && state.pendingSession.requestId === requestId) {
      expectedCreation = state.pendingSession.allowNewSession
        ? null : state.pendingSession.creationId || state.creationId || null;
      expectedKind = 'session';
    } else if (state.pendingOutput && state.pendingOutput.requestId === requestId) {
      expectedCreation = state.pendingOutput.creationId || state.render.creationId || state.creationId || null;
      expectedKind = 'output';
    }
    if (creationForResponse(detail, expectedCreation) === false) return false;
    if (detail.kind && detail.kind !== expectedKind) return false;

    if (pending) {
      clearPending(pending.kind);
      persist();
      if (window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') {
        window.vitrineReview.setCapturePending(false);
      }
      const status = document.getElementById('review-media-status');
      if (status) status.textContent = message;
      return true;
    }

    if (state.pendingSession && state.pendingSession.requestId === requestId) {
      state.pendingSession = null;
      persist();
      const status = document.getElementById('status') || document.getElementById('review-media-status');
      if (status) status.textContent = message;
      return true;
    }

    if (state.pendingOutput && state.pendingOutput.requestId === requestId) {
      const output = state.pendingOutput;
      state.pendingOutput = null;
      persist();
      if (pageName() === 'resultat/index.html' && window.vitrineResultat
        && typeof window.vitrineResultat.setActionState === 'function') {
        window.vitrineResultat.setActionState({
          action: output.action === 'partager' ? 'share' : 'save',
          status: 'error', videoId: output.videoId
        });
      }
      return true;
    }

    if (!matchingRenderRequest(detail) || state.render.renderStatus === 'ready'
      || state.render.renderStatus === 'error') return false;
    const renderMessage = typeof detail.message === 'string' && detail.message.trim()
      ? detail.message.trim().slice(0, 300)
      : state.language === 'en' ? 'The video could not be created. Your four scenes are kept.' : 'La vidéo n’a pas pu être créée. Vos quatre scènes sont conservées.';
    state.render.renderStatus = 'error';
    state.render.errorMessage = renderMessage;
    persist();
    if (pageName() === 'suite/index.html' && window.vitrineLoading && typeof window.vitrineLoading.setError === 'function') {
      window.vitrineLoading.setError({ message: renderMessage, code: detail.code || null, retryable: detail.retryable !== false });
    } else if (pageName() === 'resultat/index.html' && window.vitrineResultat) {
      window.vitrineResultat.setRenderResult({ ...state.render, renderStatus: 'error' });
    } else {
      const status = document.getElementById('review-media-status');
      if (status) status.textContent = renderMessage;
    }
    // Ne jamais effacer state.captures ici : les quatre prises restent disponibles.
    return true;
  }

  function handleSceneVideo(detail) {
    const scene = Number(detail.scene);
    const requestId = text(detail.requestId);
    if (!Number.isInteger(scene) || scene < 1 || scene > 4 || !requestId
      || !text(detail.videoId) || !allowedUri(detail.videoUri)) return false;
    const pending = matchingPendingRequest(requestId);
    if (!pending || pending.value.scene !== scene) return false;
    const expectedCreation = pending.value.creationId || state.creationId || null;
    const creationId = creationForResponse(detail, expectedCreation);
    if (creationId === false) return false;
    const existing = state.captures[String(scene)];
    const expectedVideoId = pending.kind === 'validation' || pending.kind === 'review'
      ? pending.value.videoId : null;
    if (expectedVideoId && detail.videoId !== expectedVideoId) return false;
    const expectedSceneId = pending.value.sceneId || (pending.kind === 'validation' && existing
      ? existing.sceneId : null);
    if (expectedSceneId && detail.sceneId !== expectedSceneId) return false;
    if (existing && existing.sceneId && detail.sceneId && existing.sceneId !== detail.sceneId
      && pending.kind !== 'capture') return false;
    if (pending.kind === 'validation') {
      if (detail.validated !== true || detail.advance !== pending.value.advance) return false;
    } else if (detail.advance) {
      // Capture and review responses never advance the native scene themselves.
      return false;
    }
    const validated = pending.kind === 'validation' ? true : detail.validated === true;
    state.scene = scene;
    state.captures[String(scene)] = {
      requestId,
      creationId: creationId || state.creationId || null,
      sceneId: detail.sceneId || expectedSceneId || (existing && existing.sceneId) || null,
      videoId: detail.videoId,
      videoUri: detail.videoUri,
      posterUri: allowedUri(detail.posterUri) ? detail.posterUri : null,
      validated
    };
    if (creationId) state.creationId = creationId;
    clearPending(pending.kind);
    if (window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') {
      window.vitrineReview.setCapturePending(false);
    }
    persist();
    // Only the native manager has validated the take. Follow its route; never
    // turn a Web button click into a second, local validation state.
    if (pending.kind === 'validation' && pending.value.advance === 'next-scene') {
      state.scene = Math.min(4, scene + 1);
      persist();
      navigate('scenes/guide.html', modelParams({ scene: state.scene }));
      return true;
    }
    if (pending.kind === 'validation' && pending.value.advance === 'editing') {
      state.scene = 4;
      persist();
      return requestMontage();
    }
    if (pageName() === 'previsualisation/vue.html' && window.vitrineReview) {
      window.vitrineReview.setCapture({ scene, ...state.captures[String(scene)] });
    } else {
      navigate('previsualisation/vue.html', modelParams({ scene }));
    }
    return true;
  }

  function handleGuideScene(detail) {
    const scene = Number(detail.scene);
    const requestId = text(detail.requestId);
    if (!Number.isInteger(scene) || scene < 1 || scene > 4 || !requestId) return false;
    const pending = state.pendingCapture;
    if (!pending || pending.requestId !== requestId || pending.scene !== scene) return false;
    const creationId = creationForResponse(detail, pending.creationId || state.creationId || null);
    if (creationId === false) return false;
    if (detail.retake === true && pending.operation !== 'refaire') return false;
    if (detail.retake === true) delete state.captures[String(scene)];
    state.pendingCapture = null;
    if (creationId) state.creationId = creationId;
    state.scene = scene;
    persist();
    navigate('scenes/guide.html', modelParams({ scene }));
    return true;
  }

  function handleFinalVideo(detail) {
    const requestId = text(detail.requestId);
    if (!requestId || !text(detail.videoId) || !allowedUri(detail.videoUri)) return false;
    if (!state.render.requestId || state.render.requestId !== requestId
      || state.render.renderStatus === 'ready' || state.render.renderStatus === 'error') return false;
    const expectedCreation = state.render.creationId || state.creationId || null;
    const creationId = creationForResponse(detail, expectedCreation);
    if (creationId === false) return false;
    state.render = {
      requestId,
      creationId: creationId || state.creationId,
      renderStatus: 'ready',
      progress: 100,
      videoId: detail.videoId,
      videoUri: detail.videoUri,
      posterUri: allowedUri(detail.posterUri) ? detail.posterUri : null,
      duration: Number.isFinite(detail.duration) && detail.duration >= 0 ? detail.duration : null,
      aspectRatio: typeof detail.aspectRatio === 'string' ? detail.aspectRatio.slice(0, 80) : null,
      errorMessage: null
    };
    const nextCreationId = text(detail.nextCreationId);
    if (nextCreationId && nextCreationId !== state.creationId) {
      // The frozen manager has deleted the old takes and responses and allocated
      // a fresh blank session. The final result remains attached to the old
      // render.creationId, while new captures use nextCreationId.
      state.creationId = nextCreationId;
      state.captures = {};
      state.answers = {};
      state.scene = 1;
      state.pendingCapture = null;
      state.pendingReview = null;
      state.pendingReviewRequest = null;
      state.pendingSession = null;
    } else if (!state.creationId) {
      state.creationId = state.render.creationId;
    }
    if (Number.isInteger(detail.credits) && detail.credits >= 0) state.credits = detail.credits;
    persist();
    // 100 % devient visible uniquement ici, après la vérification native du MP4.
    setLoadingProgress(100, true);
    if (pageName() === 'resultat/index.html' && window.vitrineResultat) {
      if (state.credits !== null && typeof window.vitrineResultat.setState === 'function') window.vitrineResultat.setState({ credits: state.credits });
      window.vitrineResultat.setRenderResult(state.render);
    }
    else navigate('resultat/index.html', modelParams());
    return true;
  }

  function handleOutput(detail) {
    const action = detail.action === 'partager' ? 'share' : detail.action === 'enregistrer' ? 'save' : detail.action;
    const requestId = text(detail.requestId);
    const pending = state.pendingOutput;
    const videoId = text(detail.videoId);
    if (!['share', 'save'].includes(action) || !requestId || !pending || !videoId
      || pending.requestId !== requestId || pending.videoId !== videoId
      || (action === 'share') !== (pending.action === 'partager')) return false;
    const expectedCreation = pending.creationId || state.render.creationId || state.creationId || null;
    const creationId = creationForResponse(detail, expectedCreation);
    if (creationId === false || state.render.videoId !== pending.videoId) return false;
    if (!['success', 'error', 'cancelled', 'no_credit'].includes(detail.status)) return false;
    state.pendingOutput = null;
    if (Number.isInteger(detail.credits) && detail.credits >= 0) state.credits = detail.credits;
    persist();
    if (pageName() === 'resultat/index.html' && window.vitrineResultat && typeof window.vitrineResultat.setState === 'function') {
      if (state.credits !== null) window.vitrineResultat.setState({ credits: state.credits });
    }
    if (pageName() === 'resultat/index.html' && window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
      window.vitrineResultat.setActionState({
        action,
        status: detail.status === 'success' ? 'success' : 'error',
        videoId: pending.videoId
      });
    }
    return true;
  }

  function handleSession(detail) {
    const requestId = text(detail.requestId);
    const pending = state.pendingSession;
    if (!requestId || !pending || pending.requestId !== requestId) return false;
    const creationId = text(detail.creationId);
    const templateId = text(detail.templateId);
    if (!creationId || !templateId || (pending.operation !== 'reprise' && templateId !== pending.templateId)) return false;
    if (pending.creationId && creationId !== pending.creationId && !pending.allowNewSession) return false;
    if (state.creationId && creationId !== state.creationId && !pending.allowNewSession) return false;
    const resume = pending.operation === 'reprise';
    const templateChanged = resume && templateId !== pending.templateId;
    const changed = state.creationId !== creationId || templateChanged;
    const nativeAnswers = detail.answers && typeof detail.answers === 'object' && !Array.isArray(detail.answers)
      ? qFields(detail.answers) : null;
    const restoredCaptures = detail.captures ? nativeCaptures(detail.captures) : null;
    if (restoredCaptures) {
      Object.entries(restoredCaptures).forEach(([scene, capture]) => {
        // Never restore a take from another native creation, even if a stale
        // Web checkpoint contains the same scene number.
        if (capture.creationId !== creationId) delete restoredCaptures[scene];
      });
    }
    const preserveFinal = resume && !templateChanged && state.render.renderStatus === 'ready'
      && state.render.videoUri && state.render.creationId !== creationId;
    if (preserveFinal && !state.render.creationId && state.creationId) {
      // Older checkpoints may have the final video but not its render creation.
      // Keep that creation on the render so save/share cannot use the new blank
      // native session identity for an older MP4.
      state.render = { ...state.render, creationId: state.creationId };
    }
    if (resume || changed || pending.operation === 'reponses') {
      if (resume || changed) {
        state.captures = restoredCaptures || {};
        if (!preserveFinal) state.render = emptyRender();
        state.pendingCapture = null;
        state.pendingReview = null;
        state.pendingReviewRequest = null;
        state.scene = 1;
        if (nativeAnswers) state.answers = nativeAnswers;
        else if (changed) state.answers = {};
        if (changed) state.pendingOutput = null;
      } else {
        // The form response is a native snapshot, including cleared optional
        // values. It must not be merged with stale Web answers.
        if (nativeAnswers) state.answers = nativeAnswers;
        if (restoredCaptures) Object.entries(restoredCaptures).forEach(([scene, capture]) => {
          if (!state.captures[scene]) state.captures[scene] = capture;
        });
      }
    } else {
      // A same-session choice response only fills gaps. A newer user action
      // would have invalidated pendingSession before this response arrived.
      if (nativeAnswers) Object.entries(nativeAnswers).forEach(([key, value]) => {
        if (!Object.prototype.hasOwnProperty.call(state.answers, key)) state.answers[key] = value;
      });
      if (restoredCaptures) Object.entries(restoredCaptures).forEach(([scene, capture]) => {
        if (!state.captures[scene]) state.captures[scene] = capture;
      });
    }
    if (detail.formatId && FORMATS.commerce.includes(detail.formatId)
      && templateIdFor('commerce', detail.formatId) === templateId) {
      state.format = detail.formatId;
      state.sector = 'commerce';
    } else if (detail.formatId && FORMATS.restauration.includes(detail.formatId)
      && templateIdFor('restauration', detail.formatId) === templateId) {
      state.format = detail.formatId;
      state.sector = 'restauration';
    }
    if (templateChanged) state.specialty = null;
    state.creationId = creationId;
    state.pendingSession = null;
    persist();
    fillAnswers();
    applyPackFormContract();
    applyReview();
    applyResult();
    return true;
  }

  function handleInbound(event) {
    const detail = event.detail || {};
    if (detail.operation === 'session') return handleSession(detail);
    if (detail.operation === 'sortie') return handleOutput(detail);
    if (detail.operation === 'progression') return handleProgress(detail);
    if (detail.operation === 'erreur') return handleError(detail);
    if (detail.operation === 'video-scene') return handleSceneVideo(detail);
    if (detail.operation === 'guide-scene') return handleGuideScene(detail);
    if (detail.operation === 'video-finale') return handleFinalVideo(detail);
    return false;
  }

  function invalidatePendingSession() {
    if (!state.pendingSession) return;
    state.pendingSession = null;
    persist();
  }

  function dispatchRoute(event) {
    // Any new visible action supersedes an older session choice/resume request.
    // Its late native snapshot must not overwrite the action that followed it.
    invalidatePendingSession();
    const detail = event.detail || {};
    const action = detail.action;
    if (event.cancelable) event.preventDefault();
    if (action === 'back') {
      // A visible Back event can carry the current scene/language even when
      // the URL is not yet the authoritative source. Preserve that context.
      if (detail.format) state.format = detail.format;
      if (detail.specialty) state.specialty = detail.specialty;
      if (detail.language) state.language = detail.language === 'en' ? 'en' : 'fr';
      if (detail.scene) state.scene = Math.max(1, Math.min(4, Number(detail.scene) || 1));
      if (['commerce', 'restauration', 'beaute'].includes(detail.sector)) state.sector = detail.sector;
      persist();
      handleBack();
      return;
    }

    if (event.type === 'vitrine:etapes-action') {
      if (detail.selected) state.language = detail.selected === 'en' ? 'en' : 'fr';
      else if (detail.language) state.language = detail.language === 'en' ? 'en' : 'fr';
      persist();
      if (detail.screen === 'langue' && action === 'next') return navigate('etapes/index.html', { ecran: 'accueil' });
      if (detail.screen === 'accueil' && action === 'next') return navigate('parcours/index.html', { ecran: 'secteurs' });
      if (detail.screen === 'abonnement' && action === 'next') {
        state.offerOrigin = 'abonnement';
        persist();
        return navigate('pays/index.html', {});
      }
      if (action === 'plans') return navigate('etapes/index.html', { ecran: 'abonnement' });
      if (action === 'restart' || action === 'continue' || action === 'retry') return returnToFinalPreview();
      return;
    }

    if (event.type === 'vitrine:parcours-action') {
      if (action !== 'select') return;
      if (detail.screen === 'secteurs') {
        // Keep the validated Beauty sector and its screens navigable. Only the
        // operational capture/render boundary below is closed.
        if (detail.choice === 'beaute') {
          state.sector = 'beaute';
          persist();
          return navigate('parcours/index.html', { ecran: 'specialites' });
        }
        state.sector = detail.choice === 'resto' ? 'restauration' : 'commerce';
        persist();
        return navigate('presentations/index.html', { ecran: state.sector === 'restauration' ? 'restauration' : 'commerce' });
      }
      if (detail.screen === 'specialites') {
        state.sector = 'beaute';
        state.specialty = detail.choice || state.specialty || 'coiffeur';
        persist();
        return navigate('presentations/index.html', { ecran: state.specialty });
      }
      if (detail.screen === 'formats-beaute') {
        // Show the existing model-preview screen, but never allocate a Beauty
        // session or open its questionnaire/camera/render pipeline.
        state.sector = 'beaute';
        state.format = detail.choice || state.format;
        state.specialty = detail.specialty || state.specialty || 'coiffeur';
        persist();
        return navigate('index.html', { format: state.format, specialite: state.specialty });
      }
      if (detail.choice === 'beaute') return beautyUnavailable();
      return;
    }

    if (event.type === 'vitrine:presentation-action') {
      if (action !== 'next') return;
      const screen = detail.screen || params().get('ecran');
      if (screen === 'commerce' || screen === 'restauration') {
        state.sector = screen;
        persist();
        return navigate('formats/index.html', { secteur: screen });
      }
      // The Beauty presentation remains intact and leads to its existing
      // format cards; the next operational action is still blocked.
      state.sector = 'beaute';
      state.specialty = screen || state.specialty || 'coiffeur';
      persist();
      return navigate('parcours/index.html', { ecran: 'formats-beaute', specialite: state.specialty });
    }

    if (event.type === 'vitrine:formats-action') {
      if (action === 'select') return selectTemplate(detail.sector === 'restauration' ? 'restauration' : 'commerce', detail.format);
      return;
    }

    if (event.type === 'vitrine:montre-action') {
      if (detail.format) state.format = detail.format;
      if (detail.language) state.language = detail.language === 'en' ? 'en' : 'fr';
      if (action === 'next') {
        if (state.format.startsWith('b')) return beautyUnavailable();
        persist();
        return navigate('suite/index.html', { ecran: 'questions', format: state.format });
      }
      return;
    }

    if (event.type === 'vitrine:suite-action') {
      if ((state.sector === 'beaute' || String(detail.format || state.format).startsWith('b'))
          && (action === 'next' || action === 'retry-render')) return beautyUnavailable();
      const previousTemplateId = templateIdFor(state.sector, state.format);
      if (detail.format) state.format = detail.format;
      if (detail.language) state.language = detail.language === 'en' ? 'en' : 'fr';
      if (action === 'next' && detail.screen === 'questions') {
        const fields = qFields(detail.answers);
        if (Object.keys(fields).length) state.answers = fields;
        else document.querySelectorAll('#form input[name^="q-"]').forEach(input => { state.answers[input.name] = input.value.trim(); });
        const requestId = makeRequestId('reponses');
        const nextTemplateId = templateIdFor(state.sector, state.format);
        state.pendingSession = {
          requestId,
          operation: 'reponses',
          templateId: nextTemplateId,
          previousTemplateId,
          creationId: state.creationId,
          allowNewSession: previousTemplateId !== nextTemplateId
        };
        persist();
        emit('reponses', { requestId, fields: state.answers });
        return continueScenes();
      }
      if (action === 'retry-render') return requestMontage(true);
      if (action === 'retry') return navigate('pass/index.html', { country: state.country || undefined });
      if (action === 'restart') return returnToFinalPreview();
      return;
    }

    if (event.type === 'vitrine:avant-tournage-action') {
      if (detail.screen === 'guide-intro' && action === 'next') return navigate('scenes/guide.html', modelParams({ scene: state.scene }));
      if (detail.screen === 'parle-fort' && action === 'start') return requestFilming();
      return;
    }

    if (event.type === 'vitrine:scene-action') {
      if (detail.format) state.format = detail.format;
      if (detail.specialty) state.specialty = detail.specialty;
      if (detail.language) state.language = detail.language === 'en' ? 'en' : 'fr';
      if (detail.scene) state.scene = Math.max(1, Math.min(4, Number(detail.scene) || 1));
      persist();
      if (action === 'start-filming') return navigate('avant-tournage/parle-fort.html', modelParams({ scene: state.scene }));
      return;
    }

    if (event.type === 'vitrine:review-action') {
      if (detail.format) state.format = detail.format;
      if (detail.language) state.language = detail.language === 'en' ? 'en' : 'fr';
      if (detail.scene) state.scene = Math.max(1, Math.min(4, Number(detail.scene) || 1));
      persist();
      if (action === 'quit') {
        resetCreation(true);
        return navigate('parcours/index.html', { ecran: 'secteurs' });
      }
      if (action === 'retake') return requestRetake();
      if (action === 'next-scene' || action === 'editing') {
        const capture = state.captures[String(state.scene)];
        if (!capture || !capture.videoUri) return false;
        // The native manager must accept the existing take before navigation.
        return requestValidation(action);
      }
      return;
    }

    if (event.type === 'vitrine:result-action') {
      if (action === 'share' || action === 'save') {
        const videoId = detail.videoId || state.render.videoId;
        const creationId = state.render.creationId || state.creationId;
        if (state.render.renderStatus !== 'ready' || !videoId || videoId !== state.render.videoId
          || state.pendingOutput || (detail.creationId && creationId && detail.creationId !== creationId)) return false;
        const operation = action === 'share' ? 'partager' : 'enregistrer';
        const requestId = makeRequestId(operation);
        state.pendingOutput = { requestId, creationId, action: operation, videoId };
        persist();
        return emit(operation, { requestId, creationId, videoId });
      }
      if (action === 'restart') {
        resetCreation(false);
        return navigate('parcours/index.html', { ecran: 'secteurs' });
      }
      return;
    }

    if (event.type === 'vitrine:pays-action' && action === 'select') {
      state.country = detail.country || state.country;
      persist();
      return navigate('pass/index.html', { country: state.country });
    }

    if (event.type === 'vitrine:pass-action') {
      if (action === 'decline') return navigate('suite/index.html', { ecran: 'echec', format: state.format });
      if (action === 'choose' && detail.pass) return navigate('pass/index.html', { country: state.country || undefined, ecran: 'payer', pass: detail.pass });
      if (action === 'restart') return returnToFinalPreview();
      return;
    }

    if (event.type === 'vitrine:renouvellement-action') {
      if (action === 'next') {
        state.offerOrigin = 'renouvellement';
        persist();
        return navigate('pays/index.html', {});
      }
      if (action === 'restart') return returnToFinalPreview();
    }
  }

  // Les événements de page remontent au document ; ceux des guides partent de window.
  ['vitrine:etapes-action', 'vitrine:parcours-action', 'vitrine:presentation-action', 'vitrine:formats-action', 'vitrine:montre-action', 'vitrine:suite-action', 'vitrine:avant-tournage-action', 'vitrine:pays-action', 'vitrine:pass-action', 'vitrine:renouvellement-action', 'vitrine:result-action'].forEach(type => {
    document.addEventListener(type, dispatchRoute, true);
  });
  ['vitrine:scene-action', 'vitrine:review-action'].forEach(type => window.addEventListener(type, dispatchRoute, true));
  window.addEventListener(EVENT_IN, handleInbound);
  document.addEventListener('input', event => {
    const input = event.target;
    if (input && input.name && input.name.startsWith('q-')) {
      invalidatePendingSession();
      state.answers[input.name] = input.value;
      persist();
    }
  });

  window.vitrineLivraisonMoteur = Object.freeze({
    getState: () => JSON.parse(JSON.stringify(state)),
    requestReview,
    requestFilming,
    requestRetake,
    requestMontage,
    handleAndroidBack
  });
  window.addEventListener('load', init, { once: true });
  if (document.readyState === 'complete') window.setTimeout(init, 0);
})();
