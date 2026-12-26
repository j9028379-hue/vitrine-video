#!/usr/bin/env node
/* Contrat de frontière V17 : CameraX provisional -> acceptation native exacte. */
'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const root = path.resolve(__dirname, '..');
const bridgePath = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js');
const bridge = fs.readFileSync(bridgePath, 'utf8')
  .replace(/location\.replace\((targetUrl|target)\)/g, 'window.__went.push($1)');
const ORIGIN = 'https://appassets.vitrinevideo.local/mockup/v17/';
const CREATION = '11111111-1111-4111-8111-111111111111';
const BASE_STATE = {
  language: 'fr', sector: 'commerce', format: 't1', scene: 1,
  creationId: CREATION, answers: { nom: 'Test' },
};

function emptyNativeState() {
  return Array.from({ length: 4 }, () => ({ accepted: null, pending: null }));
}

function openHarness({ session = {}, nativeState = emptyNativeState(), native = true, makeNative = null } = {}) {
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', () => {});
  const dom = new JSDOM('<!doctype html><html><head></head><body><main></main></body></html>', {
    url: ORIGIN + 'scenes/guide.html?format=t1&scene=1&lang=fr',
    runScripts: 'outside-only', pretendToBeVisual: true, virtualConsole,
  });
  const w = dom.window;
  w.__went = [];
  const base = { 'vitrine-lot17-state': BASE_STATE, ...session };
  Object.entries(base).forEach(([key, value]) => {
    w.sessionStorage.setItem(key, typeof value === 'string' ? value : JSON.stringify(value));
  });
  const requests = [];
  if (native) {
    const api = {
      hasValidatedScene: index => Boolean(nativeState[index].accepted),
      getValidatedSceneVideoId: index => nativeState[index].accepted || null,
      hasPendingScene: index => Boolean(nativeState[index].pending),
      getReviewableSceneVideoId: index => (nativeState[index].pending || nativeState[index].accepted) || null,
      isAllScenesValidated: () => nativeState.every(item => Boolean(item.accepted)),
      handleHostRequest: raw => requests.push(JSON.parse(raw)),
    };
    w.VitrineAndroid = makeNative ? makeNative(nativeState, requests, api) : api;
  }
  w.eval(bridge);
  return { dom, w, requests, nativeState, native };
}

function dump(h) {
  return Object.fromEntries(Object.keys(h.w.sessionStorage).map(key => [key, h.w.sessionStorage.getItem(key)]));
}

function film(h, scene, videoId = `capture-${scene}`) {
  const requestId = h.w.vitrineParcours.requestCapture(scene);
  assert.ok(requestId, `camera.open scene ${scene}`);
  // Le natif enregistre la prise avant d'appeler receiveCapture.
  h.nativeState[scene - 1].pending = videoId;
  const creationId = h.w.vitrineParcours.getState().creationId || CREATION;
  assert.equal(h.w.vitrineParcours.receiveCapture({
    requestId, creationId, scene, status: 'success', videoId,
    videoUri: `content://com.vitrinevideo.app/captures/${scene}.mp4`,
  }), true);
  assert.equal(h.w.vitrineParcours.getState().validatedScenes.includes(scene), false,
    'CameraX completion is not native acceptance');
  assert.ok(h.w.vitrineParcours.getState().provisionalCaptures.some(item => item.scene === scene));
  return { requestId, videoId };
}

function accept(h, scene, videoId) {
  h.nativeState[scene - 1].accepted = videoId;
  h.nativeState[scene - 1].pending = null;
  if (scene < 4) h.w.VitrineNativeCallback.goToSceneGuide(scene);
}

function acceptThroughFourth(h) {
  for (let scene = 1; scene <= 4; scene += 1) {
    const take = film(h, scene);
    accept(h, scene, take.videoId);
  }
  // Le dernier accept natif appelle requestRender(true), pas goToSceneGuide.
  assert.ok(h.w.vitrineParcours.requestRender(true));
}

// 1. Les quatre prises restent provisoires jusqu'à leur acceptation native exacte.
{
  const h = openHarness();
  for (let scene = 1; scene <= 4; scene += 1) {
    const take = film(h, scene);
    if (scene === 1) assert.equal(h.w.vitrineParcours.requestRender(), null);
    accept(h, scene, take.videoId);
  }
  assert.ok(h.w.vitrineParcours.requestRender(true));
  const render = h.requests.find(request => request.action === 'render.prepare');
  assert.ok(render);
  assert.deepEqual(render.payload.scenes.map(item => item.videoId), [
    'capture-1', 'capture-2', 'capture-3', 'capture-4',
  ]);
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().validatedScenes), [1, 2, 3, 4]);
  h.dom.window.close();
}

// 2. Un booléen natif ne suffit pas : un autre videoId ne doit pas être promu.
{
  const h = openHarness();
  film(h, 1);
  h.nativeState[0].accepted = 'another-native-take';
  h.nativeState[0].pending = null;
  assert.equal(h.w.vitrineParcours.requestRender(true), null);
  assert.equal(h.w.vitrineParcours.requestCapture(2), null,
    'a different native videoId cannot open the next scene');
  assert.equal(h.requests.some(request => request.action === 'render.prepare'), false);
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().validatedScenes), []);
  h.dom.window.close();
}

// 2 bis. Une interface native partielle est inconnue, jamais un fallback navigateur.
{
  const legacy = {
    version: 1,
    captures: [{
      requestId: 'legacy-S1', creationId: CREATION, scene: 1, validated: true,
      videoId: 'capture-1', videoUri: ORIGIN + 'captures/1.mp4',
    }],
  };
  const h = openHarness({
    session: { 'vitrine-lot17-capture-refs-v1': legacy },
    makeNative: (state, requests) => ({
      hasValidatedScene: () => true,
      handleHostRequest: raw => requests.push(JSON.parse(raw)),
    }),
  });
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().validatedScenes), []);
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().captures), []);
  assert.equal(h.w.vitrineParcours.requestCapture(2), null);
  assert.equal(h.w.vitrineParcours.requestRender(true), null);
  assert.equal(h.requests.some(request => request.action === 'render.prepare'), false);
  h.dom.window.close();
}

// 3. Reprendre une prise après Refaire ne touche pas aux autres scènes.
{
  const h = openHarness();
  acceptThroughFourth(h);
  h.w.vitrineParcours.invalidateCapture(2);
  h.nativeState[1] = { accepted: null, pending: null };
  const retake = film(h, 2, 'retake-2');
  assert.equal(h.w.vitrineParcours.requestRender(true), null,
    'a pending retake blocks editing');
  accept(h, 2, retake.videoId);
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().validatedScenes), [1, 2, 3, 4]);
  h.dom.window.close();
}

// 4. La snapshot Web est relue avec l'autorité native, y compris après un démarrage
// où le natif n'a pas encore été relu.
{
  const first = openHarness();
  const take = film(first, 1);
  accept(first, 1, take.videoId);
  const saved = dump(first);
  first.dom.window.close();

  const restoredNative = emptyNativeState();
  restoredNative[0].accepted = take.videoId;
  const restored = openHarness({ session: saved, nativeState: restoredNative });
  assert.deepEqual(Array.from(restored.w.vitrineParcours.getState().validatedScenes), [1]);
  restored.dom.window.close();

  const early = openHarness({ session: saved, nativeState: emptyNativeState() });
  assert.ok(early.w.sessionStorage.getItem('vitrine-lot17-capture-state'),
    'startup must not erase the persisted snapshot');
  early.nativeState[0].accepted = take.videoId;
  early.w.VitrineNativeCallback.goToSceneGuide(1);
  assert.deepEqual(Array.from(early.w.vitrineParcours.getState().validatedScenes), [1]);
  early.dom.window.close();
}

// 4 bis. Le snapshot réellement envoyé par MainActivity distingue acceptée et en revue.
{
  const nativeState = emptyNativeState();
  nativeState[0].accepted = 'native-accepted-1';
  nativeState[1].pending = 'native-pending-2';
  const h = openHarness({ nativeState });
  const payload = {
    protocolVersion: 1, screenId: 's-capture', creationId: CREATION,
    templateId: 'COMMERCE-T1', sceneIndex: 0, responses: { nom: 'Test' },
    validatedCaptures: [
      { requestId: 'restored-S1', creationId: CREATION, scene: 1, validated: true,
        videoId: 'native-accepted-1', videoUri: ORIGIN + 'captures/1.mp4' },
      { requestId: 'restored-S2', creationId: CREATION, scene: 2, validated: false,
        videoId: 'native-pending-2', videoUri: ORIGIN + 'captures/2.mp4' },
    ],
  };
  assert.ok(h.w.VitrineNativeCallback.restoreSessionUi(JSON.stringify(payload)));
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().validatedScenes), [1]);
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().provisionalCaptures, item => item.scene), [2]);
  h.dom.window.close();
}

// 4 ter. Une snapshot de reprise ne peut pas mélanger deux créations ou dupliquer une scène.
{
  const capture = (videoId, creationId = CREATION) => ({
    requestId: `restored-${videoId}`, creationId, scene: 1, validated: true,
    videoId, videoUri: ORIGIN + 'captures/1.mp4',
  });
  const nativeState = emptyNativeState();
  nativeState[0].accepted = 'capture-1';
  const duplicate = {
    version: 1, creationId: CREATION,
    accepted: [capture('another-take'), capture('capture-1')], provisional: [],
  };
  const h = openHarness({ session: { 'vitrine-lot17-capture-state': duplicate }, nativeState });
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().captures), []);
  assert.ok(h.w.sessionStorage.getItem('vitrine-lot17-capture-state'));
  h.dom.window.close();

  const otherCreation = '22222222-2222-4222-8222-222222222222';
  const mixed = {
    version: 1, creationId: CREATION,
    accepted: [capture('capture-1', otherCreation)], provisional: [],
  };
  const other = openHarness({ session: { 'vitrine-lot17-capture-state': mixed }, nativeState });
  assert.deepEqual(Array.from(other.w.vitrineParcours.getState().captures), []);
  assert.ok(other.w.sessionStorage.getItem('vitrine-lot17-capture-state'));
  other.dom.window.close();
}

// 5. Une lecture native inconnue bloque le montage sans effacer la prise.
{
  const h = openHarness();
  h.w.VitrineAndroid.getReviewableSceneVideoId = () => { throw new Error('native not ready'); };
  film(h, 1);
  assert.equal(h.w.vitrineParcours.requestRender(true), null);
  assert.equal(h.requests.some(request => request.action === 'render.prepare'), false);
  assert.ok(h.w.sessionStorage.getItem('vitrine-lot17-capture-state'));
  h.dom.window.close();
}

// 6. La maquette hors Android conserve son parcours de prévisualisation.
{
  const h = openHarness({ native: false });
  for (let scene = 1; scene <= 4; scene += 1) film(h, scene);
  assert.ok(h.w.vitrineParcours.requestRender());
  assert.deepEqual(Array.from(h.w.vitrineParcours.getState().validatedScenes), [1, 2, 3, 4]);
  h.dom.window.close();
}

// Contrôle source du parcours natif réellement livré. Les anciennes méthodes
// d'un MainActivity mono-écran ne sont pas des surfaces de l'APK V17 : la revue
// et CameraX sont dans CaptureActivity, et la corrélation Web reste dans
// DeliveryMainActivity. Ce contrôle statique ne remplace pas un test device.
const captureMain = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/java/com/vitrinevideo/delivery/CaptureActivity.java'), 'utf8');
const deliveryMain = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java'), 'utf8');
const retakeStart = captureMain.indexOf('private void onRetakeCurrentScene()');
const retakeEnd = captureMain.indexOf('private void prepareScene()', retakeStart);
const retakeBody = captureMain.slice(retakeStart, retakeEnd);
assert.ok(retakeStart >= 0 && retakeEnd > retakeStart);
assert.ok(retakeBody.includes('sessionManager.retakeScene(activeSceneIndex)'));
assert.ok(retakeBody.includes('retakeRequested = true'));
assert.ok(retakeBody.includes('returnToSceneGuide(activeSceneIndex)'));
const reopenStart = captureMain.indexOf('private void openSceneCamera(int sceneIndex)');
const reopenEnd = captureMain.indexOf('private void bindCameraPreview()', reopenStart);
const reopenBody = captureMain.slice(reopenStart, reopenEnd);
assert.ok(reopenStart >= 0 && reopenEnd > reopenStart);
assert.ok(reopenBody.includes('if (!retakeRequested && sessionManager.getProgression().getReviewableTake(sceneIndex) != null)'));
const resumeStart = captureMain.indexOf('protected void onResume()');
const resumeBody = captureMain.slice(resumeStart);
assert.ok(resumeStart >= 0 && resumeBody.includes('cameraBound = false'));
assert.ok(resumeBody.includes('bindCameraPreview()'));
const launchStart = deliveryMain.indexOf('private void openCapture(JSONObject request, boolean retake)');
const resultStart = deliveryMain.indexOf('protected void onActivityResult(', launchStart);
const launchBody = deliveryMain.slice(launchStart, resultStart);
assert.ok(launchStart >= 0 && resultStart > launchStart);
assert.ok(launchBody.includes('.putExtra(CaptureActivity.EXTRA_RETAKE_REQUEST, retake)'));
assert.ok(launchBody.includes('startActivityForResult(intent, pendingCaptureRequestCode)'));
const resultBody = deliveryMain.slice(resultStart);
assert.ok(resultBody.includes('!expectedRequestId.equals(resultRequestId)'));
assert.ok(resultBody.includes('record.validated = take.getValidatedByMerchant()'));
assert.ok(resultBody.includes('if (webReview) {'));
assert.ok(resultBody.includes('throw new Exception("La revue Web ne peut pas valider une prise")'));

console.log('PASS V17 native acceptance contract: provisional, exact promotion, retake, restore, unknown state, browser preview, delivered native retake correlation');
