(()=>{
'use strict';
window.__vvVoirGrandVersion='grand3';document.documentElement.dataset.voirGrandVersion='grand3';console.info('[VitrineVoirGrand] version=grand3 page=previsualisation');
const vvDiag=(tag)=>{try{const b=document.getElementById('open-full');const cs=b?window.getComputedStyle(b):null;const r=b?b.getBoundingClientRect():null;const cssLink=document.querySelector('link[href*="vue.css"]');const jsSrc=document.querySelector('script[src*="vue.js"]');const line='[VitrineVoirGrandDiag] '+tag+' page='+location.pathname+' jsVersion='+(window.__vvVoirGrandVersion||'?')+' cssHref='+(cssLink?cssLink.getAttribute('href'):'?')+' jsSrc='+(jsSrc?jsSrc.getAttribute('src'):'?')+' cssVar='+(cs?cs.getPropertyValue('--vv-grand-version').trim():'?')+' btnExists='+!!b+' btnHidden='+(b?String(b.hidden):'?')+' btnRect='+(r?Math.round(r.width)+'x'+Math.round(r.height)+'@'+Math.round(r.left)+','+Math.round(r.top):'?')+' display='+(cs?cs.display:'?')+' visibility='+(cs?cs.visibility:'?')+' opacity='+(cs?cs.opacity:'?')+' readyState='+video.readyState+' video='+video.videoWidth+'x'+video.videoHeight+' ready='+ready+' full='+full+' videoError='+(video.error?video.error.code+':'+video.error.message:'none');console.info(line);if(window.VitrineAndroid&&typeof window.VitrineAndroid.logAudioDiag==='function')window.VitrineAndroid.logAudioDiag(line);}catch(_){}};
const $=id=>document.getElementById(id),q=new URLSearchParams(location.search),data=window.vitrineSceneData;
const demo=q.get('demo')==='1';
const format=q.get('format')||'t1',spec=q.get('specialite')||'coiffeur',lang=q.get('lang')==='en'?'en':'fr',fr=lang==='fr',scene=Number(q.get('scene')||1),example=q.get('exemple')==='1';
document.documentElement.lang=lang;
const key=format+(format.startsWith('b')?'|'+spec:''),entry=data.scenes[format]?.[lang]?.[scene-1],source=data.videos[key]?.[scene-1];
if(!entry||!source||!Number.isInteger(scene)||scene<1||scene>4){location.replace('../parcours/index.html?ecran=secteurs&lang='+lang);return}
const video=$('video'),play=$('play'),pause=$('pause'),sound=$('sound'),seek=$('seek'),recap=$('recap-audio'),recapBtn=$('recap-button'),next=$('flow-next');
let ready=false,generation=0,mediaId=null,exampleActive=false,capturePending=false,full=false,kept=[0,0],loadTimer=null;

$('scene-number').textContent=(fr?'Scène ':'Scene ')+scene;$('state').textContent=fr?'VÉRIFICATION':'REVIEW';
$('review-title').textContent=example?(fr?'Vidéo d’exemple':'Example video'):(fr?'Regarde ta vidéo':'Watch your video');
$('review-hint').hidden=example;$('review-hint').textContent=example?'':(fr?'Ta vidéo est prête ? Regarde-la, puis choisis de refaire la scène ou de continuer.':'Is your video ready? Watch it, then choose to retake or continue.');
$('redo-label').textContent=fr?'REFAIRE LA SCÈNE':'RETAKE THE SCENE';$('next-label').textContent=fr?'VALIDER ET CONTINUER':'CONFIRM AND CONTINUE';
$('sound-label').textContent=fr?'Revoir avec le son':'Watch with sound';seek.setAttribute('aria-label',fr?'Position de lecture':'Playback position');$('open-full-label').textContent=fr?'Voir grand':'View full screen';$('close-full-label').textContent=fr?'RETOUR':'BACK';
$('recap-label').textContent=fr?'ÉCOUTE L’AUDIO':'LISTEN TO THE AUDIO';
// Le guide audio n'existe que sur la prévisualisation de la scène 1.
const hasGuide=scene===1;recapBtn.hidden=!hasGuide;
if(hasGuide)recap.src=fr?'audio/vo-recap-scene1.mp3':'audio/en/vo-recap-scene1.mp3';recapBtn.disabled=!hasGuide;recapBtn.setAttribute('aria-label',fr?'Écoute l’audio':'Listen to the audio');
const rawInstruction=entry.instruction,reviewInstruction=lang==='en'&&format.startsWith('b')?'':(rawInstruction&&!rawInstruction.includes('{')?rawInstruction:entry.title||'');
$('review-instruction').textContent=reviewInstruction;$('review-instruction').hidden=!reviewInstruction;$('recap').hidden=!hasGuide&&(demo||!reviewInstruction);
const time=n=>{n=Number.isFinite(n)?Math.max(0,Math.floor(n)):0;return String(Math.floor(n/60)).padStart(2,'0')+':'+String(n%60).padStart(2,'0')};
function showStatus(text){$('review-media-status').textContent=text}
function syncSummary(){const seconds=ready&&Number.isFinite(video.duration)?Math.round(video.duration):entry.dur;$('summary').textContent=(fr?'Scène ':'Scene ')+scene+' : '+entry.title+(exampleActive?(fr?' · Exemple : ':' · Example: '):(fr?' · Durée : ':' · Duration: '))+seconds+(fr?' s':' sec')}
function syncVideo(){syncSummary();const playing=ready&&!video.paused&&!video.ended;$('play-icon').setAttribute('d',playing?'M6 4h4v16H6zM14 4h4v16h-4z':'M8 5v14l11-7z');play.setAttribute('aria-label',playing?'Pause':(fr?'Lecture':'Play'));$('pause-label').textContent=playing?'Pause':(fr?'Lecture':'Play');$('pause-icon').setAttribute('d',playing?'M6 4h4v16H6zM14 4h4v16h-4z':'M8 5v14l11-7z');$('elapsed').textContent=time(video.currentTime);$('duration').textContent=time(video.duration);seek.value=Number.isFinite(video.duration)&&video.duration?Math.round(1000*video.currentTime/video.duration):0;sound.classList.toggle('is-active',ready&&!video.muted);sound.setAttribute('aria-pressed',String(ready&&!video.muted));for(const x of [play,pause,sound,seek])x.disabled=!ready;$('open-full').hidden=!(ready||video.readyState>=2)||full;if(!ready&&video.readyState<2)setFull(false);next.disabled=!ready||capturePending;$('flow-redo').disabled=capturePending}
function allowedUri(uri){try{return typeof uri==='string'&&['http:','https:','blob:','content:'].includes(new URL(uri,location.href).protocol)}catch{return false}}
function setCapture(c){
 if(!c||c.scene!==scene||!allowedUri(c.videoUri)||typeof c.videoId!=='string'||!c.videoId.trim())throw Error('Prise invalide ou scène différente');
 const id=++generation;ready=false;mediaId=c.videoId;exampleActive=!!c.example;video.pause();video.removeAttribute('src');video.load();video.muted=exampleActive;
 video.poster=c.posterUri&&allowedUri(c.posterUri)?c.posterUri:'';showStatus(fr?'Chargement de la vidéo…':'Loading video…');syncVideo();
 // §10 — notification native de disponibilité / erreur, corrélée à la scène et au videoId.
 const notifyNative=(kind)=>{try{if(!window.VitrineAndroid)return;if(kind==='ready'&&typeof window.VitrineAndroid.onReviewVideoReady==='function')window.VitrineAndroid.onReviewVideoReady(scene,c.videoId);else if(kind==='error'&&typeof window.VitrineAndroid.onReviewVideoError==='function')window.VitrineAndroid.onReviewVideoError(scene,c.videoId);}catch(_){}};
 const clearLoadTimer=()=>{if(loadTimer){window.clearTimeout(loadTimer);loadTimer=null;}};
 let frameSettled=false;const loaded=()=>{if(id!==generation||frameSettled)return;frameSettled=true;clearLoadTimer();ready=true;console.log('[VitrineVoirGrand] FIRST_FRAME scene='+scene+' readyState='+video.readyState+' '+video.videoWidth+'x'+video.videoHeight);showStatus('');syncVideo();vvDiag('FIRST_FRAME');console.log('[VitrineTransfer] VIDEO_FIRST_FRAME_READY scene='+scene+' videoId='+c.videoId);if(!exampleActive)notifyNative('ready')};
 const failed=()=>{if(id!==generation)return;if(frameSettled){console.log('[VitrineVoirGrand] LATE_ERROR_IGNORED scene='+scene+' readyState='+video.readyState);return}clearLoadTimer();if(c.example&&c.videoUri.endsWith('.mp4')){setCapture({...c,videoUri:c.videoUri.replace(/\.mp4$/,'.webm')});return}ready=false;showStatus(fr?'Vidéo indisponible ou illisible. Refaire la scène ou réessayer avec l’application.':'Video unavailable or unreadable. Retake the scene or retry in the app.');syncVideo();console.log('[VitrineTransfer] VIDEO_LOAD_ERROR scene='+scene+' videoId='+c.videoId);vvDiag('ERROR');if(!exampleActive)notifyNative('error')};
 video.addEventListener('loadeddata',loaded,{once:true});video.addEventListener('canplay',loaded,{once:true});video.addEventListener('loadedmetadata',()=>{if(id===generation)console.log('[VitrineTransfer] VIDEO_METADATA_LOADED scene='+scene+' videoId='+c.videoId)},{once:true});video.addEventListener('error',failed,{once:true});
 video.src=c.videoUri;video.load();vvDiag('SETCAPTURE');window.setTimeout(()=>{if(id===generation)vvDiag('SETTLED')},1500);
 // §10 — timeout de récupération borné : « Chargement de la vidéo… » ne reste
 // jamais indéfini sans issue. Déclenche l'erreur récupérable et signale le natif.
 if(loadTimer)window.clearTimeout(loadTimer);
 loadTimer=window.setTimeout(()=>{if(id===generation)failed()},15000);
 // §10/§1 — RETOUR D'ACCEPTATION : la transmission du record est acceptée dès
 // que le lecteur est configuré (src/load déclenchés, timeout armés). Cette
 // acceptation est distincte de :
 //  - chargement des métadonnées (événement loadedmetadata),
 //  - décodage de la première image (événement loadeddata),
 //  - notification native onReviewVideoReady (callback, après loadeddata).
 // Un retour explicitement true permet au pont de marquer videoId livré
 // seulement après cette confirmation.
 return true;
}
['play','pause','ended','timeupdate','durationchange','loadedmetadata','volumechange'].forEach(e=>video.addEventListener(e,syncVideo));
const toggle=async()=>{if(!ready)return;if(video.paused||video.ended){recap.pause();try{await video.play()}catch(e){showStatus(fr?'Lecture vidéo impossible.':'Video could not be played.')}}else video.pause()};
play.onclick=toggle;pause.onclick=toggle;sound.onclick=async()=>{if(!ready)return;recap.pause();video.muted=false;try{await video.play()}catch(e){showStatus(fr?'Lecture vidéo impossible.':'Video could not be played.')}syncVideo()};seek.oninput=()=>{if(ready&&Number.isFinite(video.duration))video.currentTime=Number(seek.value)/1000*video.duration};
// Plein écran dans la page, comme la prévisualisation finale : la même vidéo continue, rien d'autre ne bouge.
function setFull(open){
 if(open===full||(open&&!ready&&video.readyState<2))return false;full=open;const page=document.querySelector('.review'),scroll=document.querySelector('.review-scroll');
 if(open)kept=[scroll.scrollTop,window.scrollY];
 page.classList.toggle('is-full',open);document.documentElement.classList.toggle('video-full',open);
 for(const e of document.querySelectorAll('.footer,.review-scroll > :not(.player)'))e.inert=open;
 $('close-full').hidden=!open;$('open-full').hidden=open||!(ready||video.readyState>=2);
 if(open){recap.pause();video.play().catch(()=>{});$('close-full').focus({preventScroll:true})}else{scroll.scrollTop=kept[0];window.scrollTo(0,kept[1]);$('open-full').focus({preventScroll:true})}
 vvDiag(open?'FULL_OPEN':'FULL_CLOSE');document.dispatchEvent(new CustomEvent('vitrine:review-fullscreen',{detail:{open}}));return true;
}
$('open-full').onclick=()=>setFull(true);$('close-full').onclick=()=>setFull(false);document.addEventListener('keydown',e=>{if(e.key==='Escape')setFull(false)});

function syncRecap(){const playing=!recap.paused&&!recap.ended;recapBtn.classList.toggle('is-playing',playing);recapBtn.setAttribute('aria-pressed',String(playing));$('recap-label').textContent=playing?'PAUSE':(fr?'ÉCOUTE L’AUDIO':'LISTEN TO THE AUDIO');const icon=$('recap-icon');icon.setAttribute('d',playing?'M6 4h4v16H6zM14 4h4v16h-4z':'M3 9v6h4l5 4V5L7 9zM16 9a5 5 0 0 1 0 6m2-9a9 9 0 0 1 0 12');icon.setAttribute('fill',playing?'currentColor':'none');icon.setAttribute('stroke',playing?'none':'currentColor')}
recapBtn.onclick=async()=>{if(recap.paused||recap.ended){video.pause();if(recap.ended){recap.currentTime=0;recapEndedNormally=false}try{await recap.play()}catch(e){$('recap-error').textContent=fr?'Impossible de lire l’audio.':'The audio could not be played.';$('recap-error').hidden=false}}else recap.pause()};
// §8 CYCLE DE VIE : `ended` = fin normale. Après une fin normal, un événement
// `error` ultérieur ne doit pas afficher le message d'erreur.
let recapEndedNormally=false;
['play','pause','ended'].forEach(e=>recap.addEventListener(e,()=>{if(e==='ended'){recapEndedNormally=true;$('recap-error').hidden=true}syncRecap()}));
recap.addEventListener('error',()=>{if(recapEndedNormally){$('recap-error').hidden=true;return}$('recap-error').textContent=fr?'Impossible de charger l’audio.':'The audio could not be loaded.';$('recap-error').hidden=false});
let actionSent=false;function action(name){if(demo){showStatus(fr?'Aperçu de référence : aucune action de capture ou montage n’est exécutée.':'Reference preview: no capture or editing action is performed.');return}if(actionSent||((name==='next-scene'||name==='editing')&&!ready))return;actionSent=true;recap.pause();video.pause();window.dispatchEvent(new CustomEvent('vitrine:review-action',{detail:{action:name,format,specialty:format.startsWith('b')?spec:null,language:lang,scene,videoId:mediaId,example:exampleActive}}));setTimeout(()=>{actionSent=false},600)}
$('quit-label').textContent=$('quit-leave').textContent=fr?'Quitter':'Leave';$('quit-title').textContent=fr?'Quitter ce modèle ?':'Leave this template?';$('quit-text').textContent=fr?'Les scènes déjà filmées seront supprimées.':'The scenes already filmed will be deleted.';$('quit-stay').textContent=fr?'Rester':'Stay';
// §3-B V18.7 — le bouton Quitter a été retiré de l'interface (hidden).
// Son gestionnaire est neutralisé : il ne peut plus suspendre la vidéo ni
// l'audio ni ouvrir la boîte de dialogue — aucun gel du lecteur possible.
$('flow-quit').onclick=()=>{};$('quit-stay').onclick=()=>$('quit-dialog').close();$('quit-leave').onclick=()=>{$('quit-dialog').close();action('quit')};
$('flow-redo').onclick=()=>action('retake');next.onclick=()=>action(scene===4?'editing':'next-scene');window.addEventListener('pagehide',()=>{video.pause();recap.pause()});window.vitrineReview={setCapture,closeFullscreen:()=>setFull(false),setCapturePending:(pending)=>{capturePending=!!pending;syncVideo()}};
if(example){const base='../scenes/'+source;setCapture({scene,videoId:'example-'+scene,videoUri:base,posterUri:base.replace(/\.mp4$/,'.jpg'),example:true})}else{showStatus(fr?'En attente d’une vidéo filmée.':'Waiting for a recorded video.');syncVideo()}vvDiag('INIT');syncRecap();
})();
