/*
 * Optional Android transport for the existing delivery intent events.
 * In a normal browser there is no __vitrineNative object and this file is inert.
 * Android calls __vitrineNativeReceive with a JSON payload; no native API is
 * exposed to an ordinary web page.
 */
(() => {
  'use strict';
  const host = window.__vitrineNative;
  if (!host || typeof host.request !== 'function') return;

  window.addEventListener('vitrine:livraison-moteur', event => {
    const detail = event.detail;
    if (!detail || typeof detail !== 'object') return;
    try {
      host.request(JSON.stringify(detail));
    } catch (_) {
      // The page remains usable if the native renderer is being recreated.
    }
  });

  // Android-only explicit native playback entry point. The regular HTML video
  // controls and browser behavior are untouched when no native host exists.
  document.addEventListener('click', event => {
    const target = event.target;
    if (!target || String(target.tagName).toUpperCase() !== 'VIDEO') return;
    const api = window.vitrineLivraisonMoteur;
    if (!api || typeof api.getState !== 'function') return;
    const state = api.getState();
    const capture = state.captures && state.captures[String(state.scene)];
    const videoId = state.render && state.render.videoId && target.closest('#result-screen')
      ? state.render.videoId : capture && capture.videoId;
    if (!videoId) return;
    try {
      host.request(JSON.stringify({
        operation: 'lecture',
        requestId: `native-playback-${Date.now()}`,
        videoId,
        scene: state.scene
      }));
    } catch (_) { }
  }, true);

  window.__vitrineNativeReceive = payload => {
    if (typeof payload !== 'string') return false;
    let detail;
    try {
      detail = JSON.parse(payload);
    } catch (_) {
      return false;
    }
    if (!detail || typeof detail !== 'object') return false;
    window.dispatchEvent(new CustomEvent('vitrine:livraison-moteur:entree', { detail }));
    return true;
  };
})();
