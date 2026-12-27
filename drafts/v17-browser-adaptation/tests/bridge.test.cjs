'use strict';

/*
 * Tests du pont du brouillon V17, pas un test du moteur Android.
 * Les callbacks receiveCapture/receiveRender sont des doublures JSDOM : aucun
 * CameraX, Media3, MP4 ou parcours téléphone n'est exécuté par ce fichier.
 */
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const draftRoot = path.resolve(__dirname, '..');
const repoRoot = path.resolve(__dirname, '..', '..', '..');
const app = path.join(draftRoot, 'app');
const official = path.join(repoRoot, 'vitrine-video-app/src/main/assets/mockup/v17');
const origin = 'https://appassets.vitrinevideo.local/mockup/v17/';
const creationId = '11111111-2222-4333-8444-555555555555';
const answers = { nom: 'Awa', produit: 'Salon', prix: '100', accroche: 'Bonjour', quartier: 'Cotonou', whatsapp: '123456' };
const wait = ms => new Promise(resolve => setTimeout(resolve, ms));
const openDoms = [];

const bridgeSource = fs.readFileSync(path.join(app, 'android-v17-bridge.js'), 'utf8');
// JSDOM ne navigue pas comme WebView. Seules les navigations sont capturées ;
// le code du pont testé reste celui du brouillon, sans implémentation de moteur.
const bridgeForDom = bridgeSource.replace(/location\.replace\((target|targetUrl)\)/g, 'window.__went.push($1)');
const loadingHtml = fs.readFileSync(path.join(app, 'suite/index.html'), 'utf8')
  .replace(/<script\b[^>]*>[\s\S]*?<\/script>/gi, '');

function sha256(file) {
  return crypto.createHash('sha256').update(fs.readFileSync(file)).digest('hex');
}

function dumpSession(window) {
  return Object.fromEntries(Object.keys(window.sessionStorage).map(key => [key, window.sessionStorage.getItem(key)]));
}

function openLoading(session = {}, options = {}) {
  const errors = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => errors.push(error.message));
  virtualConsole.on('error', (...args) => errors.push(args.join(' ')));
  const dom = new JSDOM(loadingHtml, {
    url: origin + 'suite/index.html?ecran=chargement&format=t1&lang=fr',
    runScripts: 'outside-only',
    pretendToBeVisual: true,
    virtualConsole,
  });
  openDoms.push(dom);
  const window = dom.window;
  window.__went = [];
  window.__VITRINE_RENDER_WATCHDOG_MS__ = options.watchdogMs ?? 20;
  const initialSession = {
    'vitrine-lot17-state': {
      language: 'fr', sector: 'commerce', format: 't1', scene: 4,
      creationId: null, answers,
    },
    ...session,
  };
  Object.entries(initialSession).forEach(([key, value]) => {
    window.sessionStorage.setItem(key, typeof value === 'string' ? value : JSON.stringify(value));
  });
  const requests = [];
  const reviews = [];
  window.VitrineAndroid = {
    handleHostRequest(raw) { requests.push(JSON.parse(raw)); },
    getSavedResponsesJson() { return JSON.stringify(answers); },
    openSceneReview(scene) { reviews.push(scene); },
    getCreationId() { return window.vitrineParcours.getState().creationId; },
  };
  ['suite/questions-v10.js', 'suite/devise.js', 'suite/suite.js'].forEach(file => {
    window.eval(fs.readFileSync(path.join(app, file), 'utf8'));
  });
  window.eval(bridgeForDom);
  return { dom, window, requests, reviews, errors };
}

function feedFourCaptures(window, prefix = 'capture') {
  for (let scene = 1; scene <= 4; scene += 1) {
    const requestId = window.vitrineParcours.requestCapture(scene);
    assert.ok(requestId, `capture ${scene} doit avoir un identifiant`);
    assert.equal(window.vitrineParcours.receiveCapture({
      requestId,
      creationId,
      scene,
      status: 'success',
      videoId: `${prefix}-${scene}`,
      videoUri: `content://captures/${prefix}-${scene}.mp4`,
    }), true);
  }
}

function renderRequests(requests) {
  return requests.filter(request => request.action === 'render.prepare');
}

function pendingSession() {
  const first = openLoading({}, { watchdogMs: 1000 });
  feedFourCaptures(first.window, 'reload');
  const requestId = first.window.vitrineParcours.requestRender();
  assert.ok(requestId);
  assert.equal(first.window.vitrineParcours.receiveRender({
    requestId,
    creationId,
    renderStatus: 'rendering',
    progress: 50,
  }), true);
  const session = dumpSession(first.window);
  const stored = JSON.parse(session['vitrine-lot17-pending-render']);
  assert.equal(stored.renderStatus, 'rendering');
  assert.equal(stored.request.requestId, requestId);
  assert.equal(stored.request.scenes.length, 4);
  first.dom.window.close();
  return { session, requestId };
}

async function testErrorWatchdogAndRetry() {
  const test = openLoading({}, { watchdogMs: 15 });
  const { window, requests, errors } = test;
  feedFourCaptures(window, 'error');
  const requestId = window.vitrineParcours.requestRender();
  assert.ok(requestId);
  assert.equal(renderRequests(requests).length, 1);
  assert.equal(window.vitrineParcours.receiveRender({
    requestId,
    creationId,
    renderStatus: 'rendering',
    progress: 42,
  }), true);
  assert.equal(window.document.querySelector('.ring-value').textContent, '42 %');
  await wait(45);
  let panel = window.document.querySelector('#vv-render-recovery');
  assert.ok(panel, 'un retard de réponse doit devenir visible');
  assert.equal(panel.dataset.renderRecovery, 'pending');
  assert.equal(window.vitrineParcours.getState().renderStatus, 'rendering', 'le délai ne devient pas une erreur Media3');

  // Vérifier la requête ne doit pas créer un second montage ni changer son ID.
  panel.querySelector('[data-render-recovery-action="retry"]').click();
  assert.equal(renderRequests(requests).length, 2);
  assert.equal(renderRequests(requests).at(-1).payload.requestId, requestId);

  assert.equal(window.vitrineParcours.receiveRender({
    requestId,
    creationId,
    renderStatus: 'error',
    errorMessage: 'native test failure',
  }), true);
  panel = window.document.querySelector('#vv-render-recovery');
  assert.ok(panel);
  assert.equal(panel.dataset.renderRecovery, 'error');
  assert.match(panel.textContent, /4 scènes sont conservées/);
  assert.equal(window.vitrineParcours.getState().captures.length, 4);
  assert.equal(window.vitrineParcours.getState().answers.nom, answers.nom);
  const storedError = JSON.parse(window.sessionStorage.getItem('vitrine-lot17-pending-render'));
  assert.equal(storedError.renderStatus, 'error');
  assert.equal(storedError.request.requestId, requestId, 'la charge utile reste disponible après erreur');

  // Une erreur confirmée autorise un nouvel essai avec un nouvel identifiant.
  panel.querySelector('[data-render-recovery-action="retry"]').click();
  const retry = renderRequests(requests).at(-1);
  assert.notEqual(retry.payload.requestId, requestId);
  assert.equal(window.vitrineParcours.getState().captures.length, 4);
  assert.equal(window.vitrineParcours.receiveRender({
    requestId: retry.payload.requestId,
    creationId,
    renderStatus: 'ready',
    videoId: 'final-test-video',
    videoUri: 'content://exports/final-test-video.mp4',
    duration: 12,
    aspectRatio: '9:16',
  }), true);
  assert.equal(window.vitrineParcours.getState().renderStatus, 'ready');
  assert.equal(JSON.parse(window.sessionStorage.getItem('vitrine-lot17-result')).videoId, 'final-test-video');
  assert.equal(window.document.querySelector('#vv-render-recovery'), null);
  assert.ok(window.__went.some(url => url.includes('resultat/index.html')));
  assert.deepEqual(errors, []);
  test.dom.window.close();
}

async function testReloadReplaysSameRequest() {
  const { session, requestId } = pendingSession();
  const test = openLoading(session, { watchdogMs: 1000 });
  const { window, requests } = test;
  assert.equal(window.vitrineParcours.getState().renderStatus, 'rendering');
  assert.equal(renderRequests(requests).length, 0, 'la restauration ne doit pas dupliquer avant le callback natif');
  window.VitrineNativeCallback.markNativeRestoreComplete();
  assert.equal(renderRequests(requests).length, 1);
  const replay = renderRequests(requests)[0];
  assert.equal(replay.payload.requestId, requestId, 'le requestId doit être conservé après rechargement');
  assert.deepEqual(replay.payload.scenes.map(item => item.scene), [1, 2, 3, 4]);
  assert.equal(window.vitrineParcours.receiveRender({
    requestId,
    creationId,
    renderStatus: 'ready',
    videoId: 'replayed-final-video',
    videoUri: 'content://exports/replayed-final-video.mp4',
  }), true, 'la réponse terminale rejouée doit être acceptée');
  assert.equal(window.vitrineParcours.getState().renderStatus, 'ready');
  assert.equal(JSON.parse(window.sessionStorage.getItem('vitrine-lot17-result')).videoId, 'replayed-final-video');
  assert.deepEqual(test.errors, []);
  test.dom.window.close();
}

async function testPendingReviewKeepsRequestCorrelation() {
  const test = openLoading({}, { watchdogMs: 15 });
  const { window, requests, errors } = test;
  feedFourCaptures(window, 'review-pending');
  const requestId = window.vitrineParcours.requestRender();
  assert.ok(requestId);
  assert.equal(window.vitrineParcours.receiveRender({
    requestId, creationId, renderStatus: 'rendering', progress: 42,
  }), true);
  await wait(30);
  const panel = window.document.querySelector('#vv-render-recovery');
  assert.ok(panel);
  assert.equal(panel.dataset.renderRecovery, 'pending');
  panel.querySelector('[data-render-recovery-action="review"]').click();
  assert.equal(window.vitrineParcours.getState().captures.length, 4);
  assert.deepEqual(test.reviews, [3]);
  window.VitrineNativeCallback.markNativeRestoreComplete();
  assert.equal(renderRequests(requests).length, 2, 'le retour doit permettre une reprise corrélée');
  assert.equal(renderRequests(requests).at(-1).payload.requestId, requestId);
  assert.deepEqual(errors, []);
  test.dom.window.close();
}

async function testRestoredErrorKeepsRecovery() {
  const first = openLoading({}, { watchdogMs: 1000 });
  feedFourCaptures(first.window, 'restored-error');
  const requestId = first.window.vitrineParcours.requestRender();
  assert.equal(first.window.vitrineParcours.receiveRender({
    requestId,
    creationId,
    renderStatus: 'error',
    errorMessage: 'preserved failure',
  }), true);
  const session = dumpSession(first.window);
  first.dom.window.close();

  const test = openLoading(session, { watchdogMs: 1000 });
  const { window, requests, reviews } = test;
  assert.equal(window.vitrineParcours.getState().renderStatus, 'error');
  assert.equal(window.vitrineParcours.getState().captures.length, 4);
  assert.ok(window.document.querySelector('#vv-render-recovery'));
  assert.equal(renderRequests(requests).length, 0, 'une erreur restaurée ne doit pas être rejouée automatiquement');
  const reviewButton = window.document.querySelector('[data-render-recovery-action="review"]');
  assert.ok(reviewButton);
  reviewButton.click();
  assert.deepEqual(reviews, [3]);
  assert.equal(window.vitrineParcours.getState().captures.length, 4);
  assert.deepEqual(test.errors, []);
  test.dom.window.close();
}

function testAssetManifest() {
  const manifest = fs.readFileSync(path.join(draftRoot, 'SOURCE_MANIFEST.sha256'), 'utf8')
    .trim().split('\n').map(line => line.split(/\s+/, 2));
  assert.equal(manifest.length, 458);
  for (const [expected, relative] of manifest) {
    const sourceFile = path.join(official, relative);
    const draftFile = path.join(app, relative);
    assert.ok(fs.existsSync(sourceFile), `source manquante: ${relative}`);
    assert.ok(fs.existsSync(draftFile), `asset du brouillon manquant: ${relative}`);
    assert.equal(sha256(sourceFile), expected, `source modifiée: ${relative}`);
    if (relative === 'android-v17-bridge.js') {
      assert.equal(sha256(path.join(app, 'android-v17-bridge.original.js')), expected,
        'la copie du pont officiel doit être byte-for-byte identique');
      assert.notEqual(sha256(draftFile), expected, 'le pont adapté doit être distinct de l’original');
    } else {
      assert.equal(sha256(draftFile), expected, `asset ou référence modifié: ${relative}`);
    }
  }
}

async function testNativeCreationIdChangeKeepsCaptures() {
  const test = openLoading({}, { watchdogMs: 1000 });
  const { window, errors } = test;
  feedFourCaptures(window, 'identity-change');
  const before = window.vitrineParcours.getState();
  const requestId = window.vitrineParcours.requestRender();
  assert.ok(requestId);
  const rotatedId = '99999999-8888-4777-8666-555555555555';
  // SessionLifecycleManager.onRenderSucceededAndVerified change creationId après
  // Media3/PostRenderVerifier ; sendHostRenderReady porte alors ce nouvel ID.
  assert.equal(window.vitrineParcours.receiveRender({
    requestId,
    creationId: rotatedId,
    renderStatus: 'ready',
    videoId: 'rotated-final-video',
    videoUri: 'content://exports/rotated-final-video.mp4',
  }), true, 'le résultat natif d’une création vérifiée doit être accepté');
  const after = window.vitrineParcours.getState();
  assert.equal(after.creationId, rotatedId);
  assert.equal(after.captures.length, 4, 'la rotation d’identité ne doit pas effacer les prises');
  assert.ok(after.captures.every(item => item.creationId === rotatedId));
  assert.equal(JSON.parse(window.sessionStorage.getItem('vitrine-lot17-state')).creationId, rotatedId);
  assert.equal(JSON.parse(window.sessionStorage.getItem('vitrine-lot17-result')).creationId, rotatedId);
  // Android appelle aussi showFinalResult après la réponse du pont.
  assert.equal(window.VitrineNativeCallback.showFinalResult(JSON.stringify({
    requestId,
    creationId: rotatedId,
    videoId: 'rotated-final-video',
    videoUri: 'content://exports/rotated-final-video.mp4',
  })), true);
  const session = dumpSession(window);
  assert.deepEqual(errors, []);
  test.dom.window.close();

  const restored = openLoading(session, { watchdogMs: 1000 });
  assert.equal(restored.window.vitrineParcours.getState().creationId, rotatedId);
  assert.equal(restored.window.vitrineParcours.getState().captures.length, 4,
    'les références alignées sur le nouvel ID doivent survivre au rechargement');
  assert.equal(restored.window.vitrineParcours.getState().renderStatus, 'ready');
  assert.deepEqual(restored.errors, []);
  restored.dom.window.close();
}

function testNativeReplayContractIsPresent() {
  const kotlin = fs.readFileSync(path.join(repoRoot, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt'), 'utf8');
  const replay = kotlin.indexOf('if (replayHostTerminal(requestId, "receiveRender")) return');
  const active = kotlin.indexOf('val active = hostRenderRequestId', replay);
  assert.ok(replay >= 0 && active > replay,
    'Android doit rejouer le terminal avant de vérifier un rendu actif');
}

(async () => {
  testAssetManifest();
  console.log('PASS intégrité: 458 sources et assets du brouillon, pont officiel copié sans changement');
  testNativeReplayContractIsPresent();
  console.log('PASS contrat natif statique: rejeu du terminal avant le contrôle du rendu actif');
  await testErrorWatchdogAndRetry();
  console.log('PASS pont JSDOM: délai visible, même requestId à la vérification, erreur conservée, nouvel essai et résultat simulé');
  await testReloadReplaysSameRequest();
  console.log('PASS pont JSDOM: rechargement WebView et rejeu du requestId avec les quatre prises');
  await testNativeCreationIdChangeKeepsCaptures();
  console.log('PASS pont JSDOM: changement natif de creationId conserve les quatre prises et persiste l’identité');
  await testPendingReviewKeepsRequestCorrelation();
  console.log('PASS pont JSDOM: retour à la revue pendant une attente conserve le requestId à reprise');
  await testRestoredErrorKeepsRecovery();
  console.log('PASS pont JSDOM: erreur restaurée et retour à la scène 4 sans effacement');
  console.log('LIMITES: doublures JSDOM uniquement; aucun CameraX, Media3, build Android, téléphone ou MP4 réel validé.');
})().catch(error => {
  console.error(error.stack || error);
  process.exitCode = 1;
}).finally(() => {
  for (const dom of openDoms) {
    try { dom.window.close(); } catch (_) {}
  }
});
