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

function feedFourCaptures(dom, prefix = 'capture') {
  for (let scene = 1; scene <= 4; scene += 1) {
    const requestId = dom.window.vitrineParcours.requestCapture(scene);
    assert.equal(dom.window.vitrineParcours.receiveCapture({
      requestId,
      scene,
      status: 'success',
      videoId: `${prefix}-${scene}`,
      videoUri: `content://captures/${scene}.mp4`,
    }), true);
  }
}

const retryDom = domFor('scenes/guide.html?format=t1&scene=1&lang=fr');
retryDom.window.eval(bridge);
feedFourCaptures(retryDom);
const renderRequestId = retryDom.window.vitrineParcours.requestRender();
assert.ok(renderRequestId);
assert.equal(retryDom.window.vitrineParcours.receiveRender({
  requestId: renderRequestId,
  renderStatus: 'rendering',
  progress: 37,
}), true);
assert.equal(retryDom.window.vitrineParcours.getState().renderStatus, 'rendering');
assert.equal(retryDom.window.vitrineParcours.receiveRender({
  requestId: renderRequestId,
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
  renderStatus: 'rendering',
  progress: 42,
}), true);
assert.equal(loadingDom.window.document.querySelector('.ring-value').textContent, '42 %');
loadingDom.window.close();

console.log('PASS V17 remediation contract: s-loading progress, forced new render request, four-scene render input');
