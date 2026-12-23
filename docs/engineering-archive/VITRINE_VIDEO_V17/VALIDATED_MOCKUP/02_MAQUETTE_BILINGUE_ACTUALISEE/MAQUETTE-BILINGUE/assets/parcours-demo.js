(()=>{'use strict';
// Aucune fonction native/serveur n'est appelée ici. Le parcours existe seulement
// si demo=1 figure explicitement dans l'URL ; tous les états sont fictifs.
const q=new URLSearchParams(location.search);if(q.get('demo')!=='1')return;
window.__vitrineV17BridgeRequested=true;
const base=new URL('../',document.currentScript.src),lang=q.get('lang')==='en'?'en':'fr',en=lang==='en';
const key='vitrine-flow-demo-v1';let state={mode:'credits',credits:0,country:'BJ',pass:'express'};
try{
 if(q.get('reset')==='1'){
  sessionStorage.removeItem(key);
  if(['credits','express','pro','expire'].includes(q.get('mode')))state.mode=q.get('mode');
  if(q.get('credits')==='3')state.credits=3;
 }else Object.assign(state,JSON.parse(sessionStorage.getItem(key)||'{}'));
}catch(_){}
function persist(){sessionStorage.setItem(key,JSON.stringify(state))}
function go(file,params={}){persist();const u=new URL(file,base);Object.entries({lang,demo:'1',...params}).forEach(([k,v])=>u.searchParams.set(k,v));location.assign(u.href)}
// « Recommencer gratuitement » : nouvelle création, modèles du même secteur.
function restart(){let s={};try{s=JSON.parse(sessionStorage.getItem('vitrine-lot17-state')||'{}')}catch(_){}return s.sector==='beaute'?go('parcours/index.html',{ecran:'formats-beaute',specialite:s.specialty||'coiffeur'}):go('formats/index.html',{secteur:s.sector==='restauration'?'restauration':'commerce'})}
function result(){go('resultat/apercu.html',{mode:state.mode,credits:state.credits})}
// L’entrée historique « fin d’abonnement » rejoint directement le nouvel écran.
if(q.get('ecran')==='expire'&&/\/etapes\/(?:index\.html)?$/.test(location.pathname)){state.mode='expire';state.offerOrigin='expired';go('renouvellement/index.html');return}
function handle(e){const d=e.detail||{},a=d.action;e.preventDefault();e.stopImmediatePropagation();
 if(e.type==='vitrine:etapes-action'){
  if(a==='next'&&d.screen==='abonnement'){state.offerOrigin='free';return go('pays/index.html');}
  if(a==='plans'&&d.screen==='expire'){state.mode='expire';state.offerOrigin='expired';return go('renouvellement/index.html');}
  if(a==='plans')return go('etapes/index.html',{ecran:'abonnement'});
  if(a==='continue')return result();
  if(a==='restart')return restart();
  if(a==='back')return result();
 }
 if(e.type==='vitrine:renouvellement-action'){
  if(a==='next'){state.offerOrigin='expired';return go('pays/index.html');}
  if(a==='back')return result();
  if(a==='restart')return restart();
 }
 if(e.type==='vitrine:pays-action'){
  if(a==='select'){state.country=d.country;return go('pass/index.html',{country:state.country})}
  if(a==='back')return state.offerOrigin==='expired'?go('renouvellement/index.html'):go('etapes/index.html',{ecran:'abonnement'});
 }
 if(e.type==='vitrine:pass-action'){
  if(a==='choose'){state.pass=d.pass;state.mode=d.pass;return go('etapes/index.html',{ecran:d.pass==='pro'?'actif-pro':'actif-express'})}
  if(a==='decline')return go('suite/index.html',{ecran:'echec',cause:'annule'});
  if(a==='back')return go('pays/index.html');
  if(a==='restart')return restart();
 }
 if(e.type==='vitrine:suite-action'&&d.screen==='echec'){
  if(a==='retry')return go('pass/index.html');if(a==='restart'||a==='back')return result();
 }
}
['vitrine:renouvellement-action','vitrine:etapes-action','vitrine:pays-action','vitrine:pass-action','vitrine:suite-action'].forEach(n=>document.addEventListener(n,handle,true));
document.addEventListener('click',e=>{
 const failure=e.target.closest('#demo-failure');if(failure){e.preventDefault();e.stopImmediatePropagation();return go('suite/index.html',{ecran:'echec',cause:'echec'})}
 const reset=e.target.closest('#demo-reset');if(reset){e.preventDefault();state.mode='credits';state.credits=0;return result()}
 const end=e.target.closest('#demo-expire');if(end){e.preventDefault();state.mode='expire';state.offerOrigin='expired';return go('renouvellement/index.html')}
 const choice=e.target.closest('#result-screen [data-action]');if(choice){
  e.preventDefault();e.stopImmediatePropagation();const a=choice.dataset.action;
  if(a==='restart')return restart();
  if(a==='share'||a==='save'){
   if(state.mode==='expire'){state.offerOrigin='expired';return go('renouvellement/index.html');}
   if(state.mode==='credits'&&state.credits===0){state.offerOrigin='free';return go('etapes/index.html',{ecran:'abonnement'});}
   document.querySelector('.demo-message').textContent=en?'Demonstration only: no video is saved or shared.':'Démonstration : aucune vidéo n’est enregistrée ni partagée.';
  }
 }
},true);
document.addEventListener('DOMContentLoaded',()=>{
 const badge=document.createElement('div');badge.setAttribute('role','note');badge.style.cssText='background:#071558;color:white;padding:8px 10px;text-align:center;font:700 12px/1.35 system-ui;position:relative;z-index:5';badge.textContent=en?'INTERACTIVE DEMONSTRATION · fictional states · no real payment, activation or export':'DÉMONSTRATION INTERACTIVE · états fictifs · aucun paiement, abonnement ou export réel';document.body.prepend(badge);
 const dialog=document.querySelector('#payment-simulation');if(dialog){
  const fail=document.createElement('button');fail.id='demo-failure';fail.type='button';fail.className='simulation-cancel';fail.textContent=en?'Simulate payment failure':'Simuler un paiement échoué';document.querySelector('#simulation-confirm').after(fail);
  new MutationObserver(()=>{if(!dialog.open)return;document.querySelector('#simulation-confirm').textContent=en?'Simulate successful payment':'Simuler un paiement accepté';document.querySelector('#simulation-cancel').textContent=en?'Do not pay':'Ne pas payer';}).observe(dialog,{attributes:true,attributeFilter:['open']});
 }
 if(document.querySelector('#result-screen')){
  const tools=document.createElement('div');tools.style.cssText='display:flex;flex-wrap:wrap;gap:6px;justify-content:center;padding:8px;background:#F2F6FC;font:600 12px system-ui';
  const button=document.createElement('button');button.type='button';button.style.cssText='padding:9px;border:1px solid #BDCCE3;border-radius:9px;color:#071558;background:white;font:inherit';
  if(state.mode==='credits'&&state.credits===0){button.id='demo-expire';button.textContent=en?'Show ended subscription':'Voir fin d’abonnement'}else if(['express','pro'].includes(state.mode)){button.id='demo-expire';button.textContent=en?'Simulate end of subscription':'Simuler la fin de l’abonnement'}else{button.id='demo-reset';button.textContent=en?'Simulate zero credits':'Simuler les crédits épuisés'}tools.append(button);document.querySelector('.demo-banner').after(tools);
 }
 if(q.get('cause')==='echec'){const h=document.querySelector('#content h1');if(h)h.textContent=en?'Simulated payment failure':'Paiement échoué — simulation'}
});
})();
