#!/usr/bin/env node
/* Contrôles statiques du Lot 3 — ne remplace pas les tests Android/device T1–T6. */
'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, '..');
const delivery = path.join(root, 'drafts/livraison-moteur-reception/app');
const product = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17');
const archive = path.join(root, 'docs/engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/02_MAQUETTE_BILINGUE_ACTUALISEE/MAQUETTE-BILINGUE');
const roots = [delivery, product, archive];
const read = (base, relative) => fs.readFileSync(path.join(base, relative), 'utf8');

const capturePath = path.join(root, 'drafts/livraison-moteur-reception/android/webview/app/src/main/java/com/vitrinevideo/delivery/CaptureActivity.java');
const capture = fs.readFileSync(capturePath, 'utf8');
assert.equal(capture.includes('camRatioBadge'), false, 'le champ camRatioBadge doit disparaître');
assert.match(capture, /TextView ratioBadge = new TextView\(this\);/);
assert.match(capture, /ratioBadge\.setText\("9:16 · Micro ouvert"\);/);
assert.equal(capture.includes('getMicrophoneActive()'), false, 'le badge de référence est fixe');
const reviewStart = capture.indexOf('private void openSceneReview(int sceneIndex)');
const reviewEnd = capture.indexOf('private void toggleReviewPlayPause()', reviewStart);
assert.ok(reviewStart >= 0 && reviewEnd > reviewStart);
const review = capture.slice(reviewStart, reviewEnd);
assert.ok(review.includes('mediaPlayer.playFile(new File(take.getFilePath()), revTextureView, true, true,'),
  'la relecture doit conserver loop=true et autoPlay=true');

for (const base of roots) {
  for (const relative of ['etapes/etapes.js', 'etapes/index.html', 'formats/formats.js',
    'formats/index.html', 'index.html', 'parcours/parcours.js', 'pass/index.html',
    'presentations/index.html']) {
    const text = read(base, relative);
    assert.ok(text.length > 0, `${base}: ${relative}`);
  }
  const welcome = read(base, 'etapes/etapes.js');
  assert.equal((welcome.match(/width="1420" height="1007"/g) || []).length, 3);
  assert.ok(welcome.includes('width="302" height="410"'));
  assert.ok(read(base, 'etapes/index.html').includes('width="580" height="290"'));
  const formats = read(base, 'formats/formats.js');
  assert.ok(formats.includes('img.width=760;img.height=428;'));
  assert.ok(formats.includes('headerImage.width=isR?831:841;headerImage.height=isR?201:198;'));
  assert.ok(read(base, 'formats/index.html').includes('width="841" height="198"'));
  assert.ok(read(base, 'index.html').includes('width="900" height="620"'));
  const parcours = read(base, 'parcours/parcours.js');
  assert.ok(parcours.includes("img.width=900;img.height=view==='secteurs'?450:520;"));
  assert.ok(read(base, 'pass/index.html').includes('width="841" height="198"'));
  assert.ok(read(base, 'presentations/index.html').includes('width="800" height="533"'));

  // Tous les tags img littéraux, y compris ceux dans les templates JS, ont leurs deux dimensions.
  for (const relative of ['etapes/etapes.js', 'etapes/index.html', 'formats/formats.js',
    'formats/index.html', 'index.html', 'parcours/parcours.js', 'pass/index.html',
    'presentations/index.html', 'pays/pays.js']) {
    const text = read(base, relative);
    for (const match of text.matchAll(/<img\b[^>]*>/gi)) {
      assert.ok(/\bwidth\s*=/.test(match[0]) && /\bheight\s*=/.test(match[0]),
        `${base}: img sans dimensions: ${match[0]}`);
    }
  }
}

// Le toggle et sa règle CSS sont intentionnellement couplés ; ne pas les supprimer
// en prétendant que l'un est sans effet.
for (const base of [product, archive]) {
  assert.ok(read(base, 'android-v17-bridge.js').includes("rootEl.classList.add('vv-scrolling')"));
  assert.ok(read(base, 'assets/touch.css').includes('html.vv-scrolling.vv-scrolling.vv-scrolling'));
}

// Les pages du delivery doivent charger les deux adaptateurs qui exercent réellement
// le flux natif, et pas seulement le bridge V17.
const pages = fs.readdirSync(delivery, { recursive: true })
  .filter(file => file.endsWith('.html')).map(file => file.split(path.sep).join('/'));
assert.equal(pages.length, 14);
for (const relative of pages) {
  const html = read(delivery, relative);
  assert.ok(html.includes('livraison-moteur-adapter.js'), `${relative}: adaptateur absent`);
  assert.ok(html.includes('livraison-moteur-native.js'), `${relative}: adaptateur natif absent`);
}

console.log('PASS Lot 3 statique : référence caméra/revue, dimensions, copies et toggle/CSS.');
console.log('NON VALIDÉ : compilation APK, exécution Android et tests device T1–T6.');
