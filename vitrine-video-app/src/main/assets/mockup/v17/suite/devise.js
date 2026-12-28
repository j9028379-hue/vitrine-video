/* Devise du prix. Le champ garde seulement le montant ; `input.value` rend le montant avec sa devise.
   Ainsi le pont Android, la reprise et la vidéo reçoivent un seul texte, dans la même réponse qu'avant. */
(()=>{'use strict';
/* Un seul choix par mot : FCFA sert aux deux zones, Francs et Shillings à plusieurs pays. */
const LIST=[
 ['FCFA','Bénin, Togo, Côte d’Ivoire, Sénégal, Cameroun, Gabon…','Benin, Togo, Ivory Coast, Senegal, Cameroon, Gabon…'],
 ['Naira','Nigeria','Nigeria'],['Cedi','Ghana','Ghana'],['Francs','Guinée, Rwanda','Guinea, Rwanda'],
 ['Shillings','Kenya, Ouganda, Tanzanie','Kenya, Uganda, Tanzania'],
 ['Rand','Afrique du Sud','South Africa'],['Kwacha','Zambie','Zambia']
];
const NAMES=LIST.map(x=>x[0]);
/* Autres façons d'écrire la même devise, sigles compris. */
const WAYS=[['FCFA','francs? CFA|F ?CFA|CFA|XOF|XAF'],['Francs','GNF|RWF|FRW|FG'],['Naira','nairas?|NGN'],['Cedi','cedis?|GHS'],['Shillings','shillings?|KES|UGX|TZS|KSH|USH|TSH'],['Rand','rands?|ZAR'],['Kwacha','kwachas?|ZMW'],['','francs?|F']];
const AFTER=new RegExp('(\\d)(\\s*)(?:'+WAYS.map(x=>'('+x[1]+')').join('|')+')(?![A-Za-zÀ-ÿ])','i');
/* Devise écrite après un nombre. Tapés, « F » et « francs » veulent dire FCFA, sauf si Francs est déjà choisi.
   Une réponse reprise (saved) garde le mot exact du sélecteur. */
function written(text,code,saved){
 const m=AFTER.exec(text);if(!m)return null;
 const name=WAYS[m.slice(3).findIndex(Boolean)][0];
 return name||(code==='Francs'||(saved&&text.includes('Francs'))?'Francs':'FCFA');
}
const bare=text=>text.replace(new RegExp(AFTER.source,'gi'),'$1').trim();
/* Le prix est le plus grand nombre : « 5 000 les 2 » devient « 5 000 XOF les 2 ». */
function insert(text,code){
 let end=-1,best=-1;for(const m of text.matchAll(/\d(?:[\d\s.,]*\d)?/g)){const n=Number(m[0].replace(/\D/g,''));if(n>=best){best=n;end=m.index+m[0].length}}
 return text.slice(0,end)+' '+code+text.slice(end);
}
function compose(text,code){
 const value=String(text||'').trim();if(!/\d/.test(value))return value;
 return insert(bare(value),written(value,code)||code);
}
function attach(input,{en=false,onChange=()=>{}}={}){
 const raw=Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value'),t=(fr,eng)=>en?eng:fr,id=input.id+'-devise';
 let code=NAMES[0];
 const row=document.createElement('div');row.className='price-row';input.replaceWith(row);
 const button=document.createElement('button');button.type='button';button.className='currency';button.id=id;
 button.setAttribute('aria-haspopup','listbox');button.setAttribute('aria-expanded','false');button.setAttribute('aria-controls',id+'-liste');
 button.innerHTML='<span></span><svg viewBox="0 0 16 24" aria-hidden="true"><path d="m3 9 5-5 5 5M3 15l5 5 5-5"/></svg>';
 const panel=document.createElement('div');panel.className='currency-panel';panel.hidden=true;
 panel.innerHTML=`<div class="currency-list" id="${id}-liste" role="listbox" tabindex="0" aria-label="${t('Choisis ta devise','Choose your currency')}">${LIST.map(([c,fr,eng])=>`<div role="option" id="${id}-${c}" data-code="${c}"><b>${c}</b><span>${t(fr,eng)}</span></div>`).join('')}</div><div class="currency-more" aria-hidden="true"><span><svg viewBox="0 0 24 24"><path d="M12 5v13m0 0 6-6m-6 6-6-6"/></svg>${t('Fais défiler','Scroll')}</span></div>`;
 row.append(input,button);row.after(panel);
 const list=panel.firstChild,more=panel.lastChild;let active=0;
 const cue=()=>{more.classList.toggle('is-end',list.scrollTop+list.clientHeight>=list.scrollHeight-6)};
 const mark=i=>{active=Math.max(0,Math.min(LIST.length-1,i));list.setAttribute('aria-activedescendant',`${id}-${NAMES[active]}`);[...list.children].forEach((o,n)=>o.classList.toggle('is-active',n===active));const o=list.children[active];if(o.offsetTop<list.scrollTop)list.scrollTop=o.offsetTop;else if(o.offsetTop+o.offsetHeight>list.scrollTop+list.clientHeight)list.scrollTop=o.offsetTop+o.offsetHeight-list.clientHeight;cue()};
 const show=()=>{button.firstChild.textContent=code;button.setAttribute('aria-label',t('Devise : ','Currency: ')+code);[...list.children].forEach(o=>o.setAttribute('aria-selected',String(o.dataset.code===code)))};
 const open=on=>{panel.hidden=!on;button.setAttribute('aria-expanded',String(on));if(on){mark(NAMES.indexOf(code));list.focus({preventScroll:true});panel.scrollIntoView({block:'nearest'})}};
 function set(next,silent){
  if(!NAMES.includes(next))return;code=next;const text=raw.get.call(input),found=written(text,code);
  if(found)raw.set.call(input,bare(text));
  show();if(!silent){onChange(code);input.dispatchEvent(new Event('input',{bubbles:true}))}
 }
 /* Une devise tapée dans le champ, ou une réponse reprise, règle le sélecteur. */
 const absorb=()=>{const found=written(raw.get.call(input),code);if(found)set(found)};
 Object.defineProperty(input,'value',{configurable:true,get(){return compose(raw.get.call(input),code)},set(v){raw.set.call(input,v);const found=written(String(v||''),code,true);if(found){code=found;raw.set.call(input,bare(String(v)))}show()}});
 input.placeholder=bare(input.placeholder);input.addEventListener('change',absorb);
 button.addEventListener('click',()=>open(panel.hidden));
 list.addEventListener('scroll',cue,{passive:true});
 list.addEventListener('click',e=>{const o=e.target.closest('[data-code]');if(o){set(o.dataset.code);open(false);button.focus({preventScroll:true})}});
 list.addEventListener('keydown',e=>{const step={ArrowDown:1,ArrowUp:-1,Home:-99,End:99}[e.key];if(step){e.preventDefault();mark(active+step)}else if(e.key==='Enter'||e.key===' '){e.preventDefault();set(NAMES[active]);open(false);button.focus()}else if(e.key==='Escape'){open(false);button.focus()}});
 document.addEventListener('pointerdown',e=>{if(!panel.hidden&&!panel.contains(e.target)&&!button.contains(e.target))open(false)});
 show();return{set:c=>set(c,true)};
}
window.vitrineDevise={names:NAMES,compose,written,attach};
})();
