// Browser evidence and overlap/hit-target regression test for the three Beauty specialties.
// Run: node tools/capture_v10_beauty_states.cjs
// This uses the workspace Playwright/Chromium packages and writes 18 PNGs plus JSON evidence.
const fs=require('node:fs'),path=require('node:path'),http=require('node:http'),assert=require('node:assert/strict');
const projectRoot=path.resolve(__dirname,'..');
const root=path.join(projectRoot,'vitrine-video-app/src/main/assets/mockup/v10');
const out=path.join(projectRoot,'docs/evidence/v10-integration-baseline');
const mime={'.html':'text/html; charset=utf-8','.css':'text/css; charset=utf-8','.js':'text/javascript; charset=utf-8','.webp':'image/webp','.mp3':'audio/mpeg','.json':'application/json'};
const {chromium}=require('playwright-core');
function overlap(a,b){return Math.max(a.x,b.x)<Math.min(a.x+a.width,b.x+b.width)-.5&&Math.max(a.y,b.y)<Math.min(a.y+a.height,b.y+b.height)-.5}
function inside(parent,child){return child.x>=parent.x-1&&child.y>=parent.y-1&&child.x+child.width<=parent.x+parent.width+1&&child.y+child.height<=parent.y+parent.height+1}
(async()=>{
 const chromiumModule=path.join(projectRoot,'node_modules/@sparticuz/chromium/build/index.js');const cp=await import('file://'+chromiumModule);await cp.inflate(path.join(projectRoot,'node_modules/@sparticuz/chromium/bin/al2023.tar.br'));process.env.LD_LIBRARY_PATH=['/tmp/al2023/lib',process.env.LD_LIBRARY_PATH].filter(Boolean).join(':');
 const server=http.createServer((req,res)=>{const p=decodeURIComponent(new URL(req.url,'http://127.0.0.1').pathname);const f=path.resolve(root,`.${p==='/'?'/index.html':p}`);if(!f.startsWith(root+path.sep)&&f!==path.join(root,'index.html'))return res.writeHead(403).end();fs.readFile(f,(e,d)=>e?res.writeHead(404).end():res.writeHead(200,{'Content-Type':mime[path.extname(f)]||'application/octet-stream','Accept-Ranges':'bytes','Cache-Control':'no-store'}).end(d));});
 await new Promise(r=>server.listen(0,'127.0.0.1',r));const browser=await chromium.launch({headless:true,executablePath:await cp.default.executablePath(),args:cp.default.args});const reports=[];
 const viewports=[{id:'320x640',w:320,h:640},{id:'430x932',w:430,h:932}];
 const specialties=[{id:'coiffeur',audio:'vo-presentation-coiffeur.mp3',image:'presentation-coiffeur.webp',label:'Coiffure'},{id:'coiffeuse',audio:'vo-presentation-coiffeuse.mp3',image:'presentation-mascot-coiffeuse-fr.webp',label:'Coiffure'},{id:'estheticienne',audio:'vo-presentation-esth.mp3',image:'presentation-mascot-esth-fr.webp',label:'Esthétique'}];
 try{for(const size of viewports)for(const s of specialties){
  const context=await browser.newContext({viewport:{width:size.w,height:size.h},deviceScaleFactor:1,isMobile:true,hasTouch:true,locale:'fr-FR'});
  await context.addInitScript(()=>{const NativeAudio=window.Audio;window.__reviewAudios=[];window.Audio=function(...args){const audio=new NativeAudio(...args);window.__reviewAudios.push(audio);return audio};window.Audio.prototype=NativeAudio.prototype;window.VitrineAndroid={onWebReady(){},setLanguage(){},getTestEntitlementJson(){return JSON.stringify({creditsRemaining:3,testOnly:true})}}});
  const page=await context.newPage(),errors=[];page.on('pageerror',e=>errors.push(e.message));page.on('requestfailed',r=>errors.push(`${r.url()} ${r.failure()?.errorText}`));
  await page.goto(`http://127.0.0.1:${server.address().port}/index.html?lang=fr#s-sector`,{waitUntil:'networkidle',timeout:60000});
  await page.locator('#s-sector [data-sec="beaute"]').click();await page.waitForSelector('#s-specialty.is-active');await page.locator(`#s-specialty [data-specialty="${s.id}"]`).click();await page.waitForSelector('#s-presentation-beaute.is-active');await page.waitForFunction(()=>document.querySelector('.adaptive-beauty-mascot')?.naturalWidth>0);await page.waitForTimeout(200);
  const image=await page.locator('.adaptive-beauty-mascot').getAttribute('src');assert.ok(image.includes(s.image),`${s.id} image ${image} must be the expected specialty art`);
  const inspect=async()=>page.evaluate(()=>{
   const box=e=>{const r=e?.getBoundingClientRect();return r?{x:r.x,y:r.y,width:r.width,height:r.height}:null};
   const audio=document.querySelector('#beaute-pres-hot'),track=document.querySelector('#beaute-pres-track'),next=document.querySelector('#beaute-pres-next');
   const hit=e=>{const r=e.getBoundingClientRect(),n=document.elementFromPoint(r.x+r.width/2,r.y+r.height/2);return {pointerEvents:getComputedStyle(e).pointerEvents,topTarget:n?.id||n?.className||n?.tagName,hitInside:!!n&&(n===e||e.contains(n))}};
   return {screen:document.querySelector('.screen.is-active')?.id,category:document.querySelector('.adaptive-presentation-badge')?.innerText,image:document.querySelector('.adaptive-beauty-mascot')?.getAttribute('src'),listenHidden:audio.hidden,trackHidden:track.hidden,listen:box(audio),track:track.hidden?null:box(track),next:box(next),listenHit:audio.hidden?null:hit(audio),playerToggleHit:track.hidden?null:hit(document.querySelector('#beaute-toggle')),nextHit:hit(next)};
  });
  const before=await inspect();assert.equal(before.category,s.label);assert.equal(before.listenHidden,false);assert.equal(before.trackHidden,true);assert.ok(before.listen.width>0&&before.next.width>0);assert.equal(overlap(before.listen,before.next),false,`${size.id}/${s.id}: listen and Next overlap before play`);assert.equal(before.listenHit.hitInside,true);assert.equal(before.nextHit.hitInside,true);assert.notEqual(before.listenHit.pointerEvents,'none');assert.notEqual(before.nextHit.pointerEvents,'none');
  await page.screenshot({path:path.join(out,`${size.id}-${s.id}-before.png`),animations:'disabled'});
  await page.locator('#beaute-pres-hot').click();
  await page.waitForFunction(expected=>Array.from(window.__reviewAudios).some(a=>a.currentSrc.includes(expected)&&!a.paused),s.audio,{timeout:20000});await page.waitForTimeout(350);
  const during=await inspect();assert.equal(during.listenHidden,true);assert.equal(during.trackHidden,false);assert.ok(during.track.width>0);assert.equal(overlap(during.track,during.next),false,`${size.id}/${s.id}: player and Next overlap during play`);assert.equal(during.playerToggleHit.hitInside,true);assert.equal(during.nextHit.hitInside,true);assert.notEqual(during.playerToggleHit.pointerEvents,'none');assert.notEqual(during.nextHit.pointerEvents,'none');
  const audioState=await page.evaluate(expected=>Array.from(window.__reviewAudios).filter(a=>a.currentSrc.includes(expected)).map(a=>({file:a.currentSrc.split('/').pop().split('?')[0],paused:a.paused,ended:a.ended,currentTime:a.currentTime,duration:a.duration})),s.audio);assert.ok(audioState.some(a=>!a.paused),`${s.id}: expected specialty audio actively playing`);
  await page.screenshot({path:path.join(out,`${size.id}-${s.id}-during.png`),animations:'disabled'});
  await page.waitForFunction(expected=>Array.from(window.__reviewAudios).some(a=>a.currentSrc.includes(expected)&&a.ended),s.audio,{timeout:30000});await page.waitForTimeout(150);
  const after=await inspect();assert.equal(after.listenHidden,false);assert.equal(after.trackHidden,true);assert.equal(overlap(after.listen,after.next),false,`${size.id}/${s.id}: listen and Next overlap after play`);assert.ok(Math.abs(before.next.x-during.next.x)<1&&Math.abs(before.next.y-during.next.y)<1&&Math.abs(before.next.x-after.next.x)<1&&Math.abs(before.next.y-after.next.y)<1,`${size.id}/${s.id}: Next moved in a playback state`);
  const ended=await page.evaluate(expected=>Array.from(window.__reviewAudios).filter(a=>a.currentSrc.includes(expected)).map(a=>({file:a.currentSrc.split('/').pop().split('?')[0],paused:a.paused,ended:a.ended,currentTime:a.currentTime,duration:a.duration})),s.audio);assert.ok(ended.some(a=>a.ended&&a.duration>0&&a.currentTime>=a.duration-.05));
  await page.screenshot({path:path.join(out,`${size.id}-${s.id}-after.png`),animations:'disabled'});
  await page.locator('#beaute-pres-next').click();await page.waitForSelector('#s-formats-beaute.is-active');assert.deepEqual(errors,[]);reports.push({viewport:size.id,specialty:s.id,category:before.category,image,states:{before:{listen:before.listen,next:before.next,hitTests:{listen:before.listenHit,next:before.nextHit}},during:{player:during.track,next:during.next,hitTests:{toggle:during.playerToggleHit,next:during.nextHit},audio:audioState},after:{listen:after.listen,next:after.next,hitTests:{listen:after.listenHit,next:after.nextHit},audio:ended}},noOverlap:true,nextRemainsFixed:true,nextNavigation:'s-formats-beaute',pageErrors:errors});await context.close();
 }}finally{await browser.close();await new Promise(r=>server.close(r))}
 fs.writeFileSync(path.join(out,'beauty-all-specialties-playback-check.json'),JSON.stringify(reports,null,2)+'\n');console.log(JSON.stringify(reports,null,2));
})().catch(e=>{console.error(e);process.exit(1)});
