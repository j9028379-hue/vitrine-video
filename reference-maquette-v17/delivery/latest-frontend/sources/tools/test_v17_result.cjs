'use strict';
// Simulates host errors and result retries; no native video or export.
const fs=require('fs'),assert=require('assert/strict'),{JSDOM,VirtualConsole}=require('jsdom');const base='vitrine-video-app/src/main/assets/mockup/v17/';
const d=new JSDOM(fs.readFileSync(base+'resultat/index.html','utf8'),{url:'https://appassets.vitrinevideo.local/mockup/v17/resultat/index.html?lang=fr',runScripts:'outside-only',pretendToBeVisual:true,virtualConsole:new VirtualConsole()});const w=d.window;w.HTMLMediaElement.prototype.pause=function(){};w.HTMLMediaElement.prototype.load=function(){};
let requests=[];w.VitrineAndroid={handleHostRequest:x=>requests.push(JSON.parse(x)),hasValidatedScene:()=>true,isAllScenesValidated:()=>true};
w.sessionStorage.setItem('vitrine-lot17-capture-refs-v1',JSON.stringify({version:1,captures:[1,2,3,4].map(scene=>({requestId:'request-'+scene,scene,videoId:'video-'+scene,videoUri:'content://app/scene/'+scene})),pending:null}));
w.eval(fs.readFileSync(base+'resultat/resultat.js','utf8'));w.eval(fs.readFileSync(base+'android-v17-bridge.js','utf8'));
w.vitrineResultat.setRenderResult({requestId:'old-request',renderStatus:'error',errorMessage:'internal /data/user/0/private and content://secret'});
assert.doesNotMatch(w.document.body.textContent,/\/data\/user|content:\/\//);w.document.querySelector('#render-retry').click();assert.equal(requests.length,1);assert.equal(requests[0].action,'render.prepare');assert.deepEqual(requests[0].payload.scenes,[1,2,3,4].map(scene=>({scene,videoId:'video-'+scene})));
w.close();console.log('PASS résultat : erreur sans URI/chemin brut et réessai rendu corrélé (hôte simulé).');
