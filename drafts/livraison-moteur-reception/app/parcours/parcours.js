(()=>{'use strict';
const q=new URLSearchParams(location.search),known=(list,value)=>list.includes(value)?value:list[0],view=known(['secteurs','specialites','formats-beaute'],q.get('ecran')),lang=known(['fr','en'],q.get('lang')),specialty=known(['coiffeur','coiffeuse','estheticienne'],q.get('specialite'));
const fr=lang==='fr',pick=(a,b)=>fr?a:b;document.documentElement.lang=lang;document.querySelector('.page').dataset.view=view;document.querySelector('#back').setAttribute('aria-label',pick('Retour','Back'));
const specs={coiffeur:{fr:'Coiffeur',en:'Barber',descFr:'(Homme)',descEn:'(Men)',img:'specialty-coiffeur.webp',photos:['beauty-1.webp','beauty-2.webp','beauty-3.webp']},coiffeuse:{fr:'Coiffeuse',en:'Hairdresser',descFr:'(Femme)',descEn:'(Women)',img:'specialty-coiffeuse.webp',photos:['hairdresser-work.webp','hairdresser-salon.webp','hairdresser-tour.webp']},estheticienne:{fr:'Esthéticienne',en:'Beautician',descFr:'(Beauté & Soins)',descEn:'(Beauty & Care)',img:'specialty-esth.webp',photos:['esthetician-work.webp','esthetician-salon.webp','esthetician-tour.webp']}};
let banner,heading,highlight,lead,items;
if(view==='secteurs'){
 banner=pick('Ton commerce','Your business');heading=pick('Fais une vidéo et attire','Make a video and attract');highlight=pick('plus de clients !','more customers!');lead=pick('Choisis ton secteur. On te guide pas à pas pour faire ta vidéo.','Choose your industry. We’ll guide you step by step to make your video.');
 items=[{id:'commerce',title:pick('Commerce général','General retail'),desc:pick('Vente de produits : sacs, vêtements, appareils…','Selling products: bags, clothes, appliances…'),img:'commerce.webp'},{id:'beaute',title:pick('Coiffure & Beauté','Hair & Beauty'),desc:pick('Coiffure, tresses, soins de beauté…','Hair, braids, beauty treatments…'),img:'coiffure.webp'},{id:'resto',title:pick('Restauration','Restaurant'),desc:pick('Restaurant, maquis, plats, menus, boissons…','Restaurant, dishes, menus, drinks…'),img:'resto.webp'}];
}else if(view==='specialites'){
 banner=pick('Beauté & Coiffure','Hair & Beauty');heading=pick('Quelle est votre','What’s your');highlight=pick('spécialité ?','specialty?');lead=pick('Choisissez votre activité pour voir les modèles adaptés.','Choose your activity to see the matching templates.');items=Object.entries(specs).map(([id,s])=>({id,title:s[lang],desc:pick(s.descFr,s.descEn),img:s.img}));document.querySelector('#banner').classList.add('blue');
}else{
 const spec=specs[specialty];banner=spec[lang];heading=pick('Crée des vidéos pour attirer','Create videos to attract');highlight=pick('plus de clients !','more customers!');lead=pick('Choisis un modèle et on t’accompagne étape par étape.','Choose a template and we’ll guide you step by step.');items=[{id:'b1',title:pick(specialty==='estheticienne'?'Tes soins':'Ton travail',specialty==='estheticienne'?'Your treatments':'Your work'),desc:pick('Montre une coiffure ou un soin que tu proposes.','Show a hairstyle or treatment you offer.')},{id:'b2',title:pick('Présente ton salon','Show your salon'),desc:pick('Présente ton salon et les services proposés.','Introduce your salon and the services you offer.')},{id:'b4',title:pick('Visite guidée du salon','Guided salon tour'),desc:pick('Fais découvrir ton espace et tes services.','Show customers around your space and services.')}].map((x,i)=>({...x,img:spec.photos[i]}));
}
document.querySelector('#banner').innerHTML='<svg class="banner-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 7 5.6 3.5h12.8L20 7M4 7h16v1.5a2.5 2.5 0 0 1-5 0 2.5 2.5 0 0 1-5 0 2.5 2.5 0 0 1-5 0V7Zm1.6 4.4V20h12.8v-8.6"/><path d="M9.6 20v-4.6h4.8V20"/></svg><span>'+banner+'</span>';let h=document.querySelector('#heading');h.textContent=heading;if(highlight){let x=document.createElement('span');x.className='highlight';x.textContent=highlight;if(view!=='formats-beaute')h.append(' ');h.append(x)}document.querySelector('#lead').textContent=lead;
function emit(action,choice=null){document.querySelector('.page').dispatchEvent(new CustomEvent('vitrine:parcours-action',{bubbles:true,cancelable:true,detail:{screen:view,action,choice,specialty:view==='formats-beaute'?specialty:null,language:lang}}))}
document.querySelector('#back').addEventListener('click',()=>emit('back'));
for(const item of items){
 const soon=view!=='secteurs'||item.id==='beaute';
 const card=document.createElement('article'),img=document.createElement('img'),info=document.createElement('div'),title=document.createElement('h2'),desc=document.createElement('p'),btn=document.createElement('button');
 card.className='card';card.dataset.soon=String(soon);card.classList.toggle('is-soon',soon);
 img.width=900;img.height=view==='secteurs'?450:520;img.src='assets/'+item.img+'?v=crop6';img.alt='';info.className='info';title.textContent=item.title;desc.textContent=item.desc;
 btn.className='choose';btn.dataset.choice=item.id;btn.dataset.soon=String(soon);btn.type='button';btn.disabled=soon;btn.setAttribute('aria-disabled',String(soon));
 btn.textContent=soon?pick('Bientôt','Soon'):pick('Choisir ›','Choose ›');
 btn.setAttribute('aria-label',soon?pick('Bientôt — Coiffure et Beauté','Soon — Hair and Beauty'):pick('Choisir ','Choose ')+item.title);
 btn.addEventListener('click',()=>{if(!soon)emit('select',item.id)});
 card.addEventListener('click',e=>{if(!soon&&!e.target.closest('button,a,input,select,textarea'))btn.click()});
 info.append(title,desc);card.append(img,info,btn);document.querySelector('#cards').append(card)
}
})();
