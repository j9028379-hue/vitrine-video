'use strict';
// Simulates Android callbacks and real document replacement. No CameraX or Media3.
const fs=require('node:fs'), assert=require('node:assert/strict'), {JSDOM,VirtualConsole}=require('jsdom');
const source=fs.readFileSync('vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js','utf8');
const session='12345678-1234-4123-8123-123456789abc';
const id=(scene,suffix='1111111111111111',sid=session)=>`capture-${sid}-S${scene}-${suffix}`;
let stored={}, accepted=[false,false,false,false],requests=[];
function open(scene=1) {
 const dom=new JSDOM('<!doctype html><html><head></head><body><main></main></body></html>',{url:`https://appassets.vitrinevideo.local/mockup/v17/scenes/guide.html?lang=fr&format=t1&scene=${scene}`,runScripts:'outside-only',pretendToBeVisual:true,virtualConsole:new VirtualConsole()});
 const w=dom.window;for(const [k,v] of Object.entries(stored))w.sessionStorage.setItem(k,v);
 w.VitrineAndroid={handleHostRequest:raw=>requests.push(JSON.parse(raw)),hasValidatedScene:i=>accepted[i],isAllScenesValidated:()=>accepted.every(Boolean)};
 w.eval(source);return w;
}
function next(w,scene){stored=Object.fromEntries(Object.entries(w.sessionStorage));w.close();return open(scene)}
function capture(w,scene,suffix='1111111111111111'){
 let req=w.vitrineParcours.requestCapture(scene);assert.ok(req);assert.equal(w.vitrineParcours.receiveCapture({requestId:req,scene,status:'success',videoId:id(scene,suffix),videoUri:`content://app/captures/${scene}.mp4`}),true);
}
let w=open(1);
for(let scene=1;scene<=4;scene++){
 capture(w,scene);
 assert.ok(!w.vitrineParcours.getState().validatedScenes.includes(scene),'callback before acceptance must not validate');
 assert.equal(w.vitrineParcours.requestRender(),null,'no render before all native accepts');
 accepted[scene-1]=true;
 if(scene<4){w.VitrineNativeCallback.goToSceneGuide(scene);w=next(w,scene+1)}
}
const render=w.vitrineParcours.requestRender();assert.ok(render);
const payload=requests.at(-1);assert.equal(payload.action,'render.prepare');assert.deepEqual(payload.payload.scenes,[1,2,3,4].map(scene=>({scene,videoId:id(scene)})));
// Returning/reopening a document keeps references; terminal failure releases the render slot.
assert.equal(w.vitrineParcours.receiveRender({requestId:render,renderStatus:'error',errorMessage:'simulated failure'}),true);
w=next(w,2);assert.deepEqual(Array.from(w.vitrineParcours.getState().validatedScenes),[1,2,3,4]);
// Retake only scene 2; the remaining references are not erased.
accepted[1]=false;w.vitrineParcours.invalidateCapture(2);w=next(w,2);
assert.deepEqual(Array.from(w.vitrineParcours.getState().captures,x=>x.scene),[1,3,4]);
assert.equal(w.vitrineParcours.requestRender(),null);
capture(w,2,'2222222222222222');accepted[1]=true;w.VitrineNativeCallback.goToSceneGuide(2);w=next(w,3);
assert.deepEqual(Array.from(w.vitrineParcours.getState().captures,x=>x.scene),[1,2,3,4]);
const r2=w.vitrineParcours.requestRender();assert.ok(r2);assert.equal(requests.at(-1).payload.scenes[1].videoId,id(2,'2222222222222222'));
assert.equal(w.vitrineParcours.receiveRender({requestId:r2,renderStatus:'error',errorMessage:'simulated'}),true);
// A review Back after a new attempt must not replace a previously accepted ID.
capture(w,2,'3333333333333333');w.VitrineNativeCallback.goToSceneGuide(1);w=next(w,2);
assert.equal(w.vitrineParcours.getState().captures.find(x=>x.scene===2).videoId,id(2,'2222222222222222'));
// Restore accepts holes (retake 2) and native snapshot replaces rather than merges cache.
let snapshot={protocolVersion:1,screenId:'s-capture',templateId:'COMMERCE-T1',validatedCaptures:[1,3,4].map(scene=>({scene,videoId:id(scene),videoUri:`content://app/captures/${scene}.mp4`}))};
w.VitrineNativeCallback.restoreSessionUi(snapshot);
assert.deepEqual(Array.from(w.vitrineParcours.getState().captures,x=>x.scene),[1,3,4]);w=next(w,2);
assert.deepEqual(Array.from(w.vitrineParcours.getState().captures,x=>x.scene),[1,3,4]);
const before=JSON.stringify(w.vitrineParcours.getState().captures);
assert.throws(()=>w.VitrineNativeCallback.restoreSessionUi({...snapshot,validatedCaptures:[snapshot.validatedCaptures[2],snapshot.validatedCaptures[0]]}));
assert.equal(JSON.stringify(w.vitrineParcours.getState().captures),before,'invalid restore must preserve references');
// A callback from a different native creation clears stale references, never mixes sessions.
const other='aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa';
let req=w.vitrineParcours.requestCapture(1);assert.ok(req);
assert.equal(w.vitrineParcours.receiveCapture({requestId:req,scene:1,status:'success',videoId:id(1,'aaaaaaaaaaaaaaaa',other),videoUri:'content://app/new/1'}),true);
assert.deepEqual(Array.from(w.vitrineParcours.getState().captures),[]);w.close();
// A verified correlated ready closes the native creation: old web projections
// must not repopulate the next creation.
stored={};accepted=[true,true,true,true];w=open(4);
w.VitrineNativeCallback.restoreSessionUi({...snapshot,validatedCaptures:[1,2,3,4].map(scene=>({scene,videoId:id(scene),videoUri:`content://app/captures/${scene}.mp4`}))});
w.sessionStorage.setItem('vitrine-preview-answers-t1','{\"q-nom\":\"ancien\"}');
const final=w.vitrineParcours.requestRender();assert.ok(final);
assert.equal(w.vitrineParcours.receiveRender({requestId:final,renderStatus:'ready',videoId:'rendered-video',videoUri:'content://app/results/ready.mp4'}),true);
assert.equal(w.vitrineParcours.getState().captures.length,0);assert.equal(w.sessionStorage.getItem('vitrine-preview-answers-t1'),null);
assert.equal(w.sessionStorage.getItem('vitrine-lot17-capture-refs-v1'),null);w.close();
console.log('PASS continuity simulation: 4 captures, review-before-accept, ordered render, document replacement, retake, review back, sparse/invalid restore, session isolation and verified completion cleanup.');
