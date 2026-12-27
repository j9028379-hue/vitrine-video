'use strict';
// Browser-only preview of the SAME repository assets, with an explicitly
// unavailable native host. Never reports camera/render/payment/export success.
const http=require('node:http'), fs=require('node:fs'), path=require('node:path');
const root=__dirname;
const fallback=path.join(root,'MAQUETTE-BILINGUE');
const mediaExtensions=new Set(['.mp3','.mp4','.webm','.jpg','.jpeg','.webp','.png','.woff2','.svg','.wav']);
const port=Number(process.env.PORT||4262);
const mime={'.html':'text/html; charset=utf-8','.js':'text/javascript; charset=utf-8','.css':'text/css; charset=utf-8','.svg':'image/svg+xml','.png':'image/png','.jpg':'image/jpeg','.webp':'image/webp','.wav':'audio/wav','.mp3':'audio/mpeg','.mp4':'video/mp4','.webm':'video/webm','.woff2':'font/woff2','.json':'application/json; charset=utf-8'};
const shim=`<script>
(function(){
 const params=new URLSearchParams(location.search),en=params.get('lang')==='en';
 // La scène 1 en mode exemple reproduit la maquette de référence, sans bandeau ajouté.
 const referenceScene=params.get('exemple')==='1'&&(params.get('scene')||'1')==='1'&&location.pathname.endsWith('/previsualisation/vue.html');
 const sample=params.get('ecran')==='chargement'&&params.get('demo')!=='1'&&/^(?:100|[0-9]{1,2})$/.test(params.get('exemple')||'');
 const notice=sample?(en?'PREVIEW ONLY · simulated percentage; no actual video rendering.':'APERÇU UNIQUEMENT · pourcentage simulé ; aucun montage réel.'):(en?'WORKING PREVIEW · Android camera, editing, payment and export unavailable. <a href="/sommaire?lang=en" style="color:white;text-decoration:underline">Contents</a>':'APERÇU DE TRAVAIL · caméra, montage, paiement et export Android indisponibles. <a href="/sommaire?lang=fr" style="color:white;text-decoration:underline">Sommaire</a>');
 if(sample)window.addEventListener('load',()=>window.vitrineLoading?.setProgress(Number(params.get('exemple'))),{once:true}); 
 function tell(){if(referenceScene){const old=document.getElementById('browser-preview-notice');if(old)old.remove();return}let el=document.getElementById('browser-preview-notice');if(!el){el=document.createElement('div');el.id='browser-preview-notice';el.setAttribute('role','status');el.style.cssText='position:relative;z-index:10;padding:6px 8px;background:#092455;color:white;font:700 11px/1.3 Arial;text-align:center';document.body.prepend(el)}el.innerHTML=notice}
 if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',tell,{once:true});else tell();
 window.VitrineAndroid={onWebReady(){setTimeout(()=>window.VitrineNativeCallback?.markNativeRestoreComplete(),0)},setLanguage(){},onScreenChanged(){},saveResponses(){},saveUiCheckpoint(){},onTemplateSelected(){},hasValidatedScene(){return false},isAllScenesValidated(){return false},handleHostRequest(raw){
  tell();let r;try{r=JSON.parse(raw)}catch(_){return}let p=r.payload||{};setTimeout(()=>{let api=window.vitrineParcours;if(!api)return;if(r.action==='camera.open')api.receiveCapture({requestId:p.requestId,scene:p.scene,status:'error'});else if(r.action==='payment.request')api.receivePayment({requestId:p.requestId,status:'cancelled'});else if(r.action==='share.whatsapp'||r.action==='export.save')api.receiveAction({requestId:p.requestId,videoId:p.videoId,action:r.action==='export.save'?'save':'share',status:'error'});},0)
 }};
})();
</script>`;
http.createServer((req,res)=>{
 let pathname;try{pathname=decodeURIComponent(new URL(req.url,'http://preview.local').pathname)}catch(_){res.writeHead(400).end();return}
 if(pathname==='/'){res.writeHead(302,{Location:'/sommaire'}).end();return}
 if(pathname==='/sommaire'){res.writeHead(200,{'Content-Type':'text/html; charset=utf-8','Cache-Control':'no-store'});res.end(fs.readFileSync(path.join(root,new URL(req.url,'http://preview.local').searchParams.get('lang')==='en'?'sommaire-en.html':'sommaire-bilingue.html')));return}
 if(!pathname.startsWith('/mockup/v17/')){res.writeHead(403).end('Out of scope');return}
 let file=path.resolve(root,'MAQUETTE-BILINGUE',pathname.slice('/mockup/v17/'.length));if(!file.startsWith(path.join(root,'MAQUETTE-BILINGUE')+path.sep)){res.writeHead(403).end();return}
 if(fs.existsSync(file)&&fs.statSync(file).isDirectory())file=path.join(file,'index.html');
 if((!fs.existsSync(file)||!fs.statSync(file).isFile()) && mediaExtensions.has(path.extname(file).toLowerCase())) {
  const relative=pathname.slice('/mockup/v17/'.length);
  const candidate=path.resolve(fallback,relative);
  if(candidate.startsWith(fallback+path.sep) && fs.existsSync(candidate) && fs.statSync(candidate).isFile()) file=candidate;
 }
 if(!fs.existsSync(file)||!fs.statSync(file).isFile()){res.writeHead(404).end('Not found');return}
 const stat=fs.statSync(file),type=mime[path.extname(file).toLowerCase()]||'application/octet-stream';
 if(type.startsWith('text/html')){let html=fs.readFileSync(file,'utf8').replace('</head>',shim+'</head>');res.writeHead(200,{'Content-Type':type,'Cache-Control':'no-store'});res.end(html);return}
 const match=/^bytes=(\d+)-(\d*)$/.exec(req.headers.range||'');let start=0,end=stat.size-1,code=200,headers={'Content-Type':type,'Accept-Ranges':'bytes'};
 if(match){start=Number(match[1]);end=match[2]?Math.min(Number(match[2]),end):end;if(start>end||start>=stat.size){res.writeHead(416,{'Content-Range':`bytes */${stat.size}`}).end();return}code=206;headers['Content-Range']=`bytes ${start}-${end}/${stat.size}`}
 headers['Content-Length']=end-start+1;res.writeHead(code,headers);if(req.method==='HEAD')res.end();else fs.createReadStream(file,{start,end}).pipe(res);
}).listen(port,'0.0.0.0',()=>console.log(`Aperçu V17 navigateur sur le port ${port} ; aucune fonction native réelle.`));
