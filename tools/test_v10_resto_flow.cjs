#!/usr/bin/env node
"use strict";

// Browser evidence for the approved Restauration path. The source planche is
// retained as artwork, while visible localized HTML controls own every action;
// this is deliberately not a transparent-hitbox contract. The native bridge is
// audited separately.
const fs = require("node:fs");
const path = require("node:path");
const http = require("node:http");
const assert = require("node:assert/strict");
const { chromium } = require("playwright-core");
const chromiumPackage = require("@sparticuz/chromium");

const projectRoot = path.resolve(__dirname, "..");
const root = path.join(projectRoot, "vitrine-video-app/src/main/assets/mockup/v10");
const evidenceDir = path.join(projectRoot, "docs/evidence/v10-presentation-retouch-review/restauration-flow");
const mime = {
  ".html": "text/html; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".js": "text/javascript; charset=utf-8",
  ".webp": "image/webp",
  ".mp3": "audio/mpeg",
  ".mp4": "video/mp4",
};
const viewports = [
  { id: "320x640", width: 320, height: 640 },
  { id: "360x800", width: 360, height: 800 },
  { id: "430x932", width: 430, height: 932 },
];
const languages = ["fr", "en"];
const formatLabels = {
  fr: ["Plat du jour", "Avant / Après", "Ton savoir-faire", "Ta promo"],
  en: ["Special Menu", "Before / After", "Your expertise", "Your deal"],
};
const formatCodes = ["r1", "r2", "r3", "r4"];

function overlaps(first, second) {
  return Boolean(first && second && Math.max(first.x, second.x) < Math.min(first.x + first.width, second.x + second.width) - 0.5 && Math.max(first.y, second.y) < Math.min(first.y + first.height, second.y + second.height) - 0.5);
}

(async () => {
  fs.mkdirSync(evidenceDir, { recursive: true });
  const chromiumModule = path.join(projectRoot, "node_modules/@sparticuz/chromium/build/index.js");
  const chromiumPath = await import(`file://${chromiumModule}`);
  await chromiumPath.inflate(path.join(projectRoot, "node_modules/@sparticuz/chromium/bin/al2023.tar.br"));
  process.env.LD_LIBRARY_PATH = ["/tmp/al2023/lib", process.env.LD_LIBRARY_PATH].filter(Boolean).join(":");

  const server = http.createServer((request, response) => {
    const requestPath = decodeURIComponent(new URL(request.url, "http://127.0.0.1").pathname);
    const filePath = path.resolve(root, `.${requestPath === "/" ? "/index.html" : requestPath}`);
    if (!filePath.startsWith(root + path.sep)) return response.writeHead(403).end();
    fs.readFile(filePath, (error, data) => {
      if (error) return response.writeHead(404).end();
      response.writeHead(200, { "Content-Type": mime[path.extname(filePath)] || "application/octet-stream", "Cache-Control": "no-store" });
      response.end(data);
    });
  });
  await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
  const browser = await chromium.launch({ headless: true, executablePath: await chromiumPath.default.executablePath(), args: chromiumPath.default.args });
  const reports = [];

  try {
    for (const language of languages) {
      for (const viewport of viewports) {
        const context = await browser.newContext({
          viewport: { width: viewport.width, height: viewport.height },
          deviceScaleFactor: 1,
          isMobile: true,
          hasTouch: true,
          locale: language === "en" ? "en-US" : "fr-FR",
        });
        await context.addInitScript(() => {
          const NativeAudio = window.Audio;
          window.__reviewAudios = [];
          window.Audio = function (...args) {
            const audio = new NativeAudio(...args);
            window.__reviewAudios.push(audio);
            return audio;
          };
          window.Audio.prototype = NativeAudio.prototype;
          // Omit VitrineAndroid: this is a browser/live-control audit, not the
          // native bridge path.
        });
        const page = await context.newPage();
        const errors = [];
        const requests = [];
        page.on("pageerror", (error) => errors.push(error.message));
        page.on("requestfailed", (request) => errors.push(`${request.url()} ${request.failure()?.errorText || "request failed"}`));
        page.on("request", (request) => requests.push(request.url()));
        const port = server.address().port;
        await page.goto(`http://127.0.0.1:${port}/index.html?lang=${language}#s-sector`, { waitUntil: "networkidle", timeout: 60000 });

        await page.locator('#s-sector [data-sec="resto"]').click();
        await page.waitForSelector("#s-presentation-resto.is-active");
        await page.waitForTimeout(120);
        const presentation = await page.evaluate(() => {
          const rect = (element) => { const value = element?.getBoundingClientRect(); return value ? { x: value.x, y: value.y, width: value.width, height: value.height } : null; };
          const screen = document.querySelector("#s-presentation-resto");
          const poster = screen.querySelector(".adaptive-resto-poster-image");
          const audio = screen.querySelector("#resto-pres-hot");
          const next = screen.querySelector("#resto-next");
          return {
            active: screen.classList.contains("is-active"),
            cards: screen.querySelectorAll(".adaptive-showcase-card").length,
            poster: { count: screen.querySelectorAll(".adaptive-resto-poster-image").length, visible: Boolean(poster && !poster.hidden && poster.naturalWidth > 0), src: poster?.currentSrc || poster?.src },
            frame: rect(screen.querySelector(".adaptive-resto-poster-frame")),
            back: rect(screen.querySelector("#resto-back")),
            listen: rect(audio),
            next: rect(next),
            listenHidden: Boolean(audio?.hidden),
            listenLabel: audio?.getAttribute("aria-label"),
            nextLabel: next?.getAttribute("aria-label"),
            sourceInVisiblePage: screen.querySelectorAll(".adaptive-page > img.presentation-img,.adaptive-page > img.result-img").length,
          };
        });
        assert.equal(presentation.active, true);
        assert.equal(presentation.cards, 0, `${language}/${viewport.id}: official poster route has no duplicate showcase cards`);
        assert.equal(presentation.poster.count, 1, `${language}/${viewport.id}: official presentation poster is retained`);
        assert.equal(presentation.poster.visible, true, `${language}/${viewport.id}: presentation poster is loaded`);
        assert.ok(presentation.poster.src.includes(language === "en" ? "presentation-resto-en.webp" : "presentation-resto.webp"), `${language}/${viewport.id}: localized presentation poster`);
        assert.equal(presentation.sourceInVisiblePage, 0, `${language}/${viewport.id}: source poster is owned by the poster frame`);
        assert.ok(presentation.frame?.width > 0 && presentation.frame?.height > 0, `${language}/${viewport.id}: poster frame exists`);
        assert.ok(presentation.back && presentation.back.width > 0 && presentation.back.height > 0, `${language}/${viewport.id}: back target exists`);
        assert.ok(presentation.listen?.width > 0 && presentation.listen?.height > 0, `${language}/${viewport.id}: listen target is visible`);
        assert.ok(presentation.next?.width > 0 && presentation.next?.height > 0, `${language}/${viewport.id}: next target is visible`);
        assert.equal(overlaps(presentation.listen, presentation.next), false, `${language}/${viewport.id}: listen and Next do not overlap`);
        assert.equal(presentation.listenLabel, language === "en" ? "Listen to the explanations" : "Écouter les explications");
        assert.equal(presentation.nextLabel, language === "en" ? "Next" : "Suivant");
        await page.screenshot({ path: path.join(evidenceDir, `poster-${language}-${viewport.id}-presentation.png`), animations: "disabled" });

        const nextBeforeAudio = await page.locator("#resto-next").boundingBox();
        await page.locator("#resto-pres-hot").click();
        await page.waitForFunction(() => document.querySelector("#resto-track")?.hidden === false, null, { timeout: 10000 });
        const nextDuringAudio = await page.locator("#resto-next").boundingBox();
        assert.ok(nextBeforeAudio && nextDuringAudio && Math.abs(nextBeforeAudio.y - nextDuringAudio.y) < 1, `${language}/${viewport.id}: Next stays fixed when audio starts`);
        assert.ok(requests.some((url) => url.includes(`assets/audio/${language === "en" ? "en/" : ""}vo-secteur-resto.mp3`)), `${language}/${viewport.id}: localized Restauration voice is requested`);
        // Complete the real localized media in the browser at an accelerated
        // playback rate; do not synthesize an ended event. The UI must return to
        // its idle listen action only after the media element naturally ends.
        await page.waitForFunction(() => window.__reviewAudios.some((candidate) => candidate.currentSrc.includes("vo-secteur-resto.mp3") && Number.isFinite(candidate.duration) && candidate.duration > 0), null, { timeout: 15000 });
        await page.evaluate(() => {
          const audio = window.__reviewAudios.find((candidate) => candidate.currentSrc.includes("vo-secteur-resto.mp3"));
          if (audio) audio.playbackRate = 8;
        });
        await page.waitForFunction(() => {
          const audio = window.__reviewAudios.find((candidate) => candidate.currentSrc.includes("vo-secteur-resto.mp3"));
          return Boolean(audio?.ended && document.querySelector("#resto-track")?.hidden === true);
        }, null, { timeout: 15000 });
        assert.equal(await page.locator("#resto-pres-hot").isVisible(), true, `${language}/${viewport.id}: listen returns after natural ended`);
        await page.screenshot({ path: path.join(evidenceDir, `poster-${language}-${viewport.id}-presentation-after.png`), animations: "disabled" });

        await page.locator("#resto-next").click();
        await page.waitForSelector("#s-formats-resto.is-active");
        await page.waitForTimeout(120);
        const formats = await page.evaluate((expectedLabels) => {
          const rect = (element) => { const value = element?.getBoundingClientRect(); return value ? { x: value.x, y: value.y, width: value.width, height: value.height } : null; };
          const screen = document.querySelector("#s-formats-resto");
          const poster = screen.querySelector(".adaptive-resto-formats-image");
          const choices = Array.from(screen.querySelectorAll(".adaptive-resto-format-hit[data-format]"));
          return {
            active: screen.classList.contains("is-active"),
            poster: { count: screen.querySelectorAll(".adaptive-resto-formats-image").length, visible: Boolean(poster && !poster.hidden && poster.naturalWidth > 0), src: poster?.currentSrc || poster?.src },
            hits: choices.length,
            labels: choices.map((button) => button.querySelector(".adaptive-resto-format-label")?.textContent),
            ariaLabels: choices.map((button) => button.getAttribute("aria-label")),
            codes: choices.map((button) => button.dataset.format),
            boxes: choices.map(rect),
            visibleStyles: choices.map((button) => {
              const style = getComputedStyle(button);
              return { color: style.color, backgroundColor: style.backgroundColor, backgroundImage: style.backgroundImage, opacity: style.opacity };
            }),
            viewport: rect(screen.querySelector(".adaptive-resto-formats-viewport")),
            frame: rect(screen.querySelector(".adaptive-resto-formats-frame")),
            scrollHeight: screen.querySelector(".adaptive-resto-formats-viewport")?.scrollHeight || 0,
            clientHeight: screen.querySelector(".adaptive-resto-formats-viewport")?.clientHeight || 0,
            masks: screen.querySelectorAll(".adaptive-resto-format-pointer-mask").length,
            expectedLabels,
          };
        }, formatLabels[language]);
        assert.equal(formats.active, true);
        assert.equal(formats.poster.count, 1, `${language}/${viewport.id}: official format poster is retained`);
        assert.equal(formats.poster.visible, true, `${language}/${viewport.id}: format poster is loaded`);
        assert.ok(formats.poster.src.includes(language === "en" ? "formats-resto-en.webp" : "formats-resto.webp"), `${language}/${viewport.id}: localized format poster`);
        assert.equal(formats.hits, 4, `${language}/${viewport.id}: four real format hit controls`);
        assert.deepEqual(formats.codes, formatCodes);
        assert.deepEqual(formats.ariaLabels, formatLabels[language]);
        assert.deepEqual(formats.labels, language === "en" ? ["Choose", "Choose", "Choose", "Choose"] : ["Choisir", "Choisir", "Choisir", "Choisir"]);
        assert.equal(formats.masks, 0, `${language}/${viewport.id}: no pointer cleanup overlay is used`);
        assert.ok(formats.boxes.every((value) => value && value.width > 0 && value.height > 0), `${language}/${viewport.id}: all four visible controls have geometry`);
        assert.ok(formats.boxes.every((value, index, all) => index === 0 || value.y > all[index - 1].y + all[index - 1].height - 0.5), `${language}/${viewport.id}: format controls do not overlap`);
        assert.ok(formats.visibleStyles.every((style) => style.opacity !== "0" && style.color !== "rgba(0, 0, 0, 0)" && style.backgroundImage !== "none"), `${language}/${viewport.id}: format controls are visibly painted, not transparent hitboxes`);
        const viewportBottom = (formats.viewport?.y || 0) + (formats.viewport?.height || 0);
        const fourth = formats.boxes[3];
        const fourthVisible = Boolean(fourth && fourth.y >= (formats.viewport?.y || 0) - 1 && fourth.y + fourth.height <= viewportBottom + 1);
        const explicitScroll = formats.scrollHeight > formats.clientHeight + 1;
        assert.ok(fourthVisible || explicitScroll, `${language}/${viewport.id}: fourth model is visible or the scroll container is measurably available`);
        await page.screenshot({ path: path.join(evidenceDir, `poster-${language}-${viewport.id}-formats.png`), animations: "disabled" });

        const selected = [];
        for (const code of formatCodes) {
          await page.locator(`#s-formats-resto [data-format="${code}"]`).click();
          await page.waitForSelector("#s-montre.is-active");
          selected.push({ code, stateFormat: await page.evaluate(() => window.__vitrineOfficial.state.format) });
          assert.equal(selected.at(-1).stateFormat, code, `${language}/${viewport.id}: ${code} selects its own model`);
          await page.locator("#montre-back").click();
          await page.waitForSelector("#s-formats-resto.is-active");
        }
        assert.deepEqual(errors, []);
        reports.push({
          language,
          viewport: viewport.id,
          presentation: { poster: presentation.poster, cards: presentation.cards, listenLabel: presentation.listenLabel, nextLabel: presentation.nextLabel },
          playback: { requested: requests.some((url) => url.includes("vo-secteur-resto.mp3")), nextStable: true, endedStateReset: true },
          formats: {
            poster: formats.poster,
            hits: formats.hits,
            labels: formats.ariaLabels,
            codes: formats.codes,
            masks: formats.masks,
            visibleControls: formats.visibleStyles,
            viewport: formats.viewport,
            frame: formats.frame,
            scrollHeight: formats.scrollHeight,
            clientHeight: formats.clientHeight,
            fourthVisible: Boolean(formats.boxes[3] && formats.boxes[3].y >= (formats.viewport?.y || 0) - 1 && formats.boxes[3].y + formats.boxes[3].height <= (formats.viewport?.y || 0) + (formats.viewport?.height || 0) + 1),
          },
          selected,
          errors,
        });
        await context.close();
      }
    }
  } finally {
    await browser.close();
    await new Promise((resolve) => server.close(resolve));
  }
  fs.writeFileSync(path.join(evidenceDir, "restauration-flow-audit.json"), JSON.stringify({ date: "2026-11-25", contract: "approved-planche-with-visible-live-controls-and-contained-fourth-action", reports }, null, 2) + "\n");
  console.log(`PASS Restauration responsive flow: ${reports.length} language/viewport cases, visible controls, natural audio completion, 0 JS errors`);
})().catch((error) => { console.error(error); process.exit(1); });
