(()=>{'use strict';
const q=new URLSearchParams(location.search),language=q.get('lang')==='en'?'en':'fr',en=language==='en';
const audio=document.querySelector('#audio'),listen=document.querySelector('#listen'),error=document.querySelector('#audio-error');
// Utiliser la piste approuvée correspondant à la langue. La source est définie
// avant chargement des métadonnées pour éviter toute lecture de la mauvaise langue.
if(en){document.documentElement.lang='en';listen.setAttribute('aria-label','Listen to the presentation');document.querySelector('.listen-label').textContent='Listen to the audio';document.querySelector('#title').textContent='Well done! Your pass has ended.';document.querySelector('.subtitle').textContent="Don’t let customers forget you. Keep your place every day.";document.querySelector('#next').firstChild.textContent='Next ';document.querySelector('#restart').textContent='Start a video again for free';document.querySelector('#back').setAttribute('aria-label','Back')}
audio.src=en?'assets/voix-renouvellement-en-validee.mp3?v=1':'assets/voix-renouvellement-plus-forte.mp3?v=3';
function audioError(){audio.hidden=true;listen.hidden=false;error.textContent=en?'Unable to play this audio.':'Impossible de lire cet audio.';error.hidden=false}
listen.addEventListener('click',async()=>{error.hidden=true;listen.hidden=true;audio.hidden=false;if(audio.error)audio.load();try{await audio.play()}catch(e){audioError()}});
audio.addEventListener('ended',()=>{audio.hidden=true;listen.hidden=false});audio.addEventListener('error',audioError);
function emit(action){audio.pause();document.querySelector('.screen').dispatchEvent(new CustomEvent('vitrine:renouvellement-action',{bubbles:true,cancelable:true,detail:{screen:'pass-termine',action,language}}))}
document.querySelector('#next').addEventListener('click',()=>emit('next'));document.querySelector('#restart').addEventListener('click',()=>emit('restart'));document.querySelector('#back').addEventListener('click',()=>emit('back'));window.addEventListener('pagehide',()=>audio.pause());
})();
