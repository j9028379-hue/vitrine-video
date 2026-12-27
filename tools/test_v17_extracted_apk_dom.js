#!/usr/bin/env node
/*
 * Independent V17 DOM journey against files extracted from a real APK.
 *
 * This program deliberately has no fallback to the repository's source assets.
 * --assets must point to the extracted APK's assets/ directory. The native
 * endpoint and JSDOM media APIs are test doubles, not CameraX/Media3 proof.
 */
'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const { JSDOM, VirtualConsole } = require('jsdom');

const STATE_KEY = 'vitrine-livraison-moteur-state-v1';
const ORIGIN = 'https://appassets.vitrinevideo.local/mockup/v17/';
const CREATION = '11111111-1111-4111-8111-111111111111';
const wait = ms => new Promise(resolve => setTimeout(resolve, ms));

function parseArgs(argv) {
  const args = { assets: null, output: null };
  for (let i = 0; i < argv.length; i += 1) {
    if (argv[i] === '--assets') args.assets = argv[++i];
    else if (argv[i] === '--output') args.output = argv[++i];
    else throw new Error(`argument inconnu: ${argv[i]}`);
  }
  if (!args.assets) throw new Error('--assets <APK_EXTRAIT/assets> est obligatoire');
  args.assets = path.resolve(args.assets);
  if (!fs.existsSync(path.join(args.assets, 'mockup/v17'))) {
    throw new Error(`racine d'assets V17 extraite introuvable: ${args.assets}`);
  }
  if (args.output) args.output = path.resolve(args.output);
  return args;
}

const args = parseArgs(process.argv.slice(2));
const filesRead = [];
function readExtracted(relative) {
  const target = path.resolve(args.assets, relative);
  const root = args.assets + path.sep;
  if (!target.startsWith(root)) throw new Error(`chemin hors extraction: ${relative}`);
  if (!fs.statSync(target).isFile() || fs.statSync(target).size === 0) {
    throw new Error(`fichier extrait absent/vide: ${relative}`);
  }
  filesRead.push(relative);
  return fs.readFileSync(target, 'utf8');
}

function state(w) {
  return JSON.parse(w.sessionStorage.getItem(STATE_KEY));
}

function snapshot(w) {
  return JSON.parse(JSON.stringify(state(w)));
}

function lastUrl(w) {
  return w.__went.length ? new URL(w.__went[w.__went.length - 1]) : null;
}

function installMediaDoubles(w) {
  // JSDOM has no media implementation. These doubles only make the real page
  // scripts reachable; they do not decode or validate any media bytes.
  for (const element of w.document.querySelectorAll('video, audio')) {
    let paused = true;
    try {
      Object.defineProperty(element, 'paused', { configurable: true, get: () => paused });
      Object.defineProperty(element, 'ended', { configurable: true, get: () => false });
      Object.defineProperty(element, 'duration', { configurable: true, get: () => 30 });
      if (element.tagName === 'VIDEO') {
        Object.defineProperty(element, 'videoWidth', { configurable: true, get: () => 720 });
        Object.defineProperty(element, 'videoHeight', { configurable: true, get: () => 1280 });
      }
    } catch (_) {
      // The page still gets callable media methods below.
    }
    element.load = () => {
      const event = element.tagName === 'VIDEO' ? 'loadeddata' : 'loadedmetadata';
      w.setTimeout(() => element.dispatchEvent(new w.Event(event)), 0);
    };
    element.play = () => {
      paused = false;
      element.dispatchEvent(new w.Event('play'));
      return Promise.resolve();
    };
    element.pause = () => {
      paused = true;
      element.dispatchEvent(new w.Event('pause'));
    };
  }
  if (w.HTMLDialogElement) {
    w.HTMLDialogElement.prototype.showModal = function showModal() { this.setAttribute('open', ''); };
  }
  w.scrollTo = () => {};
  if (w.Element) w.Element.prototype.scrollIntoView = () => {};
}

function makeContext(w) {
  // Keep the extracted adapter byte-for-byte intact. JSDOM's Location.replace
  // is non-configurable, so only the adapter's global location binding is
  // redirected to a recording sink; the DOM itself remains a real JSDOM document.
  const location = {
    href: w.location.href,
    pathname: w.location.pathname,
    search: w.location.search,
    replace(target) { w.__went.push(String(target)); }
  };
  const context = vm.createContext({
    window: w,
    document: w.document,
    location,
    sessionStorage: w.sessionStorage,
    CustomEvent: w.CustomEvent,
    URL: w.URL,
    URLSearchParams: w.URLSearchParams,
    console,
    setTimeout: w.setTimeout.bind(w),
    clearTimeout: w.clearTimeout.bind(w)
  });
  return { context, location };
}

const PAGE_SCRIPTS = [
  ['avant-tournage/', ['avant-tournage/avant-tournage.js']],
  ['scenes/guide.html', ['scenes/donnees-scenes.js', 'scenes/guide.js']],
  ['previsualisation/', ['scenes/donnees-scenes.js', 'previsualisation/vue.js']],
  ['suite/', ['suite/questions-v10.js', 'suite/devise.js', 'suite/suite.js']],
  ['resultat/', ['resultat/resultat.js']],
  ['etapes/', ['etapes/etapes.js']]
];

function scriptsFor(page) {
  const relative = page.split('?')[0];
  for (const [prefix, scripts] of PAGE_SCRIPTS) {
    if (relative.startsWith(prefix)) return scripts;
  }
  throw new Error(`page V17 non prévue par le harness: ${relative}`);
}

async function openPage(page, saved, options = {}) {
  const html = readExtracted(`mockup/v17/${page.split('?')[0]}`);
  const virtualConsole = new VirtualConsole();
  const errors = [];
  virtualConsole.on('jsdomError', error => errors.push(error));
  const dom = new JSDOM(html, {
    url: ORIGIN + page,
    runScripts: 'outside-only',
    pretendToBeVisual: true,
    virtualConsole
  });
  const w = dom.window;
  w.__went = [];
  w.__requests = [];
  w.__pageErrors = errors;
  if (options.native !== false) {
    w.__vitrineNative = {
      request: raw => w.__requests.push(JSON.parse(raw)),
      hasPermissions: () => true
    };
  }
  if (saved !== undefined && saved !== null) {
    w.sessionStorage.setItem(STATE_KEY, JSON.stringify(saved));
  }
  installMediaDoubles(w);
  // Real V17 page scripts are evaluated from the extracted APK first, just as
  // they execute before DeliveryMainActivity injects the delivery adapter.
  for (const script of scriptsFor(page)) w.eval(readExtracted(`mockup/v17/${script}`));
  const { context } = makeContext(w);
  if (options.adapter !== false) {
    for (const script of ['pack-contracts.js', 'livraison-moteur-native.js', 'livraison-moteur-adapter.js']) {
      vm.runInContext(readExtracted(script), context, { filename: `APK:${script}` });
    }
  }
  w.dispatchEvent(new w.Event('load'));
  await wait(options.wait || 45);
  if (errors.length) throw new Error(`erreur JSDOM ${page}: ${errors.map(String).join(' | ')}`);
  return w;
}

function click(w, selector) {
  const element = w.document.querySelector(selector);
  assert.ok(element, `bouton absent: ${selector}`);
  assert.equal(element.disabled, false, `bouton désactivé: ${selector}`);
  element.click();
}

function receive(w, detail) {
  assert.equal(typeof w.__vitrineNativeReceive, 'function', 'réception natif simulé absente');
  assert.equal(w.__vitrineNativeReceive(JSON.stringify(detail)), true, 'réponse natif simulé rejetée par le transport');
  return detail;
}

function assertResponseIgnored(w, detail) {
  const before = snapshot(w);
  const navigationCount = w.__went.length;
  assert.equal(w.__vitrineNativeReceive(JSON.stringify(detail)), true);
  assert.deepEqual(snapshot(w), before, 'une réponse orpheline a modifié la session');
  assert.equal(w.__went.length, navigationCount, 'une réponse orpheline a navigué');
}

function request(w, operation) {
  const found = w.__requests.filter(item => item.operation === operation);
  assert.ok(found.length > 0, `intention ${operation} absente`);
  return found[found.length - 1];
}

function assertCommon(requestValue, scene, creationId = CREATION) {
  assert.equal(requestValue.scene, scene);
  assert.equal(requestValue.creationId, creationId);
  assert.equal(requestValue.templateId, 'COMMERCE-T1');
  assert.match(requestValue.requestId, /^livraison-/);
}

function captureDetail(requestValue, scene, validated = false) {
  return {
    operation: 'video-scene',
    requestId: requestValue.requestId,
    creationId: requestValue.creationId,
    scene,
    sceneId: `S${scene}`,
    videoId: `capture-${scene}`,
    videoUri: `https://media.test/capture-${scene}.mp4`,
    posterUri: `https://media.test/poster-${scene}.jpg`,
    validated
  };
}

async function openGuide(wState, scene) {
  const w = await openPage(`scenes/guide.html?scene=${scene}&format=t1&lang=fr`, wState);
  click(w, '#flow-start');
  assert.ok(lastUrl(w).pathname.endsWith('/avant-tournage/parle-fort.html'));
  assert.equal(lastUrl(w).searchParams.get('scene'), String(scene));
  const next = snapshot(w);
  w.close();
  return next;
}

async function filmAndPreview(wState, scene) {
  let w = await openPage(`avant-tournage/parle-fort.html?scene=${scene}&format=t1&lang=fr`, wState);
  click(w, '#film-intro-start');
  const filming = request(w, 'filmer');
  assertCommon(filming, scene);
  // A click emits an intent only. No take, URI or navigation may be invented by
  // the Web page before the native transport returns a correlated response.
  assert.equal(w.__went.length, 0, 'le clic filmer ne doit pas naviguer sans réponse native');
  assert.equal(state(w).captures[String(scene)], undefined, 'le clic filmer ne doit pas créer une capture');
  const captureResponse = captureDetail(filming, scene);
  assert.equal(captureResponse.requestId, filming.requestId);
  assert.equal(captureResponse.creationId, filming.creationId);
  assertResponseIgnored(w, { ...captureResponse, requestId: 'livraison-orpheline' });
  receive(w, captureResponse);
  assert.ok(lastUrl(w).pathname.endsWith('/previsualisation/vue.html'));
  const captured = state(w).captures[String(scene)];
  assert.equal(captured.videoId, `capture-${scene}`);
  assert.equal(captured.videoUri, captureResponse.videoUri);
  assert.equal(captured.posterUri, captureResponse.posterUri);
  assert.equal(captured.sceneId, captureResponse.sceneId);
  assert.equal(captured.requestId, filming.requestId);
  assert.equal(captured.creationId, filming.creationId);
  const previewState = snapshot(w);
  w.close();

  w = await openPage(`previsualisation/vue.html?scene=${scene}&format=t1&lang=fr`, previewState);
  // The real review script enables Suivant only after its extracted media
  // double emits loadeddata. A click before that would not prove validation.
  await wait(20);
  assert.equal(w.document.querySelector('#flow-next').disabled, false);
  click(w, '#flow-next');
  const validation = request(w, 'valider-scène');
  assertCommon(validation, scene);
  assert.equal(validation.videoId, captured.videoId);
  assert.equal(validation.sceneId, captured.sceneId);
  assert.equal(validation.advance, scene === 4 ? 'editing' : 'next-scene');
  assert.equal(w.__went.length, 0, 'la validation ne doit pas naviguer avant la réponse native');
  assert.notEqual(state(w).captures[String(scene)].validated, true);
  const validationResponse = {
    ...captureDetail(validation, scene, true),
    advance: scene === 4 ? 'editing' : 'next-scene'
  };
  assert.equal(validationResponse.requestId, validation.requestId);
  assert.equal(validationResponse.creationId, validation.creationId);
  receive(w, validationResponse);
  const after = snapshot(w);
  assert.equal(after.captures[String(scene)].validated, true);
  assert.equal(after.captures[String(scene)].videoUri, validationResponse.videoUri);
  assert.equal(after.captures[String(scene)].posterUri, validationResponse.posterUri);
  assert.equal(after.captures[String(scene)].requestId, validation.requestId);
  assert.equal(after.captures[String(scene)].creationId, validation.creationId);
  let montage = null;
  if (scene < 4) {
    assert.ok(lastUrl(w).pathname.endsWith('/scenes/guide.html'));
    assert.equal(lastUrl(w).searchParams.get('scene'), String(scene + 1));
  } else {
    montage = request(w, 'lancer-montage');
    assertCommon(montage, scene);
    assert.equal(montage.requestId, after.render.requestId);
    assert.equal(montage.creationId, after.render.creationId);
    assert.deepEqual(montage.scenes, [1, 2, 3, 4].map(number => ({
      scene: number, videoId: after.captures[String(number)].videoId
    })));
    assert.equal(montage.retry, false);
  }
  w.close();
  return { after, validation, montage };
}

async function runJourney() {
  const steps = [];
  const initial = {
    language: 'fr', sector: 'commerce', format: 't1', scene: 1,
    creationId: CREATION, answers: { 'q-nom': 'Chez Awa' }, captures: {},
    render: { renderStatus: 'pending' }
  };

  // 1–2. Consigne scène 1 -> Parle fort -> intention filmer.
  let w = await openPage('avant-tournage/guide-intro.html?scene=1&format=t1&lang=fr', initial);
  click(w, '#guide-intro-next');
  assert.ok(lastUrl(w).pathname.endsWith('/scenes/guide.html'));
  assert.equal(lastUrl(w).searchParams.get('scene'), '1');
  let current = snapshot(w);
  steps.push('consigne-scène-1 -> guide');
  w.close();

  current = await openGuide(current, 1);
  steps.push('guide-scène-1 -> Parle fort');
  const filmResult = await filmAndPreview(current, 1);
  current = filmResult.after;
  steps.push('filmer/scène-1 -> validation/scène-1');

  // 3–12. Les scènes 2, 3 et 4 suivent le même circuit réel, avec leurs propres
  // requestId, sceneId, videoId et URI. La scène 4 déclenche le montage.
  let montageResult = null;
  for (const scene of [2, 3, 4]) {
    current = await openGuide(current, scene);
    const result = await filmAndPreview(current, scene);
    current = result.after;
    if (scene === 4) montageResult = result;
    if (scene < 4) {
      assert.equal(current.scene, scene + 1);
      assert.ok(current.captures[String(scene)].validated);
    }
    steps.push(`filmer/validation/scène-${scene}`);
  }
  assert.equal(current.scene, 4);
  assert.equal(Object.keys(current.captures).length, 4);
  assert.ok(montageResult && montageResult.montage, 'lancer-montage absent après la scène 4');

  // The last filmAndPreview call has already emitted lancer-montage. Reopen the
  // loading page with the persisted state and inspect the actual loading UI.
  const montageRequest = montageResult.montage;
  assert.match(montageRequest.requestId, /^livraison-montage-/);
  assert.equal(montageRequest.requestId, current.render.requestId);
  assert.equal(montageRequest.creationId, current.render.creationId);
  assert.equal(current.render.renderStatus, 'pending');
  w = await openPage('suite/index.html?ecran=chargement&format=t1&lang=fr', current);
  const renderRequest = current.render.requestId;
  const renderCreation = current.render.creationId;
  assertResponseIgnored(w, { operation: 'progression', requestId: 'livraison-orpheline', creationId: renderCreation, progress: 25 });
  receive(w, { operation: 'progression', requestId: renderRequest, creationId: renderCreation, progress: 25 });
  assert.equal(state(w).render.progress, 25);
  assert.equal(w.document.querySelector('.ring-value').textContent, '25 %');
  steps.push('validation/scène-4 -> lancer-montage -> progression');

  const finalResponse = {
    operation: 'video-finale', requestId: renderRequest, creationId: renderCreation,
    videoId: 'final-video', videoUri: 'https://media.test/Film.mp4', posterUri: 'https://media.test/Film.jpg',
    duration: 30, aspectRatio: '720:1280', progress: 100, credits: 2
  };
  assertResponseIgnored(w, { ...finalResponse, creationId: '00000000-0000-4000-8000-000000000000' });
  receive(w, finalResponse);
  assert.equal(state(w).render.renderStatus, 'ready');
  assert.equal(state(w).render.videoId, 'final-video');
  assert.equal(state(w).render.videoUri, finalResponse.videoUri);
  assert.equal(state(w).render.posterUri, finalResponse.posterUri);
  assert.equal(state(w).render.duration, finalResponse.duration);
  assert.equal(state(w).render.aspectRatio, finalResponse.aspectRatio);
  assert.equal(state(w).render.progress, 100);
  assert.equal(state(w).captures && Object.keys(state(w).captures).length, 4);
  assert.ok(w.__went.some(target => target.includes('resultat/index.html')));
  current = snapshot(w);
  w.close();
  steps.push('video-finale -> résultat');

  // 17. Le vrai résultat V17 est extrait et exécuté ; Enregistrer puis Partager
  // doivent être corrélés à la vidéo finale et à son creationId de rendu.
  w = await openPage('resultat/index.html?format=t1&lang=fr', current);
  await wait(30);
  assert.equal(w.vitrineResultat.getState().usable, true);
  click(w, '[data-action="save"]');
  const save = request(w, 'enregistrer');
  assert.equal(save.videoId, 'final-video');
  assert.equal(save.creationId, CREATION);
  assert.match(save.requestId, /^livraison-enregistrer-/);
  const saveResponse = {
    operation: 'sortie', action: 'save', status: 'success', requestId: save.requestId,
    creationId: save.creationId, videoId: 'final-video', credits: 1
  };
  assertResponseIgnored(w, { ...saveResponse, requestId: 'livraison-orpheline' });
  receive(w, saveResponse);
  assert.equal(state(w).pendingOutput, null);
  assert.equal(state(w).credits, 1);
  steps.push('résultat -> Enregistrer');

  click(w, '[data-action="share"]');
  const share = request(w, 'partager');
  assert.equal(share.videoId, 'final-video');
  assert.equal(share.creationId, CREATION);
  assert.match(share.requestId, /^livraison-partager-/);
  const shareResponse = {
    operation: 'sortie', action: 'share', status: 'success', requestId: share.requestId,
    creationId: share.creationId, videoId: 'final-video', credits: 1
  };
  assertResponseIgnored(w, { ...shareResponse, requestId: 'livraison-orpheline' });
  receive(w, shareResponse);
  assert.equal(state(w).pendingOutput, null);
  steps.push('résultat -> Partager');

  // 18. Le Retour Android sur le résultat ne navigue pas et ne détruit ni les
  // quatre prises ni la vidéo finale.
  const beforeBack = snapshot(w);
  const backResult = w.VitrineNativeCallback.handleAndroidBack();
  assert.equal(backResult, 'HANDLED');
  assert.equal(w.__went.length, 0);
  assert.deepEqual(snapshot(w), beforeBack);
  assert.equal(Object.keys(state(w).captures).length, 4);
  assert.equal(state(w).render.videoId, 'final-video');
  steps.push('Retour Android -> session conservée');
  w.close();

  // Prévisualisation QA du véritable écran V17 déjà présent dans l'APK. Aucun
  // adaptateur, endpoint, paiement ou session commerciale n'est installé ici.
  w = await openPage('etapes/index.html?ecran=expire&lang=fr', undefined, { native: false, adapter: false });
  assert.match(w.document.querySelector('#content h1').textContent, /Fin d’abonnement/);
  assert.ok(w.document.querySelector('[data-action="plans"]'));
  assert.ok(w.document.querySelector('[data-action="restart"]'));
  assert.equal(w.__requests.length, 0);
  assert.equal(w.__vitrineNative, undefined, 'la QA ne doit exposer aucun endpoint natif');
  assert.equal(w.VitrineNativeCallback, undefined, 'la QA ne doit installer aucun adaptateur Android');
  assert.equal(w.vitrineLivraisonMoteur, undefined, 'la QA ne doit pas modifier la session de livraison');
  assert.equal(w.sessionStorage.getItem(STATE_KEY), null, 'la QA ne doit pas créer de session commerciale');
  steps.push('QA -> écran V17 Fin d’abonnement (lecture seule)');
  w.close();

  return { steps, filesRead: [...new Set(filesRead)].sort() };
}

(async () => {
  const result = await runJourney();
  const report = {
    result: 'PASS',
    simulation: 'JSDOM + faux endpoint natif + doubles média; aucune validation CameraX, Media3 ou MP4 réel',
    assetsRoot: args.assets,
    steps: result.steps,
    filesRead: result.filesRead
  };
  if (args.output) {
    fs.mkdirSync(path.dirname(args.output), { recursive: true });
    fs.writeFileSync(args.output, JSON.stringify(report, null, 2) + '\n', 'utf8');
  }
  console.log(`PASS V17 APK extracted DOM: ${result.steps.length} steps; ${result.filesRead.length} extracted files read.`);
  console.log('SIMULATION ONLY: native transport and media APIs are doubles; no physical CameraX, Media3, microphone, capture or MP4 validation.');
})().catch(error => {
  console.error(error && error.stack ? error.stack : error);
  process.exit(1);
});
