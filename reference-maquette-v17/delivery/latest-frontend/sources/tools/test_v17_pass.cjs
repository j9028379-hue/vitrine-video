'use strict';
// Synthetic host callbacks, not payment execution.
const {JSDOM,VirtualConsole}=require('jsdom');const fs=require('fs');const assert=require('assert/strict');
const root='vitrine-video-app/src/main/assets/mockup/v17/';const read=p=>fs.readFileSync(root+p,'utf8');
for(const status of ['cancelled','error']){
 const dom=new JSDOM(read('pass/index.html'),{url:'https://appassets.vitrinevideo.local/mockup/v17/pass/index.html?lang=fr&country=BJ',runScripts:'outside-only',pretendToBeVisual:true,virtualConsole:new VirtualConsole()});const w=dom.window;w.HTMLMediaElement.prototype.pause=function(){};let requests=[];w.VitrineAndroid={handleHostRequest:x=>requests.push(JSON.parse(x))};w.eval(read('pays/prices.js'));w.eval(read('pass/pass.js'));w.eval(read('android-v17-bridge.js'));
 const express=w.document.querySelector('#choose-express'),pro=w.document.querySelector('#choose-pro');express.click();express.click();pro.click();assert.equal(requests.length,1);assert.equal(express.disabled,true);assert.equal(pro.disabled,true);
 assert.equal(w.vitrineParcours.receivePayment({requestId:'unrelated',status}),false);assert.equal(express.disabled,true);
 assert.equal(w.vitrineParcours.receivePayment({requestId:requests[0].payload.requestId,status}),true);assert.equal(express.disabled,false);assert.equal(pro.disabled,false);assert.match(w.document.body.textContent,/annulée|non confirmée/);pro.click();assert.equal(requests.length,2);assert.equal(requests[1].payload.pass,'pro');w.close();
}
console.log('PASS Pass : double activation, callbacks non corrélés, annulation, erreur, réessai (simulation JS, aucun paiement).');
