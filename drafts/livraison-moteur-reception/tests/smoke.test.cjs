'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { pathToFileURL } = require('node:url');
const { JSDOM, VirtualConsole } = require('jsdom');

const app = path.resolve(__dirname, '..', 'app');
const pages = [];
function collect(directory) {
  for (const entry of fs.readdirSync(directory, { withFileTypes: true })) {
    const file = path.join(directory, entry.name);
    if (entry.isDirectory()) collect(file);
    else if (entry.name.endsWith('.html')) pages.push(file);
  }
}
collect(app);
pages.sort();

async function openPage(relative, search = '') {
  const file = path.join(app, relative);
  const errors = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => {
    if (!String(error.message).includes('Not implemented: navigation')) errors.push(error.message);
  });
  virtualConsole.on('error', error => errors.push(String(error)));
  const dom = await JSDOM.fromFile(file, {
    url: pathToFileURL(file).href + search,
    resources: 'usable',
    runScripts: 'dangerously',
    pretendToBeVisual: true,
    virtualConsole,
    beforeParse(window) {
      // JSDOM ne décode pas les médias. Les scripts et la navigation DOM restent réels.
      for (const name of ['load', 'play', 'pause']) {
        Object.defineProperty(window.HTMLMediaElement.prototype, name, {
          value: name === 'play' ? () => Promise.resolve() : () => {},
          configurable: true,
          writable: true
        });
      }
    }
  });
  await new Promise(resolve => {
    if (dom.window.document.readyState === 'complete') resolve();
    else {
      dom.window.addEventListener('load', resolve, { once: true });
      setTimeout(resolve, 1800);
    }
  });
  return { dom, errors };
}

(async () => {
  assert.equal(pages.length, 14);
  for (const file of pages) {
    const relative = path.relative(app, file);
    const { dom, errors } = await openPage(relative);
    assert.equal(dom.window.__vitrineLivraisonMoteurAdapterInstalled, true, `adaptateur chargé: ${relative}`);
    assert.equal(dom.window.document.documentElement.dataset.vitrineLivraison, 'intent-only', `adaptateur initialisé: ${relative}`);
    assert.deepEqual(errors, [], `erreurs JavaScript: ${relative}`);
    dom.window.close();
  }

  const review = await openPage('previsualisation/vue.html', '?format=t1&scene=1&lang=fr');
  const reviewDocument = review.dom.window.document;
  assert.equal(reviewDocument.getElementById('video').getAttribute('src'), null);
  assert.equal(reviewDocument.getElementById('play').disabled, true);
  assert.equal(reviewDocument.getElementById('flow-next').disabled, true);
  assert.match(reviewDocument.getElementById('review-media-status').textContent, /attente/i);
  assert.deepEqual(review.errors, []);
  review.dom.window.close();

  const loading = await openPage('suite/index.html', '?ecran=chargement&format=t1&lang=fr');
  const loadingWindow = loading.dom.window;
  loadingWindow.vitrineLoading.setProgress(42);
  assert.equal(loadingWindow.document.querySelector('.ring-value').textContent, '42 %');
  loadingWindow.vitrineLoading.setError({ message: 'Erreur de test', retryable: true });
  assert.equal(loadingWindow.document.querySelector('.loading-error-message').textContent, 'Erreur de test');
  assert.ok(loadingWindow.document.querySelector('[data-action="retry-render"]'));
  assert.deepEqual(loading.errors, []);
  loading.dom.window.close();

  const result = await openPage('resultat/index.html', '?format=t1&lang=fr');
  const resultDocument = result.dom.window.document;
  assert.equal(resultDocument.getElementById('video').hidden, true);
  assert.equal(resultDocument.getElementById('video').getAttribute('src'), null);
  assert.equal(resultDocument.getElementById('render-placeholder').hidden, false);
  assert.deepEqual(result.errors, []);
  result.dom.window.close();

  console.log('PASS smoke JSDOM : 14 pages initialisées, relecture/résultat vides, progression et erreur de chargement.');
})().catch(error => {
  console.error(error);
  process.exitCode = 1;
});
