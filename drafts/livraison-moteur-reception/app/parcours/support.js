/* Support client de l'écran des secteurs, validé par le fondateur.
   Ni lien ni numéro ici : le support natif sera branché plus tard par le futur adaptateur.
   window.vitrineSupport.isOnline()   -> true / false
   window.vitrineSupport.contact()    -> Promise "opened" / "offline" / "unavailable"
   window.vitrineSupport.promise(lang)-> phrase choisie dans Cloudflare, ou vide */
(() => {
  'use strict';
  const page = document.querySelector('.page[data-view="secteurs"]');
  if (!page) return;
  const host = () => window.vitrineSupport || { isOnline: () => navigator.onLine, contact: async () => 'unavailable', promise: () => '' };
  const t = (fr, en) => (document.documentElement.lang === 'en' ? en : fr);
  const whatsapp = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M17.472 14.382c-.297-.149-1.758-.867-2.03-.967-.273-.099-.471-.148-.67.15-.197.297-.767.966-.94 1.164-.173.199-.347.223-.644.075-.297-.15-1.255-.463-2.39-1.475-.883-.788-1.48-1.761-1.653-2.059-.173-.297-.018-.458.13-.606.134-.133.298-.347.446-.52.149-.174.198-.298.298-.497.099-.198.05-.371-.025-.52-.075-.149-.669-1.612-.916-2.207-.242-.579-.487-.5-.669-.51-.173-.008-.371-.01-.57-.01-.198 0-.52.074-.792.372-.272.297-1.04 1.016-1.04 2.479 0 1.462 1.065 2.875 1.213 3.074.149.198 2.096 3.2 5.077 4.487.709.306 1.262.489 1.694.625.712.227 1.36.195 1.871.118.571-.085 1.758-.719 2.006-1.413.248-.694.248-1.289.173-1.413-.074-.124-.272-.198-.57-.347m-5.421 7.403h-.004a9.87 9.87 0 01-5.031-1.378l-.361-.214-3.741.982.998-3.648-.235-.374a9.86 9.86 0 01-1.51-5.26c.001-5.45 4.436-9.884 9.888-9.884 2.64 0 5.122 1.03 6.988 2.898a9.825 9.825 0 012.893 6.994c-.003 5.45-4.437 9.884-9.885 9.884m8.413-18.297A11.815 11.815 0 0012.05 0C5.495 0 .16 5.335.157 11.892c0 2.096.547 4.142 1.588 5.945L.057 24l6.305-1.654a11.882 11.882 0 005.683 1.448h.005c6.554 0 11.89-5.335 11.893-11.893a11.821 11.821 0 00-3.48-8.413Z"/></svg>';
  const noNetwork = '<svg class="support-line" viewBox="0 0 24 24" aria-hidden="true"><path d="M2.5 9a14 14 0 0 1 19 0M6 12.6a9 9 0 0 1 12 0M9.3 16.2a4 4 0 0 1 5.4 0M12 19.6v.01"/><path stroke="#F95C0F" d="M4 3l16 18"/></svg>';

  const opener = document.createElement('button');
  opener.type = 'button'; opener.className = 'support-button';
  opener.innerHTML = `${whatsapp}<span>${t('Aide', 'Help')}</span>`;
  opener.setAttribute('aria-label', t('Besoin d’aide ? Aide WhatsApp', 'Need help? WhatsApp help'));
  const layer = document.createElement('div');
  layer.className = 'support-layer'; layer.hidden = true;
  document.body.append(opener, layer);

  // The button rests in the white space of the cards: if a line of text is under it, it moves up just enough.
  const GAP = 4;
  function textBoxes() {
    return [...page.querySelectorAll('h1,.lead,.info h2,.info p,.choose')].flatMap((element) => {
      if (element.matches('.choose')) return [element.getBoundingClientRect()];
      const range = document.createRange(); range.selectNodeContents(element);
      return typeof range.getClientRects === 'function' ? [...range.getClientRects()] : [];
    });
  }
  function settle() {
    const height = opener.offsetHeight, top = innerHeight - parseFloat(getComputedStyle(opener).bottom) - height;
    const left = opener.offsetLeft, boxes = textBoxes().filter((box) => box.right > left - GAP && box.left < left + opener.offsetWidth + GAP);
    let shift = 0;
    while (shift < top && boxes.some((box) => box.bottom > top - shift - GAP && box.top < top - shift + height + GAP)) shift += 2;
    opener.style.transform = shift && shift < top ? `translateY(-${shift}px)` : '';
    opener.classList.remove('is-moving');
  }
  let resting = 0;
  const later = () => { clearTimeout(resting); resting = setTimeout(settle, 140); };
  addEventListener('scroll', () => { opener.classList.add('is-moving'); later(); }, { passive: true });
  addEventListener('resize', later);
  if (document.fonts && document.fonts.ready) document.fonts.ready.then(settle);
  else later();

  function close() {
    layer.hidden = true; layer.innerHTML = ''; page.inert = false; opener.inert = false;
    opener.focus({ preventScroll: true });
  }
  function show(kind, html) {
    layer.className = `support-layer is-${kind}`;
    layer.innerHTML = `<section class="support-panel" role="dialog" aria-modal="true" aria-labelledby="support-title">${html}</section>`;
    const chosen = host().promise?.(document.documentElement.lang === 'en' ? 'en' : 'fr');
    if (chosen) layer.querySelector('.support-promise').textContent = chosen;
    layer.hidden = false; page.inert = true; opener.inert = true;
    layer.querySelector('.support-close').addEventListener('click', close);
    layer.querySelector('button').focus({ preventScroll: true });
  }
  const title = `<h2 id="support-title">${t('Un souci ? On est là.', 'A problem? We’re here.')}</h2>`;
  const promise = `<p class="support-promise">${t('L’application n°1 des commerçants en Afrique ne vous laisse pas seul.', 'The no. 1 app for merchants in Africa never leaves you alone.')}</p>`;
  const message = (icon, text) => show('message', `<i class="support-disc">${icon}</i>${title}${promise}<p class="support-connect">${text}</p><button type="button" class="support-main support-close">OK</button>`);
  const offline = () => message(noNetwork, t('Veuillez vous connecter à Internet pour nous contacter.', 'Please connect to the Internet to contact us.'));
  const unavailable = () => message(whatsapp, t('Le support est momentanément indisponible. Réessayez dans un instant.', 'Support is temporarily unavailable. Try again in a moment.'));

  function help() {
    show('help', `<i class="support-disc">${whatsapp}</i>${title}${promise}
      <p>${t('Une vidéo qui ne sort pas, un son qui bloque, une question ? Dites-le-nous, on vous aide.', 'A video that won’t export, a sound that gets stuck, a question? Tell us, we’ll help you.')}</p>
      <button type="button" class="support-main support-contact">${whatsapp}<span>${t('Parler au support', 'Talk to support')}</span></button>
      <p class="support-hint">${t('Écrivez-nous ou envoyez un vocal', 'Write to us or send a voice message')}</p>
      <button type="button" class="support-back support-close">${t('Retour', 'Back')}</button>`);
    const contact = layer.querySelector('.support-contact');
    contact.addEventListener('click', async () => {
      contact.disabled = true;
      contact.querySelector('span').textContent = t('Ouverture…', 'Opening…');
      const result = await Promise.resolve(host().contact()).catch(() => 'unavailable');
      if (!contact.isConnected) return; // closed while waiting
      if (result === 'opened') close(); else if (result === 'offline') offline(); else unavailable();
    });
  }
  // Retour Android : ferme d'abord cette fenêtre.
  window.vitrineSupportPanel = { close: () => (layer.hidden ? false : (close(), true)) };
  opener.addEventListener('click', () => (host().isOnline() ? help() : offline()));
  layer.addEventListener('click', (event) => { if (event.target === layer) close(); });
  document.addEventListener('keydown', (event) => { if (event.key === 'Escape' && !layer.hidden) close(); });
})();
