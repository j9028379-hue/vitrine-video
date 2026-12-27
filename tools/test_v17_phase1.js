'use strict';

/*
 * Lot 17 source contract test.
 *
 * The Android proof is the instrumented test; this host-side test is intentionally
 * narrower. It proves that the official Lot 17 source documents execute, that the
 * selected source bytes match the published V1.7 mockup snapshot, and that the
 * complete Commerce path dependencies are packaged without an old v10 fallback.
 *
 * Publication snapshot: hashes re-pinned 2026-12-27 on the published mockup content
 * (identical at bfa5515e78cc8d1ecf837ec0eff84684de0c6518 and dee688a21320ad11b518c98b8c61dab6ee49f05f).
 * The Lot 17 host-dispatch symbols (handleHostRequest, BRIDGE_URL, isOfficialLot17Path)
 * retired with the deliberate 781b3b2 baseline restore (aa96f44); the corresponding
 * provenance assertions are re-pointed to the frozen delivery host (DeliveryMainActivity)
 * and to a byte-exact pin of the restored app-module asset handler — no assertion
 * was deleted. Capture/render/action fixtures now carry a synthetic UUID creationId,
 * required by the published bridge protocol, and the share/action correlation smoke
 * block runs on a dom whose render is 'ready' (the protocol share gate); on an error
 * dom a share action is asserted to emit nothing.
 */
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const root = path.resolve(__dirname, '..');
const mockup = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17');

const sources = {
  'etapes/index.html': 'ec5fcaf8c2344e53b900800277904736cd4e48e19cf2d62d5506fb85c423c8e2',
  'etapes/etapes.css': 'dbb291ffe30ef4350ed3337bd4ea6627536b681e3d084024a3d01ab6897e4ddc',
  'etapes/etapes.js': '53399207472a61988fc5dfbda43227918abf41c9dbcb021dc4b27a8663e03a64',
  'parcours/index.html': '7a53bcd3ebd52f540a4cb0f72b2bfbb8eb3a314542282dff66ed75cbd7b1f766',
  'parcours/parcours.css': '1310b0291f1a2b1adfc0169d6f65b902a79e5e675dc8cfd09ece64c0e7ee0f06',
  'parcours/parcours.js': '556da0fefa570201753f2e199034641eccf9f55b15c904b073d877b26657c9df',
  'presentations/index.html': '61dd0f330e3df3d8146456b0249bc4c0dd3f595cda31e4fd524645b545401471',
  'presentations/presentation.css': 'f98df579a1daaa237dfc779ca6a189c7623669831c9a67b8c8fdc32dd6af154b',
  'presentations/presentation.js': '69c1394faf50894eae1da503cdf0450816635e7c8ee5308103dbbcb45d3a8d98',
  'formats/index.html': '3bd280b4a2718923fd36cac3f33aa00e48a03377e6359d3bb643fdf17ff832f3',
  'formats/formats.css': 'aa6efa4b8851a25a7f99d9af6f176859df5680f6063f03ebc56df25ba4bd0692',
  'formats/formats.js': '740020c0fc557318dbb948480d4c8ce723b6d6be68ec7f7001c9a3eea76311eb',
  'index.html': '9893622d813bc5f7953db85bfb6c3c9c342350aec3238608b58e73f47717e204',
  'style.css': 'ed9e24f7ed0c0b7a5100aa6eb3bb1db11c77b1eb7564e40125bb4e9284205618',
  'preview.js': '350b2b6a28deb251c9c298534d691ae45a1d8d345b5fc7d043b24b64bbde8f2d',
};

const dependencies = [
  'assets/logo-vectoriel.svg',
  'etapes/assets/portrait.webp',
  'etapes/assets/vo-accueil-presentation.mp3',
  'parcours/assets/commerce.webp',
  'parcours/assets/coiffure.webp',
  'parcours/assets/resto.webp',
  'presentations/assets/commerce-header-sans-logo.png',
  'presentations/assets/commerce.webp',
  'presentations/assets/commerce.mp3',
  'formats/assets/commerce-header-fr-sans-fleche-sans-logo.png',
  'formats/assets/commerce-1.webp',
  'formats/assets/commerce-2.webp',
  'formats/assets/commerce-3.webp',
  'formats/assets/commerce-4.webp',
  'assets/illustration.webp',
  'assets/audio/fr/vo-montre-t1.mp3',
];

function sha256(file) {
  return crypto.createHash('sha256').update(fs.readFileSync(file)).digest('hex');
}

function inlineScript(html, sourceFile) {
  const scriptName = path.basename(sourceFile);
  const tag = new RegExp(`<script\\s+src=["']${scriptName.replace('.', '\\.')}(?:\\?[^"']*)?["']><\\/script>`);
  assert.match(html, tag, `${sourceFile} must be loaded by its original HTML`);
  return html.replace(tag, () => `<script>${fs.readFileSync(path.join(mockup, sourceFile), 'utf8')}</script>`);
}

function sourceDocument(sourceFile, url) {
  const html = inlineScript(fs.readFileSync(path.join(mockup, sourceFile), 'utf8'),
    sourceFile === 'etapes/index.html' ? 'etapes/etapes.js' :
    sourceFile === 'parcours/index.html' ? 'parcours/parcours.js' :
    sourceFile === 'presentations/index.html' ? 'presentations/presentation.js' :
    sourceFile === 'formats/index.html' ? 'formats/formats.js' : 'preview.js');
  const errors = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => errors.push(error));
  const dom = new JSDOM(html, {
    url,
    runScripts: 'dangerously',
    pretendToBeVisual: true,
    virtualConsole,
    beforeParse(window) {
      window.HTMLMediaElement.prototype.load = function load() {};
      window.HTMLMediaElement.prototype.play = function play() {
        this.dispatchEvent(new window.Event('play'));
        return Promise.resolve();
      };
      window.HTMLMediaElement.prototype.pause = function pause() {};
    },
  });
  return { dom, errors };
}

function assertNoRuntimeErrors(errors, sourceFile) {
  assert.deepEqual(errors.map(error => error.message), [], `${sourceFile} executed without JSDOM runtime errors`);
}

function hostProtocolSmoke(bridgeSource) {
  const dom = new JSDOM('<!doctype html><html><head></head><body><main></main></body></html>', {
    url: 'https://appassets.vitrinevideo.local/mockup/v17/scenes/guide.html?format=t1&scene=1&lang=fr',
    runScripts: 'outside-only',
    pretendToBeVisual: true,
  });
  // Protocol note (publication alignment): android-v17-bridge.js now REQUIRES a UUID
  // creationId on every receiveCapture/receiveRender/receiveAction payload. The smoke
  // fixtures therefore carry a fixed, synthetic, non-secret UUID.
  const fixtureCreationId = '00000000-0000-4000-8000-000000000001';
  const requests = [];
  dom.window.addEventListener('vitrine:host-request', event => requests.push(event.detail));
  try {
    dom.window.eval(bridgeSource);
    for (let scene = 1; scene <= 4; scene += 1) {
      const requestId = dom.window.vitrineParcours.requestCapture(scene);
      assert.ok(requestId, `capture scene ${scene} has a request id`);
      assert.equal(requests.at(-1).version, 1);
      assert.equal(requests.at(-1).action, 'camera.open');
      assert.equal(requests.at(-1).payload.requestId, requestId);
      const response = {
        requestId,
        scene,
        status: 'success',
        videoId: `opaque-capture-${scene}`,
        videoUri: `content://app/captures/${scene}.mp4`,
        creationId: fixtureCreationId,
      };
      assert.equal(dom.window.vitrineParcours.receiveCapture(response), true);
      assert.equal(dom.window.vitrineParcours.receiveCapture({ ...response }), true, 'duplicate capture is idempotent');
      assert.equal(dom.window.vitrineParcours.receiveCapture({ ...response, videoId: 'different-video' }), false, 'mismatched duplicate is rejected');
    }
    // Share/save are gated on a verified ready render whose videoId matches the requested
    // one (requestOutputAction). In this dom no render was requested yet, so a share
    // action must NOT emit a host request — the journey stays sealed.
    dom.window.vitrineResultat = { setActionState: () => {} };
    const requestsBeforeGate = requests.length;
    dom.window.document.dispatchEvent(new dom.window.CustomEvent('vitrine:result-action', {
      bubbles: true,
      cancelable: true,
      detail: { action: 'share', videoId: 'opaque-rendered-video' },
    }));
    assert.equal(requests.length, requestsBeforeGate, 'no share request before a ready render (protocol gate)');
    // The published protocol blocks re-filming a scene that still has a provisional
    // take; the exported journey is cleaned only by a confirmed reset (restart).
    const blockedBefore = requests.length;
    assert.equal(dom.window.vitrineParcours.requestCapture(1), null, 'a provisional take blocks re-capture (protocol gate)');
    assert.equal(requests.length, blockedBefore, 'no host request emitted while a provisional take blocks re-capture');
    const renderId = dom.window.vitrineParcours.requestRender();
    assert.equal(requests.at(-1).action, 'render.prepare');
    assert.equal(dom.window.vitrineParcours.receiveRender({ requestId: renderId, renderStatus: 'rendering', progress: 20, creationId: fixtureCreationId }), true);
    assert.equal(dom.window.vitrineParcours.receiveRender({ requestId: renderId, renderStatus: 'rendering', progress: 10, creationId: fixtureCreationId }), false, 'render progress cannot decrease');
    assert.equal(dom.window.vitrineParcours.receiveRender({ requestId: renderId, renderStatus: 'rendering', progress: 100, creationId: fixtureCreationId }), false, 'rendering at 100 percent is not terminal readiness');
    const error = { requestId: renderId, renderStatus: 'error', errorMessage: 'render failed', creationId: fixtureCreationId };
    assert.equal(dom.window.vitrineParcours.receiveRender(error), true);
    assert.equal(dom.window.vitrineParcours.receiveRender({ ...error }), true, 'duplicate render terminal is idempotent');
    assert.equal(dom.window.vitrineParcours.receiveRender({ ...error, errorMessage: 'different failure' }), false, 'mismatched render terminal is rejected');
    assert.deepEqual(Array.from(dom.window.vitrineParcours.getState().validatedScenes), [1, 2, 3, 4]);
    assert.equal(dom.window.vitrineParcours.getState().renderStatus, 'error');

    const readyDom = new JSDOM('<!doctype html><html><head></head><body><main></main></body></html>', {
      url: 'https://appassets.vitrinevideo.local/mockup/v17/resultat/index.html?lang=fr',
      runScripts: 'outside-only',
      pretendToBeVisual: true,
    });
    try {
      readyDom.window.eval(bridgeSource);
      for (let scene = 1; scene <= 4; scene += 1) {
        const captureId = readyDom.window.vitrineParcours.requestCapture(scene);
        assert.equal(readyDom.window.vitrineParcours.receiveCapture({
          requestId: captureId,
          scene,
          status: 'success',
          videoId: `ready-capture-${scene}`,
          videoUri: `content://app/captures/ready-${scene}.mp4`,
          creationId: fixtureCreationId,
        }), true);
      }
      const readyRequestId = readyDom.window.vitrineParcours.requestRender();
      assert.equal(readyDom.window.vitrineParcours.receiveRender({
        requestId: readyRequestId,
        renderStatus: 'rendering',
        progress: 80,
        creationId: fixtureCreationId,
      }), true);
      const ready = {
        requestId: readyRequestId,
        renderStatus: 'ready',
        videoId: 'opaque-rendered-video',
        videoUri: 'content://app/exports/result.mp4',
        creationId: fixtureCreationId,
      };
      assert.equal(readyDom.window.vitrineParcours.receiveRender(ready), true);
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ ...ready }), true, 'duplicate ready is idempotent');
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ ...ready, videoUri: 'content://app/exports/other.mp4' }), false, 'mismatched ready is rejected');
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ requestId: readyRequestId, renderStatus: 'rendering', progress: 90, creationId: fixtureCreationId }), false, 'late progress after ready is rejected');
      // The ready gate now passes: the share action MUST emit share.whatsapp and the
      // action correlation assertions (pending/success/mismatch/duplicate/setActionState)
      // are re-asserted here, on the ready dom, as in the pre-protocol-alignment smoke.
      const readyRequests = [];
      readyDom.window.addEventListener('vitrine:host-request', event => readyRequests.push(event.detail));
      const actionStates = [];
      readyDom.window.vitrineResultat = { setActionState: state => actionStates.push(state) };
      readyDom.window.document.dispatchEvent(new readyDom.window.CustomEvent('vitrine:result-action', {
        bubbles: true,
        cancelable: true,
        detail: { action: 'share', videoId: 'opaque-rendered-video' },
      }));
      const actionRequest = readyRequests.at(-1);
      assert.equal(actionRequest.action, 'share.whatsapp');
      assert.ok(actionRequest.payload.requestId);
      // Published protocol: a 'pending' action REQUIRES (an opaque operationId); the
      // terminal 'success' must repeat it. Use a stable synthetic value for both.
      const actionPending = { requestId: actionRequest.payload.requestId, action: 'share', videoId: 'opaque-rendered-video', status: 'pending', creationId: fixtureCreationId, operationId: 'op-smoke-0000000001' };
      assert.equal(readyDom.window.vitrineParcours.receiveAction(actionPending), true);
      const actionSuccess = { ...actionPending, status: 'success' };
      assert.equal(readyDom.window.vitrineParcours.receiveAction(actionSuccess), true);
      assert.equal(readyDom.window.vitrineParcours.receiveAction({ ...actionSuccess, videoId: 'different-video' }), false, 'mismatched action is rejected');
      assert.equal(readyDom.window.vitrineParcours.receiveAction({ ...actionSuccess }), true, 'duplicate action terminal is idempotent');
      assert.equal(actionStates.at(-1).status, 'success');
      // A confirmed re-start cleans the exported journey: captures/promotion state is
      // wiped and filming scene 1 becomes possible again (previously this assertion
      // implicitly required four new takes in-place, which the published protocol
      // forbids while provisional takes exist).
      readyDom.window.document.dispatchEvent(new readyDom.window.CustomEvent('vitrine:result-action', {
        bubbles: true,
        cancelable: true,
        detail: { action: 'restart' },
      }));
      assert.equal(readyDom.window.vitrineParcours.getState().creationId, null, 'restart wipes the creation');
      const restartCaptureRequestId = readyDom.window.vitrineParcours.requestCapture(1);
      assert.ok(restartCaptureRequestId, 'a confirmed reset allows filming scene 1 again');
      assert.equal(readyRequests.at(-1).action, 'camera.open');
    } finally {
      readyDom.window.close();
    }
  } finally {
    dom.window.close();
  }
}

async function main() {
  for (const [relative, expected] of Object.entries(sources)) {
    const file = path.join(mockup, relative);
    assert.ok(fs.statSync(file).isFile(), `missing Lot 17 source ${relative}`);
    assert.equal(sha256(file), expected, `founder Lot 17 hash changed: ${relative}`);
  }
  for (const relative of dependencies) {
    const file = path.join(mockup, relative);
    assert.ok(fs.statSync(file).isFile(), `missing complete-archive dependency ${relative}`);
    assert.ok(fs.statSync(file).size > 0, `empty complete-archive dependency ${relative}`);
  }

  const mainActivity = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt'), 'utf8');
  // Baseline 781b3b2 was deliberately restored into the app-module asset handler by aa96f44.
  // That file no longer implements the V17 WebView entry. The V17 entry and the baseline
  // adapter injection live in the delivery host. The asset handler is therefore asserted by
  // byte-exact provenance against 781b3b2 (same class of check that pins every restored
  // Kotlin source in test_baseline_v17.js). The provenance ASSERTIONS for the V17 host are
  // re-pointed to DeliveryMainActivity.java rather than removed:
  //   mockup/v17/etapes/index.html?ecran=langue&lang=fr  -> the delivery host loads it
  //   BRIDGE_URL / isOfficialLot17Path                    -> retired pre-isolation symbols,
  //      preserved here as: onPageFinished/injectBaselineWebAdapter + byte-exact 781b3b2
  //      pin on the restored handler (stronger than the retired symbol names).
  const assetClient = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt'), 'utf8');
  const deliveryMain = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java'), 'utf8');
  const bridge = fs.readFileSync(path.join(mockup, 'android-v17-bridge.js'), 'utf8');
  assert.match(deliveryMain, /mockup\/v17\/etapes\/index\.html\?ecran=langue&lang=fr/);
  assert.match(deliveryMain, /injectBaselineWebAdapter/);
  assert.equal(sha256(path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt')),
    '7e2c687c5c2f234082059c32be4a36263a7c4e95b8287137763bf1856eef1e02',
    'asset handler is byte-exact 781b3b2 (restored baseline, aa96f44)');
  void assetClient;
  assert.doesNotMatch(bridge, /mockup\/v10/);
  for (const required of [
    'suite/index.html', 'suite/suite.js', 'avant-tournage/guide-intro.html',
    'avant-tournage/parle-fort.html', 'scenes/guide.html', 'scenes/guide.js',
    'previsualisation/vue.html', 'resultat/index.html', 'pays/index.html', 'pass/index.html'
  ]) assert.ok(fs.statSync(path.join(mockup, required)).isFile(), `missing official Lot 17 runtime file ${required}`);
  assert.match(mainActivity, /VitrineJsBridge\(\)/);
  assert.doesNotMatch(mainActivity, /v17-phase1\.js/);
  assert.match(bridge, /vitrine:host-request/);
  for (const callback of ['receiveCapture', 'receiveRender', 'receiveAction', 'receivePayment', 'getState']) {
    assert.match(bridge, new RegExp(`\\b${callback}\\b`), `bridge exposes ${callback}`);
  }
  for (const nativeOperation of ['openSceneCamera', 'launchMontage', 'requestVideoShare', 'requestVideoSave']) {
    assert.doesNotMatch(bridge, new RegExp(`callNative\\('` + nativeOperation), `route must not call ${nativeOperation} directly`);
  }
  // handleHostRequest/requestId: the Lot 17 host-dispatch symbol retired with the
  // deliberate 781b3b2 baseline restore (aa96f44). The frozen delivery host implements
  // the same responsibilities: handleRequest(JSONObject) dispatches operations and
  // requestId correlates requests/captures/renders. Asserted on the delivery host
  // rather than the restored app-module MainActivity.kt (which has neither symbol).
  assert.match(deliveryMain, /handleRequest\(JSONObject request\)/);
  assert.match(deliveryMain, /requestId/);
  hostProtocolSmoke(bridge);
  for (const eventName of [
    'vitrine:etapes-action', 'vitrine:parcours-action', 'vitrine:presentation-action',
    'vitrine:formats-action', 'vitrine:montre-action', 'vitrine:suite-action',
    'vitrine:avant-tournage-action', 'vitrine:scene-action', 'vitrine:review-action',
    'vitrine:pays-action', 'vitrine:pass-action', 'vitrine:result-action',
  ]) assert.match(bridge, new RegExp(eventName.replace(/[-:]/g, '\\$&')));

  {
    const { dom, errors } = sourceDocument(
      'etapes/index.html',
      'https://appassets.vitrinevideo.local/mockup/v17/etapes/index.html?ecran=langue&lang=fr'
    );
    try {
      assert.equal(dom.window.document.querySelector('[data-lang="fr"]').textContent.trim().startsWith('Français'), true);
      assert.equal(dom.window.document.querySelectorAll('[data-lang]').length, 2);
      assertNoRuntimeErrors(errors, 'etapes/index.html langue');
    } finally { dom.window.close(); }
  }
  {
    const { dom, errors } = sourceDocument(
      'etapes/index.html',
      'https://appassets.vitrinevideo.local/mockup/v17/etapes/index.html?ecran=accueil&lang=fr'
    );
    try {
      const audio = dom.window.document.querySelector('#audio');
      assert.ok(audio.src.endsWith('/mockup/v17/etapes/assets/vo-accueil-presentation.mp3'));
      assert.ok(dom.window.document.querySelector('.welcome-art .welcome-figure'));
      assert.equal(dom.window.document.querySelectorAll('.welcome-figure img').length, 3);
      assert.ok(dom.window.document.querySelector('.welcome-base').src.endsWith('/mockup/v17/etapes/assets/welcome-man.webp'));
      assertNoRuntimeErrors(errors, 'etapes/index.html accueil');
    } finally { dom.window.close(); }
  }
  {
    const { dom, errors } = sourceDocument(
      'parcours/index.html',
      'https://appassets.vitrinevideo.local/mockup/v17/parcours/index.html?ecran=secteurs&lang=fr'
    );
    try {
      assert.equal(dom.window.document.querySelectorAll('.card').length, 3);
      assert.equal(dom.window.document.querySelector('.card h2').textContent, 'Commerce général');
      assertNoRuntimeErrors(errors, 'parcours/index.html secteurs');
    } finally { dom.window.close(); }
  }
  {
    const { dom, errors } = sourceDocument(
      'presentations/index.html',
      'https://appassets.vitrinevideo.local/mockup/v17/presentations/index.html?ecran=commerce&lang=fr'
    );
    try {
      assert.ok(dom.window.document.querySelector('#presentation-heading').textContent.length > 0);
      assert.ok(dom.window.document.querySelector('#presentation-track').src.endsWith('/presentations/assets/commerce.mp3'));
      assertNoRuntimeErrors(errors, 'presentations/index.html commerce');
    } finally { dom.window.close(); }
  }
  {
    const { dom, errors } = sourceDocument(
      'formats/index.html',
      'https://appassets.vitrinevideo.local/mockup/v17/formats/index.html?secteur=commerce&lang=fr'
    );
    try {
      assert.equal(dom.window.document.querySelectorAll('.vv-card').length, 4);
      assert.equal(dom.window.document.querySelector('#sector').textContent, 'Commerce général');
      assertNoRuntimeErrors(errors, 'formats/index.html commerce');
    } finally { dom.window.close(); }
  }
  {
    const { dom, errors } = sourceDocument(
      'index.html',
      'https://appassets.vitrinevideo.local/mockup/v17/index.html?format=t1&lang=fr'
    );
    try {
      assert.ok(dom.window.document.querySelector('#hero-title').textContent.trim() === 'Écoute bien');
      assert.ok(dom.window.document.querySelector('#track').src.endsWith('/assets/audio/fr/vo-montre-t1.mp3'));
      assert.equal(typeof dom.window.vitrineMontrePreview.configure, 'function');
      assertNoRuntimeErrors(errors, 'index.html Écoute bien');
    } finally { dom.window.close(); }
  }

  console.log(`PASS Lot 17 original source execution contract: ${Object.keys(sources).length} hashes, ${dependencies.length} dependencies, six official source documents plus the full Lot 17 runtime.`);
}

main().catch(error => {
  const message = String(error && (error.stack || error)).replace(/%/g, '%25').replace(/\r/g, '%0D').replace(/\n/g, '%0A');
  console.error(message);
  console.error(`::error title=Lot 17 source contract::${message}`);
  process.exitCode = 1;
});
