(()=>{'use strict';
const q=new URLSearchParams(location.search),asked=q.get('ecran')||'langue';let lang=q.get('lang')==='en'?'en':'fr';
const allowed=['langue','accueil','abonnement','actif-express','actif-pro','hors-ligne','expire'];
// Une adresse inconnue ouvre l'accueil, jamais un message d'erreur.
const view=allowed.includes(asked)?asked:'accueil';
const root=document.querySelector('#screen'),content=document.querySelector('#content'),back=document.querySelector('#back');
let audio=null;const t=(fr,en)=>lang==='fr'?fr:en;
function emit(action,extra={}){const accepted=root.dispatchEvent(new CustomEvent('vitrine:etapes-action',{bubbles:true,cancelable:true,detail:{screen:view,action,language:lang,...extra}}));if(accepted&&window.top===window&&view==='abonnement'&&action==='next')location.href='../pays/?lang='+lang}
function button(label,action,secondary=false){return `<button type="button" class="btn${secondary?' ghost':''}" data-action="${action}">${label}</button>`}

/* ---- Icônes ---- */
const I={
  play:'<svg class="listen-icon-play" viewBox="0 0 24 24" aria-hidden="true"><path d="M8 5.5v13l10-6.5z"/></svg>',
  pause:'<svg class="listen-icon-pause" viewBox="0 0 24 24" aria-hidden="true"><rect x="6" y="5" width="4" height="14" rx="1.5"/><rect x="14" y="5" width="4" height="14" rx="1.5"/></svg>',
  bolt:'<svg class="fill" viewBox="0 0 24 24" aria-hidden="true"><path d="M13 2 4 14h6l-1 8 9-12h-6z"/></svg>',
  check:'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 13l5 5L20 7"/></svg>',
  clock:'<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/></svg>',
  wifi:'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3.5 9.5a13.5 13.5 0 0 1 17 0M6.5 13a9 9 0 0 1 11 0M9.5 16.5a4.5 4.5 0 0 1 5 0"/><circle cx="12" cy="19.5" r="1.4" fill="currentColor" stroke="none"/></svg>',
  data:'<svg class="fill" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 17h3v4H4zM10.5 11h3v10h-3zM17 5h3v16h-3z"/></svg>',
  wave:'<svg class="listen-wave" viewBox="0 0 32 24" aria-hidden="true"><path d="M3 10v4M8 7v10M13 3v18M18 6v12M23 9v6M28 11v2"/></svg>',
  arrow:'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 12h15M13 5.5 19.5 12 13 18.5"/></svg>'
};
function chip(kind,icon,label){return `<span class="chip ${kind}">${icon}<span>${label}</span></span>`}

/* ---- Carte audio commune ----
   Lecteur personnalisé harmonisé avec les présentations sectorielles
   (presentation.js) : l'élément <audio> reste technique et invisible, jamais
   de commandes natives Android. Le bouton orange lit/met en pause/reprend,
   la barre sous le bouton permet d'avancer et de revenir. Les événements
   média réels (play/pause/ended) sont la seule source de vérité de l'UI. */
function audioCard(name,label){
  return `<div class="audio-card"><button type="button" class="listen" id="listen" aria-label="${label}" aria-pressed="false">
  <span class="listen-disc" aria-hidden="true">${I.play}${I.pause}</span>
  <span class="listen-label">${t('Écouter l’audio','Listen to the audio')}</span>
  ${I.wave}<span class="listen-eq" aria-hidden="true"><i></i><i></i><i></i><i></i></span></button>
  <audio id="audio" preload="metadata" hidden></audio>
  <div class="listen-playbar" id="listen-playbar" hidden>
    <div class="listen-playbar-track" id="listen-playbar-track"><span id="listen-playbar-fill"></span></div>
    <span class="listen-playbar-time" id="listen-playbar-time">0:00 / 0:00</span>
  </div>
  <p id="audio-error" class="audio-error" role="status" hidden></p></div>`
}
function setupAudio(name){
audio=document.querySelector('#audio');
const listen=document.querySelector('#listen'),error=document.querySelector('#audio-error');
const playbar=document.querySelector('#listen-playbar'),playTrack=document.querySelector('#listen-playbar-track');
const playFill=document.querySelector('#listen-playbar-fill'),playTime=document.querySelector('#listen-playbar-time');
const listenLabel=listen.querySelector('.listen-label');
audio.src='assets/'+name+(lang==='en'?'-en':'')+'.mp3';
// Diagnostic technique : chaque événement média est journalisé avec l'état
// réel du lecteur (fichier, position, durée, readyState, réseau, erreur,
// visibilité) — console + logcat natif, aucune donnée commerciale.
function vvLog(msg){try{console.warn('[VV_AUDIO] '+msg);}catch(_){}try{if(window.VitrineAndroid&&typeof window.VitrineAndroid.logAudioDiag==='function')window.VitrineAndroid.logAudioDiag(msg);}catch(_){}}
let vvWake=null,vvWantAwake=false;
// Maintien de l'écran allumé pendant la lecture uniquement : une extinction
// automatique coupe la lecture (onPause natif -> webView.onPause). Pont natif
// si présent, sinon Screen Wake Lock du navigateur (best effort).
function setScreenAwake(on){
  vvWantAwake=!!on;
  try{if(window.VitrineAndroid&&typeof window.VitrineAndroid.setKeepScreenOn==='function'){window.VitrineAndroid.setKeepScreenOn(vvWantAwake);return;}}catch(_){}
  try{
    if(vvWantAwake&&navigator.wakeLock){navigator.wakeLock.request('screen').then(l=>{if(vvWantAwake){vvWake=l;}else{l.release().catch(()=>{});}}).catch(()=>{});}
    else if(vvWake){const l=vvWake;vvWake=null;l.release().catch(()=>{});}
  }catch(_){}
}
function diag(event){
  const f=(audio.src||'').split('/').pop().split('?')[0];
  vvLog(event+' file='+f+' t='+(audio.currentTime||0).toFixed(2)+'/'+(Number.isFinite(audio.duration)?audio.duration.toFixed(2):'?')+' ready='+audio.readyState+' net='+audio.networkState+' paused='+audio.paused+' ended='+audio.ended+' err='+(audio.error?audio.error.code+':'+audio.error.message:'none')+' vis='+document.visibilityState);
}
['loadedmetadata','play','pause','ended','error','stalled','waiting','abort','emptied'].forEach(ev=>audio.addEventListener(ev,()=>diag(ev)));
document.addEventListener('visibilitychange',()=>diag('visibilitychange'));
function fmtTime(s){if(!Number.isFinite(s)||s<0)s=0;return Math.floor(s/60)+':'+String(Math.floor(s%60)).padStart(2,'0');}
function syncPlayTime(){const d=audio.duration||0,c=audio.currentTime||0;playFill.style.width=(d>0?Math.min(100,c/d*100):0)+'%';playTime.textContent=fmtTime(c)+' / '+fmtTime(d);playTrack.setAttribute('aria-valuenow',Math.round(d>0?c/d*100:0));playTrack.setAttribute('aria-valuetext',fmtTime(c)+' / '+fmtTime(d));}
function listenText(mode){
  if(lang==='en')return mode==='playing'?'Listening…':mode==='paused'?'Resume listening':'Listen to the audio';
  return mode==='playing'?'En écoute…':mode==='paused'?'Continuer l’écoute':'Écouter l’audio';
}
function resetPlayer(){
  playbar.hidden=true;audio.pause();audio.currentTime=0;
  listen.classList.remove('is-playing');listen.classList.remove('is-paused');
  listen.setAttribute('aria-pressed','false');listenLabel.textContent=listenText('idle');
  setScreenAwake(false);error.hidden=true;syncPlayTime();
}
listen.addEventListener('click',async()=>{
  error.hidden=true;
  if(!audio.paused&&!audio.ended){audio.pause();return;}
  try{playbar.hidden=false;await audio.play();}
  catch(e){resetPlayer();error.textContent=t('Impossible de lire cet audio.','Unable to play this audio.');error.hidden=false;}
});
audio.addEventListener('play',()=>{listen.classList.add('is-playing');listen.classList.remove('is-paused');listen.setAttribute('aria-pressed','true');listenLabel.textContent=listenText('playing');playbar.hidden=false;setScreenAwake(true);syncPlayTime();});
audio.addEventListener('pause',()=>{if(playbar.hidden||audio.ended)return;listen.classList.remove('is-playing');listen.classList.add('is-paused');listen.setAttribute('aria-pressed','false');listenLabel.textContent=listenText('paused');setScreenAwake(false);syncPlayTime();});
audio.addEventListener('loadedmetadata',syncPlayTime);
audio.addEventListener('timeupdate',syncPlayTime);
// Barre de progression cliquable : toucher/glisser et clavier (±5 s,
// Début/Fin), comme les présentations sectorielles. Le déplacement change
// currentTime uniquement — il ne détruit jamais la lecture.
function seekFromClientX(clientX){
  const r=playTrack.getBoundingClientRect(),d=audio.duration||0;
  if(!r.width||!(d>0)||!Number.isFinite(d))return;
  const ratio=Math.min(1,Math.max(0,(clientX-r.left)/r.width));
  audio.currentTime=ratio*d;syncPlayTime();
}
playTrack.setAttribute('role','slider');playTrack.setAttribute('aria-valuemin','0');playTrack.setAttribute('aria-valuemax','100');playTrack.tabIndex=0;
playTrack.setAttribute('aria-label',t('Aller à un endroit précis de l’audio','Go to a specific place in the audio'));
playTrack.addEventListener('pointerdown',event=>{
  event.preventDefault();playTrack.classList.add('is-seeking');seekFromClientX(event.clientX);
  const move=e=>seekFromClientX(e.clientX);
  const stop=()=>{playTrack.classList.remove('is-seeking');window.removeEventListener('pointermove',move);window.removeEventListener('pointerup',stop);window.removeEventListener('pointercancel',stop);};
  window.addEventListener('pointermove',move);window.addEventListener('pointerup',stop);window.addEventListener('pointercancel',stop);
});
playTrack.addEventListener('keydown',event=>{
  const d=audio.duration||0;if(!(d>0))return;
  if(event.key==='ArrowRight'){audio.currentTime=Math.min(d,audio.currentTime+5);}
  else if(event.key==='ArrowLeft'){audio.currentTime=Math.max(0,audio.currentTime-5);}
  else if(event.key==='Home'){audio.currentTime=0;}
  else if(event.key==='End'){audio.currentTime=d;}
  else return;
  event.preventDefault();syncPlayTime();
});
audio.addEventListener('ended',resetPlayer);
// Erreur réelle uniquement : un événement `error` sans code d'erreur sur le
// média est un artefact WebView connu (rechargement média, déjà observé §8) —
// il ne doit ni arrêter une lecture en cours ni s'afficher après la fin normale.
audio.addEventListener('error',()=>{
  if(!audio.error)return;
  if(audio.ended){resetPlayer();return;}
  resetPlayer();error.textContent=t('Impossible de lire cet audio.','Unable to play this audio.');error.hidden=false;
});
window.addEventListener('pagehide',()=>setScreenAwake(false));
}

function render(){document.documentElement.lang=lang;root.dataset.view=view;
back.setAttribute('aria-label',t('Retour','Back'));back.hidden=['langue','hors-ligne','actif-express','actif-pro'].includes(view);

if(view==='langue'){
 content.innerHTML=`<div class="language-icon" aria-hidden="true">Aあ</div>
 <h1>${t('Choisis <span class="lang-hl">ta langue</span>','Choose <span class="lang-hl">your language</span>')}</h1>
 <p class="lang-note">${t('Sélectionne la langue de l’application pour continuer.','Select the application language to continue.')}</p>
 <div class="languages">
  <button class="language" type="button" data-lang="fr" aria-pressed="${lang==='fr'}"><span class="flag" aria-hidden="true"><svg viewBox="0 0 30 30"><rect width="30" height="30" fill="white"/><rect width="10" height="30" fill="#1a3192"/><rect x="20" width="10" height="30" fill="#e32938"/></svg></span><span>Français</span><span class="tick">${lang==='fr'?'✓':''}</span></button>
  <button class="language" type="button" data-lang="en" aria-pressed="${lang==='en'}"><span class="flag" aria-hidden="true"><svg viewBox="0 0 30 30"><rect width="30" height="30" fill="#123274"/><path d="M0 0l30 30M30 0L0 30" stroke="white" stroke-width="7"/><path d="M0 0l30 30M30 0L0 30" stroke="#d42736" stroke-width="3"/><path d="M15 0v30M0 15h30" stroke="white" stroke-width="10"/><path d="M15 0v30M0 15h30" stroke="#d42736" stroke-width="5"/></svg></span><span>English</span><span class="tick">${lang==='en'?'✓':''}</span></button>
 </div>
 <div class="actions">${button(t('Continuer →','Continue →'),'next')}</div>`;

}else if(view==='accueil'){
 content.innerHTML=`<div class="welcome-art" aria-hidden="true"><div class="welcome-figure"><img class="welcome-base" src="assets/welcome-man.webp" width="1420" height="1007" alt="" decoding="async"><img class="welcome-blink" src="assets/welcome-blink.webp" width="1420" height="1007" alt=""><img class="welcome-wave" src="assets/welcome-wave.webp" width="1420" height="1007" alt=""></div></div>
 <span class="intro-chip">${I.clock}${t('Environ 1 minute','About 1 minute')}</span>
 <h1>${t('Écoute d’abord','Listen to the')} <span class="grad-text">${t('la présentation','presentation')}</span>${lang==='en'?' first':''}</h1>
 <p>${t('Découvre comment Vitrine Vidéo peut t’aider.','Discover how Vitrine Vidéo can help you.')}</p>
 ${audioCard('vo-accueil-presentation',t('Écouter l’audio de la présentation','Listen to the presentation audio'))}
 <div class="actions">${button(t('Suivant →','Next →'),'next')}</div>`;
 setupAudio('vo-accueil-presentation');

 }else if(view==='abonnement'){
 content.innerHTML=`<div class="abo-symbols" aria-hidden="true"><svg viewBox="0 0 92 56"><path d="M7 19 32 10v32L7 33z" fill="#FF9200" stroke="#123575" stroke-width="2.5" stroke-linejoin="round"/><path d="M13 34l4 12h8l-4-12M37 17l8-5m-8 16h10m-10 8 8 5" fill="none" stroke="#F14700" stroke-width="3" stroke-linecap="round"/><rect x="53" y="13" width="31" height="31" rx="5" fill="#FF9200" stroke="#123575" stroke-width="3"/><path d="M54 19h29M57 12l4 6m8-7 4 6m-7 10 10 5-10 5z" fill="white" stroke="#123575" stroke-width="2"/></svg></div>
 <h1>${t('Continue à partager tes','Keep sharing your')} <span class="grad-text">${t('publicités !','advertisements!')}</span></h1>
 ${audioCard('vo-abonnement',t('Écouter la présentation','Listen to the presentation'))}
 <section class="abo-message">
  <div class="abo-message-head"><img src="assets/portrait.webp" width="302" height="410" alt="" class="abo-portrait"><div><span class="abo-kicker">VITRINE VIDÉO</span><h2>${t('Continue à gagner des clients !','Keep winning customers!')}</h2></div></div>
  <ul class="abo-benefits">
   <li><span aria-hidden="true">▶</span><p>${t('Fais tes publicités en illimité à tout petit prix et partage-les sur WhatsApp, Facebook et TikTok.','Make unlimited ads at a small price and share them on WhatsApp, Facebook and TikTok.')}</p></li>
   <li><span aria-hidden="true">↗</span><p>${t('Paiement par Mobile Money dans la monnaie de ton pays, sans carte bancaire.','Payment by Mobile Money in your country’s currency, without a bank card.')}</p></li>
   <li><span aria-hidden="true">✓</span><p>${t('Tu peux toujours créer et regarder tes vidéos gratuitement.','You can still create and watch your videos for free.')}</p></li>
  </ul>
 </section>
 <div class="actions">${button(t('Suivant →','Next →'),'next')}${button(t('Recommencer une vidéo gratuitement','Start a video again for free'),'restart',true)}</div>`;
 setupAudio('vo-abonnement');

}else if(view==='actif-express'||view==='actif-pro'){
 const pro=view==='actif-pro';
 content.innerHTML=`<div class="success"><span class="confetti" aria-hidden="true"><i></i><i></i><i></i><i></i><i></i><i></i></span>
  <div class="badge-check" aria-hidden="true"><svg viewBox="0 0 52 52"><path d="M14 27l9 9 15-17"/></svg></div></div>
 <h1>${t('Ton abonnement est activé !','Your subscription is active!')}</h1>
 <article class="pass-card ${pro?'pro':'express'}" style="margin-top:10px">
  <div class="pass-band">${pro?'<span class="pass-symbol" aria-hidden="true">∞</span>':I.bolt}<b>${pro?'PASS PRO':'PASS EXPRESS'}</b></div>
  <div class="perf" aria-hidden="true"></div>
  <div class="pass-body">
   <div class="chips">${chip('ok',I.check,t('Activé','Active'))}${chip('time',I.clock,pro?t('30 jours','30 days'):t('24 heures','24 hours'))}</div>
   <p class="pass-line">${pro?t('Publicités <span class="pass-emphasis">illimitées</span>','<span class="pass-emphasis">Unlimited</span> ads'):t('<span class="pass-emphasis">6 vidéos</span> à enregistrer ou partager','<span class="pass-emphasis">6 videos</span> to save or share')}</p>
   <p class="pass-note">${pro?t('Profite de ton Pass PRO pendant sa durée de validité','Enjoy your PRO pass during its validity period'):t('Une même vidéo partagée et enregistrée compte une seule fois.','Sharing and saving the same video counts only once.')}</p>
  </div>
 </article>
 <p class="state-copy">${pro?t('Tu peux maintenant créer, enregistrer et partager tes publicités sans limite.','You can now create, save and share your ads without limit.'):t('Tu peux maintenant enregistrer et partager jusqu’à 6 vidéos pendant 24 heures.','You can now save and share up to 6 videos for 24 hours.')}</p>
 <div class="actions">${button(t('Continuer mes publicités →','Continue to my ads →'),'continue')}</div>`;

}else if(view==='hors-ligne'){
 content.innerHTML=`<div class="net-hero"><svg viewBox="0 0 160 130" aria-hidden="true">
  <path d="M18 42 Q80 -8 142 42M40 65 Q80 31 120 65M61 87 Q80 71 99 87" fill="none" stroke="#2F5DA3" stroke-width="14" stroke-linecap="round"/>
  <circle cx="80" cy="108" r="9" fill="#2F5DA3"/>
  <circle cx="130" cy="100" r="25" fill="#A62A20" stroke="white" stroke-width="5"/>
  <path d="M121 91l18 18m0-18l-18 18" stroke="white" stroke-width="6" stroke-linecap="round"/></svg></div>
 <h1>${t('Connexion Internet indisponible','Internet connection unavailable')}</h1>
 <p>${t('Vérifie ta connexion Internet, puis réessaie.','Check your Internet connection, then try again.')}</p>
 <div class="net-ways">
  <span class="net-chip">${I.wifi}Wi-Fi</span>
  <span class="net-chip">${I.data}${t('Données mobiles','Mobile data')}</span>
 </div>
 <p class="state-copy">${t('Active ton Wi-Fi ou tes données mobiles, puis appuie sur Réessayer.','Turn on your Wi-Fi or mobile data, then tap Try again.')}</p>
 <div class="actions">${button(t('Réessayer ↻','Try again ↻'),'retry')}</div>`;

}else{
 content.innerHTML=`<div class="icon-plate" aria-hidden="true"><svg viewBox="0 0 24 24" fill="none" stroke="#F14700" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M7 3h10M7 21h10M8 3v4l4 4 4-4V3M8 21v-4l4-4 4 4v4"/></svg></div>
 <h1>${t('Fin d’abonnement','Subscription ended')}</h1>
 <p>${t('Tu peux toujours regarder ton aperçu et recommencer gratuitement.','You can still watch your preview and start again for free.')}</p>
 <div class="info-card"><strong>${t('Pour enregistrer ou partager','To save or share')}</strong>
  <p>${t('Vérifie tes droits et les offres disponibles.','Check your access and the available plans.')}</p></div>
 <div class="actions">${button(t('Voir les abonnements →','See subscription plans →'),'plans')}${button(t('Recommencer gratuitement','Start again for free'),'restart',true)}</div>`;
}
}
content.addEventListener('click',e=>{const l=e.target.closest('[data-lang]');if(l){lang=l.dataset.lang;render();emit('language',{selected:lang});return}
let b=e.target.closest('[data-action]');if(b)emit(b.dataset.action)});
back.addEventListener('click',()=>emit('back'));
window.addEventListener('pagehide',()=>audio?.pause());render();
})();
