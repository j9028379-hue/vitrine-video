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

const sources = {
  'etapes/index.html': '8be5a6cf6067ceed953f7e318bed0ffc0da1be85d99aac4d65eefbbbd393e286',
  'etapes/etapes.css': 'b68dc41a3b31dae62c79105f4fd377d9630fb22b28103e928cc28d5c5a05da8a',
  'etapes/etapes.js': 'ea25369815307d4fb0de05f72ddcca15af683f0d227e4850ecaa58baed6174d3',
  'parcours/index.html': '92739aeeeeaf39e5bb9eaa82c39b96afc143f0506240c599d8987964f5cc7747',
  'parcours/parcours.css': 'a594b1475f4a846201ca314ce9cdc8da5bd4b613c00a8ae723af3f02791d36f6',
  'parcours/parcours.js': '149a1d8d1789e7ff27c857535aeef501537749c26dea6c02b5f2cda9bdab97f0',
  'presentations/index.html': 'bbc94112c83df59d6bf3fff3d9c6249725fce622dba3078dba8d80bf5145a7cd',
  'presentations/presentation.css': 'fc0625b3253b742cb473ee466610f635840f226978e68aed40de72f108a60826',
  'presentations/presentation.js': '492919e7721e3034ad638d4141216ed0dc965aa134f3ae6b3da195d6cc28bce2',
  'formats/index.html': 'a49758e295d9114428f43fd11653aef05c3b317681396d3f4ef33511b5161374',
  'formats/formats.css': 'd32a6f7e4b3bdb6e839d36f5f92158a5e571a4def330f95f2052928186e22b63',
  'formats/formats.js': '5970ad9888fba4e5052b8cf7e9e9983f2b7f966a9f032825aa1b05c78e65ed9a',
  'index.html': 'c1d8388361ec8de504fb2328ba24c0baab5f60a5fefda2cf3adad3f7d532511b',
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
