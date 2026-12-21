'use strict';

/*
 * Lot 17 Web-route smoke test.
 *
 * This is a JSDOM execution check against the local HTTP server. It proves that
 * the 29 catalog HTML/JS documents can be fetched and mounted without a JSDOM
 * runtime error. It is deliberately not a real-browser, media-decoding, Android,
 * CameraX, Media3, payment, export, save, or share test.
 */

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const root = path.resolve(__dirname, '..');
const catalogPath = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17/inspection/screen-catalog.json');
const catalog = JSON.parse(fs.readFileSync(catalogPath, 'utf8'));
const base = (process.env.LOT17_PREVIEW_BASE || 'http://127.0.0.1:4186/v17/').replace(/\/$/, '') + '/';

function wait(milliseconds) {
  return new Promise(resolve => setTimeout(resolve, milliseconds));
}

async function loadRoute(screen) {
  const runtimeErrors = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => runtimeErrors.push(error.message));
  virtualConsole.on('error', (...args) => runtimeErrors.push(args.join(' ')));

  const dom = await JSDOM.fromURL(base + screen.path, {
    runScripts: 'dangerously',
    resources: 'usable',
    pretendToBeVisual: true,
    virtualConsole,
    beforeParse(window) {
      window.scrollTo = () => {};
      window.matchMedia = () => ({ matches: false, addListener() {}, removeListener() {} });
      window.requestAnimationFrame = callback => setTimeout(callback, 0);
      window.HTMLMediaElement.prototype.load = function load() {};
      window.HTMLMediaElement.prototype.play = function play() {
        this.dispatchEvent(new window.Event('play'));
        return Promise.resolve();
      };
      window.HTMLMediaElement.prototype.pause = function pause() {
        this.dispatchEvent(new window.Event('pause'));
      };
      Object.defineProperty(window.HTMLMediaElement.prototype, 'duration', {
        configurable: true,
        get() { return 10; },
      });
    },
  });

  await new Promise(resolve => dom.window.addEventListener('load', resolve, { once: true }));
  await wait(80);
  const bodyText = dom.window.document.body.textContent.trim();
  assert.ok(bodyText.length > 0, `${screen.id}: document body must not be empty`);
  assert.ok(!/^(Écran|Screen) indisponible\.$/.test(bodyText), `${screen.id}: route must render an available source document`);
  assert.deepEqual(runtimeErrors, [], `${screen.id}: JSDOM runtime errors`);
  const result = { id: screen.id, position: screen.position, title: dom.window.document.title };
  dom.window.close();
  return result;
}

async function loadInspectionShell() {
  const runtimeErrors = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => runtimeErrors.push(error.message));
  virtualConsole.on('error', (...args) => runtimeErrors.push(args.join(' ')));
  const dom = await JSDOM.fromURL(base + 'inspection/index.html', {
    runScripts: 'dangerously',
    resources: 'usable',
    pretendToBeVisual: true,
    virtualConsole,
    beforeParse(window) {
      window.fetch = (url, options) => global.fetch(new URL(String(url), base + 'inspection/').href, options);
      window.scrollTo = () => {};
      window.matchMedia = () => ({ matches: false, addListener() {}, removeListener() {} });
      window.requestAnimationFrame = callback => setTimeout(callback, 0);
      window.HTMLMediaElement.prototype.load = function load() {};
      window.HTMLMediaElement.prototype.play = function play() { return Promise.resolve(); };
      window.HTMLMediaElement.prototype.pause = function pause() {};
    },
  });
  await new Promise(resolve => dom.window.addEventListener('load', resolve, { once: true }));
  await wait(350);
  const summary = [...dom.window.document.querySelectorAll('.summary-card strong')].map(node => node.textContent);
  assert.deepEqual(summary, ['29', '134', '431', '2'], 'inspection summary must load all inventories');
  assert.equal(dom.window.document.querySelectorAll('#screen-list [data-screen-id]').length, 29, 'inspection must render 29 screens');
  dom.window.document.querySelector('#screen-list [data-screen-id="s-sector"]').click();
  await wait(120);
  assert.equal(dom.window.document.querySelector('#active-id').textContent, 's-sector', 'inspection direct screen selection');
  dom.window.document.querySelector('#screen-filters [data-filter="beaute"]').click();
  assert.equal(dom.window.document.querySelectorAll('#screen-list [data-screen-id]').length, 3, 'accent-insensitive sector filter');
  assert.deepEqual(runtimeErrors, [], 'inspection shell JSDOM runtime errors');
  dom.window.close();
}

(async () => {
  const results = [];
  for (const screen of catalog.screens) results.push(await loadRoute(screen));
  assert.equal(results.length, 29);
  for (const result of results) console.log(`PASS ${String(result.position).padStart(2, '0')} ${result.id}`);
  console.log(`Lot 17 DOM route smoke: PASS ${results.length}/${catalog.screens.length} (JSDOM; not a real-browser or Android proof)`);
  await loadInspectionShell();
  console.log('Lot 17 inspection shell smoke: PASS (JSDOM; inventories and 29-row list loaded)');
})().catch(error => {
  console.error(error.stack || error);
  process.exitCode = 1;
});
