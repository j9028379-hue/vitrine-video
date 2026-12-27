'use strict';

/* Host-side regression tests for the actual main-APK V17 adapter.  These are not
 * CameraX, Media3, emulator or phone proofs; CI builds the native APK separately. */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');
const os = require('node:os');
const { execFileSync } = require('node:child_process');
const { JSDOM, VirtualConsole } = require('jsdom');

const ROOT = path.resolve(__dirname, '..');
const ASSETS = path.join(ROOT, 'vitrine-video-app/src/main/assets');
const V17 = path.join(ASSETS, 'mockup/v17');
const REF = '781b3b2667ae18704f0f1ceaa3ceb06646556b37';
const STATE_KEY = 'vitrine-livraison-moteur-state-v1';
const OUT = 'vitrine:livraison-moteur';
const IN = 'vitrine:livraison-moteur:entree';
const adapterSource = fs.readFileSync(path.join(ASSETS, 'livraison-moteur-adapter.js'), 'utf8');
const navigationAdapter = adapterSource.replace('location.replace(target.href);', 'window.__testNavigation = target.href;');
const contracts = JSON.parse(fs.readFileSync(path.join(ASSETS, 'pack-contracts.json'), 'utf8'));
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

function sha(file) { return crypto.createHash('sha256').update(fs.readFileSync(file)).digest('hex'); }
function gitShow(spec) { return execFileSync('git', ['show', spec], { cwd: ROOT, maxBuffer: 64 * 1024 * 1024 }); }
function walk(root, predicate = () => true) {
  const result = [];
  for (const entry of fs.readdirSync(root, { withFileTypes: true })) {
    const file = path.join(root, entry.name);
    if (entry.isDirectory()) result.push(...walk(file, predicate));
    else if (predicate(file)) result.push(file);
  }
  return result;
}
function relativeFiles(root, predicate) { return walk(root, predicate).map(file => path.relative(root, file)).sort(); }
function makeDom(url, html = '<!doctype html><html><head></head><body></body></html>', stored = null) {
  const navigationErrors = [];
  const virtualConsole = new VirtualConsole();
  virtualConsole.on('jsdomError', error => {
    if (!String(error.message).includes('Not implemented: navigation')) navigationErrors.push(error);
  });
  const dom = new JSDOM(html, { url, runScripts: 'outside-only', pretendToBeVisual: true, virtualConsole });
  if (stored) dom.window.sessionStorage.setItem(STATE_KEY, JSON.stringify(stored));
  return { dom, navigationErrors };
}
function loadContracts(window) { window.eval(fs.readFileSync(path.join(ASSETS, 'pack-contracts.js'), 'utf8')); }
function loadNative(window) { window.eval(fs.readFileSync(path.join(ASSETS, 'livraison-moteur-native.js'), 'utf8')); }
function loadAdapter(window, source = adapterSource) {
  loadContracts(window); loadNative(window); window.eval(source);
  window.dispatchEvent(new window.Event('load'));
}
function outEvent(dom, type, detail, target = 'document') {
  const event = new dom.window.CustomEvent(type, { detail, bubbles: true, cancelable: true });
  (target === 'window' ? dom.window : dom.window.document).dispatchEvent(event);
}
function requests(dom) {
  const result = [];
  dom.window.addEventListener(OUT, event => result.push(event.detail));
  return result;
}
function baseState(extra = {}) {
  return {
    language: 'fr', sector: 'commerce', format: 't1', specialty: null, scene: 1,
    answers: {}, captures: {}, render: {
      requestId: null, creationId: null, renderStatus: 'pending', progress: null,
      videoId: null, videoUri: null, posterUri: null, duration: null,
      aspectRatio: null, errorMessage: null
    }, ...extra
  };
}

function testFrozenInputs() {
  const manifest = JSON.parse(fs.readFileSync(path.join(ROOT, 'drafts/separation-baseline-781b3b2/baseline-huit-gabarits.json'), 'utf8'));
  const packages = relativeFiles(path.join(ASSETS, 'packages'), () => true);
  assert.equal(packages.length, 8, 'exactement huit ZIP opérationnels');
  for (const [name, row] of Object.entries(manifest.templates)) {
    const file = path.join(ASSETS, 'packages', name);
    assert.ok(fs.existsSync(file), `ZIP présent: ${name}`);
    assert.equal(sha(file), row.sha256, `ZIP historique exact: ${name}`);
    assert.deepEqual(fs.readFileSync(file), gitShow(`781b3b2:vitrine-video-app/src/main/assets/packages/${name}`), `octets Git exacts: ${name}`);
  }
  assert.equal(packages.some(name => name.includes('BEAUTE')), false, 'aucun ZIP Beauté dans les assets opérationnels');
  for (const [format, pack] of Object.entries(contracts.templates)) {
    assert.equal(sha(path.join(ASSETS, pack.asset)), pack.packSha256, `SHA du contrat ${format}`);
  }
  const historical = path.join(ROOT, 'drafts/separation-baseline-781b3b2/archives-historiques/BEAUTE-T1-1.0.1.zip');
  assert.ok(fs.existsSync(historical), 'archive historique Beauté conservée');
  assert.equal(sha(historical), shaFromBytes(gitShow('781b3b2:vitrine-video-app/src/main/assets/packages/BEAUTE-T1-1.0.1.zip')));
  // Every restored Kotlin source is byte-identical to the requested Git commit.
  for (const prefix of ['vitrine-render-engine/src/main/kotlin', 'vitrine-video-app/src/main/kotlin']) {
    const files = relativeFiles(path.join(ROOT, prefix), file => file.endsWith('.kt'));
    for (const relative of files) {
      const spec = `781b3b2:${prefix}/${relative}`;
      assert.deepEqual(fs.readFileSync(path.join(ROOT, prefix, relative)), gitShow(spec), `source exacte: ${prefix}/${relative}`);
    }
  }
  // V17 source bytes, including Beauty screens and visuals, were not changed by isolation.
  const v17Rows = fs.readFileSync(path.join(ROOT, 'drafts/separation-baseline-781b3b2/v17-avant-separation.sha256'), 'utf8').trim().split('\n');
  for (const row of v17Rows) {
    const [hash, relative] = row.split('  ');
    assert.equal(sha(path.join(ROOT, relative)), hash, `V17 inchangé: ${relative}`);
  }
  assert.ok(fs.existsSync(path.join(V17, 'parcours/assets/beauty-1.webp')));
  assert.ok(fs.existsSync(path.join(V17, 'presentations/assets/coiffeur.webp')));
  assert.ok(fs.existsSync(path.join(V17, 'suite/questions-v10.js')));
  assert.ok(fs.existsSync(path.join(V17, 'suite/devise.js')));
}
function shaFromBytes(bytes) { return crypto.createHash('sha256').update(bytes).digest('hex'); }

function testPackContractsMatchHistoricalZip() {
  const temporary = fs.mkdtempSync(path.join(os.tmpdir(), 'vitrine-baseline-contracts-'));
  const fixture = path.join(ROOT, 'drafts/separation-baseline-781b3b2/huit-gabarits-originaux.zip');
  const fixtureSha = fs.readFileSync(path.join(ROOT, 'drafts/separation-baseline-781b3b2/huit-gabarits-originaux.sha256'), 'utf8').trim().split(/\s+/)[0];
  assert.equal(sha(fixture), fixtureSha, 'archive de test des huit ZIP intacte');
  try {
    const output = path.join(temporary, 'contracts.json');
    execFileSync('python3', [
      '-B', 'drafts/livraison-moteur-reception/android/tools/generate_pack_contracts.py',
      '--zip', 'drafts/separation-baseline-781b3b2/huit-gabarits-originaux.zip',
      '--old-questions', 'vitrine-video-app/src/main/assets/mockup/v17/suite/questions-v10.js',
      '--output-json', output,
      '--output-js', path.join(temporary, 'contracts.js')
    ], { cwd: ROOT, stdio: 'pipe' });
    const generated = JSON.parse(fs.readFileSync(output, 'utf8'));
    assert.deepEqual(contracts.templates, generated.templates,
      'chaque champ, libellé, règle requis et durée doit provenir des huit ZIP historiques');
    assert.equal(contracts.referenceCommit, REF);
    assert.equal(contracts.engineSourceCommit, REF);
    assert.equal(Object.values(contracts.templates).some(pack => pack.templateId.includes('BEAUTE')), false);
  } finally {
    fs.rmSync(temporary, { recursive: true, force: true });
  }
}

function testBeautyNavigationAndGuard() {
  const stored = baseState({ sector: 'beaute', format: 'b1', specialty: 'coiffeur' });
  const { dom, navigationErrors } = makeDom('https://app.test/mockup/v17/parcours/index.html?ecran=secteurs&lang=fr', undefined, stored);
  const sent = requests(dom);
  loadAdapter(dom.window, navigationAdapter);
  outEvent(dom, 'vitrine:parcours-action', { screen: 'secteurs', action: 'select', choice: 'beaute' });
  assert.match(dom.window.__testNavigation, /parcours\/index\.html\?[^#]*ecran=specialites/, 'le secteur Beauté reste navigable');
  outEvent(dom, 'vitrine:parcours-action', { screen: 'specialites', action: 'select', choice: 'coiffeur' });
  assert.match(dom.window.__testNavigation, /presentations\/index\.html\?[^#]*ecran=coiffeur/, 'la spécialisation Beauté reste navigable');
  outEvent(dom, 'vitrine:presentation-action', { screen: 'coiffeur', action: 'next' });
  assert.match(dom.window.__testNavigation, /formats-beaute/, 'les cartes Beauté restent accessibles');
  outEvent(dom, 'vitrine:parcours-action', { screen: 'formats-beaute', action: 'select', choice: 'b1', specialty: 'coiffeur' });
  assert.match(dom.window.__testNavigation, /index\.html\?[^#]*format=b1/, 'la maquette de modèle reste visible');
  outEvent(dom, 'vitrine:montre-action', { action: 'next', format: 'b1' });
  assert.equal(sent.some(request => ['filmer', 'lancer-montage', 'reponses'].includes(request.operation)), false, 'aucune opération Beauté n’est émise');
  assert.equal(dom.window.vitrineLivraisonMoteur.requestFilming(), false, 'la capture Beauté est refusée');
  assert.equal(dom.window.vitrineLivraisonMoteur.requestMontage(), false, 'le montage Beauté est refusé');
  assert.equal(navigationErrors.length, 0);
  dom.window.close();
}

function testOperationalMappingAndCurrency() {
  for (const [format, templateId] of Object.entries(expectedTemplates)) {
    const pack = contracts.templates[format];
    assert.equal(pack.templateId, templateId);
    assert.deepEqual(pack.fields.map(field => field.id), expectedFields[format], `correspondance V17/${format}`);
    const html = fs.readFileSync(path.join(V17, 'suite/index.html'), 'utf8');
    const { dom, navigationErrors } = makeDom(`https://app.test/mockup/v17/suite/index.html?ecran=questions&format=${format}&lang=fr`, html);
    loadContracts(dom.window);
    dom.window.eval(fs.readFileSync(path.join(V17, 'suite/questions-v10.js'), 'utf8'));
    dom.window.eval(fs.readFileSync(path.join(V17, 'suite/devise.js'), 'utf8'));
    dom.window.eval(fs.readFileSync(path.join(V17, 'suite/suite.js'), 'utf8'));
    assert.deepEqual(Array.from(dom.window.vitrineQuestionsV10[format], field => field.id), pack.fields.map(field => field.id),
      `ordre des questions V17 ${format}`);
    const originalUi = {
      labels: [...dom.window.document.querySelectorAll('#form label')].map(label => label.textContent),
      placeholders: [...dom.window.document.querySelectorAll('#form input')].map(input => input.placeholder),
      currencies: [...dom.window.document.querySelectorAll('#form button.currency')].map(button => button.textContent)
    };
    loadNative(dom.window); dom.window.eval(navigationAdapter);
    dom.window.dispatchEvent(new dom.window.Event('load'));
    const audit = dom.window.__vitrineBaselineContractAudit;
    assert.ok(audit, `audit du formulaire ${format}`);
    assert.deepEqual([...audit.missingFields], [], `aucun champ historique absent de V17: ${format}`);
    assert.deepEqual([...audit.unexpectedFields], [], `aucun champ V17 inconnu: ${format}`);
    assert.deepEqual({
      labels: [...dom.window.document.querySelectorAll('#form label')].map(label => label.textContent),
      placeholders: [...dom.window.document.querySelectorAll('#form input')].map(input => input.placeholder),
      currencies: [...dom.window.document.querySelectorAll('#form button.currency')].map(button => button.textContent)
    }, originalUi, `libellés, placeholders et devise inchangés: ${format}`);
    for (const input of dom.window.document.querySelectorAll('#form input')) {
      const field = pack.fields.find(item => item.id === input.name);
      input.value = field && !field.required ? '' : `valeur-${input.name}`;
      if (input.name === 'q-prix' || input.name === 'q-promo') input.value = '1 500 FCFA';
    }
    // Optional UI fields must follow the pack, without changing V17 source text.
    for (const [f, id] of [['t3', 'q-prix'], ['t4', 'q-fin'], ['r1', 'q-accroche'], ['r2', 'q-accroche'], ['r3', 'q-accroche']]) {
      if (f === format) assert.equal(dom.window.document.getElementById(id).required, false, `${id} facultatif`);
    }
    const sent = requests(dom);
    dom.window.document.getElementById('form').dispatchEvent(new dom.window.Event('submit', { bubbles: true, cancelable: true }));
    const request = sent.find(item => item.operation === 'reponses');
    assert.ok(request, `soumission ${format}`);
    assert.equal(request.templateId, templateId);
    assert.equal(request.packAsset, pack.asset);
    assert.equal(request.packSha256, pack.packSha256);
    assert.deepEqual(Object.keys(request.fields).sort(), Array.from(dom.window.vitrineQuestionsV10[format], field => field.id).sort(),
      `IDs WebView exacts: ${format}`);
    assert.equal(request.fields['q-prix'], '1 500 FCFA', `devise V17 conservée: ${format}`);
    const expectedEngineFields = {};
    for (const field of pack.fields) {
      const value = String(request.fields[field.id] || '').trim();
      if (value || field.requiredKey === true) expectedEngineFields[field.engineKey] = value;
    }
    assert.deepEqual({ ...request.engineFields }, expectedEngineFields, `clés moteur exactes: ${format}`);
    if (pack.fields.some(field => field.id === 'q-prix')) {
      const field = pack.fields.find(item => item.id === 'q-prix');
      assert.equal(request.engineFields[field.engineKey], '1 500 FCFA', `texte moteur inchangé: ${format}`);
    }
    if (format === 't4') assert.equal(request.engineFields.fin, '', 'la clé facultative dans l’UI mais requise par le schéma est conservée');
    assert.equal(navigationErrors.length, 0);
    dom.window.close();
  }
}

function testFormValidationAndMismatch() {
  const html = fs.readFileSync(path.join(V17, 'suite/index.html'), 'utf8');
  const { dom, navigationErrors } = makeDom('https://app.test/mockup/v17/suite/index.html?ecran=questions&format=t1&lang=fr', html);
  loadContracts(dom.window);
  dom.window.eval(fs.readFileSync(path.join(V17, 'suite/questions-v10.js'), 'utf8'));
  dom.window.eval(fs.readFileSync(path.join(V17, 'suite/devise.js'), 'utf8'));
  dom.window.eval(fs.readFileSync(path.join(V17, 'suite/suite.js'), 'utf8'));
  loadNative(dom.window); dom.window.eval(navigationAdapter);
  dom.window.dispatchEvent(new dom.window.Event('load'));
  const sent = requests(dom);
  const inputs = [...dom.window.document.querySelectorAll('#form input')];
  inputs.forEach(input => { input.value = input.name === 'q-prix' ? '1 500 FCFA' : `valeur-${input.name}`; });
  const first = dom.window.document.getElementById('q-nom');
  first.value = '';
  dom.window.document.getElementById('form').dispatchEvent(new dom.window.Event('submit', { bubbles: true, cancelable: true }));
  assert.equal(sent.some(request => request.operation === 'reponses'), false, 'un champ requis vide bloque la soumission');
  assert.equal(dom.window.document.activeElement.id, 'q-nom', 'le champ requis manquant reçoit le focus');
  first.value = 'Boutique';
  first.dispatchEvent(new dom.window.Event('input', { bubbles: true }));
  dom.window.document.getElementById('form').dispatchEvent(new dom.window.Event('submit', { bubbles: true, cancelable: true }));
  assert.equal(sent.filter(request => request.operation === 'reponses').length, 1, 'la correction permet la soumission');
  assert.equal(navigationErrors.length, 0);
  dom.window.close();

  const altered = JSON.parse(JSON.stringify(contracts));
  altered.templates.t1.fields = altered.templates.t1.fields.filter(field => field.id !== 'q-nom');
  const mismatch = makeDom('https://app.test/mockup/v17/suite/index.html?ecran=questions&format=t1&lang=fr', html);
  mismatch.dom.window.vitrinePackContracts = { templates: altered.templates };
  mismatch.dom.window.eval(fs.readFileSync(path.join(V17, 'suite/questions-v10.js'), 'utf8'));
  mismatch.dom.window.eval(fs.readFileSync(path.join(V17, 'suite/devise.js'), 'utf8'));
  mismatch.dom.window.eval(fs.readFileSync(path.join(V17, 'suite/suite.js'), 'utf8'));
  loadNative(mismatch.dom.window); mismatch.dom.window.eval(navigationAdapter);
  mismatch.dom.window.dispatchEvent(new mismatch.dom.window.Event('load'));
  const mismatchSent = requests(mismatch.dom);
  mismatch.dom.window.document.querySelectorAll('#form input').forEach(input => { input.value = `valeur-${input.name}`; });
  mismatch.dom.window.document.getElementById('form').dispatchEvent(new mismatch.dom.window.Event('submit', { bubbles: true, cancelable: true }));
  assert.deepEqual([...mismatch.dom.window.__vitrineBaselineContractAudit.unexpectedFields], ['q-nom']);
  assert.equal(mismatch.dom.window.document.getElementById('vitrine-contract-mismatch').getAttribute('role'), 'alert');
  assert.equal(mismatchSent.some(request => request.operation === 'reponses'), false, 'une divergence ne supprime aucun champ silencieusement');
  assert.equal(mismatch.navigationErrors.length, 0);
  mismatch.dom.window.close();
}

function testNativeScopeSource() {
  const host = fs.readFileSync(path.join(ROOT, 'vitrine-video-app/src/main/java/com/vitrinevideo/delivery/DeliveryMainActivity.java'), 'utf8');
  const pack = fs.readFileSync(path.join(ROOT, 'vitrine-video-app/src/main/java/com/vitrinevideo/delivery/PackContract.java'), 'utf8');
  const scope = fs.readFileSync(path.join(ROOT, 'vitrine-video-app/src/main/java/com/vitrinevideo/delivery/BaselineScope.java'), 'utf8');
  assert.match(host, /BaselineScope\.requireOperational\(requestedTemplate\)/);
  assert.match(pack, /BaselineScope\.requireOperational\(candidate\.templateId\)/);
  for (const id of Object.values(expectedTemplates)) assert.ok(scope.includes(`"${id}"`), `scope natif: ${id}`);
  assert.match(host, /mockup\/v17\/etapes\/index\.html/, 'entrée V17, pas ancien écran');
  assert.match(host, /onPageFinished[\s\S]*injectBaselineWebAdapter\(\)/, 'adaptation réinjectée après chaque navigation');
  assert.match(host, /pack-contracts\.js[\s\S]*livraison-moteur-native\.js[\s\S]*livraison-moteur-adapter\.js/, 'ordre d’injection contracté');
}

try {
  testPackContractsMatchHistoricalZip();
  testFrozenInputs();
  testBeautyNavigationAndGuard();
  testOperationalMappingAndCurrency();
  testFormValidationAndMismatch();
  testNativeScopeSource();
  console.log('PASS baseline V17 : sources/V17 figés, huit packs, devises, champs et garde-fou Beauté.');
} catch (error) {
  console.error(error.stack || error);
  process.exitCode = 1;
}
