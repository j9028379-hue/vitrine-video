'use strict';

/* Deterministic control of the screens inventory convention.
 * Convention: 37 entries = 30 catalog screens + 2 runtime states + 5 inline overlays.
 * Run: node tools/check_screens_inventory.js  (exits non-zero on any drift) */
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, '..');
const inv = JSON.parse(fs.readFileSync(path.join(root, 'docs/maquette-vitrine-video/SCREENS_INVENTORY.json'), 'utf8'));
const ref = fs.readFileSync(path.join(root, 'docs/maquette-vitrine-video/SCREENS_REFERENCE.md'), 'utf8');
const index = fs.readFileSync(path.join(root, 'docs/maquette-vitrine-video/INDEX.md'), 'utf8');
const catalog = JSON.parse(fs.readFileSync(path.join(root, 'docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/01_SCREEN_ROUTE_CATALOG.json'), 'utf8'));

assert.equal(inv.schema_version, '1.1.0', 'SCREENS_INVENTORY.json schema_version');
assert.equal(inv.screens.length, 37, 'total entries = 37');
assert.equal(inv.screen_count, inv.screens.length, 'screen_count matches screens[]');
const kinds = {};
for (const s of inv.screens) kinds[s.kind] = (kinds[s.kind] || 0) + 1;
assert.equal(kinds.catalog_screen, 30, '30 catalog screens');
assert.equal(kinds.runtime_state, 2, '2 runtime states');
assert.equal(kinds.overlay_inline, 5, '5 inline overlays');

const catalogIds = new Set(catalog.screens.map(s => s.screen_id));
const invCatalogIds = new Set(inv.screens.filter(s => s.kind === 'catalog_screen').map(s => s.screen_id));
assert.equal(invCatalogIds.size, catalogIds.size, 'inventory keeps the 30 catalog screen_ids');
for (const id of catalogIds) assert.ok(invCatalogIds.has(id), `catalog id present: ${id}`);

const runtimeIds = new Set(inv.screens.filter(s => s.kind === 'runtime_state').map(s => s.screen_id));
assert.deepEqual([...runtimeIds].sort(), ['s-expire', 's-review'], 'runtime states are s-review and s-expire');

const nullIds = inv.screens.filter(s => !s.screen_id || !String(s.screen_id).trim() || !s.title || !String(s.title).trim());
assert.equal(nullIds.length, 0, 'every entry has a screen_id and a title');

const seen = new Set();
for (const s of inv.screens) {
  assert.ok(!seen.has(s.screen_id), `duplicate screen_id: ${s.screen_id}`);
  seen.add(s.screen_id);
}

for (const s of inv.screens) {
  assert.ok(ref.includes(`### ${s.screen_id}\n`), `SCREENS_REFERENCE.md documents ${s.screen_id}`);
}
assert.ok(/37/.test(index) && /30/.test(index) && /2/.test(index) && /5/.test(index), 'INDEX.md states the convention 30+2+5=37');
console.log('PASS screens inventory: 30 catalogue + 2 runtime (s-review, s-expire) + 5 overlays = 37, reference alignée.');
