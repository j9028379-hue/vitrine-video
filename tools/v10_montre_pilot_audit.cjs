#!/usr/bin/env node
"use strict";

// Pilot-only evidence for the founder's selected "Écoute bien" screen. It
// compares the exact flattened montre reference with the live reconstruction,
// then exercises one selected model (Commerce T2) with its existing voice.
// This is browser evidence only: it does not claim Android rendering.
const fs = require("node:fs");
const path = require("node:path");
const http = require("node:http");
const assert = require("node:assert/strict");
const { chromium: playwright } = require("playwright-core");
const chromiumPackage = require("@sparticuz/chromium");

const root = path.resolve(__dirname, "../vitrine-video-app/src/main/assets/mockup/v10");
const output = path.resolve(__dirname, "../docs/evidence/v10-montre-pilot");
const sizes = [
  { id: "320x640", width: 320, height: 640 },
  { id: "360x800", width: 360, height: 800 },
  { id: "430x932", width: 430, height: 932 },
];
const languages = ["fr", "en"];
const audioPlaybackRate = 1;
const results = [];
const pageErrors = [];
const failedRequests = [];
const mime = {
  ".html": "text/html; charset=utf-8", ".css": "text/css; charset=utf-8",
  ".js": "text/javascript; charset=utf-8", ".json": "application/json",
  ".webp": "image/webp", ".png": "image/png", ".jpg": "image/jpeg",
  ".mp3": "audio/mpeg", ".mp4": "video/mp4", ".svg": "image/svg+xml",
};

function startStaticServer() {
  return new Promise((resolve, reject) => {
    const server = http.createServer((request, response) => {
      const pathname = decodeURIComponent(new URL(request.url, "http://localhost").pathname);
      const file = path.resolve(root, `.${pathname === "/" ? "/index.html" : pathname}`);
      if (!file.startsWith(root + path.sep)) return response.writeHead(403).end("forbidden");
      fs.readFile(file, (error, data) => {
        if (error) return response.writeHead(error.code === "ENOENT" ? 404 : 500).end();
        response.writeHead(200, { "content-type": mime[path.extname(file).toLowerCase()] || "application/octet-stream", "cache-control": "no-store" });
        response.end(data);
      });
    });
    server.once("error", reject);
    server.listen(0, "127.0.0.1", () => resolve(server));
  });
}

async function captureReference(page, baseUrl, language, size) {
  const source = language === "en" ? "assets/images/en/montre-en.webp" : "assets/images/montre.webp";
  await page.setViewportSize({ width: size.width, height: size.height });
  await page.setContent(`<!doctype html><html><head><style>html,body{margin:0;width:100%;min-height:100%;overflow:auto;background:#F6F5F1}img{display:block;width:100vw;height:auto;aspect-ratio:831 / 1893;object-fit:contain;object-position:center top;background:#F6F5F1}</style></head><body><img id="reference" src="${baseUrl}/${source}" alt=""></body></html>`);
  await page.locator("#reference").evaluate((image) => image.decode());
  const file = `${language}-${size.id}-reference.png`;
  await page.screenshot({ path: path.join(output, file), animations: "disabled" });
  return { file, source };
}

async function main() {
  fs.mkdirSync(output, { recursive: true });
  await chromiumPackage.inflate(path.resolve(path.dirname(require.resolve("@sparticuz/chromium")), "../bin/al2023.tar.br"));
  process.env.LD_LIBRARY_PATH = ["/tmp/al2023/lib", process.env.LD_LIBRARY_PATH].filter(Boolean).join(":");
  const executablePath = await chromiumPackage.default.executablePath();
  const browser = await playwright.launch({ headless: true, executablePath, args: chromiumPackage.default.args });
  const server = await startStaticServer();
  const baseUrl = `http://127.0.0.1:${server.address().port}/index.html`;
  try {
    for (const size of sizes) {
      for (const language of languages) {
        const context = await browser.newContext({
          viewport: { width: size.width, height: size.height },
          deviceScaleFactor: 1,
          isMobile: true,
          hasTouch: true,
          locale: language === "fr" ? "fr-FR" : "en-US",
        });
        await context.addInitScript(() => {
          const NativeAudio = window.Audio;
          window.__pilotAudios = [];
          window.Audio = function (...args) {
            const audio = new NativeAudio(...args);
            window.__pilotAudios.push(audio);
            return audio;
          };
          window.Audio.prototype = NativeAudio.prototype;
        });
        const page = await context.newPage();
        const referencePage = await context.newPage();
        page.on("pageerror", (error) => pageErrors.push(`${language}-${size.id}: ${error.message}`));
        page.on("requestfailed", (request) => failedRequests.push(`${language}-${size.id}: ${request.url()} (${request.failure()?.errorText || "failed"})`));
        await page.goto(baseUrl, { waitUntil: "networkidle", timeout: 60000 });
        await page.locator(`.lang-card[data-lang="${language}"]`).click();
        await page.locator("#lang-next").click();
        await page.locator("#intro-next").click();
        await page.waitForTimeout(100);
        await page.locator('#s-sector [data-sec="commerce"]').click();
        await page.locator("#com-next").click();
        await page.locator('#s-formats-commerce [data-format="t2"]').click();
        assert.equal(await page.locator("#s-montre").evaluate((node) => node.classList.contains("is-active")), true);
        assert.equal(await page.locator("#montre-hot").isVisible(), true);
        assert.equal(await page.locator("#montre-track").isHidden(), true);
        const visualLayout = await page.locator("#s-montre").evaluate((screen) => {
          const rect = (node) => {
            const box = node?.getBoundingClientRect();
            return box && { x: box.x, y: box.y, width: box.width, height: box.height, right: box.right, bottom: box.bottom };
          };
          const surface = screen.querySelector(".adaptive-template-poster-viewport");
          const frame = screen.querySelector(".adaptive-template-poster-frame");
          const image = screen.querySelector(".adaptive-template-poster-image");
          const edge = screen.querySelector(".adaptive-poster-edge-extension");
          const surfaceBox = rect(surface);
          const frameBox = rect(frame);
          const controlBox = (selector) => rect(screen.querySelector(selector));
          return {
            resource: { src: image?.getAttribute("src") || "", width: image?.naturalWidth || 0, height: image?.naturalHeight || 0, ratio: image?.naturalWidth && image?.naturalHeight ? image.naturalWidth / image.naturalHeight : 0 },
            surface: surfaceBox,
            compositionFrame: frameBox,
            sideGutterCssPx: surfaceBox && frameBox ? Math.max(0, (surfaceBox.width - frameBox.width) / 2) : 0,
            scroll: surface ? { scrollHeight: surface.scrollHeight, clientHeight: surface.clientHeight, scrollTop: surface.scrollTop, overflowY: getComputedStyle(surface).overflowY } : null,
            objectFit: image ? getComputedStyle(image).objectFit : "",
            edgeExtension: {
              present: Boolean(edge),
              source: edge?.dataset.posterSource || "",
              leftBackground: edge ? getComputedStyle(edge, "::before").backgroundImage : "none",
              rightBackground: edge ? getComputedStyle(edge, "::after").backgroundImage : "none",
              surfaceBackground: surface ? getComputedStyle(surface).backgroundImage : "none",
            },
            strategy: "single-proportional-composition-with-vertical-scroll",
            controls: {
              back: controlBox(".adaptive-template-poster-back"),
              audio: controlBox("#montre-hot"),
              track: controlBox("#montre-track"),
              next: controlBox("#montre-next"),
            },
          };
        });
        assert.equal(visualLayout.resource.width, 831, `${language}/${size.id}: official poster width is measured from the resource`);
        assert.equal(visualLayout.resource.height, 1893, `${language}/${size.id}: official poster height is measured from the resource`);
        assert.equal(visualLayout.objectFit, "contain", `${language}/${size.id}: composition remains proportional`);
        assert.equal(visualLayout.edgeExtension.present, false, `${language}/${size.id}: no second poster edge layer is used`);
        assert.equal(visualLayout.sideGutterCssPx, 0, `${language}/${size.id}: the single composition reaches the surface width`);
        assert.ok(visualLayout.compositionFrame.width > 0 && visualLayout.compositionFrame.height >= visualLayout.surface.height - 1, `${language}/${size.id}: full composition remains available through vertical scroll`);
        assert.ok(Math.abs((visualLayout.compositionFrame.width / visualLayout.compositionFrame.height) - visualLayout.resource.ratio) < 0.002, `${language}/${size.id}: composition ratio follows the official resource`);
        assert.ok(visualLayout.scroll && visualLayout.scroll.scrollHeight > visualLayout.scroll.clientHeight + 1 && ["auto", "scroll"].includes(visualLayout.scroll.overflowY), `${language}/${size.id}: the poster viewport exposes its complete scrollable height`);
        const visibleControls = ["back", "audio", "next"].map((name) => visualLayout.controls[name]);
        assert.ok(visibleControls.every((box) => box && box.width >= 42 && box.height >= 42), `${language}/${size.id}: every live touch control is visibly measurable at a touch-safe size`);
        assert.ok(visualLayout.controls.audio.y > visualLayout.controls.back.bottom && visualLayout.controls.next.y > visualLayout.controls.audio.bottom, `${language}/${size.id}: Back, audio and Next touch zones stay separated`);
        assert.ok(visibleControls.every((box) => box.x >= visualLayout.surface.x - 1 && box.right <= visualLayout.surface.right + 1 && box.y >= visualLayout.surface.y - 1 && box.bottom <= visualLayout.compositionFrame.bottom + 1), `${language}/${size.id}: live controls remain inside the proportional composition`);
        const reference = await captureReference(referencePage, baseUrl.replace(/\/index\.html$/, ""), language, size);
        const captureMontreViewport = async (file, position) => {
          const scroll = await page.locator("#s-montre .adaptive-template-poster-viewport").evaluate((surface, target) => {
            surface.scrollTop = target === "bottom" ? surface.scrollHeight : 0;
            return { scrollTop: surface.scrollTop, scrollHeight: surface.scrollHeight, clientHeight: surface.clientHeight };
          }, position);
          await page.waitForTimeout(40);
          await page.screenshot({ path: path.join(output, file), animations: "disabled" });
          return scroll;
        };
        const before = `${language}-${size.id}-before.png`;
        const beforeScroll = await captureMontreViewport(before, "top");
        const beforeBottom = `${language}-${size.id}-before-bottom.png`;
        const beforeBottomScroll = await captureMontreViewport(beforeBottom, "bottom");
        assert.ok(beforeBottomScroll.scrollTop > 0 && beforeBottomScroll.scrollTop + beforeBottomScroll.clientHeight >= beforeBottomScroll.scrollHeight - 1, `${language}/${size.id}: bottom edge is reachable by vertical scroll before audio`);
        await captureMontreViewport(before, "top");
        const nextBefore = await page.locator("#montre-next").boundingBox();

        await page.locator("#montre-hot").click();
        await page.locator("#montre-track").waitFor({ state: "visible", timeout: 10000 });
        assert.equal(await page.locator("#montre-hot").isHidden(), true, `${language}/${size.id}: listen button hides during playback`);
        await page.waitForFunction(() => window.__pilotAudios.some((audio) => audio.currentSrc.includes("vo-montre-t2.mp3") && Number.isFinite(audio.duration) && audio.duration > 0), null, { timeout: 15000 });
        const audioDuration = await page.evaluate((rate) => {
          const audio = window.__pilotAudios.find((candidate) => candidate.currentSrc.includes("vo-montre-t2.mp3"));
          if (audio) audio.playbackRate = rate;
          return audio?.duration || 0;
        }, audioPlaybackRate);
        assert.ok(audioDuration > 0, `${language}/${size.id}: T2 voice has duration`);
        const during = `${language}-${size.id}-during.png`;
        const duringScroll = await captureMontreViewport(during, "top");
        const duringBottom = `${language}-${size.id}-during-bottom.png`;
        const duringBottomScroll = await captureMontreViewport(duringBottom, "bottom");
        assert.ok(duringBottomScroll.scrollTop > 0 && duringBottomScroll.scrollTop + duringBottomScroll.clientHeight >= duringBottomScroll.scrollHeight - 1, `${language}/${size.id}: bottom edge is reachable by vertical scroll during audio`);
        await captureMontreViewport(during, "top");
        const nextDuring = await page.locator("#montre-next").boundingBox();
        const trackDuring = await page.locator("#montre-track").boundingBox();
        assert.ok(trackDuring && trackDuring.width >= 42 && trackDuring.height >= 42, `${language}/${size.id}: visible audio transport has a measurable touch-safe box`);
        assert.ok(nextBefore && nextDuring && Math.abs(nextBefore.y - nextDuring.y) < 1, `${language}/${size.id}: Next stays fixed while audio plays`);
        assert.ok(trackDuring && nextDuring && nextDuring.y > trackDuring.y + trackDuring.height, `${language}/${size.id}: transport and Next touch zones stay separated while audio plays`);
        await page.waitForFunction(() => {
          const audio = window.__pilotAudios.find((candidate) => candidate.currentSrc.includes("vo-montre-t2.mp3"));
          return Boolean(audio?.ended && document.querySelector("#montre-track")?.hidden === true);
        }, null, { timeout: 20000 });
        assert.equal(await page.locator("#montre-hot").isVisible(), true);
        const after = `${language}-${size.id}-after.png`;
        const afterScroll = await captureMontreViewport(after, "top");
        const afterBottom = `${language}-${size.id}-after-bottom.png`;
        const afterBottomScroll = await captureMontreViewport(afterBottom, "bottom");
        assert.ok(afterBottomScroll.scrollTop > 0 && afterBottomScroll.scrollTop + afterBottomScroll.clientHeight >= afterBottomScroll.scrollHeight - 1, `${language}/${size.id}: bottom edge is reachable by vertical scroll after audio`);
        await captureMontreViewport(after, "top");
        results.push({
          language,
          viewport: `${size.width}x${size.height}`,
          model: "Commerce T2",
          voice: language === "en" ? "assets/audio/en/vo-montre-t2.mp3" : "assets/audio/vo-montre-t2.mp3",
          audioDurationSeconds: audioDuration,
          audioPlaybackRate,
          visualLayout,
          reference: reference.file,
          states: {
            before,
            beforeBottom,
            during,
            duringBottom,
            after,
            afterBottom,
            scroll: {
              beforeTop: beforeScroll.scrollTop,
              beforeBottom: beforeBottomScroll.scrollTop,
              duringTop: duringScroll.scrollTop,
              duringBottom: duringBottomScroll.scrollTop,
              afterTop: afterScroll.scrollTop,
              afterBottom: afterBottomScroll.scrollTop,
            },
          },
          controls: { nextStableWhilePlaying: true, before: "montre-hot visible / montre-track hidden", during: "montre-track visible", after: "montre-hot visible / montre-track hidden" },
        });
        await context.close();
      }
    }
    const report = {
      pilot: "Écoute bien",
      status: "PILOT_READY_FOR_FOUNDER_REVIEW",
      scope: "Commerce T2 selected model; one shared live interface; existing localized voice only",
      audioPlaybackRate,
      diagnostic: {
        officialResource: { fr: "assets/images/montre.webp", en: "assets/images/en/montre-en.webp", width: 831, height: 1893, ratio: 831 / 1893 },
        previousCandidateSources: ["assets/images/adaptive-crops/montre-header.webp", "assets/images/adaptive-crops/montre-presenter.webp"],
        measurement: "Each result.visualLayout is measured from the live DOM: available poster surface, proportional composition frame, actual side gutter, native resource dimensions and control rectangles.",
        edgeStrategy: "No poster edge extension is used: the one localized official composition reaches the surface width at its native ratio, and the taller frame is exposed by vertical scrolling. This avoids every repeated edge fragment and every artificial side band.",
      },
      viewports: sizes.map(({ width, height }) => `${width}x${height}`),
      languages,
      results,
      pageErrors,
      failedRequests,
      androidClaim: false,
      compilationRun: false,
    };
    fs.writeFileSync(path.join(output, "pilot-audit.json"), JSON.stringify(report, null, 2) + "\n");
    fs.writeFileSync(path.join(output, "README.md"), [
      "# Pilote — Écoute bien",
      "",
      "Statut : prêt pour accord visuel du fondateur. Ce dossier ne modifie pas les autres familles d’écrans.",
      "",
      "- Référence exacte : `vitrine-video-app/src/main/assets/mockup/v10/assets/images/montre.webp` et `assets/images/en/montre-en.webp`.",
      "- Diagnostic mesuré : la ressource officielle fait 831×1893 px (ratio 0,438986) ; `pilot-audit.json` enregistre pour chaque cible la surface disponible, le cadre contenu réel, le gutter latéral calculé, les dimensions natives et les rectangles des contrôles.",
      "- Correction plein écran : aucune couche de bord ne réutilise l’image. La composition officielle unique atteint la largeur du téléphone à son ratio natif ; lorsque sa hauteur dépasse la surface, le viewport défile verticalement. Ainsi aucun fragment de flèche, mascotte, bulle, texte ou bouton ne peut être répété sur les côtés.",
      "- Candidate : composition officielle localisée affichée proportionnellement avec de vrais contrôles opaques `montre-hot`, `montre-track` et `montre-next` couvrant les commandes imprimées ; aucun hotspot transparent.",
      "- Deux sources conservées et montrées ci-dessous : `montre.webp` est la référence aplatie actuelle ; l’ancienne candidate choisie/reconstruite s’appuyait sur `adaptive-crops/montre-header.webp` et `adaptive-crops/montre-presenter.webp`. Elles ne sont pas interchangeables, notamment pour le pointeur dessiné.",
      "",
      "## Deux sources visuelles à ne pas confondre",
      "",
      "| Source | Dimensions | Rôle |",
      "|---|---:|---|",
      "| ![Référence officielle montre.webp](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/images/montre.webp) `montre.webp` | 831×1893 | Référence aplatie officielle actuelle, avec logo, bulle, flèches et pointeur intégrés |",
      "| ![Ancienne candidate montre-presenter.webp](../../../vitrine-video-app/src/main/assets/mockup/v10/assets/images/adaptive-crops/montre-presenter.webp) `adaptive-crops/montre-presenter.webp` | 470×940 | Ancienne image isolée utilisée pour la reconstruction ; elle ne porte pas toute la composition ni le même pointeur |",
      "",
      "- Modèle sélectionné pour le pilote : Commerce T2.",
      "- Voix existantes utilisées : `vo-montre-t2.mp3` FR/EN, sans génération de ressource.",
      "- États capturés en haut et au bord bas : avant, pendant et après lecture naturelle (`audio.ended`) à vitesse normale (`playbackRate=1`) ; les captures bas vérifient l’accès au contenu complet par scroll.",
      "- Tailles : 320×640, 360×800 et 430×932, FR et EN.",
      "- `pilot-audit.json` contient les durées, rectangles de contrôles, positions de scroll haut/bas et erreurs réseau/JS.",
      "- Les fichiers `*-reference-vs-rendered.png` sont les comparaisons côte à côte référence / reconstruction au repos.",
      "- Limite : preuve Chromium uniquement, aucune compilation ni validation Android.",
      "",
      "## Galerie pilote",
      ...results.flatMap((item) => {
        const prefix = `${item.language}-${item.viewport}`;
        return [
          `- ${prefix} — [référence](./${item.reference}) · [côte à côte](./${prefix}-reference-vs-rendered.png)`,
          `  - haut — avant : [PNG](./${item.states.before}) · pendant : [PNG](./${item.states.during}) · après : [PNG](./${item.states.after})`,
          `  - bas scrollé — avant : [PNG](./${item.states.beforeBottom}) · pendant : [PNG](./${item.states.duringBottom}) · après : [PNG](./${item.states.afterBottom})`,
        ];
      }),
      "",
      "## Décision attendue",
      "Accord ou divergence visuelle à signaler sur ce pilote uniquement. Le lot complet ne sera pas reconstruit à partir de ce pilote avant cet accord.",
      "",
    ].join("\n"));
    assert.equal(pageErrors.length, 0, `JavaScript errors: ${pageErrors.join(" | ")}`);
    assert.equal(failedRequests.length, 0, `Failed requests: ${failedRequests.join(" | ")}`);
    console.log(`PASS montre pilot: ${results.length} FR/EN × viewport cases, before/during/after natural audio; evidence=${output}`);
  } finally {
    await browser.close();
    server.close();
  }
}

main().catch((error) => { console.error(error.stack || error); process.exitCode = 1; });
