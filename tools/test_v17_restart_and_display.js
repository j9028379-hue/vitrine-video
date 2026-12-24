#!/usr/bin/env node
// Contrat fondateur 2026-12-23 : « Recommencer gratuitement », Retour unique, marges système.
'use strict';
const fs = require('fs'), path = require('path'), assert = require('assert');
const { JSDOM } = require('jsdom');
const root = path.resolve(__dirname, '..');
const app = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17');
const mock = path.join(root, 'docs/engineering-archive/VITRINE_VIDEO_V17/VALIDATED_MOCKUP/02_MAQUETTE_BILINGUE_ACTUALISEE/MAQUETTE-BILINGUE');
const bridge = fs.readFileSync(path.join(app, 'android-v17-bridge.js'), 'utf8');
assert.strictEqual(bridge, fs.readFileSync(path.join(mock, 'android-v17-bridge.js'), 'utf8'), 'one bridge for mockup and product');
const ORIGIN = 'https://appassets.vitrinevideo.local/mockup/v17/';
const DRAFT = { language: 'fr', format: 't1', scene: 4, creationId: '11111111-2222-4333-8444-555555555555', answers: { nom: 'Chez Awa' } };
const RESULT = { videoId: 'video-test-0001', videoUrl: ORIGIN + 'scenes/x.mp4', creationId: '11111111-2222-4333-8444-555555555555' };

let withScenes = true;
function run(page, state, act, native) {
  const calls = [];
  // jsdom ne navigue pas : on observe l'adresse demandée par le pont.
  const src = bridge.replace(/location\.replace\(target\)/g, 'window.__went.push(target)');
  assert.notStrictEqual(src, bridge);
  const dom = new JSDOM('<!doctype html><html><head></head><body><main class="screen"></main></body></html>',
    { url: ORIGIN + page, runScripts: 'outside-only', pretendToBeVisual: true });
  const w = dom.window; w.__went = [];
  w.sessionStorage.setItem('vitrine-lot17-state', JSON.stringify({ ...DRAFT, ...state }));
  w.sessionStorage.setItem('vitrine-lot17-result', JSON.stringify(RESULT));
  w.sessionStorage.setItem('vitrine-preview-answers-t1', JSON.stringify({ 'q-nom': 'Chez Awa' }));
  w.sessionStorage.setItem('vitrine-lot17-native-template-v1', 'COMMERCE-T1');
  if (withScenes) w.sessionStorage.setItem('vitrine-lot17-capture-refs-v1', JSON.stringify({ version: 1, captures: [1, 2, 3, 4].map(scene => ({ scene, creationId: DRAFT.creationId, videoId: 'prise-' + scene, videoUri: ORIGIN + scene + '.mp4' })) }));
  dom.virtualConsole.removeAllListeners('jsdomError');
  dom.virtualConsole.on('jsdomError', e => { throw e.detail || e; });
  if (native) w.VitrineAndroid = { startNewSessionFromUi() { calls.push('reset'); w.VitrineNativeCallback.resetSessionToBlank('s-intro'); }, onTemplateSelected(id) { calls.push(id); } };
  w.eval(src);
  act(w);
  const out = { url: w.__went.pop() || '', state: JSON.parse(w.sessionStorage.getItem('vitrine-lot17-state')), result: w.sessionStorage.getItem('vitrine-lot17-result'), calls, dialog: !!w.document.querySelector('dialog'), refs: JSON.parse(w.sessionStorage.getItem('vitrine-lot17-capture-refs-v1') || '{"captures":[]}').captures.length, typed: w.sessionStorage.getItem('vitrine-preview-answers-t1'), style: w.document.documentElement.style };
  w.close();
  return out;
}
const send = (type, detail) => w => w.document.querySelector('main').dispatchEvent(new w.CustomEvent(type, { bubbles: true, cancelable: true, detail }));
const sectors = [
  [{ sector: 'commerce' }, 'formats/index.html?lang=fr&secteur=commerce'],
  [{ sector: 'restauration', format: 'r1' }, 'formats/index.html?lang=fr&secteur=restauration'],
  [{ sector: 'beaute', specialty: 'coiffeuse', format: 'b1' }, 'parcours/index.html?lang=fr&ecran=formats-beaute&specialite=coiffeuse']
];
const restarts = [
  ['resultat/index.html', 'vitrine:result-action', { action: 'restart' }],
  ['etapes/index.html?ecran=abonnement', 'vitrine:etapes-action', { screen: 'abonnement', action: 'restart' }],
  ['renouvellement/index.html', 'vitrine:renouvellement-action', { action: 'restart' }],
  ['pass/index.html', 'vitrine:pass-action', { action: 'restart' }]
];
let n = 0;
for (const native of [true, false]) for (const [state, target] of sectors) for (const [page, type, detail] of restarts) {
  const r = run(page, state, send(type, detail), native);
  const label = `${type} ${state.sector} native=${native}`;
  if (type === 'vitrine:result-action') {
    // Aperçu final : vidéo et scènes supprimées, réponses gardées, modèles du même secteur.
    assert.strictEqual(r.url, ORIGIN + target, label);
    assert.deepStrictEqual(r.state.answers, DRAFT.answers, label);
    assert.strictEqual(r.state.creationId, null, label);
    assert.strictEqual(r.result, null, label);
    assert.strictEqual(r.typed, null, label);
    assert.strictEqual(r.refs, 0, label);
    assert.strictEqual(r.calls.length, native ? 1 : 0, label);
  } else {
    // Même libellé ailleurs : prévisualisation finale, rien n'est effacé.
    assert.ok(r.url.startsWith(ORIGIN + 'resultat/index.html'), label);
    assert.deepStrictEqual(r.state.answers, DRAFT.answers, label);
    assert.strictEqual(r.state.creationId, DRAFT.creationId, label);
    assert.ok(r.result && r.typed, label);
    assert.strictEqual(r.refs, 4, label);
    assert.strictEqual(r.calls.length, 0, label);
  }
  n++;
}
// Choix du modèle, sans scène filmée : la suite s'ouvre toujours, sans fenêtre.
withScenes = false;
let m = 0;
const pick = (page, state, type, detail, native, target, id) => {
  const r = run(page, state, send(type, detail), native), same = id === 'COMMERCE-T1';
  assert.strictEqual(r.url, ORIGIN + target, id);
  assert.strictEqual(r.dialog, false, id);
  assert.deepStrictEqual(r.calls, native && !same ? [id] : [], id);
  assert.deepStrictEqual(r.state.answers, DRAFT.answers, id);
  assert.strictEqual(r.refs, 0, id);
  m++;
};
for (const native of [true, false]) {
  for (const f of ['t1', 't2', 't3', 't4']) pick('formats/index.html?secteur=commerce', { sector: 'commerce' }, 'vitrine:formats-action', { action: 'select', sector: 'commerce', format: f }, native, `index.html?lang=fr&format=${f}`, `COMMERCE-T${f[1]}`);
  for (const f of ['r1', 'r2', 'r3', 'r4']) pick('formats/index.html?secteur=restauration', { sector: 'restauration' }, 'vitrine:formats-action', { action: 'select', sector: 'restauration', format: f }, native, `index.html?lang=fr&format=${f}`, `RESTAURATION-T${f === 'r4' ? 5 : f[1]}`);
  for (const s of ['coiffeur', 'coiffeuse', 'estheticienne']) for (const f of ['b1', 'b2', 'b4']) pick('parcours/index.html?ecran=formats-beaute', { sector: 'beaute', specialty: s }, 'vitrine:parcours-action', { screen: 'formats-beaute', action: 'select', choice: f, specialty: s }, native, `index.html?lang=fr&format=${f}&specialite=${s}`, `BEAUTE-${s.toUpperCase()}-T${f[1]}`);
}
assert.ok(!bridge.includes('vitrine-template-confirm'));
withScenes = true;
// Retour Android sur la prévisualisation finale : rien ne bouge, tout est gardé.
let r = run('resultat/index.html', sectors[0][0], w => assert.strictEqual(w.VitrineNativeCallback.handleAndroidBack(), 'HANDLED'), true);
assert.strictEqual(r.url, '');
assert.deepStrictEqual(r.state.answers, DRAFT.answers); assert.ok(r.result); assert.strictEqual(r.state.creationId, DRAFT.creationId);
// Paiement non confirmé : « Continuer gratuitement » garde la vidéo, « Réessayer » rouvre les offres.
r = run('suite/index.html?ecran=echec', sectors[0][0], send('vitrine:suite-action', { screen: 'echec', action: 'restart' }), true);
assert.ok(r.url.startsWith(ORIGIN + 'resultat/index.html')); assert.ok(r.result);
r = run('suite/index.html?ecran=echec', sectors[0][0], send('vitrine:suite-action', { screen: 'echec', action: 'retry' }), true);
assert.ok(r.url.startsWith(ORIGIN + 'pass/index.html')); assert.ok(r.result);
// Marges système appliquées à la page.
r = run('suite/index.html?ecran=questions&format=t1', sectors[0][0], w => w.VitrineNativeCallback.applySystemInsets(30, 0, 24, 0, 0), true);
assert.strictEqual(r.style.getPropertyValue('--vitrine-inset-top'), '30px');
assert.strictEqual(r.style.getPropertyValue('--vitrine-inset-bottom'), '24px');
for (const dir of [app, mock]) {
  const css = fs.readFileSync(path.join(dir, 'assets/touch.css'), 'utf8');
  for (const rule of ['100dvh', 'scrollbar-width:none', 'position:fixed!important;top:0!important;right:0!important', '--vitrine-inset-top']) assert.ok(css.includes(rule), rule);
  assert.ok(fs.readFileSync(path.join(dir, 'renouvellement/index.html'), 'utf8').includes('touch.css'));
}
console.log(`PASS V17 restart and display contract: ${n} restarts (only the final preview erases), ${m} model choices without dialog, one Back handler, system insets applied.`);
