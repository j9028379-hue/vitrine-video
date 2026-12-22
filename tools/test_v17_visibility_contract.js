'use strict';

/* Runtime proof for the bridge-side evaluation of source-authored form conditions. */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const { JSDOM } = require('jsdom');

const root = path.resolve(__dirname, '..', 'vitrine-video-app/src/main/assets/mockup/v17');
const bridge = fs.readFileSync(path.join(root, 'android-v17-bridge.js'), 'utf8');

const contract = {
  title: 'Conditional contract test',
  questions: [
    { key: 'trigger', prompt: 'Trigger', example: '', required: true, valueType: 'texte', groupId: 'main', groupOrder: 1, displayPhase: 'main', late: false, visibilityConditions: [] },
    { key: 'late_offer', prompt: 'Offer', example: '', required: true, valueType: 'texte', groupId: 'late', groupOrder: 2, displayPhase: 'late', late: true,
      visibilityConditions: [{ key: 'trigger', operator: 'equals', value: 'show', values: [] }] },
  ],
  groups: [
    { id: 'main', label: 'Main', order: 1, displayPhase: 'main', late: false, questionKeys: ['trigger'], visibilityConditions: [] },
    { id: 'late', label: 'Late', order: 2, displayPhase: 'late', late: true, questionKeys: ['late_offer'], visibilityConditions: [] },
  ],
};

(async () => {
  const dom = new JSDOM(`<!doctype html><html><body>
    <section id="s-questions"><form id="form"><div class="fields">
      <div class="field"><label for="q-trigger">Trigger</label><input id="q-trigger" name="q-trigger"></div>
      <div class="field"><label for="q-late_offer">Offer</label><input id="q-late_offer" name="q-late_offer"></div>
    </div></form></section>
  </body></html>`, {
    url: 'https://appassets.vitrinevideo.local/mockup/v17/suite/index.html?ecran=questions&format=t1&lang=fr',
    runScripts: 'outside-only',
    pretendToBeVisual: true,
  });
  dom.window.VitrineAndroid = {
    getTemplateFormJson: () => JSON.stringify(contract),
    saveResponses: () => {},
  };
  try {
    dom.window.eval(bridge);
    await new Promise(resolve => dom.window.setTimeout(resolve, 10));

    const trigger = dom.window.document.getElementById('q-trigger');
    const late = dom.window.document.getElementById('q-late_offer');
    assert.equal(late.closest('.field').hidden, true, 'conditional field is hidden while trigger is blank');
    assert.equal(late.required, false, 'hidden conditional required field is not required');
    assert.equal(dom.window.document.documentElement.dataset.vitrineFormVisibility, 'evaluated');
    assert.equal(dom.window.vitrineParcours.getFormVisibilityAudit().evaluated, true);

    trigger.value = 'show';
    trigger.dispatchEvent(new dom.window.Event('input', { bubbles: true }));
    assert.equal(late.closest('.field').hidden, false, 'condition is evaluated when the trigger changes');
    assert.equal(late.required, true, 'visible conditional required field becomes required');

    trigger.value = '';
    trigger.dispatchEvent(new dom.window.Event('input', { bubbles: true }));
    assert.equal(late.closest('.field').hidden, true, 'field hides again when the condition becomes false');
    assert.deepEqual(Array.from(dom.window.vitrineParcours.getFormVisibilityAudit().requiredVisibleKeys), ['trigger']);
  } finally {
    dom.window.close();
  }

  console.log('PASS V17 visibility contract: conditions are evaluated in the bridge flow, not only serialized as data attributes.');
})().catch(error => {
  console.error(error);
  process.exitCode = 1;
});
