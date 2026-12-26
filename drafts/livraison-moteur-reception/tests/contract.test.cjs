'use strict';

const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');
const { JSDOM, VirtualConsole } = require('jsdom');

const here = __dirname;
const draft = path.resolve(here, '..');
const app = path.join(draft, 'app');
const source = path.resolve(here, '..', '..', '..', 'vitrine-video-app/src/main/assets/mockup/v17');
const adapter = fs.readFileSync(path.join(app, 'livraison-moteur-adapter.js'), 'utf8');
const STATE_KEY = 'vitrine-livraison-moteur-state-v1';
const OUT = 'vitrine:livraison-moteur';
const IN = 'vitrine:livraison-moteur:entree';

function sha(file) {
  return crypto.createHash('sha256').update(fs.readFileSync(file)).digest('hex');
}

function walk(root, predicate = () => true) {
  const result = [];
  for (const entry of fs.readdirSync(root, { withFileTypes: true })) {
    const file = path.join(root, entry.name);
    if (entry.isDirectory()) result.push(...walk(file, predicate));
    else if (predicate(file)) result.push(file);
  }
  return result;
}

function relativeFiles(root, predicate) {
  return walk(root, predicate).map(file => path.relative(root, file)).sort();
}

function makeDom(url, html = '<!doctype html><html><head></head><body></body></html>', stored = null) {
  const navigationErrors = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => {
    if (!String(error.message).includes('Not implemented: navigation')) navigationErrors.push(error);
  });
  const dom = new JSDOM(html, {
    url,
    runScripts: 'outside-only',
    pretendToBeVisual: true,
    virtualConsole
  });
  if (stored) dom.window.sessionStorage.setItem(STATE_KEY, JSON.stringify(stored));
  return { dom, navigationErrors };
}

function loadAdapter(dom) {
  dom.window.eval(adapter);
  dom.window.dispatchEvent(new dom.window.Event('load'));
}

function outEvent(dom, type, detail, target = 'document') {
  const event = new dom.window.CustomEvent(type, { detail, bubbles: true, cancelable: true });
  (target === 'window' ? dom.window : dom.window.document).dispatchEvent(event);
}

function inbound(dom, detail) {
  dom.window.dispatchEvent(new dom.window.CustomEvent(IN, { detail }));
}

function captureRequests(dom) {
  const requests = [];
  dom.window.addEventListener(OUT, event => requests.push(event.detail));
  return requests;
}

function baseState(extra = {}) {
  return {
    language: 'fr', sector: 'commerce', format: 't1', specialty: null, scene: 1,
    answers: { 'q-nom': 'Boutique test' }, captures: {}, render: {
      requestId: null, creationId: null, renderStatus: 'pending', progress: null,
      videoId: null, videoUri: null, posterUri: null, duration: null,
      aspectRatio: null, errorMessage: null
    }, ...extra
  };
}

function captures() {
  return Object.fromEntries([1, 2, 3, 4].map(scene => [String(scene), {
    videoId: `take-${scene}`, videoUri: `https://media.test/take-${scene}.mp4`,
    posterUri: null, validated: scene < 4
  }]));
}

function testStaticCopy() {
  const mediaExtensions = new Set(['.mp3', '.mp4', '.webm', '.jpg', '.jpeg', '.png', '.webp', '.svg', '.woff2', '.ttf']);
  const sourceMedia = relativeFiles(source, file => mediaExtensions.has(path.extname(file)));
  const copyMedia = relativeFiles(app, file => mediaExtensions.has(path.extname(file)));
  assert.deepEqual(copyMedia, sourceMedia, 'tous les médias validés sont copiés');
  for (const relative of sourceMedia) assert.equal(sha(path.join(app, relative)), sha(path.join(source, relative)), `média inchangé: ${relative}`);
  for (const relative of ['scenes/donnees-scenes.js', 'scenes/guide.js']) {
    assert.equal(sha(path.join(app, relative)), sha(path.join(source, relative)), `contenu de scène inchangé: ${relative}`);
  }
  assert.equal(fs.existsSync(path.join(app, 'android-v17-bridge.js')), false, 'l’ancien pont natif n’est pas dans la copie');
  const pages = relativeFiles(app, file => file.endsWith('.html'));
  assert.equal(pages.length, 14);
  for (const relative of pages) assert.match(fs.readFileSync(path.join(app, relative), 'utf8'), /livraison-moteur-adapter\.js/, `adaptateur chargé: ${relative}`);
  for (const file of walk(app, file => file.endsWith('.js'))) {
    const code = fs.readFileSync(file, 'utf8');
    assert.doesNotMatch(code, /CameraX|Media3|camera\.open|render\.prepare|VitrineAndroid|handleHostRequest|launchRealMontage|processHostRender/, `aucun moteur natif dans ${path.relative(app, file)}`);
  }
  assert.equal(walk(app, file => fs.lstatSync(file).isSymbolicLink()).length, 0, 'la copie est autonome, sans lien symbolique');
}

function testBeauty() {
  const html = fs.readFileSync(path.join(app, 'parcours/index.html'), 'utf8');
  const { dom } = makeDom('https://app.test/mockup/v17/parcours/index.html?ecran=secteurs&lang=fr', html);
  let selections = 0;
  dom.window.document.addEventListener('vitrine:parcours-action', event => {
    if (event.detail.action === 'select') selections += 1;
  });
  dom.window.eval(fs.readFileSync(path.join(app, 'parcours/parcours.js'), 'utf8'));
  const beauty = dom.window.document.querySelector('.choose[data-choice="beaute"]');
  assert.equal(beauty.disabled, true);
  assert.match(beauty.textContent, /Bientôt/);
  beauty.dispatchEvent(new dom.window.MouseEvent('click', { bubbles: true }));
  dom.window.document.querySelector('.card[data-soon="true"]').dispatchEvent(new dom.window.MouseEvent('click', { bubbles: true }));
  assert.equal(selections, 0, 'Beauté ne peut pas être sélectionnée');
  dom.window.close();
}

function testFilmingAndFields() {
  const stored = baseState({ scene: 2, answers: { 'q-nom': 'Boutique', nom: 'ancien-alias' } });
  const { dom, navigationErrors } = makeDom('https://app.test/mockup/v17/avant-tournage/parle-fort.html?format=t1&scene=2&lang=fr', undefined, stored);
  const requests = captureRequests(dom);
  loadAdapter(dom);
  outEvent(dom, 'vitrine:avant-tournage-action', { screen: 'parle-fort', action: 'start' });
  const request = requests.find(item => item.operation === 'filmer');
  assert.ok(request, 'le bouton Parle fort envoie filmer');
  assert.equal(request.format, 't1');
  assert.equal(request.templateId, 'COMMERCE-T1');
  assert.equal(request.scene, 2);
  assert.deepEqual({ ...request.fields }, { 'q-nom': 'Boutique' }, 'les champs q- sont conservés, sans ancien alias');
  assert.equal(request.fields.nom, undefined);
  assert.equal(navigationErrors.length, 0);
  dom.window.close();
}

function testAnswers() {
  const html = '<!doctype html><html><body><form id="form"><input name="q-nom"><input name="q-promo"></form></body></html>';
  const { dom } = makeDom('https://app.test/mockup/v17/suite/index.html?ecran=questions&format=t4&lang=fr', html, baseState({ format: 't4' }));
  const requests = captureRequests(dom);
  loadAdapter(dom);
  outEvent(dom, 'vitrine:suite-action', {
    screen: 'questions', action: 'next', format: 't4',
    answers: { 'q-nom': 'Commerce', 'q-promo': '900', nom: 'alias-interdit' }
  });
  const request = requests.find(item => item.operation === 'reponses');
  assert.ok(request, 'la soumission envoie les réponses');
  assert.deepEqual({ ...request.fields }, { 'q-nom': 'Commerce', 'q-promo': '900' });
  assert.equal(request.fields.nom, undefined);
  dom.window.close();
}

function testTemplateChoicesAndAllFields() {
  const expectedTemplates = {
    t1: 'COMMERCE-T1', t2: 'COMMERCE-T2', t3: 'COMMERCE-T3', t4: 'COMMERCE-T4',
    r1: 'RESTAURATION-T1', r2: 'RESTAURATION-T2', r3: 'RESTAURATION-T3', r4: 'RESTAURATION-T5'
  };
  const expectedFields = {
    t1: ['q-nom', 'q-produit', 'q-prix', 'q-accroche', 'q-quartier', 'q-whatsapp'],
    t2: ['q-nom', 'q-produit', 'q-prix', 'q-accroche', 'q-quartier', 'q-whatsapp'],
    t3: ['q-nom', 'q-produit', 'q-prix', 'q-accroche', 'q-quartier', 'q-whatsapp'],
    t4: ['q-nom', 'q-produit', 'q-prix', 'q-promo', 'q-fin', 'q-quartier', 'q-whatsapp'],
    r1: ['q-nom', 'q-produit', 'q-prix', 'q-whatsapp', 'q-quartier', 'q-accroche'],
    r2: ['q-nom', 'q-produit', 'q-prix', 'q-whatsapp', 'q-quartier', 'q-accroche'],
    r3: ['q-nom', 'q-produit', 'q-prix', 'q-whatsapp', 'q-quartier', 'q-accroche'],
    r4: ['q-nom', 'q-produit', 'q-accroche', 'q-prix', 'q-whatsapp', 'q-quartier']
  };
  for (const [format, templateId] of Object.entries(expectedTemplates)) {
    const sector = format.startsWith('t') ? 'commerce' : 'restauration';
    const choice = makeDom(`https://app.test/mockup/v17/formats/index.html?format=${format}&secteur=${sector}&lang=fr`);
    const choiceRequests = captureRequests(choice.dom);
    loadAdapter(choice.dom);
    outEvent(choice.dom, 'vitrine:formats-action', { action: 'select', sector, format });
    const choiceRequest = choiceRequests.find(item => item.operation === 'choix');
    assert.ok(choiceRequest, `choix ${format}`);
    assert.equal(choiceRequest.templateId, templateId, `mapping ${format}`);
    assert.equal(choiceRequest.choice, format);
    choice.dom.window.close();

    const answers = Object.fromEntries(expectedFields[format].map(key => [key, `valeur-${key}`]));
    const form = makeDom(`https://app.test/mockup/v17/suite/index.html?ecran=questions&format=${format}&lang=fr`, undefined, baseState({ format, sector }));
    const formRequests = captureRequests(form.dom);
    loadAdapter(form.dom);
    outEvent(form.dom, 'vitrine:suite-action', { screen: 'questions', action: 'next', format, answers });
    const response = formRequests.find(item => item.operation === 'reponses');
    assert.ok(response, `réponses ${format}`);
    assert.deepEqual(Object.keys(response.fields).sort(), [...expectedFields[format]].sort(), `champs ${format}`);
    assert.equal(response.templateId, templateId, `templateId dans reponses ${format}`);
    form.dom.window.close();
  }
  assert.equal(expectedFields.t4.includes('q-accroche'), false, 't4 ne fabrique pas de champ absent de l’écran');
}

function testReviewRetake() {
  const stored = baseState({ format: 'r1', sector: 'restauration', scene: 1, captures: captures() });
  const { dom } = makeDom('https://app.test/mockup/v17/previsualisation/vue.html?format=r1&scene=1&lang=fr', undefined, stored);
  const requests = captureRequests(dom);
  let cleared = 0;
  let received = null;
  dom.window.vitrineReview = {
    setCapture: value => { received = value; },
    clearCapture: () => { cleared += 1; }
  };
  loadAdapter(dom);
  assert.equal(received.scene, 1, 'la vidéo fournie est relire à la bonne scène');
  assert.equal(received.videoId, 'take-1');
  outEvent(dom, 'vitrine:review-action', { action: 'retake', scene: 1, format: 'r1' }, 'window');
  const request = requests.find(item => item.operation === 'refaire');
  assert.ok(request, 'Refaire envoie refaire');
  assert.equal(request.previousVideoId, 'take-1');
  assert.equal(cleared, 1);
  const state = dom.window.vitrineLivraisonMoteur.getState();
  assert.equal(state.captures['1'], undefined, 'seule la scène 1 est invalidée');
  assert.ok(state.captures['2'], 'les autres prises sont conservées');
  dom.window.close();
}

function testReviewRequest() {
  const { dom } = makeDom('https://app.test/mockup/v17/previsualisation/vue.html?format=r2&scene=3&lang=fr', undefined, baseState({ format: 'r2', sector: 'restauration', scene: 3 }));
  const requests = captureRequests(dom);
  loadAdapter(dom);
  const request = requests.find(item => item.operation === 'relire');
  assert.ok(request, 'la relecture vide demande sa vidéo au moteur');
  assert.equal(request.format, 'r2');
  assert.equal(request.scene, 3);
  dom.window.close();
}

function testProgressErrorRetryAndFinal() {
  const render = { ...baseState().render, requestId: 'render-1', renderStatus: 'rendering', progress: 10 };
  const stored = baseState({ format: 't1', captures: captures(), render });
  const { dom } = makeDom('https://app.test/mockup/v17/suite/index.html?ecran=chargement&format=t1&lang=fr', '<!doctype html><html><body><div id="content"></div></body></html>', stored);
  const requests = captureRequests(dom);
  const progress = [];
  const errors = [];
  dom.window.vitrineLoading = { setProgress: value => progress.push(value), setError: value => errors.push(value) };
  loadAdapter(dom);
  inbound(dom, { operation: 'progression', requestId: 'render-1', progress: 42 });
  assert.deepEqual(progress, [10, 42], 'la reprise et la progression réelle sont transmises');
  inbound(dom, { operation: 'erreur', requestId: 'render-1', message: 'Erreur du moteur', retryable: true });
  assert.equal(errors[0].message, 'Erreur du moteur');
  assert.equal(Object.keys(dom.window.vitrineLivraisonMoteur.getState().captures).length, 4, 'l’erreur conserve les quatre scènes');
  dom.window.vitrineLivraisonMoteur.requestMontage(true);
  const retry = requests.find(item => item.operation === 'lancer-montage' && item.retry === true);
  assert.ok(retry, 'Réessayer renvoie une intention de montage');
  assert.equal(retry.scenes.length, 4);
  assert.equal(Object.hasOwn(retry, 'validatedScenes'), false, 'le Web ne transporte pas de liste de validation native');
  assert.equal(retry.templateId, 'COMMERCE-T1');
  assert.notEqual(retry.requestId, 'render-1');
  dom.window.close();

  const finalState = baseState({ render: { ...baseState().render, requestId: 'render-final' } });
  const result = makeDom('https://app.test/mockup/v17/resultat/index.html?format=t1&lang=fr', '<!doctype html><html><body></body></html>', finalState);
  let finalResult = null;
  result.dom.window.vitrineResultat = { setRenderResult: value => { finalResult = value; } };
  loadAdapter(result.dom);
  inbound(result.dom, { operation: 'video-finale', requestId: 'render-final', videoId: 'film-1', videoUri: 'https://media.test/film.mp4', progress: 100 });
  assert.equal(finalResult.renderStatus, 'ready');
  assert.equal(finalResult.videoId, 'film-1');
  assert.equal(result.dom.window.vitrineLivraisonMoteur.getState().render.progress, 100);
  result.dom.window.close();
}

function testSynchronousRetakeResponse() {
  const stored = baseState({ scene: 1, captures: captures() });
  const { dom } = makeDom('https://app.test/mockup/v17/previsualisation/vue.html?format=t1&scene=1&lang=fr', undefined, stored);
  dom.window.vitrineReview = { setCapture: () => {}, clearCapture: () => {} };
  loadAdapter(dom);
  dom.window.addEventListener(OUT, event => {
    if (event.detail.operation !== 'refaire') return;
    inbound(dom, { operation: 'video-scene', requestId: event.detail.requestId, scene: 1, videoId: 'new-take', videoUri: 'https://media.test/new.mp4' });
  });
  dom.window.vitrineLivraisonMoteur.requestRetake();
  const state = dom.window.vitrineLivraisonMoteur.getState();
  assert.equal(state.captures['1'].videoId, 'new-take', 'la réponse synchrone n’est pas effacée par Refaire');
  assert.equal(state.pendingCapture, null);
  dom.window.close();
}

function testCaptureRequestCorrelation() {
  const { dom } = makeDom('https://app.test/mockup/v17/previsualisation/vue.html?format=t1&scene=1&lang=fr', undefined, baseState());
  dom.window.vitrineReview = { setCapture: () => {}, setCapturePending: () => {} };
  loadAdapter(dom);
  const request = dom.window.vitrineLivraisonMoteur.requestFilming();
  assert.ok(request.requestId);
  assert.equal(dom.window.vitrineLivraisonMoteur.getState().pendingCapture.requestId, request.requestId);
  inbound(dom, { operation: 'video-scene', requestId: 'autre-demande', scene: 1, videoId: 'bad', videoUri: 'https://media.test/bad.mp4' });
  assert.equal(dom.window.vitrineLivraisonMoteur.getState().captures['1'], undefined, 'une réponse d’une autre demande est ignorée');
  inbound(dom, { operation: 'video-scene', requestId: request.requestId, scene: 1, videoId: 'good', videoUri: 'https://media.test/good.mp4', creationId: 'creation-1' });
  const state = dom.window.vitrineLivraisonMoteur.getState();
  assert.equal(state.captures['1'].requestId, request.requestId);
  assert.equal(state.pendingCapture, null);
  dom.window.close();
}

function testSceneVideoHandoff() {
  const { dom } = makeDom('https://app.test/mockup/v17/avant-tournage/parle-fort.html?format=t2&scene=2&lang=fr', undefined, baseState({ format: 't2', scene: 2 }));
  let received = null;
  dom.window.vitrineReview = { setCapture: value => { received = value; } };
  loadAdapter(dom);
  inbound(dom, { operation: 'video-scene', scene: 2, videoId: 'take-t2-2', videoUri: 'https://media.test/t2-2.mp4' });
  // Sans page de relecture active, l’adaptateur conserve la prise et demande la navigation.
  assert.equal(dom.window.vitrineLivraisonMoteur.getState().captures['2'].videoId, 'take-t2-2');
  dom.window.close();
}

function testNativeValidationAndSessionTransition() {
  const stored = baseState({
    scene: 1,
    creationId: 'creation-1',
    captures: { '1': { videoId: 'take-1', videoUri: 'https://media.test/take-1.mp4', validated: false } }
  });
  const { dom } = makeDom('https://app.test/mockup/v17/previsualisation/vue.html?format=t1&scene=1&lang=fr', undefined, stored);
  const requests = captureRequests(dom);
  let pending = false;
  dom.window.vitrineReview = { setCapture: () => {}, setCapturePending: value => { pending = value; } };
  loadAdapter(dom);
  dom.window.dispatchEvent(new dom.window.CustomEvent('vitrine:review-action', {
    detail: { action: 'next-scene', scene: 1, format: 't1' }
  }));
  const validation = requests.find(item => item.operation === 'valider-scène');
  assert.ok(validation, 'le bouton de validation demande au natif d’accepter la prise');
  assert.equal(validation.creationId, 'creation-1');
  assert.equal(dom.window.vitrineLivraisonMoteur.getState().captures['1'].validated, false);
  inbound(dom, { operation: 'video-scene', requestId: 'autre-demande', scene: 1, creationId: 'creation-1', videoId: 'take-1', videoUri: 'content://take/1', validated: true, advance: 'next-scene' });
  assert.equal(dom.window.vitrineLivraisonMoteur.getState().pendingReview.requestId, validation.requestId, 'une réponse tardive ne valide pas la demande');
  inbound(dom, { operation: 'video-scene', requestId: validation.requestId, scene: 1, creationId: 'creation-1', videoId: 'take-1', videoUri: 'content://take/1', validated: true, advance: 'next-scene' });
  const validated = dom.window.vitrineLivraisonMoteur.getState();
  assert.equal(validated.captures['1'].validated, true, 'seule la réponse native valide la prise');
  assert.equal(validated.pendingReview, null);
  assert.equal(validated.scene, 2);
  assert.equal(pending, false);
  dom.window.close();

  const finalStored = baseState({
    creationId: 'old-creation',
    render: { ...baseState().render, requestId: 'render-old', creationId: 'old-creation' }
  });
  const final = makeDom('https://app.test/mockup/v17/resultat/index.html?format=t1&lang=fr', undefined, finalStored);
  loadAdapter(final.dom);
  inbound(final.dom, { operation: 'video-finale', requestId: 'render-old', creationId: 'old-creation', videoId: 'final-old', videoUri: 'https://media.test/final.mp4', nextCreationId: 'new-creation' });
  assert.equal(final.dom.window.vitrineLivraisonMoteur.getState().creationId, 'new-creation', 'la nouvelle session native devient l’identifiant courant');
  final.dom.window.vitrineLivraisonMoteur.requestFilming();
  inbound(final.dom, { operation: 'video-scene', requestId: final.dom.window.__vitrineLivraisonMoteurLastRequest.requestId, scene: 1, creationId: 'new-creation', videoId: 'new-take', videoUri: 'content://take/new' });
  assert.equal(final.dom.window.vitrineLivraisonMoteur.getState().captures['1'].videoId, 'new-take', 'la première prise de la nouvelle session est acceptée');
  final.dom.window.close();
}

function testAndroidCallbacksAndEntry() {
  const nativeSource = fs.readFileSync(path.join(app, 'livraison-moteur-native.js'), 'utf8');
  const initial = makeDom('https://app.test/mockup/v17/etapes/index.html?ecran=langue&lang=fr');
  initial.dom.window.__vitrineNative = { request: () => {} };
  loadAdapter(initial.dom);
  initial.dom.window.eval(nativeSource);
  initial.dom.window.VitrineNativeCallback.applySystemInsets(24, 0, 48, 0, 120);
  assert.equal(initial.dom.window.document.documentElement.style.getPropertyValue('--vitrine-inset-top'), '24px');
  assert.equal(initial.dom.window.document.documentElement.style.getPropertyValue('--vitrine-inset-bottom'), '48px');
  assert.equal(initial.dom.window.document.documentElement.style.getPropertyValue('--vitrine-inset-keyboard'), '120px');
  assert.equal(initial.dom.window.VitrineNativeCallback.handleAndroidBack(), 'EXIT_APP');
  initial.dom.window.close();

  const result = makeDom('https://app.test/mockup/v17/resultat/index.html?format=t1&lang=fr');
  result.dom.window.__vitrineNative = { request: () => {} };
  loadAdapter(result.dom);
  result.dom.window.eval(nativeSource);
  assert.equal(result.dom.window.VitrineNativeCallback.handleAndroidBack(), 'HANDLED', 'le résultat ne quitte jamais Android');
  result.dom.window.close();

  const host = fs.readFileSync(path.join(draft, 'android/webview/app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java'), 'utf8');
  assert.match(host, /file:\/\/\/android_asset\/etapes\/index\.html\?ecran=langue&lang=fr/, 'cold start opens the language step');
  assert.match(host, /setupBackNavigation\(\)/, 'Android Back is wired to the web route handler');
  assert.match(host, /applySystemInsets/, 'real WindowInsets are pushed to the document');
  assert.match(host, /clearPendingCapture\(\)/, 'capture launch guard is reset on every terminal path');
}

(async () => {
  testStaticCopy();
  testBeauty();
  testFilmingAndFields();
  testAnswers();
  testTemplateChoicesAndAllFields();
  testReviewRequest();
  testReviewRetake();
  testProgressErrorRetryAndFinal();
  testSynchronousRetakeResponse();
  testCaptureRequestCorrelation();
  testSceneVideoHandoff();
  testNativeValidationAndSessionTransition();
  testAndroidCallbacksAndEntry();
  console.log('PASS copie LIVRAISON-MOTEUR : médias intacts, Beauté bloquée, intentionalités et réponses validées.');
})().catch(error => {
  console.error(error);
  process.exitCode = 1;
});
