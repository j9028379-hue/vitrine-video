'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const draft = path.resolve(__dirname, '..');
const app = path.join(draft, 'app');
const official = path.resolve(__dirname, '..', '..', '..', 'vitrine-video-app/src/main/assets/mockup/v17');

function inlineBlock(html, id) {
  const match = html.match(new RegExp(`<script id="${id}">([\\s\\S]*?)</script>`));
  assert.ok(match, `bloc inline ${id} présent`);
  return match[1];
}

function makeDom(url, html = '<!doctype html><html><head></head><body></body></html>') {
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', () => {});
  const dom = new JSDOM(html, {
    url,
    runScripts: 'outside-only',
    pretendToBeVisual: true,
    virtualConsole
  });
  dom.window.__scrollCalls = [];
  dom.window.scrollTo = (x, y) => dom.window.__scrollCalls.push([x, y]);
  return dom;
}

function testPages() {
  const pages = fs.readdirSync(app, { recursive: true })
    .filter(file => file.endsWith('.html'))
    .map(file => file.split(path.sep).join('/'))
    .sort();
  assert.equal(pages.length, 14);
  for (const relative of pages) {
    for (const root of [app, official]) {
      const html = fs.readFileSync(path.join(root, relative), 'utf8');
      assert.equal((html.match(/id="vv-scroll-restore"/g) || []).length, 1, `${root}: ${relative}`);
      assert.equal((html.match(/id="vv-scroll-style"/g) || []).length, 1, `${root}: ${relative}`);
      assert.match(html, /history\.scrollRestoration='manual'/);
      assert.match(html, /vv-scroll:/);
      assert.match(html, /window\.scrollTo\(0,saved\)/);
    }
  }
}

async function testRestoreAndSave() {
  const url = 'https://app.test/mockup/v17/formats/index.html?format=t1&lang=fr';
  const html = fs.readFileSync(path.join(app, 'formats/index.html'), 'utf8');
  const dom = makeDom(url, html);
  // JSDOM ne stocke pas scrollRestoration ; les navigateurs Android l'ont.
  Object.defineProperty(dom.window.history, 'scrollRestoration', { writable: true, value: 'auto' });
  const key = 'vv-scroll:' + new URL(url).pathname + new URL(url).search;
  dom.window.sessionStorage.setItem(key, '480');
  dom.window.sessionStorage.setItem('vv-back', '1');
  dom.window.eval(inlineBlock(html, 'vv-scroll-restore'));
  assert.equal(dom.window.history.scrollRestoration, 'manual');
  assert.deepEqual(dom.window.__scrollCalls[0], [0, 480], 'restauration immédiate avant le load');
  assert.equal(dom.window.document.documentElement.classList.contains('no-anim'), true);
  assert.equal(dom.window.sessionStorage.getItem('vv-back'), null);
  dom.window.dispatchEvent(new dom.window.Event('load'));
  await new Promise(resolve => dom.window.requestAnimationFrame(() => {
    dom.window.requestAnimationFrame(resolve);
  }));
  assert.equal(dom.window.document.documentElement.classList.contains('no-anim'), false);
  Object.defineProperty(dom.window, 'scrollY', { configurable: true, value: 321 });
  dom.window.__vitrineScrollSave();
  assert.equal(dom.window.sessionStorage.getItem(key), '321');
  dom.window.close();
}

function testBackFlagAndReplace() {
  const url = 'https://app.test/mockup/v17/formats/index.html?format=t1&secteur=commerce&lang=fr';
  const dom = makeDom(url);
  dom.window.__went = [];
  let saves = 0;
  dom.window.__vitrineScrollSave = () => { saves += 1; };
  const source = fs.readFileSync(path.join(app, 'livraison-moteur-adapter.js'), 'utf8')
    .replace('location.replace(target.href)', 'window.__went.push(target.href)');
  dom.window.eval(source);
  dom.window.dispatchEvent(new dom.window.Event('load'));
  const back = new dom.window.CustomEvent('vitrine:formats-action', {
    bubbles: true,
    cancelable: true,
    detail: { action: 'back', sector: 'commerce' }
  });
  dom.window.document.dispatchEvent(back);
  assert.equal(dom.window.sessionStorage.getItem('vv-back'), '1');
  assert.equal(saves, 1, 'la position est sauvegardée avant la navigation');
  assert.equal(dom.window.__went.length, 1);
  assert.match(dom.window.__went[0], /presentations\/index\.html/);

  dom.window.sessionStorage.removeItem('vv-back');
  dom.window.__went = [];
  const select = new dom.window.CustomEvent('vitrine:formats-action', {
    bubbles: true,
    cancelable: true,
    detail: { action: 'select', sector: 'commerce', format: 't2' }
  });
  dom.window.document.dispatchEvent(select);
  assert.equal(dom.window.sessionStorage.getItem('vv-back'), null, 'une navigation normale n’active pas no-anim');
  assert.equal(dom.window.__went.length, 1);
  dom.window.close();
}

(async () => {
  testPages();
  await testRestoreAndSave();
  testBackFlagAndReplace();
  console.log('PASS scroll/back : 14 pages, restauration immédiate, vv-back et location.replace.');
})().catch(error => {
  console.error(error);
  process.exitCode = 1;
});
