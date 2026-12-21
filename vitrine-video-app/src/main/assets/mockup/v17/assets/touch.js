/* N'intercepter le menu contextuel que sur les commandes et images de cartes. */
document.addEventListener('contextmenu', e => {
  if (e.target.closest('input,textarea,[contenteditable="true"]')) return;
  if (e.target.closest('button,[role="button"],.interactive,.interactive-card,.card img')) e.preventDefault();
});
