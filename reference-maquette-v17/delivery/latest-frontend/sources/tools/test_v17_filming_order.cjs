'use strict';
// Chromium host simulation only: no CameraX, native overlay, nor Android.
const {chromium}=require('./v17_playwright.cjs');
const assert=require('node:assert/strict');
const base='http://127.0.0.1:4246/mockup/v17/';
(async()=>{
 const browser=await chromium.launch({headless:true});let checks=0;
 for(const lang of ['fr','en']) for(let scene=1;scene<=4;scene++){
  const context=await browser.newContext({viewport:{width:390,height:844}});
  await context.addInitScript(()=>{
   window.VitrineAndroid={onWebReady(){},setLanguage(){},onScreenChanged(){},handleHostRequest(raw){
    const items=JSON.parse(sessionStorage.getItem('host-requests')||'[]');items.push(JSON.parse(raw));sessionStorage.setItem('host-requests',JSON.stringify(items));
   }};
  });
  const p=await context.newPage();
  await p.goto(base+`scenes/guide.html?lang=${lang}&format=t1&scene=${scene}`);
  await p.evaluate(({scene})=>{sessionStorage.setItem('vitrine-lot17-state',JSON.stringify({sector:'commerce',format:'t1',scene,answers:{nom:'Réponse conservée'}}));},{scene});
  await p.reload();await p.waitForFunction(()=>!!window.vitrineParcours);
  assert.equal(await p.locator('#start-label').innerText(),lang==='fr'?'COMMENCER À FILMER':'START FILMING');
  assert.ok(await p.locator('#guide-audio-toggle').isVisible());
  const audioSrc=await p.locator('#guide-audio').getAttribute('src');assert.ok(audioSrc);
  await p.click('#flow-start');await p.waitForURL(u=>u.pathname.endsWith('/avant-tournage/parle-fort.html')&&u.searchParams.get('scene')===String(scene));
  await p.waitForFunction(()=>!!window.vitrineParcours);
  assert.equal(await p.locator('#film-start-label').innerText(),lang==='fr'?'Commencer à filmer':'Start filming');
  assert.deepEqual(await p.evaluate(()=>JSON.parse(sessionStorage.getItem('host-requests')||'[]')),[],'pas de caméra sur le bouton de l’exemple');
  // Both visible and Android-style back return to the same guide and preserve audio association.
  if(scene%2)await p.click('#film-intro-back');else assert.equal(await p.evaluate(()=>window.VitrineNativeCallback.handleAndroidBack()),'HANDLED');
  await p.waitForURL(u=>u.pathname.endsWith('/scenes/guide.html')&&u.searchParams.get('scene')===String(scene));
  await p.waitForFunction(()=>!!window.vitrineParcours);
  assert.equal(await p.locator('#guide-audio').getAttribute('src'),audioSrc);
  await p.click('#flow-start');await p.waitForURL(u=>u.pathname.endsWith('/avant-tournage/parle-fort.html')&&u.searchParams.get('scene')===String(scene));
  await p.waitForFunction(()=>!!window.vitrineParcours);
  await p.evaluate(()=>{document.querySelector('#film-intro-start').click();document.querySelector('#film-intro-start').click()});
  const requests=await p.evaluate(()=>JSON.parse(sessionStorage.getItem('host-requests')||'[]'));
  assert.equal(requests.length,1,'une seule demande même en cas de double clic');
  const r=requests[0];assert.equal(r.action,'camera.open');assert.equal(r.payload.scene,scene);assert.equal(r.payload.language,lang);
  assert.equal(r.payload.format,'t1');assert.equal(r.payload.answers.nom,'Réponse conservée');assert.ok(r.payload.requestId);
  const visible=await p.locator('body').innerText();assert.ok(!visible.includes('content://')&&!visible.includes('/data/user/'));
  await context.close();checks++;
 }
 await browser.close();console.log(`PASS ${checks} parcours FR/EN : exemple → Parle fort → une demande caméra corrélée, retours même scène, audio conservé, pas de caméra anticipée. Hôte simulé.`);
})().catch(e=>{console.error(e);process.exit(1)});
