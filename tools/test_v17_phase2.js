'use strict';

/* Mission B phase-2 source contract: native-boundary and final-result invariants. */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const root = path.resolve(__dirname, '..');
const v17 = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17');
const bridge = fs.readFileSync(path.join(v17, 'android-v17-bridge.js'), 'utf8');
const resultHtml = fs.readFileSync(path.join(v17, 'resultat/index.html'), 'utf8');
const resultJs = fs.readFileSync(path.join(v17, 'resultat/resultat.js'), 'utf8');
const resultCss = fs.readFileSync(path.join(v17, 'resultat/resultat.css'), 'utf8');
const suiteJs = fs.readFileSync(path.join(v17, 'suite/suite.js'), 'utf8');
const main = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt'), 'utf8');
const contract = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/AppCaptureContract.kt'), 'utf8');
const player = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/player/VitrineMediaPlayer.kt'), 'utf8');

assert.match(bridge, /action === 'start-filming'[\s\S]{0,260}navigate\('avant-tournage\/parle-fort\.html'/,
  'scene-guide start is navigation only');
const startBlock = bridge.match(/if \(action === 'start-filming'\) \{([\s\S]{0,360})\n      \}/);
assert.ok(startBlock && !/requestCapture\(/.test(startBlock[1]), 'scene-guide first button never requests the camera');
assert.match(bridge, /screen === 'parle-fort'[\s\S]{0,260}action === 'start'[\s\S]{0,120}requestCapture/,
  'the parle-fort start action is the camera boundary');

assert.doesNotMatch(resultHtml, /class=["']back["']|data-action=["']back["']|aria-label=["'](?:Retour|Back)["']/i,
  'result page has no visual back action');
assert.doesNotMatch(resultCss, /(?:^|[,{\s])(?:header\s+)?\.back(?:[\s:{]|$)/,
  'result CSS has no visual back control');
assert.doesNotMatch(resultJs, /video-frame['"]\)\.style\.aspectRatio|style\.aspectRatio/,
  'result JavaScript never rewrites the responsive frame ratio from MP4 metadata');
assert.match(resultCss, /\.video-frame\{[^}]*aspect-ratio:9\/16/,
  'result frame keeps its responsive 9:16 geometry');
assert.match(resultCss, /\.video-frame video\{[^}]*object-fit:contain/,
  'result video uses contain inside the stable frame');
assert.match(resultJs, /loadeddata/, 'HTML result verifies the real media through loadeddata');

assert.doesNotMatch(main, /FINAL_PLAYER|finalOverlay|finTextureView|buildFinalOverlay/,
  'native final player surface is removed');
assert.match(main, /private lateinit var revTextureView: TextureView/,
  'the review overlay retains its native TextureView');
assert.doesNotMatch(main, /finTextureView|private lateinit var finalOverlay/,
  'the final overlay has no native TextureView');
assert.match(main, /private fun showFinalResult[\s\S]{0,1500}webVideoUri\(mp4File\)[\s\S]{0,1500}showFinalResult/,
  'verified render hands its local HTTPS preview URL to the WebView result callback');
assert.match(main, /UUID\.nameUUIDFromBytes\("\$\{outputCreationId\(source\)\}:final/,
  'the final video identity is stable but distinct from the creation identity');
assert.match(main, /creationId[\s\S]{0,300}videoId[\s\S]{0,300}operationId/,
  'native output callbacks carry creation, video, and operation identity');
assert.match(main, /sendHostActionPending[\s\S]{0,500}operationId/,
  'save/share pending callbacks retain operation identity');
assert.match(main, /hostPaymentOperationId/,
  'test payment flow keeps a separate operation identity');
assert.match(main, /put\("operationId", hostPaymentOperationId/,
  'test payment callbacks expose the operation identity');
assert.match(player, /official WebView result page/,
  'native Media3 player is documented as review-only');

assert.match(suiteJs, /input\.required=true/,
  'every displayed question is required (founder rule)');
assert.doesNotMatch(contract, /out\["fin"\] = ""/,
  'Commerce T4 fin is never synthesized when the package schema requires it');

const errors = [];
const virtualConsole = new VirtualConsole();
virtualConsole.on('jsdomError', error => errors.push(error.message));
const dom = new JSDOM('<!doctype html><html><head></head><body><main></main></body></html>', {
  url: 'https://appassets.vitrinevideo.local/mockup/v17/resultat/index.html?lang=fr',
  runScripts: 'outside-only',
  pretendToBeVisual: true,
  virtualConsole,
});
try {
  const requests = [];
  const acceptedScenes = new Map();
  const pendingScenes = new Map();
  dom.window.VitrineAndroid = {
    hasValidatedScene: sceneIndex => acceptedScenes.has(sceneIndex),
    getValidatedSceneVideoId: sceneIndex => acceptedScenes.get(sceneIndex) || null,
    hasPendingScene: sceneIndex => pendingScenes.has(sceneIndex),
    getReviewableSceneVideoId: sceneIndex => pendingScenes.get(sceneIndex) || acceptedScenes.get(sceneIndex) || null,
    isAllScenesValidated: () => acceptedScenes.size === 4,
  };
  dom.window.addEventListener('vitrine:host-request', event => requests.push(event.detail));
  dom.window.eval(bridge);
  const creationId = '11111111-1111-4111-8111-111111111111';
  const capture = scene => {
    const requestId = dom.window.vitrineParcours.requestCapture(scene);
    assert.ok(requestId);
    const videoId = `capture-${scene}`;
    pendingScenes.set(scene - 1, videoId);
    assert.equal(dom.window.vitrineParcours.receiveCapture({
      requestId, creationId, scene, status: 'success', videoId,
      videoUri: `content://com.vitrinevideo.app/captures/${scene}.mp4`,
    }), true);
    assert.equal(dom.window.vitrineParcours.getState().validatedScenes.includes(scene), false);
    pendingScenes.delete(scene - 1);
    acceptedScenes.set(scene - 1, videoId);
    return requestId;
  };
  const requestId = capture(1);
  assert.equal(requests.at(-1).action, 'camera.open');
  assert.equal(requests.at(-1).payload.requestId, requestId);
  assert.equal(dom.window.vitrineParcours.getState().creationId, creationId);
  assert.equal(dom.window.vitrineParcours.receiveCapture({
    requestId: 'wrong-creation', creationId: '22222222-2222-4222-8222-222222222222', scene: 1,
    status: 'success', videoId: 'capture-x', videoUri: 'content://x/capture-x.mp4',
  }), false, 'a response from another creation is rejected');
  for (let scene = 2; scene <= 4; scene += 1) capture(scene);
  const renderRequestId = dom.window.vitrineParcours.requestRender(true);
  assert.ok(renderRequestId);
  assert.equal(requests.at(-1).action, 'render.prepare');
  assert.deepEqual(Array.from(requests.at(-1).payload.scenes, item => item.videoId),
    ['capture-1', 'capture-2', 'capture-3', 'capture-4']);
  assert.equal(dom.window.vitrineParcours.receiveRender({
    requestId: renderRequestId, creationId, renderStatus: 'rendering', progress: 50,
  }), true);
  assert.equal(dom.window.vitrineParcours.receiveRender({
    requestId: renderRequestId, creationId, renderStatus: 'ready',
    videoId: 'final-video-1', videoUri: 'content://com.vitrinevideo.app/exports/result.mp4',
  }), true);

  dom.window.document.dispatchEvent(new dom.window.CustomEvent('vitrine:result-action', {
    detail: { action: 'save', videoId: 'final-video-1' },
  }));
  const actionRequest = requests.at(-1);
  assert.equal(actionRequest.action, 'export.save');
  assert.equal(actionRequest.payload.creationId, creationId);
  assert.equal(dom.window.vitrineParcours.receiveAction({
    requestId: actionRequest.payload.requestId,
    creationId,
    action: 'save',
    videoId: 'final-video-1',
    operationId: 'operation-save-1',
    status: 'pending',
  }), true, 'save pending callback accepts a separate operation identity');
  assert.equal(dom.window.vitrineParcours.receiveAction({
    requestId: actionRequest.payload.requestId,
    creationId,
    action: 'save',
    videoId: 'final-video-1',
    operationId: 'operation-save-1',
    status: 'success',
  }), true, 'save terminal callback preserves creation and video identities');

  dom.window.document.dispatchEvent(new dom.window.CustomEvent('vitrine:pass-action', {
    detail: { action: 'choose', pass: 'express' },
  }));
  const paymentRequest = requests.at(-1);
  assert.equal(paymentRequest.action, 'payment.request');
  assert.equal(paymentRequest.payload.creationId, creationId);
  assert.equal(dom.window.vitrineParcours.receivePayment({
    requestId: paymentRequest.payload.requestId,
    creationId,
    operationId: 'operation-payment-1',
    status: 'error',
  }), true, 'test payment error retains the creation and operation identities');
  assert.deepEqual(errors, []);
} finally {
  dom.window.close();
}

console.log('PASS Mission B phase-2 source contract: navigation gate, package form optionality, identity propagation, WebView final-only playback, and review-only native TextureView.');
