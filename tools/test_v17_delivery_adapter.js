#!/usr/bin/env node
/*
 * Behavioral contract of the single V17 -> adapter -> native transport circuit.
 * These are JSDOM tests with a fake native endpoint: they do not claim CameraX,
 * Media3, a physical MP4, or phone validation. The real Android activities and
 * the frozen native engine are compiled and audited by the other delivery jobs.
 */
'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM, VirtualConsole } = require('jsdom');

const root = path.resolve(__dirname, '..');
const assets = path.join(root, 'vitrine-video-app/src/main/assets');
const STATE_KEY = 'vitrine-livraison-moteur-state-v1';
const ORIGIN = 'https://appassets.vitrinevideo.local/mockup/v17/';
const CREATION = '11111111-1111-4111-8111-111111111111';
const NEXT_CREATION = '22222222-2222-4222-8222-222222222222';
const wait = ms => new Promise(resolve => setTimeout(resolve, ms));

// jsdom does not implement location.replace. Only that navigation sink is
// replaced in the test copy; the delivered adapter itself is evaluated verbatim
// otherwise, including its real event listeners and transport.
const contracts = fs.readFileSync(path.join(assets, 'pack-contracts.js'), 'utf8');
const transport = fs.readFileSync(path.join(assets, 'livraison-moteur-native.js'), 'utf8');
const adapter = fs.readFileSync(path.join(assets, 'livraison-moteur-adapter.js'), 'utf8')
  .replace(/location\.replace\(target\.href\)/g, 'window.__went.push(target.href)');

async function openHarness(page, saved = {}, options = {}) {
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => { throw error; });
  const dom = new JSDOM(
    `<!doctype html><html><body><main id="screen"><form id="form"></form></main>${options.body || ''}</body></html>`,
    {
      url: ORIGIN + page,
      runScripts: 'outside-only',
      pretendToBeVisual: true,
      virtualConsole
    }
  );
  const w = dom.window;
  w.__went = [];
  w.__requests = [];
  if (options.native !== false) {
    w.__vitrineNative = {
      request: raw => w.__requests.push(JSON.parse(raw)),
      hasPermissions: () => true
    };
  }
  w.sessionStorage.setItem(STATE_KEY, JSON.stringify({
    language: 'fr', sector: 'commerce', format: 't1', scene: 1,
    creationId: CREATION, answers: { 'q-nom': 'Test' }, captures: {},
    ...saved
  }));
  w.eval(contracts);
  w.eval(transport);
  w.eval(adapter);
  if (options.setup) options.setup(w);
  w.dispatchEvent(new w.Event('load'));
  await wait(10);
  return w;
}

function state(w) {
  return JSON.parse(w.sessionStorage.getItem(STATE_KEY));
}

function send(w, type, detail, onWindow = false) {
  const target = onWindow ? w : (w.document.querySelector('#screen') || w.document.body);
  return target.dispatchEvent(new w.CustomEvent(type, {
    bubbles: true, cancelable: true, detail
  }));
}

function receive(w, detail) {
  return w.__vitrineNativeReceive(JSON.stringify(detail));
}

function capture(scene, validated = false, creationId = CREATION) {
  return {
    requestId: `restored-${scene}`,
    creationId,
    scene,
    sceneId: `S${scene}`,
    videoId: `capture-${scene}`,
    videoUri: `https://media.test/capture-${scene}.mp4`,
    posterUri: null,
    validated
  };
}

function lastUrl(w) {
  return w.__went.length ? new URL(w.__went[w.__went.length - 1]) : null;
}

function reviewMock(w) {
  w.vitrineReview = {
    setCapture: () => {},
    setCapturePending: () => {},
    clearCapture: () => {}
  };
}

async function testBackRoutes() {
  // Payment's Back returns to pass selection, not to the country list.
  let w = await openHarness('pass/index.html?ecran=payer&country=BJ', { country: 'BJ' }, { native: false });
  assert.equal(w.VitrineNativeCallback.handleAndroidBack(), 'HANDLED');
  assert.equal(w.__went.length, 1);
  let url = lastUrl(w);
  assert.equal(url.pathname, '/mockup/v17/pass/index.html');
  assert.equal(url.searchParams.get('ecran'), null);
  assert.equal(url.searchParams.get('country'), 'BJ');
  w.close();

  // Beauty remains visually/navigably present, but Back never selects Commerce.
  w = await openHarness('index.html?format=b1&specialite=coiffeur', {
    sector: 'beaute', format: 'b1', specialty: 'coiffeur'
  }, { native: false });
  w.VitrineNativeCallback.handleAndroidBack();
  url = lastUrl(w);
  assert.equal(url.pathname, '/mockup/v17/parcours/index.html');
  assert.equal(url.searchParams.get('ecran'), 'formats-beaute');
  assert.equal(url.searchParams.get('specialite'), 'coiffeur');
  assert.equal(w.__requests.length, 0);
  w.close();

  // The renewal origin survives navigation to the country list.
  w = await openHarness('renouvellement/index.html', {}, { native: false });
  send(w, 'vitrine:renouvellement-action', { action: 'next' });
  assert.equal(state(w).offerOrigin, 'renouvellement');
  assert.ok(lastUrl(w).pathname.endsWith('/pays/index.html'));
  const renewalState = state(w);
  w.close();
  w = await openHarness('pays/index.html', renewalState, { native: false });
  w.VitrineNativeCallback.handleAndroidBack();
  assert.ok(lastUrl(w).pathname.endsWith('/renouvellement/index.html'));
  w.close();

  // A dialog is closed first; the final video and its session are untouched.
  const finalState = {
    render: {
      requestId: 'render-1', creationId: CREATION, renderStatus: 'ready',
      videoId: 'final-video', videoUri: 'https://media.test/Film.mp4', progress: 100
    },
    captures: { 1: capture(1, true), 2: capture(2, true), 3: capture(3, true), 4: capture(4, true) }
  };
  w = await openHarness('resultat/index.html', finalState, {
    native: false,
    body: '<dialog id="restart-dialog" open></dialog>'
  });
  w.VitrineNativeCallback.handleAndroidBack();
  assert.equal(w.document.querySelector('#restart-dialog').open, false);
  assert.equal(w.__went.length, 0);
  assert.equal(state(w).render.videoId, 'final-video');
  assert.equal(Object.keys(state(w).captures).length, 4);
  w.close();

  // Fullscreen and support overlays consume Back without a page transition.
  w = await openHarness('previsualisation/vue.html?scene=1&format=t1', {
    scene: 1, captures: { 1: capture(1) }
  }, {
    native: false,
    setup: target => {
      reviewMock(target);
      target.__fullscreenCloses = 0;
      target.vitrineReview.closeFullscreen = () => {
        target.__fullscreenCloses += 1;
        return true;
      };
    }
  });
  w.VitrineNativeCallback.handleAndroidBack();
  assert.equal(w.__fullscreenCloses, 1);
  assert.equal(w.__went.length, 0);
  assert.equal(state(w).captures['1'].videoId, 'capture-1');
  w.close();

  w = await openHarness('parcours/index.html?ecran=secteurs', {}, {
    native: false,
    setup: target => {
      target.__supportCloses = 0;
      target.vitrineSupportPanel = {
        close: () => { target.__supportCloses += 1; return true; }
      };
    }
  });
  w.VitrineNativeCallback.handleAndroidBack();
  assert.equal(w.__supportCloses, 1);
  assert.equal(w.__went.length, 0);
  w.close();

  // A visible scene Back uses the same route and a second tap cannot navigate
  // twice while the first document replacement is pending.
  w = await openHarness('scenes/guide.html?scene=2&format=t1&lang=fr', { scene: 2 }, { native: false });
  send(w, 'vitrine:scene-action', {
    action: 'back', scene: 2, format: 't1', language: 'fr'
  }, true);
  assert.equal(w.__went.length, 1);
  assert.equal(lastUrl(w).searchParams.get('scene'), '1');
  w.VitrineNativeCallback.handleAndroidBack();
  assert.equal(w.__went.length, 1);
  w.close();

  w = await openHarness('avant-tournage/parle-fort.html?scene=3&format=t1', { scene: 3 }, { native: false });
  send(w, 'vitrine:avant-tournage-action', {
    screen: 'parle-fort', action: 'back', format: 't1', language: 'fr'
  });
  assert.equal(lastUrl(w).pathname, '/mockup/v17/scenes/guide.html');
  assert.equal(lastUrl(w).searchParams.get('scene'), '3');
  assert.equal(w.__requests.length, 0);
  w.close();

  // A final result is a safe destination when leaving the subscription screen.
  w = await openHarness('etapes/index.html?ecran=abonnement', finalState, { native: false });
  w.VitrineNativeCallback.handleAndroidBack();
  assert.ok(lastUrl(w).pathname.endsWith('/resultat/index.html'));
  assert.equal(state(w).render.videoId, 'final-video');
  w.close();
}

async function testCaptureValidationAndRender() {
  // Parle fort -> filmer -> native video-scene -> V17 preview.
  let w = await openHarness('avant-tournage/parle-fort.html?scene=1&format=t1&lang=fr');
  send(w, 'vitrine:avant-tournage-action', {
    screen: 'parle-fort', action: 'start', format: 't1', language: 'fr'
  });
  let request = w.__requests.find(item => item.operation === 'filmer');
  assert.ok(request, 'filmer request');
  assert.equal(request.scene, 1);
  assert.equal(request.templateId, 'COMMERCE-T1');
  receive(w, {
    operation: 'video-scene', requestId: request.requestId, creationId: CREATION,
    scene: 1, sceneId: 'S1', videoId: 'capture-1',
    videoUri: 'https://media.test/capture-1.mp4', posterUri: null, validated: false
  });
  assert.equal(state(w).captures['1'].videoId, 'capture-1');
  assert.equal(state(w).captures['1'].validated, false);
  assert.ok(lastUrl(w).pathname.endsWith('/previsualisation/vue.html'));
  const filmedState = state(w);
  w.close();

  // Refaire deletes only its own Web snapshot and waits for the correlated
  // guide response; scenes 2, 3 and 4 remain present.
  const allCaptures = {
    1: capture(1), 2: capture(2, true), 3: capture(3, true), 4: capture(4, true)
  };
  w = await openHarness('previsualisation/vue.html?scene=1&format=t1', {
    ...filmedState, captures: allCaptures
  }, { setup: reviewMock });
  send(w, 'vitrine:review-action', {
    action: 'retake', scene: 1, format: 't1', language: 'fr'
  }, true);
  request = w.__requests.find(item => item.operation === 'refaire');
  assert.ok(request, 'refaire request');
  assert.equal(request.previousVideoId, 'capture-1');
  assert.deepEqual(Object.keys(state(w).captures).sort(), ['2', '3', '4']);
  receive(w, {
    operation: 'guide-scene', requestId: request.requestId,
    creationId: CREATION, scene: 1, retake: true
  });
  assert.deepEqual(Object.keys(state(w).captures).sort(), ['2', '3', '4']);
  assert.ok(lastUrl(w).pathname.endsWith('/scenes/guide.html'));
  w.close();

  // Validation does not navigate before the native manager accepts the take.
  w = await openHarness('previsualisation/vue.html?scene=1&format=t1', {
    captures: { ...allCaptures, 1: capture(1, false) }
  }, { setup: reviewMock });
  send(w, 'vitrine:review-action', {
    action: 'next-scene', scene: 1, format: 't1', language: 'fr'
  }, true);
  request = w.__requests.find(item => item.operation === 'valider-scène');
  assert.ok(request, 'validation request');
  assert.equal(w.__went.length, 0);
  receive(w, {
    operation: 'video-scene', requestId: request.requestId, creationId: CREATION,
    scene: 1, sceneId: 'S1', videoId: 'capture-1',
    videoUri: 'https://media.test/capture-1.mp4', posterUri: null,
    validated: true, advance: 'next-scene'
  });
  assert.equal(state(w).scene, 2);
  assert.equal(state(w).captures['1'].validated, true);
  assert.equal(lastUrl(w).searchParams.get('scene'), '2');
  w.close();

  // Scene 4 validation is the sole trigger for the montage request.
  w = await openHarness('previsualisation/vue.html?scene=4&format=t1', {
    scene: 4,
    captures: { 1: capture(1, true), 2: capture(2, true), 3: capture(3, true), 4: capture(4, false) }
  }, { setup: reviewMock });
  send(w, 'vitrine:review-action', {
    action: 'editing', scene: 4, format: 't1', language: 'fr'
  }, true);
  request = w.__requests.find(item => item.operation === 'valider-scène');
  assert.ok(request, 'scene 4 validation request');
  assert.equal(w.__requests.filter(item => item.operation === 'lancer-montage').length, 0);
  receive(w, {
    operation: 'video-scene', requestId: request.requestId, creationId: CREATION,
    scene: 4, sceneId: 'S4', videoId: 'capture-4',
    videoUri: 'https://media.test/capture-4.mp4', posterUri: null,
    validated: true, advance: 'editing'
  });
  const renderRequest = w.__requests.find(item => item.operation === 'lancer-montage');
  assert.ok(renderRequest, 'scene 4 triggers montage');
  assert.equal(renderRequest.scenes.length, 4);
  await wait(20);
  assert.ok(w.__went.some(target => target.includes('ecran=chargement')));
  const loadingState = state(w);
  w.close();

  // Progress and the verified final MP4 are correlated to that same request.
  w = await openHarness('suite/index.html?ecran=chargement&format=t1', loadingState, {
    setup: target => {
      target.__loadingProgress = [];
      target.vitrineLoading = {
        setProgress: value => target.__loadingProgress.push(value),
        setFinalProgress: () => target.__loadingProgress.push('final'),
        setError: () => {}
      };
    }
  });
  receive(w, {
    operation: 'progression', requestId: renderRequest.requestId,
    creationId: CREATION, progress: 25
  });
  assert.equal(state(w).render.progress, 25);
  receive(w, {
    operation: 'video-finale', requestId: renderRequest.requestId,
    creationId: CREATION, videoId: 'final-video',
    videoUri: 'https://media.test/Film.mp4', posterUri: null,
    duration: 30, aspectRatio: '720:1280', progress: 100,
    credits: 2, nextCreationId: NEXT_CREATION
  });
  assert.equal(state(w).render.renderStatus, 'ready');
  assert.equal(state(w).render.progress, 100);
  assert.equal(state(w).render.creationId, CREATION);
  assert.equal(state(w).creationId, NEXT_CREATION);
  assert.deepEqual(state(w).captures, {});
  assert.ok(w.__went.some(target => target.includes('resultat/index.html')));
  w.close();
}

async function testResumeAndCorrelation() {
  const restored = {
    creationId: CREATION, format: 't1', scene: 3,
    captures: { 1: capture(1, true), 2: capture(2, true) }
  };
  const w = await openHarness('etapes/index.html?ecran=langue&lang=fr', restored);
  const request = w.__requests.find(item => item.operation === 'reprise');
  assert.ok(request, 'resume request');
  const before = state(w);
  receive(w, {
    operation: 'session', requestId: 'late-other-request', creationId: CREATION,
    templateId: 'COMMERCE-T1', formatId: 't1', answers: {}, captures: []
  });
  assert.deepEqual(state(w), before, 'late response cannot overwrite resume state');
  receive(w, {
    operation: 'session', requestId: request.requestId, creationId: CREATION,
    templateId: 'COMMERCE-T1', formatId: 't1',
    answers: { 'q-nom': 'Chez Awa' },
    captures: [capture(1, true), capture(2, true)]
  });
  assert.equal(state(w).creationId, CREATION);
  assert.equal(state(w).answers['q-nom'], 'Chez Awa');
  assert.equal(Object.keys(state(w).captures).length, 2);
  assert.equal(state(w).pendingSession, null);
  w.close();
}

function testNativeBackSourceContract() {
  const host = fs.readFileSync(path.join(
    root, 'vitrine-video-app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java'
  ), 'utf8');
  assert.ok(host.includes('private boolean androidBackInFlight'));
  assert.ok(host.includes('webNavigationGeneration'));
  assert.ok(host.includes('onPageStarted'));
  assert.ok(host.includes("return 'HANDLED';})()"), 'missing bridge must fail closed');
  assert.ok(!host.includes("return 'EXIT_APP';})()"), 'missing bridge must not exit');
}

(async () => {
  await testBackRoutes();
  await testCaptureValidationAndRender();
  await testResumeAndCorrelation();
  testNativeBackSourceContract();
  console.log('PASS V17 delivery adapter: Back/overlays, film/refait/video/validation, scene 4 montage, progress/final MP4 and resume correlation (JSDOM only; no physical CameraX/Media3 claim).');
})().catch(error => {
  console.error(error);
  process.exit(1);
});
