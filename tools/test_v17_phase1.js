'use strict';

/*
 * Lot 17 source contract test.
 *
 * The Android proof is the instrumented test; this host-side test is intentionally
 * narrower. It proves that the official Lot 17 source documents execute, that the
 * selected source bytes match the founder-validated V1.7 mockup, and that the
 * complete Commerce path dependencies are packaged without an old v10 fallback.
 */
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const root = path.resolve(__dirname, '..');
const mockup = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17');

const sources = {
  'etapes/index.html': 'e61ee1ebf106d5ae57d4e45d48fcefbfc9328da160fc0b9046fe026f36c554a6',
  'etapes/etapes.css': '0422583edd03fbee31b97eb5a69aaa7496b63ebca776f63ee9ec7212bf832719',
  'etapes/etapes.js': 'b12ee2e50c7ef4c1a1ae10d7e107f5a8588d070fa301e5d19448bee780e613e3',
  'parcours/index.html': '17e6588b1d5cb91edf5ffcf7dcaa8d309e212fa8cc1f850f93dace6f2cd4e891',
  'parcours/parcours.css': 'f86c59db8de443a8911dfd6fde989e644840903a4277b18335aebe0e472721a9',
  'parcours/parcours.js': 'feaaaf2bec61fa377d176feb818b62557686e79981ed9140e0cfa1203c9c1e94',
  'presentations/index.html': '40b6485b25caf76ce7d57f48174b00820c7bbaba9552f74f603949c886f828c4',
  'presentations/presentation.css': 'ae9011e9894a213e814ab2b1debcde5b255bae1ccbcdd1f67711e0d905fddf3a',
  'presentations/presentation.js': '34f2a8d7ad31d9767356d7cf8177acfb060743fc1fb8ce128d994021f7df51f5',
  'formats/index.html': 'ad6bae8cc9fa58587df2db025e54a07036ba7980449812b05f55bc5f299c374c',
  'formats/formats.css': 'aa6efa4b8851a25a7f99d9af6f176859df5680f6063f03ebc56df25ba4bd0692',
  'formats/formats.js': '10ca45a3341a35164fcb1b6433f3f8a9ff4152df89b7865bd7ae8c06c303f86f',
  'index.html': 'b6dc77824074ca818ed78cfabde04aefb5fb527b44dd575466c042c73a5985aa',
  'style.css': '7f4dbfccd186de31525dc863e0e312bcffdfd68bc51c36c8527bee5b6cf990e4',
  'preview.js': '6765bc76f48c9a8d2826b94a89157a031b2c2157db2a35d35ec25dbbaf4e9b2e',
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
      };
      assert.equal(dom.window.vitrineParcours.receiveCapture(response), true);
      assert.equal(dom.window.vitrineParcours.receiveCapture({ ...response }), true, 'duplicate capture is idempotent');
      assert.equal(dom.window.vitrineParcours.receiveCapture({ ...response, videoId: 'different-video' }), false, 'mismatched duplicate is rejected');
    }
    const actionStates = [];
    dom.window.vitrineResultat = { setActionState: state => actionStates.push(state) };
    dom.window.document.dispatchEvent(new dom.window.CustomEvent('vitrine:result-action', {
      bubbles: true,
      cancelable: true,
      detail: { action: 'share', videoId: 'opaque-rendered-video' },
    }));
    const actionRequest = requests.at(-1);
    assert.equal(actionRequest.action, 'share.whatsapp');
    assert.ok(actionRequest.payload.requestId);
    const actionPending = { requestId: actionRequest.payload.requestId, action: 'share', videoId: 'opaque-rendered-video', status: 'pending' };
    assert.equal(dom.window.vitrineParcours.receiveAction(actionPending), true);
    const actionSuccess = { ...actionPending, status: 'success' };
    assert.equal(dom.window.vitrineParcours.receiveAction(actionSuccess), true);
    assert.equal(dom.window.vitrineParcours.receiveAction({ ...actionSuccess, videoId: 'different-video' }), false, 'mismatched action is rejected');
    assert.equal(dom.window.vitrineParcours.receiveAction({ ...actionSuccess }), true, 'duplicate action terminal is idempotent');
    assert.equal(actionStates.at(-1).status, 'success');
    // A confirmed output cleans the exported journey: the next render needs four new takes.
    for (let scene = 1; scene <= 4; scene += 1) {
      const requestId = dom.window.vitrineParcours.requestCapture(scene);
      assert.equal(dom.window.vitrineParcours.receiveCapture({ requestId, scene, status: 'success', videoId: `second-capture-${scene}`, videoUri: `content://app/captures/second-${scene}.mp4` }), true);
    }
    const renderId = dom.window.vitrineParcours.requestRender();
    assert.equal(requests.at(-1).action, 'render.prepare');
    assert.equal(dom.window.vitrineParcours.receiveRender({ requestId: renderId, renderStatus: 'rendering', progress: 20 }), true);
    assert.equal(dom.window.vitrineParcours.receiveRender({ requestId: renderId, renderStatus: 'rendering', progress: 10 }), false, 'render progress cannot decrease');
    assert.equal(dom.window.vitrineParcours.receiveRender({ requestId: renderId, renderStatus: 'rendering', progress: 100 }), false, 'rendering at 100 percent is not terminal readiness');
    const error = { requestId: renderId, renderStatus: 'error', errorMessage: 'render failed' };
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
        }), true);
      }
      const readyRequestId = readyDom.window.vitrineParcours.requestRender();
      assert.equal(readyDom.window.vitrineParcours.receiveRender({
        requestId: readyRequestId,
        renderStatus: 'rendering',
        progress: 80,
      }), true);
      const ready = {
        requestId: readyRequestId,
        renderStatus: 'ready',
        videoId: 'opaque-rendered-video',
        videoUri: 'content://app/exports/result.mp4',
      };
      assert.equal(readyDom.window.vitrineParcours.receiveRender(ready), true);
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ ...ready }), true, 'duplicate ready is idempotent');
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ ...ready, videoUri: 'content://app/exports/other.mp4' }), false, 'mismatched ready is rejected');
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ requestId: readyRequestId, renderStatus: 'rendering', progress: 90 }), false, 'late progress after ready is rejected');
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
  const assetClient = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt'), 'utf8');
  const bridge = fs.readFileSync(path.join(mockup, 'android-v17-bridge.js'), 'utf8');
  assert.match(assetClient, /mockup\/v17\/etapes\/index\.html\?ecran=langue&lang=fr/);
  assert.match(assetClient, /BRIDGE_URL/);
  assert.match(assetClient, /isOfficialLot17Path/);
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
  assert.match(mainActivity, /handleHostRequest/);
  assert.match(mainActivity, /requestId/);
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
      assert.ok(dom.window.document.querySelector('.intro-space'));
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
