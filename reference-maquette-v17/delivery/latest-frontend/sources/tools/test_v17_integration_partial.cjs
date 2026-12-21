'use strict';
// Front-end regression tests only; native methods here are spies, not Android.
const {JSDOM, VirtualConsole}=require('jsdom');
const assert=require('node:assert/strict');
const fs=require('node:fs');
const base='vitrine-video-app/src/main/assets/mockup/v17/';
const bridge=fs.readFileSync(base+'android-v17-bridge.js','utf8');
const suite=fs.readFileSync(base+'suite/suite.js','utf8');
const questions=fs.readFileSync(base+'suite/questions-v10.js','utf8');
function page(path, options={}) {
 const html=options.suite?fs.readFileSync(base+'suite/index.html','utf8'):'<!doctype html><main></main>';
 const dom=new JSDOM(html,{url:'https://appassets.vitrinevideo.local/mockup/v17/'+path,runScripts:'outside-only',pretendToBeVisual:true,virtualConsole:new VirtualConsole()});
 const w=dom.window, calls=[];
 if(options.state) w.sessionStorage.setItem('vitrine-lot17-state',JSON.stringify(options.state));
 w.VitrineAndroid={saveResponses: json=>calls.push(JSON.parse(json))};
 if(options.suite){w.eval(questions);w.eval(suite)}
 w.eval(bridge); return {w,calls};
}
let count=0;
for(const sector of ['commerce','restauration','beaute']) {
 const formats=sector==='commerce'?['t1','t2','t3','t4']:sector==='restauration'?['r1','r2','r3','r4']:['b1','b2','b4'];
 for(const format of formats) {
  const {w,calls}=page(`suite/index.html?ecran=questions&format=${format}&lang=fr`,{suite:true,state:{sector,format,specialty:'coiffeur'}});
  const input=w.document.querySelector('#form #q-nom'); assert.ok(input,format+' q-nom'); input.value='Réponse test';
  input.dispatchEvent(new w.Event('change',{bubbles:true})); assert.equal(calls.length,1,format+' sauvegarde');
  assert.ok(Object.values(calls[0]).includes('Réponse test'),format+' valeur');w.close();count++;
 }
}
{
 const {w,calls}=page('avant-tournage/parle-fort.html?format=t1&lang=fr&scene=1',{state:{sector:'commerce',format:'t1',answers:{nom:'Réponse conservée'}}});
 w.document.dispatchEvent(new w.CustomEvent('vitrine:avant-tournage-action',{detail:{screen:'parle-fort',action:'start',language:'fr'}}));
 assert.equal(calls.length,0);assert.equal(w.vitrineParcours.getState().answers.nom,'Réponse conservée');w.close();count++;
}
const ids=[...['1','2','3','4'].map(n=>`COMMERCE-T${n}`),...['1','2','3','5'].map(n=>`RESTAURATION-T${n}`),...['COIFFEUR','COIFFEUSE','ESTHETICIENNE'].flatMap(s=>['1','2','4'].map(n=>`BEAUTE-${s}-T${n}`))];
for(const id of ids){
 const {w}=page('scenes/guide.html?lang=fr&scene=1');
 const applied=JSON.parse(w.VitrineNativeCallback.restoreSessionUi({protocolVersion:1,screenId:'s-capture',templateId:id,validatedCaptures:[]}));
 assert.equal(applied.templateId,id,id);w.close();count++;
}
for(const [id,fmt] of [['BEAUTE-T1-ADAPTE','b1'],['BEAUTE-T2','b2']]){
 const {w}=page('scenes/guide.html?lang=fr&scene=1');
 assert.throws(()=>w.VitrineNativeCallback.restoreSessionUi({protocolVersion:1,screenId:'s-capture',templateId:id,validatedCaptures:[]}));
 w.VitrineNativeCallback.restoreSessionUi({protocolVersion:1,screenId:'s-capture',templateId:id,validatedCaptures:[],uiStateJson:JSON.stringify({specialty:'coiffeuse'})});
 assert.equal(w.vitrineParcours.getState().format,fmt);assert.equal(w.vitrineParcours.getState().specialty,'coiffeuse');w.close();count++;
}
console.log(`PASS ${count} contrôles front-end (11 formulaires, Parle fort, 17 identifiants marchands, 2 aliases historiques sans deviner la spécialité). Pas de test Android.`);
