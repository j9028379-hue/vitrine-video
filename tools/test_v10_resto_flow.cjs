#!/usr/bin/env node
"use strict";

// Browser evidence for the restored Restauration path. This checks the route
// from the sector choice through the approved presentation poster to the four
// existing format choices, including the localized sector narration.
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
const cropSources = formatCodes.map((_, index) => `assets/images/adaptive-crops/resto-${index + 1}.webp`);

function box(element) {
  const rect = element?.getBoundingClientRect();
  return rect ? { x: rect.x, y: rect.y, width: rect.width, height: rect.height } : null;
}
function visible(element) {
  const rect = element?.getBoundingClientRect();
  return Boolean(element && !element.hidden && rect && rect.width > 0 && rect.height > 0);
}
function insideViewport(rect, viewport) {
  return Boolean(rect && rect.x >= -1 && rect.y >= -1 && rect.x + rect.width <= viewport.width + 1 && rect.y + rect.height <= viewport.height + 1);
}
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
          window.VitrineAndroid = {
            onWebReady() {},
            setLanguage() {},
            getTestEntitlementJson() { return JSON.stringify({ creditsRemaining: 3, testOnly: true }); },
          };
        });
        const page = await context.newPage();
        const errors = [];
        page.on("pageerror", (error) => errors.push(error.message));
        page.on("requestfailed", (request) => errors.push(`${request.url()} ${request.failure()?.errorText || "request failed"}`));
        const port = server.address().port;
        await page.goto(`http://127.0.0.1:${port}/index.html?lang=${language}#s-sector`, { waitUntil: "networkidle", timeout: 60000 });
        await page.locator('#s-sector [data-sec="resto"]').click();
        await page.waitForSelector("#s-presentation-resto.is-active");
        await page.waitForTimeout(350);
        await page.waitForFunction(() => document.querySelector("#s-presentation-resto .adaptive-resto-poster-image")?.naturalWidth > 0);

        const presentation = await page.evaluate(() => {
          const rect = (element) => { const value = element?.getBoundingClientRect(); return value ? { x: value.x, y: value.y, width: value.width, height: value.height } : null; };
          const screen = document.querySelector("#s-presentation-resto");
          const poster = screen.querySelector(".adaptive-resto-poster-image");
          const image = screen.querySelector(".adaptive-media-stash img[data-img-fr*='presentation-resto']");
          const audio = screen.querySelector("#resto-pres-hot");
          const next = screen.querySelector("#resto-next");
          return {
            active: screen.classList.contains("is-active"),
            imageSrc: poster?.getAttribute("src") || "",
            imageNatural: poster ? { width: poster.naturalWidth, height: poster.naturalHeight } : null,
            posterBox: rect(poster),
            posterFit: poster ? getComputedStyle(poster).objectFit : "",
            objectPosition: poster ? getComputedStyle(poster).objectPosition : "",
            referenceAssetInDom: Boolean(image),
            cards: screen.querySelectorAll(".adaptive-showcase-card").length,
            back: rect(screen.querySelector("#resto-back")),
            listen: rect(audio),
            next: rect(next),
            cleanupDisplay: getComputedStyle(screen.querySelector(".adaptive-resto-poster-cleanup")).display,
            listenHidden: Boolean(audio?.hidden),
            listenStyle: audio ? { background: getComputedStyle(audio).backgroundImage, color: getComputedStyle(audio).color } : null,
            nextStyle: next ? { background: getComputedStyle(next).backgroundColor, color: getComputedStyle(next).color } : null,
            listenLabel: audio?.getAttribute("aria-label"),
            nextLabel: next?.getAttribute("aria-label"),
            nextText: next?.innerText,
          };
        });
        assert.equal(presentation.active, true);
        assert.equal(presentation.cards, 0, `${language}/${viewport.id}: the rejected three-card presentation must not return`);
        assert.ok(presentation.imageSrc.includes(language === "en" ? "assets/images/en/presentation-resto-en.webp" : "assets/images/presentation-resto.webp"), `${language}/${viewport.id}: localized presentation artwork`);
        assert.deepEqual(presentation.imageNatural, { width: 831, height: 1893 });
        assert.equal(presentation.posterFit, "cover");
        assert.ok(presentation.posterBox && Math.abs(presentation.posterBox.width - viewport.width) < 1 && Math.abs(presentation.posterBox.height - viewport.height) < 1, `${language}/${viewport.id}: the presentation cover must fill the viewport`);
        assert.equal(presentation.referenceAssetInDom, false, "the visible poster is the live presentation artwork, not a hidden duplicate");
        assert.ok(presentation.listen && presentation.listen.width > 0 && presentation.listen.height > 0);
        assert.ok(presentation.next && presentation.next.width > 0 && presentation.next.height > 0);
        assert.ok(insideViewport(presentation.back, viewport), `${language}/${viewport.id}: the live back target must stay inside the viewport`);
        assert.ok(insideViewport(presentation.listen, viewport), `${language}/${viewport.id}: the live listen target must stay inside the viewport`);
        assert.ok(insideViewport(presentation.next, viewport), `${language}/${viewport.id}: the live Next target must stay inside the viewport`);
        assert.equal(overlaps(presentation.listen, presentation.next), false, `${language}/${viewport.id}: listen and Next targets must be separate before playback`);
        assert.equal(presentation.objectPosition, "50% 0%", `${language}/${viewport.id}: top-safe controlled cover focal point`);
        assert.equal(presentation.cleanupDisplay, "block", `${language}/${viewport.id}: the pointer cleanup must be active before playback`);
        assert.equal(presentation.listenHidden, false, `${language}/${viewport.id}: the listen control is visible before playback`);
        assert.match(presentation.listenStyle?.background || "", /gradient/);
        assert.notEqual(presentation.listenStyle?.color, "rgba(0, 0, 0, 0)");
        assert.equal(presentation.nextStyle?.background, "rgb(255, 255, 255)");
        assert.equal(presentation.nextStyle?.color, "rgb(20, 38, 93)");
        assert.equal(presentation.listenLabel, language === "en" ? "Listen to the explanations" : "Écouter les explications");
        assert.equal(presentation.nextLabel, language === "en" ? "Next" : "Suivant");
        assert.match(presentation.nextText, language === "en" ? /Next/ : /Suivant/);
        await page.screenshot({ path: path.join(evidenceDir, `${language}-${viewport.id}-presentation.png`), animations: "disabled" });

        await page.locator("#resto-pres-hot").click();
        const voiceFile = language === "en" ? "/assets/audio/en/vo-secteur-resto.mp3" : "/assets/audio/vo-secteur-resto.mp3";
        await page.waitForFunction((expected) => window.__reviewAudios.some((audio) => audio.currentSrc.includes(expected) && !audio.paused), voiceFile, { timeout: 20000 });
        await page.waitForFunction(() => document.querySelector("#resto-track")?.hidden === false, null, { timeout: 10000 });
        const during = await page.evaluate(() => {
          const rect = (element) => { const value = element?.getBoundingClientRect(); return value ? { x: value.x, y: value.y, width: value.width, height: value.height } : null; };
          return {
          track: rect(document.querySelector("#resto-track")),
          next: rect(document.querySelector("#resto-next")),
          listenHidden: Boolean(document.querySelector("#resto-pres-hot")?.hidden),
          cleanupDisplay: getComputedStyle(document.querySelector("#s-presentation-resto .adaptive-resto-poster-cleanup")).display,
          activeVoice: window.__reviewAudios.filter((audio) => !audio.paused).map((audio) => audio.currentSrc),
          };
        });
        assert.ok(during.track && during.track.width > 0 && during.track.height > 0);
        assert.ok(insideViewport(during.track, viewport), `${language}/${viewport.id}: the live transport must stay inside the viewport`);
        assert.ok(insideViewport(during.next, viewport), `${language}/${viewport.id}: Next must stay inside the viewport during playback`);
        assert.equal(overlaps(during.track, during.next), false, `${language}/${viewport.id}: the live transport and Next must be separate during playback`);
        assert.equal(during.listenHidden, true, `${language}/${viewport.id}: the listen button is replaced while playback is active`);
        assert.equal(during.cleanupDisplay, "block", `${language}/${viewport.id}: the pointer cleanup must remain active during playback`);
        assert.ok(during.next && Math.abs(during.next.x - presentation.next.x) < 1 && Math.abs(during.next.y - presentation.next.y) < 1, `${language}/${viewport.id}: Next must not move when playback starts`);
        assert.ok(during.activeVoice.some((source) => source.includes(voiceFile)));
        await page.screenshot({ path: path.join(evidenceDir, `${language}-${viewport.id}-presentation-playing.png`), animations: "disabled" });
        // Let the real narration reach its native end. No pause, seek or
        // synthetic ended event is used: this proves the voice can play
        // naturally through the complete existing MP3 before the UI restores
        // the listen button.
        await page.waitForFunction((expected) => {
          const audio = window.__reviewAudios.find((candidate) => candidate.currentSrc.includes(expected));
          return Boolean(audio && audio.ended && Number.isFinite(audio.duration) && audio.duration > 0 && audio.currentTime >= audio.duration - 0.25);
        }, voiceFile, { timeout: 120000 });
        const endedPlayback = await page.evaluate((expected) => {
          const audio = window.__reviewAudios.find((candidate) => candidate.currentSrc.includes(expected));
          return audio ? { ended: audio.ended, paused: audio.paused, currentTime: audio.currentTime, duration: audio.duration } : null;
        }, voiceFile);
        assert.ok(endedPlayback?.ended && endedPlayback.duration > 0 && endedPlayback.currentTime >= endedPlayback.duration - 0.25, `${language}/${viewport.id}: the existing narration must reach its native end`);
        await page.waitForFunction(() => document.querySelector("#resto-track")?.hidden === true);
        const after = await page.evaluate(() => {
          const rect = (element) => { const value = element?.getBoundingClientRect(); return value ? { x: value.x, y: value.y, width: value.width, height: value.height } : null; };
          return {
            track: document.querySelector("#resto-track")?.hidden ? null : rect(document.querySelector("#resto-track")),
            listen: rect(document.querySelector("#resto-pres-hot")),
            next: rect(document.querySelector("#resto-next")),
            cleanupDisplay: getComputedStyle(document.querySelector("#s-presentation-resto .adaptive-resto-poster-cleanup")).display,
          };
        });
        assert.equal(after.track, null, `${language}/${viewport.id}: the live reader must hide after ended`);
        assert.equal(after.cleanupDisplay, "block", `${language}/${viewport.id}: the pointer cleanup remains active after ended`);
        assert.ok(after.listen && after.listen.width > 0 && after.listen.height > 0, `${language}/${viewport.id}: the listen control must return after ended`);
        assert.equal(overlaps(after.listen, after.next), false, `${language}/${viewport.id}: listen and Next remain separate after playback`);
        assert.ok(after.next && Math.abs(after.next.x - presentation.next.x) < 1 && Math.abs(after.next.y - presentation.next.y) < 1, `${language}/${viewport.id}: Next must remain fixed after ended`);
        await page.screenshot({ path: path.join(evidenceDir, `${language}-${viewport.id}-presentation-after.png`), animations: "disabled" });
        await page.evaluate(() => window.__vitrineStopSpokenAudio?.());

        await page.locator("#resto-next").click();
        await page.waitForSelector("#s-formats-resto.is-active");
        await page.waitForTimeout(350);
        const formats = await page.evaluate((expectedCrops) => {
          const rect = (element) => { const value = element?.getBoundingClientRect(); return value ? { x: value.x, y: value.y, width: value.width, height: value.height } : null; };
          const screen = document.querySelector("#s-formats-resto");
          const poster = screen.querySelector(".adaptive-resto-formats-image");
          const choices = Array.from(screen.querySelectorAll(".adaptive-resto-format-hit[data-format]"));
          return {
            active: screen.classList.contains("is-active"),
            posterSrc: poster?.getAttribute("src") || "",
            posterNatural: poster ? { width: poster.naturalWidth, height: poster.naturalHeight } : null,
            posterBox: rect(poster),
            posterFit: poster ? getComputedStyle(poster).objectFit : "",
            objectPosition: poster ? getComputedStyle(poster).objectPosition : "",
            cards: screen.querySelectorAll(".adaptive-showcase-card,.adaptive-template-choice").length,
            back: rect(screen.querySelector(".adaptive-resto-formats-back")),
            labels: choices.map((button) => button.getAttribute("aria-label")),
            visibleChoiceLabels: choices.map((button) => button.innerText),
            pointerMasks: screen.querySelectorAll(".adaptive-resto-format-pointer-mask").length,
            maskBoxes: Array.from(screen.querySelectorAll(".adaptive-resto-format-pointer-mask"), rect),
            cropSources: expectedCrops,
            choices: choices.map((button) => ({ code: button.dataset.format, aria: button.getAttribute("aria-label"), box: rect(button) })),
          };
        }, cropSources);
        assert.equal(formats.active, true);
        assert.ok(formats.posterSrc.includes(language === "en" ? "assets/images/en/formats-resto-en.webp" : "assets/images/formats-resto.webp"), `${language}/${viewport.id}: localized formats artwork`);
        assert.deepEqual(formats.posterNatural, { width: 831, height: 1893 });
        assert.equal(formats.posterFit, "cover");
        assert.ok(formats.posterBox && Math.abs(formats.posterBox.width - viewport.width) < 1 && Math.abs(formats.posterBox.height - viewport.height) < 1, `${language}/${viewport.id}: the formats cover must fill the viewport`);
        assert.equal(formats.cards, 0, `${language}/${viewport.id}: the adaptive format cards must not replace the official planche`);
        assert.equal(formats.objectPosition, viewport.width <= 340 ? "50% 30%" : "50% 0%", `${language}/${viewport.id}: controlled formats focal point`);
        assert.ok(insideViewport(formats.back, viewport), `${language}/${viewport.id}: the formats back target must stay inside the viewport`);
        assert.deepEqual(formats.labels, formatLabels[language]);
        assert.deepEqual(formats.visibleChoiceLabels, language === "en" ? ["Choose", "Choose", "Choose", "Choose"] : ["Choisir", "Choisir", "Choisir", "Choisir"]);
        assert.equal(formats.pointerMasks, 4, `${language}/${viewport.id}: every printed pointer has a non-interactive cleanup patch`);
        assert.ok(formats.maskBoxes.every((mask) => mask && mask.width <= viewport.width * 0.14 && mask.height <= viewport.height * 0.06), `${language}/${viewport.id}: pointer masks must stay tight around the printed hands`);
        assert.deepEqual(formats.cropSources, cropSources);
        assert.ok(formats.cropSources.every((source) => fs.statSync(path.join(root, source)).size > 0), `${language}/${viewport.id}: all official format crops must be non-empty`);
        assert.deepEqual(formats.choices.map((choice) => choice.code), formatCodes);
        assert.ok(formats.choices.every((choice) => choice.box && choice.box.width > 0 && choice.box.height > 0 && insideViewport(choice.box, viewport)), `${language}/${viewport.id}: all four format hit targets must stay inside the viewport`);
        assert.ok(formats.choices.every((choice, index, all) => index === 0 || choice.box.y > all[index - 1].box.y + all[index - 1].box.height - 0.5), `${language}/${viewport.id}: format hit targets must not overlap one another`);
        assert.ok(formats.choices.every((choice) => choice.box.x >= viewport.width * 0.50 && choice.box.x + choice.box.width <= viewport.width + 1), `${language}/${viewport.id}: format buttons must remain in the card action column`);
        await page.screenshot({ path: path.join(evidenceDir, `${language}-${viewport.id}-formats.png`), animations: "disabled" });

        const selected = [];
        for (const code of formatCodes) {
          await page.locator(`#s-formats-resto [data-format="${code}"]`).click();
          await page.waitForSelector("#s-montre.is-active");
          const selectedCode = await page.evaluate(() => window.__vitrineOfficial.state.format);
          assert.equal(selectedCode, code, `${language}/${viewport.id}: ${code} must select its own model`);
          selected.push({ code, screen: "s-montre", stateFormat: selectedCode });
          await page.locator("#montre-back").click();
          await page.waitForSelector("#s-formats-resto.is-active");
        }
        assert.deepEqual(errors, []);
        reports.push({
          language,
          viewport: viewport.id,
          presentation,
          playback: { track: during.track, next: during.next, cleanup: during.cleanupDisplay, voice: voiceFile, endedPlayback, after },
          formats: { posterSrc: formats.posterSrc, posterFit: formats.posterFit, posterBox: formats.posterBox, objectPosition: formats.objectPosition, labels: formats.labels, cropSources: formats.cropSources, choices: formats.choices.map((choice) => choice.code) },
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
  fs.writeFileSync(path.join(evidenceDir, "restauration-flow-audit.json"), JSON.stringify({ date: "2026-11-25", reports }, null, 2) + "\n");
  console.log(JSON.stringify(reports, null, 2));
})().catch((error) => { console.error(error); process.exit(1); });
