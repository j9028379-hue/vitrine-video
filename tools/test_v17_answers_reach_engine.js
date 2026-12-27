#!/usr/bin/env node
// Retour du fondateur, 2026-12-24 : les réponses écrites restent acceptées, gardées et envoyées jusqu'au montage,
// pour tous les modèles ; la flèche existe dans la police ; le montage affiche l'écran validé, sans retour aux scènes.
'use strict';
const fs = require('fs'), path = require('path'), assert = require('assert');
const { JSDOM } = require('jsdom');
const root = path.resolve(__dirname, '..');
const app = path.join(root, 'vitrine-video-app/src/main/assets/mockup/v17');
const read = file => fs.readFileSync(path.join(app, file), 'utf8');
const bridge = read('android-v17-bridge.js').replace(/location\.replace\((target|targetUrl)\)/g, 'window.__went.push($1)');
const ORIGIN = 'https://appassets.vitrinevideo.local/mockup/v17/';
const CREATION_ID = '11111111-2222-4333-8444-555555555555';
const wait = ms => new Promise(done => setTimeout(done, ms));
// Noms des réponses exigées par chaque modèle : FormAnswersReachEngineTest vérifie la suite avec les vrais paquets.
const NEEDED = {
  t1: ['nom', 'produit', 'prix', 'accroche', 'quartier', 'whatsapp'], t2: ['nom', 'produit', 'prix', 'accroche', 'quartier', 'whatsapp'],
  t3: ['nom', 'produit', 'prix', 'demonstration', 'quartier', 'whatsapp'],
  t4: ['commerce', 'produit', 'habituel', 'promo', 'fin', 'localisation', 'whatsapp'],
  r1: ['nom', 'produit', 'prix', 'whatsapp', 'quartier', 'accroche'], r2: ['nom', 'produit', 'prix', 'accroche', 'quartier', 'whatsapp'],
  r3: ['nom', 'produit', 'prix', 'accroche', 'quartier', 'whatsapp'], r4: ['nom', 'offre', 'contenu', 'prix', 'whatsapp', 'quartier'],
  b1: ['salon', 'prestation', 'ville', 'contact', 'prix'], b2: ['salon', 'ville', 'contact', 'prix'], b4: ['salon', 'ville', 'contact', 'prix']
};

function open(page, session, host) {
  const dom = new JSDOM('<!doctype html><html><head></head><body><main id="screen" class="screen"><button id="back"></button><section id="content"></section></main></body></html>',
    { url: ORIGIN + page, runScripts: 'outside-only', pretendToBeVisual: true });
  const w = dom.window; w.__went = [];
  Object.entries(session).forEach(([key, value]) => w.sessionStorage.setItem(key, value));
  if (host) {
    const captureState = Array.from({ length: 4 }, () => ({ accepted: null, pending: null }));
    w.__captureState = captureState;
    w.VitrineAndroid = {
      ...host,
      hasValidatedScene: index => Boolean(captureState[index].accepted),
      getValidatedSceneVideoId: index => captureState[index].accepted || null,
      hasPendingScene: index => Boolean(captureState[index].pending),
      getReviewableSceneVideoId: index => (captureState[index].pending || captureState[index].accepted) || null,
      isAllScenesValidated: () => captureState.every(item => Boolean(item.accepted)),
    };
  } else {
    w.VitrineAndroid = host;
  }
  return w;
}
const dump = w => Object.fromEntries(Object.keys(w.sessionStorage).map(key => [key, w.sessionStorage.getItem(key)]));

(async () => {
  for (const [format, keys] of Object.entries(NEEDED)) {
    let saved = '{}'; const requests = [];
    const host = {
      getTemplateFormJson: () => JSON.stringify({ questions: keys.map(key => ({ key, required: true, visibilityConditions: [] })), groups: [] }),
      saveResponses(json) { saved = json; }, getSavedResponsesJson: () => saved, handleHostRequest(json) { requests.push(JSON.parse(json)); }
    };
    const extra = format[0] === 'b' ? '&specialite=coiffeur' : '';
    let w = open(`suite/index.html?ecran=questions&format=${format}&lang=fr${extra}`, {}, host);
    ['suite/questions-v10.js', 'suite/devise.js', 'suite/suite.js'].forEach(file => w.eval(read(file)));
    w.eval(bridge); await wait(20);
    const form = w.document.querySelector('#form'), fields = [...form.querySelectorAll('input')];
    const submit = () => form.dispatchEvent(new w.Event('submit', { bubbles: true, cancelable: true }));
    submit();
    assert.ok(fields.some(field => field.validity.customError), `${format}: un champ vide est signalé`);
    for (const field of fields) {
      field.value = field.id === 'q-prix' || field.id === 'q-promo' ? '345' : `Réponse ${field.id}`;
      field.dispatchEvent(new w.Event('input', { bubbles: true }));
    }
    assert.ok(fields.every(field => !field.validity.customError), `${format}: l'alerte disparaît dès la saisie`);
    submit();
    assert.ok(w.__went.some(url => /guide/.test(url)), `${format}: Continuer ouvre la suite`);
    const typed = saved, session = dump(w); w.close();
    assert.ok(Object.keys(JSON.parse(typed)).length === keys.length && Object.values(JSON.parse(typed)).every(Boolean), `${format}: ${typed}`);

    // Départ de la caméra : le formulaire n'est plus à l'écran, les réponses restent.
    w = open(`scenes/guide.html?format=${format}&scene=1&lang=fr${extra}`, session, host); w.eval(bridge); await wait(20);
    w.document.querySelector('main').dispatchEvent(new w.CustomEvent('vitrine:avant-tournage-action', { bubbles: true, detail: { screen: 'parle-fort', action: 'start', language: 'fr' } }));
    assert.strictEqual(saved, typed, `${format}: réponses effacées au départ de la caméra`);
    assert.strictEqual(requests.length, 1, `${format}: la caméra est demandée`);
    for (let scene = 1; scene <= 4; scene += 1) {
      if (scene > 1) w.vitrineParcours.requestCapture(scene);
      const asked = requests.at(-1).payload || requests.at(-1);
      const videoId = `prise-${scene}`;
      w.__captureState[scene - 1].pending = videoId;
      assert.ok(w.vitrineParcours.receiveCapture({ requestId: asked.requestId, creationId: asked.creationId || CREATION_ID, scene, status: 'success', videoId, videoUri: `${ORIGIN}${scene}.mp4` }));
      assert.equal(w.vitrineParcours.getState().validatedScenes.includes(scene), false);
      w.__captureState[scene - 1].pending = null;
      w.__captureState[scene - 1].accepted = videoId;
    }
    w.vitrineParcours.requestRender(); await wait(5);
    const render = requests.at(-1).payload || requests.at(-1);
    assert.strictEqual(render.scenes.length, 4, `${format}: les quatre scènes partent au montage`);
    assert.strictEqual(saved, typed, `${format}: réponses intactes au montage`);
    assert.ok(w.__went.some(url => /chargement/.test(url)), `${format}: écran de montage validé`);

    // Demande forcée par l'hôte : vraie nouvelle demande de montage.
    const before = requests.length; w.vitrineParcours.requestRender(true);
    assert.strictEqual(requests.length, before + 1, `${format}: nouvelle demande de montage`);

    // Réponses déjà perdues par une ancienne version : retour au formulaire, jamais un montage vide.
    saved = '{}'; const state = open(`scenes/guide.html?format=${format}&scene=1&lang=fr${extra}`, {}, host); state.eval(bridge); await wait(5);
    state.vitrineParcours.requestRender();
    assert.ok(state.__went.some(url => /ecran=questions/.test(url)), `${format}: réponses manquantes`);
    state.close(); w.close();
  }
  const main = fs.readFileSync(path.join(root, 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt'), 'utf8');
  assert.ok(!/VOIR LA SCÈNE 4|Garder mes 4 scènes/.test(main), 'aucun bouton ajouté aux écrans validés');
  assert.ok(/N’éteins pas ton écran/.test(read('suite/suite.js')) && /N’éteins pas ton écran/.test(main));
  assert.ok(/U\+2192/.test(read('assets/style-global-vitrine.css')) && /U\+2192/.test(read('renouvellement/style.css')));
  assert.ok(/html,html \* \{-webkit-user-select:none/.test(read('assets/touch.css')));
  console.log('RÉPONSES JUSQU’AU MONTAGE : PASS, 11 modèles');
  process.exit(0);
})().catch(error => { console.error(error); process.exit(1); });
