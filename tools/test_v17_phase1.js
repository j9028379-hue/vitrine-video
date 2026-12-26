'use strict';

/*
 * Lot 17 source contract test.
 *
 * The Android proof is the instrumented test; this host-side test is intentionally
 * narrower. It proves that the official Lot 17 source documents execute, that the
 * selected source bytes match LOT17-CONSOLIDE-PASS-RESTAURE.zip, and that the
 * complete Commerce path dependencies are packaged without an old v10 fallback.
 */
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const root = path.resolve(__dirname, '..');
const mockup = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17');
const creationId = '11111111-1111-4111-8111-111111111111';

function installNativeAuthority(dom, acceptedScenes) {
  dom.window.VitrineAndroid = {
    hasValidatedScene: sceneIndex => acceptedScenes.has(sceneIndex),
    isAllScenesValidated: () => acceptedScenes.size === 4,
  };
}

function markSceneAccepted(dom, acceptedScenes, scene) {
  // The browser harness records the native decision; requestRender performs the
  // same promotion query without pretending that receiveCapture was acceptance.
  acceptedScenes.add(scene - 1);
}

const sources = {
  'etapes/index.html': '20a7db3aaf8895d176dec0ed20c9e372ed2909c8fe08f39df12a8c5d2d757f9e',
  'etapes/etapes.css': 'b68dc41a3b31dae62c79105f4fd377d9630fb22b28103e928cc28d5c5a05da8a',
  'etapes/etapes.js': 'ea25369815307d4fb0de05f72ddcca15af683f0d227e4850ecaa58baed6174d3',
  'parcours/index.html': '1e3bd2f5017f3b44e524a6b1b22c720373dd59dbf1ec5516ec5d1e0e1d878182',
  'parcours/parcours.css': 'f0dc1dbff7adecf7ec8e45dce796552ee643056d7fbc5ff7c517309439ee8f35',
  'parcours/parcours.js': '149a1d8d1789e7ff27c857535aeef501537749c26dea6c02b5f2cda9bdab97f0',
  'presentations/index.html': 'be00758bb97da4f711d147610adb11bbcb83ec1257aeefba7eba35dd04bd3c4e',
  'presentations/presentation.css': 'fc0625b3253b742cb473ee466610f635840f226978e68aed40de72f108a60826',
  'presentations/presentation.js': '492919e7721e3034ad638d4141216ed0dc965aa134f3ae6b3da195d6cc28bce2',
  'formats/index.html': 'f0eee6ff709a9b5a6bd62f7cd0455ed47f6bf5a2bd7c2377a2f4e55e41f81591',
  'formats/formats.css': 'd32a6f7e4b3bdb6e839d36f5f92158a5e571a4def330f95f2052928186e22b63',
  'formats/formats.js': '5970ad9888fba4e5052b8cf7e9e9983f2b7f966a9f032825aa1b05c78e65ed9a',
  'index.html': '1b7492e1cf8100a8f14b4bf46a3f70013b62769f2f90e7793b3f751340a0ede7',
  'style.css': 'aa2b687ac3c7779c7a0cb6a5bda693149d3e3fae48995f8ead078d3d0525955a',
  'preview.js': 'c52cf2ff373f15083becbdc395b77d65c92230a671a444ccad85b0a1e7afaf7c',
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
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', () => {});
  const dom = new JSDOM('<!doctype html><html><head></head><body><main></main></body></html>', {
    url: 'https://appassets.vitrinevideo.local/mockup/v17/scenes/guide.html?format=t1&scene=1&lang=fr',
    runScripts: 'outside-only',
    pretendToBeVisual: true,
    virtualConsole,
  });
  const requests = [];
  const acceptedScenes = new Set();
  installNativeAuthority(dom, acceptedScenes);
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
        creationId,
        scene,
        status: 'success',
        videoId: `opaque-capture-${scene}`,
        videoUri: `content://app/captures/${scene}.mp4`,
      };
      assert.equal(dom.window.vitrineParcours.receiveCapture(response), true);
      assert.deepEqual(Array.from(dom.window.vitrineParcours.getState().validatedScenes), [], 'CameraX completion is provisional before review');
      assert.deepEqual(Array.from(dom.window.vitrineParcours.getState().provisionalCaptures, item => item.scene), Array.from({ length: scene }, (_, index) => index + 1));
      markSceneAccepted(dom, acceptedScenes, scene);
      assert.deepEqual(Array.from(dom.window.vitrineParcours.getState().validatedScenes), [], 'native acceptance is promoted at the render boundary in this harness');
      assert.equal(dom.window.vitrineParcours.receiveCapture({ ...response }), true, 'duplicate capture is idempotent');
      assert.equal(dom.window.vitrineParcours.receiveCapture({ ...response, videoId: 'different-video' }), false, 'mismatched duplicate is rejected');
    }
    const renderId = dom.window.vitrineParcours.requestRender();
    assert.deepEqual(Array.from(dom.window.vitrineParcours.getState().validatedScenes), [1, 2, 3, 4]);
    assert.equal(requests.at(-1).action, 'render.prepare');
    assert.equal(dom.window.vitrineParcours.receiveRender({
      requestId: renderId,
      creationId,
      renderStatus: 'rendering',
      progress: 20,
    }), true);
    assert.equal(dom.window.vitrineParcours.receiveRender({
      requestId: renderId,
      creationId,
      renderStatus: 'rendering',
      progress: 10,
    }), false, 'render progress cannot decrease');
    assert.equal(dom.window.vitrineParcours.receiveRender({
      requestId: renderId,
      creationId,
      renderStatus: 'rendering',
      progress: 100,
    }), false, 'rendering at 100 percent is not terminal readiness');
    const error = { requestId: renderId, creationId, renderStatus: 'error', errorMessage: 'render failed' };
    assert.equal(dom.window.vitrineParcours.receiveRender(error), true);
    assert.equal(dom.window.vitrineParcours.getState().render.errorMessage,
      'La vidéo n’a pas pu être créée. Tes scènes sont conservées ; réessaie.');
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
      const readyAcceptedScenes = new Set();
      installNativeAuthority(readyDom, readyAcceptedScenes);
      const readyRequests = [];
      readyDom.window.addEventListener('vitrine:host-request', event => readyRequests.push(event.detail));
      readyDom.window.eval(bridgeSource);
      for (let scene = 1; scene <= 4; scene += 1) {
        const captureId = readyDom.window.vitrineParcours.requestCapture(scene);
        assert.equal(readyDom.window.vitrineParcours.receiveCapture({
          requestId: captureId,
          creationId,
          scene,
          status: 'success',
          videoId: `ready-capture-${scene}`,
          videoUri: `content://app/captures/ready-${scene}.mp4`,
        }), true);
        markSceneAccepted(readyDom, readyAcceptedScenes, scene);
      }
      const readyRequestId = readyDom.window.vitrineParcours.requestRender();
      assert.equal(readyRequests.at(-1).action, 'render.prepare');
      assert.equal(readyDom.window.vitrineParcours.receiveRender({
        requestId: readyRequestId,
        creationId,
        renderStatus: 'rendering',
        progress: 80,
      }), true);
      const ready = {
        requestId: readyRequestId,
        creationId,
        renderStatus: 'ready',
        videoId: 'opaque-rendered-video',
        videoUri: 'content://app/exports/result.mp4',
      };
      assert.equal(readyDom.window.vitrineParcours.receiveRender(ready), true);
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ ...ready }), true, 'duplicate ready is idempotent');
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ ...ready, videoUri: 'content://app/exports/other.mp4' }), false, 'mismatched ready is rejected');
      assert.equal(readyDom.window.vitrineParcours.receiveRender({ requestId: readyRequestId, creationId, renderStatus: 'rendering', progress: 90 }), false, 'late progress after ready is rejected');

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
      const actionPending = {
        requestId: actionRequest.payload.requestId,
        creationId,
        action: 'share',
        videoId: 'opaque-rendered-video',
        operationId: 'operation-share-1',
        status: 'pending'
      };
      assert.equal(readyDom.window.vitrineParcours.receiveAction(actionPending), true);
      const actionSuccess = { ...actionPending, status: 'success' };
      assert.equal(readyDom.window.vitrineParcours.receiveAction(actionSuccess), true);
      assert.equal(readyDom.window.vitrineParcours.receiveAction({ ...actionSuccess, videoId: 'different-video' }), false, 'mismatched action is rejected');
      assert.equal(readyDom.window.vitrineParcours.receiveAction({ ...actionSuccess }), true, 'duplicate action terminal is idempotent');
      assert.equal(actionStates.at(-1).status, 'success');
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
      assert.ok(dom.window.document.querySelector('.intro-portrait'));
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
      assert.ok(dom.window.document.querySelector('#header-img').src.endsWith('/presentations/assets/commerce-header-sans-logo.png'));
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
      assert.ok(dom.window.document.querySelector('#hero-image').src.endsWith('/assets/illustration.webp'));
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
