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
  opener.innerHTML = `<i class="support-disc">${whatsapp}</i><span>${t('Besoin\nd’aide ?', 'Need\nhelp?')}</span>`;
  const layer = document.createElement('div');
  layer.className = 'support-layer'; layer.hidden = true;
  document.body.append(opener, layer);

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
  const message = (icon, text) => show('message', `<i class="support-disc">${icon}</i><p id="support-title">${text}</p><button type="button" class="support-main support-close">OK</button>`);
  const offline = () => message(noNetwork, t('Veuillez vous connecter à Internet pour nous contacter.', 'Please connect to the Internet to contact us.'));
  const unavailable = () => message(whatsapp, t('Le support est momentanément indisponible. Réessaie dans un instant.', 'Support is temporarily unavailable. Try again in a moment.'));

  function help() {
    show('help', `<i class="support-disc">${whatsapp}</i><h2 id="support-title">${t('Besoin d’aide ?', 'Need help?')}</h2>
      <p>${t('Une question ? Contacte-nous, nous sommes là pour t’aider.', 'Any question? Contact us, we are here to help you.')}</p>
      <button type="button" class="support-main support-contact">${whatsapp}<span>${t('Nous contacter', 'Contact us')}</span></button>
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
