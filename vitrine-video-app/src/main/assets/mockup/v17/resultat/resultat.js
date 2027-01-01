(()=>{
'use strict';
window.__vvVoirGrandVersion='grand4';document.documentElement.dataset.voirGrandVersion='grand4';console.info('[VitrineVoirGrand] version=grand4 page=resultat');
const vvDiag=(tag)=>{try{const b=document.getElementById('open-full');const cs=b?window.getComputedStyle(b):null;const r=b?b.getBoundingClientRect():null;const cssLink=document.querySelector('link[href*="resultat.css"]');const jsSrc=document.querySelector('script[src*="resultat.js"]');const line='[VitrineVoirGrandDiag] '+tag+' page='+location.pathname+' jsVersion='+(window.__vvVoirGrandVersion||'?')+' cssHref='+(cssLink?cssLink.getAttribute('href'):'?')+' jsSrc='+(jsSrc?jsSrc.getAttribute('src'):'?')+' cssVar='+(cs?cs.getPropertyValue('--vv-grand-version').trim():'?')+' btnExists='+!!b+' btnHidden='+(b?String(b.hidden):'?')+' btnRect='+(r?Math.round(r.width)+'x'+Math.round(r.height)+'@'+Math.round(r.left)+','+Math.round(r.top):'?')+' display='+(cs?cs.display:'?')+' visibility='+(cs?cs.visibility:'?')+' opacity='+(cs?cs.opacity:'?')+' readyState='+video.readyState+' video='+video.videoWidth+'x'+video.videoHeight+' usable='+usable+' full='+full+' videoError='+(video.error?video.error.code+':'+video.error.message:'none');console.info(line);if(window.VitrineAndroid&&typeof window.VitrineAndroid.logAudioDiag==='function')window.VitrineAndroid.logAudioDiag(line);}catch(_){}};
const root=document.querySelector('#result-screen'),video=document.querySelector('#video'),balance=document.querySelector('#balance-value');
const $=id=>document.getElementById(id), share=root.querySelector('[data-action="share"]'),save=root.querySelector('[data-action="save"]');
let full=false,lang='fr',credits=null,mode='credits',revision=0,mediaError=false,current={requestId:null,creationId:null,renderStatus:'pending',videoId:null,videoUri:null,posterUri:null,duration:null,aspectRatio:null,progress:null,errorMessage:null},usable=false,actionStates={share:'available',save:'available'};
function allowed(uri){try{return typeof uri==='string'&&['https:','http:','blob:','content:'].includes(new URL(uri,location.href).protocol)}catch{return false}}
function safeId(x){return typeof x==='string'&&x.trim().length>0&&x.length<=256}
function syncPlayButton(){const button=$('video-play');if(!button)return;button.hidden=!usable||(!video.paused&&!video.ended);button.setAttribute('aria-label',lang==='en'?'Play video':'Lire la vidéo');}
function renderUI(){
 const en=lang==='en',state=current.renderStatus;document.documentElement.lang=lang;
 $('title').textContent=usable?(en?'Your ad is ready!':'Ta publicité est prête\u00a0!'):(state==='ready'?(en?'Opening your video':'Ouverture de ta vidéo'):(en?'Video preview unavailable':'Prévisualisation indisponible'));
 document.querySelector('.check').hidden=!usable;
 $('intro').innerHTML=usable?(en?"Watch the result. If you don't like it, you can start over for <strong>free.</strong>":'Regarde le résultat. Si ça ne te plaît pas, tu peux recommencer <strong>gratuitement.</strong>') : ''; $('intro').hidden=!usable;
 $('render-placeholder').hidden=usable;$('open-full').hidden=!(usable||video.readyState>=2)||full;if(!usable)setFull(false);video.hidden=!usable;
 let msg=mediaError?(en?'This video could not be opened. Check your creation.':'Cette vidéo ne peut pas être ouverte. Vérifie ta création.') : state==='error'?(en?'The video is unavailable. Check your creation.':'La vidéo est indisponible. Vérifie ta création.'):(en?'No video preview is available. Check your creation.':'Aucune vidéo à prévisualiser. Vérifie ta création.');
 if(state==='ready'&&!usable)msg=en?'Loading the video…':'Chargement de la vidéo…';$('render-message').textContent=msg;
 const p=$('render-progress');let n=current.progress;p.hidden=!(state==='rendering'&&Number.isFinite(n)&&n>=0&&n<100);if(!p.hidden){p.value=n;p.setAttribute('aria-label',en?'Render progress':'Progression du montage')}
 for(const [key,button] of [['share',share],['save',save]])button.disabled=!usable||actionStates[key]==='pending';root.querySelector('[data-action=restart]').disabled=!usable;
syncPlayButton();
}
// Plein écran dans la page : la même vidéo continue, sans rechargement. L'hôte Android masque ses barres.
function setFull(open){
 if(open===full||(open&&!usable&&video.readyState<2))return false;full=open;
 root.classList.toggle('is-full',open);document.documentElement.classList.toggle('video-full',open);
 for(const e of root.querySelectorAll('.content > :not(.video-frame)'))e.inert=open;
 $('close-full').hidden=!open;$('open-full').hidden=!(usable||video.readyState>=2)||full;
 if(open){const p=video.play();if(p&&p.catch)p.catch(()=>{});$('close-full').focus()}else $('open-full').focus();
 vvDiag(open?'FULL_OPEN':'FULL_CLOSE');root.dispatchEvent(new CustomEvent('vitrine:result-fullscreen',{bubbles:true,detail:{open}}));return true;
}
$('open-full').addEventListener('click',()=>setFull(true));$('close-full').addEventListener('click',()=>setFull(false));
document.addEventListener('keydown',e=>{if(e.key==='Escape')setFull(false)});
// « Recommencer » : rien n'est supprimé avant la confirmation. Rester, Échap ou Retour ferment seulement la fenêtre.
const playButton=$('video-play');
if(playButton)playButton.addEventListener('click',()=>{if(!usable)return;const p=video.play();if(p&&p.catch)p.catch(()=>{});});
for(const event of ['play','pause','ended','loadeddata','error'])video.addEventListener(event,syncPlayButton);
let confirmed=false;
$('restart-stay').addEventListener('click',()=>$('restart-dialog').close());
$('restart-confirm').addEventListener('click',()=>{$('restart-dialog').close();confirmed=true;root.querySelector('[data-action=restart]').click();confirmed=false});
function updateReferenceLabels(){const en=lang==='en',note=$('credit-note');if(note)note.textContent=mode==='credits'?(en?'1 credit per video':'1 seul crédit par vidéo'):mode==='express'?(en?'1 credit per video':'1 crédit par vidéo'):mode==='pro'?(en?'Unlimited videos':'Vidéos illimitées'):(en?'Get a subscription':'Prenez un abonnement');const play=$('video-play');if(play)play.setAttribute('aria-label',en?'Play video':'Lire la vidéo');}
function labels(){const en=lang==='en';$('restart-title').textContent=en?'Are you sure you want to start over?':'Es-tu sûr de vouloir recommencer ?';$('restart-text').textContent=en?'Your video and your scenes will be deleted.':'Ta vidéo et tes scènes seront supprimées.';$('restart-stay').textContent=en?'Stay':'Rester';$('restart-confirm').textContent=en?'Start over':'Recommencer';$('open-full-label').textContent=en?'VIEW FULL SCREEN':'VOIR GRAND';$('close-full-label').textContent=en?'BACK':'RETOUR';video.setAttribute('aria-label',en?'Video preview':'Aperçu de ta vidéo');$('unlimited-label').innerHTML=en?'Unlimited<br>preview':'Aperçu<br>illimité';$('balance-title').textContent=en?'Credits left':'Crédits restants';$('share').textContent=en?'Share on WhatsApp':'Partager sur WhatsApp';$('save').textContent=en?'Save on your phone':'Enregistrer sur le téléphone';$('restart').textContent=en?'Create a new advertisement':'Recommencer une nouvelle publicité';$('free').textContent=en?'for free':'gratuitement';balance.textContent=credits===null?'—':`${credits} ${en?(credits===1?'credit':'credits'):(credits===1?'crédit':'crédits')}`;if(mode==='credits'&&credits===3)$('balance-title').textContent=en?'As a gift:':'En cadeau :';if(mode==='express'){$('balance-title').textContent='Pass Express';balance.textContent=en?'24 hours':'24 heures'}else if(mode==='pro'){$('balance-title').textContent='Pass PRO';balance.textContent=en?'Unlimited':'Illimité'}else if(mode==='expire'){$('balance-title').textContent=en?'End of':'Fin';balance.textContent=en?'subscription':'d’abonnement'} const hint=mode==='expire'||(mode==='credits'&&credits===0)?(en?'Get a subscription':'Prenez un abonnement'):mode==='credits'&&credits!==null?(en?'uses 1 credit':'utilise 1 crédit'):mode==='pro'?(en?'unlimited':'sans limite'):mode==='express'?(en?'1 credit per video':'1 crédit par vidéo'):'';$('share-hint').textContent=hint;$('save-hint').textContent=hint;root.dataset.mode=mode;updateReferenceLabels();renderUI()}
function safeCreationId(x){return typeof x==='string'&&/^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$/.test(x)}
function setRenderResult(input){
 if(!input||typeof input!=='object'||!['pending','rendering','ready','error'].includes(input.renderStatus))throw Error('État de rendu invalide');
 if(input.requestId!=null&&!safeId(input.requestId))throw Error('Identifiant de demande invalide');
 if(input.renderStatus==='ready'&&(!safeId(input.videoId)||!allowed(input.videoUri)))throw Error('Un identifiant et une URI vidéo sont requis');
 if(input.posterUri!=null&&!allowed(input.posterUri))throw Error('URI poster invalide');
 if(input.progress!=null&&(!Number.isFinite(input.progress)||input.progress<0||input.progress>100))throw Error('Progression invalide');
 if(input.duration!=null&&(!Number.isFinite(input.duration)||input.duration<0))throw Error('Durée invalide');
 if(input.requestId!=null&&input.requestId===current.requestId&&current.progress!=null&&input.progress!=null&&input.progress<current.progress)throw Error('Progression du montage décroissante');
 if(input.requestId!=null&&input.requestId===current.requestId&&['ready','error'].includes(current.renderStatus)&&input.renderStatus!==current.renderStatus)throw Error('Transition de rendu terminale invalide');
 // Une notification ready répétée pour la même vidéo ne doit pas relancer le lecteur
 // ni effacer une demande de partage/enregistrement encore en attente.
 if(input.renderStatus==='ready'&&current.renderStatus==='ready'&&input.videoId===current.videoId&&input.videoUri===current.videoUri){
  current.duration=input.duration??current.duration;current.progress=input.progress??current.progress;
  if(input.posterUri!==undefined){current.posterUri=input.posterUri||null;if(current.posterUri)video.poster=current.posterUri;else video.removeAttribute('poster')}
  if(!video.videoWidth||!video.videoHeight)current.aspectRatio=input.aspectRatio||current.aspectRatio;
  renderUI();return true;
 }
 if(input.renderStatus==='error'&&current.renderStatus==='error'&&input.requestId===current.requestId){renderUI();return true}
 const id=++revision;usable=false;mediaError=false;actionStates={share:'available',save:'available'};$('action-status').textContent='';
 current={requestId:input.requestId||null,creationId:input.creationId||current.creationId||null,renderStatus:input.renderStatus,videoId:input.videoId||null,videoUri:input.videoUri||null,posterUri:input.posterUri||null,duration:input.duration??null,aspectRatio:input.aspectRatio||null,progress:input.progress??null,errorMessage:typeof input.errorMessage==='string'?input.errorMessage.slice(0,300):null};
 video.pause();video.removeAttribute('src');video.removeAttribute('poster');video.load();
 if(current.renderStatus==='ready'){
  if(current.posterUri)video.poster=current.posterUri;
  let firstFrame=false;const onFirstFrame=()=>{if(id!==revision||firstFrame)return;firstFrame=true;usable=true;const w=video.videoWidth,h=video.videoHeight;console.log('[VitrineVoirGrand] FINAL_FIRST_FRAME readyState='+video.readyState+' '+w+'x'+h);if(w&&h){current.aspectRatio=`${w}:${h}`}renderUI();vvDiag('FIRST_FRAME')};video.addEventListener('loadeddata',onFirstFrame,{once:true});video.addEventListener('canplay',onFirstFrame,{once:true});
  video.addEventListener('error',()=>{if(id!==revision||firstFrame)return;usable=false;mediaError=true;current.renderStatus='error';current.errorMessage=null;renderUI();vvDiag('ERROR')},{once:true});
  video.src=current.videoUri;video.load();vvDiag('SETRESULT');
 }
 renderUI();return true;
}
function setActionState(input){if(!input||!['share','save'].includes(input.action)||input.videoId!==current.videoId||(input.creationId&&input.creationId!==current.creationId)||!['available','pending','success','error'].includes(input.status))throw Error('État d’action invalide');actionStates[input.action]=input.status;const en=lang==='en';let messages={share:{pending:en?'Opening sharing…':'Ouverture du partage…',success:en?'':'',error:en?'Sharing failed.':'Échec du partage.'},save:{pending:en?'Saving…':'Enregistrement en cours…',success:en?'Saved to your phone.':'Vidéo enregistrée dans ton téléphone.',error:en?'Save failed.':'Échec de l’enregistrement.'}};$('action-status').textContent=messages[input.action][input.status]||'';renderUI()}
function setState(state){if(!state||typeof state!=='object')throw Error('État invalide');if(state.language&&!['fr','en'].includes(state.language))throw Error('Langue non prise en charge');lang=state.language||lang;if(state.mode){if(!['credits','express','pro','expire'].includes(state.mode))throw Error('État non pris en charge');mode=state.mode}if(Object.hasOwn(state,'creationId')){if(state.creationId===null||safeCreationId(state.creationId)){current.creationId=state.creationId}else throw Error('Identifiant de création invalide')}if(Object.hasOwn(state,'credits')){if(state.credits===null||(Number.isInteger(state.credits)&&state.credits>=0))credits=state.credits;else throw Error('Solde invalide')}labels();if(Object.hasOwn(state,'renderStatus'))setRenderResult({...state,videoUri:state.videoUri||state.videoUrl});else if(Object.hasOwn(state,'videoUrl')){if(state.videoUrl)setRenderResult({...state,renderStatus:'ready',videoUri:state.videoUrl});else setRenderResult({renderStatus:'pending'})}}
root.addEventListener('click',e=>{let b=e.target.closest('[data-action]');if(!b||b.disabled)return;const action=b.dataset.action;if((action==='share'||action==='save')&&!usable)return;if(action==='restart'&&!confirmed){video.pause();$('restart-dialog').showModal();return}confirmed=false;if(action==='share'||action==='save')setActionState({action,status:'pending',videoId:current.videoId});root.dispatchEvent(new CustomEvent('vitrine:result-action',{bubbles:true,cancelable:true,detail:{action,creationId:current.creationId,videoId:usable?current.videoId:null}}))});
window.addEventListener('pagehide',()=>{setFull(false);video.pause()});window.vitrineResultat={setState,setRenderResult,setActionState,closeFullscreen:()=>setFull(false),getState:()=>({...current,usable})};
let q=new URLSearchParams(location.search),s={language:q.get('lang')||'fr',mode:q.get('mode')||'credits'};if(q.has('credits')&&/^[0-9]+$/.test(q.get('credits')))s.credits=Number(q.get('credits'));setState(s);vvDiag('INIT');
})();
