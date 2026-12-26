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
        videoId,
        videoUri,
        posterUri: allowedUri(item.posterUri) ? item.posterUri : null,
        validated: item.validated === true
      };
    }
    return result;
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
    answers: qFields(stored.answers),
    captures: cleanCaptures(stored.captures),
    pendingCapture: stored.pendingCapture && typeof stored.pendingCapture === 'object' ? {
      requestId: text(stored.pendingCapture.requestId) || null,
      scene: Math.max(1, Math.min(4, Number(stored.pendingCapture.scene) || 1)),
      operation: stored.pendingCapture.operation === 'refaire' ? 'refaire' : 'filmer',
      previousVideoId: text(stored.pendingCapture.previousVideoId) || null
    } : null,
    pendingReview: stored.pendingReview && typeof stored.pendingReview === 'object' ? {
      requestId: text(stored.pendingReview.requestId) || null,
      scene: Math.max(1, Math.min(4, Number(stored.pendingReview.scene) || 1)),
      advance: stored.pendingReview.advance === 'editing' ? 'editing' : 'next-scene'
    } : null,
    render: cleanRender(stored.render)
  };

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
        answers: state.answers,
        captures: state.captures,
        pendingCapture: state.pendingCapture,
        pendingReview: state.pendingReview,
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
    if (page === 'pass/index.html') return 's-abo-choix';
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
  function navigate(path, extra = {}) {
    persist();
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
    if (!sameTemplate) {
      state.answers = {};
      state.captures = {};
      state.render = emptyRender();
      state.pendingCapture = null;
      state.pendingReview = null;
      state.creationId = null;
      state.scene = 1;
    }
    state.sector = sector;
    state.format = format;
    state.specialty = null;
    persist();
    emit('choix', { choice: format, format, sector, specialty: null, fields: {} });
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
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const capture = state.captures[String(state.scene)];
    return emit('relire', {
      scene: state.scene,
      videoId: capture && capture.videoId ? capture.videoId : null
    });
  }

  function requestFilming() {
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const scene = state.scene;
    const requestId = makeRequestId('filmer');
    state.pendingCapture = { requestId, scene, operation: 'filmer', previousVideoId: null };
    state.pendingReview = null;
    persist();
    return emit('filmer', { requestId, scene });
  }

  function requestRetake() {
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const scene = state.scene;
    const previous = state.captures[String(scene)];
    const previousVideoId = previous && previous.videoId ? previous.videoId : null;
    const requestId = makeRequestId('refaire');
    state.pendingCapture = { requestId, scene, operation: 'refaire', previousVideoId };
    state.pendingReview = null;
    // Invalider avant l’événement évite qu’une réponse synchrone soit effacée ensuite.
    delete state.captures[String(scene)];
    persist();
    if (window.vitrineReview && typeof window.vitrineReview.clearCapture === 'function') {
      window.vitrineReview.clearCapture();
    }
    return emit('refaire', { requestId, scene, previousVideoId });
  }

  function requestValidation(advance) {
    if (state.sector === 'beaute' || state.format.startsWith('b')) return beautyUnavailable();
    const scene = state.scene;
    const capture = state.captures[String(scene)];
    if (!capture || !capture.videoId || !capture.videoUri) return false;
    if (state.pendingCapture) return false;
    const requestedAdvance = advance === 'editing' ? 'editing' : 'next-scene';
    const nativeAdvance = scene === 4 ? 'editing' : 'next-scene';
    if (requestedAdvance !== nativeAdvance) return false;
    const requestId = makeRequestId('valider');
    state.pendingReview = { requestId, scene, advance: nativeAdvance };
    persist();
    if (window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') {
      window.vitrineReview.setCapturePending(true);
    }
    return emit('valider-scène', {
      requestId,
      scene,
      creationId: state.creationId,
      videoId: capture.videoId,
      advance: nativeAdvance
    });
  }

  function requestMontage(retry = false) {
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
    state.creationId = null;
    state.scene = 1;
    persist();
    emit('reset', { keepAnswers: keepAnswers === true });
  }

  function handleBack() {
    handlingBack = true;
    try { return handleBackRoutes(); }
    finally { handlingBack = false; }
  }

  function handleBackRoutes() {
    const page = pageName();
    const view = params().get('ecran');
    if (page === 'resultat/index.html' || page === 'previsualisation/vue.html' || (page === 'suite/index.html' && view === 'chargement')) return true;
    if (page === 'etapes/index.html') {
      if (['langue', 'hors-ligne', 'actif-express', 'actif-pro'].includes(view)) return true;
      if (view === 'accueil') return navigate('etapes/index.html', { ecran: 'langue' });
      if (view === 'abonnement') return navigate('etapes/index.html', { ecran: 'accueil' });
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
    if (page === 'formats/index.html') return navigate('presentations/index.html', { ecran: state.sector === 'restauration' ? 'restauration' : 'commerce' });
    if (page === 'index.html') return navigate(state.sector === 'restauration' ? 'formats/index.html' : 'formats/index.html', { secteur: state.sector === 'restauration' ? 'restauration' : 'commerce' });
    if (page === 'suite/index.html') {
      if (view === 'questions') return navigate('index.html', modelParams());
      return navigate('pass/index.html', { country: state.country || undefined });
    }
    if (page === 'avant-tournage/guide-intro.html') return navigate('suite/index.html', { ecran: 'questions', format: state.format });
    if (page === 'avant-tournage/parle-fort.html') return navigate('scenes/guide.html', modelParams({ scene: state.scene }));
    if (page === 'scenes/guide.html') {
      if (state.scene > 1) return navigate('scenes/guide.html', modelParams({ scene: state.scene - 1 }));
      return navigate('avant-tournage/guide-intro.html', modelParams({ scene: 1 }));
    }
    if (page === 'pays/index.html') return navigate('etapes/index.html', { ecran: 'abonnement' });
    if (page === 'pass/index.html') return navigate('pays/index.html', {});
    if (page === 'renouvellement/index.html') return returnToFinalPreview();
    return true;
  }

  // Android and the visible Back buttons share this route table. The initial
  // language screen is the only route allowed to close the host activity.
  function handleAndroidBack() {
    const page = pageName();
    const view = params().get('ecran');
    if (page === 'etapes/index.html' && view === 'langue') return 'EXIT_APP';
    if (page === 'resultat/index.html' || page === 'previsualisation/vue.html'
      || (page === 'suite/index.html' && view === 'chargement')) return 'HANDLED';
    if (page === 'etapes/index.html'
      && ['hors-ligne', 'actif-express', 'actif-pro'].includes(view)) return 'HANDLED';
    handleBack();
    return 'HANDLED';
  }

  function applyReview() {
    if (pageName() !== 'previsualisation/vue.html') return;
    const capture = state.captures[String(state.scene)];
    if (capture && capture.videoUri && window.vitrineReview && typeof window.vitrineReview.setCapture === 'function') {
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

  function applyLoading() {
    if (pageName() !== 'suite/index.html' || params().get('ecran') !== 'chargement' || !window.vitrineLoading) return;
    if (state.render.renderStatus === 'error' && typeof window.vitrineLoading.setError === 'function') {
      window.vitrineLoading.setError({ message: state.render.errorMessage, retryable: true });
    } else if (typeof window.vitrineLoading.setProgress === 'function') {
      window.vitrineLoading.setProgress(state.render.renderStatus === 'rendering' ? state.render.progress : null);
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

  let initialized = false;
  function init() {
    if (initialized) return;
    initialized = true;
    updateFromLocation();
    document.documentElement.dataset.vitrineScreen = screenForLocation();
    document.documentElement.dataset.vitrineLivraison = 'intent-only';
    fillAnswers();
    applyReview();
    applyLoading();
    applyResult();
    persist();
  }

  function matchingRenderRequest(detail) {
    if (!state.render.requestId || !detail.requestId) return true;
    return state.render.requestId === detail.requestId;
  }

  function handleProgress(detail) {
    if (!matchingRenderRequest(detail) || !Number.isFinite(detail.progress) || detail.progress < 0 || detail.progress > 100) return false;
    if (state.render.renderStatus === 'ready' || state.render.renderStatus === 'error') return false;
    if (state.render.progress != null && detail.progress < state.render.progress) return false;
    state.render.renderStatus = 'rendering';
    state.render.progress = detail.progress;
    state.render.errorMessage = null;
    persist();
    if (pageName() === 'suite/index.html' && window.vitrineLoading) window.vitrineLoading.setProgress(detail.progress);
    if (pageName() === 'resultat/index.html' && window.vitrineResultat) window.vitrineResultat.setRenderResult({ ...state.render });
    return true;
  }

  function handleError(detail) {
    const pendingReview = state.pendingReview;
    if (pendingReview && detail.requestId === pendingReview.requestId
      && (detail.kind === 'validation' || detail.kind === 'capture')) {
      state.pendingReview = null;
      persist();
      if (window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') {
        window.vitrineReview.setCapturePending(false);
      }
      const reviewStatus = document.getElementById('review-media-status');
      if (reviewStatus) reviewStatus.textContent = typeof detail.message === 'string'
        ? detail.message.slice(0, 300) : 'La validation a échoué. La prise est conservée.';
      return true;
    }
    const pending = state.pendingCapture;
    const captureError = detail.kind === 'capture' || detail.operation === 'capture' || detail.operation === 'camera'
      || (pending && detail.requestId === pending.requestId);
    if (captureError) {
      if (pending && detail.requestId && detail.requestId !== pending.requestId) return false;
      const message = typeof detail.message === 'string' && detail.message.trim()
        ? detail.message.trim().slice(0, 300)
        : state.language === 'en' ? 'The recording could not be created. The other scenes are kept.' : 'La prise n’a pas pu être créée. Les autres scènes sont conservées.';
      state.pendingCapture = null;
      persist();
      const status = document.getElementById('review-media-status');
      if (status) status.textContent = message;
      if (window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') window.vitrineReview.setCapturePending(false);
      return true;
    }
    if (!matchingRenderRequest(detail)) return false;
    const message = typeof detail.message === 'string' && detail.message.trim()
      ? detail.message.trim().slice(0, 300)
      : state.language === 'en' ? 'The video could not be created. Your four scenes are kept.' : 'La vidéo n’a pas pu être créée. Vos quatre scènes sont conservées.';
    state.render.renderStatus = 'error';
    state.render.errorMessage = message;
    persist();
    if (pageName() === 'suite/index.html' && window.vitrineLoading && typeof window.vitrineLoading.setError === 'function') {
      window.vitrineLoading.setError({ message, code: detail.code || null, retryable: detail.retryable !== false });
    } else if (pageName() === 'resultat/index.html' && window.vitrineResultat) {
      window.vitrineResultat.setRenderResult({ ...state.render, renderStatus: 'error' });
    } else {
      const status = document.getElementById('review-media-status');
      if (status) status.textContent = message;
    }
    // Ne jamais effacer state.captures ici : les quatre prises restent disponibles.
    return true;
  }

  function handleSceneVideo(detail) {
    const scene = Number(detail.scene);
    if (!Number.isInteger(scene) || scene < 1 || scene > 4 || !text(detail.videoId) || !allowedUri(detail.videoUri)) return false;
    const pending = state.pendingCapture;
    const pendingReview = state.pendingReview;
    if (pending && (pending.scene !== scene || (detail.requestId && detail.requestId !== pending.requestId))) return false;
    if (pendingReview && (pendingReview.scene !== scene
      || detail.requestId !== pendingReview.requestId)) return false;
    if (detail.creationId && state.creationId && detail.creationId !== state.creationId) return false;
    // A validation response must answer the native validation request. A new
    // recording can still return validated=false for the Web review page.
    if (pendingReview && detail.validated !== true) return false;
    const requestId = detail.requestId || (pending ? pending.requestId : pendingReview ? pendingReview.requestId : null);
    const advance = detail.advance || (pendingReview ? pendingReview.advance : '');
    if (pendingReview && advance !== pendingReview.advance) return false;
    state.scene = scene;
    state.captures[String(scene)] = {
      requestId,
      creationId: detail.creationId || state.creationId || null,
      videoId: detail.videoId,
      videoUri: detail.videoUri,
      posterUri: allowedUri(detail.posterUri) ? detail.posterUri : null,
      validated: detail.validated === true
    };
    if (detail.creationId) state.creationId = text(detail.creationId) || state.creationId;
    if (pending) state.pendingCapture = null;
    if (pendingReview) state.pendingReview = null;
    if (window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') {
      window.vitrineReview.setCapturePending(false);
    }
    persist();
    // Only the native manager has validated the take. Follow its route; never
    // turn a Web button click into a second, local validation state.
    if (detail.validated === true && advance === 'next-scene') {
      state.scene = Math.min(4, scene + 1);
      persist();
      navigate('scenes/guide.html', modelParams({ scene: state.scene }));
      return true;
    }
    if (detail.validated === true && advance === 'editing') {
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
    if (!Number.isInteger(scene) || scene < 1 || scene > 4) return false;
    const pending = state.pendingCapture;
    if (pending && detail.requestId && detail.requestId !== pending.requestId) return false;
    if (detail.retake === true) delete state.captures[String(scene)];
    state.pendingCapture = null;
    state.scene = scene;
    persist();
    navigate('scenes/guide.html', modelParams({ scene }));
    return true;
  }

  function handleFinalVideo(detail) {
    if (!text(detail.videoId) || !allowedUri(detail.videoUri)) return false;
    if (!matchingRenderRequest(detail)) return false;
    state.render = {
      requestId: detail.requestId || state.render.requestId,
      creationId: detail.creationId || state.creationId,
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
    if (nextCreationId) state.creationId = nextCreationId;
    else if (!state.creationId) state.creationId = state.render.creationId;
    if (Number.isInteger(detail.credits) && detail.credits >= 0) state.credits = detail.credits;
    persist();
    if (pageName() === 'resultat/index.html' && window.vitrineResultat) {
      if (state.credits !== null && typeof window.vitrineResultat.setState === 'function') window.vitrineResultat.setState({ credits: state.credits });
      window.vitrineResultat.setRenderResult(state.render);
    }
    else navigate('resultat/index.html', modelParams());
    return true;
  }

  function handleOutput(detail) {
    const action = detail.action === 'partager' ? 'share' : detail.action === 'enregistrer' ? 'save' : detail.action;
    if (!['share', 'save'].includes(action)) return false;
    if (Number.isInteger(detail.credits) && detail.credits >= 0) {
      state.credits = detail.credits;
      persist();
      if (pageName() === 'resultat/index.html' && window.vitrineResultat && typeof window.vitrineResultat.setState === 'function') {
        window.vitrineResultat.setState({ credits: state.credits });
      }
    }
    if (pageName() === 'resultat/index.html' && window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
      window.vitrineResultat.setActionState({
        action,
        status: detail.status === 'success' ? 'success' : 'error',
        videoId: detail.videoId || state.render.videoId
      });
    }
    return true;
  }

  function handleInbound(event) {
    const detail = event.detail || {};
    if (detail.operation === 'sortie') return handleOutput(detail);
    if (detail.operation === 'progression') return handleProgress(detail);
    if (detail.operation === 'erreur') return handleError(detail);
    if (detail.operation === 'video-scene') return handleSceneVideo(detail);
    if (detail.operation === 'guide-scene') return handleGuideScene(detail);
    if (detail.operation === 'video-finale') return handleFinalVideo(detail);
    return false;
  }

  function dispatchRoute(event) {
    const detail = event.detail || {};
    const action = detail.action;
    if (event.cancelable) event.preventDefault();
    if (action === 'back') {
      handleBack();
      return;
    }

    if (event.type === 'vitrine:etapes-action') {
      if (detail.selected) state.language = detail.selected === 'en' ? 'en' : 'fr';
      else if (detail.language) state.language = detail.language === 'en' ? 'en' : 'fr';
      persist();
      if (detail.screen === 'langue' && action === 'next') return navigate('etapes/index.html', { ecran: 'accueil' });
      if (detail.screen === 'accueil' && action === 'next') return navigate('parcours/index.html', { ecran: 'secteurs' });
      if (detail.screen === 'abonnement' && action === 'next') return navigate('pays/index.html', {});
      if (action === 'plans') return navigate('etapes/index.html', { ecran: 'abonnement' });
      if (action === 'restart' || action === 'continue' || action === 'retry') return returnToFinalPreview();
      return;
    }

    if (event.type === 'vitrine:parcours-action') {
      if (action !== 'select') return;
      if (detail.screen === 'secteurs') {
        if (detail.choice === 'beaute') return beautyUnavailable();
        state.sector = detail.choice === 'resto' ? 'restauration' : 'commerce';
        persist();
        return navigate('presentations/index.html', { ecran: state.sector === 'restauration' ? 'restauration' : 'commerce' });
      }
      // Beauté reste visible mais ne peut pas être sélectionnée dans cette copie.
      if (detail.screen === 'specialites' || detail.screen === 'formats-beaute' || detail.choice === 'beaute') return beautyUnavailable();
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
      return beautyUnavailable();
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
      if (detail.format) state.format = detail.format;
      if (detail.language) state.language = detail.language === 'en' ? 'en' : 'fr';
      if (action === 'next' && detail.screen === 'questions') {
        const fields = qFields(detail.answers);
        if (Object.keys(fields).length) state.answers = fields;
        else document.querySelectorAll('#form input[name^="q-"]').forEach(input => { state.answers[input.name] = input.value.trim(); });
        persist();
        emit('reponses', { fields: state.answers });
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
        return emit(action === 'share' ? 'partager' : 'enregistrer', { videoId: detail.videoId || state.render.videoId });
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
      if (action === 'next') return navigate('pays/index.html', {});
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
