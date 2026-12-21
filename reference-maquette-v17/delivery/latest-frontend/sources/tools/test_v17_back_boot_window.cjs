'use strict';
// Reproduces the native expression while the JS bridge download is delayed.
// This is a Chromium/host simulation, not an Android WebView test.
const {chromium}=require('./v17_playwright.cjs');
const assert=require('node:assert/strict');
(async()=>{
 const browser=await chromium.launch({headless:true});
 for(const uri of ['etapes/index.html?ecran=accueil&lang=fr','scenes/guide.html?format=t1&scene=1&lang=fr']){
  const c=await browser.newContext();
  await c.addInitScript(()=>{window.VitrineAndroid={onWebReady(){},setLanguage(){},onScreenChanged(){},handleHostRequest(){}}});
  const p=await c.newPage();let arrived,release;const requested=new Promise(r=>arrived=r),gate=new Promise(r=>release=r);
  await p.route('**/android-v17-bridge.js*',async route=>{arrived();await gate;await route.continue()});
  await p.goto('http://127.0.0.1:4246/mockup/v17/'+uri,{waitUntil:'domcontentloaded'});
  await requested;
  const before=await p.evaluate(()=>window.VitrineNativeCallback ? window.VitrineNativeCallback.handleAndroidBack() : 'EXIT_APP');
  assert.equal(before,'EXIT_APP','expression utilisée par MainActivity avant installation du bridge');
  release();await p.waitForFunction(()=>typeof window.VitrineNativeCallback?.handleAndroidBack==='function');
  const after=await p.evaluate(()=>window.VitrineNativeCallback.handleAndroidBack());
  assert.equal(after,'HANDLED','le contrôleur de retour existe après installation');
  console.log('FENÊTRE REPRODUITE : '+uri+' — avant bridge EXIT_APP, après bridge HANDLED.');
  await c.close();
 }
 await browser.close();
 console.log('NON CONFORME : le retour Android ne peut pas être garanti avant le premier JavaScript sans adaptation de la gestion native.');
})().catch(e=>{console.error(e);process.exit(1)});
