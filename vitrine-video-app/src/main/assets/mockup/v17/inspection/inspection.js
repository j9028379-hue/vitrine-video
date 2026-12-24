(() => {
  'use strict';

  const $ = id => document.getElementById(id);
  const frame = $('screen-frame');
  const state = {
    catalog: null,
    audio: [],
    resources: null,
    current: null,
    activeFilter: 'all',
    audioFilter: 'all',
    tested: new Set(),
    testedInteractions: new Map(),
    events: [],
    selections: { lang: 'fr', sector: 'commerce', specialty: 'coiffeur', format: 't1', country: 'BJ', scene: 1 }
  };

  const eventTypes = [
    'vitrine:etapes-action', 'vitrine:parcours-action', 'vitrine:presentation-action',
    'vitrine:formats-action', 'vitrine:montre-action', 'vitrine:suite-action',
    'vitrine:avant-tournage-action', 'vitrine:pays-action', 'vitrine:pass-action',
    'vitrine:scene-action', 'vitrine:review-action', 'vitrine:result-action'
  ];

  function escapeHtml(value) {
    return String(value ?? '').replace(/[&<>'"]/g, character => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', "'": '&#39;', '"': '&quot;' }[character]));
  }

  function fold(value) {
    return String(value ?? '').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase();
  }

  function screenById(id) {
    return state.catalog.screens.find(screen => screen.id === id) || state.catalog.screens[0];
  }

  function absoluteScreenUrl(screen) {
    return new URL(`../${screen.path}`, window.location.href);
  }

  function urlForScreen(screen) {
    const url = absoluteScreenUrl(screen);
    const selections = state.selections;
    url.searchParams.set('lang', selections.lang);
    if (['s-montre', 's-questions', 's-guide-intro', 's-film-intro', 's-capture', 's-loading', 's-echec'].includes(screen.id)) {
      url.searchParams.set('format', selections.format);
    }
    if (['s-montre', 's-guide-intro', 's-film-intro', 's-capture'].includes(screen.id) && selections.sector === 'beaute') {
      url.searchParams.set('specialite', selections.specialty);
    }
    if (['s-guide-intro', 's-film-intro', 's-capture'].includes(screen.id)) url.searchParams.set('scene', String(selections.scene));
    if (screen.id === 's-pays') url.searchParams.set('country', selections.country);
    if (['s-abo-choix', 's-payer'].includes(screen.id)) url.searchParams.set('country', selections.country);
    return url;
  }

  function screenStatus(screen) {
    if (screen.id === 's-splash') return ['status-alias', 'boot'];
    if (screen.native_boundary) return ['status-boundary', 'Android'];
    if (screen.v17_bridge_id !== screen.id) return ['status-alias', 'alias'];
    return ['status-available', 'Web'];
  }

  function renderScreenList() {
    const list = $('screen-list');
    const query = ($('screen-search').value || '').trim().toLowerCase();
    const filter = state.activeFilter;
    const visible = state.catalog.screens.filter(screen => {
      const haystack = fold(`${screen.id} ${screen.title} ${screen.sector} ${screen.qualification}`);
      const matchesSearch = !query || haystack.includes(fold(query));
      const matchesFilter = filter === 'all'
        || (filter === 'commercial' && ['s-abonnement', 's-pays', 's-abo-choix', 's-payer', 's-active-express', 's-active-pro', 's-result-express', 's-result-pro', 's-fin-abo'].includes(screen.id))
        || fold(screen.sector).includes(fold(filter));
      return matchesSearch && matchesFilter;
    });
    $('screen-counter').textContent = `${visible.length}/${state.catalog.screens.length}`;
    list.innerHTML = visible.map(screen => {
      const [statusClass, statusLabel] = screenStatus(screen);
      const tested = state.tested.has(screen.id);
      return `<li><button class="screen-entry${state.current?.id === screen.id ? ' is-active' : ''}${tested ? ' is-tested' : ''}" type="button" data-screen-id="${escapeHtml(screen.id)}">
        <span class="screen-number">${screen.position}</span>
        <span class="screen-info"><strong>${escapeHtml(screen.title)}</strong><small>${escapeHtml(screen.id)} · ${escapeHtml(screen.sector)}</small></span>
        <span class="screen-state"><i class="status-dot ${statusClass}"></i>${tested ? 'testé' : statusLabel}</span>
      </button></li>`;
    }).join('') || '<li class="panel-note">Aucun écran ne correspond au filtre.</li>';
  }

  function updateStage(screen) {
    const [statusClass, statusLabel] = screenStatus(screen);
    $('active-title').textContent = `${screen.position}. ${screen.title}`;
    $('active-route').textContent = `/${screen.path}`;
    $('active-id').textContent = screen.id;
    $('open-standalone').href = urlForScreen(screen).href;
    const testedCount = state.testedInteractions.get(screen.id)?.size || 0;
    const missingDirect = screen.missing_resources?.length || 0;
    const missingGlobal = state.resources?.missing_static_references?.length || 0;
    $('active-facts').innerHTML = [
      `<span class="fact-chip"><i class="status-dot ${statusClass}"></i>${escapeHtml(screen.availability)} · ${statusLabel}</span>`,
      `<span class="fact-chip">accès direct : oui</span>`,
      `<span class="fact-chip">interactions testées : ${testedCount}/${screen.live_controls.length}</span>`,
      `<span class="fact-chip">${screen.exits.length} sorties déclarées</span>`,
      `<span class="fact-chip">ressources manquantes : ${missingDirect} directes · ${missingGlobal} globales</span>`,
      `<span class="fact-chip">preuve Web : source réelle</span>`,
      screen.native_boundary ? '<span class="fact-chip boundary">frontière Android non exécutée</span>' : '',
      screen.v17_bridge_id !== screen.id ? `<span class="fact-chip alias">bridge : ${escapeHtml(screen.v17_bridge_id)}</span>` : ''
    ].filter(Boolean).join('');
    const boundary = $('boundary-callout');
    if (screen.native_boundary) {
      boundary.hidden = false;
      boundary.innerHTML = `<strong>Frontière à ne pas confondre :</strong> ${escapeHtml(screen.qualification)}. Le bouton ou la page Web est visible, mais la caméra, le callback natif, le MP4 vérifié, le paiement simulé ou le partage ne sont pas exécutés par cette prévisualisation. `;
    } else {
      boundary.hidden = true;
      boundary.textContent = '';
    }
  }

  function attachFrameListeners() {
    $('frame-loading').classList.add('is-hidden');
    let documentRef;
    let windowRef;
    try {
      documentRef = frame.contentDocument;
      windowRef = frame.contentWindow;
      if (!documentRef || !windowRef) return;
      eventTypes.forEach(type => documentRef.addEventListener(type, handleFrameEvent, true));
      ['vitrine:scene-action', 'vitrine:review-action'].forEach(type => windowRef.addEventListener(type, handleFrameEvent, true));
      documentRef.querySelectorAll('img, audio, video, link, script').forEach(element => {
        element.addEventListener('error', () => logEvent('resource:error', { resource: element.currentSrc || element.src || element.href || element.tagName }), true);
      });
      logEvent('screen:loaded', { url: windowRef.location.pathname + windowRef.location.search });
    } catch (error) {
      logEvent('frame:inspection-error', { message: error.message });
    }
  }

  function loadScreen(id, options = {}) {
    const screen = screenById(id);
    if (!screen) return;
    Object.assign(state.selections, options);
    state.current = screen;
    renderScreenList();
    updateStage(screen);
    $('frame-loading').classList.remove('is-hidden');
    frame.src = urlForScreen(screen).href;
    logEvent('screen:selected', { id: screen.id, path: screen.path });
  }

  function markTested(eventType, detail = {}) {
    if (state.current) {
      state.tested.add(state.current.id);
      const tested = state.testedInteractions.get(state.current.id) || new Set();
      tested.add(`${eventType}:${detail.action || 'event'}`);
      state.testedInteractions.set(state.current.id, tested);
      updateStage(state.current);
      renderScreenList();
    }
  }

  function stateFromDetail(detail) {
    if (!detail || typeof detail !== 'object') return;
    if (detail.language) state.selections.lang = detail.language === 'en' ? 'en' : 'fr';
    if (detail.format) state.selections.format = detail.format;
    if (detail.specialty) state.selections.specialty = detail.specialty;
    if (detail.country) state.selections.country = detail.country;
    if (detail.scene) state.selections.scene = Math.max(1, Math.min(4, Number(detail.scene) || 1));
  }

  function boundary(message) {
    const box = $('boundary-callout');
    box.hidden = false;
    box.innerHTML = `<strong>Action enregistrée, opération non exécutée :</strong> ${escapeHtml(message)}`;
    logEvent('native:unproven', { message });
  }

  function resolveFrameEvent(type, detail) {
    const action = detail?.action;
    const view = detail?.screen;
    const currentId = state.current?.id;
    stateFromDetail(detail);

    if (type === 'vitrine:etapes-action') {
      if (view === 'langue' && action === 'language') return { id: currentId === 's-splash' ? 's-splash' : 's-lang' };
      if (view === 'langue' && action === 'next') return { id: 's-intro' };
      if (view === 'accueil' && action === 'next') return { id: 's-sector' };
      if (view === 'accueil' && action === 'back') return { id: 's-lang' };
      if (view === 'abonnement' && action === 'next') return { id: 's-pays' };
      if (view === 'abonnement' && action === 'back') return { id: 's-sector' };
      if (action === 'plans') return { id: 's-abonnement' };
      if (action === 'restart' || action === 'continue') return { id: 's-sector' };
      if (action === 'retry') return { id: 's-intro' };
    }

    if (type === 'vitrine:parcours-action') {
      if (action === 'back' && view === 'secteurs') return { id: 's-intro' };
      if (action === 'back' && view === 'specialites') return { id: 's-sector' };
      if (action === 'back' && view === 'formats-beaute') return { id: 's-presentation-beaute' };
      if (action === 'select' && view === 'secteurs') {
        if (detail.choice === 'beaute') return { id: 's-specialty', sector: 'beaute' };
        if (detail.choice === 'resto') return { id: 's-presentation-resto', sector: 'restauration' };
        return { id: 's-presentation-commerce', sector: 'commerce' };
      }
      if (action === 'select' && view === 'specialites') return { id: 's-presentation-beaute', sector: 'beaute', specialty: detail.choice || 'coiffeur' };
      if (action === 'select' && view === 'formats-beaute') return { id: 's-montre', sector: 'beaute', format: detail.choice || 'b1' };
    }

    if (type === 'vitrine:presentation-action') {
      if (action === 'back') return { id: view === 'commerce' || view === 'restauration' ? 's-sector' : 's-specialty' };
      if (action === 'next') {
        if (view === 'commerce') return { id: 's-formats-commerce', sector: 'commerce' };
        if (view === 'restauration') return { id: 's-formats-resto', sector: 'restauration' };
        return { id: 's-formats-beaute', sector: 'beaute', specialty: view || state.selections.specialty };
      }
    }

    if (type === 'vitrine:formats-action') {
      if (action === 'back') return { id: detail.sector === 'restauration' ? 's-presentation-resto' : 's-presentation-commerce' };
      if (action === 'select') return { id: 's-montre', format: detail.format, sector: detail.sector === 'restauration' ? 'restauration' : 'commerce' };
    }

    if (type === 'vitrine:montre-action') {
      if (action === 'back') return { id: state.selections.sector === 'restauration' ? 's-formats-resto' : state.selections.sector === 'beaute' ? 's-formats-beaute' : 's-formats-commerce' };
      if (action === 'next') return { id: 's-questions' };
    }

    if (type === 'vitrine:suite-action') {
      if (action === 'back') return { id: 's-montre' };
      if (action === 'next' && view === 'questions') return { id: 's-guide-intro', scene: 1 };
      if (action === 'retry') return { id: 's-pays' };
      if (action === 'restart') return { id: 's-sector' };
    }

    if (type === 'vitrine:avant-tournage-action') {
      if (action === 'back') return { id: view === 'guide-intro' ? 's-questions' : 's-capture' };
      if (action === 'next' && view === 'guide-intro') return { id: 's-capture', scene: state.selections.scene };
      if (action === 'start') return { id: 's-capture', scene: state.selections.scene, boundary: 'La caméra native CameraX est requise après cet écran.' };
    }

    if (type === 'vitrine:pays-action' && action === 'select') return { id: 's-abo-choix', country: detail.country || state.selections.country };

    if (type === 'vitrine:pass-action') {
      if (action === 'back') return { id: 's-pays' };
      if (action === 'restart') return { id: 's-sector' };
      if (action === 'choose') return { boundary: 'La sélection Pass est un contrat de test local. Aucun paiement ni activation Android n’est exécuté dans la prévisualisation Web.' };
    }

    if (type === 'vitrine:scene-action') {
      if (action === 'back') return { id: state.selections.scene <= 1 ? 's-guide-intro' : 's-capture', scene: Math.max(1, state.selections.scene - 1) };
      if (action === 'start-filming') return { boundary: 'Le guide Web est disponible ; l’ouverture de CameraX reste ANDROID_DEVICE_UNPROVEN.' };
    }

    if (type === 'vitrine:review-action') {
      if (action === 'quit') return { id: 's-sector' };
      if (action === 'retake') return { id: 's-capture' };
      if (action === 'next-scene') return { id: 's-capture', scene: Math.min(4, state.selections.scene + 1) };
      if (action === 'editing') return { id: 's-loading', boundary: 'Le montage réel Media3/OpenGL et sa progression nécessitent Android.' };
    }

    if (type === 'vitrine:result-action') {
      if (action === 'restart') return { id: 's-sector' };
      if (action === 'back') return { id: 's-capture' };
      if (action === 'share' || action === 'save') return { boundary: 'La vidéo vérifiée, FileProvider, MediaStore et le chooser Android ne sont pas exécutés dans ce navigateur.' };
    }
    return null;
  }

  function handleFrameEvent(event) {
    if (event.__lot17InspectionHandled) return;
    event.__lot17InspectionHandled = true;
    if (event.cancelable) event.preventDefault();
    const detail = event.detail && typeof event.detail === 'object' ? event.detail : {};
    markTested(event.type, detail);
    logEvent(event.type, detail);
    const next = resolveFrameEvent(event.type, detail);
    if (!next) return;
    if (next.boundary) {
      boundary(next.boundary);
      if (next.id) loadScreen(next.id, next);
      return;
    }
    loadScreen(next.id, next);
  }

  function logEvent(type, detail = {}) {
    const payload = Object.entries(detail || {}).filter(([key]) => !['answers'].includes(key)).map(([key, value]) => `${key}=${typeof value === 'object' ? '[object]' : value}`).join(' · ');
    state.events.unshift({ time: new Date().toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit', second: '2-digit' }), type, payload });
    state.events = state.events.slice(0, 80);
    $('event-log').innerHTML = state.events.map(event => `<li><span class="event-time">${escapeHtml(event.time)}</span><span class="event-type">${escapeHtml(event.type.replace('vitrine:', ''))}</span><span class="event-detail">${escapeHtml(event.payload || '—')}</span></li>`).join('');
  }

  function renderAudioList() {
    const query = ($('audio-search').value || '').toLowerCase().trim();
    const filter = state.audioFilter;
    const rows = state.audio.filter(item => {
      const status = item.association.association_status;
      const matchesFilter = filter === 'all' || (filter === 'associated' && status === 'declared-and-file-present') || (filter === 'unassociated' && status !== 'declared-and-file-present');
      const haystack = `${item.path} ${item.name} ${item.association.function} ${item.association.screens.join(' ')}`.toLowerCase();
      return matchesFilter && (!query || haystack.includes(query));
    });
    $('audio-counter').textContent = `${rows.length}/${state.audio.length}`;
    $('audio-list').innerHTML = rows.map(item => {
      const associated = item.association.association_status === 'declared-and-file-present';
      const active = $('library-player').dataset.path === item.path;
      return `<article class="audio-row${active ? ' is-selected' : ''}">
        <button class="audio-play" type="button" data-audio-path="${escapeHtml(item.path)}" aria-label="Écouter ${escapeHtml(item.name)}">▶</button>
        <div class="audio-row-main"><strong title="${escapeHtml(item.path)}">${escapeHtml(item.name)}</strong><small>${escapeHtml(item.path)}</small><div class="audio-badges"><span class="mini-badge">${item.duration_seconds.toFixed(2)} s</span><span class="mini-badge">${item.sample_rate_hz} Hz · ${item.channels} ch</span><span class="mini-badge ${associated ? 'good' : 'warn'}">${associated ? escapeHtml(item.association.screens.join(', ')) : 'non associé / à décider'}</span></div></div>
      </article>`;
    }).join('') || '<p class="panel-note">Aucun fichier audio ne correspond au filtre.</p>';
  }

  function playAudio(path) {
    const item = state.audio.find(audio => audio.path === path);
    if (!item) return;
    const player = $('library-player');
    player.dataset.path = item.path;
    player.src = new URL(`../${item.path}`, window.location.href).href;
    player.load();
    $('audio-now-name').textContent = item.name;
    $('audio-now-meta').textContent = `${item.path} · ${item.duration_seconds.toFixed(2)} s · ${item.sample_rate_hz} Hz · ${item.channels} canal${item.channels > 1 ? 'x' : ''}`;
    $('audio-runtime-status').textContent = 'Lecture demandée par le fondateur ; le résultat réel dépend du navigateur.';
    renderAudioList();
    player.play().catch(error => { $('audio-runtime-status').textContent = `Lecture non démarrée automatiquement : ${error.message}`; });
  }

  function renderResources() {
    const resource = state.resources;
    const summary = resource.summary;
    $('resource-counter').textContent = String(resource.static_file_count);
    $('resource-summary').innerHTML = [
      ['Fichiers V17', resource.static_file_count], ['Images/SVG', summary.v17_images], ['MP4', summary.v17_mp4], ['WebM', summary.v17_webm], ['Polices', summary.v17_fonts], ['ZIP packages', summary.package_count]
    ].map(([label, value]) => `<div class="resource-stat"><strong>${value}</strong><span>${label}</span></div>`).join('');
    $('missing-resources').innerHTML = resource.missing_static_references.length
      ? resource.missing_static_references.map(item => `<div class="missing-item"><strong>${escapeHtml(item.source)}</strong><br>${escapeHtml(item.declared)} → ${escapeHtml(item.resolved)}</div>`).join('')
      : '<p class="panel-note">Aucune référence statique manquante détectée.</p>';
    $('package-list').innerHTML = resource.packages.map(pkg => `<div class="package-row"><strong>${escapeHtml(pkg.archive)}</strong><small>${pkg.bytes.toLocaleString('fr-FR')} octets · ${pkg.member_count} membres · ${pkg.audio_members.length} audio · ${pkg.video_members.length} vidéo · ${pkg.font_members.length} polices</small></div>`).join('');
    $('dynamic-resources').innerHTML = resource.dynamic_reference_patterns.slice(0, 60).map(item => `<code>${escapeHtml(item.source)} · ${escapeHtml(item.pattern)}</code>`).join('') || '<span class="panel-note">Aucun motif dynamique.</span>';
  }

  function switchPanel(panel) {
    const panels = { screens: $('screens-panel'), audio: $('audio-panel'), resources: $('resources-panel') };
    Object.entries(panels).forEach(([name, element]) => element.classList.toggle('is-hidden', name !== panel));
    ['screens', 'audio', 'resources'].forEach(name => { const button = $(`tab-${name}`); button.classList.toggle('is-active', name === panel); button.setAttribute('aria-selected', String(name === panel)); });
  }

  function initControls() {
    $('screen-search').addEventListener('input', renderScreenList);
    $('screen-filters').addEventListener('click', event => { const button = event.target.closest('[data-filter]'); if (!button) return; state.activeFilter = button.dataset.filter; document.querySelectorAll('#screen-filters .filter-button').forEach(item => item.classList.toggle('is-active', item === button)); renderScreenList(); });
    $('screen-list').addEventListener('click', event => { const button = event.target.closest('[data-screen-id]'); if (button) loadScreen(button.dataset.screenId); });
    $('audio-search').addEventListener('input', renderAudioList);
    $('audio-filters').addEventListener('click', event => { const button = event.target.closest('[data-audio-filter]'); if (!button) return; state.audioFilter = button.dataset.audioFilter; document.querySelectorAll('#audio-filters .filter-button').forEach(item => item.classList.toggle('is-active', item === button)); renderAudioList(); });
    $('audio-list').addEventListener('click', event => { const button = event.target.closest('[data-audio-path]'); if (button) playAudio(button.dataset.audioPath); });
    $('tab-screens').addEventListener('click', () => switchPanel('screens'));
    $('tab-audio').addEventListener('click', () => switchPanel('audio'));
    $('tab-resources').addEventListener('click', () => switchPanel('resources'));
    $('clear-log').addEventListener('click', () => { state.events = []; $('event-log').innerHTML = ''; });
    $('reset-preview').addEventListener('click', () => { state.tested.clear(); state.testedInteractions.clear(); state.selections = { lang: 'fr', sector: 'commerce', specialty: 'coiffeur', format: 't1', country: 'BJ', scene: 1 }; loadScreen('s-lang'); });
    frame.addEventListener('load', attachFrameListeners);
    $('library-player').addEventListener('error', () => { $('audio-runtime-status').textContent = 'Le navigateur n’a pas pu charger ce fichier audio.'; });
    $('library-player').addEventListener('loadedmetadata', () => { const item = state.audio.find(audio => audio.path === $('library-player').dataset.path); if (item && Number.isFinite($('library-player').duration)) $('audio-runtime-status').textContent = `Métadonnée navigateur : ${$('library-player').duration.toFixed(2)} s · statique : ${item.duration_seconds.toFixed(2)} s`; });
  }

  async function init() {
    try {
      const [catalogResponse, audioResponse, resourceResponse] = await Promise.all([fetch('screen-catalog.json'), fetch('audio-inventory.json'), fetch('resource-inventory.json')]);
      if (!catalogResponse.ok || !audioResponse.ok || !resourceResponse.ok) throw new Error('Les inventaires de revue ne sont pas accessibles.');
      state.catalog = await catalogResponse.json();
      const audioData = await audioResponse.json();
      state.audio = audioData.files;
      state.resources = await resourceResponse.json();
      $('summary-screens').textContent = state.catalog.screens.length;
      $('summary-audio').textContent = state.audio.length;
      $('summary-resources').textContent = state.resources.static_file_count;
      $('summary-missing').textContent = state.resources.missing_static_references.length;
      $('head-short').textContent = `${state.catalog.checkout.slice(0, 8)}…`;
      renderScreenList();
      renderAudioList();
      renderResources();
      initControls();
      loadScreen('s-lang');
      logEvent('inspection:ready', { screens: state.catalog.screens.length, audio: state.audio.length, head: state.catalog.checkout });
    } catch (error) {
      $('active-title').textContent = 'Inventaires indisponibles';
      $('active-route').textContent = error.message;
      $('frame-loading').classList.add('is-hidden');
      logEvent('inspection:error', { message: error.message });
    }
  }

  init();
})();
