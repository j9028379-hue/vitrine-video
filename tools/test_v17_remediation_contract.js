'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM } = require('jsdom');

const root = path.resolve(__dirname, '..', 'vitrine-video-app/src/main/assets/mockup/v17');
const bridge = fs.readFileSync(path.join(root, 'android-v17-bridge.js'), 'utf8');

function domFor(relativeUrl, html = '<!doctype html><html><head></head><body><main></main></body></html>') {
  return new JSDOM(html, {
    url: `https://appassets.vitrinevideo.local/mockup/v17/${relativeUrl}`,
    runScripts: 'outside-only',
    pretendToBeVisual: true,
  });
}

const CREATION_ID = '11111111-1111-4111-8111-111111111111';

function installNativeAuthority(dom) {
  const accepted = new Map();
  const pending = new Map();
  dom.window.VitrineAndroid = {
    hasValidatedScene: sceneIndex => accepted.has(sceneIndex),
    getValidatedSceneVideoId: sceneIndex => accepted.get(sceneIndex) || null,
    hasPendingScene: sceneIndex => pending.has(sceneIndex),
    getReviewableSceneVideoId: sceneIndex => pending.get(sceneIndex) || accepted.get(sceneIndex) || null,
    isAllScenesValidated: () => accepted.size === 4,
  };
  return { accepted, pending };
}

function feedFourCaptures(dom, prefix = 'capture') {
  const authority = installNativeAuthority(dom);
  for (let scene = 1; scene <= 4; scene += 1) {
    const requestId = dom.window.vitrineParcours.requestCapture(scene);
    const videoId = `${prefix}-${scene}`;
    authority.pending.set(scene - 1, videoId);
    assert.equal(dom.window.vitrineParcours.receiveCapture({
      requestId,
      creationId: CREATION_ID,
      scene,
      status: 'success',
      videoId,
      videoUri: `content://captures/${scene}.mp4`,
    }), true);
    assert.equal(dom.window.vitrineParcours.getState().validatedScenes.includes(scene), false);
    authority.pending.delete(scene - 1);
    authority.accepted.set(scene - 1, videoId);
  }
}

const retryDom = domFor('scenes/guide.html?format=t1&scene=1&lang=fr');
retryDom.window.eval(bridge);
feedFourCaptures(retryDom);
const renderRequestId = retryDom.window.vitrineParcours.requestRender();
assert.ok(renderRequestId);
assert.equal(retryDom.window.vitrineParcours.receiveRender({
  requestId: renderRequestId,
  creationId: CREATION_ID,
  renderStatus: 'rendering',
  progress: 37,
}), true);
assert.equal(retryDom.window.vitrineParcours.getState().renderStatus, 'rendering');
assert.equal(retryDom.window.vitrineParcours.receiveRender({
  requestId: renderRequestId,
  creationId: CREATION_ID,
  renderStatus: 'error',
  errorMessage: 'blocked',
}), true);
assert.ok(retryDom.window.vitrineParcours.requestRender(true));
retryDom.window.close();

const suiteHtml = fs.readFileSync(path.join(root, 'suite/index.html'), 'utf8')
  .replace('<script src="suite.js?v=14"></script>', `<script>${fs.readFileSync(path.join(root, 'suite/suite.js'), 'utf8')}</script>`)
  .replace('<script src="questions-v10.js?v=11"></script>', '<script>window.vitrineQuestionsV10={};</script>');
const loadingDom = domFor('suite/index.html?ecran=chargement&format=t1&lang=fr', suiteHtml);
loadingDom.window.eval(fs.readFileSync(path.join(root, 'suite/suite.js'), 'utf8'));
loadingDom.window.eval(bridge);
feedFourCaptures(loadingDom, 'loading-capture');
const loadingRequestId = loadingDom.window.vitrineParcours.requestRender();
assert.equal(loadingDom.window.vitrineParcours.receiveRender({
  requestId: loadingRequestId,
  creationId: CREATION_ID,
  renderStatus: 'rendering',
  progress: 42,
}), true);
assert.equal(loadingDom.window.document.querySelector('.ring-value').textContent, '42 %');
loadingDom.window.close();

// Regression layout : le verrou doit pouvoir être mesuré sans overflow:hidden.
// Le faux scrollHeight reproduit un WebView qui le ramène à clientHeight pendant
// le verrou ; l'ancien code resterait bloqué, le nouveau doit se déverrouiller.
const touchCss = fs.readFileSync(path.join(root, 'assets/touch.css'), 'utf8');
const touchJs = fs.readFileSync(path.join(root, 'assets/touch.js'), 'utf8');
assert.match(touchCss, /html\.vv-fit-locked body >[\s\S]*?position:relative;top:auto/, 'locked header cannot double the top inset');
assert.match(touchCss, /\.actions \.listen-playbar\[hidden\][\s\S]*?display:flex!important;visibility:hidden/, 'hidden audio bar keeps its layout space');
assert.match(touchCss, /\.vv-presentation \.vv-playbar\[hidden\]/, 'presentation audio bar keeps its layout space too');
assert.match(touchCss, /html \*::selection \{/, 'standard selection rule is independent');
assert.match(touchCss, /html \*::-moz-selection \{/, 'Mozilla selection rule is independent');
assert.doesNotMatch(touchCss, /html \*::selection\s*,\s*html \*::-moz-selection/, 'unknown pseudo-element cannot invalidate the standard rule');
{
  const layoutDom = new JSDOM('<!doctype html><html><body><main class="screen"></main></body></html>', {
    url: 'https://appassets.vitrinevideo.local/mockup/v17/index.html?format=t1&lang=fr',
    runScripts: 'outside-only',
    pretendToBeVisual: true,
  });
  const { window } = layoutDom;
  const rootElement = window.document.documentElement;
  let overflow = 0;
  Object.defineProperty(rootElement, 'clientHeight', { configurable: true, get: () => 600 });
  Object.defineProperty(rootElement, 'scrollHeight', {
    configurable: true,
    get: () => rootElement.classList.contains('vv-fit-locked') ? 600 : 600 + overflow,
  });
  // Execute the scheduled measurements synchronously in this isolated DOM.
  window.setTimeout = callback => { callback(); return 1; };
  window.eval(touchJs);
  assert.equal(rootElement.classList.contains('vv-fit-locked'), true, 'a screen that fits is locked');
  overflow = 80;
  window.document.dispatchEvent(new window.Event('pointerdown', { bubbles: true }));
  assert.equal(rootElement.classList.contains('vv-fit-locked'), false, 'a real overflow unlocks even after a previous lock');
  layoutDom.window.close();
}

console.log('PASS V17 remediation contract: s-loading progress, forced new render request, four-scene render input, stable audio layout and measurable fit-lock');
