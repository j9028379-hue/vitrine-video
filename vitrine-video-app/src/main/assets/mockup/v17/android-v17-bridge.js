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
  const INSETS_KEY = 'vitrine-lot17-insets';
  // Références de prises rendues par Android (ni fichier vidéo, ni validation).
  // CAPTURE_REFS_KEY reste lu pour la reprise des anciennes sessions, mais ne
  // devient jamais une preuve d’acceptation sans l’autorité native.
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
    's-guide-intro', 's-film-intro', 's-capture', 's-review', 's-loading', 's-free-preview',
    's-result', 's-result-express', 's-result-pro', 's-abonnement', 's-pays', 's-abo-choix', 's-payer',
    's-active-express', 's-active-pro', 's-renouvellement', 's-echec', 's-no-network', 's-splash', 's-expire'
  ]);
  // Retour Android consommé : aucun écran de revue, de chargement, de
  // prévisualisation gratuite, ni d'étape de capture. Dans s-capture (guide de
  // scène) et pendant la prévisualisation d'une prise (s-review), le retour ne
  // navigue JAMAIS : il ne quitte pas l'écran, n'ouvre previsualisation/vue.html
  // qu'après une prise validée, et ne revient ni au guide ni à une scène
  // précédente. La seule commande de sortie reste QUITTER, où la Sandbox la
  // prévoit.
  const NO_BACK_SCREENS = new Set(['s-review', 's-loading', 's-free-preview', 's-capture']);
  const hostPending = { capture: null, render: null, payment: null, actions: Object.create(null) };
  const hostTerminalResponses = new Map();
  const hostOperationRecords = new Map();
  // receiveCapture signifie seulement que CameraX a finalisé un fichier. Les
  // prises acceptées et les prises encore en revue restent séparées : seule la
  // session native peut promouvoir la seconde catégorie.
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
  let uiRestoreConsumed = false;
  let nativeFormContract = null;
  let lastFormVisibilityAudit = null;
  let lastFormVisibilitySignature = null;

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
  const nativeText = (name, ...args) => {
    if (!hasNative(name)) return null;
    try {
      const value = native()[name](...args);
      return typeof value === 'string' && value ? value : null;
    } catch (_) {
      return null;
    }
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

  function captureRecordFromStorage(item, status) {
    const scene = Number(item && item.scene);
    const creationId = item && item.creationId ? item.creationId : state.creationId;
    if (!item || !Number.isInteger(scene) || scene < 1 || scene > 4 ||
        !safeCreationId(creationId) || !safeVideoId(item.videoId) || !absoluteMediaUri(item.videoUri) ||
        (item.posterUri != null && !absoluteMediaUri(item.posterUri))) return null;
    // Les anciennes snapshots de sessionStorage ne contenaient pas requestId.
    // Cette valeur de restauration ne sert jamais à corréler un callback CameraX.
    const requestId = safeRequestId(item.requestId) ? item.requestId : `restored-capture-${scene}`;
    return {
      requestId,
      creationId,
      scene,
      videoId: item.videoId,
      videoUri: item.videoUri,
      posterUri: item.posterUri || null,
      status,
      validated: status === 'accepted'
    };
  }

  function persistCaptureState() {
    const accepted = Object.values(captureRecords).map(item => ({ ...item, status: 'accepted', validated: true }));
    const provisional = Object.values(provisionalCaptureRecords).map(item => ({ ...item, status: 'provisional', validated: false }));
    if (!safeCreationId(state.creationId) || (!accepted.length && !provisional.length)) {
      try {
        sessionStorage.removeItem(CAPTURE_STATE_KEY);
        sessionStorage.removeItem(CAPTURE_REFS_KEY);
      } catch (_) {}
      return;
    }
    writeJson(CAPTURE_STATE_KEY, {
      version: 1,
      creationId: state.creationId,
      accepted,
      provisional
    });
    // Ancienne clé de transport entre documents. Son indicateur validated est
    // informatif seulement : restoreStoredCaptureState refait la requête native.
    writeJson(CAPTURE_REFS_KEY, {
      version: 1,
      captures: [...accepted, ...provisional]
    });
  }

  const hasNativeCaptureAuthority = () => hasNative('hasValidatedScene');
  // Un objet natif partiel ne doit jamais transformer le fallback navigateur en
  // autorisation implicite : sans l'API complète, l'état natif est inconnu.
  const hasCompleteNativeCaptureAuthority = () => hasNativeCaptureAuthority() &&
    hasNative('getValidatedSceneVideoId') && hasNative('hasPendingScene') &&
    hasNative('getReviewableSceneVideoId');

  function nativeCaptureVideoId(scene) {
    if (!hasNative('getValidatedSceneVideoId')) return null;
    const value = nativeText('getValidatedSceneVideoId', scene - 1);
    return safeVideoId(value) ? value : null;
  }

  function nativeReviewableVideoId(scene) {
    if (!hasNative('getReviewableSceneVideoId')) return null;
    const value = nativeText('getReviewableSceneVideoId', scene - 1);
    return safeVideoId(value) ? value : null;
  }

  // Une seule lecture native par scène évite de confondre une ancienne prise
  // acceptée et une nouvelle prise en revue. "unknown" bloque le montage.
  function nativeSceneState(scene) {
    if (!hasNativeCaptureAuthority()) return null;
    if (!hasNative('getValidatedSceneVideoId') || !hasNative('hasPendingScene') ||
        !hasNative('getReviewableSceneVideoId')) return { status: 'unknown', videoId: null };
    const validated = nativeBoolean('hasValidatedScene', scene - 1);
    const pending = nativeBoolean('hasPendingScene', scene - 1);
    if (validated === null || pending === null || (validated && pending)) return { status: 'unknown', videoId: null };
    const acceptedId = validated ? nativeCaptureVideoId(scene) : null;
    const reviewableId = pending ? nativeReviewableVideoId(scene) : null;
    if ((validated && !acceptedId) || (pending && !reviewableId)) return { status: 'unknown', videoId: null };
    if (validated) return { status: 'accepted', videoId: acceptedId };
    if (pending) return { status: 'pending', videoId: reviewableId };
    return { status: 'missing', videoId: null };
  }

  function nativeCaptureIsAccepted(scene, record) {
    if (!record) return false;
    const nativeState = nativeSceneState(scene);
    return !!nativeState && nativeState.status === 'accepted' && nativeState.videoId === record.videoId;
  }

  function nativeCaptureIsPending(scene) {
    const nativeState = nativeSceneState(scene);
    // Une erreur ou une interface incomplete est une autorisation refusée.
    return !nativeState || nativeState.status === 'unknown' || nativeState.status === 'pending';
  }

  function nativeAcceptedScene(scene) {
    if (!hasCompleteNativeCaptureAuthority()) return false;
    const key = String(scene);
    const provisional = provisionalCaptureRecords[key];
    if (provisional) {
      if (provisional.creationId !== state.creationId || !nativeCaptureIsAccepted(scene, provisional)) return false;
      // La revue native a déjà tranché avec la même identité : promotion ciblée,
      // sans toucher aux autres scènes ni dépendre de l'ordre du callback de guide.
      captureRecords[key] = { ...provisional, status: 'accepted', validated: true };
      delete provisionalCaptureRecords[key];
      persistCaptureState();
      return true;
    }
    const record = captureRecords[key];
    return !!record && record.creationId === state.creationId && nativeCaptureIsAccepted(scene, record);
  }

  function nativePendingMatches(scene, record) {
    if (!record) return false;
    const nativeState = nativeSceneState(scene);
    return !!nativeState && nativeState.status === 'pending' && nativeState.videoId === record.videoId;
  }

  function restoreStoredCaptureState() {
    const saved = readJson(CAPTURE_STATE_KEY, null);
    const legacy = readJson(CAPTURE_REFS_KEY, null);
    let candidates = [];
    let savedCreationId = null;
    if (saved && saved.version === 1 && safeCreationId(saved.creationId) &&
        (!state.creationId || state.creationId === saved.creationId) &&
        Array.isArray(saved.accepted) && Array.isArray(saved.provisional)) {
      savedCreationId = saved.creationId;
      candidates = saved.accepted.map(item => captureRecordFromStorage({ ...item, creationId: item.creationId || savedCreationId }, 'accepted'))
        .concat(saved.provisional.map(item => captureRecordFromStorage({ ...item, creationId: item.creationId || savedCreationId }, 'provisional')));
    } else if (legacy && legacy.version === 1 && Array.isArray(legacy.captures) &&
        (!state.creationId || legacy.captures.every(item => !item || !item.creationId || item.creationId === state.creationId))) {
      savedCreationId = state.creationId || (legacy.captures.find(item => item && safeCreationId(item.creationId)) || {}).creationId || null;
      candidates = legacy.captures.map(item => captureRecordFromStorage({
        ...item, creationId: item.creationId || savedCreationId
      }, item && item.validated === true ? 'accepted' : 'provisional'));
    } else {
      return false;
    }
    if (!savedCreationId || candidates.some(item => !item || item.creationId !== savedCreationId)) return false;
    if (native() && !hasCompleteNativeCaptureAuthority()) return false;
    if (hasNativeCaptureAuthority()) {
      for (let scene = 1; scene <= 4; scene += 1) {
        const nativeState = nativeSceneState(scene);
        if (!nativeState || nativeState.status === 'unknown') return false;
      }
    }

    // Ne modifier l'état vivant qu'après avoir validé toute la snapshot.
    const nextAccepted = Object.create(null);
    const nextProvisional = Object.create(null);
    const seenScenes = new Set();
    for (const record of candidates) {
      const key = String(record.scene);
      if (seenScenes.has(key)) return false;
      seenScenes.add(key);
      let restored = null;
      if (!native()) {
        // Hors Android, l'ancienne maquette conserve son aperçu de prévisualisation.
        restored = record;
      } else {
        const nativeState = nativeSceneState(record.scene);
        if (nativeState.status === 'accepted' && nativeState.videoId === record.videoId) {
          restored = { ...record, status: 'accepted', validated: true };
        } else if (nativeState.status === 'pending' && nativeState.videoId === record.videoId) {
          restored = { ...record, status: 'provisional', validated: false };
        }
        // Une référence absente ou différente du natif est obsolète : elle ne
        // devient surtout pas une nouvelle prise provisoire.
      }
      if (!restored) continue;
      if (nextAccepted[key] || nextProvisional[key]) return false;
      if (restored.status === 'accepted') nextAccepted[key] = restored;
      else nextProvisional[key] = restored;
    }
    if (hasNativeCaptureAuthority() && candidates.length > 0 &&
        !Object.keys(nextAccepted).length && !Object.keys(nextProvisional).length &&
        !Object.keys(captureRecords).length && !Object.keys(provisionalCaptureRecords).length) {
      // Le bridge peut démarrer avant la relecture de la session Android. Ne pas
      // effacer la snapshot ; restoreSessionUi ou une prochaine reconcile la tranchera.
      return false;
    }
    state.creationId = state.creationId || savedCreationId;
    captureRecords = nextAccepted;
    provisionalCaptureRecords = nextProvisional;
    persistCaptureState();
    return true;
  }

  function nativeCaptureSnapshot(items, creationId) {
    if (!Array.isArray(items) || items.length > 4 || (items.length > 0 && !safeCreationId(creationId))) return null;
    const accepted = Object.create(null);
    const provisional = Object.create(null);
    const seen = new Set();
    const browserProvisionalSnapshot = !native() && items.every(item => !item || item.validated !== true);
    if (items.length > 0 && !browserProvisionalSnapshot && !hasCompleteNativeCaptureAuthority()) return null;
    for (const item of items) {
      const scene = Number(item && item.scene);
      const captureCreationId = item && item.creationId ? item.creationId : creationId;
      const claimedAccepted = !!(item && item.validated === true);
      const record = captureRecordFromStorage({ ...item, creationId: captureCreationId }, claimedAccepted ? 'accepted' : 'provisional');
      if (!record || record.creationId !== creationId || seen.has(String(scene))) return null;
      seen.add(String(scene));
      if (!native()) {
        if (claimedAccepted) accepted[String(scene)] = { ...record, status: 'accepted', validated: true };
        else provisional[String(scene)] = { ...record, status: 'provisional', validated: false };
        continue;
      }
      const nativeState = nativeSceneState(scene);
      if (!nativeState || nativeState.status === 'unknown') return null;
      if (claimedAccepted) {
        if (nativeState.status !== 'accepted' || nativeState.videoId !== record.videoId) return null;
      } else if (nativeState.status === 'accepted' && nativeState.videoId === record.videoId) {
        // La revue native a pu être acceptée entre l'envoi du snapshot et sa lecture.
      } else if (nativeState.status !== 'pending' || nativeState.videoId !== record.videoId) {
        return null;
      }
      if (nativeState.status === 'accepted' && nativeState.videoId === record.videoId) {
        accepted[String(scene)] = { ...record, status: 'accepted', validated: true };
      } else if (nativeState.status === 'pending' && nativeState.videoId === record.videoId) {
        provisional[String(scene)] = { ...record, status: 'provisional', validated: false };
      } else {
        return null;
      }
    }
    return { accepted, provisional };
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
    if (sceneNumber > 1) {
      const previousScene = sceneNumber - 1;
      const previousAccepted = native()
        ? nativeAcceptedScene(previousScene)
        : !!(captureRecords[String(previousScene)] || provisionalCaptureRecords[String(previousScene)]);
      if (!previousAccepted) {
        showStatus(state.language === 'en' ? 'Accept the previous scene first.' : 'Accepte d’abord la scène précédente.');
        return null;
      }
    }
    state.scene = sceneNumber - 1;
    const payload = scenePayload(sceneNumber);
    hostPending.capture = { requestId: payload.requestId, scene: sceneNumber };
    persistPendingCapture();
    return emitHostRequest('camera.open', payload);
  }

  // D5 — les actions de revue partent par le même dispatcher que camera.open ;
  // aucun second circuit. Pas de pending local sauf pour la reprise : REFAIRE
  // rouvre la caméra historique, et la prise terminée doit revenir par
  // receiveCapture — la corrélation se fait donc comme pour camera.open.
  function requestReviewHostAction(action, scene) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    if (action === 'review.accept' && window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') {
      try { window.vitrineReview.setCapturePending(true); } catch (_) {}
    }
    const requestId = nextRequestId('review');
    if (action === 'review.retake') {
      // La prise précédente vient d'être invalidée nativement : ce pending
      // local attend la nouvelle prise CameraX pour cette même scène.
      hostPending.capture = { requestId, scene: sceneNumber };
      persistPendingCapture();
    }
    return emitHostRequest(action, { requestId, creationId: state.creationId, scene: sceneNumber, language: state.language });
  }

  function requestCaptureRetry(scene = state.scene + 1) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    // Une annulation native ne supprime pas une prise déjà acceptée. Une nouvelle
    // tentative ne peut pas non plus contourner une prise encore en revue.
    if (provisionalCaptureRecords[String(sceneNumber)]) return null;
    return requestCapture(sceneNumber);
  }

  function invalidateCapture(scene) {
    const sceneNumber = Math.max(1, Math.min(4, Number(scene) || 1));
    // Cet appel est fait après le retake natif (ou par l'ancien parcours Web).
    // Il efface uniquement la scène demandée et ne touche pas aux autres prises.
    delete captureRecords[String(sceneNumber)];
    delete provisionalCaptureRecords[String(sceneNumber)];
    persistCaptureState();
    persistUiCheckpoint();
    return true;
  }

  function reconcileNativeCaptures() {
    if (!hasNativeCaptureAuthority()) return false;
    if (!Object.keys(captureRecords).length && !Object.keys(provisionalCaptureRecords).length) {
      restoreStoredCaptureState();
    }
    const recordsByScene = new Map();
    [...Object.values(captureRecords), ...Object.values(provisionalCaptureRecords)].forEach(record => {
      if (!recordsByScene.has(record.scene)) recordsByScene.set(record.scene, []);
      recordsByScene.get(record.scene).push(record);
    });
    const nextAccepted = Object.create(null);
    const nextProvisional = Object.create(null);
    // Si une lecture échoue, on ne modifie pas l'état vivant : le prochain
    // contrôle natif pourra réessayer sans effacer une prise valide.
    for (let scene = 1; scene <= 4; scene += 1) {
      const nativeState = nativeSceneState(scene);
      if (!nativeState || nativeState.status === 'unknown') return false;
      const candidates = recordsByScene.get(scene) || [];
      const record = candidates.find(item => nativeState.videoId === item.videoId &&
        ((nativeState.status === 'accepted') || (nativeState.status === 'pending')));
      if (!record || (nativeState.status !== 'accepted' && nativeState.status !== 'pending')) continue;
      if (nativeState.status === 'accepted') {
        nextAccepted[String(scene)] = { ...record, status: 'accepted', validated: true };
      } else {
        nextProvisional[String(scene)] = { ...record, status: 'provisional', validated: false };
      }
    }
    const ordered = records => Object.keys(records).sort().map(key => records[key]);
    const before = JSON.stringify([ordered(captureRecords), ordered(provisionalCaptureRecords)]);
    const after = JSON.stringify([ordered(nextAccepted), ordered(nextProvisional)]);
    if (before === after) return false;
    captureRecords = nextAccepted;
    provisionalCaptureRecords = nextProvisional;
    persistCaptureState();
    persistUiCheckpoint();
    return true;
  }

  function promoteNativeAcceptedCaptures() {
    return reconcileNativeCaptures();
  }

  function reconcileNativeGuideReturn() {
    return reconcileNativeCaptures();
  }

  function promoteBrowserCaptures() {
    // Hors Android, la maquette doit rester utilisable. Cette simulation est
    // explicitement impossible dès qu'un objet native est présent.
    if (native() || hasNativeCaptureAuthority()) return false;
    let changed = false;
    Object.keys(provisionalCaptureRecords).forEach(key => {
      const record = provisionalCaptureRecords[key];
      captureRecords[key] = { ...record, status: 'accepted', validated: true };
      delete provisionalCaptureRecords[key];
      changed = true;
    });
    if (changed) persistCaptureState();
    return changed;
  }

  function prepareCapturesForRender() {
    if (hasNativeCaptureAuthority()) {
      reconcileNativeCaptures();
      return nativeBoolean('isAllScenesValidated') === true;
    }
    if (native()) return false;
    promoteBrowserCaptures();
    return true;
  }

  function renderPayload() {
    const scenes = [];
    const hasAuthority = hasNativeCaptureAuthority();
    for (let scene = 1; scene <= 4; scene += 1) {
      const record = captureRecords[String(scene)];
      // Une nouvelle prise en revue bloque le montage, même si l'ancienne prise
      // de cette scène était acceptée. La session native tranchera après revue.
      if (provisionalCaptureRecords[String(scene)] || !record || record.status !== 'accepted' ||
          record.validated !== true || record.creationId !== state.creationId ||
          !safeVideoId(record.videoId)) return null;
      if (hasAuthority) {
        const nativeState = nativeSceneState(scene);
        if (!nativeState || nativeState.status !== 'accepted' || nativeState.videoId !== record.videoId) return null;
      }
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

  function requestRender(force) {
    // Conserver le retour au formulaire si les réponses manquent, avant tout
    // contrôle de montage ou de promotion des prises.
    if (openMissingAnswers()) return null;
    // Le quatrième accept natif appelle requestRender(true). La promotion ne
    // remplace une ancienne prise que lorsque MainActivity fournit aussi son
    // identifiant exact ; otherwise une prise en refaire bloque le montage.
    if (!prepareCapturesForRender()) {
      showStatus(state.language === 'en'
        ? 'All four scenes must be accepted before editing.'
        : 'Les quatre scènes doivent être acceptées avant le montage.');
      return null;
    }
    if (!safeCreationId(state.creationId)) return null;
    if (hostPending.render) {
      // Un ancien rendu restauré peut être relancé après la dernière revue, mais
      // un rendu réellement en cours conserve son requestId et n'est pas dupliqué.
      if (force === true && renderState.renderStatus !== 'rendering') hostPending.render = null;
      else return hostPending.render.requestId;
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

  function requestOutputAction(action, videoId) {
    if (!['share', 'save'].includes(action) || !safeVideoId(videoId) ||
        renderState.renderStatus !== 'ready' || renderState.videoId !== videoId ||
        !absoluteMediaUri(renderState.videoUri) || renderState.creationId !== state.creationId) return null;
    // §6 CONNEXION : ENREGISTRER/PARTAGER nécessitent l'Internet RÉEL ET la
    // disponibilité du service d'autorisation Cloudflare. Deux états distincts
    // ne sont PAS confondus : absence d'Internet ; Internet disponible mais
    // service Cloudflare indisponible. Dans les deux cas → s-no-network, aucun
    // débit, aucune exportation présentée comme réussie. Le parcours de création
    // reste local et n'est JAMAIS bloqué par le serveur.
    if (callNative('getValidatedNetwork') !== true || callNative('isCloudflareServiceAvailable') !== true) {
      navigate('etapes/index.html', { ecran: 'hors-ligne' });
      return null;
    }
    const actionName = action === 'share' ? 'share.whatsapp' : 'export.save';
    const existing = hostPending.actions[actionName];
    if (existing) {
      return existing.videoId === videoId ? existing.requestId : null;
    }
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
    // §6-V18.5.1 — validations de structure avant toute synchronisation :
    // vidéo, URI média et durée doivent être valides pour une prise réussie.
    if (input.status === 'success' && (!safeVideoId(input.videoId) || !absoluteMediaUri(input.videoUri) ||
        (input.posterUri != null && !absoluteMediaUri(input.posterUri)))) return false;
    if (input.duration != null && (!Number.isFinite(Number(input.duration)) || Number(input.duration) < 0)) return false;
    if (input.status === 'success' && provisionalCaptureRecords[String(scene)]) return false;
    const pending = hostPending.capture;
    // §6-V18.5.1 — deux chemins strictement séparés.
    // Chemin A : une demande Web est en attente et correspond exactement.
    const pendingMatches = !!pending &&
      pending.requestId === input.requestId &&
      pending.scene === scene;
    // Chemin B : pending === null — état natif réel (nativeSceneState retourne
    // { status: 'pending'|'accepted'|'missing'|'unknown', videoId }). Une
    // prise CameraX finalisée attend l'état 'pending' avec le même videoId.
    const nativeState = nativeSceneState(scene);
    const nativeSyncMatches = pending === null &&
      input.status === 'success' &&
      !!state.creationId &&
      state.creationId === input.creationId &&
      !!nativeState &&
      nativeState.status === 'pending' &&
      nativeState.videoId === input.videoId;
    if (!pendingMatches && !nativeSyncMatches) {
      console.log('[VitrineTransfer] CAPTURE_REJECTED reason=no_pending_or_identity_mismatch scene=' + scene);
      return completedResponse(input.requestId, 'capture', input);
    }
    clearPendingCapture();
    if (input.status === 'success') {
      if (!adoptCreationId(input.creationId)) return false;
      // CameraX a seulement terminé la prise. Elle reste provisoire jusqu'à la
      // revue native et l'appel SessionLifecycleManager.acceptScene.
      provisionalCaptureRecords[String(scene)] = {
        requestId: input.requestId,
        creationId: input.creationId,
        scene,
        videoId: input.videoId,
        videoUri: input.videoUri,
        posterUri: input.posterUri || null,
        status: 'provisional',
        validated: false
      };
      state.scene = scene - 1;
      console.log('[VitrineTransfer] CAPTURE_SYNCHRONIZED scene=' + scene +
        ' sync=' + (!pending || pending.requestId !== input.requestId || pending.scene !== scene));
    }
    rememberTerminal(input.requestId, 'capture', input);
    persistCaptureState();
    persistState();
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
    persistState();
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
      // Les exceptions, classes et chemins techniques restent dans Logcat. La
      // page Résultat ne reçoit qu'un message commercial stable et générique.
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
      // La création, les réponses, les quatre prises et la réservation restent
      // intactes. L'hôte Android relance en arrière-plan ; aucun écran d'erreur.
      showStatus('render_error_preserved');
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
    const pending = hostPending.actions[actionName];
    if (!pending || pending.requestId !== input.requestId || pending.videoId !== input.videoId) {
      return completedResponse(input.requestId, 'action', input);
    }
    if (input.status === 'pending' && !safeId(input.operationId)) return false;
    if (pending.operationId && pending.operationId !== input.operationId) return false;
    if (!adoptCreationId(input.creationId)) return false;
    persistState();
    if (input.status === 'pending') {
      pending.operationId = input.operationId;
      rememberHostOperation(input.operationId, {
        requestId: input.requestId,
        action: actionName,
        creationId: input.creationId,
        videoId: input.videoId
      });
      if (window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
        try { window.vitrineResultat.setActionState({ action: pending.action, creationId: input.creationId, videoId: input.videoId, status: 'pending' }); } catch (_) {}
      }
      return true;
    }
    if (pending.operationId && input.operationId !== pending.operationId) return false;
    if (input.operationId != null) {
      rememberHostOperation(input.operationId, {
        requestId: input.requestId,
        action: actionName,
        creationId: input.creationId,
        videoId: input.videoId
      });
    }
    delete hostPending.actions[actionName];
    rememberTerminal(input.requestId, 'action', input);
    if (window.vitrineResultat && typeof window.vitrineResultat.setActionState === 'function') {
      try { window.vitrineResultat.setActionState({ action: pending.action, creationId: input.creationId, videoId: input.videoId, status: input.status }); } catch (_) {}
    }
    return true;
  }

  function receivePayment(raw) {
    const input = protocolObject(raw);
    if (!input || !safeRequestId(input.requestId) ||
        (input.operationId != null && !safeId(input.operationId)) ||
        !['success', 'error', 'cancelled'].includes(input.status) ||
        !safeCreationId(input.creationId) || !creationMatches(input.creationId)) return false;
    const pending = hostPending.payment;
    if (!pending || pending.requestId !== input.requestId) return completedResponse(input.requestId, 'payment', input);
    if (!adoptCreationId(input.creationId)) return false;
    persistState();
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

  function resumePendingRenderIfNeeded() {
    if (!hostPending.render || renderState.renderStatus === 'error' ||
        !hasNative('handleHostRequest') || nativeBoolean('isAllScenesValidated') !== true) return false;
    if (!prepareCapturesForRender()) return false;
    const scenes = renderPayload();
    if (!scenes || !safeCreationId(state.creationId)) return false;
    // Reprendre le même requestId après une recréation du processus. Le natif
    // reste l'autorité qui compare les quatre identifiants à la session.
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

  // Chaque page est un nouveau document : les références doivent la traverser,
  // mais leur statut validé est toujours revérifié auprès d'Android.
  function persistCaptureRefs() {
    persistCaptureState();
  }

  function loadCaptureRefs(creationId) {
    if (creationId && state.creationId !== creationId) return false;
    return restoreStoredCaptureState();
  }

  const previewAnswerKeys = () => Object.keys(sessionStorage).filter(key => key.startsWith('vitrine-preview-answers-'));

  // La vidéo déjà terminée reste gardée : seul « Recommencer » du résultat la quitte.
  function openCreation(saved) {
    const creationId = safeCreationId(saved.creationId) ? saved.creationId : null;
    const snapshot = nativeCaptureSnapshot(Array.isArray(saved.captures) ? saved.captures : [], creationId);
    if (!snapshot) return false;
    // Nouvelle création : l'ancienne vidéo, déjà enregistrée ou partagée, quitte
    // l'application seulement après validation complète de la nouvelle snapshot.
    try { sessionStorage.removeItem(RESULT_KEY); } catch (_) {}
    state.creationId = creationId;
    state.answers = saved.answers && typeof saved.answers === 'object' ? saved.answers : {};
    state.__lastAnswers = '';
    state.scene = Math.max(0, Math.min(3, Number(saved.scene) || 0));
    restoredUi = {};
    restoredCanonicalResponses = state.answers;
    captureRecords = snapshot.accepted;
    provisionalCaptureRecords = snapshot.provisional;
    clearPendingCapture();
    hostPending.render = null;
    renderState = { requestId: null, creationId: null, renderStatus: 'pending', progress: null, videoId: null, videoUri: null, posterUri: null, duration: null, aspectRatio: null, errorMessage: null };
    clearPendingRender();
    try { previewAnswerKeys().forEach(key => sessionStorage.removeItem(key)); } catch (_) {}
    persistCaptureState();
    return true;
  }

  // Après les questions : première scène qui reste à faire. Les prises gardées ne
  // sont jamais refilmées sans « Refaire ».
  function continueScenes() {
    const common = { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined };
    const pending = [1, 2, 3, 4].find(scene => provisionalCaptureRecords[String(scene)]);
    const missing = [1, 2, 3, 4].find(scene => !captureRecords[String(scene)]);
    const scene = pending || missing || 4;
    state.scene = scene - 1;
    const record = captureRecords[String(scene)] || provisionalCaptureRecords[String(scene)];
    if (record) {
      // D5 : la prévisualisation Sandbox est le seul écran de revue ;
      // la prise provisoire s'affiche via vitrineReview.setCapture.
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
    provisionalCaptureRecords = Object.create(null);
    clearPendingCapture();
    hostPending.render = null;
    hostPending.payment = null;
    hostPending.actions = Object.create(null);
    hostOperationRecords.clear();
    renderState = { requestId: null, creationId: null, renderStatus: 'pending', progress: null, videoId: null, videoUri: null, posterUri: null, duration: null, aspectRatio: null, errorMessage: null };
    try {
      [RESULT_KEY, CAPTURE_REFS_KEY, CAPTURE_STATE_KEY, SELECTED_TEMPLATE_KEY].forEach(key => sessionStorage.removeItem(key));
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
    if (page === 'renouvellement/index.html') return 's-renouvellement';
    if (page === 'avant-tournage/parle-fort.html') return 's-film-intro';
    if (page === 'scenes/guide.html') return 's-capture';
    if (page === 'previsualisation/vue.html') return 's-review';
    if (page === 'pays/index.html') return 's-pays';
    if (page === 'pass/index.html') return params.get('ecran') === 'payer' ? 's-payer' : 's-abo-choix';
    if (page === 'apercu-gratuit/index.html') return 's-free-preview';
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
  // Une seule redirection par document : un double tap ne doit pas empiler
  // deux location.replace. Le document se décharge après la première.
  let navigationReplaceStarted = false;
  function navigate(path, extra = {}) {
    persistState();
    persistUiCheckpoint();
    if (window.__vitrineScrollSave) window.__vitrineScrollSave();
    const target = route(path, extra);
    if (location.href !== target) {
      if (navigationReplaceStarted) return;
      navigationReplaceStarted = true;
      if (handlingBack) {
        try { sessionStorage.setItem('vv-back', '1'); } catch (_) {}
      }
      location.replace(target);
    } else {
      updateStateFromLocation();
      notifyScreen(screenForLocation());
      applyRestoredPageState();
      applyPendingReviewCapture();
    }
  }

  const FORM_INPUT_ALIASES = Object.freeze({
    salon: 'q-nom', ville: 'q-quartier', contact: 'q-whatsapp', prix: 'q-prix',
    commerce: 'q-nom', nom: 'q-nom', produit: 'q-produit', prestation: 'q-produit', accroche: 'q-accroche',
    demonstration: 'q-accroche', habituel: 'q-prix', promo: 'q-promo', fin: 'q-fin',
    localisation: 'q-quartier', whatsapp: 'q-whatsapp', offre: 'q-produit', contenu: 'q-accroche',
    // §5/PRIORITÉ 2 — Beauté T1 : la clé métier du contrat est `service`
    // (BeautyT1ContractParser.fieldIds). Le formulaire V17 l'écrit dans q-produit
    // (AppCaptureContract : "produit" to "service"). Cet alias garantit que la
    // saisie réelle du commerçant alimente la clé `service` du moteur.
    service: 'q-produit'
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
      if (visible && question.required === true) requiredVisibleKeys.push(question.key);
    });
    // C3 — pendant la frappe, la visibilité ne change presque jamais : ne
    // réécrire le DOM que si sa signature change. L'audit retourné plus bas
    // reste calculé à chaque appel ; seules les mutations DOM (et leurs
    // cascades d'observation) sont sautées quand rien n'a bougé.
    const visibilitySignature = JSON.stringify([groupVisibility, questionVisibility]);
    // Garde anti-course : si le formulaire a été (re)construit après une
    // première évaluation, ses champs n'ont jamais reçu l'application —
    // la signature seule ne suffit pas, on vérifie aussi leur marquage.
    const formDomApplied = contract.questions.every(question => {
      const input = inputForContractKey(question.key);
      return !input || input.dataset.contractRequired !== undefined;
    });
    if (visibilitySignature !== lastFormVisibilitySignature || !formDomApplied) {
      lastFormVisibilitySignature = visibilitySignature;
      contract.questions.forEach(question => {
        const visible = questionVisibility[question.key] === true;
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
      });
    }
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

  function requestNativeFormMetadata(attempt = 0) {
    if (!hasNative('getTemplateFormJson')) return;
    window.setTimeout(() => {
      const applied = applyNativeFormMetadata(callNative('getTemplateFormJson'));
      if (applied) return;
      // Le package charge asynchrone depuis le natif (preloadTemplatePackage).
      // Si le contrat n'est pas encore disponible (PACKAGE_NOT_LOADED), nouvelle
      // tentative bornée avec délai croissant — pas de boucle infinie, pas d'abandon
      // silencieux, pas de contrat fictif.
      if (attempt < 8) {
        window.setTimeout(() => requestNativeFormMetadata(attempt + 1), 400 * (attempt + 1));
        return;
      }
      // Échec explicite après les huit tentatives : état visible par l'écran V17
      // (dataset documentElement, même mécanisme que l'état de succès). Aucun
      // contrat fictif, aucune continuation avec un formulaire incomplet.
      document.documentElement.dataset.vitrineFormContract = 'native-failed';
      document.documentElement.dataset.vitrineFormContractError = 'PACKAGE_NOT_LOADED';
    }, 0);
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
    if (next === 's-capture') {
      // Correctif flash : accusé ciblé de fin de navigation vers le guide de la
      // scène attendue (1-based, lue dans l'URL de la page réellement chargée).
      callNative('onSceneGuideReady', currentSceneOneBased());
    }
    // Langue, secteur, modèle et pays suivent chaque écran dans la sauvegarde.
    schedulePersistCheckpoint();
    requestNativeFormMetadata();
    reportLoadedResources();
    scheduleTestBadge();
  }

  function collectRawAnswers() {
    // §6/PRIORITÉ 3 — préserver la saisie brute du commerçant (accents, espaces
    // internes, apostrophes, caractères spéciaux, prix, WhatsApp, texte promo).
    // Aucune normalisation sur la valeur transmise. La vérification de vide des
    // champs obligatoires utilise une copie trimmed (validateNativeFormAnswers /
    // suite.js), sans toucher à la valeur originale.
    const value = id => document.getElementById(id)?.value ?? '';
    switch (state.format) {
      case 'b1':
        // Beauté T1 : cinq réponses. La prestation est toujours le texte du commerçant ;
        // la spécialité choisie reste un contexte et n'est jamais recopiée ici.
        // Le contrat BEAUTE-T1 (2026) attend la clé JSON « service » pour la prestation.
        return { salon: value('q-nom'), service: value('q-produit'), ville: value('q-quartier'), contact: value('q-whatsapp'), prix: value('q-prix') };
      case 'b2':
        // Beauté T2 — cinq réponses : la prestation (q-produit) alimente la clé `service`
        // du mapping Kotlin (salon→nom, service→produit, ville→quartier, contact→whatsapp).
        return { salon: value('q-nom'), service: value('q-produit'), ville: value('q-quartier'), contact: value('q-whatsapp'), prix: value('q-prix') };
      case 'b4':
        // Beauté T4 — cinq réponses : la prestation/offre (q-produit) alimente `service`,
        // mappingé vers `offre` du package RESTAURATION-T5.
        return { salon: value('q-nom'), service: value('q-produit'), ville: value('q-quartier'), contact: value('q-whatsapp'), prix: value('q-prix') };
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
      scrollY: Math.round(window.scrollY || 0),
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

  // Flush durable aux moments où la page peut disparaître (passage en
  // arrière-plan, déchargement, destruction du processus) : la reprise ne
  // doit jamais dépendre du prochain écran visité.
  document.addEventListener('visibilitychange', () => { if (document.hidden) persistUiCheckpoint(); });
  window.addEventListener('pagehide', () => persistUiCheckpoint());

  // Diagnostic interne uniquement : aucun message technique n'est affiché au
  // commerçant. L'hôte et les tests lisent cet attribut.
  function showStatus(message) {
    if (message) document.documentElement.dataset.vitrineDiagnostic = String(message);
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
    const snapshot = nativeCaptureSnapshot(answer.captures, answer.creationId);
    if (!snapshot) return syncTestLot({ status: 'error' });
    captureRecords = snapshot.accepted;
    provisionalCaptureRecords = snapshot.provisional;
    state.scene = 3;
    persistCaptureState();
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
    if (['s-active-express', 's-active-pro', 's-echec', 's-no-network', 's-expire'].includes(current)) return 'HANDLED';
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
      // s-capture : retour consommé (voir NO_BACK_SCREENS). Aucune navigation
      // vers previsualisation/vue.html, vers le guide ou vers une scène précédente.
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
    if (openCreation({ creationId: opened.creationId, answers: parseJson(opened.responses, {}), scene: opened.sceneIndex, captures: opened.captures }) === false) return false;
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
        // Fermeture native de la création (prises + checkpoint), puis exitToTemplates.
        // Un seul dispatcher : review.quit passe par handleHostRequest, jamais par une voie directe.
        if (hasNative('handleHostRequest')) return requestReviewHostAction('review.quit', state.scene + 1);
        return exitToTemplates();
      }
      if (native()) {
        // La revue Sandbox est visuelle ; l'autorité reste native :
        // « REFAIRE » -> invalidation + caméra historique sur la même scène,
        // « VALIDER ET CONTINUER » -> acceptScene(), navigation seulement après confirmation.
        if (action === 'retake') return requestReviewHostAction('review.retake', state.scene + 1);
        if (action === 'next-scene' || action === 'editing') return requestReviewHostAction('review.accept', state.scene + 1);
        return;
      }
      // Navigateur (harnais hors Android) : comportement historique.
      // « Refaire » : seul retour permis, pour cette scène uniquement.
      if (action === 'retake') invalidateCapture(state.scene + 1);
      if (action === 'next-scene' && nativeAcceptedScene(state.scene + 1) === false) {
        showStatus(state.language === 'en' ? 'Accept this scene before continuing.' : 'Accepte cette scène avant de continuer.');
        return false;
      }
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
      if (!input || input.value || document.activeElement === input) return;
      for (const key of keys) {
        if (Object.prototype.hasOwnProperty.call(answers, key) && answers[key] !== null && answers[key] !== undefined) {
          input.value = String(answers[key]);
          return;
        }
      }
    };
    put('q-nom', 'nom', 'commerce', 'salon');
    put('q-produit', 'produit', 'offre', 'service', 'prestation');
    put('q-prix', 'prix', 'habituel');
    put('q-accroche', 'accroche', 'demonstration', 'contenu');
    put('q-promo', 'promo');
    put('q-fin', 'fin');
    put('q-quartier', 'quartier', 'localisation', 'ville');
    put('q-whatsapp', 'whatsapp', 'contact');
    if (restoredUi.inputs && typeof restoredUi.inputs === 'object') {
      Object.entries(restoredUi.inputs).forEach(([id, value]) => {
        const input = document.getElementById(id);
        if (input && value !== undefined && value !== null && !input.value && document.activeElement !== input) input.value = String(value);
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

  // D5 — quand la page chargée est la prévisualisation Sandbox, fournir la
  // véritable prise enregistrée à l'écran (URI flux HTTPS vitrine-media/, Range 206,
  // via vitrineReview.setCapture — jamais content:// ni FileProvider).
  // Attend window.vitrineReview (défini par vue.js, exécuté avant ce pont) ;
  // échec visible via review-media-status côté page si le décodage échoue.
  // Une fois livrée pour cette page, la même vidéo n'est pas rechargée ; une
  // nouvelle prise (videoId différent) est en revanche toujours livrée.
  let deliveredReviewVideoId = null;

  function applyPendingReviewCapture() {
    if (pageName() !== 'previsualisation/vue.html') return;
    console.log('[VitrineTransfer] REVIEW_PAGE_LOADED');
    if (params.get('exemple') === '1') return; // vidéo d'exemple : ne pas écraser
    const scene = Number(params.get('scene'));
    if (!Number.isInteger(scene) || scene < 1 || scene > 4) return;
    const record = provisionalCaptureRecords[String(scene)] || captureRecords[String(scene)];
    if (!record) return; // rien à afficher : la page reste sur « En attente d’une vidéo… »
    if (deliveredReviewVideoId && deliveredReviewVideoId === record.videoId) return;
    console.log('[VitrineTransfer] REVIEW_RECORD_RESTORED scene=' + scene + ' videoId=' + record.videoId);
    let attempts = 0;
    const deliver = () => {
      attempts += 1;
      if (window.vitrineReview && typeof window.vitrineReview.setCapture === 'function') {
        try {
          const accepted = window.vitrineReview.setCapture({ scene, videoId: record.videoId, videoUri: record.videoUri, posterUri: record.posterUri || undefined });
          // §7/§1 — marquer le videoId comme livré SEULEMENT après que setCapture
          // a confirmé l'acceptation par un retour explicitement true. Un
          // refus (false/undefined) n'est pas marqué et ne déclenche pas un
          // nouvel essai (définitif). Le chargement des métadonnées, le
          // décodage de la première image et la notification native
          // onReviewVideoReady sont des états distincts, gérés dans le lecteur.
          if (accepted === true) {
            deliveredReviewVideoId = record.videoId;
            console.log('[VitrineTransfer] REVIEW_CAPTURE_APPLIED scene=' + scene + ' videoId=' + record.videoId);
            return true;
          }
          // Refus explicite : ne pas marquer comme livré, ne pas relancer (définitif).
          return false;
        } catch (_) {
          // Refus par throw (scène/URI invalide ou état temporaire) : ne pas
          // marquer comme livré ; une nouvelle tentative bornée reste possible.
        }
      }
      // Le contrôleur n'est pas encore prêt (ou l'appel a échoué) : nouvelle
      // tentative bornée. Pas de boucle infinie (max 30).
      if (attempts < 30) window.setTimeout(deliver, 120);
      return false;
    };
    deliver();
  }

  function applyRestoredPageState() {
    updateStateFromLocation();
    // C4 — reprise après mort du processus : retrouver la position de
    // défilement enregistrée dans le checkpoint natif. Sans checkpoint,
    // la restauration sessionStorage propre à la page reste seule en vigueur.
    const restoredScrollY = Number(restoredUi && restoredUi.scrollY);
    if (Number.isFinite(restoredScrollY) && restoredScrollY > 0) {
      window.setTimeout(() => { try { window.scrollTo(0, restoredScrollY); } catch (_) {} }, 0);
    }
    if (pageName() === 'suite/index.html') {
      window.setTimeout(() => {
        restoredUi.__applying = true;
        // Chaque page est un nouveau document : les réponses gardées reviennent de l'état commun.
        applyAnswerMap({ ...state.answers, ...restoredCanonicalResponses });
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
      case 's-expire': return ['etapes/index.html', { ecran: 'expire' }];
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
      case 's-free-preview': return ['apercu-gratuit/index.html', {
        demo: params.get('demo') === '1' ? '1' : undefined,
        mode: params.get('mode') || undefined,
        credits: params.get('credits') || undefined
      }];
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
    // Usage unique par document : un second push du natif (double
    // notification onWebReady) ne doit jamais rediriger une seconde fois.
    // Le verrou principal reste côté natif — une seule restauration par
    // processus, uniquement sur une reprise après mort du processus ;
    // en navigation normale, le natif ne pousse plus rien du tout.
    if (uiRestoreConsumed) return false;
    uiRestoreConsumed = true;
    const saved = parseJson(raw, {});
    if (Number(saved.protocolVersion) !== HOST_PROTOCOL_VERSION) throw Error('Version de restauration native inconnue');
    if (saved.creationId != null && !safeCreationId(saved.creationId)) throw Error('Identifiant de création natif invalide');
    const candidateUi = parseJson(saved.uiStateJson, {});
    const fromUi = candidateUi && typeof candidateUi === 'object' ? candidateUi : {};
    if (fromUi.creationId != null && !safeCreationId(fromUi.creationId)) throw Error('Identifiant de création UI invalide');
    const fromTemplate = selectionFromTemplate(saved.templateId || fromUi.templateId);
    const candidateScreen = String(saved.screenId || fromUi.screenId || 's-lang');
    const candidateScene = Math.max(0, Math.min(3, Number(fromUi.sceneIndex ?? saved.sceneIndex ?? state.scene) || 0));
    const nativeCaptures = Array.isArray(saved.validatedCaptures) ? saved.validatedCaptures : [];
    const snapshotCreationId = saved.creationId || fromUi.creationId || state.creationId ||
      (nativeCaptures[0] && nativeCaptures[0].creationId) || null;
    if (nativeCaptures.length && !safeCreationId(snapshotCreationId)) throw Error('Identifiant de création des prises invalide');
    const normalizedCaptures = [];
    let lastCaptureScene = 0;
    for (const item of nativeCaptures) {
      const scene = Number(item && item.scene);
      const captureCreationId = item.creationId || snapshotCreationId;
      if (scene <= lastCaptureScene || !Number.isInteger(scene) || scene < 1 || scene > 4 ||
          captureCreationId !== snapshotCreationId || !safeCreationId(captureCreationId) ||
          !safeVideoId(item.videoId) || !absoluteMediaUri(item.videoUri)) {
        throw Error('État natif de prise invalide ou hors ordre');
      }
      lastCaptureScene = scene;
      if (item.posterUri != null && !absoluteMediaUri(item.posterUri)) throw Error('URI poster native invalide');
      normalizedCaptures.push({
        ...item,
        requestId: safeRequestId(item.requestId) ? item.requestId : `restored-capture-${scene}`,
        creationId: snapshotCreationId,
        validated: item.validated !== false
      });
    }
    const candidateSnapshot = nativeCaptureSnapshot(normalizedCaptures, snapshotCreationId);
    if (!candidateSnapshot) throw Error('État natif de prise invalide');
    // Validate the complete snapshot before changing the live controller state.
    const restoredCreationId = saved.creationId || fromUi.creationId || state.creationId || snapshotCreationId || null;
    const wantsLatestResult = saved.restoreLatestResult === true;
    if (wantsLatestResult && (!saved.videoUrl || !safeVideoId(saved.videoId) || saved.renderStatus !== 'ready')) {
      throw Error('Résultat natif incomplet');
    }
    const candidateResult = wantsLatestResult
      ? { creationId: restoredCreationId, videoUrl: saved.videoUrl, videoId: saved.videoId, credits: saved.credits, posterUri: saved.posterUri }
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
      creationId: restoredCreationId
    });
    if (saved.responses && typeof saved.responses === 'object') restoredCanonicalResponses = state.answers = saved.responses;
    captureRecords = candidateSnapshot.accepted;
    provisionalCaptureRecords = candidateSnapshot.provisional;
    persistCaptureState();
    clearPendingCapture();
    // Reprise après fermeture : le modèle en cours reste reconnu comme le même.
    if (saved.templateId && (saved.templateId === selectedTemplateId() || /^BEAUTE-(?:T1-ADAPTE|T2)$/i.test(String(saved.templateId)))) {
      try { sessionStorage.setItem(SELECTED_TEMPLATE_KEY, selectedTemplateId()); } catch (_) {}
    }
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
    const existingResult = sameStoredVideo && hasStoredResult() &&
      pageName() !== 'apercu-gratuit/index.html' && state.screenId !== 's-free-preview';
    state.screenId = existingResult ? 's-result' : 's-free-preview';
    navigate(existingResult ? 'resultat/index.html' : 'apercu-gratuit/index.html');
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
    const provisionalCaptures = Object.values(provisionalCaptureRecords).sort((a, b) => a.scene - b.scene).map(item => ({ ...item }));
    const validatedScenes = captures.filter(item => item.status === 'accepted' && item.validated === true &&
      (!native() || (hasCompleteNativeCaptureAuthority() && nativeCaptureIsAccepted(item.scene, item)))).map(item => item.scene);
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
      validatedScenes,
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
        (result.videoId != null && renderState.renderStatus === 'ready' && result.videoId !== renderState.videoId) ||
        (result.operationId != null && !safeId(result.operationId))) return false;
    if (result.operationId != null) {
      const operation = hostOperationRecords.get(result.operationId);
      if (operation && ((operation.creationId && operation.creationId !== result.creationId) ||
          (operation.videoId && operation.videoId !== result.videoId))) return false;
    }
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

  // === VITRINE_AUDIO_MACHINE_BEGIN ===
  // P0 correctif voix (mission audit complet) — machine à états commune à
  // TOUTES les voix HTMLAudio (accueil, abonnement, présentations, pass,
  // renouvellement, démo, guide de scène, récapitulatif), sans changer aucune
  // interface. Les événements média réels pilotent l'état ; les pages
  // continuent d'afficher leurs propres événements, jamais un état inventé.
  //
  //   IDLE → LOADING → READY → PLAYING → PAUSED → ENDED,  ERROR si échec réel.
  //
  // Règles (vérifiables sur appareil via VitrineAudioDiag, session par session) :
  // - play() est sérialisé par jeton : une tentative supplantée ne peut plus
  //   modifier l'état ni déclencher de reprise.
  // - Une pause explicite de la page (pauseIntent) annule toute reprise
  //   automatique et résout l'attente play() en cours SANS erreur ; jamais de
  //   reprise automatique après une pause utilisateur.
  // - Une erreur transitoire (ABORTED=1 supplanté, NETWORK=2 transport) ou un
  //   stall (aucune progression pendant la lecture) est absorbée en capture,
  //   AVANT les gestionnaires des pages (stopPropagation) : rechargement à la
  //   position conservée, budget borné (2 reprises par épisode), puis pause
  //   propre + propagation si l'échec est réel. Aucune boucle infinie.
  // - Échec réel (DECODE=3, SRC_NOT_SUPPORTED=4, budget épuisé) : l'événement
  //   et le rejet sont propagés aux pages (message existant, réessai possible).
  // - Écran éteint / app en arrière-plan : reprise contrôlée unique au retour
  //   si la voix jouait et n'a jamais été mise en pause par l'utilisateur.
  // - Écran maintenu allumé via le pont natif pendant PLAYING/LOADING.
  if (window.HTMLMediaElement && !window.__vitrineAudioMachineInstalled) {
    window.__vitrineAudioMachineInstalled = true;
    const nativePlay = HTMLMediaElement.prototype.play;
    const nativePause = HTMLMediaElement.prototype.pause;
    const nativeLoad = HTMLMediaElement.prototype.load;
    const states = new WeakMap();
    let sessionSeq = 0;

    function machine(media) {
      let m = states.get(media);
      if (!m) {
        m = { state: 'IDLE', session: 0, token: 0, pauseIntent: false, lastPos: 0, stablePos: 0, systemPaused: false, lastAdvanceWall: 0, recoveries: 0, recovering: false, lastLoggedSecond: -1 };
        states.set(media, m);
      }
      return m;
    }
    function fileOf(media) {
      return (media.currentSrc || media.getAttribute('src') || '').split('/').pop().split('?')[0];
    }
    function diag(m, media, event) {
      try {
        const msg = 's=' + m.session + ' file=' + fileOf(media) + ' ev=' + event + ' state=' + m.state +
          ' t=' + (media.currentTime || 0).toFixed(2) + '/' + (Number.isFinite(media.duration) ? media.duration.toFixed(2) : '?') +
          ' paused=' + media.paused + ' ended=' + media.ended + ' net=' + media.networkState + ' rs=' + media.readyState +
          ' err=' + (media.error ? media.error.code + ':' + media.error.message : 'none');
        console.warn('[VV_AUDIO] ' + msg);
        if (window.VitrineAndroid && typeof window.VitrineAndroid.logAudioDiag === 'function') window.VitrineAndroid.logAudioDiag(msg);
      } catch (_) {}
    }
    function setAwake(on) {
      try { if (window.VitrineAndroid && typeof window.VitrineAndroid.setKeepScreenOn === 'function') window.VitrineAndroid.setKeepScreenOn(on); } catch (_) {}
    }
    // Reprise bornée à la position conservée ; true si une reprise est lancée.
    function recover(m, media, cause) {
      if (m.recovering) return true; // reprise déjà en cours : objectif atteint, pas de second load()
      if (m.recoveries >= 2 || m.pauseIntent) return false;
      m.recoveries++;
      m.recovering = true;
      const pos = Number.isFinite(media.currentTime) && media.currentTime > 0 ? media.currentTime : m.lastPos;
      m.lastPos = pos;
      m.state = 'LOADING';
      diag(m, media, 'recover#' + m.recoveries + ' cause=' + cause + ' resumeAt=' + pos.toFixed(2));
      setAwake(true);
      const token = m.token;
      try { nativeLoad.call(media); } catch (_) { m.recovering = false; return false; }
      // Les pages réagissent à l'événement pause du rechargement en coupant
      // leur propre maintien d'écran : on le réaffirme après leurs handlers.
      setTimeout(() => { if (m.recovering && !m.pauseIntent) setAwake(true); }, 80);
      const onCanPlay = () => {
        media.removeEventListener('canplay', onCanPlay);
        if (token !== m.token || m.pauseIntent) { if (token === m.token) m.recovering = false; return; }
        try { if (pos > 0 && Number.isFinite(media.duration) && media.duration > pos) media.currentTime = pos; } catch (_) {}
        m.lastAdvanceWall = Date.now();
        let p;
        try { p = nativePlay.call(media); } catch (err) { p = Promise.reject(err); }
        Promise.resolve(p).then(
          () => { if (token === m.token) m.recovering = false; },
          () => { if (token === m.token) m.recovering = false; }
        );
        diag(m, media, 'recoverPlay');
      };
      media.addEventListener('canplay', onCanPlay);
      return true;
    }

    HTMLMediaElement.prototype.pause = function () {
      if (this.tagName === 'AUDIO') {
        const m = machine(this);
        m.pauseIntent = true;
        m.token++; // invalide toute tentative play() encore en attente
        m.recovering = false;
      }
      return nativePause.call(this);
    };

    HTMLMediaElement.prototype.play = function () {
      const media = this;
      if (media.tagName !== 'AUDIO') return nativePlay.call(media);
      const m = machine(media);
      m.token++;
      const token = m.token;
      m.pauseIntent = false;
      if (m.state === 'IDLE' || m.state === 'ENDED' || m.state === 'ERROR') {
        m.session = ++sessionSeq;
        m.recoveries = 0;
        m.lastLoggedSecond = -1;
      }
      if (m.state !== 'PLAYING') m.state = 'LOADING';
      m.stablePos = media.currentTime || 0;
      m.systemPaused = false;
      diag(m, media, 'playCall');
      let first;
      try { first = nativePlay.call(media); } catch (err) { return Promise.reject(err); }
      return Promise.resolve(first).catch((err) => {
        if (m.pauseIntent) { diag(m, media, 'playAbortedByUserPause'); return undefined; }
        if (token !== m.token) return undefined; // tentative supplantée : la plus récente pilote l'état
        const code = media.error ? media.error.code : 0;
        diag(m, media, 'playRejected ' + (err && err.name) + ' code=' + code);
        if ((code === 1 || code === 2 || code === 0) && recover(m, media, 'playRejected')) return undefined;
        m.state = 'ERROR';
        diag(m, media, 'fatalPlayError');
        setAwake(false);
        throw err;
      });
    };

    // Erreurs média : classification AVANT les gestionnaires des pages.
    document.addEventListener('error', (event) => {
      const media = event.target;
      if (!media || media.tagName !== 'AUDIO') return;
      const m = machine(media);
      const code = media.error ? media.error.code : -1;
      diag(m, media, 'errorEvent code=' + code);
      if (code === 1 || code === 2) {
        if (recover(m, media, 'errorEvent')) {
          event.stopPropagation();
          event.preventDefault();
          return;
        }
      }
      if (code === -1) return; // artefact sans MediaError : les pages l'ignorent déjà
      m.state = 'ERROR';
      diag(m, media, 'fatalErrorEvent');
      setAwake(false);
    }, true);

    // Transitions d'état pilotées par les événements réels + journalisation.
    ['loadstart', 'emptied', 'loadedmetadata', 'canplay', 'canplaythrough', 'playing', 'play', 'pause', 'ended', 'abort', 'stalled', 'suspend', 'waiting', 'seeking', 'seeked'].forEach((type) => {
      document.addEventListener(type, (event) => {
        const media = event.target;
        if (!media || media.tagName !== 'AUDIO') return;
        const m = machine(media);
        if (type === 'play' || type === 'playing') {
          m.state = 'PLAYING';
          m.systemPaused = false;
          m.lastAdvanceWall = Date.now();
          m.lastPos = media.currentTime || 0;
          setAwake(true);
        } else if (type === 'canplay') {
          if (m.state === 'LOADING') m.state = 'READY';
        } else if (type === 'pause') {
          if (!m.recovering) {
            const prevState = m.state;
            if (prevState !== 'ERROR') m.state = 'PAUSED';
            setAwake(false);
            // Pause non demandée par la page (écran éteint, app en arrière-plan,
            // interruption système) : candidate à une reprise contrôlée au retour.
            if (!m.pauseIntent && !media.ended && (prevState === 'PLAYING' || prevState === 'READY')) m.systemPaused = true;
          }
        } else if (type === 'ended') {
          m.state = 'ENDED';
          m.recoveries = 0;
          m.systemPaused = false;
          setAwake(false);
        } else if (type === 'seeked') {
          m.lastPos = media.currentTime || 0;
          m.lastAdvanceWall = Date.now();
        }
        diag(m, media, type);
      }, true);
    });

    // Progression + journalisation bornée (~1 ligne / 5 s de média).
    document.addEventListener('timeupdate', (event) => {
      const media = event.target;
      if (!media || media.tagName !== 'AUDIO') return;
      const m = machine(media);
      if (media.currentTime > m.lastPos) { m.lastPos = media.currentTime; m.lastAdvanceWall = Date.now(); }
      const whole = Math.floor(media.currentTime || 0);
      if (m.state === 'PLAYING' && whole % 5 === 0 && whole !== m.lastLoggedSecond) {
        m.lastLoggedSecond = whole;
        diag(m, media, 'timeupdate~' + whole + 's');
      }
    }, true);

    // Cycle de vie page : reprise contrôlée unique après arrière-plan/écran.
    document.addEventListener('visibilitychange', () => {
      document.querySelectorAll('audio').forEach((media) => {
        const m = machine(media);
        diag(m, media, document.hidden ? 'visibilityHidden' : 'visibilityVisible');
        if (!document.hidden && m.systemPaused && !m.pauseIntent && media.paused && !media.ended) {
          m.systemPaused = false;
          let p;
          try { p = nativePlay.call(media); } catch (_) { p = Promise.reject(new Error('resume throw')); }
          Promise.resolve(p).catch(() => { recover(m, media, 'visibilityResume'); });
        }
      });
    });

    // Watchdog anti-stall : aucune progression pendant PLAYING = pipeline
    // bloqué (réseau/transport) sans événement — reprise bornée ou ERROR.
    setInterval(() => {
      try {
        document.querySelectorAll('audio').forEach((media) => {
          const m = states.get(media);
          if (!m || m.state !== 'PLAYING' || m.pauseIntent || m.recovering) return;
          if (media.paused || media.ended) return;
          const now = Date.now();
          if (media.currentTime > m.lastPos + 0.05) {
            m.lastPos = media.currentTime; m.lastAdvanceWall = now;
            if (media.currentTime > m.stablePos + 2.0) { m.stablePos = media.currentTime; m.recoveries = 0; }
            return;
          }
          if (now - m.lastAdvanceWall > 3000) {
            diag(m, media, 'stallWatchdog');
            if (!recover(m, media, 'stall')) {
              m.state = 'ERROR';
              diag(m, media, 'fatalStall');
              try { nativePause.call(media); } catch (_) {}
              setAwake(false);
              m.lastAdvanceWall = now;
            }
          }
        });
      } catch (_) {}
    }, 500);
  }
  // === VITRINE_AUDIO_MACHINE_END ===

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
      window.setTimeout(resumePendingRenderIfNeeded, 0);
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
    // Retour depuis la caméra de la scène 1 : RETOUR CONSOMMÉ. Aucune
    // navigation vers le guide ou vers une scène précédente, aucune suppression
    // de prise inventée. La scène reste à filmer ; la sortie se fait par le seul
    // circuit Sandbox (QUITTER, où la Sandbox le prévoit).
    exitSceneJourney: () => {
      hostPending.capture = null;
      showStatus(state.language === 'en' ? 'Back is blocked on this screen.' : 'Le retour est bloqué sur cet écran.');
      return false;
    },
    exitToTemplates,
    // Échec honnête d'un abandon : le nettoyage natif n'est pas confirmé.
    // On ne navigue PAS vers les modèles ; l'état de création reste récupérable
    // et le commerçant voit un message explicite.
    showQuitCleanupFailed: () => {
      showStatus(state.language === 'en'
        ? 'The previous creation could not be fully deleted. Your takes are kept; the session is recoverable.'
        : 'La création précédente n’a pas pu être entièrement supprimée. Tes prises sont conservées ; la session est récupérable.');
      return false;
    },
    // Parcours de simulation TEST_ONLY « Fin d'abonnement » : navigation vers
    // l'écran FIN ABONNEMENT réel de la Sandbox. Déclenchée UNIQUEMENT par le
    // natif après vérification du marqueur de build candidate.
    navigateExpireSimulation: () => {
      navigate('etapes/index.html', { ecran: 'expire' });
      return true;
    },
    // L'hôte pousse son identité de création à chaque (re)chargement de page :
    // le web adopte toujours l'identifiant natif (autorité unique).
    adoptCreationId: value => {
      const candidate = String(value || '');
      if (!safeCreationId(candidate)) return false;
      if (state.creationId !== candidate) { state.creationId = candidate; persistState(); }
      return true;
    },
    goToSceneGuide: sceneIndex => {
      if (pendingTemplate) keepCurrentJourney();
      // Ce callback vient du natif après la revue. Ne jamais marquer les prises
      // comme validées à partir de leur présence dans sessionStorage.
      reconcileNativeGuideReturn(sceneIndex);
      state.scene = Math.max(0, Math.min(3, Number(sceneIndex) || 0));
      persistCaptureState();
      navigate('scenes/guide.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: state.scene + 1 });
    },
    // D5 — l'hôte Android renvoie vers la prévisualisation Sandbox après une
    // prise CameraX : la page s'affiche, puis applyPendingReviewCapture fournit
    // la vidéo via vitrineReview.setCapture (provisoire, jamais validée ici).
    goToScenePreview: sceneIndex => {
      const s = Math.max(0, Math.min(3, Number(sceneIndex) || 0));
      state.scene = s;
      persistCaptureState();
      persistState();
      persistUiCheckpoint();
      navigate('previsualisation/vue.html', { format: state.format, specialite: state.sector === 'beaute' ? state.specialty : undefined, scene: s + 1 });
    },
    // Échec d'acceptation native : on reste sur la maquette, boutons réactivés,
    // la prise reste provisoire. Aucun message de validation inventé.
    reviewAcceptFailed: () => {
      try { if (window.vitrineReview && typeof window.vitrineReview.setCapturePending === 'function') window.vitrineReview.setCapturePending(false); } catch (_) {}
      showStatus(state.language === 'en' ? 'The scene could not be confirmed. Your takes are kept; try again.' : 'La scène n\u2019a pas pu être validée. Tes prises sont conservées ; réessaie.');
    },
    setBeautyCaptureComplete: () => {
      if (!prepareCapturesForRender() || !renderPayload()) {
        showStatus(state.language === 'en' ? 'The four scenes are not accepted yet.' : 'Les quatre scènes ne sont pas encore acceptées.');
        return false;
      }
      navigate('resultat/index.html');
      return true;
    },
    resetSessionToBlank: screen => {
      const restarting = pendingRestart;
      pendingRestart = false;
      if (restarting) return exitToTemplates(false);
      resetCreationState();
      if (screen === 's-result') {
        navigate('resultat/index.html');
      } else if (screen === 's-sector') {
        // V18 — retour à la sélection des secteurs (parcours?ecran=secteurs),
        // point d'entrée du parcours de création actif (pas l'accueil s-intro).
        navigate('parcours/index.html', { ecran: 'secteurs' });
      } else {
        navigate('etapes/index.html', { ecran: 'accueil' });
      }
    },
    // Bouton Retour de la maquette et retour Android : un seul gestionnaire.
    handleAndroidBack: () => handleBack()
  };

  // The supplied free-preview document deliberately has no navigation handler.
  // Keep its OK button in the V17 controller so the saved render is reused.
  function openFreePreviewResult() {
    if (pageName() !== 'apercu-gratuit/index.html') return false;
    if (hasNative('showNativeFinalPlayer') && callNative('showNativeFinalPlayer') === true) return true;
    const query = new URLSearchParams(location.search);
    if (query.get('demo') === '1') {
      navigate('resultat/apercu.html', {
        demo: '1', lang: state.language,
        mode: query.get('mode') || 'credits', credits: query.get('credits') || '0'
      });
      return true;
    }
    state.screenId = 's-result';
    navigate('resultat/index.html', { lang: state.language });
    return true;
  }

  document.addEventListener('click', event => {
    const button = event.target?.closest?.('#ok-voir-video');
    if (!button || pageName() !== 'apercu-gratuit/index.html') return;
    event.preventDefault();
    event.stopImmediatePropagation();
    openFreePreviewResult();
  }, true);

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
  applyPendingReviewCapture();
  if (nativeRestoreComplete) window.setTimeout(resumePendingRenderIfNeeded, 0);
  callNative('onWebReady');
})();
