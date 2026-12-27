'use strict';

/* Smoke test HTTP/JSDOM des routes principales du brouillon.
 * Nécessite serve-preview.cjs. Ce n'est pas un test de navigateur réel ni Android.
 */
const assert = require('node:assert/strict');
const { JSDOM, VirtualConsole } = require('jsdom');

const base = (process.env.VITRINE_PREVIEW_BASE || 'http://127.0.0.1:4187/').replace(/\/$/, '') + '/mockup/v17/';
const routes = [
  'etapes/index.html?ecran=langue&lang=fr',
  'parcours/index.html?ecran=secteurs&lang=fr',
  'formats/index.html?secteur=commerce&lang=fr',
  'presentations/index.html?ecran=commerce&lang=fr',
  'suite/index.html?ecran=questions&format=t1&lang=fr',
  'scenes/guide.html?format=t1&scene=1&lang=fr',
  'previsualisation/vue.html?format=t1&scene=1&lang=fr',
  'resultat/index.html?lang=fr',
];
const wait = ms => new Promise(resolve => setTimeout(resolve, ms));

async function load(route) {
  const errors = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => errors.push(error.message));
  virtualConsole.on('error', (...args) => errors.push(args.join(' ')));
  const dom = await JSDOM.fromURL(base + route, {
    runScripts: 'dangerously',
    resources: 'usable',
    pretendToBeVisual: true,
    virtualConsole,
    beforeParse(window) {
      window.scrollTo = () => {};
      window.matchMedia = () => ({ matches: false, addListener() {}, removeListener() {} });
      // API absentes de JSDOM mais présentes dans les WebView/navigateurs cibles.
      Object.defineProperty(window.document, 'fonts', { value: { ready: Promise.resolve() }, configurable: true });
      if (window.Range) window.Range.prototype.getClientRects = () => [];
      window.HTMLMediaElement.prototype.load = function load() {};
      window.HTMLMediaElement.prototype.play = function play() { return Promise.resolve(); };
      window.HTMLMediaElement.prototype.pause = function pause() {};
      if (window.HTMLDialogElement) {
        window.HTMLDialogElement.prototype.showModal = function showModal() { this.setAttribute('open', ''); };
        window.HTMLDialogElement.prototype.close = function close() { this.removeAttribute('open'); };
      }
    },
  });
  await new Promise(resolve => {
    if (dom.window.document.readyState === 'complete') resolve();
    else dom.window.addEventListener('load', resolve, { once: true });
  });
  await wait(120);
  const notice = dom.window.document.getElementById('browser-preview-notice');
  const bridge = !!dom.window.__vitrineOfficialLot17BridgeInstalled;
  assert.ok(notice, `${route}: avertissement de preview absent`);
  assert.ok(bridge, `${route}: pont du brouillon non chargé`);
  assert.deepEqual(errors, [], `${route}: erreurs JSDOM`);
  dom.window.close();
}

(async () => {
  for (const route of routes) {
    await load(route);
    console.log(`PASS ${route}`);
  }
  console.log(`PASS routes JSDOM: ${routes.length}/${routes.length}; pont et avertissement chargés. Pas un test Android.`);
})().catch(error => {
  console.error(error.stack || error);
  process.exitCode = 1;
});
