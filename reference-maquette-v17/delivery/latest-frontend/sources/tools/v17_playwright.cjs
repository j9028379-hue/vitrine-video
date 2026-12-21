'use strict';
// Optional browser-test dependency; production application has no Playwright dependency.
try {
  module.exports = require(process.env.PLAYWRIGHT_MODULE || 'playwright');
} catch (error) {
  try { module.exports = require('/tmp/ui-test/node_modules/playwright'); }
  catch (_) { throw new Error('Install Playwright separately or set PLAYWRIGHT_MODULE to its module path.'); }
}
