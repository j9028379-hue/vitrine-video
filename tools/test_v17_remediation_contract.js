'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM } = require('jsdom');

const root = path.resolve(__dirname, '..', 'vitrine-video-app/src/main/assets/mockup/v17');
const bridge = fs.readFileSync(path.join(root, 'android-v17-bridge.js'), 'utf8');
const creationId = '11111111-1111-4111-8111-111111111111';

function installNativeAuthority(dom, acceptedScenes) {
  dom.window.VitrineAndroid = {
    hasValidatedScene: sceneIndex => acceptedScenes.has(sceneIndex),
    isAllScenesValidated: () => acceptedScenes.size === 4,
  };
}

function domFor(relativeUrl, html = '<!doctype html><html><head></head><body><main></main></body></html>', beforeParse) {
  return new JSDOM(html, {
    url: `https://appassets.vitrinevideo.local/mockup/v17/${relativeUrl}`,
    runScripts: 'outside-only',
    pretendToBeVisual: true,
    beforeParse,
  });
}

function feedFourCaptures(dom, acceptedScenes, prefix = 'capture') {
  for (let scene = 1; scene <= 4; scene += 1) {
    const requestId = dom.window.vitrineParcours.requestCapture(scene);
    assert.equal(dom.window.vitrineParcours.receiveCapture({
      requestId,
      creationId,
      scene,
      status: 'success',
      videoId: `${prefix}-${scene}`,
      videoUri: `content://captures/${scene}.mp4`,
    }), true);
    assert.deepEqual(Array.from(dom.window.vitrineParcours.getState().validatedScenes), [], 'capture completion stays provisional until promotion');
    acceptedScenes.add(scene - 1);
  }
}

const retryDom = domFor('scenes/guide.html?format=t1&scene=1&lang=fr');
const retryAcceptedScenes = new Set();
installNativeAuthority(retryDom, retryAcceptedScenes);
retryDom.window.eval(bridge);
feedFourCaptures(retryDom, retryAcceptedScenes);
const renderRequestId = retryDom.window.vitrineParcours.requestRender();
assert.ok(renderRequestId);
assert.equal(retryDom.window.vitrineParcours.receiveRender({
  requestId: renderRequestId,
  creationId,
  renderStatus: 'rendering',
  progress: 37,
}), true);
assert.equal(retryDom.window.vitrineParcours.getState().renderStatus, 'rendering');
assert.equal(retryDom.window.vitrineParcours.receiveRender({
  requestId: renderRequestId,
  creationId,
  renderStatus: 'error',
  errorMessage: 'blocked',
}), true);
assert.ok(retryDom.window.vitrineParcours.requestRenderRetry());
retryDom.window.close();

const suiteHtml = fs.readFileSync(path.join(root, 'suite/index.html'), 'utf8')
  .replace('<script src="suite.js?v=14"></script>', `<script>${fs.readFileSync(path.join(root, 'suite/suite.js'), 'utf8')}</script>`)
  .replace('<script src="questions-v10.js?v=11"></script>', '<script>window.vitrineQuestionsV10={};</script>');
const loadingDom = domFor('suite/index.html?ecran=chargement&format=t1&lang=fr', suiteHtml);
const loadingAcceptedScenes = new Set();
installNativeAuthority(loadingDom, loadingAcceptedScenes);
loadingDom.window.eval(fs.readFileSync(path.join(root, 'suite/suite.js'), 'utf8'));
loadingDom.window.eval(bridge);
feedFourCaptures(loadingDom, loadingAcceptedScenes, 'loading-capture');
const loadingRequestId = loadingDom.window.vitrineParcours.requestRender();
assert.equal(loadingDom.window.vitrineParcours.receiveRender({
  requestId: loadingRequestId,
  creationId,
  renderStatus: 'rendering',
  progress: 42,
}), true);
assert.equal(loadingDom.window.document.querySelector('.ring-value').textContent, '42 %');
loadingDom.window.close();

const restoreDom = domFor('resultat/index.html?lang=fr');
restoreDom.window.eval(bridge);
const restored = restoreDom.window.VitrineNativeCallback.restoreSessionUi(JSON.stringify({
  protocolVersion: 1,
  creationId,
  screenId: 's-result',
  sceneIndex: 1,
  templateId: 'COMMERCE-T3',
  responses: {},
  uiStateJson: JSON.stringify({ screenId: 's-result', sceneIndex: 1 }),
  // Native retake may leave later accepted takes in place; a WebView restore
  // must preserve that authoritative non-contiguous set.
  validatedCaptures: [2, 3, 4].map(scene => ({
    requestId: `restored-${scene}`,
    creationId,
    scene,
    videoId: `restored-${scene}`,
    videoUri: `content://captures/restored-${scene}.mp4`,
  })),
}));
assert.equal(JSON.parse(restored).screenId, 's-result');
assert.deepEqual(Array.from(restoreDom.window.vitrineParcours.getState().validatedScenes), [2, 3, 4]);
restoreDom.window.close();

// A persisted WebView snapshot is not allowed to splice a different creation into
// the native checkpoint. The native creation_id remains the authority at this boundary.
const mismatchedUiDom = domFor('resultat/index.html?lang=fr');
mismatchedUiDom.window.eval(bridge);
assert.throws(() => mismatchedUiDom.window.VitrineNativeCallback.restoreSessionUi(JSON.stringify({
  protocolVersion: 1,
  creationId,
  screenId: 's-result',
  uiStateJson: JSON.stringify({ screenId: 's-result', creationId: '22222222-2222-4222-8222-222222222222' }),
  validatedCaptures: [],
})), /différents/, 'UI and native creation identities must agree during restore');
mismatchedUiDom.window.close();

// The same ownership check applies to the bridge-local capture cache. A record
// with a foreign creation id is discarded before it can appear as render input.
const foreignCaptureDom = domFor('resultat/index.html?lang=fr', undefined, window => {
  window.sessionStorage.setItem('vitrine-lot17-state', JSON.stringify({ creationId }));
  window.sessionStorage.setItem('vitrine-lot17-capture-state', JSON.stringify({
    creationId,
    accepted: [{
      requestId: 'restored-foreign',
      creationId: '22222222-2222-4222-8222-222222222222',
      scene: 1,
      videoId: 'foreign-capture',
      videoUri: 'content://captures/foreign.mp4',
    }],
    provisional: [],
  }));
});
foreignCaptureDom.window.eval(bridge);
assert.deepEqual(Array.from(foreignCaptureDom.window.vitrineParcours.getState().captures), [],
  'foreign cached capture must not enter the accepted set');
foreignCaptureDom.window.close();

console.log('PASS V17 remediation contract: native acceptance gate, s-loading progress, correlated retry, non-contiguous restore, and creation ownership');
