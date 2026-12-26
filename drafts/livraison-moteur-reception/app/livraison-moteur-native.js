/*
 * Optional Android transport for the existing delivery intent events.
 * In a normal browser there is no __vitrineNative object and this file is inert.
 * Android calls __vitrineNativeReceive with a JSON payload; no native API is
 * exposed to an ordinary web page.
 */
(() => {
  'use strict';
  const host = window.__vitrineNative;
  const INSETS_KEY = 'vitrine-livraison-moteur-insets-v1';

  // Android pushes physical WindowInsets in CSS pixels. Keep them across file://
  // navigations and expose the same callback name used by the V17 host contract.
  function applySystemInsets(top, right, bottom, left, keyboard) {
    if (top && typeof top === 'object') {
      const value = top;
      top = value.top;
      right = value.right;
      bottom = value.bottom;
      left = value.left;
      keyboard = value.keyboard;
    }
    const insets = {
      top: Math.max(0, Number(top) || 0),
      right: Math.max(0, Number(right) || 0),
      bottom: Math.max(0, Number(bottom) || 0),
      left: Math.max(0, Number(left) || 0),
      keyboard: Math.max(0, Number(keyboard) || 0)
    };
    window.__vitrineAndroidInsets = insets;
    const root = document.documentElement;
    if (root && root.style) {
      ['top', 'right', 'bottom', 'left', 'keyboard'].forEach(side => {
        root.style.setProperty(`--vitrine-inset-${side}`, `${insets[side]}px`);
      });
    }
    try { sessionStorage.setItem(INSETS_KEY, JSON.stringify(insets)); } catch (_) { }
    const field = document.activeElement;
    if (insets.keyboard > 0 && field && field.matches?.('input, textarea, select')) {
      field.scrollIntoView?.({ block: 'center' });
    }
  }

  const callbacks = window.VitrineNativeCallback || {};
  window.VitrineNativeCallback = Object.assign(callbacks, {
    applySystemInsets,
    handleAndroidBack: () => {
      const api = window.vitrineLivraisonMoteur;
      if (api && typeof api.handleAndroidBack === 'function') return api.handleAndroidBack();
      return 'HANDLED';
    }
  });
  try {
    const saved = JSON.parse(sessionStorage.getItem(INSETS_KEY) || 'null');
    if (saved && typeof saved === 'object') {
      applySystemInsets(saved.top, saved.right, saved.bottom, saved.left, 0);
    }
  } catch (_) { }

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
