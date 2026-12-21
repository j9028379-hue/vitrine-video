(() => {
  'use strict';
  // L’hôte sélectionne explicitement la présentation. Aucune action métier n’est simulée.
  const modes = Object.freeze({commerce:'Commerce général',restauration:'Restauration',coiffeur:'Coiffeur',coiffeuse:'Coiffeuse',estheticienne:'Esthéticienne'});
  const query = new URLSearchParams(location.search), requested=query.get('ecran') || 'commerce', lang=query.get('lang')==='en'?'en':'fr', en=lang==='en';
  document.documentElement.lang=lang;
  if (!Object.prototype.hasOwnProperty.call(modes, requested)) { document.body.textContent = 'Présentation inconnue.'; return; }
  const root=document.querySelector('.vv-presentation'), header=document.querySelector('#header-img'), art=document.querySelector('#illustration');
  const title=document.querySelector('#screen-title'), listen=document.querySelector('#presentation-listen'), track=document.querySelector('#presentation-track'), status=document.querySelector('#presentation-status');
  root.dataset.screen=requested; title.textContent=`Présentation ${modes[requested]}`;
  header.src=`assets/${requested}-header-sans-logo.png`; art.src=`assets/${requested}${['restauration','coiffeur'].includes(requested)?'-sans-soulignement':''}.webp`;
  // Mapping V10 original : les narrations anglaises sont des fichiers distincts.
  const voiceEN={commerce:'vo-secteur-commerce',restauration:'vo-secteur-resto',coiffeur:'vo-presentation-coiffeur',coiffeuse:'vo-presentation-coiffeuse',estheticienne:'vo-presentation-esth'};
  track.src=en?`assets/v10-original/en/${voiceEN[requested]}.mp3`:`assets/${requested}.mp3`;
  if(en){listen.querySelector('span').innerHTML='Listen to the<br>explanation';document.querySelector('#presentation-back').setAttribute('aria-label','Back');track.setAttribute('aria-label','Presentation audio player');document.querySelector('#presentation-next').firstChild.textContent='Next ';document.querySelector('.vv-controls').setAttribute('aria-label','Voice presentation');}

  // En paysage l'en-tête est contenu sans déformation : la zone de retour
  // suit la position du bouton déjà présent dans le visuel, quelle que soit sa proportion.
  function alignLandscapeBack(){if(header.naturalWidth && header.naturalHeight){const width=Math.min(header.parentElement.clientWidth,64*header.naturalWidth/header.naturalHeight);root.style.setProperty('--landscape-back-offset',(width*.405)+'px')}}
  header.addEventListener('load',alignLandscapeBack);window.addEventListener('resize',alignLandscapeBack);if(header.complete)alignLandscapeBack();
  let aborted=false;
  function reset(){track.hidden=true;listen.hidden=false;}
  listen.addEventListener('click',async()=>{status.hidden=true;listen.hidden=true;track.hidden=false;try{await track.play();}catch(e){reset();status.textContent=en?"Audio could not start. Please try again.":"La lecture n’a pas pu démarrer. Réessayez.";status.hidden=false;}});
  track.addEventListener('ended',reset);
  track.addEventListener('error',()=>{reset();status.textContent=en?"The audio could not be loaded.":"La voix n’a pas pu être chargée.";status.hidden=false;});
  function emit(action){const event=new CustomEvent('vitrine:presentation-action',{bubbles:true,cancelable:true,detail:{action,screen:requested}});root.dispatchEvent(event);}
  document.querySelector('#presentation-back').addEventListener('click',()=>emit('back'));
  document.querySelector('#presentation-next').addEventListener('click',()=>emit('next'));
  window.addEventListener('pagehide',()=>{track.pause();});
})();
