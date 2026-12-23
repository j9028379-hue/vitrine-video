/* N'intercepter le menu contextuel que sur les commandes et images de cartes. */
document.addEventListener('contextmenu', e => {
  if (e.target.closest('input,textarea,[contenteditable="true"]')) return;
  if (e.target.closest('button,[role="button"],.interactive,.interactive-card,.card img')) e.preventDefault();
});

// Prepare the official Android binding as soon as the document's own deferred
// scripts have run, rather than waiting for a first user interaction. The
// Android onPageFinished injector uses the same guard and remains the fallback.
if (window.VitrineAndroid && !window.__vitrineV17BridgeRequested && !window.__vitrineOfficialLot17BridgeInstalled) {
  const touchScript = document.currentScript;
  if (touchScript && touchScript.src) {
    window.__vitrineV17BridgeRequested = true;
    const bridgeScript = document.createElement('script');
    bridgeScript.src = new URL('../android-v17-bridge.js?v=10', touchScript.src).href;
    bridgeScript.onerror = () => { window.__vitrineV17BridgeRequested = false; };
    document.head.appendChild(bridgeScript);
  }
}
