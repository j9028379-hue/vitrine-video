'use strict';
// Requires the explicit browser-only preview server on port 4250.
const {chromium}=require('./v17_playwright.cjs');const assert=require('node:assert/strict');
(async()=>{const b=await chromium.launch({headless:true}),p=await b.newPage({viewport:{width:390,height:844}});
await p.goto('http://127.0.0.1:4250/');await p.waitForFunction(()=>!!window.VitrineNativeCallback);assert.match(await p.locator('#browser-preview-notice').innerText(),/aucune caméra/i);
await p.locator('[data-action=next]').click();await p.waitForURL('**/etapes/index.html?**ecran=accueil**');
await p.goto('http://127.0.0.1:4250/mockup/v17/scenes/guide.html?lang=fr&format=t1&scene=1');await p.waitForFunction(()=>!!window.vitrineParcours);await p.click('#flow-start');await p.waitForURL('**/avant-tournage/parle-fort.html?**');await p.waitForFunction(()=>!!window.vitrineParcours);await p.click('#film-intro-start');
await p.waitForTimeout(100);assert.equal(await p.evaluate(()=>window.vitrineParcours.getState().captures.length),0);assert.match(await p.locator('#browser-preview-notice').innerText(),/aucun montage/i);await b.close();console.log('PASS aperçu navigateur identifié : navigation, demande caméra refusée, aucun succès natif inventé.');})().catch(e=>{console.error(e);process.exit(1)});
