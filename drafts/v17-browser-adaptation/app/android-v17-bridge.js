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
  const PENDING_RENDER_KEY = 'vitrine-lot17-pending-render';
  // Le délai ne décide pas d'un échec Media3 : il signale seulement une réponse
  // native qui tarde et propose de la vérifier, sans annuler le rendu.
  const RENDER_WATCHDOG_MS = 45000;
  const INSETS_KEY = 'vitrine-lot17-insets';
  // Références de prises rendues par Android (ni fichier vidéo, ni validation).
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
    's-guide-intro', 's-film-intro', 's-capture', 's-review', 's-loading',
    's-result', 's-result-express', 's-result-pro', 's-abonnement', 's-pays', 's-abo-choix', 's-payer',
    's-active-express', 's-active-pro', 's-renouvellement', 's-echec', 's-no-network', 's-splash'
  ]);
  // Guide de scène et écran avant caméra : bouton Retour visible, autorisé.
  // Revue et chargement : aucun retour (les prises ne se perdent jamais).
  const NO_BACK_SCREENS = new Set(['s-review', 's-loading']);
  const hostPending = { capture: null, render: null, payment: null, actions: Object.create(null) };
  const hostTerminalResponses = new Map();
  let captureRecords = Object.create(null);
  let renderState = {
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
  };
  let nativeProtocolRestored = false;
  let renderRequestCache = null;
  let renderResumeNeeded = false;
  let renderWatchdog = null;
  let nativeFormContract = null;
  let lastFormVisibilityAudit = null;

  const safeRequestId = value => typeof value === 'string' && value.trim().length > 0 && value.length <= 256;
  const safeVideoId = value => typeof value === 'string' && value.trim().length > 0 && value.length <= 256;
  const safeId = value => typeof value === 'string' && /^[A-Za-z0-9._:-]{1,256}$/.test(value);
  const safeCreationId = value => typeof value === 'string' && /^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/.test(value);
  const absoluteMediaUri = value => {
    try {
      return typeof value === 'string' && ['http:', 'https:', 'blob:', 'content:'].includes(new URL(value).protocol);
    } catch (_) {
      return false;
    }
  };
  const creationMatches = value => {
    if (value == null || value === '') return true;
    return safeCreationId(value) && (!state.creationId || state.creationId === value);
  };
  const adoptCreationId = value => {
    if (value == null || value === '') return true;
    if (!safeCreationId(value) || (state.creationId && state.creationId !== value)) return false;
    state.creationId = value;
    return true;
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
      creationId: state.creationId,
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
    delete captureRecords[String(sceneNumber)];
    persistCaptureRefs();
    return requestCapture(sceneNumber);
  }

  function invalidateCapture(scene) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    delete captureRecords[String(sceneNumber)];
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

  // Dernier contrôle avant la caméra ou le montage : l'application possède toutes les réponses.
  function openMissingAnswers() {
    if (!hasNative('getSavedResponsesJson')) return false;
    const complete = answers => {
      const values = Object.values(answers && typeof answers === 'object' ? answers : {});
      return values.length > 0 && values.every(value => String(value == null ? '' : value).trim());
    };
    if (complete(parseJson(callNative('getSavedResponsesJson'), {}))) return false;
    if (complete(state.answers)) {
      callNative('saveResponses', JSON.stringify(state.answers));
      return false;
    }
    navigate('suite/index.html', { ecran: 'questions', format: state.format });
    return true;
  }

  function renderRequestPayload(requestId, scenes) {
    return {
      requestId,
      creationId: state.creationId,
      format: state.format,
      sector: state.sector,
      specialty: state.specialty,
      scenes,
      language: state.language
    };
  }

  function validRenderRequestPayload(raw, requestId) {
    const payload = parseJson(raw, null);
    if (!payload || payload.requestId !== requestId || !Array.isArray(payload.scenes) || payload.scenes.length !== 4) return null;
    const creationId = payload.creationId == null || payload.creationId === '' ? null : payload.creationId;
    if (creationId != null && !safeCreationId(creationId)) return null;
    const scenes = [];
    for (let index = 0; index < 4; index += 1) {
      const item = payload.scenes[index];
      if (!item || item.scene !== index + 1 || !safeVideoId(item.videoId)) return null;
      scenes.push({ scene: index + 1, videoId: item.videoId });
    }
    return {
      requestId,
      creationId,
      format: typeof payload.format === 'string' ? payload.format : 't1',
      sector: typeof payload.sector === 'string' ? payload.sector : null,
      specialty: typeof payload.specialty === 'string' ? payload.specialty : null,
      scenes,
      language: payload.language === 'en' ? 'en' : 'fr'
    };
  }

  // Une nouvelle document WebView ne doit pas perdre la réponse terminale qui a
  // pu arriver pendant la navigation. Le même requestId permet à Android de
  // rejouer sa réponse mémorisée avant toute nouvelle validation de prises.
  function resumePendingRender(forceEmit = false) {
    const pending = hostPending.render;
    if (!pending) return null;
    if (!renderResumeNeeded && !forceEmit) return pending.requestId;
    if (!renderRequestCache || renderRequestCache.requestId !== pending.requestId) {
      const scenes = renderPayload();
      if (!scenes) {
        renderResumeNeeded = false;
        showStatus('render_request_payload_unavailable');
        return null;
      }
      renderRequestCache = renderRequestPayload(pending.requestId, scenes);
    }
    const payload = renderRequestCache;
    if (payload.creationId && state.creationId && payload.creationId !== state.creationId) {
      renderResumeNeeded = false;
      showStatus('render_request_session_mismatch');
      return null;
    }
    renderResumeNeeded = false;
    emitHostRequest('render.prepare', payload);
    scheduleRenderWatchdog();
    return pending.requestId;
  }

  function requestRender(force) {
    // Un essai explicite après une erreur utilise un nouvel identifiant. En
    // revanche, une reprise de document conserve l'identifiant déjà envoyé.
    if (hostPending.render && force === true) {
      hostPending.render = null;
      renderResumeNeeded = false;
    }
    if (hostPending.render) return resumePendingRender();
    if (openMissingAnswers()) return null;
    const scenes = renderPayload();
    if (!scenes) {
      // Une prise manque : ouvrir directement son guide, sans message bloquant.
      const missing = [1, 2, 3, 4].find(scene => !captureRecords[scene] || !safeVideoId(captureRecords[scene].videoId)) || 1;
      state.scene = missing - 1;
      navigate('scenes/guide.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: missing });
      return null;
    }
    const requestId = nextRequestId('render');
    const payload = renderRequestPayload(requestId, scenes);
    renderRequestCache = payload;
    hostPending.render = { requestId };
    renderResumeNeeded = false;
    renderState = {
      requestId,
      creationId: state.creationId,
      renderStatus: 'pending',
      progress: null,
      videoId: null,
      videoUri: null,
      posterUri: null,
      duration: null,
      aspectRatio: null,
      errorMessage: null
    };
    persistPendingRender();
    const request = emitHostRequest('render.prepare', payload);
    scheduleRenderWatchdog();
    // The official s-loading document is the active WebView surface. The native
    // host owns the real work; this deferred navigation lets a synchronous host
    // rejection remain visible and prevents a ready callback from being hidden.
    window.setTimeout(() => {
      if (hasNative('handleHostRequest') && hostPending.render && hostPending.render.requestId === requestId) {
        navigate('suite/index.html', { ecran: 'chargement', format: state.format });
      }
    }, 0);
    return request;
  }

  function requestOutputAction(action, videoId) {
    if (!['share', 'save'].includes(action) || !safeVideoId(videoId)) return null;
    const actionName = action === 'share' ? 'share.whatsapp' : 'export.save';
    const existing = hostPending.actions[actionName];
    if (existing) return existing.requestId;
    const requestId = nextRequestId(action === 'share' ? 'share' : 'save');
    hostPending.actions[actionName] = { requestId, videoId, action };
    return emitHostRequest(actionName, { requestId, creationId: state.creationId, videoId, language: state.language });
  }

  function requestPayment(pass) {
    if (!['express', 'pro'].includes(pass)) return null;
    if (hostPending.payment) return hostPending.payment.requestId;
    const requestId = nextRequestId('payment');
    const returnVideoId = safeVideoId(renderState.videoId) ? renderState.videoId : null;
    hostPending.payment = { requestId, pass, returnVideoId };
    return emitHostRequest('payment.request', {
      requestId,
      creationId: state.creationId,
      videoId: renderState.videoId,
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
        Number(input.scene) < 1 || Number(input.scene) > 4 || !['success', 'error', 'cancelled'].includes(input.status) ||
        !creationMatches(input.creationId)) return false;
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
      if (!adoptCreationId(input.creationId)) return false;
      captureRecords[String(scene)] = {
        requestId: input.requestId,
        creationId: input.creationId || state.creationId,
        scene,
        videoId: input.videoId,
        videoUri: input.videoUri,
        posterUri: input.posterUri || null,
        validated: false
      };
      state.scene = scene - 1;
      persistCaptureRefs();
      // L'identifiant peut être adopté ici pour la première fois : le sauvegarder
      // maintenant évite de perdre les références lors d'un rechargement WebView.
      persistState();
    }
    rememberTerminal(input.requestId, 'capture', input);
    persistUiCheckpoint();
    return true;
  }

  function renderResponseIsDuplicate(input) {
    if (renderState.requestId !== input.requestId) return false;
    if (renderState.renderStatus === 'ready' && input.renderStatus === 'ready') {
      return input.videoId === renderState.videoId && input.videoUri === renderState.videoUri;
    }
    if (renderState.renderStatus === 'error' && input.renderStatus === 'error') {
      const message = typeof input.errorMessage === 'string' ? input.errorMessage.slice(0, 300) : null;
      return message === renderState.errorMessage;
    }
    return false;
  }

  function isRotatedRenderCreation(input, pending) {
    // Après Media3/PostRenderVerifier, SessionLifecycleManager ferme l'ancienne
    // création et envoie un nouvel creationId avec le résultat final. Ce seul
    // cas peut changer l'identifiant, et seulement pour le requestId en cours.
    if (input.renderStatus !== 'ready' || !pending || pending.requestId !== input.requestId ||
        !safeCreationId(input.creationId) || !state.creationId || state.creationId === input.creationId) return false;
    const requestedCreationId = renderState.creationId ||
      (renderRequestCache && renderRequestCache.requestId === input.requestId ? renderRequestCache.creationId : null);
    return requestedCreationId === state.creationId;
  }

  function adoptRenderCreation(input, rotated) {
    if (!adoptCreationId(input.creationId) && !rotated) return false;
    if (rotated) {
      state.creationId = input.creationId;
      // La session native conserve les prises sous son ancien folder de stockage,
      // mais expose désormais le nouvel creationId. Les aligner évite de les
      // perdre au prochain rechargement WebView.
      Object.values(captureRecords).forEach(item => { item.creationId = input.creationId; });
      persistCaptureRefs();
    }
    return true;
  }

  function receiveRender(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !['pending', 'rendering', 'ready', 'error'].includes(input.renderStatus)) return false;
    const pending = hostPending.render;
    const rotatedFinal = isRotatedRenderCreation(input, pending);
    if (!creationMatches(input.creationId) && !rotatedFinal) return false;
    if (renderResponseIsDuplicate(input)) {
      syncRenderRecovery();
      return true;
    }
    if (!pending || pending.requestId !== input.requestId) return completedResponse(input.requestId, 'render', input);
    const currentProgress = Number.isFinite(renderState.progress) ? renderState.progress : null;
    if (input.progress != null && (!Number.isFinite(Number(input.progress)) || Number(input.progress) < 0 || Number(input.progress) > 100)) return false;
    if (input.renderStatus === 'rendering' && input.progress != null && Number(input.progress) >= 100) return false;
    if (input.progress != null && currentProgress != null && Number(input.progress) < currentProgress) return false;
    if (renderState.renderStatus === 'ready' || renderState.renderStatus === 'error') return false;
    if (input.renderStatus === 'ready' && (!safeVideoId(input.videoId) || !absoluteMediaUri(input.videoUri) ||
        (input.posterUri != null && !absoluteMediaUri(input.posterUri)))) return false;
    if (input.duration != null && (!Number.isFinite(Number(input.duration)) || Number(input.duration) < 0)) return false;
    if (!adoptRenderCreation(input, rotatedFinal)) return false;
    persistState();
    if (!renderRequestCache || renderRequestCache.requestId !== input.requestId) {
      const scenes = renderPayload();
      if (scenes) renderRequestCache = renderRequestPayload(input.requestId, scenes);
    }
    renderState = {
      requestId: input.requestId,
      creationId: input.creationId || state.creationId,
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
      renderResumeNeeded = false;
      rememberTerminal(input.requestId, 'render', input);
      clearRenderWatchdog();
      if (input.renderStatus === 'ready') {
        clearPendingRender();
        renderRequestCache = null;
      } else {
        // Conserver la charge utile et les prises : un nouvel essai pourra être
        // corrélé par Android sans effacer la création.
        persistPendingRender();
      }
    } else {
      persistPendingRender();
      scheduleRenderWatchdog();
    }
    syncLoadingSurface();
    syncRenderRecovery();
    if (input.renderStatus === 'ready') {
      // Ne pas effacer les références des prises ou les réponses à la fin
      // du montage. Leur conservation effective dépend aussi de l'hôte natif.
      showFinalResult({
        requestId: input.requestId,
        creationId: input.creationId || state.creationId,
        videoId: input.videoId,
        videoUrl: input.videoUri,
        posterUri: input.posterUri,
        duration: input.duration,
        aspectRatio: input.aspectRatio
      });
    } else if (input.renderStatus === 'error') {
      // Le détail technique reste dans les logs Android ; l'écran propose une
      // action de reprise sans effacer les réponses ni les quatre prises.
      showStatus('render_error_preserved');
      if (pageName() === 'resultat/index.html' && window.vitrineResultat && typeof window.vitrineResultat.setRenderResult === 'function') {
        try { window.vitrineResultat.setRenderResult(renderState); } catch (_) {}
      }
    } else if (pageName() === 'resultat/index.html' && window.vitrineResultat && typeof window.vitrineResultat.setRenderResult === 'function') {
      try { window.vitrineResultat.setRenderResult(renderState); } catch (_) {}
    }
    return true;
  }

  function receiveAction(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !safeVideoId(input.videoId) ||
        (input.operationId != null && !safeId(input.operationId)) ||
        !['pending', 'success', 'error'].includes(input.status) || !creationMatches(input.creationId)) return false;
    const actionName = input.action === 'save' ? 'export.save' : input.action === 'share' ? 'share.whatsapp' : null;
    if (!actionName) return false;
    if (!adoptCreationId(input.creationId)) return false;
    const pending = hostPending.actions[actionName];
    if (!pending || pending.requestId !== input.requestId || pending.videoId !== input.videoId) {
      return completedResponse(input.requestId, 'action', input);
    }
    if (input.status === 'pending') {
      if (window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
        try { window.vitrineResultat.setActionState({ action: pending.action, creationId: input.creationId || state.creationId, videoId: input.videoId, status: 'pending' }); } catch (_) {}
      }
      return true;
    }
    delete hostPending.actions[actionName];
    rememberTerminal(input.requestId, 'action', input);
    if (window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
      try { window.vitrineResultat.setActionState({ action: pending.action, creationId: input.creationId || state.creationId, videoId: input.videoId, status: input.status }); } catch (_) {}
    }
    return true;
  }

  function receivePayment(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) ||
        (input.operationId != null && !safeId(input.operationId)) ||
        !['success', 'error', 'cancelled'].includes(input.status) ||
        !creationMatches(input.creationId)) return false;
    if (!adoptCreationId(input.creationId)) return false;
    const pending = hostPending.payment;
    if (!pending || pending.requestId !== input.requestId) return completedResponse(input.requestId, 'payment', input);
    if (input.status === 'success') {
      hostPending.payment = null;
      rememberTerminal(input.requestId, 'payment', input);
      if (pending.returnVideoId && pending.returnVideoId === renderState.videoId && hasStoredResult()) {
        return navigate('resultat/index.html');
      }
      return navigate('etapes/index.html', { ecran: pending.pass === 'pro' ? 'actif-pro' : 'actif-express' });
    }
    hostPending.payment = null;
    rememberTerminal(input.requestId, 'payment', input);
    if (window.vitrinePass && typeof window.vitrinePass.setPaymentPending === 'function') {
      window.vitrinePass.setPaymentPending(false);
    }
    // Achat non confirmé : rien n'est activé et la vidéo reste conservée.
    if (pageName() === 'pass/index.html') navigate('suite/index.html', { ecran: 'echec', format: state.format });
    return true;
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
  function persistPendingRender() {
    const creationId = renderState.creationId || state.creationId || null;
    if (!renderState.requestId || !safeRequestId(renderState.requestId) ||
        (creationId != null && !safeCreationId(creationId))) return;
    writeJson(PENDING_RENDER_KEY, {
      requestId: renderState.requestId,
      creationId,
      renderStatus: renderState.renderStatus,
      progress: renderState.progress,
      errorMessage: renderState.errorMessage || null,
      // Conserver la charge utile permet de rejouer une réponse terminale même
      // après que les références de prises ont été nettoyées par Android.
      request: renderRequestCache && renderRequestCache.requestId === renderState.requestId
        ? renderRequestCache
        : null
    });
  }

  function clearPendingRender() {
    try { sessionStorage.removeItem(PENDING_RENDER_KEY); } catch (_) {}
  }

  function syncLoadingSurface() {
    if (pageName() !== 'suite/index.html' || !window.vitrineLoading || typeof window.vitrineLoading.setProgress !== 'function') return;
    try {
      if (renderState.renderStatus === 'rendering') {
        // Le montage affiche 0 % dès son acceptation native, puis suit le moteur
        // étape par étape (25/12) : jamais « — % » pendant un rendu en cours.
        window.vitrineLoading.setProgress(Number.isFinite(renderState.progress) ? renderState.progress : 0);
      } else {
        window.vitrineLoading.setProgress(null);
      }
    } catch (_) {}
  }

  // Marges des barres système (WindowInsets) : assets/touch.css les applique à la page.
  function showSystemInsets(insets) {
    const root = document.documentElement;
    if (!root || !root.style) return;
    ['top', 'right', 'bottom', 'left', 'keyboard'].forEach(side => {
      const size = Math.max(0, Number(insets[side]) || 0);
      root.style.setProperty(`--vitrine-inset-${side}`, `${size}px`);
    });
    // Clavier ouvert : garder le champ en cours visible au-dessus.
    const field = document.activeElement;
    if (Number(insets.keyboard) > 0 && field && field.matches?.('input, textarea, select')) {
      field.scrollIntoView?.({ block: 'center' });
    }
  }
  // Même marges dès l'ouverture de la page suivante, sans saut visuel.
  showSystemInsets({ ...readJson(INSETS_KEY, {}), keyboard: 0 });

  function hasStoredResult() {
    const result = readJson(RESULT_KEY, {});
    return safeVideoId(result.videoId) && absoluteMediaUri(result.videoUrl) &&
      (result.creationId == null || safeCreationId(result.creationId));
  }

  function continueToExistingResult() {
    if (hasStoredResult()) return navigate('resultat/index.html');
    return navigate('parcours/index.html', { ecran: 'secteurs' });
  }

  // Un vrai nouveau départ : réponses, prises, brouillon et vidéo en cours sont
  // abandonnés, puis la page ouvre directement les modèles du même secteur.
  function sectorModelsRoute() {
    if (state.sector === 'beaute') {
      return ['parcours/index.html', { ecran: 'formats-beaute', specialite: state.specialty || 'coiffeur' }];
    }
    if (state.sector === 'restauration' || state.sector === 'commerce') {
      return ['formats/index.html', { secteur: state.sector }];
    }
    return ['parcours/index.html', { ecran: 'secteurs' }];
  }

  // Chaque page est un nouveau document : les références doivent la traverser.
  function persistCaptureRefs() {
    writeJson(CAPTURE_REFS_KEY, { version: 1, captures: Object.values(captureRecords) });
  }

  function loadCaptureRefs(creationId) {
    const saved = readJson(CAPTURE_REFS_KEY, null);
    if (!saved || saved.version !== 1 || !Array.isArray(saved.captures) || saved.captures.length > 4) return;
    const refs = Object.create(null);
    for (const item of saved.captures) {
      if (!item || !Number.isInteger(item.scene) || item.scene < 1 || item.scene > 4 || refs[item.scene] ||
          !safeVideoId(item.videoId) || !absoluteMediaUri(item.videoUri) ||
          (item.creationId || null) !== (creationId || null)) return;
      refs[String(item.scene)] = item;
    }
    captureRecords = refs;
  }

  const previewAnswerKeys = () => Object.keys(sessionStorage).filter(key => key.startsWith('vitrine-preview-answers-'));

  // La vidéo déjà terminée reste gardée : seul « Recommencer » du résultat la quitte.
  function openCreation(saved) {
    // Nouvelle création : l'ancienne vidéo, déjà enregistrée ou partagée, quitte l'application.
    try { sessionStorage.removeItem(RESULT_KEY); } catch (_) {}
    state.creationId = safeCreationId(saved.creationId) ? saved.creationId : null;
    state.answers = saved.answers && typeof saved.answers === 'object' ? saved.answers : {};
    state.__lastAnswers = '';
    state.scene = Math.max(0, Math.min(3, Number(saved.scene) || 0));
    restoredUi = {};
    restoredCanonicalResponses = state.answers;
    captureRecords = Object.create(null);
    (Array.isArray(saved.captures) ? saved.captures : []).forEach(item => {
      const scene = Number(item && item.scene);
      if (Number.isInteger(scene) && scene >= 1 && scene <= 4 && safeVideoId(item.videoId) && absoluteMediaUri(item.videoUri)) {
        captureRecords[String(scene)] = { ...item, scene, creationId: item.creationId || state.creationId };
      }
    });
    hostPending.capture = null;
    hostPending.render = null;
    renderRequestCache = null;
    renderResumeNeeded = false;
    clearRenderWatchdog();
    hideRenderRecovery();
    renderState = { requestId: null, creationId: null, renderStatus: 'pending', progress: null, videoId: null, videoUri: null, posterUri: null, duration: null, aspectRatio: null, errorMessage: null };
    clearPendingRender();
    try { previewAnswerKeys().forEach(key => sessionStorage.removeItem(key)); } catch (_) {}
    persistCaptureRefs();
  }

  // Après les questions : première scène qui reste à faire. Les prises gardées ne
  // sont jamais refilmées sans « Refaire ».
  function continueScenes() {
    const common = { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined };
    const waiting = [1, 2, 3, 4].find(scene => !captureRecords[scene] || captureRecords[scene].validated === false);
    const scene = waiting || 4;
    state.scene = scene - 1;
    if (captureRecords[scene]) {
      if (hasNative('openSceneReview')) { persistState(); callNative('openSceneReview', scene - 1); return true; }
      return navigate('previsualisation/vue.html', { ...common, scene });
    }
    if (scene === 1) return navigate('avant-tournage/guide-intro.html', { ...common, scene });
    return navigate('scenes/guide.html', { ...common, scene });
  }

  function resetCreationState() {
    state.answers = {};
    state.__lastAnswers = '';
    state.creationId = null;
    state.scene = 0;
    restoredUi = {};
    captureRecords = Object.create(null);
    hostPending.capture = null;
    hostPending.render = null;
    hostPending.payment = null;
    hostPending.actions = Object.create(null);
    renderRequestCache = null;
    renderResumeNeeded = false;
    clearRenderWatchdog();
    hideRenderRecovery();
    renderState = { requestId: null, creationId: null, renderStatus: 'pending', progress: null, videoId: null, videoUri: null, posterUri: null, duration: null, aspectRatio: null, errorMessage: null };
    try {
      [RESULT_KEY, CAPTURE_REFS_KEY, SELECTED_TEMPLATE_KEY].forEach(key => sessionStorage.removeItem(key));
      previewAnswerKeys().forEach(key => sessionStorage.removeItem(key));
    } catch (_) {}
    clearPendingRender();
  }

  // Autres boutons « Recommencer » (abonnement, fin de Pass, offres) : retour à la
  // prévisualisation finale, rien n'est effacé. Sans vidéo, les modèles du secteur.
  function returnToFinalPreview() {
    return hasStoredResult() ? navigate('resultat/index.html') : navigate(...sectorModelsRoute());
  }

  // Réservé au bouton « Recommencer » de la prévisualisation finale.
  function startNewCreation() {
    pendingRestart = true;
    // Android efface la session puis rappelle resetSessionToBlank : ne pas lancer
    // une seconde navigation en parallèle. Sans hôte Android, faire la même chose ici.
    if (hasNative('startNewSessionFromUi')) {
      callNative('startNewSessionFromUi');
      return true;
    }
    pendingRestart = false;
    return exitToTemplates(false);
  }

  // Prises et vidéo supprimées. « Quitter » garde les réponses écrites ; « Recommencer » les efface aussi.
  function exitToTemplates(keepAnswers = true) {
    const answers = keepAnswers ? state.answers : {};
    resetCreationState();
    state.answers = answers;
    persistState();
    return navigate(...sectorModelsRoute());
  }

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
    creationId: safeCreationId(stored.creationId) ? stored.creationId : null,
    answers: stored.answers && typeof stored.answers === 'object' ? stored.answers : {},
    offerOrigin: stored.offerOrigin === 'renouvellement' ? 'renouvellement' : 'abonnement',
    screenId: ''
  };
  loadCaptureRefs(state.creationId);
  const storedResult = readJson(RESULT_KEY, {});
  // L'écran du résultat parle toujours de la vidéo terminée, pas du brouillon ouvert.
  if (/\/resultat\/(?:index\.html)?$/.test(location.pathname) && safeCreationId(storedResult.creationId)) state.creationId = storedResult.creationId;
  if (safeVideoId(storedResult.videoId) && absoluteMediaUri(storedResult.videoUrl) &&
      (storedResult.creationId == null ||
        (safeCreationId(storedResult.creationId) && (!state.creationId || state.creationId === storedResult.creationId)))) {
    renderState = {
      requestId: safeRequestId(storedResult.requestId) ? storedResult.requestId : null,
      creationId: storedResult.creationId || state.creationId,
      renderStatus: 'ready',
      progress: 100,
      videoId: storedResult.videoId,
      videoUri: storedResult.videoUrl,
      posterUri: storedResult.posterUri || null,
      duration: Number.isFinite(Number(storedResult.duration)) ? Number(storedResult.duration) : null,
      aspectRatio: storedResult.aspectRatio || null,
      errorMessage: null
    };
  }
  const storedPendingRender = readJson(PENDING_RENDER_KEY, {});
  const storedPendingCreationId = storedPendingRender.creationId == null || storedPendingRender.creationId === ''
    ? null
    : storedPendingRender.creationId;
  if (safeRequestId(storedPendingRender.requestId) &&
      (storedPendingCreationId == null || safeCreationId(storedPendingCreationId)) &&
      (!state.creationId || state.creationId === storedPendingCreationId) &&
      ['pending', 'rendering', 'error'].includes(storedPendingRender.renderStatus)) {
    renderState = {
      requestId: storedPendingRender.requestId,
      creationId: storedPendingCreationId,
      renderStatus: storedPendingRender.renderStatus,
      progress: Number.isFinite(Number(storedPendingRender.progress)) ? Number(storedPendingRender.progress) : null,
      videoId: null,
      videoUri: null,
      posterUri: null,
      duration: null,
      aspectRatio: null,
      errorMessage: typeof storedPendingRender.errorMessage === 'string' ? storedPendingRender.errorMessage : null
    };
    if (!state.creationId) state.creationId = storedPendingCreationId;
    renderRequestCache = validRenderRequestPayload(storedPendingRender.request, storedPendingRender.requestId) ||
      validRenderRequestPayload(storedPendingRender.payload, storedPendingRender.requestId);
    if (renderRequestCache && !renderRequestCache.creationId) renderRequestCache.creationId = storedPendingCreationId;
    // Les anciens brouillons n'ont pas de charge utile persistée : reconstruire
    // uniquement si les quatre prises sont encore disponibles et cohérentes.
    if (!renderRequestCache) {
      const scenes = renderPayload();
      if (scenes) renderRequestCache = renderRequestPayload(storedPendingRender.requestId, scenes);
    }
    if (storedPendingRender.renderStatus !== 'error') {
      hostPending.render = { requestId: storedPendingRender.requestId };
      renderResumeNeeded = true;
    }
  }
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
        'hors-ligne': 's-no-network' })[view] || 's-lang';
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
    if (page === 'renouvellement/index.html') return 's-renouvellement';
    if (page === 'avant-tournage/parle-fort.html') return 's-film-intro';
    if (page === 'scenes/guide.html') return 's-capture';
    if (page === 'previsualisation/vue.html') return 's-review';
    if (page === 'pays/index.html') return 's-pays';
    if (page === 'pass/index.html') return params.get('ecran') === 'payer' ? 's-payer' : 's-abo-choix';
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
      creationId: state.creationId,
      sector: state.sector,
      specialty: state.specialty,
      format: state.format,
      country: state.country,
      scene: state.scene + 1,
      answers: state.answers,
      offerOrigin: state.offerOrigin,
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

  let handlingBack = false;
  function navigate(path, extra = {}) {
    persistState();
    if (window.__vitrineScrollSave) window.__vitrineScrollSave();
    const target = route(path, extra);
    if (location.href !== target) {
      if (handlingBack) {
        try { sessionStorage.setItem('vv-back', '1'); } catch (_) {}
      }
      location.replace(target);
    } else {
      updateStateFromLocation();
      notifyScreen(screenForLocation());
      applyRestoredPageState();
    }
  }

  const FORM_INPUT_ALIASES = Object.freeze({
    salon: 'q-nom', ville: 'q-quartier', contact: 'q-whatsapp', prix: 'q-prix',
    commerce: 'q-nom', nom: 'q-nom', produit: 'q-produit', prestation: 'q-produit', accroche: 'q-accroche',
    demonstration: 'q-accroche', habituel: 'q-prix', promo: 'q-promo', fin: 'q-fin',
    localisation: 'q-quartier', whatsapp: 'q-whatsapp', offre: 'q-produit', contenu: 'q-accroche'
  });

  function inputForContractKey(key) {
    const expectedId = FORM_INPUT_ALIASES[key] || `q-${key}`;
    const direct = document.getElementById(expectedId);
    if (direct) return direct;
    return Array.from(document.querySelectorAll('input, textarea, select')).find(input =>
      input.dataset.contractKey === key || input.name === key || input.name === expectedId
    ) || null;
  }

  function answerSnapshot(explicit) {
    const answers = explicit && typeof explicit === 'object' ? { ...explicit } : {};
    if (nativeFormContract && Array.isArray(nativeFormContract.questions)) {
      nativeFormContract.questions.forEach(question => {
        const input = inputForContractKey(question.key);
        // Le champ visible fait foi : la page nomme ses réponses « q-nom », le modèle « nom ».
        if (input) {
          answers[question.key] = String(input.value || '').trim();
        }
      });
    }
    return answers;
  }

  function conditionMatches(condition, answers) {
    const actual = String(answers[condition.key] == null ? '' : answers[condition.key]).trim();
    const operator = String(condition.operator || 'non_blank').trim().toLowerCase().replace(/[ -]/g, '_');
    const value = condition.value == null ? null : String(condition.value);
    const values = Array.isArray(condition.values) && condition.values.length
      ? condition.values.map(String)
      : value == null ? [] : [value];
    switch (operator) {
      case 'non_blank': case 'not_blank': case 'present': case 'exists': case 'truthy': return actual.length > 0;
      case 'blank': case 'is_blank': case 'empty': case 'falsy': case 'missing': return actual.length === 0;
      case 'equals': case 'equal': case 'eq': case 'is': case '==': return value != null && actual === value;
      case 'not_equals': case 'not_equal': case 'neq': case 'is_not': case '!=': return value != null && actual !== value;
      case 'one_of': case 'in': case 'any_of': case 'contains_any': return values.length > 0 && values.includes(actual);
      case 'not_one_of': case 'not_in': case 'none_of': return values.length > 0 && !values.includes(actual);
      case 'contains': return value != null && actual.includes(value);
      case 'not_contains': return value != null && !actual.includes(value);
      default: return false;
    }
  }

  function evaluateNativeFormVisibility(explicitAnswers) {
    const contract = nativeFormContract;
    if (!contract || !Array.isArray(contract.questions)) {
      return { evaluated: false, questionVisibility: {}, groupVisibility: {}, requiredVisibleKeys: [] };
    }
    const answers = answerSnapshot(explicitAnswers == null ? null : explicitAnswers);
    const groups = Array.isArray(contract.groups) ? contract.groups : [];
    const groupVisibility = {};
    groups.forEach(group => {
      const conditions = Array.isArray(group.visibilityConditions) ? group.visibilityConditions : [];
      groupVisibility[group.id] = conditions.every(condition => conditionMatches(condition, answers));
    });
    const questionVisibility = {};
    const requiredVisibleKeys = [];
    contract.questions.forEach(question => {
      const groupVisible = question.groupId == null || groupVisibility[question.groupId] !== false;
      const conditions = Array.isArray(question.visibilityConditions) ? question.visibilityConditions : [];
      const visible = groupVisible && conditions.every(condition => conditionMatches(condition, answers));
      questionVisibility[question.key] = visible;
      const input = inputForContractKey(question.key);
      const field = input && (input.closest('.field') || input.parentElement);
      if (field) {
        field.hidden = !visible;
        field.setAttribute('aria-hidden', visible ? 'false' : 'true');
        field.dataset.visibilityEvaluated = visible ? 'visible' : 'hidden';
      }
      if (input) {
        input.required = visible && question.required === true;
        input.disabled = !visible;
        input.dataset.contractRequired = question.required === true ? 'true' : 'false';
      }
      if (visible && question.required === true) requiredVisibleKeys.push(question.key);
    });
    const visibleQuestionKeys = Object.keys(questionVisibility).filter(key => questionVisibility[key]);
    const visibleGroupIds = Object.keys(groupVisibility).filter(key => groupVisibility[key]);
    lastFormVisibilityAudit = {
      evaluated: true,
      questionVisibility: { ...questionVisibility },
      groupVisibility: { ...groupVisibility },
      visibleQuestionKeys,
      visibleGroupIds,
      requiredVisibleKeys,
      conditionCount: contract.questions.reduce((count, question) => count + (question.visibilityConditions || []).length, 0) +
        groups.reduce((count, group) => count + (group.visibilityConditions || []).length, 0)
    };
    document.documentElement.dataset.vitrineFormVisibility = 'evaluated';
    window.__vitrineFormVisibilityAudit = { ...lastFormVisibilityAudit };
    return lastFormVisibilityAudit;
  }

  function validateNativeFormAnswers(explicitAnswers) {
    const audit = evaluateNativeFormVisibility(explicitAnswers);
    if (!audit.evaluated) return { ok: true, missing: [], audit };
    const answers = answerSnapshot(explicitAnswers);
    const missing = (nativeFormContract.questions || [])
      .filter(question => audit.questionVisibility[question.key] && question.required === true &&
        inputForContractKey(question.key) &&
        !String(answers[question.key] == null ? '' : answers[question.key]).trim())
      .map(question => question.key);
    if (missing.length) {
      const input = inputForContractKey(missing[0]);
      if (input) {
        input.setCustomValidity(state.language === 'en' ? 'Please fill in this field.' : 'Ce champ est à remplir.');
        input.reportValidity?.();
      }
    }
    return { ok: missing.length === 0, missing, audit };
  }

  function applyNativeFormMetadata(raw) {
    const contract = protocolObject(raw);
    if (!contract || !Array.isArray(contract.questions)) return false;
    nativeFormContract = contract;
    contract.questions.forEach(question => {
      const input = inputForContractKey(question.key);
      if (!input) return;
      const field = input.closest('.field') || input.parentElement;
      if (field) {
        field.dataset.formGroupId = question.groupId || '';
        field.dataset.formGroupOrder = String(question.groupOrder ?? '');
        field.dataset.displayPhase = question.displayPhase || 'main';
        field.dataset.late = question.late ? 'true' : 'false';
        field.dataset.visibilityConditions = JSON.stringify(question.visibilityConditions || []);
        if (question.groupLabel) field.dataset.formGroupLabel = question.groupLabel;
      }
      input.required = question.required === true;
      if (question.example) input.dataset.contractExample = question.example;
      input.dataset.contractKey = question.key;
    });
    // Keep the approved layout intact but make the source-authored late block explicit in
    // the DOM. Commerce T4's `fin` therefore remains the final group without inventing text.
    const lateFields = contract.questions
      .filter(question => question.late || ['late', 'end', 'final', 'last'].includes(String(question.displayPhase).toLowerCase()))
      .map(question => inputForContractKey(question.key)?.closest('.field'))
      .filter(Boolean);
    const wrapper = document.querySelector('#s-questions .fields, #form .fields');
    if (wrapper && lateFields.length) lateFields.forEach(field => wrapper.appendChild(field));
    document.documentElement.dataset.vitrineFormContract = 'native-preserved';
    evaluateNativeFormVisibility();
    return true;
  }

  function requestNativeFormMetadata() {
    if (!hasNative('getTemplateFormJson')) return;
    window.setTimeout(() => applyNativeFormMetadata(callNative('getTemplateFormJson')), 0);
  }

  function notifyScreen(next = screenForLocation()) {
    updateStateFromLocation();
    if (next === 's-questions') {
      nativeFormContract = null;
      lastFormVisibilityAudit = null;
    }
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
    // Langue, secteur, modèle et pays suivent chaque écran dans la sauvegarde.
    schedulePersistCheckpoint();
    requestNativeFormMetadata();
    reportLoadedResources();
    scheduleTestBadge();
  }

  function collectRawAnswers() {
    const value = id => document.getElementById(id)?.value?.trim?.() || '';
    switch (state.format) {
      case 'b1':
        // Beauté T1 : cinq réponses. La prestation est toujours le texte du commerçant ;
        // la spécialité choisie reste un contexte et n'est jamais recopiée ici.
        return { salon: value('q-nom'), prestation: value('q-produit'), ville: value('q-quartier'), contact: value('q-whatsapp'), prix: value('q-prix') };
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
    // Sans formulaire à l'écran, relire les champs effacerait toutes les réponses.
    if (!document.querySelector('#form, #s-questions')) return;
    const raw = collectRawAnswers();
    evaluateNativeFormVisibility(raw);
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
      creationId: state.creationId,
      lang: state.language,
      language: state.language,
      sector: state.sector,
      specialty: state.specialty,
      format: state.format,
      templateId: selectedTemplateId(),
      country: state.country,
      sceneIndex: state.scene,
      offerOrigin: state.offerOrigin,
      inputs,
      answers: state.answers
    };
  }

  // Après le remplissage des champs : ne jamais enregistrer un formulaire encore vide.
  function schedulePersistCheckpoint() {
    window.setTimeout(persistUiCheckpoint, 60);
  }

  function persistUiCheckpoint() {
    if (!nativeRestoreComplete || restoredUi.__applying) return;
    callNative('saveUiCheckpoint', JSON.stringify(currentUiCheckpoint()));
  }

  // Diagnostic interne uniquement : aucun message technique n'est affiché au
  // commerçant. L'hôte et les tests lisent cet attribut.
  function showStatus(message) {
    if (message) document.documentElement.dataset.vitrineDiagnostic = String(message);
  }

  function clearRenderWatchdog() {
    if (renderWatchdog !== null) {
      window.clearTimeout(renderWatchdog);
      renderWatchdog = null;
    }
  }

  function scheduleRenderWatchdog() {
    clearRenderWatchdog();
    if (!hostPending.render || !['pending', 'rendering'].includes(renderState.renderStatus) ||
        !hasNative('handleHostRequest')) return;
    const requestId = hostPending.render.requestId;
    const configured = Number(window.__VITRINE_RENDER_WATCHDOG_MS__);
    const delay = Number.isFinite(configured) && configured >= 0 ? configured : RENDER_WATCHDOG_MS;
    renderWatchdog = window.setTimeout(() => {
      renderWatchdog = null;
      if (!hostPending.render || hostPending.render.requestId !== requestId ||
          !['pending', 'rendering'].includes(renderState.renderStatus)) return;
      // Ce délai ne proclame pas un échec Media3. Il rend visible l'absence de
      // réponse et permet de rejouer la requête corrélée à Android.
      showStatus('render_response_pending');
      showRenderRecovery('pending');
    }, delay);
    // Les harnais Node ne doivent pas rester vivants à cause de ce minuteur.
    if (renderWatchdog && typeof renderWatchdog.unref === 'function') renderWatchdog.unref();
  }

  function hideRenderRecovery() {
    document.getElementById('vv-render-recovery')?.remove();
    const stage = document.querySelector('#content .loading-stage');
    if (stage) stage.style.display = '';
  }

  function returnToSceneFourFromRenderRecovery() {
    const common = {
      format: state.format,
      specialite: state.sector === 'beaute' ? state.specialty : undefined,
      scene: 4
    };
    state.scene = 3;
    if (hostPending.render && ['pending', 'rendering'].includes(renderState.renderStatus)) renderResumeNeeded = true;
    persistState();
    hideRenderRecovery();
    // Sur Android, la revue native reste l'écran de vérification des prises.
    // Sans hôte, le document officiel de revue assure le même retour browser.
    if (hasNative('openSceneReview')) {
      callNative('openSceneReview', 3);
      return true;
    }
    return navigate('previsualisation/vue.html', common);
  }

  function showRenderRecovery(kind) {
    if (!['pending', 'error'].includes(kind)) return;
    const english = state.language === 'en';
    const loading = pageName() === 'suite/index.html' && params.get('ecran') === 'chargement';
    const result = pageName() === 'resultat/index.html';
    const reviewPage = pageName() === 'previsualisation/vue.html';
    if (!loading && !result && !reviewPage) {
      hideRenderRecovery();
      return;
    }
    const container = loading ? document.querySelector('#content') :
      result ? document.querySelector('#render-placeholder') : document.body;
    if (!container) return;
    let panel = document.getElementById('vv-render-recovery');
    if (!panel) {
      panel = document.createElement('section');
      panel.id = 'vv-render-recovery';
      panel.className = 'vv-render-recovery';
      panel.setAttribute('role', 'status');
      panel.setAttribute('aria-live', 'polite');
      panel.style.cssText = 'display:grid;gap:12px;margin:18px auto;max-width:340px;padding:18px;border:2px solid #FFD9AB;border-radius:18px;background:#FFFAF3;color:#071558;text-align:left;font:16px/1.4 Arial,sans-serif;';
    }
    if (panel.parentNode !== container) container.appendChild(panel);
    panel.dataset.renderRecovery = kind;
    panel.replaceChildren();
    const title = document.createElement('strong');
    title.style.cssText = 'display:block;font-size:20px;line-height:1.25;';
    const message = document.createElement('span');
    message.style.cssText = 'display:block;color:#3F5175;';
    if (kind === 'error') {
      title.textContent = english ? 'Your editing is paused' : 'Le montage est en pause';
      message.textContent = english
        ? 'Your answers and four scenes are kept. You can retry or return to scene 4.'
        : 'Tes réponses et tes 4 scènes sont conservées. Tu peux réessayer ou revenir à la scène 4.';
    } else {
      title.textContent = english ? 'The render response is still pending' : 'La réponse du montage est encore en attente';
      message.textContent = english
        ? 'No result has been confirmed. Your creation is kept. You can check the request or return to scene 4.'
        : 'Aucun résultat n’est confirmé. Ta création est conservée. Tu peux vérifier la requête ou revenir à la scène 4.';
    }
    const actions = document.createElement('div');
    actions.style.cssText = 'display:grid;gap:10px;';
    const retry = document.createElement('button');
    retry.type = 'button';
    retry.dataset.renderRecoveryAction = 'retry';
    retry.style.cssText = 'min-height:48px;padding:10px 16px;border:0;border-radius:999px;background:#F14700;color:#FFFFFF;font:800 16px/1.3 Arial,sans-serif;cursor:pointer;';
    retry.textContent = kind === 'error'
      ? (english ? 'Retry the render' : 'Réessayer le montage')
      : (english ? 'Check the render request' : 'Vérifier la requête de montage');
    retry.addEventListener('click', () => {
      if (kind === 'error' || renderState.renderStatus === 'error') {
        const request = requestRender(true);
        if (request) hideRenderRecovery();
      } else {
        const request = resumePendingRender(true);
        if (request) {
          hideRenderRecovery();
          showStatus('render_resume_requested');
        }
      }
    });
    const review = document.createElement('button');
    review.type = 'button';
    review.dataset.renderRecoveryAction = 'review';
    review.style.cssText = 'min-height:48px;padding:10px 16px;border:2px solid #F14700;border-radius:999px;background:#FFFFFF;color:#B23A00;font:800 16px/1.3 Arial,sans-serif;cursor:pointer;';
    review.textContent = english ? 'Return to scene 4' : 'Revenir à la scène 4';
    review.addEventListener('click', returnToSceneFourFromRenderRecovery);
    actions.append(retry, review);
    panel.append(title, message, actions);
    if (loading) {
      const stage = container.querySelector('.loading-stage');
      if (stage) stage.style.display = 'none';
    }
  }

  function syncRenderRecovery() {
    if (renderState.renderStatus === 'error') {
      showRenderRecovery('error');
      return;
    }
    const panel = document.getElementById('vv-render-recovery');
    if (panel && panel.dataset.renderRecovery === 'pending' &&
        ['pending', 'rendering'].includes(renderState.renderStatus)) {
      showRenderRecovery('pending');
      return;
    }
    hideRenderRecovery();
  }

  function entitlementFrom(raw) {
    const data = parseJson(raw, null);
    if (!data) return null;
    const credits = Number(data.creditsRemaining);
    if (!['s-abonnement', 's-pays', 's-abo-choix', 's-payer', 's-active-express', 's-active-pro', 's-renouvellement', 's-result'].includes(state.screenId)) return data;
    // Aucun texte de test, de licence ou technique dans les écrans du commerçant.
    syncTestPassEnd(data);
    if (window.vitrineResultat && typeof window.vitrineResultat.setState === 'function') {
      try { window.vitrineResultat.setState({ language: state.language, credits: Number.isFinite(credits) ? credits : null }); } catch (_) {}
    }
    return data;
  }

  // TEST_ONLY, à retirer avec le serveur : le point « Fin d'abonnement » termine le
  // Pass simulé pour voir l'écran suivant du cycle. Absent sans Pass actif.
  function syncTestPassEnd(data) {
    let point = document.getElementById('vitrine-lot17-test-pass-end');
    const shown = !!data.pass && state.screenId !== 's-result' && hasNative('expireTestPass') && callNative('isCandidateTestBuild') === true;
    if (!shown) { point?.remove(); return; }
    if (!point) {
      point = document.createElement('button');
      point.id = 'vitrine-lot17-test-pass-end';
      point.type = 'button';
      point.style.cssText = 'display:block;min-height:52px;margin:0 auto 10px;padding:8px 18px;border:2px solid #F95C0F;border-radius:999px;background:#FFF3EB;color:#B23A00;font:800 16px/1.3 Arial,sans-serif;cursor:pointer;';
      point.addEventListener('click', () => callNative('expireTestPass'));
    }
    point.textContent = state.language === 'en' ? '● End of subscription (test)' : '● Fin d’abonnement (test)';
    if (!point.isConnected) (document.querySelector('main') || document.body).prepend(point);
  }

  // TEST_ONLY (lot de scènes du testeur) : plus aucun bouton visible sur les écrans
  // du commerçant (retrait demandé le 25/12 après retour sur téléphone).
  function syncTestLot() {
    document.getElementById('vitrine-test-lot')?.remove();
  }

  function onTestLot(raw) {
    const answer = parseJson(raw, {});
    if (answer.status !== 'ready') return syncTestLot(answer);
    if (!safeCreationId(answer.creationId) || !Array.isArray(answer.captures) || answer.captures.length !== 4) return syncTestLot({ status: 'error' });
    state.creationId = answer.creationId;
    captureRecords = Object.create(null);
    answer.captures.forEach(item => { captureRecords[String(item.scene)] = { ...item, validated: true }; });
    state.scene = 3;
    persistCaptureRefs();
    persistState();
    return requestRender();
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

  // Retour depuis une offre : la même vidéo et ses prises restent intactes. Seul
  // « Recommencer » du résultat (startNewCreation) abandonne la création.
  function returnToExistingResult() {
    const result = readJson(RESULT_KEY, {});
    if (safeVideoId(result.videoId) && absoluteMediaUri(result.videoUrl)) {
      return navigate('resultat/index.html');
    }
    // Pas encore de vidéo : reprendre au choix du secteur, sans écran bloquant.
    return navigate('parcours/index.html', { ecran: 'secteurs' });
  }
  let pendingRestart = false;

  // The native dispatcher already handles CameraX/review overlays before
  // calling this same controller. All visible web back actions enter here too.
  // Support client : le téléphone connaît le lien et l'ouvre ; la page ne le voit jamais.
  let supportAnswer = null;
  const answerSupport = status => {
    const answer = supportAnswer;
    supportAnswer = null;
    if (answer) answer(status);
  };
  window.vitrineSupport = {
    isOnline: () => callNative('getValidatedNetwork') === true,
    promise: lang => callNative('getSupportPromise', lang) || '',
    contact: () => new Promise(resolve => {
      if (!hasNative('requestSupportContact')) { resolve('unavailable'); return; }
      supportAnswer = resolve;
      callNative('requestSupportContact');
      window.setTimeout(() => { if (supportAnswer === resolve) answerSupport('unavailable'); }, 15000);
    })
  };

  function handleBack() {
    handlingBack = true;
    try { return handleBackRoutes(); }
    finally { handlingBack = false; }
  }

  function handleBackRoutes() {
    if (window.vitrineSupportPanel?.close()) return 'HANDLED';
    const dialog = Array.from(document.querySelectorAll('dialog[open]')).pop();
    if (dialog) {
      if (typeof dialog.close === 'function') dialog.close();
      else dialog.removeAttribute('open');
      return 'HANDLED';
    }
    // Vidéo en grand : Retour ramène à la prévisualisation.
    if (window.vitrineResultat?.closeFullscreen?.() || window.vitrineReview?.closeFullscreen?.()) return 'HANDLED';
    const current = state.screenId || screenForLocation();
    if (NO_BACK_SCREENS.has(current)) return 'HANDLED';
    // Prévisualisation finale : le retour Android ne quitte jamais cet écran et n'efface rien.
    if (current === 's-result' || pageName() === 'resultat/index.html') return 'HANDLED';
    // Sans bouton Retour à l'écran, le retour Android ne fait rien.
    if (['s-active-express', 's-active-pro', 's-echec', 's-no-network'].includes(current)) return 'HANDLED';
    // Abonnement et renouvellement : retour à la même vidéo.
    if (['s-abonnement', 's-renouvellement'].includes(current)) {
      returnToExistingResult();
      return 'HANDLED';
    }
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
      's-capture': state.scene > 0
        ? ['scenes/guide.html', { ...common, scene: state.scene }]
        : ['avant-tournage/guide-intro.html', { ...common, scene: 1 }],
      's-pays': state.offerOrigin === 'renouvellement'
        ? ['renouvellement/index.html', {}]
        : ['etapes/index.html', { ecran: 'abonnement' }],
      's-abo-choix': ['pays/index.html', {}],
      's-payer': ['pass/index.html', { country: state.country || undefined }]
    }[current];
    // Seul le premier écran (langue) ferme l'application ; ailleurs, jamais.
    if (!back) return current === 's-lang' && !/ecran=(?!langue)/.test(location.search) ? 'EXIT_APP' : 'HANDLED';
    navigate(back[0], back[1]);
    return 'HANDLED';
  }

  // Toucher un modèle n'ouvre aucune fenêtre. Un seul parcours à la fois : tant qu'il
  // contient des scènes, on y revient ; elles ne passent jamais dans un autre modèle.
  function chooseTemplate(sector, format, specialty) {
    const templateId = selectedTemplateId(format, sector, specialty);
    if (!templateId) return;
    const open = () => {
      state.sector = sector; state.format = format; state.specialty = specialty || null;
      try { sessionStorage.setItem(SELECTED_TEMPLATE_KEY, templateId); } catch (_) {}
      return navigate('index.html', { format, specialite: sector === 'beaute' ? state.specialty : undefined });
    };
    // Android ouvre le modèle, puis répond par onTemplateOpened.
    if (hasNative('openTemplate')) {
      pendingTemplate = { templateId, open };
      callNative('openTemplate', templateId);
      return true;
    }
    if (native() && !hasNative('onTemplateSelected')) {
      showStatus('onTemplateSelected unavailable');
      return;
    }
    if (Object.keys(captureRecords).length) {
      keepCurrentJourney();
      return hasStoredResult() ? navigate('resultat/index.html') : continueScenes();
    }
    let known = '';
    try { known = sessionStorage.getItem(SELECTED_TEMPLATE_KEY) || ''; } catch (_) {}
    if (known !== templateId) {
      openCreation({ answers: state.answers });
      callNative('onTemplateSelected', templateId);
    }
    return open();
  }
  let pendingTemplate = null;

  // Le parcours en cours continue : on reprend aussi son secteur et son modèle, pas celui touché.
  function keepCurrentJourney() {
    pendingTemplate = null;
    try { Object.assign(state, selectionFromTemplate(sessionStorage.getItem(SELECTED_TEMPLATE_KEY))); } catch (_) {}
  }

  function onTemplateOpened(raw) {
    const opened = protocolObject(raw);
    const pending = pendingTemplate;
    if (!pending || !opened || Number(opened.protocolVersion) !== HOST_PROTOCOL_VERSION ||
        opened.templateId !== pending.templateId || !safeCreationId(opened.creationId)) return false;
    pendingTemplate = null;
    openCreation({ creationId: opened.creationId, answers: parseJson(opened.responses, {}), scene: opened.sceneIndex, captures: opened.captures });
    pending.open();
    return true;
  }

  function dispatchRoute(event) {
    const detail = event.detail || {};
    const action = detail.action;
    if (event.cancelable) event.preventDefault();
    // Tous les boutons Retour visibles passent par le même gestionnaire qu'Android.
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
      if (detail.screen === 'abonnement' && action === 'next') {
        state.offerOrigin = 'abonnement';
        persistState();
        return navigate('pays/index.html');
      }
      if (action === 'plans') return navigate('etapes/index.html', { ecran: 'abonnement' });
      if (action === 'restart') return returnToFinalPreview();
      if (action === 'continue' || action === 'retry') return continueToExistingResult();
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
        return chooseTemplate('beaute', detail.choice || state.format, detail.specialty || state.specialty);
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
      if (action === 'select' && detail.format) {
        return chooseTemplate(sector, detail.format, null);
      }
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
      // Paiement non confirmé : « Continuer gratuitement » garde la vidéo en cours.
      if (action === 'restart') return detail.screen === 'echec' ? returnToExistingResult() : returnToFinalPreview();
      // Réessayer après un achat non confirmé ouvre directement les offres.
      if (action === 'retry') return navigate('pass/index.html', { country: state.country || undefined });
      if (action === 'next' && detail.screen === 'questions') {
        const submittedAnswers = detail.answers && typeof detail.answers === 'object' ? detail.answers : collectRawAnswers();
        const validation = validateNativeFormAnswers(submittedAnswers);
        if (!validation.ok) {
          // Ramener au champ manquant, sans changer d'écran.
          document.getElementById(validation.missing[0])?.focus();
          showStatus(`required_fields:${validation.missing.join(',')}`);
          return false;
        }
        state.answers = submittedAnswers;
        state.__lastAnswers = '';
        persistQuestions();
        return continueScenes();
      }
      return;
    }

    if (event.type === 'vitrine:avant-tournage-action') {
      state.language = langOf(detail.language || state.language);
      const screen = detail.screen;
      if (screen === 'guide-intro') {
          if (action === 'next') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
      } else if (screen === 'parle-fort') {
          if (action === 'start') {
          if (openMissingAnswers()) return;
          return requestCapture(state.scene + 1);
        }
      }
      return;
    }

    if (event.type === 'vitrine:renouvellement-action') {
      if (action === 'next') {
        state.offerOrigin = 'renouvellement';
        persistState();
        return navigate('pays/index.html');
      }
      if (action === 'restart') return returnToFinalPreview();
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
      if (action === 'decline') return navigate('suite/index.html', { ecran: 'echec', format: state.format });
      if (action === 'restart') return returnToFinalPreview();
      // La maquette confirme dans sa propre fenêtre ; l'ancienne page du produit
      // passe encore par la surface « payer ». Même contrat pour les deux.
      if (action === 'choose' && detail.pass && detail.screen == null) return requestPayment(detail.pass);
      if (action === 'choose' && detail.pass) {
        // The first tap selects the existing pass surface; payment is a separate
        // correlated step and remains test-only in the native host.
        return navigate('pass/index.html', { country: state.country || undefined, ecran: 'payer', pass: detail.pass });
      }
      if (action === 'pay' && detail.pass) return requestPayment(detail.pass);
      return;
    }

    if (event.type === 'vitrine:scene-action') {
      state.format = detail.format || state.format;
      state.specialty = detail.specialty || state.specialty;
      state.language = langOf(detail.language || state.language);
      const sceneOneBased = Number(detail.scene) || (state.scene + 1);
      state.scene = Math.max(0, Math.min(3, sceneOneBased - 1));
      if (action === 'start-filming') {
        persistUiCheckpoint();
        return navigate('avant-tournage/parle-fort.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
      }
      // Bouton Retour visible de la scène : même gestionnaire que le Retour Android.
      if (action === 'back') return handleBack();
      return;
    }

    if (event.type === 'vitrine:review-action') {
      state.format = detail.format || state.format;
      state.specialty = detail.specialty || state.specialty;
      state.scene = Math.max(0, Math.min(3, (Number(detail.scene) || 1) - 1));
      if (action === 'quit') {
        // Android supprime les prises, puis rappelle exitToTemplates.
        if (hasNative('quitTemplateFromUi')) { callNative('quitTemplateFromUi'); return true; }
        return exitToTemplates();
      }
      // « Refaire » : seul retour permis, pour cette scène uniquement.
      if (action === 'retake') invalidateCapture(state.scene + 1);
      else if (['next-scene', 'editing'].includes(action) && captureRecords[String(state.scene + 1)]) { captureRecords[String(state.scene + 1)].validated = true; persistCaptureRefs(); }
      if (action === 'retake') return requestCapture(state.scene + 1);
      if (action === 'next-scene') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 2 });
      if (action === 'editing') return requestRender();
      return;
    }

    if (event.type === 'vitrine:result-action') {
      if (action === 'share') return requestOutputAction('share', detail.videoId);
      if (action === 'save') return requestOutputAction('save', detail.videoId);
      if (action === 'restart') {
        return startNewCreation();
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
    put('q-produit', 'produit', 'offre', 'prestation');
    put('q-prix', 'prix', 'habituel');
    put('q-accroche', 'accroche', 'demonstration', 'contenu');
    put('q-promo', 'promo');
    put('q-fin', 'fin');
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
    const next = { language: state.language };
    if (result.videoUrl && safeVideoId(result.videoId)) {
      next.renderStatus = 'ready';
      next.creationId = result.creationId || state.creationId;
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
        // Chaque page est un nouveau document : les réponses gardées reviennent de l'état commun.
        applyAnswerMap({ ...state.answers, ...restoredCanonicalResponses });
        restoredUi.__applying = false;
        syncLoadingSurface();
        syncRenderRecovery();
      }, 0);
    }
    if (pageName() === 'resultat/index.html') window.setTimeout(() => {
      applyResultState();
      if (renderState.renderStatus === 'error' || renderState.renderStatus === 'rendering') {
        try { window.vitrineResultat?.setRenderResult(renderState); } catch (_) {}
      }
      syncRenderRecovery();
    }, 0);
    scheduleTestBadge();
    syncTestLot();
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
      case 's-echec': return ['suite/index.html', { ecran: 'echec', format }];
      case 's-renouvellement': return ['renouvellement/index.html', {}];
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
      case 's-loading': return ['suite/index.html', { ecran: 'chargement', format }];
      case 's-review': return ['previsualisation/vue.html', { format, ...beautyParams, scene: state.scene + 1 }];
      case 's-pays': return ['pays/index.html', {}];
      case 's-abo-choix': return ['pass/index.html', { country: state.country || undefined }];
      case 's-payer': return ['pass/index.html', { country: state.country || undefined, ecran: 'payer' }];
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
    if (saved.creationId != null && !safeCreationId(saved.creationId)) throw Error('Identifiant de création natif invalide');
    const candidateUi = parseJson(saved.uiStateJson, {});
    const fromUi = candidateUi && typeof candidateUi === 'object' ? candidateUi : {};
    if (fromUi.creationId != null && !safeCreationId(fromUi.creationId)) throw Error('Identifiant de création UI invalide');
    const fromTemplate = selectionFromTemplate(saved.templateId || fromUi.templateId);
    const candidateScreen = String(saved.screenId || fromUi.screenId || 's-lang');
    const candidateScene = Math.max(0, Math.min(3, Number(fromUi.sceneIndex ?? saved.sceneIndex ?? state.scene) || 0));
    const candidateCaptures = Object.create(null);
    const nativeCaptures = Array.isArray(saved.validatedCaptures) ? saved.validatedCaptures : [];
    let lastCaptureScene = 0;
    for (const item of nativeCaptures) {
      const scene = Number(item && item.scene);
      const captureCreationId = item.creationId || saved.creationId || state.creationId || null;
      if (scene <= lastCaptureScene || !Number.isInteger(scene) || scene < 1 || scene > 4 ||
          (captureCreationId != null && !safeCreationId(captureCreationId)) ||
          (saved.creationId && captureCreationId !== saved.creationId) ||
          !safeVideoId(item.videoId) || !absoluteMediaUri(item.videoUri)) {
        throw Error('État natif de prise invalide ou hors ordre');
      }
      lastCaptureScene = scene;
      if (item.posterUri != null && !absoluteMediaUri(item.posterUri)) throw Error('URI poster native invalide');
      if (candidateCaptures[String(scene)]) throw Error('Scène native dupliquée');
      candidateCaptures[String(scene)] = {
        requestId: safeRequestId(item.requestId) ? item.requestId : `restored-capture-${scene}`,
        creationId: captureCreationId,
        scene,
        videoId: item.videoId,
        videoUri: item.videoUri,
        posterUri: item.posterUri || null,
        validated: item.validated !== false
      };
    }
    // Validate the complete snapshot before changing the live controller state.
    const wantsLatestResult = saved.restoreLatestResult === true;
    if (wantsLatestResult && (!saved.videoUrl || !safeVideoId(saved.videoId) || saved.renderStatus !== 'ready')) {
      throw Error('Résultat natif incomplet');
    }
    const candidateResult = wantsLatestResult
      ? { creationId: saved.creationId || fromUi.creationId || state.creationId || null, videoUrl: saved.videoUrl, videoId: saved.videoId, credits: saved.credits, posterUri: saved.posterUri }
      : null;
    if (candidateResult && candidateResult.creationId != null && !safeCreationId(candidateResult.creationId)) {
      throw Error('Identifiant de création du résultat invalide');
    }
    if (candidateResult && !absoluteMediaUri(candidateResult.videoUrl)) throw Error('URI du résultat natif invalide');
    if (candidateResult && candidateResult.posterUri != null && !absoluteMediaUri(candidateResult.posterUri)) {
      throw Error('URI poster du résultat natif invalide');
    }
    if (!candidateScreen.match(/^s-[a-z0-9-]{1,56}$/) || !RESTORABLE_SCREENS.has(candidateScreen)) {
      throw Error('Écran natif invalide');
    }

    restoredUi = fromUi;
    Object.assign(state, {
      language: langOf(fromUi.language || fromUi.lang || saved.language || state.language),
      sector: fromUi.sector || saved.sector || fromTemplate.sector || state.sector,
      specialty: fromUi.specialty || saved.specialty || fromTemplate.specialty || state.specialty,
      format: fromUi.format || saved.format || fromTemplate.format || state.format,
      country: fromUi.country || saved.country || state.country,
      offerOrigin: fromUi.offerOrigin === 'renouvellement' ? 'renouvellement' : state.offerOrigin,
      scene: candidateScene,
      creationId: saved.creationId || fromUi.creationId || state.creationId || null
    });
    if (saved.responses && typeof saved.responses === 'object') restoredCanonicalResponses = state.answers = saved.responses;
    captureRecords = candidateCaptures;
    persistCaptureRefs();
    // Reprise après fermeture : le modèle en cours reste reconnu comme le même.
    if (saved.templateId && (saved.templateId === selectedTemplateId() || /^BEAUTE-(?:T1-ADAPTE|T2)$/i.test(String(saved.templateId)))) {
      try { sessionStorage.setItem(SELECTED_TEMPLATE_KEY, selectedTemplateId()); } catch (_) {}
    }
    nativeProtocolRestored = true;
    if (candidateResult) {
      const restoredRequestId = safeRequestId(renderState.requestId) ? renderState.requestId : null;
      hostPending.render = null;
      renderResumeNeeded = false;
      renderRequestCache = null;
      clearPendingRender();
      clearRenderWatchdog();
      hideRenderRecovery();
      renderState = {
        requestId: restoredRequestId,
        creationId: candidateResult.creationId || state.creationId,
        renderStatus: 'ready',
        progress: 100,
        videoId: candidateResult.videoId,
        videoUri: candidateResult.videoUrl,
        posterUri: candidateResult.posterUri || null,
        duration: null,
        aspectRatio: null,
        errorMessage: null
      };
      const result = readJson(RESULT_KEY, {});
      Object.assign(result, candidateResult);
      writeJson(RESULT_KEY, result);
    }
    const savedScreen = candidateScreen;
    const target = routeForScreen(savedScreen, saved);
    const targetUrl = route(target[0], target[1]);
    try { sessionStorage.setItem(NATIVE_RESTORE_MARKER, '1'); } catch (_) {}
    persistState();
    const opensAnotherPage = location.href !== targetUrl;
    if (opensAnotherPage) location.replace(targetUrl);
    else {
      notifyScreen(savedScreen);
      applyRestoredPageState();
    }
    // État complet : une seconde fermeture juste après la reprise ne perd rien non plus.
    return JSON.stringify({ ...currentUiCheckpoint(), screenId: savedScreen, inputs: fromUi.inputs || {}, opensAnotherPage });
  }

  function showFinalResult(raw) {
    const data = parseJson(raw, {});
    const videoUrl = data.videoUri || data.videoUrl || data.url || '';
    const creationId = data.creationId || state.creationId || null;
    const duration = data.duration == null ? null : Number(data.duration);
    if ((creationId != null && !safeCreationId(creationId)) || !safeVideoId(data.videoId) || !absoluteMediaUri(videoUrl) ||
        (data.posterUri != null && !absoluteMediaUri(data.posterUri)) ||
        (duration != null && (!Number.isFinite(duration) || duration < 0))) {
      showStatus(state.language === 'en' ? 'The verified video is not available.' : 'La vidéo vérifiée n’est pas disponible.');
      return false;
    }
    // Un modèle touché alors que la vidéo attend encore : Android rouvre l'aperçu final.
    if (pendingTemplate) { keepCurrentJourney(); state.creationId = creationId; }
    if (creationId != null && !adoptCreationId(creationId)) return false;
    clearRenderWatchdog();
    hideRenderRecovery();
    renderRequestCache = null;
    renderResumeNeeded = false;
    const storedResult = readJson(RESULT_KEY, {});
    const sameStoredVideo = storedResult.videoId === data.videoId && storedResult.videoUrl === videoUrl;
    const resolvedRequestId = safeRequestId(data.requestId)
      ? data.requestId
      : (sameStoredVideo && safeRequestId(storedResult.requestId) ? storedResult.requestId : undefined);
    const result = {
      requestId: resolvedRequestId,
      creationId,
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
      creationId,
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
      creationId: state.creationId,
      screenId: state.screenId || screenForLocation(),
      currentScene: state.scene + 1,
      language: state.language,
      sector: state.sector,
      specialty: state.specialty,
      format: state.format,
      answers: { ...(state.answers || {}) },
      instruction: currentInstruction(),
      captures,
      validatedScenes: captures.filter(item => item.videoId).map(item => item.scene),
      renderStatus: renderState.renderStatus,
      render: { ...renderState },
      player: playerState()
    };
  }

  function onOutputResult(raw) {
    const result = parseJson(raw, {});
    // La réponse peut parler de la vidéo terminée alors qu'un autre brouillon est ouvert.
    const finished = result.creationId != null && readJson(RESULT_KEY, {}).creationId === result.creationId;
    if ((result.creationId != null && (!safeCreationId(result.creationId) ||
        (!finished && state.creationId && state.creationId !== result.creationId))) ||
        (result.videoId != null && renderState.videoId && result.videoId !== renderState.videoId) ||
        (result.operationId != null && !safeId(result.operationId))) return false;
    if (!finished && !adoptCreationId(result.creationId)) return false;
    entitlementFrom(result.entitlement || {});
    const english = state.language === 'en';
    if (result.status === 'paid_pass_expired') return navigate('renouvellement/index.html');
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
    invalidateCapture,
    evaluateFormVisibility: answers => evaluateNativeFormVisibility(answers),
    getFormVisibilityAudit: () => lastFormVisibilityAudit ? { ...lastFormVisibilityAudit } : null,
    getState: parcoursState
  };

  window.VitrineNativeCallback = {
    restoreResponses,
    restoreSessionUi,
    getUiCheckpointJson: () => JSON.stringify(currentUiCheckpoint()),
    markNativeRestoreComplete: () => {
      nativeRestoreComplete = true;
      window.__vitrineNativeRestoreComplete = true;
      schedulePersistCheckpoint();
      if (renderResumeNeeded) resumePendingRender();
      syncRenderRecovery();
      scheduleRenderWatchdog();
    },
    applySystemInsets: (top, right, bottom, left, keyboard) => {
      const insets = { top: Number(top) || 0, right: Number(right) || 0, bottom: Number(bottom) || 0, left: Number(left) || 0, keyboard: Number(keyboard) || 0 };
      window.__vitrineAndroidInsets = insets;
      writeJson(INSETS_KEY, insets);
      showSystemInsets(insets);
    },
    onGuideAudioState: () => {},
    onEntitlementChanged: raw => entitlementFrom(raw),
    onOutputResult,
    onSupportResult: status => answerSupport(status),
    onTestLot,
    showCaptureUnavailable: () => showStatus(state.language === 'en' ? 'Camera unavailable. Your session was kept.' : 'Caméra indisponible. Ta session est conservée.'),
    showFinalResult,
    onTemplateOpened,
    // Retour depuis la caméra de la scène 1 : la prise est supprimée, on sort des scènes.
    exitSceneJourney: () => {
      hostPending.capture = null;
      state.scene = 0;
      invalidateCapture(1);
      navigate('avant-tournage/guide-intro.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: 1 });
    },
    exitToTemplates,
    goToSceneGuide: sceneIndex => {
      if (pendingTemplate) keepCurrentJourney();
      state.scene = Math.max(0, Math.min(3, Number(sceneIndex) || 0));
      // Android n'ouvre la scène suivante qu'après la validation de la précédente.
      for (let scene = 1; scene <= state.scene; scene += 1) if (captureRecords[scene]) captureRecords[scene].validated = true;
      persistCaptureRefs();
      navigate('scenes/guide.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: state.scene + 1 });
    },
    setBeautyCaptureComplete: () => navigate('resultat/index.html'),
    resetSessionToBlank: screen => {
      const restarting = pendingRestart;
      pendingRestart = false;
      if (restarting) return exitToTemplates(false);
      resetCreationState();
      navigate(screen === 's-result' ? 'resultat/index.html' : 'etapes/index.html', { ecran: screen === 's-result' ? undefined : 'accueil' });
    },
    // Bouton Retour de la maquette et retour Android : un seul gestionnaire.
    handleAndroidBack: () => handleBack()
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
  document.addEventListener('vitrine:renouvellement-action', dispatchRoute, true);
  document.addEventListener('vitrine:result-action', dispatchRoute, true);
  for (const type of ['vitrine:result-fullscreen', 'vitrine:review-fullscreen']) document.addEventListener(type, event => {
    if (hasNative('setVideoFullscreen')) callNative('setVideoFullscreen', !!event.detail?.open);
  });
  window.addEventListener('vitrine:scene-action', dispatchRoute, true);
  window.addEventListener('vitrine:review-action', dispatchRoute, true);

  document.addEventListener('input', event => {
    if (event.target && event.target.closest && event.target.closest('#form, #s-questions')) {
      event.target.setCustomValidity?.('');
      evaluateNativeFormVisibility();
      window.setTimeout(persistQuestions, 100);
    }
  }, true);
  document.addEventListener('change', event => {
    if (event.target && event.target.closest && event.target.closest('#form, #s-questions')) {
      evaluateNativeFormVisibility();
      persistQuestions();
    }
  }, true);

  // Fluidité (25/12, §18) : décodage des images hors thread principal, chargement
  // paresseux seulement sous le premier écran (l'image du haut reste immédiate et
  // prioritaire), et classe .vv-scrolling pendant le geste de défilement — retirée
  // 140 ms après le dernier événement, écoute passive pour ne jamais retarder le scroll.
  try {
    document.querySelectorAll('img').forEach(img => {
      if (!img.hasAttribute('decoding')) img.decoding = 'async';
      const hero = img.classList.contains('vv-photo') || img.classList.contains('ecoute-photo');
      if (hero) {
        img.loading = 'eager';
        if ('fetchPriority' in img) img.fetchPriority = 'high';
        return;
      }
      if (!img.hasAttribute('loading') && img.getBoundingClientRect().top > window.innerHeight * 1.5) {
        img.loading = 'lazy';
      }
    });
  } catch (_) {}
  let vvScrollTimer = null;
  window.addEventListener('scroll', () => {
    const rootEl = document.documentElement;
    if (!rootEl.classList.contains('vv-scrolling')) rootEl.classList.add('vv-scrolling');
    if (vvScrollTimer) clearTimeout(vvScrollTimer);
    vvScrollTimer = setTimeout(() => rootEl.classList.remove('vv-scrolling'), 140);
  }, { passive: true });

  updateStateFromLocation();
  state.screenId = screenForLocation();
  notifyScreen(state.screenId);
  applyRestoredPageState();
  syncRenderRecovery();
  scheduleRenderWatchdog();
  callNative('onWebReady');
})();
