(() => {
  'use strict';
  const listen = document.getElementById('listen');
  const track = document.getElementById('track');
  const playbar = document.getElementById('listen-playbar');
  const playFill = document.getElementById('listen-playbar-fill');
  const playTime = document.getElementById('listen-playbar-time');
  const listenLabel = listen.querySelector('.listen-label');
  const notice = document.getElementById('notice');
  const validFormats = ['t1','t2','t3','t4','r1','r2','r3','r4','b1','b2','b4'];
  let format = 't1', language = 'fr', specialty = null;
  const beautyVoices={coiffeur:'coiffeur',coiffeuse:'coiffeuse',estheticienne:'estheticienne'};
  function configure(next) {
    const f=next.format, l=next.language;
    if (!validFormats.includes(f) || !['fr','en'].includes(l)) throw new Error('Format ou langue non disponible pour Écoute bien.');
    if (f.startsWith('b')) {
      format=f; language=l; document.documentElement.lang=l;
      track.pause(); track.removeAttribute('src'); track.load();
      listen.disabled=true; document.querySelector('.next').disabled=true;
      notice.textContent=l==='en'?'Hair & Beauty — Soon':'Coiffure & Beauté — Bientôt'; notice.hidden=false;
      return;
    }
    track.pause(); playbar.hidden=true; listen.classList.remove('is-playing'); listen.classList.remove('is-paused'); listen.setAttribute('aria-pressed','false'); playFill.style.width='0%'; listen.hidden=false; notice.hidden=true;
    format=f; language=l; document.documentElement.lang=l;
    specialty=Object.prototype.hasOwnProperty.call(next,'specialty')?next.specialty:specialty;
    const beauty=f.startsWith('b'), validSpecialty=Object.prototype.hasOwnProperty.call(beautyVoices,specialty);
    // Dans la V10 Drive, ces trois fichiers correspondent aux modèles B1, B2, B4.
    const available=!beauty||validSpecialty;
    if(!beauty) track.src=`assets/audio/${l}/vo-montre-${f}.mp3`;
    else if(validSpecialty){const modelFile={b1:'vo-presentation-coiffeur',b2:'vo-presentation-coiffeuse',b4:'vo-presentation-esth'};track.src=`assets/audio/v10-reference/${l}/${modelFile[f]}.mp3`;}
    else {track.removeAttribute('src');track.load()}
    document.querySelector('#hero-eyebrow-text').textContent=l==='en'?'YOUR CHOSEN TEMPLATE':'TON MODÈLE';
    document.querySelector('#hero-title').innerHTML=l==='en'?'Listen <span class="hero-title-hl">carefully</span>':'Écoute <span class="hero-title-hl">bien</span>';
    document.querySelector('#hero-description').textContent=l==='en'?'Listen to the explanation of your chosen template.':'Écoute les explications sur le modèle choisi.';
    listen.disabled=!available;
    if(!available){notice.textContent=l==='en'?'Choose a beauty specialty to hear its original presentation.':'Choisis une spécialité Beauté pour écouter sa présentation d’origine.';notice.hidden=false;}

    track.setAttribute('aria-label',l==='en'?'Model voice player':'Lecteur de la voix du modèle');playTrack.setAttribute('aria-label',l==='en'?'Go to a specific place in the audio':'Aller à un endroit précis de l’audio');
    document.querySelector('#screen-title').textContent=l==='en'?'Listen carefully':'Écoute bien';
    listenLabel.textContent=available?(l==='en'?'Listen':'Écouter'):(l==='en'?'Choose a specialty':'Choisir une spécialité');
    document.querySelector('.next').firstChild.textContent=l==='en'?'Next ':'Suivant ';
    document.querySelector('.next').disabled=false;
    document.querySelector('.back').setAttribute('aria-label',l==='en'?'Back':'Retour');
  }
  // Écoute dans le bouton (25/12) : jamais le lecteur Android par défaut.
  // Le bouton devient pause pendant la lecture, avec barres animées et progression.
  function listenText(mode){
    if(language==='en') return mode==='playing'?'Listening…':mode==='paused'?'Resume listening':'Listen';
    return mode==='playing'?'En écoute…':mode==='paused'?'Continuer l’écoute':'Écouter';
  }
  function fmtTime(s){if(!Number.isFinite(s)||s<0)s=0;return Math.floor(s/60)+':'+String(Math.floor(s%60)).padStart(2,'0');}
  const playTrack=playFill.parentElement;
  function syncPlayTime(){const d=track.duration||0,c=track.currentTime||0;playFill.style.width=(d>0?Math.min(100,c/d*100):0)+'%';playTime.textContent=fmtTime(c)+' / '+fmtTime(d);playTrack.setAttribute('aria-valuenow',Math.round(d>0?c/d*100:0));playTrack.setAttribute('aria-valuetext',fmtTime(c)+' / '+fmtTime(d));}
  function resetPlayer(){playbar.hidden=true;track.pause();track.currentTime=0;listen.classList.remove('is-playing');listen.classList.remove('is-paused');listen.setAttribute('aria-pressed','false');listenLabel.textContent=listenText('idle');syncPlayTime();}
  listen.addEventListener('click',async()=>{notice.hidden=true;if(!track.paused&&!track.ended){track.pause();return;}try{playbar.hidden=false;await track.play();}catch(error){resetPlayer();notice.textContent=language==='en'?"Audio could not start. Please try again.":"La lecture n’a pas pu démarrer. Réessayez.";notice.hidden=false;}});
  track.addEventListener('play',()=>{listen.classList.add('is-playing');listen.classList.remove('is-paused');listen.setAttribute('aria-pressed','true');listenLabel.textContent=listenText('playing');playbar.hidden=false;syncPlayTime();});
  track.addEventListener('pause',()=>{if(playbar.hidden||track.ended)return;listen.classList.remove('is-playing');listen.classList.add('is-paused');listen.setAttribute('aria-pressed','false');listenLabel.textContent=listenText('paused');syncPlayTime();});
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
  track.addEventListener('error',()=>{if(!track.getAttribute('src'))return;resetPlayer();notice.textContent=language==='en'?"The audio file could not be loaded.":"Le fichier audio n’a pas pu être chargé.";notice.hidden=false;});
  document.querySelectorAll('[data-preview-action]').forEach(button=>button.addEventListener('click',()=>{
    const action=button.dataset.previewAction==='Retour'?'back':'next';
    const event=new CustomEvent('vitrine:montre-action',{bubbles:true,cancelable:true,detail:{action,format,language}});
    button.dispatchEvent(event);
  }));
  window.addEventListener('pagehide',()=>track.pause());
  // API de travail pour l’hôte : synchroniser sa sélection de modèle et sa langue.
  window.vitrineMontrePreview={configure};
  const params=new URLSearchParams(location.search);
  try {configure({format:params.get('format')||'t1',language:params.get('lang')||'fr',specialty:params.get('specialite')});}
  catch(e){listen.disabled=true;notice.textContent=e.message;notice.hidden=false;}
})();
