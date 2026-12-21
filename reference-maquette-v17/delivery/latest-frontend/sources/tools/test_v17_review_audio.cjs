'use strict';
// Playback state is simulated in jsdom; verifies exclusivity, not audible output.
const fs=require('node:fs'),assert=require('node:assert/strict'),{JSDOM,VirtualConsole}=require('jsdom');const base='vitrine-video-app/src/main/assets/mockup/v17/';
(async()=>{const d=new JSDOM(fs.readFileSync(base+'previsualisation/vue.html','utf8'),{url:'https://appassets.vitrinevideo.local/mockup/v17/previsualisation/vue.html?format=t1&scene=1&lang=fr',runScripts:'outside-only',pretendToBeVisual:true,virtualConsole:new VirtualConsole()});const w=d.window;
Object.defineProperty(w.HTMLMediaElement.prototype,'paused',{configurable:true,get(){return !this.__playing}});Object.defineProperty(w.HTMLMediaElement.prototype,'ended',{configurable:true,get(){return false}});
w.HTMLMediaElement.prototype.pause=function(){this.__playing=false;this.dispatchEvent(new w.Event('pause'))};w.HTMLMediaElement.prototype.play=function(){this.__playing=true;this.dispatchEvent(new w.Event('play'));return Promise.resolve()};w.HTMLMediaElement.prototype.load=function(){};
w.eval(fs.readFileSync(base+'scenes/donnees-scenes.js','utf8'));w.eval(fs.readFileSync(base+'previsualisation/vue.js','utf8'));
const video=w.document.querySelector('#video'),audio=w.document.querySelector('#recap-audio');w.vitrineReview.setCapture({scene:1,videoId:'native-test-id',videoUri:'content://app/test'});video.dispatchEvent(new w.Event('loadeddata'));
await video.play();w.document.querySelector('#recap-button').click();await Promise.resolve();assert.equal(video.paused,true);assert.equal(audio.paused,false);
w.document.querySelector('#play').click();await Promise.resolve();assert.equal(audio.paused,true);assert.equal(video.paused,false);
assert.equal(w.document.querySelector('#flow-back').hidden,false);assert.doesNotMatch(w.document.body.textContent,/content:\/\/|\/data\/user/);w.close();console.log('PASS prévisualisation : exclusivité vidéo/audio et retour visible (états média simulés).');})().catch(e=>{console.error(e);process.exit(1)});
