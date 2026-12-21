'use strict';
// Synthetic form data and native spy: validates web transitions only.
const {chromium}=require('./v17_playwright.cjs');const assert=require('node:assert/strict');
(async()=>{const b=await chromium.launch({headless:true});const c=await b.newContext({viewport:{width:390,height:844}});
await c.addInitScript(()=>{window.VitrineAndroid={onWebReady(){},setLanguage(){},onScreenChanged(){},saveResponses(x){sessionStorage.setItem('test-last-save',x)},handleHostRequest(){},hasValidatedScene(){return false},isAllScenesValidated(){return false}}});
const p=await c.newPage();let count=0;for(const [sector,formats] of [['commerce',['t1','t2','t3','t4']],['restauration',['r1','r2','r3','r4']],['beaute',['b1','b2','b4']]])for(const format of formats){
 const url=`http://127.0.0.1:4246/mockup/v17/suite/index.html?ecran=questions&format=${format}&lang=fr`;
 await p.goto(url);await p.evaluate(x=>{sessionStorage.clear();sessionStorage.setItem('vitrine-lot17-state',JSON.stringify(x))},{sector,format,specialty:'coiffeur'});await p.reload();await p.waitForFunction(()=>!!window.VitrineNativeCallback);
 const inputs=p.locator('#form input');const n=await inputs.count();assert.ok(n>=4,format);for(let i=0;i<n;i++)await inputs.nth(i).fill('test'+(i+1));
 await p.click('#questions-submit');await p.waitForURL('**/avant-tournage/guide-intro.html?**');
 const saved=await p.evaluate(()=>JSON.parse(sessionStorage.getItem('test-last-save')));assert.ok(Object.values(saved).some(x=>x==='test1'),format);
 await p.click('#guide-intro-next');await p.waitForURL('**/scenes/guide.html?**');await p.click('#flow-start');await p.waitForURL('**/avant-tournage/parle-fort.html?**');await p.click('#film-intro-back');await p.waitForURL('**/scenes/guide.html?**');
 let text=await p.locator('body').innerText();assert.ok(!text.includes(',N'));assert.ok(!text.includes('content://'));assert.ok(!text.includes('/data/user/'));
 await p.click('#flow-back');await p.waitForURL('**/avant-tournage/guide-intro.html?**');await p.click('#guide-intro-back');await p.waitForURL('**/suite/index.html?**');
 await p.waitForSelector('#q-nom');assert.equal(await p.locator('#q-nom').inputValue(),'test1',format+' preserved');count++;
}
await b.close();console.log(`PASS ${count} parcours formulaires Chromium : saisie, consignes, exemple scène 1, Parle fort, retours et conservation ; hôte simulé.`)
})().catch(e=>{console.error(e);process.exit(1)});
