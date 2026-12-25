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
  'etapes/etapes.css': '64f99dd8155846f9a24ade6ae52f051acbed12a47abfb2d83a523164fc8491ee',
  'etapes/etapes.js': 'a9dd4820780a3bb861c07397d5db361b4b8428c36762e09572c6259592df6f55',
  'parcours/index.html': '09fa30d11491be7c9ddf0dbc7e95d6eaa953ea91e182271fa7e0736a5dbe03d5',
  'parcours/parcours.css': '1310b0291f1a2b1adfc0169d6f65b902a79e5e675dc8cfd09ece64c0e7ee0f06',
  'parcours/parcours.js': '5d47703f210750d1cc9f7fe9eff33b08d43a48ffcee1c046bf95895d26840950',
  'presentations/index.html': '2936e4d0efa198811707bc36d72ad0850faf54579a952d7fbbac3b050aa6930e',
  'presentations/presentation.css': 'f98df579a1daaa237dfc779ca6a189c7623669831c9a67b8c8fdc32dd6af154b',
  'presentations/presentation.js': '69c1394faf50894eae1da503cdf0450816635e7c8ee5308103dbbcb45d3a8d98',
  'formats/index.html': '05a9d14c569bb8d96db492896cd75bdfb7a0b520469a87bdc7b2781475946194',
  'formats/formats.css': 'aa6efa4b8851a25a7f99d9af6f176859df5680f6063f03ebc56df25ba4bd0692',
  'formats/formats.js': '5e553e5e11ecbbc11a8ff77196ba5ea616bf7ab98d446513f608325fbbd8e093',
  'index.html': 'c3ecbf7edae6647e9c5e8495aa3f10fe0fd2db49f62c676d4200a2e10d3afbde',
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
