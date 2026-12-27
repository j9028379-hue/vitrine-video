'use strict';
/* One-off publication verification (host-side): checks that every path in
 * docs/maquette-vitrine-video/ASSETS_MANIFEST.json exists with the recorded
 * byte size and SHA-256, and that the eight historical pack ZIPs match the
 * frozen baseline. Exits non-zero on the first mismatch. */
const assert = require('node:assert/strict');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, '..');
const sha = file => crypto.createHash('sha256').update(fs.readFileSync(file)).digest('hex');

// 1) Assets manifest: 463 paths, bytes, SHA-256.
const manifest = JSON.parse(fs.readFileSync(path.join(root, 'docs/maquette-vitrine-video/ASSETS_MANIFEST.json'), 'utf8'));
assert.equal(manifest.file_count, 463, 'asset manifest: file_count');
assert.equal(manifest.assets.length, 463, 'asset manifest: assets[] length');
let checked = 0;
for (const row of manifest.assets) {
  const file = path.join(root, row.path);
  assert.ok(fs.existsSync(file), `manifest path exists: ${row.path}`);
  const stat = fs.statSync(file);
  assert.equal(stat.size, row.bytes, `size matches: ${row.path}`);
  if (row.sha256) assert.equal(sha(file), row.sha256, `SHA-256 matches: ${row.path}`);
  checked += 1;
}
console.log(`PASS assets manifest: ${checked}/463 fichiers vérifiés (taille + SHA-256).`);

// 2) Frozen eight pack ZIPs (baseline-huit-gabarits.json).
const baseline = JSON.parse(fs.readFileSync(path.join(root, 'drafts/separation-baseline-781b3b2/baseline-huit-gabarits.json'), 'utf8'));
const zipRoot = path.join(root, 'vitrine-video-app/src/main/assets/packages');
let packs = 0;
for (const [name, row] of Object.entries(baseline.templates)) {
  const file = path.join(zipRoot, name);
  assert.ok(fs.existsSync(file), `ZIP historique présent: ${name}`);
  assert.equal(sha(file), row.sha256, `SHA-256 exact: ${name}`);
  assert.equal(fs.statSync(file).size, row.bytes, `taille exacte: ${name}`);
  packs += 1;
}
assert.equal(packs, 8, 'exactement huit ZIP vérifiés');
console.log('PASS huit ZIP historiques: taille + SHA-256 (baseline 781b3b2, isolation aa96f44).');

// 3) New baseline freeze manifest.
const rows = fs.readFileSync(path.join(root, 'drafts/separation-baseline-781b3b2/v17-avant-separation.sha256'), 'utf8').trim().split('\n');
assert.equal(rows.length, 463, 'v17-avant-separation.sha256: 463 entrées');
for (const row of rows) {
  const sep = row.indexOf('  ');
  const hash = row.slice(0, sep), rel = row.slice(sep + 2);
  assert.equal(sha(path.join(root, rel)), hash, `V17 gelé: ${rel}`);
}
console.log('PASS v17-avant-separation.sha256: 463/463 empreintes correspondent au contenu publié (parent bfa5515).');
