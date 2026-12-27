#!/usr/bin/env node
'use strict';

/* Inspection des documents du brouillon, sans hôte CameraX/Media3.
 * L'hôte injecté ne répond à aucune opération native : il sert uniquement à
 * charger le pont et à rendre visible l'absence de moteur dans le navigateur.
 */
const http = require('node:http');
const fs = require('node:fs');
const path = require('node:path');

const root = path.resolve(__dirname, 'app');
const prefix = '/mockup/v17';
const port = Number(process.env.PORT || 4187);
const mime = {
  '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8', '.svg': 'image/svg+xml',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.jpeg': 'image/jpeg', '.webp': 'image/webp',
  '.mp3': 'audio/mpeg', '.mp4': 'video/mp4', '.webm': 'video/webm',
  '.woff2': 'font/woff2', '.json': 'application/json; charset=utf-8',
  '.txt': 'text/plain; charset=utf-8', '.md': 'text/plain; charset=utf-8',
};
const shim = `<script>(function(){
  var message='INSPECTION BROWSER — CameraX et Media3 ne sont pas exécutés. Aucune vidéo n’est générée.';
  function show(){
    var notice=document.getElementById('browser-preview-notice');
    if(!notice){notice=document.createElement('div');notice.id='browser-preview-notice';notice.setAttribute('role','status');notice.style.cssText='position:relative;z-index:10;padding:8px;background:#092455;color:white;font:700 12px/1.35 Arial;text-align:center';document.body.prepend(notice)}
    notice.textContent=message;
  }
  if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',show,{once:true});else show();
  window.__vitrinePreviewRequests=[];
  window.VitrineAndroid={
    onWebReady:function(){setTimeout(function(){if(window.VitrineNativeCallback)window.VitrineNativeCallback.markNativeRestoreComplete();},0)},
    setLanguage:function(){},onScreenChanged:function(){},saveUiCheckpoint:function(){},
    handleHostRequest:function(raw){try{window.__vitrinePreviewRequests.push(JSON.parse(raw))}catch(_) {}}
  };
})();</script>`;

function send(res, status, headers, body) {
  res.writeHead(status, headers);
  res.end(body);
}

const server = http.createServer((req, res) => {
  let pathname;
  try { pathname = decodeURIComponent(new URL(req.url, 'http://preview.invalid').pathname); }
  catch (_) { send(res, 400, { 'Content-Type': 'text/plain; charset=utf-8' }, 'Bad request'); return; }
  if (pathname === '/') {
    res.writeHead(302, { Location: prefix + '/etapes/index.html?ecran=langue&lang=fr' });
    res.end();
    return;
  }
  if (!pathname.startsWith(prefix + '/')) {
    send(res, 403, { 'Content-Type': 'text/plain; charset=utf-8' }, 'Out of scope');
    return;
  }
  const relative = pathname.slice(prefix.length);
  let file = path.resolve(root, '.' + relative);
  if (file !== root && !file.startsWith(root + path.sep)) {
    send(res, 403, { 'Content-Type': 'text/plain; charset=utf-8' }, 'Out of scope');
    return;
  }
  if (fs.existsSync(file) && fs.statSync(file).isDirectory()) file = path.join(file, 'index.html');
  if (!fs.existsSync(file) || !fs.statSync(file).isFile()) {
    send(res, 404, { 'Content-Type': 'text/plain; charset=utf-8' }, 'Not found');
    return;
  }
  const stat = fs.statSync(file);
  const type = mime[path.extname(file).toLowerCase()] || 'application/octet-stream';
  if (type.startsWith('text/html')) {
    const html = fs.readFileSync(file, 'utf8').replace(/<head([^>]*)>/i, `<head$1>${shim}`);
    send(res, 200, { 'Content-Type': type, 'Cache-Control': 'no-store' }, req.method === 'HEAD' ? '' : html);
    return;
  }
  const match = /^bytes=(\d+)-(\d*)$/.exec(req.headers.range || '');
  let start = 0;
  let end = stat.size - 1;
  let code = 200;
  const headers = { 'Content-Type': type, 'Accept-Ranges': 'bytes', 'Cache-Control': 'no-store' };
  if (match) {
    start = Number(match[1]);
    end = match[2] ? Math.min(Number(match[2]), end) : end;
    if (start > end || start >= stat.size) {
      res.writeHead(416, { 'Content-Range': `bytes */${stat.size}` });
      res.end();
      return;
    }
    // Keep the native Android contract for bundled MP3 voices: a complete 200
    // response is used even when Chromium requests a byte range. MP4/WebM retain
    // normal RFC 206 ranges. This inspection server is not the render engine.
    if (type !== 'audio/mpeg') {
      code = 206;
      headers['Content-Range'] = `bytes ${start}-${end}/${stat.size}`;
    } else {
      start = 0;
      end = stat.size - 1;
    }
  }
  headers['Content-Length'] = end - start + 1;
  res.writeHead(code, headers);
  if (req.method === 'HEAD') res.end();
  else fs.createReadStream(file, { start, end }).pipe(res);
});

server.listen(port, '0.0.0.0', () => {
  console.log(`Inspection du brouillon V17 sur le port ${port}`);
  console.log('CameraX et Media3 ne sont pas exécutés ; l’hôte de preview ne répond à aucune opération native.');
});
