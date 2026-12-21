'use strict';
// Real MP3 playback by headless Chromium, not by Android; no listening judgement.
const {chromium}=require('./v17_playwright.cjs');
const assert=require('node:assert/strict');
(async()=>{const b=await chromium.launch({headless:true,args:['--autoplay-policy=no-user-gesture-required']});const p=await b.newPage();let count=0;
for(const [format,specialite,lang] of [['t1','coiffeur','fr'],['t1','coiffeur','en'],['b1','estheticienne','fr'],['r4','coiffeur','fr']]){
 await p.goto(`http://127.0.0.1:4246/mockup/v17/scenes/guide.html?format=${format}&specialite=${specialite}&scene=1&lang=${lang}`,{waitUntil:'domcontentloaded'});
 const original=await p.$eval('#guide-audio',a=>a.getAttribute('src'));assert.ok(original);
 // The local Python server does not implement HTTP Range; a Blob of the exact
 // referenced file permits seeking to the end without altering repository media.
 await p.evaluate(async()=>{const a=document.querySelector('#guide-audio');const blob=await (await fetch(a.src)).blob();a.src=URL.createObjectURL(blob)});
 await p.click('#guide-audio-toggle');await p.waitForFunction(()=>{let a=document.querySelector('#guide-audio');return !a.paused&&a.currentTime>0},null,{timeout:10000});
 let first=await p.$eval('#guide-audio',a=>({src:a.getAttribute('src'),time:a.currentTime,duration:a.duration}));assert.ok(first.src&&Number.isFinite(first.duration));
 await p.click('#guide-audio-toggle');assert.equal(await p.$eval('#guide-audio',a=>a.paused),true);
 await p.click('#guide-audio-toggle');await p.waitForFunction(t=>document.querySelector('#guide-audio').currentTime>t,first.time,{timeout:5000});
 await p.$eval('#guide-audio',a=>{a.currentTime=Math.max(0,a.duration-0.12)});await p.waitForFunction(()=>document.querySelector('#guide-audio').ended,null,{timeout:8000});
 await p.click('#guide-audio-toggle');await p.waitForFunction(()=>{let a=document.querySelector('#guide-audio');return !a.paused&&!a.ended&&a.currentTime<2},null,{timeout:5000});
 count++;}
 await b.close();console.log(`PASS ${count} lectures MP3 réelles en Chromium headless : lecture, pause, reprise, fin et nouvelle écoute. Pas de validation sonore humaine ni Android.`)
})().catch(e=>{console.error(e);process.exit(1)});
