(()=>{'use strict';
const q=new URLSearchParams(location.search),view=q.get('ecran')||'questions',lang=q.get('lang')==='en'?'en':'fr',format=q.get('format')||'t1',en=lang==='en',t=(fr,eng)=>en?eng:fr;
const root=document.querySelector('#screen'),content=document.querySelector('#content'),back=document.querySelector('#back');root.dataset.view=view;document.documentElement.lang=lang;back.setAttribute('aria-label',t('Retour','Back'));if(view==='echec')back.hidden=true;
function emit(action,extra={}){const accepted=root.dispatchEvent(new CustomEvent('vitrine:suite-action',{bubbles:true,cancelable:true,detail:{screen:view,action,format,language:lang,...extra}}));if(accepted&&window.top===window&&view==='echec'&&action==='retry')location.href='../pass/index.html?lang='+lang;return accepted}
const button=(text,action,ghost=false)=>`<button type="button" class="btn${ghost?' ghost':''}" data-action="${action}">${text}</button>`;
const hero=(symbol,title,sub)=>`<div class="hero-icon" aria-hidden="true"><svg viewBox="0 0 48 48">${symbol==='!'?'<circle cx="24" cy="24" r="19"/><path d="M24 13v14m0 7v1"/>':'<path d="M24 5l4 13 13 6-13 5-4 14-5-14-13-5 13-6z"/>'}</svg></div><h1>${title}</h1><p class="intro">${sub}</p>`;
if(view==='questions'&&Object.prototype.hasOwnProperty.call(window.vitrineQuestionsV10,format)){
 const pack=window.vitrinePackContracts&&window.vitrinePackContracts.templates?window.vitrinePackContracts.templates[format]:null;
 const fields=pack&&Array.isArray(pack.fields)?pack.fields:window.vitrineQuestionsV10[format];
 const titles={t1:['Les informations de ton commerce','Your business information'],t2:['Prépare ta publicité — nouvel arrivage','Prepare your ad — new arrivals'],t3:['Prépare ta démonstration','Prepare your demonstration'],t4:['Prépare ta promotion','Prepare your promotion'],r1:['Prépare ton plat du jour','Prepare your special menu'],r2:['Prépare ton avant / après','Prepare your before / after'],r3:['Prépare les coulisses','Prepare behind the scenes'],r4:['Prépare ta formule','Prepare your combo'],b1:['Prépare ta prestation','Prepare your service'],b2:['Prépare ton service','Prepare your service'],b4:['Prépare tes services','Prepare your services']};
 content.innerHTML=`<h1></h1><p class="intro"></p><form id="form"><div class="fields"></div><button id="questions-submit" class="btn" type="submit">${t('Continuer →','Continue →')}</button></form>`;
 content.querySelector('h1').textContent=t(...titles[format]);content.querySelector('.intro').textContent=t('Réponds à ces questions pour personnaliser ta publicité.','Answer these questions to personalize your ad.');
 const form=content.querySelector('form'),wrap=form.querySelector('.fields');
 for(const item of fields){const row=document.createElement('div');row.className='field';const label=document.createElement('label');label.htmlFor=item.id;label.textContent=(en?item.en:item.fr).replace(/ ([?!:])/g,'\u00a0$1');const input=document.createElement('input');input.id=item.id;input.name=item.id;input.type=item.id==='q-whatsapp'?'tel':'text';input.placeholder=en?item.pen:item.pfr;input.required=item.required!==false;input.autocomplete=item.id==='q-whatsapp'?'tel':'off';row.append(label,input);wrap.append(row)}
 // Chaque prix a sa devise juste à côté ; prix habituel et prix en promotion gardent la même.
 const prices=window.vitrineDevise?[...form.querySelectorAll('#q-prix,#q-promo')]:[],pickers=[];
 for(const input of prices)pickers.push(window.vitrineDevise.attach(input,{en,onChange:code=>pickers.forEach(p=>p.set(code))}));
 const key='vitrine-preview-answers-'+format;try{const saved=JSON.parse(sessionStorage.getItem(key)||'{}');for(const input of form.elements)if(input.name&&Object.hasOwn(saved,input.name))input.value=saved[input.name]}catch{}
 form.addEventListener('input',()=>{try{sessionStorage.setItem(key,JSON.stringify(Object.fromEntries([...form.querySelectorAll('input')].map(input=>[input.name,input.value]))))}catch{}});
 form.addEventListener('submit',e=>{e.preventDefault();const inputs=[...form.querySelectorAll('input')];const missing=inputs.find(input=>input.required&&!input.value.trim());if(missing){missing.setCustomValidity(t('Ce champ est à remplir.','Please fill in this field.'));missing.reportValidity();missing.focus({preventScroll:false});missing.addEventListener('input',()=>missing.setCustomValidity(''),{once:true});return}emit('next',{answers:Object.fromEntries(inputs.map(input=>[input.name,input.value.trim()]))})});
}else if(view==='echec')content.innerHTML=hero('!',t('Activation non confirmée','Activation not confirmed'),t('Tu peux réessayer ou continuer gratuitement.','You can try again or continue for free.'))+`<div class="state-actions">${button(t('Réessayer →','Try again →'),'retry')}${button(t('Continuer gratuitement','Continue for free'),'restart',true)}</div>`;
else if(view==='chargement'){
 back.hidden=true;
 content.innerHTML=`<div class="loading-stage"><div class="loading-ring" role="progressbar" aria-label="${t('Création de ta vidéo','Creating your video')}" aria-valuemin="0" aria-valuemax="100"><svg class="ring-svg" viewBox="0 0 240 240" aria-hidden="true"><defs><linearGradient id="ring-orange" x1="0" y1="0" x2="1" y2="1"><stop stop-color="#FF9200"/><stop offset=".55" stop-color="#FF9200"/><stop offset="1" stop-color="#FF9200"/></linearGradient></defs><circle class="ring-halo" cx="120" cy="120" r="105"/><circle class="ring-track" cx="120" cy="120" r="101"/><circle class="ring-progress" cx="120" cy="120" r="101" pathLength="100" stroke-dasharray="32 100"/></svg><div class="ring-center"><svg class="loading-film" viewBox="0 0 48 48" aria-hidden="true"><path d="M8 18h32v23H8zM8 18l-1-7 31-6 2 8z"/><path d="m14 10 4 6m7-8 4 6m-7 10 9 5-9 5z"/></svg><h1>${t('Création de ta','Creating your')}<strong>${t('vidéo…','video…')}</strong></h1><div class="ring-value" aria-hidden="true">— %</div></div></div><div class="loading-base" aria-hidden="true"></div></div><p class="stay-alert" role="note"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 3 2.5 20h19L12 3Z"/><path d="M12 10v4.5"/><path d="M12 17.4v.1"/></svg><span><strong>${t('Attention','Careful')}</strong><span class="stay-text">${t('N’éteins pas ton écran et ne sors pas de l’application pendant la création de la vidéo.','Don’t turn off your screen or leave the app while your video is being created.')}</span></span></p>`;
 const meter=content.querySelector('.loading-ring'),arc=content.querySelector('.ring-progress'),value=content.querySelector('.ring-value');
 let unsubscribe=null,generation=0;
 function setProgress(progress,finalVerified=false){
  // Le moteur peut encore émettre 0 ou 100 avant la vérification finale. Ces
  // valeurs restent indeterminées ; seul le callback video-finale autorise 100.
  if(progress===null||(typeof progress==='number'&&Number.isFinite(progress)&&(progress<20||(progress>=100&&!finalVerified)))){meter.classList.add('is-indeterminate');meter.removeAttribute('aria-valuenow');meter.setAttribute('aria-valuetext',t('Progression non disponible','Progress unavailable'));arc.setAttribute('stroke-dasharray','32 100');value.textContent='— %';return}
  if(typeof progress!=='number'||!Number.isFinite(progress)||progress<0||progress>100)throw new RangeError('Progression attendue entre 0 et 100');
  const rounded=Math.floor(progress);meter.classList.remove('is-indeterminate');meter.setAttribute('aria-valuenow',String(rounded));meter.removeAttribute('aria-valuetext');arc.setAttribute('stroke-dasharray',`${rounded} 100`);value.textContent=rounded+' %';
 }
 function setFinalProgress(){setProgress(100,true)}
 function disconnect(){generation++;const off=unsubscribe;unsubscribe=null;setProgress(null);if(off)off()}
 function bindProgress(subscribe){
  if(typeof subscribe!=='function')throw new TypeError('La source de progression doit être une fonction');
  disconnect();const token=generation;
  const off=subscribe(progress=>{if(token===generation)setProgress(progress)});
  if(off!==undefined&&typeof off!=='function'){generation++;throw new TypeError('La désinscription doit être une fonction')}
  unsubscribe=off||null;return ()=>{if(token===generation)disconnect()};
 }
 function setError(error={}){
  disconnect();
  const message=typeof error.message==='string'&&error.message.trim()?error.message.trim().slice(0,300):t('La vidéo n’a pas pu être créée. Vos quatre scènes sont conservées.','The video could not be created. Your four scenes are kept.');
  let box=content.querySelector('.loading-error');
  if(!box){
   box=document.createElement('div');box.className='state-actions loading-error';box.setAttribute('role','alert');
   const text=document.createElement('p');text.className='loading-error-message';
   const retry=document.createElement('button');retry.type='button';retry.className='btn';retry.dataset.action='retry-render';retry.textContent=t('Réessayer','Try again');
   box.append(text,retry);content.append(box);
  }
  box.querySelector('.loading-error-message').textContent=message;
  box.querySelector('[data-action="retry-render"]').hidden=error.retryable===false;
 }
 // Cette interface ne déclenche aucun montage et ne produit aucune valeur.
 window.vitrineLoading={setProgress,setFinalProgress,bindProgress,disconnect,setError};
 window.addEventListener('pagehide',disconnect);setProgress(null);
}
else if(view==='demarrage')content.innerHTML=hero('✦',t('Bienvenue sur Vitrine Vidéo','Welcome to Vitrine Video'),t('Ta publicité commence ici.','Your ad starts here.'))+`<div class="progress indeterminate" role="progressbar" aria-label="${t('Chargement','Loading')}"><span></span></div>`;
else {location.replace('../parcours/index.html?ecran=secteurs&lang='+lang);return}
content.addEventListener('click',e=>{let b=e.target.closest('[data-action]');if(b)emit(b.dataset.action)});back.addEventListener('click',()=>emit('back'));
})();
