#!/usr/bin/env python3
"""Garde-fou vision : chaque contrôle ci-dessous existe parce qu'une erreur réelle
a été rapportée au téléphone par le fondateur (voir docs/engineering/
GARDE_FOU_VISION_ANTI_ERREUR_FR.md, registre E-01..E-17).

Ce script tourne dans la vérification officielle (gate_commands de
assembly-wiring-map.json) : en local ET dans chaque assemblage GitHub.
Un échec bloque l'assemblage AVANT compilation.

Règle permanente : toute nouvelle erreur rapportée sur téléphone reçoit
d'abord une entrée au registre + un contrôle ici, et seulement ensuite
une correction déclarée terminée.
"""
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
FAILURES = []
CHECKS = 0


def read(rel):
    p = ROOT / rel
    return p.read_text(encoding="utf-8", errors="ignore") if p.is_file() else ""


def check(code, label, ok):
    global CHECKS
    CHECKS += 1
    if not ok:
        FAILURES.append(f"{code} {label}")
        print(f"FAIL {code} {label}")
    else:
        print(f"PASS {code} {label}")


MA = read("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt")
BR = read("vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js")
HANDLER = read("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt")
TOUCH_CSS = read("vitrine-video-app/src/main/assets/mockup/v17/assets/touch.css")
TOUCH_JS = read("vitrine-video-app/src/main/assets/mockup/v17/assets/touch.js")
ENG = read("vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt")
ROT = read("vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/RenderRotationCoordinator.kt")
PRODUCT = ROOT / "vitrine-video-app/src/main/assets/mockup/v17"

# E-01 Photos de présentation absentes de l'APK (retour test-d6bdd01) :
# l'exclusion Gradle visait trop large ; les 5 photos ouvertes par presentation.js
# doivent exister dans le livré (REQUIRED_ASSETS de verify_assembly_map.py fait foi pour l'APK).
for name in ("commerce", "coiffeur", "coiffeuse", "estheticienne", "restauration"):
    p = PRODUCT / "presentations/assets" / f"{name}.webp"
    check("E-01", f"photo de présentation livrée: {name}.webp", p.is_file() and p.stat().st_size > 0)

# E-03 Progression « — % » figée (retour test-d6bdd01) : le natif émet 0 % dès
# l'acceptation et le pont refuse toute valeur qui recule.
check("E-03", "le natif émet 0 % dès l'acceptation du montage",
      "sendHostRenderProgress(requestId, 0)" in MA)
check("E-03", "le pont garde une progression monotone (currentProgress)",
      "currentProgress" in BR)

# E-04 « Cette vidéo ne peut pas être ouverte » (retour test-d6bdd01) :
# la vidéo utilisateur est servie en HTTPS local (localmedia), jamais en content:// au <video>.
check("E-04", "route localmedia HTTPS local présente (AssetWebViewClient)",
      "LOCAL_MEDIA_PREFIX" in HANDLER)
check("E-04", "webVideoUri natif présent et utilisé pour l'aperçu",
      "private fun webVideoUri" in MA and "webVideoUri(mp4File)" in MA)

# E-05 Boutons d'essai/réessai de montage laissés visibles (d6bdd01, §26, §28, passe 2).
check("E-05", "aucun « Refaire un montage » dans le pont livré", "Refaire un montage" not in BR)
check("E-05", "aucun « Réessayer le montage » côté natif", "Réessayer le montage" not in MA)
check("E-05", "aucune action interne de réessai montage (render-retry/requestRenderRetry)",
      "render-retry" not in BR and "requestRenderRetry" not in BR)

# E-06 « Passer au montage » sans effet (retour test-d020f69, §27) :
# mode forcé côté pont + garde-fou natif 1,5 s + acquittements au Web.
check("E-06", "pont: mode forcé explicite (force === true)", "force === true" in BR)
check("E-06", "natif: garde-fou de relance si la page ne démarre rien (1,5 s)",
      "Web render request did not start" in MA)
check("E-06", "acquittements Web avec réessais (dispatchWebCallback/showFinalResultWithRetry)",
      "dispatchWebCallback" in MA and "showFinalResultWithRetry" in MA)

# E-07 Haut d'écran qui « traverse » (retour test-d020f69, §27) :
# vraie bande blanche liée à l'en-tête collant, pas une ombre portée.
check("E-07", "bande haute = surface réelle header::before (touch.css)", "header::before" in TOUCH_CSS)
check("E-07", "en-tête verrouillé relative pour ne pas doubler la marge haute",
      "html.vv-fit-locked body >" in TOUCH_CSS and "position:relative;top:auto" in TOUCH_CSS)

# E-08 Écrans qui défilent alors qu'ils tiennent (§27) : verrou fit-lock mesuré.
check("E-08", "fit-lock présent en JS et en CSS (vv-fit-locked)",
      "vv-fit-locked" in TOUCH_JS and "vv-fit-locked" in TOUCH_CSS)
check("E-08", "fit-lock mesure le débordement sans overflow:hidden",
      "if (wasLocked) de.classList.remove('vv-fit-locked')" in TOUCH_JS
      and "de.scrollHeight - de.clientHeight" in TOUCH_JS)
check("E-08", "barres audio invisibles mais conservant leur place",
      ".actions .listen-playbar[hidden]" in TOUCH_CSS
      and ".vv-presentation .vv-playbar[hidden]" in TOUCH_CSS
      and "visibility:hidden" in TOUCH_CSS)

# E-09 Sélection bleue au toucher audio (§27).
check("E-09", "::selection neutralisée (touch.css)", "::selection" in TOUCH_CSS)
check("E-09", "règles ::selection et ::-moz-selection indépendantes",
      bool(re.search(r"html \*::selection\s*\{", TOUCH_CSS))
      and bool(re.search(r"html \*::-moz-selection\s*\{", TOUCH_CSS))
      and not re.search(r"html \*::selection\s*,\s*html \*::-moz-selection", TOUCH_CSS))
check("E-09", "tous les descendants des barres audio sans sélection tactile",
      ".listen-playbar *,.vv-playbar *" in TOUCH_CSS)

# E-10 Processus de rendu WebView tué sur émulateur limité (Essai 7c→7d).
check("E-10", "onRenderProcessGone + recréation du WebView",
      "onRenderProcessGone" in HANDLER + MA and "recreateWebView" in MA)

# E-12 Sélecteur de test instrumenté périmé (Essai 7→7b, .intro-space supprimé au §22).
tests = "\n".join(p.read_text(encoding="utf-8", errors="ignore")
                   for p in (ROOT / "vitrine-video-app/src/androidTest").rglob("*.kt"))
check("E-12", "tests instrumentés: .intro-space absent, .welcome-art présent",
      "intro-space" not in tests and ".welcome-art" in tests)

# E-13 Petit texte natif (§25 : plus rien sous 16sp côté natif ; le Web se mesure au navigateur).
# Angle mort trouvé par l'audit pré-go du 25/12 : l'ancienne regex ne voyait pas la forme
# `textSize = 15f`. Sont exemptés uniquement les blocs de l'overlay caméra natif (variables
# cam*) — décision fondateur : écrans caméra natifs et leur police Poppins intacts.
def _small_native_texts():
    bad = []
    lines = MA.splitlines()
    for i, line in enumerate(lines):
        m = re.search(r"(?:textSize|setTextSize)\s*(?:\(|=)\s*(\d+(?:\.\d+)?)\s*f", line)
        if not m or float(m.group(1)) >= 16:
            continue
        owner = ""
        for j in range(i, max(-1, i - 8), -1):
            found = re.search(r"(\w+)\s*=\s*(?:TextView|Button)\(this\)", lines[j])
            if found:
                owner = found.group(1)
                break
        if not owner.startswith("cam"):
            bad.append(f"L{i + 1}:{m.group(1)}({owner or '?'})")
    return bad
check("E-13", "aucun textSize natif < 16 hors overlay caméra natif exempté (cam*)", not _small_native_texts())

# E-15 Alertes inventées « prise trop courte » retirées (passe 3) : retour silencieux au guide.
check("E-15", "aucune alerte « trop courte » pour le commerçant", "trop courte" not in MA)
check("E-15", "reprise sans les mots échec/réessai (« On reprend ton parcours »)",
      "On reprend ton parcours" in MA)

# E-16 RÈGLE FONDATEUR (corrigée le 25/12 après cf72100) : sans Internet validée,
# ni Enregistrer ni Partager ne démarre. Le serveur prendra le contrôle plus tard ;
# cette partie ne se modifie plus. Crédit vérifié AVANT le réseau, dans les deux fonctions.
GATE = 'if (!hasValidatedNetwork()) { finishOffline(operationId); rejectHostOutput(hostRequest); notifyWebOutputResult("offline"); return }'
check("E-16", "verrou Internet présent dans Enregistrer ET Partager (2 occurrences)", MA.count(GATE) == 2)
check("E-16", "finishOffline défini (libère la réservation, zéro débit)", "private fun finishOffline" in MA)
for fn in ("requestVideoSaveForHost", "requestVideoShareForHost"):
    seg = MA[MA.find(f"private fun {fn}"):]
    nc = seg.find('reservation.status == "no_credit"')
    nv = seg.find("if (!hasValidatedNetwork())")
    check("E-16", f"{fn}: contrôle crédit avant contrôle réseau", 0 <= nc < nv)

# E-17 [skip ci] dans le commit de déclenchement annule le run visé (note test-d6bdd01).
req = ROOT / ".github/ASSEMBLY_REQUEST"
check("E-17", ".github/ASSEMBLY_REQUEST présent et non vide (déclenchement par ce fichier seul)",
      req.is_file() and bool(req.read_text(encoding="utf-8", errors="ignore").strip()))

# E-18 Première arrivée du commerçant = enregistrement local precis, pris une seule fois
# par le serveur plus tard, telephone reconnaissable apres reinstallation (decision fondateur
# 25/12) : l'app lit l'identifiant Android par app, n'en garde que le SHA-256 dans
# identity.json avec les deux identites locales. Le brut ne quitte jamais le telephone.
check("E-18", "MainActivity lit l'identifiant Android et le hache via DeviceMark",
      "Settings.Secure.ANDROID_ID" in MA and "DeviceMark.of(" in MA)
check("E-18", "identity.json persiste device_mark (LocalIdentityStore)",
      '.put("device_mark", value.deviceMark' in read(
          "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/foundation/identity/LocalIdentityStore.kt"))
check("E-18", "DeviceMark = SHA-256 sale (le brut n'est ni stocke ni envoye)",
      "SHA-256" in read("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/foundation/identity/DeviceMark.kt"))

# E-19 Preuve moteur ordonnee par le fondateur (25/12) : les 4 videos de la maquette
# (parcours Beaute Coiffeur T1) sont dans le depot comme fixtures, le harnais instrumente
# appelle le vrai moteur 12 fois, et le job device recupere les variances dans l'artefact.
_fixtures = ROOT / "vitrine-video-app/src/androidTest/assets/engine-proof/beaute-t1"
check("E-19", "les 4 videos fixtures de la preuve moteur sont dans le depot",
      all((_fixtures / f"S{i}.mp4").is_file() and (_fixtures / f"S{i}.mp4").stat().st_size > 0 for i in range(1, 5)))
_harness = read("vitrine-video-app/src/androidTest/kotlin/com/vitrinevideo/app/EngineProofInstrumentedTest.kt")
check("E-19", "harnais: vrai moteur (renderPackage) appele pour les variances 1..12",
      "renderPackage(" in _harness and "1..12" in _harness)
_device = read("tools/run_assembly_device_tests.sh")
check("E-19", "job device: classe moteur lancee et variances recuperees dans l'artefact",
      "EngineProofInstrumentedTest" in _device and "engine-proof" in _device)

# E-20 Voix livrées dans l'APK, chargées directement (bug voix « Écouter ») : WebView rejette
# un 206 valide pour les mp3 bundlés (mesuré appareil, commits 7fa7daf/92de205) -> le commerçant
# voyait "La voix n'a pas pu être chargée." Les voix .mp3 sont TOUJOURS servies complètes (200),
# jamais en 206 ; seul le vidéo (.mp4/.webm) garde les ranges. Aucun contournement par clip.
_handler = read("vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt")
check("E-20", "voix mp3: jamais de 206 (ranges réservés au vidéo dans le builder)",
      "val supportsByteRanges = isVideo" in _handler)
check("E-20", "voix mp3: plus de contournement limité au seul guide scène 1",
      "if (isSceneOneGuide) null else rangeHeader" not in _handler)
_voice_test = read("vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/GuideAudioAndAssetTest.kt")
check("E-20", "test: une voix demandée en Range reçoit le clip complet 200, jamais 206/416",
      "assetResponseBuilder_servesMp3VoicesCompleteNever206" in _voice_test)

# Hors-parcours : pages et dossiers atteints par aucun bouton ne sont pas livrés (passe 3).
for rel in ("inspection", "suite/exemple-questions-orange.html", "scenes/index.html", "previsualisation/index.html"):
    check("HORS-PARCOURS", f"non livré: {rel}", not (PRODUCT / rel).exists())

# Vision moteur : rotation séparée par gabarit + vérification du MP4 avant commit.
check("MOTEUR", "rotation montage réservée par gabarit cible", "targetTemplateId" in ROT and "reserveMontage" in ROT)
check("MOTEUR", "rotation musique séparée par gabarit", "reserveMusic" in ROT)
v = ENG.find("verifyAndBuildReport")
c = ENG.find("commitAfterVerifiedRender")
check("MOTEUR", "MP4 vérifié AVANT le commit de rotation", 0 < v < c)

print()
print(f"VISION GUARDRAILS: {CHECKS - len(FAILURES)}/{CHECKS} PASS")

# E-14 Honnêteté obligatoire : liste ce qui n'est PAS prouvé sur téléphone réel.
# Informationnel (exit inchangé) : chaque annonce « terminé » doit recopier cette liste.
try:
    plan = json.loads(read("docs/engineering/assembly-wiring-map.json"))
    unproven = [l.get("id") for l in plan.get("links", []) if l.get("state") == "WIRED_DEVICE_PROOF_MISSING"]
    print(f"NON PROUVÉ SUR TÉLÉPHONE RÉEL ({len(unproven)} liens): {', '.join(unproven)}")
    print("Toute annonce de fin doit citer cette liste ; aucun « au point » sans preuve téléphone.")
except Exception as exc:  # la carte est vérifiée par verify_assembly_map.py ; ici on signale sans bloquer
    print(f"NON PROUVÉ: liste illisible ({exc})")

sys.exit(1 if FAILURES else 0)
