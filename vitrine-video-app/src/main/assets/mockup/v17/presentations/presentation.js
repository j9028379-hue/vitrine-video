(() => {
  'use strict';
  // L’hôte sélectionne explicitement la présentation. Aucune action métier n’est simulée.
  const modes = Object.freeze({commerce:'Commerce général',restauration:'Restauration',coiffeur:'Coiffeur',coiffeuse:'Coiffeuse',estheticienne:'Esthéticienne'});
  const query = new URLSearchParams(location.search), requested=query.get('ecran') || 'commerce', lang=query.get('lang')==='en'?'en':'fr', en=lang==='en';
  document.documentElement.lang=lang;
  if (!Object.prototype.hasOwnProperty.call(modes, requested)) { location.replace('../parcours/index.html?ecran=secteurs&lang='+lang); return; }
  const root=document.querySelector('.vv-presentation');
  const title=document.querySelector('#screen-title'), listen=document.querySelector('#presentation-listen'), track=document.querySelector('#presentation-track'), status=document.querySelector('#presentation-status'), playbar=document.querySelector('#presentation-playbar'), playFill=document.querySelector('#presentation-playbar-fill'), playTime=document.querySelector('#presentation-playbar-time'), listenLabel=listen.querySelector('.vv-listen-label');
  const defs={
    commerce:{fr:'Commerce général',en:'General retail',headline:['Fais connaître tes produits et augmente tes ventes !','Showcase your products and grow your sales!'],icon:'<path d="M6 12h36l-3 27H9L6 12Zm10 0a8 8 0 0 1 16 0"/>'},
    restauration:{fr:'Restauration',en:'Restaurant',headline:['Fais connaître tes plats et attire plus de clients !','Showcase your dishes and attract more customers!'],icon:'<path d="M6 32h36M9 30a15 15 0 0 1 30 0M24 12v3M5 37h38"/>'},
    coiffeur:{fr:'Coiffeur',en:'Barber',headline:['Fais connaître tes services et attire plus de clients !','Showcase your services and attract more customers!'],icon:'<circle cx="12" cy="35" r="5"/><circle cx="36" cy="35" r="5"/><path d="M16 31 37 9M32 31 11 9"/>'},
    coiffeuse:{fr:'Coiffeuse',en:'Hairdresser',headline:['Fais connaître tes services et attire plus de clients !','Showcase your services and attract more customers!'],icon:'<circle cx="12" cy="35" r="5"/><circle cx="36" cy="35" r="5"/><path d="M16 31 37 9M32 31 11 9"/>'},
    estheticienne:{fr:'Esthéticienne',en:'Beautician',headline:['Fais connaître tes services et attire plus de clients !','Showcase your services and attract more customers!'],icon:'<path d="M24 5l3.7 11.3L39 20l-11.3 3.7L24 35l-3.7-11.3L9 20l11.3-3.7L24 5Z"/>'}
  };
  const info=defs[requested];root.dataset.screen=requested;const presentationPhoto=document.querySelector('#presentation-photo');presentationPhoto.decoding='async';if('fetchPriority' in presentationPhoto)presentationPhoto.fetchPriority='high';presentationPhoto.loading='eager';presentationPhoto.src='assets/'+requested+'.webp';title.textContent=en?`${info.en} presentation`:`Présentation ${modes[requested]}`;
  document.querySelector('#category-name').innerHTML='<svg viewBox="0 0 48 48" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">'+info.icon+'</svg><span>'+(en?info.en:info.fr)+'</span>';
  const hw=info.headline[en?1:0].split(' '),hn=Math.ceil(hw.length/3),hr=hw.length-hn*2;
  document.querySelector('#presentation-heading').innerHTML=hw.slice(0,hn).join(' ')+'<br><span class="vv-hl">'+hw.slice(hn,hn+hr).join(' ')+'</span><br>'+hw.slice(hn+hr).join(' ');
  document.querySelector('#presentation-copy').textContent=en?'Listen to the presentation to learn more.':'Écoute la présentation pour en savoir plus.';
  document.querySelector('#category-icon').innerHTML=`<svg viewBox="0 0 48 48" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round">${info.icon}</svg>`;
  // T23 V10 originale Drive, vérifiée dans les archives des 13 et 14 décembre :
  // présentation Beauté commune ; les trois pistes B1/B2/B4 servent aux modèles.
  const beauty=['coiffeur','coiffeuse','estheticienne'].includes(requested);
  const voiceEN={commerce:'vo-secteur-commerce',restauration:'vo-secteur-resto'};
  track.src=beauty?`../assets/audio/v10-reference/${lang}/vo-presentation-beaute.mp3`:en?`assets/v10-original/en/${voiceEN[requested]}.mp3`:`assets/${requested}.mp3`;
  if(en){listen.querySelector('.vv-listen-label').innerHTML='Listen to the<br>explanation';document.querySelector('#presentation-back').setAttribute('aria-label','Back');track.setAttribute('aria-label','Presentation audio player');document.querySelector('#presentation-next').firstChild.textContent='Next ';document.querySelector('.vv-controls').setAttribute('aria-label','Voice presentation');}

  // Écoute dans le bouton (25/12) : jamais le lecteur Android par défaut.
  // Le bouton devient pause pendant la lecture, avec barres animées et progression.
  function listenText(mode){
    if(en) return mode==='playing'?'Listening…':mode==='paused'?'Resume listening':'Listen to the<br>explanation';
    return mode==='playing'?'En écoute…':mode==='paused'?'Continuer l’écoute':'Écouter les<br>explications';
  }
  function fmtTime(s){if(!Number.isFinite(s)||s<0)s=0;return Math.floor(s/60)+':'+String(Math.floor(s%60)).padStart(2,'0');}
  // Diagnostic technique : chaque événement média journalisé (console +
  // logcat natif) — fichier, position, durée, readyState, réseau, erreur,
  // visibilité. Aucune donnée commerciale.
  function vvLog(msg){try{console.warn('[VV_AUDIO] '+msg);}catch(_){}try{if(window.VitrineAndroid&&typeof window.VitrineAndroid.logAudioDiag==='function')window.VitrineAndroid.logAudioDiag(msg);}catch(_){}}
  let vvWake=null,vvWantAwake=false;
  // Écran maintenu allumé pendant la lecture uniquement (une extinction
  // automatique coupe la voix via onPause natif). Pont natif si présent,
  // sinon Screen Wake Lock du navigateur (best effort).
  function setScreenAwake(on){
    vvWantAwake=!!on;
    try{if(window.VitrineAndroid&&typeof window.VitrineAndroid.setKeepScreenOn==='function'){window.VitrineAndroid.setKeepScreenOn(vvWantAwake);return;}}catch(_){}
    try{
      if(vvWantAwake&&navigator.wakeLock){navigator.wakeLock.request('screen').then(l=>{if(vvWantAwake){vvWake=l;}else{l.release().catch(()=>{});}}).catch(()=>{});}
      else if(vvWake){const l=vvWake;vvWake=null;l.release().catch(()=>{});}
    }catch(_){}
  }
  function diag(event){
    const f=(track.src||'').split('/').pop().split('?')[0];
    vvLog(event+' file='+f+' t='+(track.currentTime||0).toFixed(2)+'/'+(Number.isFinite(track.duration)?track.duration.toFixed(2):'?')+' ready='+track.readyState+' net='+track.networkState+' paused='+track.paused+' ended='+track.ended+' err='+(track.error?track.error.code+':'+track.error.message:'none')+' vis='+document.visibilityState);
  }
  ['loadedmetadata','play','pause','ended','error','stalled','waiting','abort','emptied'].forEach(ev=>track.addEventListener(ev,()=>diag(ev)));
  document.addEventListener('visibilitychange',()=>diag('visibilitychange'));
  const playTrack=playFill.parentElement;playTrack.setAttribute('aria-label',en?'Go to a specific place in the audio':'Aller à un endroit précis de l’audio');
  function syncPlayTime(){const d=track.duration||0,c=track.currentTime||0;playFill.style.width=(d>0?Math.min(100,c/d*100):0)+'%';playTime.textContent=fmtTime(c)+' / '+fmtTime(d);playTrack.setAttribute('aria-valuenow',Math.round(d>0?c/d*100:0));playTrack.setAttribute('aria-valuetext',fmtTime(c)+' / '+fmtTime(d));}
  function resetPlayer(){playbar.hidden=true;track.pause();track.currentTime=0;listen.classList.remove('is-playing');listen.classList.remove('is-paused');listen.setAttribute('aria-pressed','false');listenLabel.innerHTML=listenText('idle');setScreenAwake(false);syncPlayTime();}
  listen.addEventListener('click',async()=>{status.hidden=true;if(!track.paused&&!track.ended){track.pause();return;}try{playbar.hidden=false;await track.play();}catch(e){resetPlayer();status.textContent=en?"Audio could not start. Please try again.":"La lecture n’a pas pu démarrer. Réessayez.";status.hidden=false;}});
  track.addEventListener('play',()=>{listen.classList.add('is-playing');listen.classList.remove('is-paused');listen.setAttribute('aria-pressed','true');listenLabel.innerHTML=listenText('playing');playbar.hidden=false;setScreenAwake(true);syncPlayTime();});
  track.addEventListener('pause',()=>{if(playbar.hidden||track.ended)return;listen.classList.remove('is-playing');listen.classList.add('is-paused');listen.setAttribute('aria-pressed','false');listenLabel.innerHTML=listenText('paused');setScreenAwake(false);syncPlayTime();});
  track.addEventListener('loadedmetadata',syncPlayTime);
  track.addEventListener('timeupdate',syncPlayTime);
  // Barre de progression cliquable (25/12) : toucher/glisser pour aller
  // où l'on veut dans l'audio — vers l'avant, vers l'arrière — pendant la
  // lecture comme en pause. Flèches clavier : ±5 s, Début/Fin.
  function seekFromClientX(clientX){
    const r=playTrack.getBoundingClientRect(),d=track.duration||0;
    if(!r.width||!(d>0)||!Number.isFinite(d))return;
    const ratio=Math.min(1,Math.max(0,(clientX-r.left)/r.width));
    track.currentTime=ratio*d;syncPlayTime();
  }
  playTrack.setAttribute('role','slider');playTrack.setAttribute('aria-valuemin','0');playTrack.setAttribute('aria-valuemax','100');playTrack.tabIndex=0;
  playTrack.addEventListener('pointerdown',event=>{
    event.preventDefault();playTrack.classList.add('is-seeking');seekFromClientX(event.clientX);
    const move=e=>seekFromClientX(e.clientX);
    const stop=()=>{playTrack.classList.remove('is-seeking');window.removeEventListener('pointermove',move);window.removeEventListener('pointerup',stop);window.removeEventListener('pointercancel',stop);};
    window.addEventListener('pointermove',move);window.addEventListener('pointerup',stop);window.addEventListener('pointercancel',stop);
  });
  playTrack.addEventListener('keydown',event=>{
    const d=track.duration||0;if(!(d>0))return;
    if(event.key==='ArrowRight'){track.currentTime=Math.min(d,track.currentTime+5);}
    else if(event.key==='ArrowLeft'){track.currentTime=Math.max(0,track.currentTime-5);}
    else if(event.key==='Home'){track.currentTime=0;}
    else if(event.key==='End'){track.currentTime=d;}
    else return;
    event.preventDefault();syncPlayTime();
  });
  track.addEventListener('ended',resetPlayer);
  // Erreur réelle uniquement : un événement `error` sans code sur le média est
  // un artefact WebView connu — il ne doit pas arrêter une lecture en cours.
  track.addEventListener('error',()=>{if(!track.error)return;resetPlayer();status.textContent=en?"The audio could not be loaded.":"La voix n’a pas pu être chargée.";status.hidden=false;});
  function emit(action){const event=new CustomEvent('vitrine:presentation-action',{bubbles:true,cancelable:true,detail:{action,screen:requested}});root.dispatchEvent(event);}
  // §A NAVIGATION PENDANT LA LECTURE : NEXT/BACK doivent arrêter la voix-off
  // EXPLICITEMENT (pause + reset) AVANT de naviguer. Ne pas dépendre du
  // `pagehide` (timing fragile → audio qui traîne / écran figé). Le parcours
  // ne prévoit PAS une lecture continue entre deux écrans : la voix s'arrête,
  // l'interface revient à l'état idle, la transition reste propre.
  document.querySelector('#presentation-back').addEventListener('click',()=>{resetPlayer();emit('back');});
  document.querySelector('#presentation-next').addEventListener('click',()=>{resetPlayer();emit('next');});
  window.addEventListener('pagehide',()=>{setScreenAwake(false);track.pause();});
})();
