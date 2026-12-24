/* PROPOSITION, non intégrée. L'interface n'a ni lien ni numéro : elle demande, le téléphone répond.
   window.vitrineSupport.isOnline()  -> true / false
   window.vitrineSupport.contact()   -> Promise "opened" / "offline" / "unavailable" */
(() => {
  'use strict';
  const page = document.querySelector('.page[data-view="secteurs"]');
  if (!page) return;
  const t = (fr, en) => (document.documentElement.lang === 'en' ? en : fr);
  const whatsapp = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="__WHATSAPP__"/></svg>';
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
      return [...range.getClientRects()];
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
  document.fonts.ready.then(settle);

  function close() {
    layer.hidden = true; layer.innerHTML = ''; page.inert = false; opener.inert = false;
    opener.focus({ preventScroll: true });
  }
  function show(kind, html) {
    layer.className = `support-layer is-${kind}`;
    layer.innerHTML = `<section class="support-panel" role="dialog" aria-modal="true" aria-labelledby="support-title">${html}</section>`;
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
      const result = await window.vitrineSupport.contact().catch(() => 'unavailable');
      if (!contact.isConnected) return; // closed while waiting
      if (result === 'opened') close(); else if (result === 'offline') offline(); else unavailable();
    });
  }
  opener.addEventListener('click', () => (window.vitrineSupport.isOnline() ? help() : offline()));
  layer.addEventListener('click', (event) => { if (event.target === layer) close(); });
  document.addEventListener('keydown', (event) => { if (event.key === 'Escape' && !layer.hidden) close(); });
})();
