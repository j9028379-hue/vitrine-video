'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const root = path.resolve(__dirname, '..');
const mockup = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v10');

function read(name) {
  return fs.readFileSync(path.join(mockup, name), 'utf8');
}

function inlineExternalScript(html, name, source) {
  const tag = `<script src="${name}" defer></script>`;
  assert.ok(html.includes(tag), `index.html must load ${name}`);
  // Use a replacement function. A replacement string would interpret "$&",
  // "$`" and "$'" inside JavaScript source and silently corrupt the script.
  return html.replace(tag, () => `<script>${source}</script>`);
}

function expressionForSelector(selector, body) {
  return `(() => { const node = document.querySelector(${JSON.stringify(selector)}); ${body} })()`;
}

function wait(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

async function main() {
  let html = fs.readFileSync(path.join(mockup, 'index.html'), 'utf8');
  html = inlineExternalScript(html, 'v10-screen-registry.js', read('v10-screen-registry.js'));
  html = inlineExternalScript(html, 'adaptive-v10-ui.js', read('adaptive-v10-ui.js'));
  html = inlineExternalScript(html, 'v17-phase1.js', read('v17-phase1.js'));
  html = inlineExternalScript(html, 'android-v10-bridge.js', read('android-v10-bridge.js'));

  const errors = [];
  const calls = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', (error) => errors.push(error));

  const dom = new JSDOM(html, {
    url: 'https://appassets.vitrinevideo.local/mockup/v10/index.html',
    runScripts: 'dangerously',
    pretendToBeVisual: true,
    virtualConsole,
    beforeParse(window) {
      window.VitrineAndroid = {
        onWebReady() {
          window.VitrineNativeCallback.markNativeRestoreComplete();
        },
        onScreenChanged(id) {
          calls.push(`screen:${id}`);
        },
        setLanguage(language) {
          calls.push(`lang:${language}`);
        },
        onTemplateSelected(id) {
          calls.push(`template:${id}`);
        },
        saveUiCheckpoint() {},
        saveResponses() {},
      };
      window.matchMedia = () => ({
        matches: true,
        addEventListener() {},
        removeEventListener() {},
      });
      window.scrollTo = () => {};
      window.HTMLMediaElement.prototype.load = function load() {};
      window.HTMLMediaElement.prototype.play = function play() {
        this.dispatchEvent(new window.Event('play'));
        return Promise.resolve();
      };
      window.HTMLMediaElement.prototype.pause = function pause() {
        this.dispatchEvent(new window.Event('pause'));
      };
    },
  });

  const { document } = dom.window;
  const activeRoute = () => document.querySelector('.screen.is-active')?.id || '';
  const click = (selector) => {
    const element = document.querySelector(selector);
    assert.ok(element, `missing clickable element ${selector}`);
    element.click();
  };

  try {
    await wait(20);
    assert.equal(dom.window.__vitrineV17Phase1 === undefined, false, 'V17 adapter initialized');
    assert.equal(activeRoute(), 's-lang');
    assert.match(document.querySelector('#s-lang')?.textContent || '', /Français/);
    assert.equal(calls.filter((call) => call === 'lang:fr').length, 1, 'initial language is sent once');

    click('#s-lang [data-lang="en"]');
    await wait(20);
    assert.equal(calls.filter((call) => call === 'lang:en').length, 1, 'language selection sends one native call');
    click('#s-lang [data-lang="en"]');
    await wait(20);
    assert.equal(calls.filter((call) => call === 'lang:en').length, 1, 'reselecting a language is deduplicated');
    click('#s-lang [data-lang="fr"]');
    await wait(20);
    assert.equal(calls.filter((call) => call === 'lang:fr').length, 2, 'switching back to French sends one additional call');

    click('#lang-next');
    await wait(20);
    assert.equal(activeRoute(), 's-intro');
    assert.ok(document.querySelector('#pres-track')?.src.endsWith('/mockup/v10/assets/audio/vo-accueil-presentation.mp3'));

    const vetoIntroNavigation = (event) => event.preventDefault();
    document.querySelector('#s-intro').addEventListener('vitrine:etapes-action', vetoIntroNavigation, { once: true });
    click('#intro-next');
    await wait(20);
    assert.equal(activeRoute(), 's-intro', 'cancelable V17 action can veto navigation');
    click('#intro-next');
    await wait(20);
    assert.equal(activeRoute(), 's-sector');
    assert.equal(document.querySelector('#s-sector [data-sec="commerce"] h2')?.textContent, 'Commerce général');

    click('#s-sector [data-sec="commerce"] .choose');
    await wait(20);
    assert.equal(activeRoute(), 's-presentation-commerce');
    assert.ok(document.querySelector('#com-track')?.src.endsWith('/mockup/v10/assets/audio/vo-secteur-commerce.mp3'));

    click('#com-next');
    await wait(20);
    assert.equal(activeRoute(), 's-formats-commerce');
    assert.equal(document.querySelector('[data-format="t1"]')?.textContent.trim(), 'Choisir  ›');

    click('[data-format="t1"]');
    await wait(30);
    assert.equal(activeRoute(), 's-montre');
    assert.ok(document.querySelector('#hero-image')?.src.endsWith('/mockup/v17/assets/illustration.webp'));
    assert.ok(document.querySelector('#montre-track')?.src.endsWith('/mockup/v10/assets/audio/vo-montre-t1.mp3'));
    assert.equal(document.querySelector('#montre-toggle')?.dataset.audioState, 'paused');
    assert.equal(dom.window.__vitrineOfficial.state.format, 't1');
    assert.ok(calls.includes('template:COMMERCE-T1'));
    assert.equal(calls.filter((call) => call === 'template:COMMERCE-T1').length, 1, 'template selection commits once');

    click('#montre-back');
    await wait(20);
    assert.equal(activeRoute(), 's-formats-commerce', 'Commerce back returns to Commerce formats');

    dom.window.__vitrineOfficial.state.sector = 'resto';
    dom.window.__vitrineOfficial.state.format = 'r1';
    dom.window.__vitrineOfficial.goTo('s-montre', false);
    await wait(25);
    click('#montre-back');
    await wait(20);
    assert.equal(activeRoute(), 's-formats-resto', 'Restaurant back returns to Restaurant formats');

    dom.window.__vitrineOfficial.state.sector = 'beaute';
    dom.window.__vitrineOfficial.state.specialty = 'coiffeur';
    dom.window.__vitrineOfficial.state.format = 'b1';
    dom.window.__vitrineOfficial.goTo('s-montre', false);
    await wait(25);
    click('#montre-back');
    await wait(20);
    assert.equal(activeRoute(), 's-formats-beaute', 'Beauty back returns to Beauty formats');

    dom.window.__vitrineOfficial.state.sector = 'commerce';
    dom.window.__vitrineOfficial.state.format = 't1';
    dom.window.__vitrineOfficial.goTo('s-montre', false);
    await wait(25);
    click('#montre-next');
    await wait(20);
    assert.equal(activeRoute(), 's-questions');
    assert.ok(document.querySelector('#questions-next'));

    assert.equal(document.querySelector('#s-capture')?.classList.contains('is-active'), false);
    assert.equal(document.querySelector('#s-result')?.classList.contains('is-active'), false);
    assert.equal(document.querySelector('#s-abonnement')?.classList.contains('is-active'), false);
    assert.deepEqual(errors.map((error) => error.message), []);
    console.log('PASS V17 phase-1 JSDOM route, bridge callback and source-script smoke test.');
  } finally {
    dom.window.close();
  }
}

main().catch((error) => {
  console.error(error.stack || error);
  process.exitCode = 1;
});
