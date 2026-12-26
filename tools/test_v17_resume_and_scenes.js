#!/usr/bin/env node
// Contrat fondateur V4.4 : reprise de tous les écrans, une seule création,
// retour autorisé sur le guide de scène et l'écran avant caméra (décision
// 2026-12-24), point de test « Fin d'abonnement ».
'use strict';
const fs = require('fs'), path = require('path'), assert = require('assert');
const { JSDOM } = require('jsdom');
const root = path.resolve(__dirname, '..');
const app = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17');
const kotlin = path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app');
const bridgeSource = fs.readFileSync(path.join(app, 'android-v17-bridge.js'), 'utf8');
const bridge = bridgeSource
  .replace(/location\.replace\((target|targetUrl)\)/g, 'window.__went.push($1)');
const ORIGIN = 'https://appassets.vitrinevideo.local/mockup/v17/';
const ID = '11111111-2222-4333-8444-555555555555', OTHER = '22222222-2222-4333-8444-555555555555';
const wait = ms => new Promise(done => setTimeout(done, ms));
const CAPTURES = [1, 2, 3, 4].map(scene => ({ requestId: `restored-S${scene}`, creationId: ID, scene, validated: true, videoId: `prise-${scene}-test`, videoUri: `${ORIGIN}${scene}.mp4` }));

function nativeCaptureMock(native = {}, captures = CAPTURES) {
  const byScene = new Map(captures.map(item => [Number(item.scene), item]));
  const take = index => byScene.get(index + 1);
  return {
    ...native,
    hasValidatedScene: index => take(index)?.validated === true,
    getValidatedSceneVideoId: index => take(index)?.validated === true ? take(index).videoId : null,
    hasPendingScene: index => Boolean(take(index)) && take(index).validated !== true,
    getReviewableSceneVideoId: index => take(index)?.videoId || null,
    isAllScenesValidated: () => captures.length === 4 && captures.every(item => item.validated === true),
  };
}

function open(page, session = {}, native, body = '<main class="screen"></main>') {
  const dom = new JSDOM(`<!doctype html><html><head></head><body>${body}</body></html>`, { url: ORIGIN + page, runScripts: 'outside-only', pretendToBeVisual: true });
  const w = dom.window; w.__went = [];
  Object.entries(session).forEach(([key, value]) => w.sessionStorage.setItem(key, typeof value === 'string' ? value : JSON.stringify(value)));
  if (native) w.VitrineAndroid = native;
  w.eval(bridge);
  return w;
}
const dump = w => Object.fromEntries(Object.keys(w.sessionStorage).map(key => [key, w.sessionStorage.getItem(key)]));
const send = (w, type, detail) => w.document.querySelector('main').dispatchEvent(new w.CustomEvent(type, { bubbles: true, cancelable: true, detail }));
const formats = (w, format) => send(w, 'vitrine:formats-action', { action: 'select', sector: 'commerce', format });
const json = (w, key) => JSON.parse(w.sessionStorage.getItem(key));
// Une création réinitialisée ne conserve aucune clé de prises : l'absence et
// {"captures":[]} désignent tous les deux l'état vide, sans ressusciter une prise.
const captureRefs = w => JSON.parse(w.sessionStorage.getItem('vitrine-lot17-capture-refs-v1') || '{"version":1,"captures":[]}');

(async () => {
  // 1. Chaque écran connu d'Android est rouvert par le pont, deux fermetures de suite comprises.
  // The restorable screen whitelist is owned by the delivered V17 bridge. The
  // legacy Kotlin SessionLifecycleManager has no such UI list; do not invent a
  // second source of truth for this contract.
  const restorable = bridgeSource.slice(bridgeSource.indexOf('RESTORABLE_SCREENS'))
    .match(/new Set\(([\s\S]*?)\)/)[1];
  const screens = [...restorable.matchAll(/'(s-[a-z0-9-]+)'/g)].map(m => m[1]);
  assert.ok(screens.length >= 25, `screens: ${screens.length}`);
  for (const screenId of screens) {
    let ui = JSON.stringify({ screenId, templateId: 'COMMERCE-T1', language: 'en', country: 'CI', sector: 'commerce', format: 't1', offerOrigin: 'renouvellement', sceneIndex: 1, inputs: { 'q-nom': 'Chez Awa' }, answers: { nom: 'Chez Awa' } });
    let first = null;
    for (let death = 0; death < 2; death += 1) {
      const w = open('etapes/index.html?ecran=accueil', {}, nativeCaptureMock({}, CAPTURES.slice(0, 1)));
      const back = w.VitrineNativeCallback.restoreSessionUi(JSON.stringify({ protocolVersion: 1, screenId, creationId: ID, sceneIndex: 1, templateId: 'COMMERCE-T1', language: 'en', responses: { nom: 'Chez Awa' }, uiStateJson: ui, validatedCaptures: CAPTURES.slice(0, 1) }));
      assert.ok(back, screenId);
      const saved = JSON.parse(back);
      assert.strictEqual(saved.screenId, screenId);
      assert.strictEqual(saved.answers.nom, 'Chez Awa', screenId);
      assert.strictEqual(saved.language, 'en', screenId);
      assert.strictEqual(saved.country, 'CI', screenId);
      assert.strictEqual(saved.offerOrigin, 'renouvellement', screenId);
      assert.strictEqual(saved.inputs['q-nom'], 'Chez Awa', screenId);
      assert.strictEqual(saved.opensAnotherPage, w.__went.length > 0, screenId);
      const target = w.__went.pop() || '';
      if (first === null) first = target; else assert.strictEqual(target, first, screenId);
      const file = new URL(target || ORIGIN + 'etapes/index.html').pathname.replace('/mockup/v17/', '');
      assert.ok(fs.existsSync(path.join(app, file)), `${screenId} -> ${file}`);
      ui = back; w.close();
    }
  }

  // 2. Une seule création : avant la première scène, un autre modèle garde les réponses.
  const start = {
    'vitrine-lot17-state': { language: 'fr', sector: 'commerce', format: 't1', scene: 2, creationId: ID, answers: { nom: 'Chez Awa' } },
    'vitrine-lot17-native-template-v1': 'COMMERCE-T1', 'vitrine-preview-answers-t1': { 'q-nom': 'Chez Awa' },
    'vitrine-lot17-capture-refs-v1': { version: 1, captures: CAPTURES }
  };
  const noScene = { ...start, 'vitrine-lot17-capture-refs-v1': { version: 1, captures: [] } };
  let w = open('formats/index.html?secteur=commerce', { ...noScene, 'vitrine-lot17-result': { creationId: OTHER, videoId: 'video-test-0001', videoUrl: ORIGIN + 'x.mp4' } });
  formats(w, 't2');
  assert.ok(!/video-test-0001/.test(w.sessionStorage.getItem('vitrine-lot17-result') || ''), 'exported video leaves with the new creation');
  assert.strictEqual(json(w, 'vitrine-lot17-state').answers.nom, 'Chez Awa');
  assert.strictEqual(json(w, 'vitrine-lot17-state').creationId, null);
  assert.strictEqual(captureRefs(w).captures.length, 0);
  assert.deepStrictEqual(Object.keys(dump(w)).filter(k => /drafts|answers-/.test(k)), []);
  const kept = dump(w); w.close();
  // La question commune du nouveau modèle montre la réponse déjà écrite.
  w = open('suite/index.html?ecran=questions&format=t2', kept, undefined, '<main class="screen"><form id="form"><input id="q-nom"></form></main>');
  await wait(50);
  assert.strictEqual(w.document.getElementById('q-nom').value, 'Chez Awa');
  w.close();

  // 3. Android fait foi : rien ne s'ouvre avant sa réponse, puis la création s'affiche.
  const asked = [];
  const reply = { protocolVersion: 1, templateId: 'COMMERCE-T2', creationId: OTHER, sceneIndex: 1, responses: { nom: 'Kandi' }, captures: [{ ...CAPTURES[0], creationId: OTHER }, { ...CAPTURES[1], creationId: OTHER, validated: false }] };
  w = open('formats/index.html?secteur=commerce', start, nativeCaptureMock({ openTemplate: id => asked.push(id) }, []));
  formats(w, 't3');
  assert.deepStrictEqual(asked, ['COMMERCE-T3']);
  assert.strictEqual(w.__went.length, 0);
  assert.strictEqual(w.VitrineNativeCallback.onTemplateOpened(JSON.stringify(reply)), false, 'late answer for another template');
  w.VitrineAndroid = nativeCaptureMock(w.VitrineAndroid, reply.captures);
  w.VitrineNativeCallback.onTemplateOpened(JSON.stringify({ ...reply, templateId: 'COMMERCE-T3' }));
  assert.ok(w.__went.pop().includes('format=t3'));
  assert.strictEqual(json(w, 'vitrine-lot17-state').answers.nom, 'Kandi');
  w.close();

  // 4. Après les questions, la reprise va à la scène qui reste à faire, jamais à une scène déjà validée.
  const afterQuestions = (captures, native) => {
    const x = open('suite/index.html?ecran=questions&format=t1', { ...start, 'vitrine-lot17-capture-refs-v1': { version: 1, captures } }, native);
    send(x, 'vitrine:suite-action', { screen: 'questions', action: 'next' });
    const url = x.__went.pop() || ''; x.close(); return url;
  };
  assert.ok(afterQuestions([]).includes('avant-tournage/guide-intro.html'));
  assert.ok(/scenes\/guide\.html.*scene=3/.test(afterQuestions(CAPTURES.slice(0, 2))));
  assert.ok(/previsualisation\/vue\.html.*scene=2/.test(afterQuestions([CAPTURES[0], { ...CAPTURES[1], validated: false }])));
  const reviews = [];
  assert.strictEqual(afterQuestions(CAPTURES, nativeCaptureMock({ openSceneReview: i => reviews.push(i) }, CAPTURES)), '');
  assert.deepStrictEqual(reviews, [3]);

  // 5. Retour autorisé sur le guide de scène et l'écran avant caméra : bouton visible,
  // même gestionnaire que le Retour Android, prises gardées. Revue et chargement : aucun retour.
  // « Refaire » ne touche que sa scène.
  for (const page of ['previsualisation/vue.html?scene=2', 'suite/index.html?ecran=chargement']) {
    w = open(page, start);
    assert.strictEqual(w.VitrineNativeCallback.handleAndroidBack(), 'HANDLED', page);
    assert.strictEqual(w.__went.length, 0, page);
    w.close();
  }
  // Guide scène 2 -> guide scène 1 ; guide scène 1 -> « écoute d'abord ».
  w = open('scenes/guide.html?scene=2&format=t1', start);
  assert.strictEqual(w.VitrineNativeCallback.handleAndroidBack(), 'HANDLED');
  assert.ok(/scenes\/guide\.html.*scene=1/.test(w.__went.pop() || ''), 'guide scène 2 -> guide scène 1');
  w.close();
  w = open('scenes/guide.html?scene=1&format=t1', start);
  w.VitrineNativeCallback.handleAndroidBack();
  assert.ok((w.__went.pop() || '').includes('avant-tournage/guide-intro.html'), 'guide scène 1 -> guide-intro');
  w.close();
  // « Parle fort » -> guide de la même scène.
  w = open('avant-tournage/parle-fort.html?scene=2&format=t1', start);
  w.VitrineNativeCallback.handleAndroidBack();
  assert.ok(/scenes\/guide\.html.*scene=2/.test(w.__went.pop() || ''), 'parle-fort -> guide même scène');
  w.close();
  // Boutons visibles et branchés sur les deux écrans.
  assert.ok(fs.readFileSync(path.join(app, 'scenes/guide.html'), 'utf8').includes('id="guide-back"'), 'bouton retour guide');
  assert.ok(fs.readFileSync(path.join(app, 'scenes/guide.js'), 'utf8').includes("getElementById('guide-back')") || fs.readFileSync(path.join(app, 'scenes/guide.js'), 'utf8').includes("byId('guide-back')"), 'branchement guide');
  assert.ok(fs.readFileSync(path.join(app, 'avant-tournage/parle-fort.html'), 'utf8').includes('id="film-intro-back"'), 'bouton retour parle-fort');
  assert.ok(fs.readFileSync(path.join(app, 'avant-tournage/avant-tournage.js'), 'utf8').includes("getElementById('film-intro-back')"), 'branchement parle-fort');
  w = open('previsualisation/vue.html?scene=2&format=t1', start);
  send(w, 'vitrine:review-action', { action: 'back' });
  assert.strictEqual(w.__went.length, 0);
  send(w, 'vitrine:review-action', { action: 'retake', scene: 2 });
  assert.strictEqual(w.__went.length, 0);
  assert.deepStrictEqual(captureRefs(w).captures.map(c => c.scene), [1, 3, 4]);
  w.close();
  // « Refaire » demande tout de suite la caméra de la même scène.
  const cams = [];
  w = open('previsualisation/vue.html?scene=1&format=t1', start, nativeCaptureMock({ handleHostRequest: raw => cams.push(JSON.parse(raw)) }, CAPTURES));
  send(w, 'vitrine:review-action', { action: 'retake', scene: 1 });
  assert.ok(cams.some(r => /camera/.test(JSON.stringify(r)) && JSON.stringify(r).includes('"scene":1')), JSON.stringify(cams));
  assert.strictEqual(w.__went.length, 0);
  // Retour depuis la caméra 1 : la prise est supprimée et on sort des scènes.
  w.VitrineNativeCallback.exitSceneJourney();
  assert.ok(w.__went.pop().includes('avant-tournage/guide-intro.html'));
  assert.ok(!captureRefs(w).captures.some(c => c.scene === 1));
  w.close();

  // « Quitter », quelle que soit la scène : prises supprimées, réponses gardées, modèles du secteur.
  for (let scene = 1; scene <= 4; scene += 1) {
    const cleared = x => {
      const refs = captureRefs(x);
      assert.ok(!refs || !refs.captures.length, 'no take left, scene ' + scene);
      assert.deepStrictEqual(json(x, 'vitrine-lot17-state').answers, start['vitrine-lot17-state'].answers);
      assert.ok((x.__went.pop() || '').includes('formats/index.html'));
      x.close();
    };
    const page = 'previsualisation/vue.html?format=t1&scene=' + scene;
    w = open(page, start);
    send(w, 'vitrine:review-action', { action: 'quit', scene });
    cleared(w);
    let asked = 0;
    w = open(page, start, nativeCaptureMock({ quitTemplateFromUi: () => { asked += 1; } }, CAPTURES));
    send(w, 'vitrine:review-action', { action: 'quit', scene });
    assert.strictEqual(asked, 1);
    assert.strictEqual(w.__went.length, 0, 'Android deletes first');
    w.VitrineNativeCallback.exitToTemplates();
    cleared(w);
  }

  // 5 bis. Une sauvegarde ou un partage, confirmé ou non, n'efface ni les scènes ni la vidéo.
  for (const status of ['share_opening', 'share_unknown', 'failed', 'saved', 'share_selected']) {
    w = open('resultat/index.html', { ...start, 'vitrine-lot17-result': { creationId: OTHER, videoId: 'video-test-0001', videoUrl: ORIGIN + 'x.mp4' } });
    w.VitrineNativeCallback.onOutputResult(JSON.stringify({ status, creationId: OTHER }));
    const refs = captureRefs(w);
    assert.strictEqual(refs.captures.length, 4, status);
    assert.ok(json(w, 'vitrine-lot17-result').videoId, status);
    w.close();
  }
  // Toucher un modèle rouvre l'aperçu final sans rien remplacer.
  w = open('formats/index.html?secteur=commerce', { ...start, 'vitrine-lot17-result': { creationId: OTHER, videoId: 'video-test-0001', videoUrl: ORIGIN + 'x.mp4' } });
  formats(w, 't4');
  assert.ok((w.__went.pop() || '').includes('resultat/index.html'));
  assert.strictEqual(captureRefs(w).captures.length, 4);
  w.close();
  // Ailleurs, le Retour revient normalement.
  for (const [page, target] of [['suite/index.html?ecran=questions&format=t1', 'index.html'], ['formats/index.html?secteur=commerce', 'presentations/index.html'], ['pass/index.html', 'pays/index.html']]) {
    w = open(page, start);
    w.VitrineNativeCallback.handleAndroidBack();
    assert.ok((w.__went.pop() || '').includes(target), page);
    w.close();
  }

  // 6. Le point de test n'existe que dans la version de test et avec un Pass simulé actif.
  let ended = 0;
  const host = { isCandidateTestBuild: () => true, expireTestPass: () => { ended += 1; }, startNewSessionFromUi() {} };
  const badge = '<main class="screen"><button data-choice="express">x</button></main>';
  const point = async (native, entitlement) => {
    const x = open('pass/index.html', { ...start, 'vitrine-lot17-result': { creationId: OTHER, videoId: 'video-test-0001', videoUrl: ORIGIN + 'x.mp4' } }, nativeCaptureMock(native, CAPTURES), badge);
    x.VitrineNativeCallback.onEntitlementChanged(JSON.stringify(entitlement));
    await wait(400);
    return { x, p: x.document.getElementById('vitrine-lot17-test-pass-end') };
  };
  let t = await point(host, { pass: 'express', creditsRemaining: 0 });
  assert.ok(t.p && t.p.textContent.includes('Fin d’abonnement'));
  t.p.click(); assert.strictEqual(ended, 1);
  t.x.VitrineNativeCallback.onOutputResult(JSON.stringify({ status: 'paid_pass_expired', creationId: OTHER }));
  assert.ok((t.x.__went.pop() || '').includes('renouvellement/index.html')); t.x.close();
  t = await point(host, { pass: null, creditsRemaining: 0 }); assert.strictEqual(t.p, null); t.x.close();
  t = await point({ ...host, isCandidateTestBuild: () => false }, { pass: 'express', creditsRemaining: 0 }); assert.strictEqual(t.p, null); t.x.close();

  console.log(`PASS V17 resume and scenes: ${screens.length} screens restored twice, one linear creation, Back on scene guide and pre-camera screen, test-only Pass end.`);
})().catch(error => { console.error(error); process.exit(1); });
