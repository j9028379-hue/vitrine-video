'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const draft = path.resolve(__dirname, '..');
const app = path.join(draft, 'app');
const contractsSource = fs.readFileSync(path.join(app, 'pack-contracts.js'), 'utf8');
const contracts = JSON.parse(fs.readFileSync(path.join(app, 'pack-contracts.json'), 'utf8'));
const adapter = fs.readFileSync(path.join(app, 'livraison-moteur-adapter.js'), 'utf8');
const nativeBridge = fs.readFileSync(path.join(app, 'livraison-moteur-native.js'), 'utf8');
const OUT = 'vitrine:livraison-moteur';
const IN = 'vitrine:livraison-moteur:entree';
const STATE_KEY = 'vitrine-livraison-moteur-state-v1';

function dom(url, html = '<!doctype html><html><body></body></html>', stored = null) {
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', () => {});
  const instance = new JSDOM(html, { url, runScripts: 'outside-only', pretendToBeVisual: true, virtualConsole });
  if (stored) instance.window.sessionStorage.setItem(STATE_KEY, JSON.stringify(stored));
  return instance;
}

function loadContracts(window) { window.eval(contractsSource); }
function loadAdapter(window) {
  window.eval(adapter);
  window.dispatchEvent(new window.Event('load'));
}
function state(format, answers = {}) {
  return {
    language: 'fr', sector: format.startsWith('t') ? 'commerce' : 'restauration', format,
    specialty: null, scene: 1, answers, captures: {}, render: {
      requestId: null, creationId: null, renderStatus: 'pending', progress: null,
      videoId: null, videoUri: null, posterUri: null, duration: null,
      aspectRatio: null, errorMessage: null
    }
  };
}
function action(window, type, detail) {
  window.document.dispatchEvent(new window.CustomEvent(type, { detail, bubbles: true, cancelable: true }));
}

function testContracts() {
  assert.equal(Object.keys(contracts.templates).length, 8);
  assert.deepEqual(contracts.templates.t1.durations, [8, 10, 9, 11]);
  assert.deepEqual(contracts.templates.t1.keptDurations, [6, 8, 7, 9]);
  assert.deepEqual(contracts.templates.t2.durations, [6, 8, 7, 9]);
  assert.equal(contracts.templates.t3.fields.find(field => field.id === 'q-accroche').engineKey, 'demonstration');
  assert.equal(contracts.templates.t3.fields.find(field => field.id === 'q-prix').required, false);
  assert.equal(contracts.templates.t4.fields.find(field => field.id === 'q-fin').required, false);
  assert.equal(contracts.templates.t4.fields.find(field => field.id === 'q-fin').requiredKey, true);
  assert.equal(contracts.templates.r4.fields.find(field => field.id === 'q-produit').engineKey, 'offre');
  assert.equal(contracts.templates.r4.fields.find(field => field.id === 'q-accroche').engineKey, 'contenu');
  assert.match(contracts.templates.t1.packSha256, /^e916aabedc76/);
  for (const pack of Object.values(contracts.templates)) {
    assert.match(pack.asset, /^packages\/.+\.zip$/);
    assert.match(pack.packSha256, /^[0-9a-f]{64}$/);
    assert.equal(pack.durations.length, 4);
  }
}

function testEngineFields() {
  for (const [format, pack] of Object.entries(contracts.templates)) {
    const answers = Object.fromEntries(pack.fields.map(field => [field.id, field.required ? `valeur-${field.id}` : '']));
    const instance = dom(`https://app.test/mockup/v17/suite/index.html?ecran=questions&format=${format}&lang=fr`, undefined, state(format, answers));
    const requests = [];
    instance.window.addEventListener(OUT, event => requests.push(event.detail));
    loadContracts(instance.window);
    loadAdapter(instance.window);
    action(instance.window, 'vitrine:suite-action', {
      screen: 'questions', action: 'next', format, answers
    });
    const request = requests.find(item => item.operation === 'reponses');
    assert.ok(request, `réponses ${format}`);
    assert.equal(request.templateId, pack.templateId);
    assert.equal(request.packAsset, pack.asset);
    assert.equal(request.packSha256, pack.packSha256);
    const expected = {};
    for (const field of pack.fields) {
      const value = answers[field.id] || '';
      if (value || field.requiredKey) expected[field.engineKey] = value;
    }
    assert.deepEqual({ ...request.engineFields }, expected, `clés moteur ${format}`);
    assert.deepEqual(Object.keys(request.fields).sort(), Object.keys(answers).sort(), `IDs WebView conservés ${format}`);
    assert.equal(request.fields.nom, undefined, `aucun alias moteur dans fields ${format}`);
    instance.window.close();
  }
}

function testOptionalFormFields() {
  const html = fs.readFileSync(path.join(app, 'suite/index.html'), 'utf8');
  for (const [format, optionalId] of [['t3', 'q-prix'], ['t4', 'q-fin'], ['r1', 'q-accroche']]) {
    const instance = dom(`https://app.test/mockup/v17/suite/index.html?ecran=questions&format=${format}&lang=fr`, html);
    loadContracts(instance.window);
    instance.window.eval(fs.readFileSync(path.join(app, 'suite/questions-v10.js'), 'utf8'));
    instance.window.eval(fs.readFileSync(path.join(app, 'suite/suite.js'), 'utf8'));
    const input = instance.window.document.getElementById(optionalId);
    assert.ok(input, `${optionalId} présent`);
    assert.equal(input.required, false, `${optionalId} facultatif`);
    for (const field of instance.window.document.querySelectorAll('#form input')) {
      if (field.required) field.value = `valeur-${field.name}`;
    }
    let submitted = null;
    instance.window.document.addEventListener('vitrine:suite-action', event => {
      if (event.detail.action === 'next') submitted = event.detail;
    });
    instance.window.document.getElementById('form').dispatchEvent(new instance.window.Event('submit', { bubbles: true, cancelable: true }));
    assert.ok(submitted, `formulaire ${format} soumis sans remplissage facultatif`);
    assert.equal(submitted.answers[optionalId], '');
    instance.window.close();
  }
}

function testRequiredFieldFocus() {
  const html = fs.readFileSync(path.join(app, 'suite/index.html'), 'utf8');
  const instance = dom('https://app.test/mockup/v17/suite/index.html?ecran=questions&format=t1&lang=fr', html);
  loadContracts(instance.window);
  instance.window.eval(fs.readFileSync(path.join(app, 'suite/questions-v10.js'), 'utf8'));
  instance.window.eval(fs.readFileSync(path.join(app, 'suite/devise.js'), 'utf8'));
  instance.window.eval(fs.readFileSync(path.join(app, 'suite/suite.js'), 'utf8'));
  const document = instance.window.document;
  const form = document.getElementById('form');
  const inputs = [...form.querySelectorAll('input')];
  for (const input of inputs) {
    if (!input.required || input.id === 'q-nom' || input.id === 'q-produit') continue;
    input.value = input.id === 'q-prix' ? '1000' : `valeur-${input.id}`;
  }
  let submitted = null;
  document.addEventListener('vitrine:suite-action', event => {
    if (event.detail.action === 'next') submitted = event.detail;
  });
  form.dispatchEvent(new instance.window.Event('submit', { bubbles: true, cancelable: true }));
  assert.equal(document.activeElement.id, 'q-nom', 'le premier champ obligatoire vide reçoit le focus');
  assert.equal(submitted, null, 'un formulaire incomplet n’est pas envoyé');
  const first = document.getElementById('q-nom');
  first.value = 'Boutique';
  first.dispatchEvent(new instance.window.Event('input', { bubbles: true }));
  form.dispatchEvent(new instance.window.Event('submit', { bubbles: true, cancelable: true }));
  assert.equal(document.activeElement.id, 'q-produit', 'le focus suit le prochain champ manquant');
  const second = document.getElementById('q-produit');
  second.value = 'Riz au poulet';
  second.dispatchEvent(new instance.window.Event('input', { bubbles: true }));
  form.dispatchEvent(new instance.window.Event('submit', { bubbles: true, cancelable: true }));
  assert.ok(submitted, 'le formulaire complet est envoyé après correction');
  assert.equal(submitted.answers['q-nom'], 'Boutique');
  assert.equal(submitted.answers['q-produit'], 'Riz au poulet');
  instance.window.close();
}

function testOutputCallback() {
  const stored = state('t1');
  stored.credits = 3;
  stored.creationId = 'creation-1';
  stored.render = { ...stored.render, requestId: 'render-1', creationId: 'creation-1', renderStatus: 'ready', videoId: 'film-1', videoUri: 'https://media.test/film.mp4' };
  const instance = dom('https://app.test/mockup/v17/resultat/index.html?format=t1&lang=fr', undefined, stored);
  const states = [];
  const actions = [];
  const requests = [];
  instance.window.vitrineResultat = {
    setState: value => states.push(value),
    setRenderResult: () => {},
    setActionState: value => actions.push(value)
  };
  loadContracts(instance.window);
  loadAdapter(instance.window);
  instance.window.addEventListener(OUT, event => requests.push(event.detail));
  instance.window.document.dispatchEvent(new instance.window.CustomEvent('vitrine:result-action', {
    bubbles: true, cancelable: true,
    detail: { action: 'save', videoId: 'film-1' }
  }));
  const request = requests.find(item => item.operation === 'enregistrer');
  assert.ok(request, 'la sortie est corrélée à sa propre demande');
  assert.equal(request.creationId, 'creation-1');
  instance.window.document.dispatchEvent(new instance.window.CustomEvent('vitrine:result-action', {
    bubbles: true, cancelable: true, detail: { action: 'share', videoId: 'film-1' }
  }));
  assert.equal(requests.filter(item => item.operation === 'partager').length, 0, 'une seconde sortie ne remplace pas la première');
  instance.window.dispatchEvent(new instance.window.CustomEvent(IN, { detail: {
    operation: 'sortie', requestId: request.requestId, creationId: 'autre-creation', action: 'enregistrer', status: 'success', videoId: 'film-1', credits: 0
  } }));
  assert.equal(instance.window.vitrineLivraisonMoteur.getState().credits, 3, 'une mauvaise création est ignorée');
  assert.ok(instance.window.vitrineLivraisonMoteur.getState().pendingOutput, 'la demande reste ouverte après une réponse incompatible');
  instance.window.dispatchEvent(new instance.window.CustomEvent(IN, { detail: {
    operation: 'sortie', requestId: request.requestId, creationId: 'creation-1', action: 'enregistrer', status: 'success', videoId: 'film-1', credits: 2
  } }));
  assert.equal(instance.window.vitrineLivraisonMoteur.getState().credits, 2);
  assert.equal(actions.at(-1).action, 'save');
  assert.equal(actions.at(-1).status, 'success');
  assert.ok(states.some(value => value.credits === 2));
  instance.window.dispatchEvent(new instance.window.CustomEvent(IN, { detail: {
    operation: 'sortie', requestId: request.requestId, creationId: 'creation-1', action: 'enregistrer', status: 'success', videoId: 'film-1', credits: 0
  } }));
  assert.equal(instance.window.vitrineLivraisonMoteur.getState().credits, 2, 'une sortie tardive ne change plus les crédits');
  instance.window.close();
}

function testNativeTransport() {
  const instance = dom('https://app.test/mockup/v17/index.html');
  const requests = [];
  instance.window.__vitrineNative = { request: value => requests.push(JSON.parse(value)) };
  instance.window.eval(nativeBridge);
  instance.window.dispatchEvent(new instance.window.CustomEvent(OUT, { detail: { operation: 'filmer', requestId: 'native-1' } }));
  assert.equal(requests.length, 1);
  assert.equal(requests[0].requestId, 'native-1');
  let received = null;
  instance.window.addEventListener(IN, event => { received = event.detail; });
  assert.equal(instance.window.__vitrineNativeReceive(JSON.stringify({ operation: 'progression', progress: 42 })), true);
  assert.equal(received.progress, 42);
  assert.equal(instance.window.__vitrineNativeReceive('{bad json'), false);
  instance.window.close();

  const playbackState = state('t1');
  playbackState.captures['1'] = { videoId: 'take-1', videoUri: 'https://media.test/take.mp4', validated: false };
  const playback = dom('https://app.test/mockup/v17/index.html', '<!doctype html><html><body><video></video></body></html>', playbackState);
  const playbackRequests = [];
  playback.window.__vitrineNative = { request: value => playbackRequests.push(JSON.parse(value)) };
  loadContracts(playback.window);
  loadAdapter(playback.window);
  playback.window.eval(nativeBridge);
  playback.window.document.querySelector('video').dispatchEvent(new playback.window.MouseEvent('click', { bubbles: true }));
  assert.equal(playbackRequests.some(request => request.operation === 'lecture'), false, 'le lecteur V17 ne délègue plus à l’ancien player natif');
  assert.equal(playbackRequests.length, 0, 'un clic sur <video> ne produit aucune intention native');
  playback.window.close();

  const browser = dom('https://app.test/mockup/v17/index.html');
  browser.window.eval(nativeBridge);
  assert.equal(browser.window.__vitrineNativeReceive, undefined, 'aucun pont exposé sans hôte Android');
  browser.window.close();
}

try {
  testContracts();
  testEngineFields();
  testOptionalFormFields();
  testRequiredFieldFocus();
  testOutputCallback();
  testNativeTransport();
  console.log('PASS contrats de packs : clés, durées, champs facultatifs et transport natif.');
} catch (error) {
  console.error(error);
  process.exitCode = 1;
}
