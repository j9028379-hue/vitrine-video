#!/usr/bin/env python3
"""Met à jour le mode Lecture du simulateur depuis le dépôt.

Usage : python3 build_play_mode.py [--check]
Chaque étape cite une ligne exacte du code et un branchement de docs/engineering/assembly-wiring-map.json.
Une ligne absente, un branchement inconnu ou un branchement jamais parcouru arrête la mise à jour.
"""
import json, re, sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[4]
PAGE = HERE.parent / 'VITRINE_VIDEO_V17_INTEGRATION_SIMULATOR.html'
MAP = REPO / 'docs/engineering/assembly-wiring-map.json'
APP = 'vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/'
ENG = 'vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/'
WEB = 'vitrine-video-app/src/main/assets/mockup/v17/'
MAIN, BRIDGE, ENGINE = APP + 'MainActivity.kt', WEB + 'android-v17-bridge.js', ENG + 'api/VitrineRenderEngine.kt'
PIPE = ENG + 'export/Media3RenderPipeline.kt'

# id, chapitre, titre, phrase, fichier, ligne exacte, branchements, dessin
STEPS = [
 ('boot', 'e', 'Identité locale', "Au premier démarrage, Android crée deux identités sur le téléphone. Elles ne changent plus et restent séparées du futur compte officiel.", MAIN, 'foundations = LocalFoundations.get(activityFilesDir, appVersionName())', ['SRV-1'], 'ids'),
 ('event', 'e', 'Appui sur un écran', "Le commerçant touche un bouton. La page envoie un événement, et un seul pont l'écoute pour les 29 écrans.", BRIDGE, "addEventListener('vitrine:parcours-action'", ['UI-1', 'SHOP-2'], 'screens'),
 ('native', 'e', 'Passage vers Android', "Le pont appelle Android par un seul objet. Le bouton Retour passe lui aussi par une seule fonction.", MAIN, 'addJavascriptInterface(VitrineJsBridge(), "VitrineAndroid")', ['UI-2', 'UI-4', 'UI-5'], ''),
 ('package', 'e', 'Modèle vérifié', "Le ZIP du modèle est ouvert, puis chaque fichier est comparé à son empreinte avant usage.", ENG + 'pkg/TemplatePackageLoader.kt', 'fun importZip(', ['JSON-1'], 'pkg'),
 ('form', 'e', 'Questions et devise', "Le JSON du modèle donne les questions. La devise se choisit en clair : FCFA par défaut, puis Naira, Cedi, Francs, Shillings, Rand ou Kwacha.", MAIN, 'fun getTemplateFormJson(): String =', ['JSON-2', 'PRICE-1'], 'form'),
 ('answers', 'e', 'Réponses jusqu’au moteur — erreur corrigée', "Le pont lit les réponses directement dans les champs visibles, avec la correspondance des noms du modèle. Les réponses sont gardées au départ de la caméra et contrôlées avant le montage, puis remises au moteur. Avant, l’alerte ne s’effaçait jamais et le moteur recevait du vide.", BRIDGE, 'function answerSnapshot(', ['JSON-2', 'CAM-2'], 'circuit'),
 ('checkpoint', 'e', 'Réponses gardées', "Écran, réponses et scènes sont enregistrés. Après une fermeture, le commerçant reprend au même endroit.", MAIN, 'fun saveUiCheckpoint(stateJson: String) {', ['UI-3'], ''),
 ('camera', 'c', 'Ouverture de la caméra', "« Commencer à filmer » ouvre directement la caméra du téléphone. Aucun serveur n'est appelé.", MAIN, 'private fun processHostCameraRequest(payload: JSONObject) {', ['CAM-1'], 'takes'),
 ('record', 'c', 'Quatre prises', "Une prise par scène. Chacune est gardée dans la création en cours.", APP + 'camera/CameraXSceneRecorder.kt', 'fun startRecording(', ['CAM-1'], 'takes'),
 ('take', 'c', 'Contrôle de la prise', "Durée, image et appartenance à la création sont vérifiées. Une prise refusée se refait seule, sans perdre les autres.", APP + 'camera/CameraXSceneRecorder.kt', 'SceneCaptureValidator.validate(', ['CAM-1'], 'takes'),
 ('prepare', 'm', 'Demande de montage', "La page demande la vidéo avec les réponses et les quatre prises.", MAIN, 'private fun processHostRenderRequest(payload: JSONObject) {', ['CAM-2'], ''),
 ('engine', 'm', 'Entrée du moteur', "Un seul moteur reçoit tout. Il ne contient aucun appel réseau.", MAIN, 'val outcome = engine.renderPackage(', ['CAM-2', 'CAM-3'], ''),
 ('assemble', 'm', 'Réponses réunies', "Une réponse absente ou inconnue est refusée ici, avant tout calcul.", ENGINE, 'val assembled = TemplateJobAssembler.assemble(', ['JSON-2'], 'form'),
 ('rotation', 'm', 'Rotation', "Le téléphone réserve le prochain montage sur 12 et la prochaine musique sur 30. Aucun ne revient avant la fin du cycle.", ENGINE, 'var assignment = rotationCoordinator.reserve(', ['JSON-6'], 'rotation'),
 ('slots', 'm', 'Textes à leur place', "Le montage prêté donne son style. Les mots viennent toujours du modèle choisi. Une réponse marquée « jamais affichée » reste masquée, comme la prestation de Beauté T1.", ENG + 'rotation/AnswerSlotMaps.kt', 'fun apply(montage: TextOverlaySpec, target: TextOverlaySpec?): TextOverlaySpec {', ['JSON-3'], 'texts'),
 ('music', 'm', 'Musique prête', "La musique réservée est vérifiée, puis décodée en son 48 kHz stéréo. Si elle est abîmée, la suivante la remplace.", ENGINE, 'val playable = com.vitrinevideo.engine.rotation.MusicSongFallback.firstPlayable(', ['JSON-6'], 'rotation'),
 ('preflight', 'm', 'Contrôle avant montage', "Espace libre, polices, musique, durée et empreinte des quatre prises : tout est contrôlé avant l'encodage.", ENGINE, 'val preFlight = PreFlightValidator.validate(', ['CAM-2'], ''),
 ('profile', 'm', 'Lecture du téléphone', "Le moteur regarde la mémoire, le processeur et l'encodeur, puis choisit seul le poids de la vidéo.", ENGINE, 'val chosenProfile = RenderProfileSelector.select(device, config.lowRamThresholdMb)', ['ADAPT-1'], 'phone'),
 ('voice', 'm', 'Voix nettoyée', "La voix de chaque prise est nettoyée, puis posée au bon moment.", PIPE, 'UniversalCaptureAudioComposer.writeVoiceWav(', ['CAM-2'], 'audio'),
 ('effects', 'm', 'Images et textes', "Coupes, effets et textes sont dessinés sur le plan validé, en 720 × 1280. Une réponse à la fois, contact à la fin, avec la devise écrite en clair.", PIPE, 'val videoEffects = MontageVideoEffects.build(', ['JSON-4', 'JSON-5', 'PRICE-2'], 'texts'),
 ('ducking', 'm', 'Voix devant, musique derrière', "Quand la voix parle, la musique baisse en douceur. Quand elle se tait, la musique remonte.", ENG + 'audio/AudioDuckingEngine.kt', 'fun processInterleavedPcm16(', ['CAM-2'], 'audio'),
 ('encode', 'm', 'Création du MP4', "Le téléphone fabrique la vidéo. L'image finie est réduite tout à la fin, seulement si le profil le demande.", PIPE, 'transformer.start(composition, tempMp4Out.absolutePath)', ['ADAPT-1', 'CAM-2'], 'phone'),
 ('retry', 'm', 'Nouvel essai plus léger', "Une étape technique a échoué. Le moteur recommence avec un profil plus léger. Le commerçant ne refait rien.", ENG + 'video/RenderProfile.kt', 'val next = profile.lighter', ['ADAPT-1'], 'phone'),
 ('verify', 'm', 'Vidéo contrôlée', "Image, son, taille et durée sont relus dans le fichier. Sinon, la vidéo n'est jamais annoncée prête.", ENGINE, 'PostRenderVerifier.verifyAndBuildReport(', ['CAM-2', 'ADAPT-1'], 'verify'),
 ('commit', 'm', 'Rotation validée', "Montage et musique ne sont cochés qu'après une vidéo contrôlée. Un échec ne consomme rien.", ENGINE, 'rotationCoordinator!!.commitAfterVerifiedRender(', ['JSON-6'], 'rotation'),
 ('preview', 'm', 'Vidéo à regarder', "La vidéo est gardée dans l'espace privé de l'application. Elle se regarde sans Internet.", MAIN, 'sessionManager.onRenderSucceededAndVerified(mp4File, privateLocation)', ['CAM-2', 'CAM-3'], ''),
 ('action', 's', 'Partager ou Enregistrer', "Le commerçant touche un des deux boutons.", MAIN, 'private fun processHostActionRequest(action: String, payload: JSONObject) {', ['UI-2'], ''),
 ('reserve', 's', 'Droit réservé', "Un crédit ou un Pass est réservé, sans être débité. La même vidéo ne compte jamais deux fois.", MAIN, 'val reservation = localTestEntitlements.beginOutput(operationId, sourceVideoId)', ['SHOP-1', 'VOICE-1'], 'credit'),
 ('network', 's', 'Internet vérifié', "Partager et Enregistrer demandent Internet. Filmer, monter et regarder n'en demandent pas.", MAIN, 'if (!hasValidatedNetwork()) { finishOffline(operationId); rejectHostOutput(hostRequest); notifyWebOutputResult("offline"); return }', ['OUT-1'], 'net'),
 ('offline', 's', 'Arrêt propre', "Sans Internet, rien ne part, rien n'est débité et rien n'attend en secret. « Réessayer » ramène à la vidéo.", MAIN, 'private fun finishOffline(operationId: String) {', ['OUT-1'], 'credit'),
 ('readback', 's', 'Copie relue', "La copie de la galerie est relue octet par octet avant de compter le droit.", MAIN, 'check(copied == source.length())', ['OUT-2'], ''),
 ('settle', 's', 'Droit compté une fois', "Le débit arrive seulement après la réussite, une fois par vidéo.", MAIN, 'check(localTestEntitlements.finishOperation(operationId, success = true))', ['OUT-2'], 'credit'),
 ('journal', 'f', 'Journal local', "Le fait est écrit sur le téléphone avec un numéro unique. Aucun nom, prix, numéro ni vidéo n'y entre.", MAIN, ') = foundations.record(eventType, operationId, attributes, dedupeKey) {', ['SRV-2'], 'ids'),
 ('sync', 'f', 'Envoi arrêté ici', "Aucune adresse de serveur n'est branchée. La réponse réelle est NOT_CONFIGURED, et l'événement attend sur le téléphone.", APP + 'foundation/sync/EventSync.kt', 'val remote = transport ?: return SyncReport(SyncStatus.NOT_CONFIGURED)', ['SRV-2'], 'server'),
 ('gate', 'f', 'Futur garde-fou', "Écrit pour remplacer la règle locale plus tard. Il n'est pas branché, donc les deux règles ne se croisent jamais.", APP + 'foundation/output/OutputGate.kt', 'fun interface OutputAuthorizer {', ['OUT-3'], 'server'),
 ('worker', 'f', 'Futur serveur des droits', "Écrit et testé sur ordinateur. La même demande envoyée deux fois donnera la même transaction. Il n'est pas en ligne.", 'vitrine-server/rights-worker/src/rights.mjs', 'export async function reserve(db, { userId, operationId, videoId, output, now }) {', ['SRV-3'], 'server'),
 ('protect', 'v', 'Modèles protégés', "Un ancien outil ne peut plus remplacer un modèle validé.", 'tools/approved_packages.py', 'def refuse_overwrite(', ['CI-2'], ''),
 ('map', 'v', 'Carte relue', "La chaîne GitHub relit la carte avant la compilation. Elle s'arrête si un branchement, une empreinte ou un test diffère.", '.github/workflows/assembly.yml', 'verify_assembly_map.py --ready test', ['CI-1'], ''),
 ('abi', 'v', 'Une seule APK', "La même APK contient les composants des téléphones 32 et 64 bits.", 'vitrine-video-app/build.gradle.kts', 'listOf("arm64-v8a", "armeabi-v7a", "x86_64")', ['ABI-1'], 'phone'),
]
CHAPTERS = {'e': 'Écrans et réponses', 'c': 'Caméra', 'm': 'Montage sur le téléphone', 's': 'Partager et Enregistrer', 'f': 'Fondations du serveur', 'v': "Avant l'APK de test"}


def number(path, pattern):
    found = re.search(pattern, (REPO / path).read_text(encoding='utf-8'))
    if not found:
        raise SystemExit(f'VALEUR ABSENTE {path}: {pattern}')
    return found[1].replace('_', '')


def payload():
    wiring = json.loads(MAP.read_text(encoding='utf-8'))
    links = {x['id']: {'s': x['state'], 't': x['link']} for x in wiring['links']}
    seen, steps = set(), []
    for key, chapter, title, text, path, anchor, wired, view in STEPS:
        lines = (REPO / path).read_text(encoding='utf-8').splitlines()
        at = next((i for i, line in enumerate(lines) if anchor in line), None)
        if at is None:
            raise SystemExit(f'LIGNE ABSENTE {path}: {anchor}')
        if set(wired) - set(links):
            raise SystemExit(f'BRANCHEMENT INCONNU {set(wired) - set(links)}')
        seen |= set(wired)
        block = [line.rstrip() for line in lines[at:at + 4]]
        indent = min(len(x) - len(x.lstrip()) for x in block if x)
        steps.append({'k': key, 'c': chapter, 't': title, 'd': text, 'f': path, 'n': at + 1, 'x': [x[indent:][:170] for x in block], 'l': wired, 'v': view})
    if set(links) - seen:
        raise SystemExit(f'BRANCHEMENT JAMAIS PARCOURU {set(links) - seen}')
    profile, config, verifier = ENG + 'video/RenderProfile.kt', ENG + 'api/EngineConfig.kt', ENG + 'export/PostRenderVerifier.kt'
    top = int(number(config, r'videoBitrateBps: Int = ([\d_]+)'))
    profiles = []
    for name, label in (('NORMAL', 'Normal'), ('LIGHT', 'Léger'), ('ESSENTIAL', 'Essentiel')):
        scale = float(number(profile, name + r'\(([\d.]+),'))
        rate = top if name == 'NORMAL' else int(number(profile, name + r'\([\d.]+, ([\d_]+)\)'))
        profiles.append({'k': name, 't': label, 'w': round(720 * scale / 16) * 16, 'h': round(1280 * scale / 16) * 16, 'r': rate})
    assert 'outputSize' in (REPO / verifier).read_text(encoding='utf-8')
    limits = {'low': int(number(config, r'lowRamThresholdMb: Int = (\d+)')), 'min': int(number(profile, r'VERY_SMALL_RAM_MB = ([\d_]+)L')),
              'cores': int(number(profile, r'processors <= (\d+)')), 'tol': float(number(config, r'durationToleranceSec: Double = ([\d.]+)'))}
    return {'map': wiring['version'], 'chapters': CHAPTERS, 'steps': steps, 'links': links, 'profiles': profiles, 'limits': limits,
            'screens': len(wiring['screens']), 'templates': {t['id']: {'a': t['answers'], 'h': t['never_shown']} for t in wiring['templates']}}


def build(page):
    data = json.dumps(payload(), ensure_ascii=False, separators=(',', ':')).replace('</', '<\\/')
    code = (HERE / 'play/play.js').read_text(encoding='utf-8')
    style = (HERE / 'play/play.css').read_text(encoding='utf-8')
    if re.search(r'</script|</style', code + style, re.I):
        raise SystemExit('BALISE INTERDITE dans play/')
    for tag in ('DATA', 'CODE', 'CSS'):
        page = re.sub(r'(?s)/\*PLAY-%s\*/.*?/\*PLAY-%s-END\*/\n' % (tag, tag), '', page)
    first = "sec('M','Montages et textes'"
    for mark in (first, '</style></head>'):
        if page.count(mark) != 1:
            raise SystemExit(f'REPÈRE ABSENT: {mark}')
    script = f'/*PLAY-DATA*/const PLAY={data};/*PLAY-DATA-END*/\n/*PLAY-CODE*/{code}/*PLAY-CODE-END*/\n'
    page = page.replace(first, script + first)
    page = page.replace('</style></head>', f'/*PLAY-CSS*/{style}/*PLAY-CSS-END*/\n</style></head>')
    return page.replace("location.hash.slice(1)||'P'", "location.hash.slice(1)||'L'")


if __name__ == '__main__':
    old = PAGE.read_text(encoding='utf-8')
    new = build(old)
    if '--check' in sys.argv:
        if new != old:
            raise SystemExit('MODE LECTURE PAS À JOUR : lancer build_play_mode.py')
    else:
        PAGE.write_text(new, encoding='utf-8')
    print(f'MODE LECTURE : PASS, {len(STEPS)} étapes, {len(payload()["links"])} branchements')
