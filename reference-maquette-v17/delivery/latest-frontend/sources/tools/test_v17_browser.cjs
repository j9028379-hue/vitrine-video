'use strict';
// Chromium desktop emulation; the native API and media are simulated. NOT Android/WebView.
const {chromium}=require('./v17_playwright.cjs');
const assert=require('node:assert/strict');
const BASE='http://127.0.0.1:4246/mockup/v17/';
(async()=>{
 const browser=await chromium.launch({headless:true});let checks=0;
 async function context(width=390,height=844){
  const c=await browser.newContext({viewport:{width,height},isMobile:true,hasTouch:true});
  await c.addInitScript(()=>{window.VitrineAndroid={onWebReady(){},setLanguage(){},onScreenChanged(){},handleHostRequest(){},onTemplateSelected(id){sessionStorage.setItem('test-native-selection',id)},hasValidatedScene(){return false},isAllScenesValidated(){return false}}});
  return c;
 }
 async function setup(page,uri,state={}){await page.goto(BASE+uri,{waitUntil:'domcontentloaded'});await page.evaluate(s=>sessionStorage.setItem('vitrine-lot17-state',JSON.stringify(s)),state);await page.reload({waitUntil:'domcontentloaded'});await page.waitForFunction(()=>!!window.VitrineNativeCallback)}
 const scenarios=[
  ['etapes/index.html?lang=fr&ecran=accueil','#back','etapes/index.html','langue',{}],
  ['parcours/index.html?lang=fr&ecran=secteurs','#back','etapes/index.html','accueil',{}],
  ['parcours/index.html?lang=fr&ecran=specialites','#back','parcours/index.html','secteurs',{sector:'beaute',specialty:'coiffeur'}],
  ['presentations/index.html?lang=fr&ecran=commerce','#presentation-back','parcours/index.html','secteurs',{sector:'commerce',format:'t1'}],
  ['formats/index.html?lang=fr&secteur=commerce','#back','presentations/index.html','commerce',{sector:'commerce',format:'t1'}],
  ['suite/index.html?lang=fr&ecran=questions&format=t1','#back','index.html',null,{sector:'commerce',format:'t1'}],
  ['previsualisation/vue.html?lang=fr&format=t1&scene=2','#flow-back','scenes/guide.html',null,{sector:'commerce',format:'t1',scene:2}],
  ['resultat/index.html?lang=fr','[data-action=back]','parcours/index.html','secteurs',{sector:'commerce',format:'t1'}],
  ['avant-tournage/parle-fort.html?lang=fr&format=t1&scene=1','#film-intro-back','scenes/guide.html',null,{sector:'commerce',format:'t1',scene:1}],
  ['avant-tournage/guide-intro.html?lang=fr&format=t1&scene=1','#guide-intro-back','suite/index.html','questions',{sector:'commerce',format:'t1'}],
  ['pays/index.html?lang=fr','#back','etapes/index.html','abonnement',{sector:'commerce',format:'t1'}],
  ['pass/index.html?lang=fr&country=BJ','[data-action=back]','pays/index.html',null,{sector:'commerce',format:'t1'}],
  ['index.html?lang=fr&format=b1&specialite=coiffeur','.back','parcours/index.html','formats-beaute',{sector:'beaute',specialty:'coiffeur',format:'b1'}],
  ...[1,2,3,4].map(n=>[`scenes/guide.html?lang=fr&format=t1&scene=${n}`,'#flow-back',n===1?'avant-tournage/guide-intro.html':'scenes/guide.html',null,{sector:'commerce',format:'t1',scene:n}])
 ];
 for(const [uri,selector,target,view,state] of scenarios){
  const c=await context(), p=await c.newPage();await setup(p,uri,state);
  await p.click(selector);await p.waitForURL(u=>u.pathname.endsWith(target) && (!view || u.searchParams.get('ecran')===view) &&
    (!uri.startsWith('scenes/') || state.scene===1 || u.searchParams.get('scene')===String(state.scene-1)));
  const visible=new URL(p.url());if(view)assert.equal(visible.searchParams.get('ecran'),view);
  if(uri.startsWith('scenes/')&&state.scene>1)assert.equal(visible.searchParams.get('scene'),String(state.scene-1));
  await setup(p,uri,state);const r=await p.evaluate(()=>window.VitrineNativeCallback.handleAndroidBack());assert.equal(r,'HANDLED');await p.waitForURL(visible.href);assert.equal(p.url(),visible.href,'visible vs system '+uri);checks++;await c.close();
 }
 // Same template must not reset Beauty; a changed template requires consent.
 {
  const c=await context(),p=await c.newPage();
  const uri='parcours/index.html?ecran=formats-beaute&specialite=coiffeur&lang=fr';
  const state={sector:'beaute',specialty:'coiffeur',format:'b1',answers:{salon:'Brouillon'}};
  await setup(p,uri,state);await p.evaluate(()=>sessionStorage.setItem('vitrine-lot17-native-template-v1','BEAUTE-COIFFEUR-T1'));
  await p.evaluate(()=>document.dispatchEvent(new CustomEvent('vitrine:parcours-action',{bubbles:true,cancelable:true,detail:{action:'select',screen:'formats-beaute',choice:'b1',language:'fr'}})));
  await p.waitForURL(u=>u.pathname.endsWith('/mockup/v17/index.html'));assert.equal(await p.evaluate(()=>sessionStorage.getItem('test-native-selection')),null);
  await setup(p,uri,state);await p.evaluate(()=>document.dispatchEvent(new CustomEvent('vitrine:parcours-action',{bubbles:true,cancelable:true,detail:{action:'select',screen:'formats-beaute',choice:'b2',language:'fr'}})));
  assert.equal(await p.locator('#vitrine-template-confirm[open]').count(),1);assert.equal(await p.evaluate(()=>sessionStorage.getItem('test-native-selection')),null);
  assert.equal(await p.evaluate(()=>window.VitrineNativeCallback.handleAndroidBack()),'HANDLED');assert.equal(await p.locator('#vitrine-template-confirm[open]').count(),0);
  await p.evaluate(()=>document.dispatchEvent(new CustomEvent('vitrine:parcours-action',{bubbles:true,cancelable:true,detail:{action:'select',screen:'formats-beaute',choice:'b2',language:'fr'}})));
  await p.locator('#vitrine-template-confirm button').last().click();await p.waitForURL(u=>u.pathname.endsWith('/mockup/v17/index.html'));
  assert.equal(await p.evaluate(()=>sessionStorage.getItem('test-native-selection')),'BEAUTE-COIFFEUR-T2');checks+=3;await c.close();
 }
 // Native checkpoint simulation restores T4's conditional fields across documents.
 {
  const c=await context(),p=await c.newPage();await setup(p,'etapes/index.html?ecran=langue&lang=fr',{});
  const values={commerce:'Boutique',produit:'Article',habituel:'5000',promo:'4000',fin:'vendredi',localisation:'Quartier',whatsapp:'123456'};
  await p.evaluate(()=>sessionStorage.setItem('vitrine-preview-answers-t4',JSON.stringify({'q-nom':'ancien brouillon'})));
  const applied=await p.evaluate(responses=>JSON.parse(window.VitrineNativeCallback.restoreSessionUi({protocolVersion:1,screenId:'s-questions',templateId:'COMMERCE-T4',responses,validatedCaptures:[],uiStateJson:JSON.stringify({inputs:{'q-promo':'4000','q-fin':'vendredi'}})})),values);
  assert.equal(applied.inputs['q-promo'],'4000');await p.waitForURL(u=>u.pathname.endsWith('/suite/index.html'));await p.waitForFunction(()=>!!window.VitrineNativeCallback);
  await p.waitForFunction(()=>document.querySelector('#q-promo')?.value==='4000');assert.equal(await p.inputValue('#q-fin'),'vendredi');assert.equal(await p.inputValue('#q-nom'),'Boutique');checks++;await c.close();
 }
 // Overlay priority, before any click of a visible back button.
 {
  const c=await context(),p=await c.newPage();await setup(p,'scenes/guide.html?lang=fr&format=t1&scene=1',{sector:'commerce',format:'t1'});
  const before=p.url();await p.evaluate(()=>{let d=document.createElement('dialog');d.innerHTML='<p>Test</p>';document.body.append(d);d.showModal()});
  assert.equal(await p.evaluate(()=>window.VitrineNativeCallback.handleAndroidBack()),'HANDLED');assert.equal(p.url(),before);assert.equal(await p.locator('dialog[open]').count(),0);checks++;await c.close();
 }
 // The four scene controls have equal geometry at multiple phone sizes.
 for(const [width,height] of [[320,640],[390,844],[412,892],[831,1893]]){
  const c=await context(width,height),p=await c.newPage();let boxes=[];
  for(let scene=1;scene<=4;scene++){
   await setup(p,`scenes/guide.html?lang=fr&format=t1&scene=${scene}`,{sector:'commerce',format:'t1',scene});
   const b=await p.locator('#flow-back').boundingBox();assert.ok(b);boxes.push([b.x,b.y,b.width,b.height]);
   const info=await p.evaluate(()=>({scrollWidth:document.documentElement.scrollWidth,innerWidth,body:document.body.innerText}));
   assert.ok(info.scrollWidth<=info.innerWidth+1,'horizontal overflow '+width);assert.ok(!info.body.includes('GUIDE'));assert.ok(!/Scène\s+\d\s*\/\s*4/.test(info.body));assert.ok(!info.body.includes(',N'));assert.ok(!info.body.includes('content://'));assert.ok(!info.body.includes('/data/user/'));assert.ok(info.body.includes('VIDÉO D’EXEMPLE'));
  }
  for(const b of boxes)assert.deepEqual(b,boxes[0],`back alignment width ${width}`);
  await p.evaluate(()=>window.VitrineNativeCallback.applySystemInsets(24,0,32,0,0));
  const backBox=await p.locator('#flow-back').boundingBox(), startBox=await p.locator('#flow-start').boundingBox();
  assert.ok(backBox.y>=24,`top inset width ${width}`);assert.ok(startBox.y+startBox.height<=height-32+1,`bottom inset width ${width}`);
  checks+=5;await c.close();
 }
 await browser.close();console.log(`PASS ${checks} navigateur Chromium simulé : retours comparés, dialogue, 4 scènes et 4 tailles. Ni WebView ni Android.`);
})().catch(e=>{console.error(e);process.exit(1)});
