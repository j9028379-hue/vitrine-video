'use strict';
// Browser-only preview of the SAME repository assets, with an explicitly
// unavailable native host. Never reports camera/render/payment/export success.
const http=require('node:http'), fs=require('node:fs'), path=require('node:path');
const root=path.resolve(__dirname,'../vitrine-video-app/src/main/assets');
const port=Number(process.env.PORT||4250);
const mime={'.html':'text/html; charset=utf-8','.js':'text/javascript; charset=utf-8','.css':'text/css; charset=utf-8','.svg':'image/svg+xml','.png':'image/png','.jpg':'image/jpeg','.webp':'image/webp','.mp3':'audio/mpeg','.mp4':'video/mp4','.webm':'video/webm','.woff2':'font/woff2','.json':'application/json; charset=utf-8'};
const shim=`<script>
(function(){
 const notice='APERÇU NAVIGATEUR — aucune caméra, aucun montage, paiement, export ou partage Android réel.';
 function tell(){let el=document.getElementById('browser-preview-notice');if(!el){el=document.createElement('div');el.id='browser-preview-notice';el.setAttribute('role','status');el.style.cssText='position:relative;z-index:10;padding:6px 8px;background:#092455;color:white;font:700 11px/1.3 Arial;text-align:center';document.body.prepend(el)}el.textContent=notice}
 if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',tell,{once:true});else tell();
 window.VitrineAndroid={onWebReady(){setTimeout(()=>window.VitrineNativeCallback?.markNativeRestoreComplete(),0)},setLanguage(){},onScreenChanged(){},saveResponses(){},saveUiCheckpoint(){},onTemplateSelected(){},hasValidatedScene(){return false},isAllScenesValidated(){return false},handleHostRequest(raw){
  tell();let r;try{r=JSON.parse(raw)}catch(_){return}let p=r.payload||{};setTimeout(()=>{let api=window.vitrineParcours;if(!api)return;if(r.action==='camera.open')api.receiveCapture({requestId:p.requestId,scene:p.scene,status:'error'});else if(r.action==='payment.request')api.receivePayment({requestId:p.requestId,status:'cancelled'});else if(r.action==='share.whatsapp'||r.action==='export.save')api.receiveAction({requestId:p.requestId,videoId:p.videoId,action:r.action==='export.save'?'save':'share',status:'error'});},0)
 }};
})();
</script>`;
http.createServer((req,res)=>{
 let pathname;try{pathname=decodeURIComponent(new URL(req.url,'http://preview.local').pathname)}catch(_){res.writeHead(400).end();return}
 if(pathname==='/'){res.writeHead(302,{Location:'/mockup/v17/etapes/index.html?ecran=langue&lang=fr'}).end();return}
 if(!pathname.startsWith('/mockup/v17/')){res.writeHead(403).end('Out of scope');return}
 let file=path.resolve(root,'.'+pathname);if(!file.startsWith(root+path.sep)){res.writeHead(403).end();return}
 if(fs.existsSync(file)&&fs.statSync(file).isDirectory())file=path.join(file,'index.html');
 if(!fs.existsSync(file)||!fs.statSync(file).isFile()){res.writeHead(404).end('Not found');return}
 const stat=fs.statSync(file),type=mime[path.extname(file).toLowerCase()]||'application/octet-stream';
 if(type.startsWith('text/html')){let html=fs.readFileSync(file,'utf8').replace('</head>',shim+'</head>');res.writeHead(200,{'Content-Type':type,'Cache-Control':'no-store'});res.end(html);return}
 const match=/^bytes=(\d+)-(\d*)$/.exec(req.headers.range||'');let start=0,end=stat.size-1,code=200,headers={'Content-Type':type,'Accept-Ranges':'bytes'};
 if(match){start=Number(match[1]);end=match[2]?Math.min(Number(match[2]),end):end;if(start>end||start>=stat.size){res.writeHead(416,{'Content-Range':`bytes */${stat.size}`}).end();return}code=206;headers['Content-Range']=`bytes ${start}-${end}/${stat.size}`}
 headers['Content-Length']=end-start+1;res.writeHead(code,headers);if(req.method==='HEAD')res.end();else fs.createReadStream(file,{start,end}).pipe(res);
}).listen(port,'0.0.0.0',()=>console.log(`Aperçu V17 navigateur sur le port ${port} ; aucune fonction native réelle.`));
