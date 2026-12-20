(() => {
  'use strict';
  // L’hôte sélectionne explicitement la présentation. Aucune action métier n’est simulée.
  const modes = Object.freeze({commerce:'Commerce général',restauration:'Restauration',coiffeur:'Coiffeur',coiffeuse:'Coiffeuse',estheticienne:'Esthéticienne'});
  const requested = new URLSearchParams(location.search).get('ecran') || 'commerce';
  if (!Object.prototype.hasOwnProperty.call(modes, requested)) { document.body.textContent = 'Présentation inconnue.'; return; }
  const root=document.querySelector('.vv-presentation'), header=document.querySelector('#header-img'), art=document.querySelector('#illustration');
  const title=document.querySelector('#screen-title'), listen=document.querySelector('#presentation-listen'), track=document.querySelector('#presentation-track'), status=document.querySelector('#presentation-status');
  root.dataset.screen=requested; title.textContent=`Présentation ${modes[requested]}`;
  header.src=`assets/${requested}-header-sans-logo.png`; art.src=`assets/${requested}${['restauration','coiffeur'].includes(requested)?'-sans-soulignement':''}.webp`; track.src=`assets/${requested}.mp3`;
  let aborted=false;
  function reset(){track.hidden=true;listen.hidden=false;}
  listen.addEventListener('click',async()=>{status.hidden=true;listen.hidden=true;track.hidden=false;try{await track.play();}catch(e){reset();status.textContent="La lecture n’a pas pu démarrer. Réessayez.";status.hidden=false;}});
  track.addEventListener('ended',reset);
  track.addEventListener('error',()=>{reset();status.textContent="La voix n’a pas pu être chargée.";status.hidden=false;});
  function emit(action){const event=new CustomEvent('vitrine:presentation-action',{bubbles:true,cancelable:true,detail:{action,screen:requested}});root.dispatchEvent(event);}
  document.querySelector('#presentation-back').addEventListener('click',()=>emit('back'));
  document.querySelector('#presentation-next').addEventListener('click',()=>emit('next'));
  window.addEventListener('pagehide',()=>{track.pause();});
})();
