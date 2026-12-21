'use strict';
const {JSDOM, VirtualConsole} = require('jsdom');
const fs = require('fs');
const assert = require('assert/strict');
const source = fs.readFileSync('vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js', 'utf8');
function make(path, stored) {
  const vc = new VirtualConsole();
  const dom = new JSDOM('<!doctype html><main></main>', {url: 'https://appassets.vitrinevideo.local/mockup/v17/'+path,runScripts:'outside-only',virtualConsole:vc});
  const w = dom.window, calls=[];
  if (stored) for (const [k,v] of Object.entries(stored)) w.sessionStorage.setItem(k,v);
  w.VitrineAndroid = {saveResponses: x=>calls.push(JSON.parse(x)), hasValidatedScene: () => true};
  w.eval(source);
  return {w,calls,storage:()=>Object.fromEntries(Object.entries(w.sessionStorage))};
}
const cases = [];
function test(name, f) {try {f(); cases.push([name,'PASS'])} catch(e) {cases.push([name,'FAIL: '+e.message])}}
test('Aucun écrasement des réponses au démarrage hors formulaire',()=>{
 const {w,calls}=make('avant-tournage/parle-fort.html?format=t1&lang=fr&scene=1',{'vitrine-lot17-state':JSON.stringify({sector:'commerce',format:'t1',answers:{nom:'Ma boutique'}})});
 w.document.dispatchEvent(new w.CustomEvent('vitrine:avant-tournage-action',{detail:{screen:'parle-fort',action:'start',language:'fr'}}));
 assert.equal(calls.length,0); assert.equal(w.vitrineParcours.getState().answers.nom,'Ma boutique'); w.close();
});
for(const [id,sector,format] of [['COMMERCE-T3','commerce','t3'],['RESTAURATION-T5','restauration','r4'],['BEAUTE-COIFFEUR-T4','beaute','b4']]) test('Restauration '+id,()=>{
 const {w}=make('scenes/guide.html?lang=fr&scene=1');
 const out=JSON.parse(w.VitrineNativeCallback.restoreSessionUi({protocolVersion:1,screenId:'s-capture',templateId:id,validatedCaptures:[]}));
 assert.equal(out.templateId,id); assert.equal(w.vitrineParcours.getState().sector,sector); assert.equal(w.vitrineParcours.getState().format,format); w.close();
});
test('Projection des prises entre documents',()=>{
 const first=make('scenes/guide.html?lang=fr&format=t1&scene=1'); const id=first.w.vitrineParcours.requestCapture(1);
 assert.equal(first.w.vitrineParcours.receiveCapture({requestId:id,scene:1,status:'success',videoId:'opaque-1',videoUri:'content://app/captures/1.mp4'}),true);
 first.w.VitrineNativeCallback.goToSceneGuide(1); // simulate native acceptance of S1
 const saved=first.storage(); first.w.close(); const second=make('scenes/guide.html?lang=fr&format=t1&scene=2',saved);
 assert.equal(second.w.vitrineParcours.getState().captures.length,1); second.w.close();
});
for (const [name,result] of cases) console.log(result+' '+name);
if(cases.some(x=>x[1].startsWith('FAIL'))) process.exitCode=1;
