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

/* Écran qui tient sans défilement : verrouillage automatique (25/12).
   Mesure réelle du débordement, revérifiée aux changements de taille, aux
   chargements, aux touches (la barre audio apparaît au lancement de l'écoute)
   et aux changements de visibilité du contenu. */
(function () {
  function applyFitLock() {
    var de = document.documentElement;
    if (!de || !document.body) return;
    var wasLocked = de.classList.contains('vv-fit-locked');
    // Mesurer sans overflow:hidden : certains WebView ramènent alors
    // scrollHeight à clientHeight et masquent un vrai débordement.
    if (wasLocked) de.classList.remove('vv-fit-locked');
    var overflow = de.scrollHeight - de.clientHeight;
    var locked = overflow <= 2;
    de.classList.toggle('vv-fit-locked', locked);
  }
  function scheduleFitLock(delays) {
    (delays || [60, 350]).forEach(function (delay) { window.setTimeout(applyFitLock, delay); });
  }
  window.addEventListener('resize', applyFitLock);
  window.addEventListener('orientationchange', function () { scheduleFitLock([60, 350, 900]); });
  window.addEventListener('load', function () { scheduleFitLock([0, 350, 1200]); });
  document.addEventListener('DOMContentLoaded', function () { scheduleFitLock([60, 350]); });
  document.addEventListener('pointerdown', function () { scheduleFitLock([80, 450]); }, { passive: true });
  if (document.body && window.MutationObserver) {
    var observer = new MutationObserver(function () { scheduleFitLock([30]); });
    observer.observe(document.body, { attributes: true, attributeFilter: ['hidden', 'class'], subtree: true });
  }
  scheduleFitLock([0, 350, 1200]);
})();
