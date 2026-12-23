(()=>{'use strict';
// Vue de consultation autonome : aucune intégration native, transaction ou export.
const q=new URLSearchParams(location.search),lang=q.get('lang')==='en'?'en':'fr';
const mode=['credits','express','pro','expire'].includes(q.get('mode'))?q.get('mode'):'credits';
const credits=mode==='credits'&&q.get('credits')==='0'?0:3;
const root=document.querySelector('#result-screen'),msg=document.createElement('p');msg.className='demo-message';msg.setAttribute('role','status');root.querySelector('.content').appendChild(msg);
root.addEventListener('click',e=>{const b=e.target.closest('[data-action]');if(!b)return;e.preventDefault();e.stopImmediatePropagation();msg.textContent=lang==='fr'?'Démonstration : aucune action réelle n’est effectuée.':'Demo: no real action is performed.'},true);
const video=document.querySelector('#video');video.muted=true;
const demoUrl=new URL('../scenes/assets/video/scenes/commerce_general/T1/S1.webm',location.href).href;
const posterUrl=new URL('../scenes/assets/video/scenes/commerce_general/T1/S1.jpg',location.href).href;
window.vitrineResultat.setState({language:lang,mode,credits,renderStatus:'ready',videoId:'exemple-demonstration',videoUri:demoUrl,posterUri:posterUrl});
if(lang==='en')document.querySelector('.demo-banner').innerHTML='<strong>DEMONSTRATION</strong> · Silent sample video, not a created ad. <a href="/sommaire?lang=en">Contents</a>';
})();
