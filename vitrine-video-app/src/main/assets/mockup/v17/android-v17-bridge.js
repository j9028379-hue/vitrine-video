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
  const PENDING_CAPTURE_KEY = 'vitrine-lot17-pending-capture';
  const CAPTURE_STATE_KEY = 'vitrine-lot17-capture-state';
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
    's-guide-intro', 's-film-intro', 's-capture', 's-loading', 's-result'
  ]);
  const hostPending = { capture: null, render: null, payment: null, actions: Object.create(null) };
  const hostTerminalResponses = new Map();
  const hostOperationRecords = new Map();
  // A successful receiveCapture callback only means that CameraX finalized a file.
  // It is deliberately kept apart from captureRecords until the native review has
  // accepted that exact scene. The native session remains the authority for that
  // promotion.
  let captureRecords = Object.create(null);
  let provisionalCaptureRecords = Object.create(null);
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
  const nativeBoolean = (name, ...args) => {
    if (!hasNative(name)) return null;
    try { return native()[name](...args) === true; } catch (_) { return null; }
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

  function persistPendingCapture() {
    if (!hostPending.capture || !safeRequestId(hostPending.capture.requestId)) return;
    writeJson(PENDING_CAPTURE_KEY, {
      requestId: hostPending.capture.requestId,
      creationId: state.creationId,
      scene: hostPending.capture.scene
    });
  }

  function clearPendingCapture() {
    hostPending.capture = null;
    try { sessionStorage.removeItem(PENDING_CAPTURE_KEY); } catch (_) {}
  }

  function persistCaptureState() {
    const accepted = Object.values(captureRecords).map(item => ({ ...item, status: 'accepted' }));
    const provisional = Object.values(provisionalCaptureRecords).map(item => ({ ...item, status: 'provisional' }));
    if (!safeCreationId(state.creationId) || (!accepted.length && !provisional.length)) {
      try { sessionStorage.removeItem(CAPTURE_STATE_KEY); } catch (_) {}
      return;
    }
    writeJson(CAPTURE_STATE_KEY, {
      creationId: state.creationId,
      accepted,
      provisional
    });
  }

  function captureRecordFromStorage(item, status, expectedCreationId) {
    const scene = Number(item && item.scene);
    const recordStatus = status;
    if (!item || !Number.isInteger(scene) || scene < 1 || scene > 4 ||
        !safeRequestId(item.requestId) || !safeCreationId(item.creationId) ||
        (expectedCreationId && item.creationId !== expectedCreationId) ||
        !safeVideoId(item.videoId) || !absoluteMediaUri(item.videoUri) ||
        (item.posterUri != null && !absoluteMediaUri(item.posterUri))) return null;
    return {
      requestId: item.requestId,
      creationId: item.creationId,
      scene,
      videoId: item.videoId,
      videoUri: item.videoUri,
      posterUri: item.posterUri || null,
      status: recordStatus
    };
  }

  function restoreStoredCaptureState() {
    const saved = readJson(CAPTURE_STATE_KEY, {});
    if (!safeCreationId(saved.creationId) ||
        (state.creationId && state.creationId !== saved.creationId)) return false;
    const accepted = Array.isArray(saved.accepted) ? saved.accepted : [];
    const provisional = Array.isArray(saved.provisional) ? saved.provisional : [];
    const nextAccepted = Object.create(null);
    const nextProvisional = Object.create(null);
    for (const item of accepted) {
      const record = captureRecordFromStorage(item, 'accepted', saved.creationId);
      if (!record || nextAccepted[String(record.scene)] || nextProvisional[String(record.scene)]) return false;
      nextAccepted[String(record.scene)] = record;
    }
    for (const item of provisional) {
      const record = captureRecordFromStorage(item, 'provisional', saved.creationId);
      // An accepted older take and a newer provisional re-take may coexist
      // until native review accepts or discards the newer attempt.
      if (!record || nextProvisional[String(record.scene)]) return false;
      nextProvisional[String(record.scene)] = record;
    }
    state.creationId = state.creationId || saved.creationId;
    captureRecords = nextAccepted;
    provisionalCaptureRecords = nextProvisional;
    return true;
  }

  function requestCapture(scene = state.scene + 1) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    if (hostPending.capture) {
      if (hostPending.capture.scene === sceneNumber) return hostPending.capture.requestId;
      showStatus(state.language === 'en' ? 'Finish the current scene first.' : 'Termine la scène en cours avant de continuer.');
      return null;
    }
    if (provisionalCaptureRecords[String(sceneNumber)]) {
      showStatus(state.language === 'en' ? 'Review this take before filming it again.' : 'Vérifie cette prise avant de la refaire.');
      return null;
    }
    if (sceneNumber > 1 && !captureRecords[String(sceneNumber - 1)] &&
        nativeBoolean('hasValidatedScene', sceneNumber - 2) !== true) {
      showStatus(state.language === 'en' ? 'Accept the previous scene first.' : 'Accepte d’abord la scène précédente.');
      return null;
    }
    state.scene = sceneNumber - 1;
    const payload = scenePayload(sceneNumber);
    hostPending.capture = { requestId: payload.requestId, scene: sceneNumber };
    persistPendingCapture();
    return emitHostRequest('camera.open', payload);
  }

  function requestCaptureRetry(scene = state.scene + 1) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    // This callback is issued by the native camera after a cancelled attempt;
    // it cannot promote or invalidate a completed take.
    if (provisionalCaptureRecords[String(sceneNumber)]) return null;
    return requestCapture(sceneNumber);
  }

  function invalidateCapture(scene) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    delete captureRecords[String(sceneNumber)];
    delete provisionalCaptureRecords[String(sceneNumber)];
    persistCaptureState();
    persistUiCheckpoint();
    return true;
  }

  // Native review acceptance is intentionally queried, never inferred from
  // receiveCapture. MainActivity has already run SessionLifecycleManager.acceptScene
  // when these methods return true.
  function promoteNativeAcceptedCapture(scene) {
    const key = String(scene);
    if (!hasNative('hasValidatedScene') || !provisionalCaptureRecords[key] ||
        nativeBoolean('hasValidatedScene', scene - 1) !== true) return false;
    captureRecords[key] = { ...provisionalCaptureRecords[key], status: 'accepted' };
    delete provisionalCaptureRecords[key];
    return true;
  }

  function promoteNativeAcceptedCaptures() {
    if (!hasNative('hasValidatedScene')) return false;
    let changed = false;
    Object.keys(provisionalCaptureRecords).forEach(key => {
      if (promoteNativeAcceptedCapture(Number(key))) changed = true;
    });
    if (changed) {
      persistCaptureState();
      persistUiCheckpoint();
    }
    return changed;
  }

  function reconcileNativeGuideReturn(sceneIndex) {
    if (!hasNative('hasValidatedScene')) return false;
    const targetIndex = Math.max(0, Math.min(3, Number(sceneIndex) || 0));
    // On acceptance MainActivity advances to the next guide, whose zero-based
    // index equals the one-based scene just accepted. This exact relation avoids
    // mistaking an older accepted take for the new provisional take when a later
    // scene is being re-recorded.
    let changed = targetIndex > 0 && promoteNativeAcceptedCapture(targetIndex);
    // Native review Back is different from native acceptance: the pending take
    // is discarded so a new camera.open for the same scene is not blocked by a
    // stale provisional URI. An already accepted take remains untouched.
    const returnedScene = targetIndex + 1;
    if (provisionalCaptureRecords[String(returnedScene)]) {
      delete provisionalCaptureRecords[String(returnedScene)];
      changed = true;
    }
    if (changed) {
      persistCaptureState();
      persistUiCheckpoint();
    }
    return changed;
  }

  function renderPayload() {
    const scenes = [];
    for (let scene = 1; scene <= 4; scene += 1) {
      const record = captureRecords[String(scene)];
      if (!record || record.status !== 'accepted' || !safeVideoId(record.videoId)) return null;
      scenes.push({ scene, videoId: record.videoId });
    }
    return scenes;
  }

  function requestRender() {
    if (hostPending.render) return hostPending.render.requestId;
    // MainActivity invokes this boundary only after its last native review
    // acceptance. The native all-scenes query is still required before the
    // WebView can emit render.prepare.
    promoteNativeAcceptedCaptures();
    if (nativeBoolean('isAllScenesValidated') !== true) {
      showStatus(state.language === 'en'
        ? 'All four scenes must be accepted before editing.'
        : 'Les quatre scènes doivent être acceptées avant le montage.');
      return null;
    }
    const scenes = renderPayload();
    if (!scenes) {
      showStatus(state.language === 'en' ? 'The four accepted scenes are not ready.' : 'Les quatre scènes acceptées ne sont pas prêtes.');
      return null;
    }
    const requestId = nextRequestId('render');
    hostPending.render = { requestId };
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
    const request = emitHostRequest('render.prepare', {
      requestId,
      creationId: state.creationId,
      format: state.format,
      sector: state.sector,
      specialty: state.specialty,
      scenes,
      language: state.language
    });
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

  function requestRenderRetry() {
    if (hostPending.render) return hostPending.render.requestId;
    if (renderState.renderStatus !== 'error') return requestRender();
    return requestRender();
  }

  function requestOutputAction(action, videoId) {
    if (!['share', 'save'].includes(action) || !safeVideoId(videoId) ||
        renderState.renderStatus !== 'ready' || renderState.videoId !== videoId ||
        !absoluteMediaUri(renderState.videoUri)) return null;
    const actionName = action === 'share' ? 'share.whatsapp' : 'export.save';
    const existing = hostPending.actions[actionName];
    if (existing) return existing.requestId;
    const requestId = nextRequestId(action === 'share' ? 'share' : 'save');
    hostPending.actions[actionName] = { requestId, videoId, action, operationId: null };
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

  function rememberHostOperation(operationId, record) {
    if (!safeId(operationId)) return;
    hostOperationRecords.set(operationId, record);
    while (hostOperationRecords.size > 96) {
      const first = hostOperationRecords.keys().next().value;
      hostOperationRecords.delete(first);
    }
  }

  function receiveCapture(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !Number.isInteger(Number(input.scene)) ||
        Number(input.scene) < 1 || Number(input.scene) > 4 || !['success', 'error', 'cancelled'].includes(input.status) ||
        !safeCreationId(input.creationId) || !creationMatches(input.creationId)) return false;
    const scene = Number(input.scene);
    const pending = hostPending.capture;
    if (!pending || pending.requestId !== input.requestId || pending.scene !== scene) {
      return completedResponse(input.requestId, 'capture', input);
    }
    if (input.status === 'success' && (!safeCreationId(input.creationId) ||
        !safeVideoId(input.videoId) || !absoluteMediaUri(input.videoUri) ||
        (input.posterUri != null && !absoluteMediaUri(input.posterUri)))) return false;
    if (input.duration != null && (!Number.isFinite(Number(input.duration)) || Number(input.duration) < 0)) return false;
    if (input.status === 'success' && provisionalCaptureRecords[String(scene)]) return false;
    clearPendingCapture();
    if (input.status === 'success') {
      if (!adoptCreationId(input.creationId)) return false;
      // CameraX completion is provisional. Only the native review acceptance
      // callback can move this record into captureRecords.
      provisionalCaptureRecords[String(scene)] = {
        requestId: input.requestId,
        creationId: input.creationId,
        scene,
        videoId: input.videoId,
        videoUri: input.videoUri,
        posterUri: input.posterUri || null,
        status: 'provisional'
      };
      state.scene = scene - 1;
    }
    rememberTerminal(input.requestId, 'capture', input);
    persistCaptureState();
    persistUiCheckpoint();
    return true;
  }

  function renderResponseIsDuplicate(input) {
    return renderState.requestId === input.requestId && renderState.renderStatus === 'ready' &&
      input.renderStatus === 'ready' && input.videoId === renderState.videoId && input.videoUri === renderState.videoUri;
  }

  function genericRenderErrorMessage() {
    return state.language === 'en'
      ? 'The video could not be created. Your scenes are kept; try again.'
      : 'La vidéo n’a pas pu être créée. Tes scènes sont conservées ; réessaie.';
  }

  function receiveRender(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !['pending', 'rendering', 'ready', 'error'].includes(input.renderStatus) ||
        !safeCreationId(input.creationId) || !creationMatches(input.creationId)) return false;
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
    if (!adoptCreationId(input.creationId)) return false;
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
      // Native diagnostics stay in Logcat. The official result page receives
      // only a stable merchant-facing message, never an exception or file path.
      errorMessage: input.renderStatus === 'error' ? genericRenderErrorMessage() : null
    };
    if (input.renderStatus === 'ready' || input.renderStatus === 'error') {
      hostPending.render = null;
      rememberTerminal(input.requestId, 'render', input);
      if (input.renderStatus === 'ready') clearPendingRender();
      else persistPendingRender();
    } else {
      persistPendingRender();
    }
    syncLoadingSurface();
    if (input.renderStatus === 'ready') {
      showFinalResult({
        requestId: input.requestId,
        creationId: input.creationId || state.creationId,
        videoId: input.videoId,
        videoUrl: input.videoUri,
        posterUri: input.posterUri,
        duration: input.duration,
        aspectRatio: input.aspectRatio
      });
    } else if (input.renderStatus === 'error' && pageName() === 'suite/index.html') {
      navigate('resultat/index.html');
    } else if (pageName() === 'resultat/index.html' && window.vitrineResultat && typeof window.vitrineResultat.setRenderResult === 'function') {
      try { window.vitrineResultat.setRenderResult(renderState); } catch (_) {}
    }
    return true;
  }

  function receiveAction(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) || !safeVideoId(input.videoId) ||
        (input.operationId != null && !safeId(input.operationId)) ||
        !['pending', 'success', 'error'].includes(input.status) ||
        !safeCreationId(input.creationId) || !creationMatches(input.creationId)) return false;
    const actionName = input.action === 'save' ? 'export.save' : input.action === 'share' ? 'share.whatsapp' : null;
    if (!actionName) return false;
    if (!adoptCreationId(input.creationId)) return false;
    const pending = hostPending.actions[actionName];
    if (!pending || pending.requestId !== input.requestId || pending.videoId !== input.videoId) {
      return completedResponse(input.requestId, 'action', input);
    }
    if (input.status === 'pending' && !safeId(input.operationId)) return false;
    if (pending.operationId && pending.operationId !== input.operationId) return false;
    if (input.status === 'pending') {
      if (input.operationId != null) {
        pending.operationId = input.operationId;
        rememberHostOperation(input.operationId, {
          requestId: input.requestId,
          action: actionName,
          creationId: input.creationId || state.creationId,
          videoId: input.videoId
        });
      }
      if (window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
        try { window.vitrineResultat.setActionState({ action: pending.action, creationId: input.creationId || state.creationId, videoId: input.videoId, status: 'pending' }); } catch (_) {}
      }
      return true;
    }
    if (input.operationId != null) {
      rememberHostOperation(input.operationId, {
        requestId: input.requestId,
        action: actionName,
        creationId: input.creationId || state.creationId,
        videoId: input.videoId
      });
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
        !safeCreationId(input.creationId) || !creationMatches(input.creationId)) return false;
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
    if (pageName() === 'pass/index.html') return navigate('suite/index.html', { ecran: 'echec', format: state.format });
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
    if (!renderState.requestId || !safeRequestId(renderState.requestId) || !safeCreationId(renderState.creationId || state.creationId)) return;
    writeJson(PENDING_RENDER_KEY, {
      requestId: renderState.requestId,
      creationId: renderState.creationId || state.creationId,
      renderStatus: renderState.renderStatus,
      progress: renderState.progress,
      errorMessage: renderState.errorMessage || null
    });
  }

  function clearPendingRender() {
    try { sessionStorage.removeItem(PENDING_RENDER_KEY); } catch (_) {}
  }

  function syncLoadingSurface() {
    if (pageName() !== 'suite/index.html' || !window.vitrineLoading || typeof window.vitrineLoading.setProgress !== 'function') return;
    try {
      if (renderState.renderStatus === 'rendering' && Number.isFinite(renderState.progress)) {
        window.vitrineLoading.setProgress(renderState.progress);
      } else if (renderState.renderStatus === 'pending') {
        window.vitrineLoading.setProgress(null);
      } else {
        window.vitrineLoading.setProgress(null);
      }
    } catch (_) {}
  }

  function resumePendingRenderIfNeeded() {
    if (!hostPending.render || renderState.renderStatus === 'error' ||
        !hasNative('handleHostRequest') || nativeBoolean('isAllScenesValidated') !== true) return false;
    const scenes = renderPayload();
    if (!scenes || !safeCreationId(state.creationId)) return false;
    // A process-recreated host may have lost its in-memory request while the
    // WebView retained the same correlated pending request. Re-submit that exact
    // request; MainActivity treats the same requestId as idempotent when it is
    // already active, and starts the existing native render when it is not.
    emitHostRequest('render.prepare', {
      requestId: hostPending.render.requestId,
      creationId: state.creationId,
      format: state.format,
      sector: state.sector,
      specialty: state.specialty,
      scenes,
      language: state.language
    });
    return true;
  }

  function hasStoredResult() {
    const result = readJson(RESULT_KEY, {});
    return safeVideoId(result.videoId) && absoluteMediaUri(result.videoUrl) &&
      (result.creationId == null || safeCreationId(result.creationId));
  }

  function continueToExistingResult() {
    if (hasStoredResult()) return navigate('resultat/index.html');
    return navigate('parcours/index.html', { ecran: 'secteurs' });
  }

  function startNewCreation() {
    clearPendingRender();
    clearPendingCapture();
    provisionalCaptureRecords = Object.create(null);
    captureRecords = Object.create(null);
    persistCaptureState();
    try { sessionStorage.removeItem(RESULT_KEY); } catch (_) {}
    const nativeRestart = hasNative('startNewSessionFromUi');
    callNative('startNewSessionFromUi');
    // Android resets the official page through resetSessionToBlank; avoid racing
    // that callback with a second browser navigation. Browser harnesses keep the
    // existing visual route when no native host is present.
    return nativeRestart ? true : navigate('parcours/index.html', { ecran: 'secteurs' });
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
    screenId: ''
  };
  restoreStoredCaptureState();
  const storedPendingCapture = readJson(PENDING_CAPTURE_KEY, {});
  if (safeRequestId(storedPendingCapture.requestId) &&
      Number.isInteger(Number(storedPendingCapture.scene)) &&
      Number(storedPendingCapture.scene) >= 1 && Number(storedPendingCapture.scene) <= 4 &&
      (storedPendingCapture.creationId == null || safeCreationId(storedPendingCapture.creationId)) &&
      (!state.creationId || !storedPendingCapture.creationId || state.creationId === storedPendingCapture.creationId)) {
    hostPending.capture = {
      requestId: storedPendingCapture.requestId,
      scene: Number(storedPendingCapture.scene)
    };
    if (!state.creationId && storedPendingCapture.creationId) state.creationId = storedPendingCapture.creationId;
  } else {
    try { sessionStorage.removeItem(PENDING_CAPTURE_KEY); } catch (_) {}
  }
  const storedResult = readJson(RESULT_KEY, {});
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
  if (safeRequestId(storedPendingRender.requestId) && safeCreationId(storedPendingRender.creationId) &&
      (!state.creationId || state.creationId === storedPendingRender.creationId) &&
      ['pending', 'rendering', 'error'].includes(storedPendingRender.renderStatus)) {
    renderState = {
      requestId: storedPendingRender.requestId,
      creationId: storedPendingRender.creationId,
      renderStatus: storedPendingRender.renderStatus,
      progress: Number.isFinite(Number(storedPendingRender.progress)) ? Number(storedPendingRender.progress) : null,
      videoId: null,
      videoUri: null,
      posterUri: null,
      duration: null,
      aspectRatio: null,
      errorMessage: storedPendingRender.renderStatus === 'error' ? genericRenderErrorMessage() : null
    };
    if (!state.creationId) state.creationId = storedPendingRender.creationId;
    if (storedPendingRender.renderStatus !== 'error') hostPending.render = { requestId: storedPendingRender.requestId };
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

  const FORM_INPUT_ALIASES = Object.freeze({
    salon: 'q-nom', ville: 'q-quartier', contact: 'q-whatsapp', prix: 'q-prix',
    commerce: 'q-nom', nom: 'q-nom', produit: 'q-produit', accroche: 'q-accroche',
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
        if (input && (Object.prototype.hasOwnProperty.call(answers, question.key) || explicit == null)) {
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
    persistState();
    callNative('setLanguage', state.language);
    callNative('onScreenChanged', next);
    requestNativeFormMetadata();
    reportLoadedResources();
    scheduleTestBadge();
  }

  function collectRawAnswers() {
    const value = id => document.getElementById(id)?.value?.trim?.() || '';
    switch (state.format) {
      case 'b1':
        // Beauty T1 has exactly four merchant answers. The selected specialty is
        // already persisted as parcours context and is never copied into answers.
        return { salon: value('q-nom'), ville: value('q-quartier'), contact: value('q-whatsapp'), prix: value('q-prix') };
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
    if (!['s-abonnement', 's-pays', 's-abo-choix', 's-payer', 's-active-express', 's-active-pro', 's-expire', 's-result'].includes(state.screenId)) return data;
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
      if (action === 'restart') return startNewCreation();
      if (action === 'continue') return continueToExistingResult();
      if (action === 'retry') return hasStoredResult()
        ? navigate('resultat/index.html')
        : navigate('etapes/index.html', { ecran: 'accueil' });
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
      if (action === 'restart') return startNewCreation();
      if (action === 'retry') return detail.screen === 'echec'
        ? navigate('pass/index.html', { country: state.country || undefined })
        : navigate('pays/index.html');
      if (action === 'next' && detail.screen === 'questions') {
        const submittedAnswers = detail.answers && typeof detail.answers === 'object' ? detail.answers : collectRawAnswers();
        const validation = validateNativeFormAnswers(submittedAnswers);
        if (!validation.ok) {
          showStatus(state.language === 'en'
            ? `Complete the required fields: ${validation.missing.join(', ')}`
            : `Complète les champs obligatoires : ${validation.missing.join(', ')}`);
          return false;
        }
        state.answers = submittedAnswers;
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
          return requestCapture(state.scene + 1);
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
      if (action === 'back') {
        if (detail.screen === 'payer') return navigate('pass/index.html', { country: state.country || undefined });
        return navigate('pays/index.html');
      }
      if (action === 'restart') return startNewCreation();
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
      if (action === 'back') {
        if (state.scene === 0) return navigate('avant-tournage/guide-intro.html', { format: state.format, specialite: state.specialty, scene: 1 });
        return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene });
      }
      if (action === 'start-filming') {
        persistUiCheckpoint();
        return navigate('avant-tournage/parle-fort.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
      }
      return;
    }

    if (event.type === 'vitrine:review-action') {
      state.format = detail.format || state.format;
      state.specialty = detail.specialty || state.specialty;
      state.scene = Math.max(0, Math.min(3, (Number(detail.scene) || 1) - 1));
      if (action === 'back' || action === 'retake') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 });
      if (action === 'next-scene') return navigate('scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 2 });
      if (action === 'editing') return requestRender();
      return;
    }

    if (event.type === 'vitrine:result-action') {
      if (action === 'share') return requestOutputAction('share', detail.videoId);
      if (action === 'save') return requestOutputAction('save', detail.videoId);
      if (action === 'render-retry') return requestRenderRetry();
      if (action === 'restart') return startNewCreation();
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
    put('q-produit', 'produit', 'offre');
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
        applyAnswerMap(restoredCanonicalResponses);
        restoredUi.__applying = false;
        syncLoadingSurface();
      }, 0);
    }
    if (pageName() === 'resultat/index.html') window.setTimeout(() => {
      applyResultState();
      if (renderState.renderStatus === 'error' || renderState.renderStatus === 'rendering') {
        try { window.vitrineResultat?.setRenderResult(renderState); } catch (_) {}
      }
    }, 0);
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
    if (saved.creationId && fromUi.creationId && fromUi.creationId !== saved.creationId) {
      throw Error('Identifiants de création UI et natif différents');
    }
    const fromTemplate = selectionFromTemplate(saved.templateId || fromUi.templateId);
    const candidateScreen = String(saved.screenId || fromUi.screenId || 's-lang');
    const candidateScene = Math.max(0, Math.min(3, Number(fromUi.sceneIndex ?? saved.sceneIndex ?? state.scene) || 0));
    const candidateCaptures = Object.create(null);
    const nativeCaptures = Array.isArray(saved.validatedCaptures) ? saved.validatedCaptures : [];
    const seenNativeScenes = new Set();
    for (const item of nativeCaptures) {
      const scene = Number(item && item.scene);
      const captureCreationId = item.creationId || saved.creationId || state.creationId || null;
      if (!Number.isInteger(scene) || scene < 1 || scene > 4 || seenNativeScenes.has(scene) ||
          (captureCreationId != null && !safeCreationId(captureCreationId)) ||
          (saved.creationId && captureCreationId !== saved.creationId) ||
          !safeVideoId(item.videoId) || !absoluteMediaUri(item.videoUri)) {
        throw Error('État natif de prise invalide');
      }
      seenNativeScenes.add(scene);
      if (item.posterUri != null && !absoluteMediaUri(item.posterUri)) throw Error('URI poster native invalide');
      if (candidateCaptures[String(scene)]) throw Error('Scène native dupliquée');
      candidateCaptures[String(scene)] = {
        requestId: safeRequestId(item.requestId) ? item.requestId : `restored-capture-${scene}`,
        creationId: captureCreationId,
        scene,
        videoId: item.videoId,
        videoUri: item.videoUri,
        posterUri: item.posterUri || null,
        status: 'accepted'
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
      scene: candidateScene,
      creationId: saved.creationId || fromUi.creationId || state.creationId || null
    });
    captureRecords = candidateCaptures;
    // A restored snapshot contains accepted native takes only. Never resurrect a
    // WebView-only provisional response after native restoration.
    provisionalCaptureRecords = Object.create(null);
    persistCaptureState();
    clearPendingCapture();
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
    return JSON.stringify({ screenId: savedScreen, sceneIndex: state.scene, templateId: selectedTemplateId() });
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
    if (creationId != null && !adoptCreationId(creationId)) return false;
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
    const provisionalCaptures = Object.values(provisionalCaptureRecords)
      .sort((a, b) => a.scene - b.scene)
      .map(item => ({ ...item }));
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
      provisionalCaptures,
      validatedScenes: captures.filter(item => item.status === 'accepted' && item.videoId).map(item => item.scene),
      renderStatus: renderState.renderStatus,
      render: { ...renderState },
      player: playerState()
    };
  }

  function onOutputResult(raw) {
    const result = parseJson(raw, {});
    const outputStatuses = new Set(['saved', 'failed', 'offline', 'no_credit', 'share_opening', 'share_selected', 'share_unknown']);
    if (outputStatuses.has(result.status) && !safeId(result.operationId)) return false;
    if (result.operationId != null) {
      if (!safeId(result.operationId)) return false;
      const operation = hostOperationRecords.get(result.operationId);
      if (!operation) return false;
      if (operation.creationId && result.creationId && operation.creationId !== result.creationId) return false;
      if (operation.videoId && result.videoId && operation.videoId !== result.videoId) return false;
    }
    if ((result.creationId != null && (!safeCreationId(result.creationId) ||
        (state.creationId && state.creationId !== result.creationId))) ||
        (result.videoId != null && renderState.videoId && result.videoId !== renderState.videoId)) return false;
    if (!adoptCreationId(result.creationId)) return false;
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
      window.setTimeout(resumePendingRenderIfNeeded, 0);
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
      // This callback is emitted after native review/acceptance or after native
      // cancellation/back. Promotion is therefore conditional on the native
      // SessionLifecycleManager, not on the mere presence of a URI in JS.
      reconcileNativeGuideReturn(sceneIndex);
      state.scene = Math.max(0, Math.min(3, Number(sceneIndex) || 0));
      navigate('scenes/guide.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: state.scene + 1 });
    },
    setBeautyCaptureComplete: () => {
      promoteNativeAcceptedCaptures();
      if (nativeBoolean('isAllScenesValidated') !== true) {
        showStatus(state.language === 'en'
          ? 'The four scenes are not accepted yet.'
          : 'Les quatre scènes ne sont pas encore acceptées.');
        return false;
      }
      navigate('resultat/index.html');
      return true;
    },
    resetSessionToBlank: screen => {
      state.answers = {};
      state.creationId = null;
      state.scene = 0;
      captureRecords = Object.create(null);
      provisionalCaptureRecords = Object.create(null);
      try { sessionStorage.removeItem(CAPTURE_STATE_KEY); } catch (_) {}
      clearPendingCapture();
      hostPending.render = null;
      hostPending.payment = null;
      hostPending.actions = Object.create(null);
      hostOperationRecords.clear();
      renderState = { requestId: null, creationId: state.creationId, renderStatus: 'pending', progress: null, videoId: null, videoUri: null, posterUri: null, duration: null, aspectRatio: null, errorMessage: null };
      try { sessionStorage.removeItem(RESULT_KEY); } catch (_) {}
      clearPendingRender();
      navigate(screen === 's-result' ? 'resultat/index.html' : 'etapes/index.html', { ecran: screen === 's-result' ? undefined : 'accueil' });
    },
    handleAndroidBack: () => {
      const current = state.screenId || screenForLocation();
      if (current === 's-result') return 'EXIT_APP';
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
        's-film-intro': ['scenes/guide.html', { format: state.format, specialite: state.specialty, scene: state.scene + 1 }],
        's-capture': ['avant-tournage/guide-intro.html', { format: state.format, scene: state.scene + 1 }],
        's-abo-choix': ['pays/index.html', {}],
        's-payer': ['pass/index.html', { country: state.country || undefined }],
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
  document.addEventListener('vitrine:result-action', dispatchRoute, true);
  window.addEventListener('vitrine:scene-action', dispatchRoute, true);
  window.addEventListener('vitrine:review-action', dispatchRoute, true);

  document.addEventListener('input', event => {
    if (event.target && event.target.closest && event.target.closest('#form, #s-questions')) {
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

  updateStateFromLocation();
  state.screenId = screenForLocation();
  notifyScreen(state.screenId);
  applyRestoredPageState();
  if (nativeRestoreComplete) window.setTimeout(resumePendingRenderIfNeeded, 0);
  callNative('onWebReady');
})();
