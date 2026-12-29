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
  play:'<svg class="fill" viewBox="0 0 24 24" aria-hidden="true"><path d="M8 5.5v13l10-6.5z"/></svg>',
  bolt:'<svg class="fill" viewBox="0 0 24 24" aria-hidden="true"><path d="M13 2 4 14h6l-1 8 9-12h-6z"/></svg>',
  check:'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M5 13l5 5L20 7"/></svg>',
  clock:'<svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="8.5"/><path d="M12 7.5V12l3 2"/></svg>',
  wifi:'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3.5 9.5a13.5 13.5 0 0 1 17 0M6.5 13a9 9 0 0 1 11 0M9.5 16.5a4.5 4.5 0 0 1 5 0"/><circle cx="12" cy="19.5" r="1.4" fill="currentColor" stroke="none"/></svg>',
  data:'<svg class="fill" viewBox="0 0 24 24" aria-hidden="true"><path d="M4 17h3v4H4zM10.5 11h3v10h-3zM17 5h3v16h-3z"/></svg>',
  wave:'<svg class="listen-wave" viewBox="0 0 32 24" aria-hidden="true"><path d="M3 10v4M8 7v10M13 3v18M18 6v12M23 9v6M28 11v2"/></svg>',
  arrow:'<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 12h15M13 5.5 19.5 12 13 18.5"/></svg>'
};
function chip(kind,icon,label){return `<span class="chip ${kind}">${icon}<span>${label}</span></span>`}

/* ---- Carte audio commune ---- */
function audioCard(name,label){
  return `<div class="audio-card"><button type="button" class="listen" id="listen" aria-label="${label}">
  <span class="listen-disc" aria-hidden="true">${I.play}</span>
  <span class="listen-label">${t('Écouter l’audio','Listen to the audio')}</span>
  ${I.wave}</button>
  <audio id="audio" controls preload="metadata" hidden></audio>
  <p id="audio-error" class="audio-error" role="status" hidden></p></div>`
}
function setupAudio(name){audio=document.querySelector('#audio');const listen=document.querySelector('#listen'),error=document.querySelector('#audio-error');
let endedNormally=false;
audio.src='assets/'+name+(lang==='en'?'-en':'')+'.mp3';
listen.addEventListener('click',async()=>{error.hidden=true;endedNormally=false;listen.hidden=true;audio.hidden=false;try{await audio.play()}catch(e){audio.hidden=true;listen.hidden=false;error.textContent=t('Impossible de lire cet audio.','Unable to play this audio.');error.hidden=false}});
// §8 CYCLE DE VIE : `ended` = fin normale. On réinitialise l'interface et on
// interdit qu'un événement `error` ultérieur (rechargement média après fin,
// comportement WebView) affiche le message d'erreur après une lecture normal.
audio.addEventListener('ended',()=>{endedNormally=true;error.hidden=true;audio.hidden=true;listen.hidden=false});
audio.addEventListener('error',()=>{if(endedNormally){audio.hidden=true;listen.hidden=false;error.hidden=true;return}audio.hidden=true;listen.hidden=false;error.textContent=t('Impossible de lire cet audio.','Unable to play this audio.');error.hidden=false})}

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
